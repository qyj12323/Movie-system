package com.movie.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.movie.dto.LoginRequest;
import com.movie.dto.LoginResponse;
import com.movie.dto.RegisterRequest;
import com.movie.dto.ResetPasswordRequest;
import com.movie.dto.SecurityQuestionResponse;
import com.movie.dto.UpdateSecurityQuestionRequest;
import com.movie.entity.User;

public interface UserService extends IService<User> {
    
    /**
     * 用户注册
     */
    void register(RegisterRequest request);
    
    /**
     * 用户登录
     */
    LoginResponse login(LoginRequest request);
    
    /**
     * 根据手机号查询用户
     */
    User getByPhone(String phone);

    /**
     * 找回/重置密码（短信验证码模拟）
     */
    void resetPassword(ResetPasswordRequest request);

    /**
     * 获取用户是否启用密保问题（公开：用于登录/找回前展示问题）
     */
    SecurityQuestionResponse getSecurityQuestionByPhone(String phone);

    /**
     * 设置/更新密保问题（登录态）
     */
    void updateSecurityQuestion(Long userId, UpdateSecurityQuestionRequest request);
}
