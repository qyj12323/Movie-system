package com.movie.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.common.Result;
import com.movie.entity.*;
import com.movie.mapper.*;
import com.movie.security.JwtAuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoUnit;
import java.time.temporal.ChronoField;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 系统管理员（role=3）后台接口：
 * - 用户启用/禁用
 * - 电影、资讯管理
 * - 影院审核
 * - 创建影院管理员并分配影院
 * - 销售统计（简化版：按天汇总）
 * - 运营数据概览（仪表盘）
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/system")
public class SystemAdminController {

    private final JwtAuthService jwtAuthService;
    private final UserMapper userMapper;
    private final MovieMapper movieMapper;
    private final NewsMapper newsMapper;
    private final CinemaMapper cinemaMapper;
    private final OrderMapper orderMapper;
    private final RefundMapper refundMapper;
    private final ScheduleMapper scheduleMapper;
    private final PasswordEncoder passwordEncoder;
    private static final DateTimeFormatter FLEX_DATE_FMT = new DateTimeFormatterBuilder()
            .appendValue(ChronoField.YEAR, 4)
            .appendLiteral('-')
            .appendValue(ChronoField.MONTH_OF_YEAR)
            .appendLiteral('-')
            .appendValue(ChronoField.DAY_OF_MONTH)
            .toFormatter();

    @GetMapping("/users")
    public Result<Map<String, Object>> listUsers(
            @RequestHeader("Authorization") String authorization,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer role,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        jwtAuthService.requireRole(authorization, 3);

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .orderByDesc(User::getCreateTime);
        if (keyword != null && !keyword.isBlank()) {
            wrapper.and(w -> w.like(User::getPhone, keyword).or().like(User::getNickname, keyword));
        }
        if (role != null) wrapper.eq(User::getRole, role);
        if (status != null) wrapper.eq(User::getStatus, status);

        Page<User> p = new Page<>(page, pageSize);
        IPage<User> iPage = userMapper.selectPage(p, wrapper);

        Map<String, Object> data = new HashMap<>();
        data.put("total", iPage.getTotal());
        data.put("rows", iPage.getRecords());
        return Result.success(data);
    }

    @PutMapping("/users/{userId}/status")
    public Result<Void> updateUserStatus(
            @RequestHeader("Authorization") String authorization,
            @PathVariable Long userId,
            @RequestBody UpdateStatusRequest req
    ) {
        jwtAuthService.requireRole(authorization, 3);
        User user = userMapper.selectById(userId);
        if (user == null) throw new RuntimeException("用户不存在");
        user.setStatus(req.getStatus());
        userMapper.updateById(user);
        return Result.success();
    }

    // -------------------- Movies（电影） --------------------

    @GetMapping("/movies")
    public Result<Map<String, Object>> listMovies(
            @RequestHeader("Authorization") String authorization,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        jwtAuthService.requireRole(authorization, 3);

        LambdaQueryWrapper<Movie> wrapper = new LambdaQueryWrapper<Movie>()
                .orderByDesc(Movie::getReleaseDate);

        if (keyword != null && !keyword.isBlank()) {
            wrapper.and(w -> w.like(Movie::getName, keyword)
                    .or().like(Movie::getDirector, keyword)
                    .or().like(Movie::getActors, keyword));
        }
        if (status != null) wrapper.eq(Movie::getStatus, status);
        if (type != null && !type.isBlank()) wrapper.like(Movie::getType, type);

        Page<Movie> p = new Page<>(page, pageSize);
        IPage<Movie> iPage = movieMapper.selectPage(p, wrapper);

        Map<String, Object> data = new HashMap<>();
        data.put("total", iPage.getTotal());
        data.put("rows", iPage.getRecords());
        return Result.success(data);
    }

    @PostMapping("/movies")
    public Result<Long> createMovie(
            @RequestHeader("Authorization") String authorization,
            @RequestBody CreateOrUpdateMovieRequest req
    ) {
        jwtAuthService.requireRole(authorization, 3);

        Movie m = new Movie();
        m.setName(req.getName());
        m.setPoster(req.getPoster());
        m.setType(req.getType());
        m.setDirector(req.getDirector());
        m.setActors(req.getActors());
        m.setDuration(req.getDuration());
        String normalizedReleaseDate = normalizeReleaseDate(req.getReleaseDate());
        m.setReleaseDate(normalizedReleaseDate);
        m.setRating(req.getRating());
        m.setIntro(req.getIntro());
        m.setTrailerUrl(req.getTrailerUrl());
        m.setStatus(resolveMovieStatus(req.getStatus(), normalizedReleaseDate));
        movieMapper.insert(m);

        return Result.success(m.getId());
    }

