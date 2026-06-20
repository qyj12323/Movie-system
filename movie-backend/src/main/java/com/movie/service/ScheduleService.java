package com.movie.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.movie.entity.Schedule;

public interface ScheduleService extends IService<Schedule> {
    
    /**
     * 查询电影排期
     */
    Page<Schedule> getScheduleList(Long movieId, Long cinemaId, String date, Integer page, Integer pageSize);
}
