package com.movie.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.movie.entity.Movie;
import com.movie.entity.MovieWish;
import com.movie.entity.Order;
import com.movie.entity.Schedule;
import com.movie.mapper.MovieMapper;
import com.movie.mapper.MovieWishMapper;
import com.movie.mapper.OrderMapper;
import com.movie.mapper.ScheduleMapper;
import com.movie.service.MovieService;
import jakarta.annotation.Resource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class MovieServiceImpl extends ServiceImpl<MovieMapper, Movie> implements MovieService {

    @Resource
    private ScheduleMapper scheduleMapper;
    @Resource
    private MovieWishMapper movieWishMapper;
    @Resource
    private OrderMapper orderMapper;

    private static final DateTimeFormatter FLEX_DATE_FMT = new DateTimeFormatterBuilder()
            .appendValue(ChronoField.YEAR, 4)
            .appendLiteral('-')
            .appendValue(ChronoField.MONTH_OF_YEAR)
            .appendLiteral('-')
            .appendValue(ChronoField.DAY_OF_MONTH)
            .toFormatter();

    @Override
    public Page<Movie> getMovieList(String keyword, Integer status, String type, Boolean sortByWish, Integer page, Integer pageSize) {
        Page<Movie> pageInfo = new Page<>(page, pageSize);

        LambdaQueryWrapper<Movie> wrapper = new LambdaQueryWrapper<>();

        // 关键词搜索
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(w -> w.like(Movie::getName, keyword)
                    .or().like(Movie::getDirector, keyword)
                    .or().like(Movie::getActors, keyword));
        }

        // 类型筛选
        if (StrUtil.isNotBlank(type)) {
            wrapper.like(Movie::getType, type);
        }

        // status=1/2 用 Java 统一分类，避免数据库日期格式差异导致误筛
        if (status != null && (status == 1 || status == 2)) {
            wrapper.in(Movie::getStatus, 1, 2);
            wrapper.orderByDesc(Movie::getReleaseDate);

            List<Movie> all = list(wrapper);
            Map<Long, LocalDate> scheduleFirstDay = minScheduleDayByMovieId(
                    all.stream().map(Movie::getId).filter(Objects::nonNull).collect(Collectors.toList()));
            all.forEach(m -> fillDynamicFlags(m, scheduleFirstDay));
            fillEngagementStats(all);

            List<Movie> filtered = all.stream()
                    .filter(m -> m.getEffectiveStatus() != null && m.getEffectiveStatus().equals(status))
                    .collect(Collectors.toList());

            if (Boolean.TRUE.equals(sortByWish) && status == 2) {
                filtered.sort((a, b) -> {
                    long aw = a.getWishCount() == null ? 0L : a.getWishCount();
                    long bw = b.getWishCount() == null ? 0L : b.getWishCount();
                    int byWish = Long.compare(bw, aw);
                    if (byWish != 0) return byWish;
                    String ar = a.getReleaseDate();
                    String br = b.getReleaseDate();
                    if (ar == null && br == null) return 0;
                    if (ar == null) return 1;
                    if (br == null) return -1;
                    return br.compareTo(ar);
                });
            } else {
                filtered.sort(Comparator.comparing(Movie::getReleaseDate, Comparator.nullsLast(String::compareTo)).reversed());
            }

            long total = filtered.size();
            int from = Math.max(0, (page - 1) * pageSize);
            int to = Math.min(filtered.size(), from + pageSize);
            List<Movie> rows = from >= to ? List.of() : filtered.subList(from, to);

            pageInfo.setTotal(total);
            pageInfo.setRecords(rows);
            return pageInfo;
        }

        // 其他状态沿用数据库筛选
        if (status != null) {
            wrapper.eq(Movie::getStatus, status);
        }

        // 按上映日期倒序
        wrapper.orderByDesc(Movie::getReleaseDate);

        Page<Movie> result = page(pageInfo, wrapper);
        Map<Long, LocalDate> scheduleFirstDay = minScheduleDayByMovieId(
                result.getRecords().stream().map(Movie::getId).filter(Objects::nonNull).collect(Collectors.toList()));
        result.getRecords().forEach(m -> fillDynamicFlags(m, scheduleFirstDay));
        fillEngagementStats(result.getRecords());
        return result;
    }

    @Override
    public Page<Movie> getUserWishedMovies(Long userId, Integer page, Integer pageSize) {
        Page<Movie> result = new Page<>(page, pageSize);
        if (userId == null) {
            result.setTotal(0);
            result.setRecords(List.of());
            return result;
        }

        Page<MovieWish> wishPage = movieWishMapper.selectPage(
                new Page<>(page, pageSize),
                new LambdaQueryWrapper<MovieWish>()
                        .eq(MovieWish::getUserId, userId)
                        .orderByDesc(MovieWish::getCreateTime)
        );
        List<Long> movieIds = wishPage.getRecords().stream()
                .map(MovieWish::getMovieId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (movieIds.isEmpty()) {
            result.setTotal(wishPage.getTotal());
            result.setRecords(List.of());
            return result;
        }

        List<Movie> movies = listByIds(movieIds);
        Map<Long, Movie> byId = movies.stream()
                .filter(m -> m.getId() != null)
                .collect(Collectors.toMap(Movie::getId, m -> m));
        List<Movie> ordered = movieIds.stream()
                .map(byId::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        Map<Long, LocalDate> scheduleFirstDay = minScheduleDayByMovieId(movieIds);
        ordered.forEach(m -> {
            fillDynamicFlags(m, scheduleFirstDay);
            m.setWished(true);
        });
        fillEngagementStats(ordered);

        result.setTotal(wishPage.getTotal());
        result.setRecords(ordered);
        return result;
    }

    @Override
    public Movie getById(java.io.Serializable id) {
        Movie m = super.getById(id);
        if (m != null) {
            Map<Long, LocalDate> map = minScheduleDayByMovieId(Collections.singletonList(m.getId()));
            fillDynamicFlags(m, map);
            fillEngagementStats(Collections.singletonList(m));
        }
        return m;
    }

    private void fillDynamicFlags(Page<Movie> page) {
        if (page == null || page.getRecords() == null) return;
        Map<Long, LocalDate> scheduleFirstDay = minScheduleDayByMovieId(
                page.getRecords().stream().map(Movie::getId).filter(Objects::nonNull).collect(Collectors.toList()));
        page.getRecords().forEach(m -> fillDynamicFlags(m, scheduleFirstDay));
    }

    /**
     * 分类优先依据排期：该电影所有场次中最早的放映日（show_time 取日期部分）。
     * 无排期时回退到 movie.release_date；再不行回退数据库 status。
     * 规则：排期日 &gt;= 今天+7 → 即将上映；否则正在热映（可购票与热映一致）。
     */
    private void fillDynamicFlags(Movie m, Map<Long, LocalDate> scheduleFirstDayByMovieId) {
        if (m == null) return;
        try {
            if (m.getStatus() != null && m.getStatus() == 3) {
                m.setCanBuy(false);
                m.setEffectiveStatus(3);
                return;
            }

            LocalDate anchor = null;
            if (scheduleFirstDayByMovieId != null && m.getId() != null) {
                anchor = scheduleFirstDayByMovieId.get(m.getId());
            }
            if (anchor == null && StrUtil.isNotBlank(m.getReleaseDate())) {
                String normalized = normalizeReleaseDate(m.getReleaseDate());
                anchor = LocalDate.parse(normalized, FLEX_DATE_FMT);
            }

            boolean inHotWindow;
            if (anchor != null) {
                LocalDate today = LocalDate.now();
                inHotWindow = anchor.isBefore(today.plusDays(7));
            } else {
                inHotWindow = m.getStatus() != null && m.getStatus() == 1;
            }

            m.setCanBuy(inHotWindow);
            m.setEffectiveStatus(inHotWindow ? 1 : 2);
        } catch (Exception ignored) {
            boolean fallbackHot = m.getStatus() != null && m.getStatus() == 1;
            m.setCanBuy(fallbackHot);
            m.setEffectiveStatus(fallbackHot ? 1 : (m.getStatus() == null ? 2 : m.getStatus()));
        }
    }

    private Map<Long, LocalDate> minScheduleDayByMovieId(Collection<Long> movieIds) {
        if (movieIds == null || movieIds.isEmpty()) return Collections.emptyMap();
        List<Long> ids = movieIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (ids.isEmpty()) return Collections.emptyMap();
        List<Schedule> rows = scheduleMapper.selectList(
                new LambdaQueryWrapper<Schedule>().in(Schedule::getMovieId, ids));
        Map<Long, LocalDate> map = new HashMap<>();
        for (Schedule s : rows) {
            if (s.getMovieId() == null || s.getShowTime() == null) continue;
            LocalDate d = s.getShowTime().toLocalDate();
            map.merge(s.getMovieId(), d, (a, b) -> a.isBefore(b) ? a : b);
        }
        return map;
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

    private void fillEngagementStats(List<Movie> movies) {
        if (movies == null || movies.isEmpty()) return;
        List<Long> ids = movies.stream().map(Movie::getId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (ids.isEmpty()) return;

        Map<Long, Long> wishByMovie = queryWishCountByMovieId(ids);
        Map<Long, Long> paidCountByMovie = queryPaidOrderCountByMovieId(ids);
        Map<Long, BigDecimal> boxOfficeByMovie = queryPaidBoxOfficeByMovieId(ids);

        for (Movie m : movies) {
            Long movieId = m.getId();
            long wishedCount = wishByMovie.getOrDefault(movieId, 0L);
            long paidCount = paidCountByMovie.getOrDefault(movieId, 0L);
            long wishCount = wishedCount + paidCount;
            m.setWishCount(wishCount);
            m.setBoxOffice(boxOfficeByMovie.get(movieId));
        }
    }

    private Map<Long, Long> queryWishCountByMovieId(List<Long> movieIds) {
        if (movieIds == null || movieIds.isEmpty()) return Collections.emptyMap();
        List<Map<String, Object>> rows = movieWishMapper.selectMaps(
                new QueryWrapper<MovieWish>()
                        .select("movie_id", "COUNT(*) AS cnt")
                        .in("movie_id", movieIds)
                        .groupBy("movie_id")
        );
        Map<Long, Long> map = new HashMap<>();
        for (Map<String, Object> row : rows) {
            Long movieId = toLong(row.get("movie_id"));
            Long cnt = toLong(row.get("cnt"));
            if (movieId != null && cnt != null) {
                map.put(movieId, cnt);
            }
        }
        return map;
    }

    @Override
    public void markWish(Long movieId, Long userId) {
        if (movieId == null || userId == null) {
            throw new RuntimeException("参数错误");
        }
        Movie movie = getById(movieId);
        if (movie == null || (movie.getStatus() != null && movie.getStatus() == 3)) {
            throw new RuntimeException("电影不存在或已下架");
        }
        try {
            movieWishMapper.upsertWish(movieId, userId);
        } catch (DuplicateKeyException ignored) {
            // 并发重复点击时命中唯一索引，按“已想看”处理，保持接口幂等
        }
    }

    @Override
    public boolean unmarkWish(Long movieId, Long userId) {
        if (movieId == null || userId == null) {
            throw new RuntimeException("参数错误");
        }
        int affected = movieWishMapper.cancelWish(movieId, userId);
        return affected > 0;
    }

    @Override
    public boolean hasWished(Long movieId, Long userId) {
        if (movieId == null || userId == null) return false;
        return movieWishMapper.selectCount(new LambdaQueryWrapper<MovieWish>()
                .eq(MovieWish::getMovieId, movieId)
                .eq(MovieWish::getUserId, userId)) > 0;
    }

    private Map<Long, Long> queryPaidOrderCountByMovieId(List<Long> movieIds) {
        if (movieIds == null || movieIds.isEmpty()) return Collections.emptyMap();
        List<Map<String, Object>> rows = orderMapper.selectMaps(
                new QueryWrapper<Order>()
                        .select("movie_id", "COUNT(*) AS cnt")
                        .eq("status", 1)
                        .in("movie_id", movieIds)
                        .groupBy("movie_id")
        );
        Map<Long, Long> map = new HashMap<>();
        for (Map<String, Object> row : rows) {
            Long movieId = toLong(row.get("movie_id"));
            Long cnt = toLong(row.get("cnt"));
            if (movieId != null && cnt != null) {
                map.put(movieId, cnt);
            }
        }
        return map;
    }

    private Map<Long, BigDecimal> queryPaidBoxOfficeByMovieId(List<Long> movieIds) {
        if (movieIds == null || movieIds.isEmpty()) return Collections.emptyMap();
        List<Map<String, Object>> rows = orderMapper.selectMaps(
                new QueryWrapper<Order>()
                        .select("movie_id", "SUM(total_amount) AS total_box_office")
                        .eq("status", 1)
                        .in("movie_id", movieIds)
                        .groupBy("movie_id")
        );
        Map<Long, BigDecimal> map = new HashMap<>();
        for (Map<String, Object> row : rows) {
            Long movieId = toLong(row.get("movie_id"));
            BigDecimal sum = toBigDecimal(row.get("total_box_office"));
            if (movieId != null && sum != null) {
                map.put(movieId, sum);
            }
        }
        return map;
    }

    private Long toLong(Object val) {
        if (val == null) return null;
        if (val instanceof Number n) return n.longValue();
        try {
            return Long.parseLong(String.valueOf(val));
        } catch (Exception ignored) {
            return null;
        }
    }

    private BigDecimal toBigDecimal(Object val) {
        if (val == null) return null;
        if (val instanceof BigDecimal bd) return bd;
        if (val instanceof Number n) return BigDecimal.valueOf(n.doubleValue());
        try {
            return new BigDecimal(String.valueOf(val));
        } catch (Exception ignored) {
            return null;
        }
    }
}
