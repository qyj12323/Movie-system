package com.movie.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("comment")
public class Comment {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long movieId;
    private Long userId;
    private String content;
    private BigDecimal rating;
    /**
     * 是否匿名：1-匿名 0-非匿名
     */
    private Integer anonymous;

    /**
     * 展示昵称（非数据库字段）
     */
    @TableField(exist = false)
    private String nickname;
    
    @TableLogic
    private Integer deleted;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
