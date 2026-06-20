package com.movie.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("schedule")
public class Schedule {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long movieId;
    private Long cinemaId;
    private Long hallId;
    private LocalDateTime showTime;
    private String language;
    private String version;
    private BigDecimal price;
    private Integer totalSeats;
    private Integer availableSeats;
    
    @TableLogic
    private Integer deleted;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    // 关联字段（非数据库列）
    @TableField(exist = false)
    private String movieName;

    @TableField(exist = false)
    private String moviePoster;

    @TableField(exist = false)
    private String movieReleaseDate;

    @TableField(exist = false)
    private String cinemaName;

    @TableField(exist = false)
    private String hallName;
}
