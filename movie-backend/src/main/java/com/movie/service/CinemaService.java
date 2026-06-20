package com.movie.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.movie.dto.RegionCentroid;
import com.movie.entity.Cinema;

import java.util.List;

public interface CinemaService extends IService<Cinema> {
    
    /**
     * 分页查询影院列表
     */
    Page<Cinema> getCinemaList(String keyword, String region, String district, Integer page, Integer pageSize);

    List<String> listRegions();

    List<String> listDistricts(String region);

    /**
     * 各城市影院坐标的平均值，供前端定位匹配城市（与 listRegions 中的名称一致）。
     */
    List<RegionCentroid> listRegionCentroids();
}
