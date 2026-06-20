package com.movie.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.movie.entity.Cinema;
import com.movie.entity.Hall;
import com.movie.entity.Movie;
import com.movie.entity.Schedule;
import com.movie.mapper.CinemaMapper;
import com.movie.mapper.HallMapper;
import com.movie.mapper.MovieMapper;
import com.movie.mapper.ScheduleMapper;
import com.movie.service.ScheduleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class ScheduleServiceImpl extends ServiceImpl<ScheduleMapper, Schedule> implements ScheduleService {

    private final MovieMapper movieMapper;
    private final CinemaMapper cinemaMapper;
    private final HallMapper hallMapper;

    private void fillNames(Schedule s) {
        if (s.getMovieId() != null) {
            Movie m = movieMapper.selectById(s.getMovieId());
            if (m != null) {
                s.setMovieName(m.getName());
                s.setMoviePoster(m.getPoster());
                s.setMovieReleaseDate(m.getReleaseDate());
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

    @Override
    public Page<Schedule> getScheduleList(Long movieId, Long cinemaId, String date, Integer page, Integer pageSize) {
        Page<Schedule> pageInfo = new Page<>(page, pageSize);
        
        LambdaQueryWrapper<Schedule> wrapper = new LambdaQueryWrapper<>();
        if (movieId != null) wrapper.eq(Schedule::getMovieId, movieId);
        if (cinemaId != null) wrapper.eq(Schedule::getCinemaId, cinemaId);
        
        if (StrUtil.isNotBlank(date)) {
            LocalDate localDate = LocalDate.parse(date, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            wrapper.between(Schedule::getShowTime,
                LocalDateTime.of(localDate, LocalTime.MIN),
                LocalDateTime.of(localDate, LocalTime.MAX));
        } else {
            // 用数据库时间筛选，避免应用服务器时间/时区不一致导致“始终无可购票场次”
            wrapper.apply("show_time >= NOW()");
        }
        
        wrapper.orderByAsc(Schedule::getShowTime);
        page(pageInfo, wrapper);
        pageInfo.getRecords().forEach(this::fillNames);
        return pageInfo;
    }

    @Override
    public Schedule getById(java.io.Serializable id) {
        Schedule s = super.getById(id);
        if (s != null) fillNames(s);
        return s;
    }
}
