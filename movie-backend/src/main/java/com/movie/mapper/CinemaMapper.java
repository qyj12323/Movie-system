package com.movie.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.movie.dto.RegionCentroid;
import com.movie.entity.Cinema;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CinemaMapper extends BaseMapper<Cinema> {

    @Select("SELECT DISTINCT region FROM cinema WHERE status = 1 AND deleted = 0 " +
            "AND region IS NOT NULL AND TRIM(region) <> '' ORDER BY region")
    List<String> selectDistinctRegions();

    @Select("SELECT DISTINCT district FROM cinema WHERE status = 1 AND deleted = 0 " +
            "AND region = #{region} AND district IS NOT NULL AND TRIM(district) <> '' " +
            "ORDER BY district")
    List<String> selectDistinctDistricts(@Param("region") String region);

    @Select("SELECT TRIM(region) AS region, " +
            "AVG(CAST(latitude AS DECIMAL(12, 7))) AS lat, " +
            "AVG(CAST(longitude AS DECIMAL(12, 7))) AS lng " +
            "FROM cinema WHERE status = 1 AND deleted = 0 " +
            "AND region IS NOT NULL AND TRIM(region) <> '' " +
            "AND latitude IS NOT NULL AND longitude IS NOT NULL " +
            "GROUP BY TRIM(region)")
    List<RegionCentroid> selectRegionCentroids();

    @Select("SELECT DISTINCT TRIM(region) FROM cinema WHERE deleted = 0 " +
            "AND manager_id = #{managerId} AND region IS NOT NULL AND TRIM(region) <> '' " +
            "ORDER BY TRIM(region)")
    List<String> selectDistinctRegionsByManager(@Param("managerId") Long managerId);
}
