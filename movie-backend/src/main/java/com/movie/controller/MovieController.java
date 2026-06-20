package com.movie.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.common.Result;
import com.movie.entity.Comment;
import com.movie.entity.Movie;
import com.movie.security.JwtAuthService;
import com.movie.service.CommentService;
import com.movie.service.MovieService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/movies")
@RequiredArgsConstructor
public class MovieController {
    
    private final MovieService movieService;
    private final CommentService commentService;
    private final JwtAuthService jwtAuthService;
    
    /**
     * 电影列表查询
     */
    @GetMapping
    public Result<Map<String, Object>> getMovieList(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String type,
            @RequestParam(required = false, defaultValue = "false") Boolean sortByWish,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "12") Integer pageSize,
            @RequestHeader(value = "Authorization", required = false) String authorization) {

        Long userId = resolveOptionalUserId(authorization);
        
        Page<Movie> pageInfo = movieService.getMovieList(keyword, status, type, sortByWish, page, pageSize);
        if (userId != null && pageInfo.getRecords() != null) {
            pageInfo.getRecords().forEach(m -> m.setWished(movieService.hasWished(m.getId(), userId)));
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("total", pageInfo.getTotal());
        result.put("rows", pageInfo.getRecords());
        
        return Result.success(result);
    }

    @GetMapping("/wishes")
    public Result<Map<String, Object>> getMyWishes(
            @RequestHeader("Authorization") String authorization,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "12") Integer pageSize) {
        Long userId = jwtAuthService.getUserId(authorization);
        Page<Movie> pageInfo = movieService.getUserWishedMovies(userId, page, pageSize);
        Map<String, Object> result = new HashMap<>();
        result.put("total", pageInfo.getTotal());
        result.put("rows", pageInfo.getRecords());
        return Result.success(result);
    }
    
    /**
     * 电影详情查询
     */
    @GetMapping("/{id}")
    public Result<Movie> getMovieDetail(@PathVariable Long id,
                                        @RequestHeader(value = "Authorization", required = false) String authorization) {
        Long userId = resolveOptionalUserId(authorization);
        Movie movie = movieService.getById(id);
        if (movie == null) {
            throw new RuntimeException("电影不存在");
        }
        if (userId != null) {
            movie.setWished(movieService.hasWished(id, userId));
        }
        return Result.success(movie);
    }

    @PostMapping("/{id}/wish")
    public Result<Void> markWish(@PathVariable Long id, @RequestHeader("Authorization") String authorization) {
        Long userId = jwtAuthService.getUserId(authorization);
        movieService.markWish(id, userId);
        return Result.success();
    }

    @DeleteMapping("/{id}/wish")
    public Result<Map<String, Object>> unmarkWish(@PathVariable Long id, @RequestHeader("Authorization") String authorization) {
        Long userId = jwtAuthService.getUserId(authorization);
        boolean deleted = movieService.unmarkWish(id, userId);
        Map<String, Object> result = new HashMap<>();
        result.put("deleted", deleted);
        return Result.success(result);
    }
    
    /**
     * 电影短评查询
     */
    @GetMapping("/{id}/comments")
    public Result<Map<String, Object>> getMovieComments(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        
        Page<Comment> pageInfo = commentService.getMovieComments(id, page, pageSize);
        
        Map<String, Object> result = new HashMap<>();
        result.put("total", pageInfo.getTotal());
        result.put("rows", pageInfo.getRecords());
        
        return Result.success(result);
    }
    
    /**
     * 发布电影短评
     */
    @PostMapping("/{id}/comments")
    public Result<Void> addComment(
            @PathVariable Long id,
            @RequestBody CommentRequest request,
            @RequestHeader("Authorization") String authorization) {
        Long userId = jwtAuthService.getUserId(authorization);
        
        commentService.addComment(id, userId, request.getContent(), request.getRating(), request.getAnonymous());
        return Result.success();
    }

    /**
     * 删除电影短评（本人可删；影院/系统管理员可删全部）
     */
    @DeleteMapping("/{movieId}/comments/{commentId}")
    public Result<Void> deleteComment(
            @PathVariable Long movieId,
            @PathVariable Long commentId,
            @RequestHeader("Authorization") String authorization) {
        Long userId = jwtAuthService.getUserId(authorization);
        Integer role = jwtAuthService.getRole(authorization);
        commentService.deleteComment(movieId, commentId, userId, role);
        return Result.success();
    }

    private Long resolveOptionalUserId(String authorization) {
        if (authorization == null || authorization.isBlank()) return null;
        try {
            return jwtAuthService.getUserId(authorization);
        } catch (Exception ignored) {
            return null;
        }
    }
    
    @lombok.Data
    static class CommentRequest {
        private String content;
        private Double rating;
        private Boolean anonymous;
    }
}
