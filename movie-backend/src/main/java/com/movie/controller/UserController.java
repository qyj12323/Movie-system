package com.movie.controller;

import com.movie.common.Result;
import com.movie.dto.UpdateSecurityQuestionRequest;
import com.movie.entity.User;
import com.movie.security.JwtAuthService;
import com.movie.service.UserService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtAuthService jwtAuthService;

    @GetMapping("/info")
    public Result<User> getInfo(@RequestHeader("Authorization") String authorization) {
        Long userId = jwtAuthService.getUserId(authorization);
        User user = userService.getById(userId);
        user.setPassword(null);
        user.setSecurityAnswer(null);
        return Result.success(user);
    }

    @PutMapping("/info")
    public Result<Void> updateInfo(@RequestHeader("Authorization") String authorization,
                                   @RequestBody UpdateInfoRequest req) {
        Long userId = jwtAuthService.getUserId(authorization);
        User user = new User();
        user.setId(userId);
        user.setNickname(req.getNickname());
        user.setGender(req.getGender());
        user.setEmail(req.getEmail());
        user.setAvatar(req.getAvatar());
        userService.updateById(user);
        return Result.success();
    }

    @PutMapping("/password")
    public Result<Void> updatePassword(@RequestHeader("Authorization") String authorization,
                                       @RequestBody UpdatePasswordRequest req) {
        Long userId = jwtAuthService.getUserId(authorization);
        User user = userService.getById(userId);
        if (!passwordEncoder.matches(req.getOldPassword(), user.getPassword())) {
            throw new RuntimeException("原密码错误");
        }
        if (passwordEncoder.matches(req.getNewPassword(), user.getPassword())) {
            throw new RuntimeException("新密码不能与旧密码相同");
        }
        User update = new User();
        update.setId(userId);
        update.setPassword(passwordEncoder.encode(req.getNewPassword()));
        userService.updateById(update);
        return Result.success();
    }

    /**
     * 设置/更新密保问题（用于登录/找回的本人校验）
     */
    @PutMapping("/security-question")
    public Result<Void> updateSecurityQuestion(@RequestHeader("Authorization") String authorization,
                                               @RequestBody UpdateSecurityQuestionRequest req) {
        Long userId = jwtAuthService.getUserId(authorization);
        userService.updateSecurityQuestion(userId, req);
        return Result.success();
    }

    /**
     * 本地上传头像
     */
    @PostMapping("/avatar/upload")
    public Result<String> uploadAvatar(@RequestHeader("Authorization") String authorization,
                                       @RequestParam("file") MultipartFile file) throws IOException {
        jwtAuthService.getUserId(authorization);
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("请选择头像文件");
        }
        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase();
        Set<String> allowedTypes = Set.of("image/jpeg", "image/png", "image/webp", "image/gif");
        if (!allowedTypes.contains(contentType)) {
            throw new RuntimeException("仅支持 jpg/png/webp/gif 图片");
        }

        String originalName = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        String ext = ".jpg";
        if (originalName.endsWith(".png")) ext = ".png";
        else if (originalName.endsWith(".webp")) ext = ".webp";
        else if (originalName.endsWith(".gif")) ext = ".gif";
        else if (originalName.endsWith(".jpeg")) ext = ".jpeg";

        Path dir = Paths.get("uploads", "avatars").toAbsolutePath().normalize();
        Files.createDirectories(dir);
        String filename = "avatar_" + UUID.randomUUID().toString().replace("-", "") + ext;
        Path target = dir.resolve(filename);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

        return Result.success("/api/uploads/avatars/" + filename);
    }

    @Data
    static class UpdateInfoRequest {
        private String nickname;
        private Integer gender;
        private String email;
        private String avatar;
    }

    @Data
    static class UpdatePasswordRequest {
        private String oldPassword;
        private String newPassword;
    }
}
