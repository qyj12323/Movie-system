package com.movie.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.common.Result;
import com.movie.entity.Schedule;
import com.movie.service.ScheduleService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/schedules")
@RequiredArgsConstructor
public class ScheduleController {
    
    private final ScheduleService scheduleService;
    
    /**
     * 电影排期查询
     */
    @GetMapping
    public Result<Map<String, Object>> getScheduleList(
            @RequestParam(required = false) Long movieId,
            @RequestParam(required = false) Long cinemaId,
            @RequestParam(required = false) String date,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        
        Page<Schedule> pageInfo = scheduleService.getScheduleList(movieId, cinemaId, date, page, pageSize);
        
        Map<String, Object> result = new HashMap<>();
        result.put("total", pageInfo.getTotal());
        result.put("rows", pageInfo.getRecords());
        
        return Result.success(result);
    }
    
    /**
     * 场次详情查询
     */
    @GetMapping("/{id}")
    public Result<Schedule> getScheduleDetail(@PathVariable Long id) {
        Schedule schedule = scheduleService.getById(id);
        if (schedule == null) {
            throw new RuntimeException("场次不存在");
        }
        return Result.success(schedule);
    }
}
