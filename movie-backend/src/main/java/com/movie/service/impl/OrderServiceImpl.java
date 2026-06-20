package com.movie.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.movie.dto.CreateOrderRequest;
import com.movie.entity.Cinema;
import com.movie.entity.Movie;
import com.movie.entity.Order;
import com.movie.entity.Refund;
import com.movie.entity.Schedule;
import com.movie.mapper.CinemaMapper;
import com.movie.mapper.MovieMapper;
import com.movie.mapper.OrderMapper;
import com.movie.mapper.RefundMapper;
import com.movie.mapper.ScheduleMapper;
import com.movie.service.OrderService;
import com.movie.service.ScheduleService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {
    
    private final ScheduleService scheduleService;
    private final MovieMapper movieMapper;
    private final CinemaMapper cinemaMapper;
    private final ScheduleMapper scheduleMapper;
    private final RefundMapper refundMapper;

    @Value("${business.refund-deadline:1}")
    private int refundDeadlineHours;

    private void fillOrderNames(Order order) {
        int safeDeadlineHours = Math.max(0, refundDeadlineHours);
        order.setRefundDeadlineHours(safeDeadlineHours);
        Schedule s = scheduleMapper.selectById(order.getScheduleId());
        if (s != null) {
            order.setShowTime(s.getShowTime() != null ? s.getShowTime().toString().replace("T", " ").substring(0, 16) : null);
            if (s.getShowTime() != null) {
                LocalDateTime cutoff = s.getShowTime().minusHours((long) safeDeadlineHours);
                order.setRefundCutoffTime(cutoff.toString().replace("T", " ").substring(0, 16));
            } else {
                order.setRefundCutoffTime(null);
            }
        } else {
            order.setRefundCutoffTime(null);
        }
        if (order.getMovieId() != null) {
            Movie m = movieMapper.selectById(order.getMovieId());
            if (m != null) order.setMovieName(m.getName());
        }
        if (order.getCinemaId() != null) {
            Cinema c = cinemaMapper.selectById(order.getCinemaId());
            if (c != null) order.setCinemaName(c.getName());
        }
        if (order.getSeats() != null) {
            order.setTicketCount(order.getSeats().split(",").length);
        }
        order.setTotalPrice(order.getTotalAmount());
    }

    private void fillRefundInfo(Order order) {
        // 同一订单可能有多条退票记录：按主键倒序取“最新一条”，避免 applyTime 相同或 selectOne 多行异常
        Refund refund = refundMapper.selectOne(
                new LambdaQueryWrapper<Refund>()
                        .eq(Refund::getOrderId, order.getId())
                        .orderByDesc(Refund::getId)
                        .last("LIMIT 1")
        );
        if (refund == null) {
            order.setRefundStatus(null);
            order.setRefundRejectReason(null);
            order.setRefundAuditTime(null);
            return;
        }
        order.setRefundStatus(refund.getStatus());
        order.setRefundRejectReason(refund.getRejectReason());
        order.setRefundAuditTime(refund.getAuditTime());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createOrder(Long userId, CreateOrderRequest request) {
        // 验证场次
        Schedule schedule = scheduleService.getById(request.getScheduleId());
        if (schedule == null) {
            throw new RuntimeException("场次不存在");
        }
        
        // 验证场次时间
        if (schedule.getShowTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("该场次已过期");
        }
        
        // 验证座位
        if (request.getSeats() == null || request.getSeats().isEmpty()) {
            throw new RuntimeException("请选择座位");
        }

        // 去重校验（避免同一座位重复提交）
        // LinkedHashSet：去重同时保持用户选择顺序，避免 seats 落库顺序随机
        Set<String> requestedSeatSet = new LinkedHashSet<>(request.getSeats());
        if (requestedSeatSet.size() != request.getSeats().size()) {
            throw new RuntimeException("座位选择重复");
        }

        int ticketCount = requestedSeatSet.size();

        // 检查座位是否已售
        String soldSeats = getSoldSeats(request.getScheduleId());
        Set<String> soldSeatSet = new java.util.HashSet<>();
        if (soldSeats != null && !soldSeats.isEmpty()) {
            soldSeatSet.addAll(Arrays.asList(soldSeats.split(",")));
        }
        
        for (String seat : requestedSeatSet) {
            if (soldSeatSet.contains(seat)) {
                throw new RuntimeException("座位 " + seat + " 已被预订");
            }
        }

        // 余票扣减（下单即占座，取消回滚）——放在“座位未被占用”校验之后，并做并发保护
        int updated = scheduleMapper.update(
                null,
                new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Schedule>()
                        .eq(Schedule::getId, request.getScheduleId())
                        .ge(Schedule::getAvailableSeats, ticketCount)
                        .setSql("available_seats = available_seats - " + ticketCount)
        );
        if (updated == 0) {
            throw new RuntimeException("余票不足");
        }
        
        // 创建订单
        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setScheduleId(request.getScheduleId());
        order.setMovieId(schedule.getMovieId());
        order.setCinemaId(schedule.getCinemaId());
        order.setSeats(String.join(",", requestedSeatSet));
        order.setTotalAmount(schedule.getPrice().multiply(BigDecimal.valueOf(ticketCount)));
        order.setStatus(0); // 待支付
        order.setPhone(request.getPhone());
        
        save(order);
        
        return order.getId();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void payOrder(Long orderId, Long userId) {
        Order order = getById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作此订单");
        }
        
        if (order.getStatus() != 0) {
            throw new RuntimeException("订单状态异常");
        }
        
        // 检查是否有其他订单占用了相同座位（排除自身）
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getScheduleId, order.getScheduleId())
               // 退款审核中(2)的订单仍应占座，避免审核前座位被再次售卖
               .in(Order::getStatus, 0, 1, 2)
               .ne(Order::getId, orderId);
        Set<String> otherSeats = list(wrapper).stream()
                .flatMap(o -> Arrays.stream(o.getSeats().split(",")))
                .collect(Collectors.toSet());
        for (String seat : order.getSeats().split(",")) {
            if (otherSeats.contains(seat)) {
                throw new RuntimeException("座位 " + seat + " 已被他人预订，请重新选择");
            }
        }
        
        // 更新订单状态
        order.setStatus(1); // 已支付
        order.setPayTime(LocalDateTime.now());
        updateById(order);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long orderId, Long userId) {
        Order order = getById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作此订单");
        }
        
        if (order.getStatus() != 0) {
            throw new RuntimeException("只能取消待支付订单");
        }

        // 回滚余票（下单锁座）
        int count = 0;
        if (order.getSeats() != null && !order.getSeats().isBlank()) {
            count = order.getSeats().split(",").length;
        }
        if (count > 0) {
            scheduleMapper.update(
                    null,
                    new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Schedule>()
                            .eq(Schedule::getId, order.getScheduleId())
                            .setSql("available_seats = available_seats + " + count)
            );
        }
        
        // 更新订单状态
        order.setStatus(3); // 已取消
        updateById(order);
    }
    
    private static final int KEYWORD_REL_ID_LIMIT = 500;

    @Override
    public Page<Order> getUserOrders(Long userId, Integer status, Integer page, Integer pageSize, String keyword) {
        Page<Order> pageInfo = new Page<>(page, pageSize);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId);
        if (status != null) wrapper.eq(Order::getStatus, status);

        if (keyword != null && !keyword.isBlank()) {
            String kw = keyword.trim();
            List<Long> movieIds = movieMapper.selectList(
                            new LambdaQueryWrapper<Movie>()
                                    .select(Movie::getId)
                                    .like(Movie::getName, kw)
                                    .last("LIMIT " + KEYWORD_REL_ID_LIMIT))
                    .stream()
                    .map(Movie::getId)
                    .collect(Collectors.toList());
            List<Long> cinemaIds = cinemaMapper.selectList(
                            new LambdaQueryWrapper<Cinema>()
                                    .select(Cinema::getId)
                                    .like(Cinema::getName, kw)
                                    .last("LIMIT " + KEYWORD_REL_ID_LIMIT))
                    .stream()
                    .map(Cinema::getId)
                    .collect(Collectors.toList());

            wrapper.and(q -> {
                q.like(Order::getOrderNo, kw)
                        .or()
                        .like(Order::getSeats, kw)
                        .or()
                        .like(Order::getPhone, kw);
                if (!movieIds.isEmpty()) {
                    q.or().in(Order::getMovieId, movieIds);
                }
                if (!cinemaIds.isEmpty()) {
                    q.or().in(Order::getCinemaId, cinemaIds);
                }
            });
        }

        wrapper.orderByDesc(Order::getCreateTime);
        page(pageInfo, wrapper);
        pageInfo.getRecords().forEach(order -> {
            fillOrderNames(order);
            fillRefundInfo(order);
        });
        return pageInfo;
    }
    
    @Override
    public Order getOrderDetail(Long orderId, Long userId) {
        Order order = getById(orderId);
        if (order == null) throw new RuntimeException("订单不存在");
        if (!order.getUserId().equals(userId)) throw new RuntimeException("无权查看此订单");
        fillOrderNames(order);
        fillRefundInfo(order);
        return order;
    }
    
    @Override
    public String getSoldSeats(Long scheduleId) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getScheduleId, scheduleId);
        // 待支付(0)、已支付(1)、退款审核中(2)都算占座；仅退款通过后才释放
        wrapper.in(Order::getStatus, 0, 1, 2);
        
        List<Order> orders = list(wrapper);
        
        if (orders.isEmpty()) {
            return "";
        }
        
        Set<String> soldSeats = orders.stream()
                .flatMap(order -> Arrays.stream(order.getSeats().split(",")))
                .collect(Collectors.toSet());
        
        return String.join(",", soldSeats);
    }
    
    private String generateOrderNo() {
        return "ORD" + IdUtil.getSnowflakeNextIdStr();
    }
}
