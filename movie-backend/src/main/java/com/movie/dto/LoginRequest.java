package com.movie.dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String phone;
    private String password;
    private String code;
    private Integer loginType;
    /**
     * 密保答案（当账号已设置密保问题时必填）
     */
    private String securityAnswer;
}
