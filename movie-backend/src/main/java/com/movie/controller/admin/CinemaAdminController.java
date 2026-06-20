package com.movie.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.common.Result;
import com.movie.entity.*;
import com.movie.mapper.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.movie.security.JwtAuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 影院管理员（role=2）后台接口：
 * - 影厅/排片管理
 * - 本影院订单列表
 * - 退票申请审核
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/cinemas")
public class CinemaAdminController {

    private final JwtAuthService jwtAuthService;
    private final CinemaMapper cinemaMapper;
    private final HallMapper hallMapper;
    private final MovieMapper movieMapper;
    private final ScheduleMapper scheduleMapper;
    private final OrderMapper orderMapper;
    private final RefundMapper refundMapper;

    @GetMapping("/me")
    public Result<Map<String, Object>> myCinemas(@RequestHeader("Authorization") String authorization) {
        jwtAuthService.requireRole(authorization, 2);
        Long userId = jwtAuthService.getUserId(authorization);

        List<Cinema> cinemas = cinemaMapper.selectList(
                new LambdaQueryWrapper<Cinema>()
                        .eq(Cinema::getManagerId, userId)
                        .eq(Cinema::getStatus, 1)
        );

        Map<String, Object> data = new HashMap<>();
        data.put("rows", cinemas);
        data.put("total", cinemas.size());
        return Result.success(data);
    }

    @PostMapping("/apply")
    public Result<Long> applyCinema(
            @RequestHeader("Authorization") String authorization,
            @RequestBody ApplyCinemaRequest req
    ) {
        jwtAuthService.requireRole(authorization, 2);
        Long userId = jwtAuthService.getUserId(authorization);

        String name = req.getName() == null ? "" : req.getName().trim();
        String address = req.getAddress() == null ? "" : req.getAddress().trim();
        String region = req.getRegion() == null ? "" : req.getRegion().trim();
        String district = req.getDistrict() == null ? "" : req.getDistrict().trim();
        String phone = req.getPhone() == null ? "" : req.getPhone().trim();
        if (name.isEmpty()) throw new RuntimeException("影院名称不能为空");
        if (address.isEmpty()) throw new RuntimeException("影院地址不能为空");
        if (region.isEmpty()) throw new RuntimeException("所在城市不能为空");
        if (phone.isEmpty()) throw new RuntimeException("联系电话不能为空");

        Long dup = cinemaMapper.selectCount(
                new LambdaQueryWrapper<Cinema>()
                        .eq(Cinema::getManagerId, userId)
                        .eq(Cinema::getName, name)
                        .eq(Cinema::getAddress, address)
                        .in(Cinema::getStatus, 0, 1)
        );
        if (dup != null && dup > 0) {
            throw new RuntimeException("你已提交过同名同地址的影院申请");
        }

        Cinema cinema = new Cinema();
        cinema.setName(name);
        cinema.setAddress(address);
        cinema.setRegion(region);
        cinema.setDistrict(district);
        cinema.setPhone(phone);
        cinema.setFacilities(req.getFacilities());
        cinema.setLongitude(req.getLongitude());
        cinema.setLatitude(req.getLatitude());
        cinema.setApplicantId(userId);
        // 申请阶段也先绑定为自己，便于后续“未指定管理员手机号”时直接通过后可管理；
        // 若系统管理员在审核通过时指定了管理员手机号，会在审核通过阶段覆盖 managerId。
        cinema.setManagerId(userId);
        cinema.setStatus(0);
        cinema.setRejectReason(null);
        cinema.setApplyCount(1);
        cinemaMapper.insert(cinema);
        return Result.success(cinema.getId());
    }

