package com.movie.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.common.Result;
import com.movie.dto.LocateRegionRequest;
import com.movie.dto.LocateRegionResponse;
import com.movie.dto.RegionCentroid;
import com.movie.entity.Cinema;
import com.movie.service.CinemaService;
import com.movie.service.RegionLocateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/cinemas")
@RequiredArgsConstructor
public class CinemaController {
    
    private final CinemaService cinemaService;
    private final RegionLocateService regionLocateService;
    
    /**
     * 影院列表查询
     */
    @GetMapping
    public Result<Map<String, Object>> getCinemaList(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String region,
            @RequestParam(required = false) String district,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        
        Page<Cinema> pageInfo = cinemaService.getCinemaList(keyword, region, district, page, pageSize);
        
        Map<String, Object> result = new HashMap<>();
        result.put("total", pageInfo.getTotal());
        result.put("rows", pageInfo.getRecords());
        
        return Result.success(result);
    }

    /**
     * 有影院数据的城市/地区列表（与 cinema.region 一致）
     */
    @GetMapping("/regions")
    public Result<List<String>> listRegions() {
        return Result.success(cinemaService.listRegions());
    }

    /**
     * 某城市下行政区/商圈列表（与 cinema.district 一致）
     */
    @GetMapping("/districts")
    public Result<List<String>> listDistricts(@RequestParam String region) {
        return Result.success(cinemaService.listDistricts(region));
    }

    /**
     * 各城市下影院经纬度均值，用于浏览器定位时匹配城市（避免依赖不准确的静态城市中心表）。
     */
    @GetMapping("/region-centroids")
    public Result<List<RegionCentroid>> listRegionCentroids() {
        return Result.success(cinemaService.listRegionCentroids());
    }

    /**
     * 根据 GPS 坐标解析应选城市：优先地图逆地理（腾讯/OSM/BigDataCloud），失败再用影院坐标距离。
     */
    @PostMapping("/locate-region")
    public Result<LocateRegionResponse> locateRegion(@Valid @RequestBody LocateRegionRequest body) {
        return Result.success(regionLocateService.locate(body.getLat(), body.getLng()));
    }
    
    /**
     * 影院详情查询
     */
    @GetMapping("/{id}")
    public Result<Cinema> getCinemaDetail(@PathVariable Long id) {
        Cinema cinema = cinemaService.getById(id);
        if (cinema == null) {
            throw new RuntimeException("影院不存在");
        }
        return Result.success(cinema);
    }
}