    @PutMapping("/movies/{movieId}")
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> updateMovie(
            @RequestHeader("Authorization") String authorization,
            @PathVariable Long movieId,
            @RequestBody CreateOrUpdateMovieRequest req
    ) {
        jwtAuthService.requireRole(authorization, 3);
        Movie m = movieMapper.selectById(movieId);
        if (m == null) throw new RuntimeException("电影不存在");

        if (req.getName() != null) m.setName(req.getName());
        if (req.getPoster() != null) m.setPoster(req.getPoster());
        if (req.getType() != null) m.setType(req.getType());
        if (req.getDirector() != null) m.setDirector(req.getDirector());
        if (req.getActors() != null) m.setActors(req.getActors());
        if (req.getDuration() != null) m.setDuration(req.getDuration());
        if (req.getReleaseDate() != null) m.setReleaseDate(normalizeReleaseDate(req.getReleaseDate()));
        if (req.getRating() != null) m.setRating(req.getRating());
        if (req.getIntro() != null) m.setIntro(req.getIntro());
        if (req.getTrailerUrl() != null) m.setTrailerUrl(req.getTrailerUrl());
        Integer finalStatus = resolveMovieStatus(
                req.getStatus() != null ? req.getStatus() : m.getStatus(),
                req.getReleaseDate() != null ? req.getReleaseDate() : m.getReleaseDate()
        );
        Integer oldStatus = m.getStatus();
        m.setStatus(finalStatus);

        movieMapper.updateById(m);
        if (Objects.equals(oldStatus, 3) && Objects.equals(finalStatus, 1)) {
            // 下架后重新上架为热映：清理历史排期，后续重新排期时视为“新片”重新售座
            scheduleMapper.delete(new LambdaQueryWrapper<Schedule>().eq(Schedule::getMovieId, movieId));
        }
        return Result.success();
    }

    @DeleteMapping("/movies/{movieId}")
    public Result<Void> deleteMovie(
            @RequestHeader("Authorization") String authorization,
            @PathVariable Long movieId
    ) {
        jwtAuthService.requireRole(authorization, 3);
        movieMapper.deleteById(movieId);
        return Result.success();
    }

    // -------------------- News（资讯） --------------------

    @GetMapping("/news")
    public Result<Map<String, Object>> listNews(
            @RequestHeader("Authorization") String authorization,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        jwtAuthService.requireRole(authorization, 3);

        LambdaQueryWrapper<News> wrapper = new LambdaQueryWrapper<News>()
                .orderByDesc(News::getPublishTime);
        if (keyword != null && !keyword.isBlank()) wrapper.like(News::getTitle, keyword);
        if (category != null && !category.isBlank()) wrapper.eq(News::getCategory, category);
        if (status != null) wrapper.eq(News::getStatus, status);

        Page<News> p = new Page<>(page, pageSize);
        IPage<News> iPage = newsMapper.selectPage(p, wrapper);

        Map<String, Object> data = new HashMap<>();
        data.put("total", iPage.getTotal());
        data.put("rows", iPage.getRecords());
        return Result.success(data);
    }

    @PostMapping("/news")
    public Result<Long> createNews(
            @RequestHeader("Authorization") String authorization,
            @RequestBody CreateOrUpdateNewsRequest req
    ) {
        jwtAuthService.requireRole(authorization, 3);

        News n = new News();
        n.setTitle(req.getTitle());
        n.setCover(req.getCover());
        n.setCategory(req.getCategory());
        n.setSummary(req.getSummary());
        n.setContent(req.getContent());
        n.setViewCount(0);
        n.setStatus(req.getStatus() == null ? 1 : req.getStatus());
        n.setPublishTime(req.getPublishTime() == null ? (n.getStatus() == 1 ? LocalDateTime.now() : null) : req.getPublishTime());
        newsMapper.insert(n);
        return Result.success(n.getId());
    }