    @PutMapping("/applications/{applicationId}/reapply")
    public Result<Void> reapplyCinema(
            @RequestHeader("Authorization") String authorization,
            @PathVariable Long applicationId,
            @RequestBody ApplyCinemaRequest req
    ) {
        jwtAuthService.requireRole(authorization, 2);
        Long userId = jwtAuthService.getUserId(authorization);

        Cinema cinema = cinemaMapper.selectById(applicationId);
        if (cinema == null) throw new RuntimeException("申请记录不存在");
        // 兼容旧数据：没有 applicantId 时用 managerId 兜底
        Long ownerId = cinema.getApplicantId() != null ? cinema.getApplicantId() : cinema.getManagerId();
        if (!Objects.equals(ownerId, userId)) throw new RuntimeException("无权操作该申请");
        if (!Objects.equals(cinema.getStatus(), 2)) throw new RuntimeException("仅已拒绝申请可再次申请");
        int count = cinema.getApplyCount() == null ? 1 : cinema.getApplyCount();
        if (count >= 3) {
            throw new RuntimeException("该申请ID已达到3次上限，请重新提交新申请");
        }

        String name = req.getName() == null ? "" : req.getName().trim();
        String address = req.getAddress() == null ? "" : req.getAddress().trim();
        String region = req.getRegion() == null ? "" : req.getRegion().trim();
        String district = req.getDistrict() == null ? "" : req.getDistrict().trim();
        String phone = req.getPhone() == null ? "" : req.getPhone().trim();
        if (name.isEmpty()) throw new RuntimeException("影院名称不能为空");
        if (address.isEmpty()) throw new RuntimeException("影院地址不能为空");
        if (region.isEmpty()) throw new RuntimeException("所在城市不能为空");
        if (phone.isEmpty()) throw new RuntimeException("联系电话不能为空");

        cinema.setName(name);
        cinema.setAddress(address);
        cinema.setRegion(region);
        cinema.setDistrict(district);
        cinema.setPhone(phone);
        cinema.setFacilities(req.getFacilities());
        cinema.setLongitude(req.getLongitude());
        cinema.setLatitude(req.getLatitude());
        cinema.setStatus(0);
        cinema.setRejectReason(null);
        cinema.setApplyCount(count + 1);
        cinemaMapper.updateById(cinema);
        return Result.success();
    }

    @GetMapping("/applications")
    public Result<Map<String, Object>> myApplications(
            @RequestHeader("Authorization") String authorization,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String region,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        jwtAuthService.requireRole(authorization, 2);
        Long userId = jwtAuthService.getUserId(authorization);

        LambdaQueryWrapper<Cinema> wrapper = new LambdaQueryWrapper<Cinema>()
                // 新字段优先：申请记录按 applicantId 查；兼容旧数据：applicantId 为空时按 managerId 查
                .and(w -> w.eq(Cinema::getApplicantId, userId).or().isNull(Cinema::getApplicantId).eq(Cinema::getManagerId, userId));
        if (keyword != null && !keyword.isBlank()) {
            String kw = keyword.trim();
            wrapper.and(w -> w.like(Cinema::getName, kw).or().like(Cinema::getAddress, kw));
        }
        if (region != null && !region.isBlank()) {
            wrapper.eq(Cinema::getRegion, region.trim());
        }
        if (status != null) {
            wrapper.eq(Cinema::getStatus, status);
        }
        if (from != null && !from.isBlank() && to != null && !to.isBlank()) {
            LocalDate fromDate = LocalDate.parse(from.trim());
            LocalDate toDate = LocalDate.parse(to.trim());
            LocalDateTime start = LocalDateTime.of(fromDate, LocalTime.MIN);
            LocalDateTime end = LocalDateTime.of(toDate, LocalTime.MAX);
            wrapper.between(Cinema::getCreateTime, start, end);
        }
        wrapper.orderByDesc(Cinema::getCreateTime);

        Page<Cinema> p = new Page<>(page, pageSize);
        IPage<Cinema> iPage = cinemaMapper.selectPage(p, wrapper);

        List<Cinema> rows = iPage.getRecords();
        Map<String, Object> data = new HashMap<>();
        data.put("rows", rows);
        data.put("total", iPage.getTotal());
        return Result.success(data);
    }

