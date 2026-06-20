package com.movie.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("news")
public class News {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String title;
    private String cover;
    private String category;
    private String summary;
    private String content;
    private Integer viewCount;
    private Integer status;
    private LocalDateTime publishTime;
    
    @TableLogic
    private Integer deleted;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private Long commentCount;

    @TableField(exist = false)
    private Long likeCount;

    @TableField(exist = false)
    private Boolean liked;
}
