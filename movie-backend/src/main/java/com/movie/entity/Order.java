package com.movie.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("`order`")
public class Order {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String orderNo;
    private Long userId;
    private Long scheduleId;
    private Long movieId;
    private Long cinemaId;
    private String seats;
    private BigDecimal totalAmount;
    private Integer status;
    private String ticketCode;
    private String qrCode;
    private LocalDateTime payTime;
    private Integer payType;
    private String phone;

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
    private String cinemaName;

    @TableField(exist = false)
    private String hallName;

    @TableField(exist = false)
    private String showTime;

    @TableField(exist = false)
    private Integer ticketCount;

    @TableField(exist = false)
    private BigDecimal totalPrice;

    @TableField(exist = false)
    private Integer refundStatus;

    @TableField(exist = false)
    private String refundRejectReason;

    @TableField(exist = false)
    private LocalDateTime refundAuditTime;

    /** 配置：开场前多少小时内停止退票（来自 business.refund-deadline） */
    @TableField(exist = false)
    private Integer refundDeadlineHours;

    /** 根据场次开场时间与 refund-deadline 计算的退票截止时间（展示用，与后端校验一致） */
    @TableField(exist = false)
    private String refundCutoffTime;
}