    @GetMapping("/applications/regions")
    public Result<List<String>> myApplicationRegions(@RequestHeader("Authorization") String authorization) {
        jwtAuthService.requireRole(authorization, 2);
        Long userId = jwtAuthService.getUserId(authorization);
        return Result.success(cinemaMapper.selectDistinctRegionsByManager(userId));
    }

    @PutMapping("/{cinemaId}")
    public Result<Void> updateCinema(
            @RequestHeader("Authorization") String authorization,
            @PathVariable Long cinemaId,
            @RequestBody UpdateCinemaRequest req
    ) {
        Cinema cinema = requireManagedCinema(authorization, cinemaId);

        cinema.setName(req.getName());
        cinema.setAddress(req.getAddress());
        cinema.setRegion(req.getRegion());
        cinema.setDistrict(req.getDistrict());
        cinema.setPhone(req.getPhone());
        cinema.setFacilities(req.getFacilities());
        cinema.setLongitude(req.getLongitude());
        cinema.setLatitude(req.getLatitude());
        cinemaMapper.updateById(cinema);

        return Result.success();
    }

    // -------------------- Hall（影厅） --------------------

    @GetMapping("/{cinemaId}/halls")
    public Result<List<Hall>> listHalls(
            @RequestHeader("Authorization") String authorization,
            @PathVariable Long cinemaId
    ) {
        requireManagedCinema(authorization, cinemaId);
        List<Hall> halls = hallMapper.selectList(new LambdaQueryWrapper<Hall>().eq(Hall::getCinemaId, cinemaId));
        return Result.success(halls);
    }

    @PostMapping("/{cinemaId}/halls")
    public Result<Long> createHall(
            @RequestHeader("Authorization") String authorization,
            @PathVariable Long cinemaId,
            @RequestBody CreateOrUpdateHallRequest req
    ) {
        requireManagedCinema(authorization, cinemaId);

        Hall hall = new Hall();
        hall.setCinemaId(cinemaId);
        hall.setName(req.getName());
        hall.setTotalRows(req.getTotalRows());
        hall.setTotalCols(req.getTotalCols());
        hall.setTotalSeats(req.getTotalSeats());
        hall.setHallType(req.getHallType());
        hall.setSeatLayout(req.getSeatLayout());
        hall.setStatus(req.getStatus() == null ? 1 : req.getStatus());
        hallMapper.insert(hall);

        return Result.success(hall.getId());
    }

    @PutMapping("/halls/{hallId}")
    public Result<Void> updateHall(
            @RequestHeader("Authorization") String authorization,
            @PathVariable Long hallId,
            @RequestBody CreateOrUpdateHallRequest req
    ) {
        Hall hall = hallMapper.selectById(hallId);
        if (hall == null) throw new RuntimeException("影厅不存在");
        requireManagedCinema(authorization, hall.getCinemaId());

        hall.setName(req.getName());
        hall.setTotalRows(req.getTotalRows());
        hall.setTotalCols(req.getTotalCols());
        hall.setTotalSeats(req.getTotalSeats());
        hall.setHallType(req.getHallType());
        hall.setSeatLayout(req.getSeatLayout());
        hall.setStatus(req.getStatus() == null ? hall.getStatus() : req.getStatus());
        hallMapper.updateById(hall);

        return Result.success();
    }

    @DeleteMapping("/halls/{hallId}")
    public Result<Void> deleteHall(
            @RequestHeader("Authorization") String authorization,
            @PathVariable Long hallId
    ) {
        Hall hall = hallMapper.selectById(hallId);
        if (hall == null) throw new RuntimeException("影厅不存在");
        requireManagedCinema(authorization, hall.getCinemaId());

        hallMapper.deleteById(hallId);
        return Result.success();
    }

