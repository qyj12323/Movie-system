package com.movie.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.common.Result;
import com.movie.dto.CreateOrderRequest;
import com.movie.entity.Order;
import com.movie.entity.Refund;
import com.movie.entity.Schedule;
import com.movie.mapper.RefundMapper;
import com.movie.security.JwtAuthService;
import com.movie.service.OrderService;
import com.movie.service.ScheduleService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {
    
    private final OrderService orderService;
    private final RefundMapper refundMapper;
    private final JwtAuthService jwtAuthService;
    private final ScheduleService scheduleService;

    @Value("${business.refund-deadline:1}")
    private int refundDeadlineHours;
    
    /**
     * 创建订单
     */
    @PostMapping
    public Result<Map<String, Object>> createOrder(
            @RequestBody CreateOrderRequest request,
            @RequestHeader("Authorization") String authorization) {

        Long userId = jwtAuthService.getUserId(authorization);
        
        Long orderId = orderService.createOrder(userId, request);
        
        Map<String, Object> result = new HashMap<>();
        result.put("orderId", orderId);
        
        return Result.success(result);
    }
    
    /**
     * 支付订单
     */
    @PostMapping("/{id}/pay")
    public Result<Void> payOrder(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authorization) {

        Long userId = jwtAuthService.getUserId(authorization);
        
        orderService.payOrder(id, userId);
        return Result.success();
    }
    
    /**
     * 取消订单
     */
    @PostMapping("/{id}/cancel")
    public Result<Void> cancelOrder(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authorization) {

        Long userId = jwtAuthService.getUserId(authorization);
        
        orderService.cancelOrder(id, userId);
        return Result.success();
    }
    
    /**
     * 我的订单列表
     */
    @GetMapping
    public Result<Map<String, Object>> getUserOrders(
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestHeader("Authorization") String authorization) {

        Long userId = jwtAuthService.getUserId(authorization);
        
        Page<Order> pageInfo = orderService.getUserOrders(userId, status, page, pageSize, keyword);
        
        Map<String, Object> result = new HashMap<>();
        result.put("total", pageInfo.getTotal());
        result.put("rows", pageInfo.getRecords());
        
        return Result.success(result);
    }
    
    /**
     * 订单详情
     */
    @GetMapping("/{id}")
    public Result<Order> getOrderDetail(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authorization) {

        Long userId = jwtAuthService.getUserId(authorization);
        
        Order order = orderService.getOrderDetail(id, userId);
        return Result.success(order);
    }
    
    /**
     * 申请退票
     */
    @PostMapping("/{id}/refund")
    public Result<Void> applyRefund(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authorization,
            @RequestBody RefundRequest req) {

        Long userId = jwtAuthService.getUserId(authorization);
        Order order = orderService.getById(id);
        if (order == null || !order.getUserId().equals(userId)) throw new RuntimeException("订单不存在");
        if (order.getStatus() != 1) throw new RuntimeException("只有已支付订单可申请退票");
        Long pending = refundMapper.selectCount(
                new LambdaQueryWrapper<Refund>()
                        .eq(Refund::getOrderId, id)
                        .eq(Refund::getStatus, 0)
        );
        if (pending != null && pending > 0) {
            throw new RuntimeException("已有退票申请正在审核中");
        }
        Schedule schedule = scheduleService.getById(order.getScheduleId());
        if (schedule == null || schedule.getShowTime() == null) throw new RuntimeException("场次不存在");
        int safeDeadlineHours = Math.max(0, refundDeadlineHours);
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime showTime = schedule.getShowTime();
        if (!now.isBefore(showTime)) {
            throw new RuntimeException("开场后不支持退票");
        }
        LocalDateTime cutoff = showTime.minusHours((long) safeDeadlineHours);
        if (!now.isBefore(cutoff)) {
            throw new RuntimeException("距离开场不足 " + safeDeadlineHours + " 小时，已超过退票截止时间");
        }

        Refund refund = new Refund();
        refund.setOrderId(id);
        refund.setUserId(userId);
        refund.setReason(req.getReason());
        refund.setStatus(0); // 待审核
        refund.setApplyTime(LocalDateTime.now());
        refundMapper.insert(refund);

        // 更新订单状态为退款中(2)
        Order update = new Order();
        update.setId(id);
        update.setStatus(2);
        orderService.updateById(update);

        return Result.success();
    }

    @Data
    static class RefundRequest {
        private String reason;
    }

    /**
     * 获取场次已售座位
     */
    @GetMapping("/sold-seats/{scheduleId}")
    public Result<Map<String, Object>> getSoldSeats(@PathVariable Long scheduleId) {
        String soldSeats = orderService.getSoldSeats(scheduleId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("soldSeats", soldSeats);
        
        return Result.success(result);
    }
}
