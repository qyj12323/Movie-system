package com.movie.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.movie.entity.User;
import com.movie.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 启动时自动兜底系统管理员账号，避免“管理员不存在”。
 */
@Component
@RequiredArgsConstructor
public class AdminDataInitializer implements CommandLineRunner {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        User admin = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getRole, 3).last("LIMIT 1")
        );
        if (admin != null) {
            return;
        }

        User user = new User();
        user.setPhone("13800000001");
        user.setPassword(passwordEncoder.encode("123456"));
        user.setNickname("系统管理员");
        user.setRole(3);
        user.setStatus(1);
        userMapper.insert(user);
    }
}