    // -------------------- Schedule（排片） --------------------

    @GetMapping("/{cinemaId}/schedules")
    public Result<Map<String, Object>> listSchedules(
            @RequestHeader("Authorization") String authorization,
            @PathVariable Long cinemaId,
            @RequestParam(required = false) Long movieId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize
    ) {
        requireManagedCinema(authorization, cinemaId);

        LambdaQueryWrapper<Schedule> wrapper = new LambdaQueryWrapper<Schedule>()
                .eq(Schedule::getCinemaId, cinemaId)
                .orderByAsc(Schedule::getShowTime);

        if (movieId != null) wrapper.eq(Schedule::getMovieId, movieId);

        Page<Schedule> p = new Page<>(page, pageSize);
        IPage<Schedule> iPage = scheduleMapper.selectPage(p, wrapper);

        List<Schedule> rows = new ArrayList<>(iPage.getRecords());
        fillScheduleNames(rows);

        Map<String, Object> data = new HashMap<>();
        data.put("total", iPage.getTotal());
        data.put("rows", rows);
        return Result.success(data);
    }

    @PostMapping("/{cinemaId}/schedules")
    public Result<Long> createSchedule(
            @RequestHeader("Authorization") String authorization,
            @PathVariable Long cinemaId,
            @RequestBody CreateOrUpdateScheduleRequest req
    ) {
        requireManagedCinema(authorization, cinemaId);

        if (req.getMovieId() == null) throw new RuntimeException("movieId不能为空");
        if (req.getHallId() == null) throw new RuntimeException("hallId不能为空");
        if (req.getShowTime() == null) throw new RuntimeException("showTime不能为空");
        if (req.getPrice() == null) throw new RuntimeException("price不能为空");
        if (req.getTotalSeats() == null) throw new RuntimeException("totalSeats不能为空");

        Schedule s = new Schedule();
        s.setMovieId(req.getMovieId());
        s.setCinemaId(cinemaId);
        s.setHallId(req.getHallId());
        s.setShowTime(req.getShowTime());
        s.setLanguage(req.getLanguage());
        s.setVersion(req.getVersion());
        s.setPrice(req.getPrice());
        s.setTotalSeats(req.getTotalSeats());
        s.setAvailableSeats(req.getAvailableSeats() == null ? req.getTotalSeats() : req.getAvailableSeats());
        scheduleMapper.insert(s);

        syncMovieReleaseFromSchedules(req.getMovieId());

        return Result.success(s.getId());
    }

    @PutMapping("/schedules/{scheduleId}")
    public Result<Void> updateSchedule(
            @RequestHeader("Authorization") String authorization,
            @PathVariable Long scheduleId,
            @RequestBody CreateOrUpdateScheduleRequest req
    ) {
        Schedule s = scheduleMapper.selectById(scheduleId);
        if (s == null) throw new RuntimeException("排片不存在");
        requireManagedCinema(authorization, s.getCinemaId());

        Long oldMovieId = s.getMovieId();
        if (req.getMovieId() != null) s.setMovieId(req.getMovieId());
        if (req.getHallId() != null) s.setHallId(req.getHallId());
        if (req.getShowTime() != null) s.setShowTime(req.getShowTime());
        if (req.getLanguage() != null) s.setLanguage(req.getLanguage());
        if (req.getVersion() != null) s.setVersion(req.getVersion());
        if (req.getPrice() != null) s.setPrice(req.getPrice());
        if (req.getTotalSeats() != null) s.setTotalSeats(req.getTotalSeats());
        if (req.getAvailableSeats() != null) s.setAvailableSeats(req.getAvailableSeats());

        scheduleMapper.updateById(s);

        syncMovieReleaseFromSchedules(s.getMovieId());
        if (!Objects.equals(oldMovieId, s.getMovieId())) {
            syncMovieReleaseFromSchedules(oldMovieId);
        }

        return Result.success();
    }

