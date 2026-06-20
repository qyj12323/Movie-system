package com.movie.controller;

import com.movie.common.Result;
import com.movie.dto.LoginRequest;
import com.movie.dto.LoginResponse;
import com.movie.dto.RegisterRequest;
import com.movie.dto.ResetPasswordRequest;
import com.movie.dto.SecurityQuestionResponse;
import com.movie.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("")
@RequiredArgsConstructor
public class AuthController {
    
    private final UserService userService;
    
    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<Void> register(@RequestBody RegisterRequest request) {
        userService.register(request);
        return Result.success();
    }

    /**
     * 注册前检查手机号是否已被注册
     */
    @GetMapping("/register/check-phone")
    public Result<Map<String, Object>> checkRegisterPhone(@RequestParam("phone") String phone) {
        Map<String, Object> data = new HashMap<>();
        data.put("registered", userService.getByPhone(phone) != null);
        return Result.success(data);
    }
    
    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody LoginRequest request) {
        LoginResponse response = userService.login(request);
        return Result.success(response);
    }
    
    /**
     * 用户登出
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        // JWT无状态，客户端删除token即可
        return Result.success();
    }

    /**
     * 找回/重置密码（短信验证码模拟：888888）
     */
    @PostMapping("/password/reset")
    public Result<Void> resetPassword(@RequestBody ResetPasswordRequest request) {
        userService.resetPassword(request);
        return Result.success();
    }

    /**
     * 获取密保问题（公开，用于登录/找回前的本人校验展示）
     */
    @GetMapping("/security-question")
    public Result<SecurityQuestionResponse> getSecurityQuestion(@RequestParam("phone") String phone) {
        return Result.success(userService.getSecurityQuestionByPhone(phone));
    }
    
    /**
     * 发送短信验证码（模拟）
     */
    @PostMapping("/sms/send")
    public Result<Void> sendSms(@RequestBody SmsRequest request) {
        // 模拟发送验证码，实际应调用短信服务
        // 验证码固定为 888888
        return Result.success();
    }
    
    @lombok.Data
    static class SmsRequest {
        private String phone;
        private Integer type;
    }
}
