package com.movie.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 用户实体类
 */
@Data
@TableName("user")
public class User {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String phone;
    
    private String password;
    
    private String nickname;
    
    private String avatar;
    
    private Integer gender;  // 0-未知 1-男 2-女
    
    private String birthday;
    
    private String email;
    
    /**
     * 密保问题（用于确认账号本人）
     */
    @TableField("security_question")
    private String securityQuestion;

    /**
     * 密保答案（加密存储）
     */
    @TableField("security_answer")
    private String securityAnswer;

    private Integer role;  // 1-普通用户 2-影院管理员 3-系统管理员
    
    private Integer status;  // 1-启用 0-禁用
    
    @TableLogic
    private Integer deleted;  // 0-未删除 1-已删除
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
