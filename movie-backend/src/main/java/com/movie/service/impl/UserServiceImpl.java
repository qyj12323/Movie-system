package com.movie.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.movie.dto.LoginRequest;
import com.movie.dto.LoginResponse;
import com.movie.dto.RegisterRequest;
import com.movie.dto.ResetPasswordRequest;
import com.movie.dto.SecurityQuestionResponse;
import com.movie.dto.UpdateSecurityQuestionRequest;
import com.movie.entity.User;
import com.movie.mapper.UserMapper;
import com.movie.service.UserService;
import com.movie.utils.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    
    @Override
    public void register(RegisterRequest request) {
        // 检查手机号是否已注册
        User existUser = getByPhone(request.getPhone());
        if (existUser != null) {
            throw new RuntimeException("手机号已注册");
        }
        
        // 创建用户
        User user = new User();
        user.setPhone(request.getPhone());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(StrUtil.isNotBlank(request.getNickname()) ? 
            request.getNickname() : "用户" + request.getPhone().substring(7));
        user.setRole(1); // 普通用户
        user.setStatus(1); // 启用
        
        save(user);
    }
    
    @Override
    public LoginResponse login(LoginRequest request) {
        // 查询用户
        User user = getByPhone(request.getPhone());
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 检查账号状态
        if (user.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用");
        }
        
        // 验证密码或验证码
        if (request.getLoginType() == 1) {
            // 密码登录
            if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                throw new RuntimeException("密码错误");
            }
        } else if (request.getLoginType() == 2) {
            // 验证码登录（模拟实现）
            if (!"888888".equals(request.getCode())) {
                throw new RuntimeException("验证码错误");
            }
        }
        
        // 生成JWT令牌
        String token = jwtUtil.generateToken(user.getId(), user.getRole());
        
        // 构建响应
        LoginResponse response = new LoginResponse();
        response.setId(user.getId());
        response.setPhone(user.getPhone());
        response.setNickname(user.getNickname());
        response.setAvatar(user.getAvatar());
        response.setRole(user.getRole());
        response.setToken(token);
        
        return response;
    }
    
    @Override
    public User getByPhone(String phone) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getPhone, phone);
        return getOne(wrapper);
    }

    @Override
    public void resetPassword(ResetPasswordRequest request) {
        if (request == null || StrUtil.isBlank(request.getPhone())) {
            throw new RuntimeException("手机号不能为空");
        }
        if (StrUtil.isBlank(request.getCode())) {
            throw new RuntimeException("验证码不能为空");
        }
        if (StrUtil.isBlank(request.getNewPassword())) {
            throw new RuntimeException("新密码不能为空");
        }
        if (request.getNewPassword().length() < 6 || request.getNewPassword().length() > 20) {
            throw new RuntimeException("密码长度为6-20位");
        }

        User user = getByPhone(request.getPhone());
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用");
        }

        // 若已设置密保问题，则找回时也必须回答密保答案
        if (StrUtil.isNotBlank(user.getSecurityQuestion())) {
            if (StrUtil.isBlank(request.getSecurityAnswer())) {
                throw new RuntimeException("请先回答密保问题");
            }
            if (StrUtil.isBlank(user.getSecurityAnswer()) ||
                    !passwordEncoder.matches(request.getSecurityAnswer(), user.getSecurityAnswer())) {
                throw new RuntimeException("密保答案错误");
            }
        }

        // 验证码（模拟实现：固定 888888）
        if (!"888888".equals(request.getCode())) {
            throw new RuntimeException("验证码错误");
        }

        // 新密码不能与旧密码相同
        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
            throw new RuntimeException("新密码不能与旧密码相同");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        updateById(user);
    }

    @Override
    public SecurityQuestionResponse getSecurityQuestionByPhone(String phone) {
        if (StrUtil.isBlank(phone)) {
            throw new RuntimeException("手机号不能为空");
        }
        User user = getByPhone(phone);
        SecurityQuestionResponse resp = new SecurityQuestionResponse();
        if (user == null || StrUtil.isBlank(user.getSecurityQuestion())) {
            resp.setEnabled(false);
            resp.setQuestion(null);
            return resp;
        }
        resp.setEnabled(true);
        resp.setQuestion(user.getSecurityQuestion());
        return resp;
    }

    @Override
    public void updateSecurityQuestion(Long userId, UpdateSecurityQuestionRequest request) {
        if (userId == null) throw new RuntimeException("请先登录");
        if (request == null) throw new RuntimeException("参数错误");

        String q = request.getQuestion() == null ? "" : request.getQuestion().trim();
        String a = request.getAnswer() == null ? "" : request.getAnswer().trim();

        if (StrUtil.isBlank(q)) throw new RuntimeException("请选择或填写密保问题");
        if (StrUtil.isBlank(a)) throw new RuntimeException("请输入密保答案");
        if (a.length() < 2 || a.length() > 32) throw new RuntimeException("密保答案长度需为2-32位");

        User update = new User();
        update.setId(userId);
        update.setSecurityQuestion(q);
        update.setSecurityAnswer(passwordEncoder.encode(a));
        updateById(update);
    }
}