    @PutMapping("/news/{newsId}")
    public Result<Void> updateNews(
            @RequestHeader("Authorization") String authorization,
            @PathVariable Long newsId,
            @RequestBody CreateOrUpdateNewsRequest req
    ) {
        jwtAuthService.requireRole(authorization, 3);
        News n = newsMapper.selectById(newsId);
        if (n == null) throw new RuntimeException("资讯不存在");

        if (req.getTitle() != null) n.setTitle(req.getTitle());
        if (req.getCover() != null) n.setCover(req.getCover());
        if (req.getCategory() != null) n.setCategory(req.getCategory());
        if (req.getSummary() != null) n.setSummary(req.getSummary());
        if (req.getContent() != null) n.setContent(req.getContent());
        if (req.getStatus() != null) n.setStatus(req.getStatus());

        // publishTime：当发布状态为 1 时，如果未传则用当前时间
        if (req.getPublishTime() != null) {
            n.setPublishTime(req.getPublishTime());
        } else if (n.getStatus() != null && n.getStatus() == 1 && n.getPublishTime() == null) {
            n.setPublishTime(LocalDateTime.now());
        }

        newsMapper.updateById(n);
        return Result.success();
    }

    @DeleteMapping("/news/{newsId}")
    public Result<Void> deleteNews(
            @RequestHeader("Authorization") String authorization,
            @PathVariable Long newsId
    ) {
        jwtAuthService.requireRole(authorization, 3);
        newsMapper.deleteById(newsId);
        return Result.success();
    }

    // -------------------- Cinema（影院审核） --------------------

    @GetMapping("/cinemas/pending")
    public Result<Map<String, Object>> listPendingCinemas(
            @RequestHeader("Authorization") String authorization,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        jwtAuthService.requireRole(authorization, 3);

        LambdaQueryWrapper<Cinema> wrapper = new LambdaQueryWrapper<Cinema>()
                .orderByDesc(Cinema::getId);
        if (status != null) {
            wrapper.eq(Cinema::getStatus, status);
        }
        if (keyword != null && !keyword.isBlank()) {
            wrapper.and(w -> w.like(Cinema::getName, keyword).or().like(Cinema::getAddress, keyword));
        }
        Page<Cinema> p = new Page<>(page, pageSize);
        IPage<Cinema> iPage = cinemaMapper.selectPage(p, wrapper);

        Map<String, Object> data = new HashMap<>();
        data.put("rows", iPage.getRecords());
        data.put("total", iPage.getTotal());
        return Result.success(data);
    }

    @PostMapping("/cinemas/{cinemaId}/audit")
    public Result<Void> auditCinema(
            @RequestHeader("Authorization") String authorization,
            @PathVariable Long cinemaId,
            @RequestBody AuditCinemaRequest req
    ) {
        jwtAuthService.requireRole(authorization, 3);

        Cinema cinema = cinemaMapper.selectById(cinemaId);
        if (cinema == null) throw new RuntimeException("影院不存在");

        if (req.getDecision() == null || (req.getDecision() != 1 && req.getDecision() != 2)) {
            throw new RuntimeException("decision必须为 1-通过 或 2-拒绝");
        }
        if (req.getDecision() == 1) {
            cinema.setStatus(1);
            cinema.setRejectReason(null);
        } else {
            String rejectReason = req.getRejectReason() == null ? "" : req.getRejectReason().trim();
            if (rejectReason.isEmpty()) throw new RuntimeException("拒绝原因不能为空");
            cinema.setStatus(2);
            cinema.setRejectReason(rejectReason);
        }

        // 纯审核：仅修改影院审核状态，不在此处创建/绑定影院管理员账号。

        cinemaMapper.updateById(cinema);
        return Result.success();
    }

