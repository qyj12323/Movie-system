package com.movie.security;

import com.movie.exception.ForbiddenException;
import com.movie.utils.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 从请求头解析 JWT，并提供角色/用户信息校验。
 *
 * 注意：当前项目没有引入完整 Spring Security Web 鉴权，
 * 所以这里使用“手动校验”的方式实现 RBAC。
 */
@Component
@RequiredArgsConstructor
public class JwtAuthService {

    private final JwtUtil jwtUtil;

    public String extractToken(String authorizationHeader) {
        if (authorizationHeader == null || authorizationHeader.isBlank()) {
            throw new RuntimeException("请先登录");
        }
        if (authorizationHeader.startsWith("Bearer ")) {
            return authorizationHeader.substring("Bearer ".length());
        }
        // 允许直接传 token（便于接口测试）
        return authorizationHeader;
    }

    public Long getUserId(String authorizationHeader) {
        String token = extractToken(authorizationHeader);
        return jwtUtil.getUserId(token);
    }

    public Integer getRole(String authorizationHeader) {
        String token = extractToken(authorizationHeader);
        return jwtUtil.getRole(token);
    }

    public void requireRole(String authorizationHeader, Integer... expectedRoles) {
        Integer role = getRole(authorizationHeader);
        if (expectedRoles == null || expectedRoles.length == 0) return;
        for (Integer expected : expectedRoles) {
            if (expected != null && expected.equals(role)) return;
        }
        throw new ForbiddenException("无权限");
    }
}

