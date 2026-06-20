package com.movie.dto;

import lombok.Data;

/**
 * 某城市下影院经纬度的平均值，用于定位时与 GPS 比对（比静态城市中心点更贴近本系统数据）。
 */
@Data
public class RegionCentroid {
    private String region;
    private Double lat;
    private Double lng;
}
