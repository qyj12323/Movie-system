package com.movie.dto;

import lombok.Data;

@Data
public class ResetPasswordRequest {
    private String phone;
    private String code;
    private String newPassword;
    /**
     * 密保答案（当账号已设置密保问题时必填）
     */
    private String securityAnswer;
}

