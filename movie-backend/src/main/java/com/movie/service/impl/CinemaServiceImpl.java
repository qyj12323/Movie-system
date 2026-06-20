package com.movie.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.movie.dto.RegionCentroid;
import com.movie.entity.Cinema;
import com.movie.mapper.CinemaMapper;
import com.movie.service.CinemaService;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class CinemaServiceImpl extends ServiceImpl<CinemaMapper, Cinema> implements CinemaService {
    
    @Override
    public Page<Cinema> getCinemaList(String keyword, String region, String district, Integer page, Integer pageSize) {
        Page<Cinema> pageInfo = new Page<>(page, pageSize);
        
        LambdaQueryWrapper<Cinema> wrapper = new LambdaQueryWrapper<>();
        
        // 只查询已通过审核的影院
        wrapper.eq(Cinema::getStatus, 1);
        
        // 关键词搜索（名称或地址）
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(w -> w.like(Cinema::getName, keyword).or().like(Cinema::getAddress, keyword));
        }
        
        // 地区筛选
        if (StrUtil.isNotBlank(region)) {
            wrapper.eq(Cinema::getRegion, region);
        }
        
        // 商圈筛选
        if (StrUtil.isNotBlank(district)) {
            wrapper.eq(Cinema::getDistrict, district);
        }
        
        wrapper.orderByDesc(Cinema::getCreateTime);
        
        return page(pageInfo, wrapper);
    }

    @Override
    public List<String> listRegions() {
        return baseMapper.selectDistinctRegions();
    }

    @Override
    public List<String> listDistricts(String region) {
        if (StrUtil.isBlank(region)) {
            return Collections.emptyList();
        }
        return baseMapper.selectDistinctDistricts(region.trim());
    }

    @Override
    public List<RegionCentroid> listRegionCentroids() {
        return baseMapper.selectRegionCentroids();
    }
}