    @DeleteMapping("/schedules/{scheduleId}")
    public Result<Void> deleteSchedule(
            @RequestHeader("Authorization") String authorization,
            @PathVariable Long scheduleId
    ) {
        Schedule s = scheduleMapper.selectById(scheduleId);
        if (s == null) throw new RuntimeException("排片不存在");
        requireManagedCinema(authorization, s.getCinemaId());

        Long movieId = s.getMovieId();
        scheduleMapper.deleteById(scheduleId);
        syncMovieReleaseFromSchedules(movieId);
        return Result.success();
    }

    /**
     * 用该电影全部场次中最早的放映日期，同步电影表上映日期（与前台“上映”展示一致）。
     * 无场次时不改电影上映日期（保留后台手工维护的值）。
     */
    private void syncMovieReleaseFromSchedules(Long movieId) {
        if (movieId == null) return;
        Movie movie = movieMapper.selectById(movieId);
        if (movie == null) return;
        Schedule first = scheduleMapper.selectOne(
                new LambdaQueryWrapper<Schedule>()
                        .eq(Schedule::getMovieId, movieId)
                        .orderByAsc(Schedule::getShowTime)
                        .last("LIMIT 1")
        );
        if (first == null || first.getShowTime() == null) return;
        String releaseDay = first.getShowTime().toLocalDate().format(DateTimeFormatter.ISO_LOCAL_DATE);
        movie.setReleaseDate(releaseDay);
        movie.setStatus(resolveMovieStatusByRelease(movie.getStatus(), releaseDay));
        movieMapper.updateById(movie);
    }

    /**
     * 与系统管理员保存电影规则一致：上映日 &gt;= 今天+7 → 即将上映(2)，否则热映(1)；下架(3)不变。
     */
    private Integer resolveMovieStatusByRelease(Integer currentStatus, String releaseDayIso) {
        if (currentStatus != null && currentStatus == 3) return 3;
        try {
            LocalDate release = LocalDate.parse(releaseDayIso);
            LocalDate today = LocalDate.now();
            return !release.isBefore(today.plusDays(7)) ? 2 : 1;
        } catch (Exception e) {
            return currentStatus == null ? 1 : currentStatus;
        }
    }

    // -------------------- Orders（订单列表） --------------------

    @GetMapping("/{cinemaId}/orders")
    public Result<Map<String, Object>> listCinemaOrders(
            @RequestHeader("Authorization") String authorization,
            @PathVariable Long cinemaId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long movieId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize
    ) {
        requireManagedCinema(authorization, cinemaId);

        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getCinemaId, cinemaId);
        if (status != null) wrapper.eq(Order::getStatus, status);
        if (movieId != null) wrapper.eq(Order::getMovieId, movieId);
        wrapper.orderByDesc(Order::getCreateTime);

        Page<Order> p = new Page<>(page, pageSize);
        IPage<Order> iPage = orderMapper.selectPage(p, wrapper);

        List<Order> rows = new ArrayList<>(iPage.getRecords());
        rows.forEach(this::fillOrderNames);

