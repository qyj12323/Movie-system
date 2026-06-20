package com.movie.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LocateRegionResponse {
    /** 与 cinema.region 一致的城市名；无法确定时为 null */
    private String region;
    /**
     * reverse_tencent | reverse_osm | reverse_bigdata | centroid_fast | centroid | none
     */
    private String method;
}
