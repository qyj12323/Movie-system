package com.movie.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 电影实体类
 */
@Data
@TableName("movie")
public class Movie {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String name;
    
    private String poster;
    
    private String type;
    
    private String director;
    
    private String actors;
    
    private Integer duration;  // 片长(分钟)
    
    private String releaseDate;
    
    private BigDecimal rating;  // 评分
    
    private String intro;
    
    private String trailerUrl;
    
    private Integer status;  // 1-正在热映 2-即将上映 3-已下架

    /**
     * 动态展示状态（非数据库字段）
     * 规则：上映日期在“今天起 5 天内（含今天）”则视为可购票/正在热映
     */
    @TableField(exist = false)
    private Integer effectiveStatus;

    /**
     * 是否展示购票按钮（非数据库字段）
     */
    @TableField(exist = false)
    private Boolean canBuy;

    /**
     * 想看人数（非数据库字段）
     */
    @TableField(exist = false)
    private Long wishCount;

    /**
     * 当前登录用户是否已标记想看（非数据库字段）
     */
    @TableField(exist = false)
    private Boolean wished;

    /**
     * 累计票房（单位：元，非数据库字段）
     */
    @TableField(exist = false)
    private BigDecimal boxOffice;
    
    @TableLogic
    private Integer deleted;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