        Map<String, Object> data = new HashMap<>();
        data.put("total", iPage.getTotal());
        data.put("rows", rows);
        return Result.success(data);
    }

    // -------------------- Refund Audit（退票审核） --------------------

    @GetMapping("/{cinemaId}/refunds/pending")
    public Result<List<Refund>> listPendingRefunds(
            @RequestHeader("Authorization") String authorization,
            @PathVariable Long cinemaId
    ) {
        requireManagedCinema(authorization, cinemaId);

        List<Refund> refunds = refundMapper.selectList(
                new LambdaQueryWrapper<Refund>()
                        .eq(Refund::getStatus, 0)
                        .orderByDesc(Refund::getApplyTime)
        );

        List<Refund> result = new ArrayList<>();
        for (Refund r : refunds) {
            Order order = orderMapper.selectById(r.getOrderId());
            if (order != null && Objects.equals(cinemaId, order.getCinemaId())) {
                result.add(r);
            }
        }
        return Result.success(result);
    }

    @PostMapping("/{cinemaId}/refunds/{refundId}/audit")
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> auditRefund(
            @RequestHeader("Authorization") String authorization,
            @PathVariable Long cinemaId,
            @PathVariable Long refundId,
            @RequestBody AuditRefundRequest req
    ) {
        requireManagedCinema(authorization, cinemaId);

        Refund refund = refundMapper.selectById(refundId);
        if (refund == null) throw new RuntimeException("退票申请不存在");
        if (!Objects.equals(refund.getStatus(), 0)) throw new RuntimeException("该申请已处理");

        Order order = orderMapper.selectById(refund.getOrderId());
        if (order == null) throw new RuntimeException("订单不存在");
        if (!Objects.equals(order.getCinemaId(), cinemaId)) throw new RuntimeException("无权审核此影院的申请");
        if (!Objects.equals(order.getStatus(), 2)) {
            throw new RuntimeException("订单不在退票审核状态，无法审核");
        }

        if (req.getDecision() == null) throw new RuntimeException("decision不能为空");
        if (req.getDecision() == 1) {
            // 通过
            refund.setStatus(1);
            refund.setAuditTime(LocalDateTime.now());
            refund.setRejectReason(null);

            // 通过后订单置为完成（schema/sql 示例里用 4-已完成）
            order.setStatus(4);
            int seatCount = seatCount(order.getSeats());
            if (seatCount > 0 && order.getScheduleId() != null) {
                scheduleMapper.update(
                        null,
                        new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Schedule>()
                                .eq(Schedule::getId, order.getScheduleId())
                                .setSql("available_seats = available_seats + " + seatCount)
                );
            }
        } else if (req.getDecision() == 2) {
            // 拒绝
            if (req.getRejectReason() == null || req.getRejectReason().isBlank()) {
                throw new RuntimeException("拒绝原因不能为空");
            }
            refund.setStatus(2);
            refund.setAuditTime(LocalDateTime.now());
            refund.setRejectReason(req.getRejectReason());

            // 拒绝后订单回到已支付
            order.setStatus(1);
        } else {
            throw new RuntimeException("decision必须为 1-通过 或 2-拒绝");
        }

        refundMapper.updateById(refund);
        orderMapper.updateById(order);

        return Result.success();
    }

    // -------------------- Helpers --------------------

    // -------------------- Stats（销售统计） --------------------

    /**
     * 本影院销售统计（按天汇总）
     */
    @GetMapping("/{cinemaId}/stats/sales")
    public Result<List<Map<String, Object>>> salesStats(
            @RequestHeader("Authorization") String authorization,
            @PathVariable Long cinemaId,
            @RequestParam String from,   // yyyy-MM-dd
            @RequestParam String to      // yyyy-MM-dd
    ) {
        requireManagedCinema(authorization, cinemaId);

        LocalDate fromDate = LocalDate.parse(from);
        LocalDate toDate = LocalDate.parse(to);
        LocalDateTime start = LocalDateTime.of(fromDate, LocalTime.MIN);
        LocalDateTime end = LocalDateTime.of(toDate, LocalTime.MAX);

        // 用 payTime != null + status in (1,2,4) 粗略认为是已支付/退款中/已完成（与系统管理员一致）
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getCinemaId, cinemaId)
                .between(Order::getPayTime, start, end)
                .in(Order::getStatus, 1, 2, 4);

        List<Order> orders = orderMapper.selectList(wrapper);

        Map<LocalDate, BigDecimal> sumByDay = new TreeMap<>();
        for (Order o : orders) {
            if (o.getPayTime() == null) continue;
            LocalDate day = o.getPayTime().toLocalDate();
            BigDecimal current = sumByDay.getOrDefault(day, BigDecimal.ZERO);
            sumByDay.put(day, current.add(o.getTotalAmount() == null ? BigDecimal.ZERO : o.getTotalAmount()));
        }

        List<Map<String, Object>> rows = new ArrayList<>();
        for (Map.Entry<LocalDate, BigDecimal> e : sumByDay.entrySet()) {
            Map<String, Object> r = new HashMap<>();
            r.put("day", e.getKey().toString());
            r.put("amount", e.getValue());
            rows.add(r);
        }
        return Result.success(rows);
    }

    private Cinema requireManagedCinema(String authorization, Long cinemaId) {
        jwtAuthService.requireRole(authorization, 2);
        Long userId = jwtAuthService.getUserId(authorization);

        Cinema cinema = cinemaMapper.selectById(cinemaId);
        if (cinema == null) throw new RuntimeException("影院不存在");
        if (cinema.getManagerId() == null || !cinema.getManagerId().equals(userId)) throw new RuntimeException("无权管理此影院");
        if (!Objects.equals(cinema.getStatus(), 1)) throw new RuntimeException("该影院尚未通过系统审核");
        return cinema;
    }

    private void fillScheduleNames(List<Schedule> schedules) {
        if (schedules == null || schedules.isEmpty()) return;
        // 简单逐条填充（演示用途，数据量不大时可接受）
        for (Schedule s : schedules) {
            if (s.getMovieId() != null) {
                Movie m = movieMapper.selectById(s.getMovieId());
                if (m != null) {
                    s.setMovieName(m.getName());
                    s.setMoviePoster(m.getPoster());
                }
            }
            if (s.getCinemaId() != null) {
                Cinema c = cinemaMapper.selectById(s.getCinemaId());
                if (c != null) s.setCinemaName(c.getName());
            }
            if (s.getHallId() != null) {
                Hall h = hallMapper.selectById(s.getHallId());
                if (h != null) s.setHallName(h.getName());
            }
        }
    }

    private void fillOrderNames(Order order) {
        if (order == null) return;
        if (order.getScheduleId() != null) {
            Schedule s = scheduleMapper.selectById(order.getScheduleId());
            if (s != null && s.getShowTime() != null) {
                order.setShowTime(s.getShowTime().toString().replace("T", " ").substring(0, 16));
            }
            if (s != null && s.getHallId() != null) {
                Hall h = hallMapper.selectById(s.getHallId());
                if (h != null) order.setHallName(h.getName());
            }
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

    private int seatCount(String seats) {
        if (seats == null || seats.isBlank()) return 0;
        int count = 0;
        for (String s : seats.split(",")) {
            if (s != null && !s.isBlank()) count++;
        }
        return count;
    }

    // -------------------- DTO --------------------

    @lombok.Data
    static class UpdateCinemaRequest {
        private String name;
        private String address;
        private String region;
        private String district;
        private String phone;
        private BigDecimal longitude;
        private BigDecimal latitude;
        private String facilities;
    }

    @lombok.Data
    static class CreateOrUpdateHallRequest {
        private String name;
        private Integer totalRows;
        private Integer totalCols;
        private Integer totalSeats;
        private String hallType;
        private String seatLayout;
        private Integer status;
    }

    @lombok.Data
    static class CreateOrUpdateScheduleRequest {
        private Long movieId;
        private Long hallId;
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime showTime;
        private String language;
        private String version;
        private BigDecimal price;
        private Integer totalSeats;
        private Integer availableSeats;
    }

    @lombok.Data
    static class AuditRefundRequest {
        /**
         * decision: 1-通过, 2-拒绝
         */
        private Integer decision;
        private String rejectReason;
    }

    @lombok.Data
    static class ApplyCinemaRequest {
        private String name;
        private String address;
        private String region;
        private String district;
        private String phone;
        private BigDecimal longitude;
        private BigDecimal latitude;
        private String facilities;
    }
}