    @PostMapping("/cinema-admins")
    public Result<Long> createCinemaAdminAndAssign(
            @RequestHeader("Authorization") String authorization,
            @RequestBody CreateCinemaAdminRequest req
    ) {
        jwtAuthService.requireRole(authorization, 3);

        if (req.getCinemaId() == null) throw new RuntimeException("cinemaId不能为空");
        if (req.getPhone() == null || req.getPhone().isBlank()) throw new RuntimeException("phone不能为空");

        Cinema cinema = cinemaMapper.selectById(req.getCinemaId());
        if (cinema == null) throw new RuntimeException("影院不存在");

        User manager = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getPhone, req.getPhone()));
        if (manager == null) {
            manager = new User();
            manager.setPhone(req.getPhone());
            manager.setPassword(passwordEncoder.encode(req.getPassword() == null ? "123456" : req.getPassword()));
            manager.setNickname(req.getNickname() == null ? "影院管理员" : req.getNickname());
            manager.setRole(2);
            manager.setStatus(1);
            userMapper.insert(manager);
        } else {
            manager.setPassword(passwordEncoder.encode(req.getPassword() == null ? "123456" : req.getPassword()));
            manager.setNickname(req.getNickname() == null ? manager.getNickname() : req.getNickname());
            manager.setRole(2);
            manager.setStatus(1);
            userMapper.updateById(manager);
        }

        cinema.setManagerId(manager.getId());
        // 给个默认：影院直接置为审核通过（你也可以改成由审核接口控制）
        if (cinema.getStatus() == null || cinema.getStatus() != 1) cinema.setStatus(1);
        cinemaMapper.updateById(cinema);

        return Result.success(manager.getId());
    }

    // -------------------- Simple Stats（简化销售统计） --------------------

    @GetMapping("/stats/sales")
    public Result<List<Map<String, Object>>> salesStats(
            @RequestHeader("Authorization") String authorization,
            @RequestParam(required = false) Long cinemaId,
            @RequestParam String from,   // yyyy-MM-dd
            @RequestParam String to      // yyyy-MM-dd
    ) {
        jwtAuthService.requireRole(authorization, 3);

        LocalDate fromDate = LocalDate.parse(from);
        LocalDate toDate = LocalDate.parse(to);
        LocalDateTime start = LocalDateTime.of(fromDate, LocalTime.MIN);
        LocalDateTime end = LocalDateTime.of(toDate, LocalTime.MAX);

        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .between(Order::getPayTime, start, end);

        if (cinemaId != null) wrapper.eq(Order::getCinemaId, cinemaId);

        // 用 payTime != null + status in (1,2,4) 粗略认为是已支付/退款审核中/已完成（含退票通过）
        wrapper.in(Order::getStatus, 1, 2, 4);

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

    /**
     * 全站运营数据概览（仪表盘）
     */
    @GetMapping("/stats/overview")
    public Result<Map<String, Object>> overview(
            @RequestHeader("Authorization") String authorization,
            @RequestParam String from,   // yyyy-MM-dd
            @RequestParam String to      // yyyy-MM-dd
    ) {
        jwtAuthService.requireRole(authorization, 3);

        LocalDate fromDate = LocalDate.parse(from);
        LocalDate toDate = LocalDate.parse(to);
        LocalDateTime start = LocalDateTime.of(fromDate, LocalTime.MIN);
        LocalDateTime end = LocalDateTime.of(toDate, LocalTime.MAX);

        Map<String, Object> current = computeOverview(start, end);

        // 环比：上一周期（同天数）
        long days = ChronoUnit.DAYS.between(fromDate, toDate) + 1;
        LocalDate prevTo = fromDate.minusDays(1);
        LocalDate prevFrom = prevTo.minusDays(days - 1);
        LocalDateTime prevStart = LocalDateTime.of(prevFrom, LocalTime.MIN);
        LocalDateTime prevEnd = LocalDateTime.of(prevTo, LocalTime.MAX);
        Map<String, Object> prev = computeOverview(prevStart, prevEnd);

        Map<String, Object> data = new HashMap<>(current);
        data.put("prev", prev);
        data.put("compareDays", days);
        data.put("prevFrom", prevFrom.toString());
        data.put("prevTo", prevTo.toString());

        // 计算环比（百分比变化）
        data.put("delta", buildDelta(current, prev));
        return Result.success(data);
    }

    private Map<String, Object> computeOverview(LocalDateTime start, LocalDateTime end) {
        // 订单口径（支付）：payTime != null + status in (1,2,4)
        List<Order> paidOrders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>()
                        .between(Order::getPayTime, start, end)
                        .in(Order::getStatus, 1, 2, 4)
        );

        // 订单口径（创建）：用于转化率分母
        Long createdOrderCount = orderMapper.selectCount(
                new LambdaQueryWrapper<Order>()
                        .between(Order::getCreateTime, start, end)
        );

        // 退款口径：按申请时间统计（更符合“退票数”）
        Long refundCount = refundMapper.selectCount(
                new LambdaQueryWrapper<Refund>()
                        .between(Refund::getApplyTime, start, end)
        );

        // 新增用户：按创建时间
        Long newUserCount = userMapper.selectCount(
                new LambdaQueryWrapper<User>()
                        .between(User::getCreateTime, start, end)
        );

        int paidOrderCount = paidOrders.size();
        double totalAmount = paidOrders.stream()
                .map(Order::getTotalAmount)
                .filter(Objects::nonNull)
                .mapToDouble(v -> v.doubleValue())
                .sum();
        long activeUsers = paidOrders.stream()
                .map(Order::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .count();

        double payConversionRate = safeRate(paidOrderCount, createdOrderCount == null ? 0 : createdOrderCount);
        double refundRate = safeRate(refundCount == null ? 0 : refundCount, paidOrderCount);

        // Top 影院 / 电影（按销售额）
        Map<Long, Double> cinemaSum = new HashMap<>();
        Map<Long, Double> movieSum = new HashMap<>();
        for (Order o : paidOrders) {
            double amt = o.getTotalAmount() == null ? 0d : o.getTotalAmount().doubleValue();
            if (o.getCinemaId() != null) cinemaSum.put(o.getCinemaId(), cinemaSum.getOrDefault(o.getCinemaId(), 0d) + amt);
            if (o.getMovieId() != null) movieSum.put(o.getMovieId(), movieSum.getOrDefault(o.getMovieId(), 0d) + amt);
        }

        List<Long> topCinemaIds = cinemaSum.entrySet().stream()
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .limit(5)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        List<Long> topMovieIds = movieSum.entrySet().stream()
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .limit(5)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        Map<Long, String> cinemaNameMap = new HashMap<>();
        if (!topCinemaIds.isEmpty()) {
            cinemaMapper.selectBatchIds(topCinemaIds).forEach(c -> cinemaNameMap.put(c.getId(), c.getName()));
        }
        Map<Long, String> movieNameMap = new HashMap<>();
        if (!topMovieIds.isEmpty()) {
            movieMapper.selectBatchIds(topMovieIds).forEach(m -> movieNameMap.put(m.getId(), m.getName()));
        }

        List<Map<String, Object>> topCinemas = topCinemaIds.stream().map(id -> {
            Map<String, Object> r = new HashMap<>();
            r.put("id", id);
            r.put("name", cinemaNameMap.getOrDefault(id, String.valueOf(id)));
            r.put("amount", cinemaSum.getOrDefault(id, 0d));
            return r;
        }).collect(Collectors.toList());

        List<Map<String, Object>> topMovies = topMovieIds.stream().map(id -> {
            Map<String, Object> r = new HashMap<>();
            r.put("id", id);
            r.put("name", movieNameMap.getOrDefault(id, String.valueOf(id)));
            r.put("amount", movieSum.getOrDefault(id, 0d));
            return r;
        }).collect(Collectors.toList());

        Map<String, Object> data = new HashMap<>();
        data.put("createdOrderCount", createdOrderCount == null ? 0 : createdOrderCount);
        data.put("orderCount", paidOrderCount);
        data.put("totalAmount", totalAmount);
        data.put("refundCount", refundCount == null ? 0 : refundCount);
        data.put("activeUsers", activeUsers);
        data.put("newUsers", newUserCount == null ? 0 : newUserCount);
        data.put("payConversionRate", payConversionRate);
        data.put("refundRate", refundRate);
        data.put("topCinemas", topCinemas);
        data.put("topMovies", topMovies);
        return data;
    }

    private double safeRate(long numerator, long denominator) {
        if (denominator <= 0) return 0d;
        return Math.max(0d, Math.min(1d, (double) numerator / (double) denominator));
    }

    private Map<String, Object> buildDelta(Map<String, Object> cur, Map<String, Object> prev) {
        Map<String, Object> d = new HashMap<>();
        d.put("totalAmount", deltaPct(toDouble(cur.get("totalAmount")), toDouble(prev.get("totalAmount"))));
        d.put("orderCount", deltaPct(toDouble(cur.get("orderCount")), toDouble(prev.get("orderCount"))));
        d.put("refundCount", deltaPct(toDouble(cur.get("refundCount")), toDouble(prev.get("refundCount"))));
        d.put("activeUsers", deltaPct(toDouble(cur.get("activeUsers")), toDouble(prev.get("activeUsers"))));
        d.put("newUsers", deltaPct(toDouble(cur.get("newUsers")), toDouble(prev.get("newUsers"))));
        d.put("payConversionRate", deltaPct(toDouble(cur.get("payConversionRate")), toDouble(prev.get("payConversionRate"))));
        d.put("refundRate", deltaPct(toDouble(cur.get("refundRate")), toDouble(prev.get("refundRate"))));
        return d;
    }

    private double toDouble(Object v) {
        if (v == null) return 0d;
        if (v instanceof Number) return ((Number) v).doubleValue();
        try {
            return Double.parseDouble(String.valueOf(v));
        } catch (Exception e) {
            return 0d;
        }
    }

    /**
     * 环比变化：\((cur-prev)/prev\)。prev=0 时：cur=0 -> 0，否则按 1（+100%）处理避免无穷大。
     */
    private double deltaPct(double cur, double prev) {
        if (prev == 0d) return cur == 0d ? 0d : 1d;
        return (cur - prev) / prev;
    }

    // -------------------- DTO --------------------

    @lombok.Data
    static class UpdateStatusRequest {
        /**
         * 1-启用 / 0-禁用
         */
        private Integer status;
    }

    @lombok.Data
    static class CreateOrUpdateMovieRequest {
        private String name;
        private String poster;
        private String type;
        private String director;
        private String actors;
        private Integer duration;
        private String releaseDate;
        private BigDecimal rating;
        private String intro;
        private String trailerUrl;
        private Integer status;
    }

    @lombok.Data
    static class CreateOrUpdateNewsRequest {
        private String title;
        private String cover;
        private String category;
        private String summary;
        private String content;
        private Integer status;
        private LocalDateTime publishTime;
    }

    @lombok.Data
    static class AuditCinemaRequest {
        /**
         * decision: 1-通过, 2-拒绝
         */
        private Integer decision;
        private String rejectReason;
    }

    @lombok.Data
    static class CreateCinemaAdminRequest {
        private Long cinemaId;
        private String phone;
        private String password;
        private String nickname;
    }

    /**
     * 统一电影状态规则：
     * - 下架(3)保持不变
     * - 上映日期 >= 今天+7天：归为即将上映(2)
     * - 其余归为热映(1)
     * - 日期无法解析时，沿用传入状态（空则默认1）
     */
    private Integer resolveMovieStatus(Integer requestedStatus, String releaseDateRaw) {
        Integer base = requestedStatus == null ? 1 : requestedStatus;
        if (base == 3) return 3;
        if (releaseDateRaw == null || releaseDateRaw.isBlank()) return base;
        try {
            String normalized = normalizeReleaseDate(releaseDateRaw);
            LocalDate release = LocalDate.parse(normalized, FLEX_DATE_FMT);
            LocalDate today = LocalDate.now();
            return !release.isBefore(today.plusDays(7)) ? 2 : 1;
        } catch (Exception ignored) {
            return base;
        }
    }

    private String normalizeReleaseDate(String raw) {
        if (raw == null) return null;
        String firstPart = raw.trim();
        int spaceIdx = firstPart.indexOf(' ');
        if (spaceIdx > 0) firstPart = firstPart.substring(0, spaceIdx);
        int tIdx = firstPart.indexOf('T');
        if (tIdx > 0) firstPart = firstPart.substring(0, tIdx);
        firstPart = firstPart
                .replace('/', '-')
                .replace('.', '-')
                .replace("年", "-")
                .replace("月", "-")
                .replace("日", "");
        firstPart = firstPart.replaceAll("-+", "-");
        if (firstPart.endsWith("-")) firstPart = firstPart.substring(0, firstPart.length() - 1);
        return firstPart;
    }
}

