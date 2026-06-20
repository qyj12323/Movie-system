package com.movie.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("cinema")
public class Cinema {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String name;
    private String address;
    private String region;
    private String district;
    private String phone;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private String facilities;
    /**
     * 申请人（提交“影院入驻申请”的用户ID）
     * 与 managerId（审核通过后可管理影院的用户ID）解耦，避免审核绑定管理员时导致“申请记录消失”。
     */
    private Long applicantId;
    /**
     * 影院管理员（审核通过后可管理该影院的用户ID）
     */
    private Long managerId;
    private Integer status;
    private String rejectReason;
    private Integer applyCount;
    
    @TableLogic
    private Integer deleted;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
