package com.movie.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.common.Result;
import com.movie.entity.News;
import com.movie.entity.NewsComment;
import com.movie.entity.NewsLike;
import com.movie.entity.User;
import com.movie.mapper.NewsCommentMapper;
import com.movie.mapper.NewsLikeMapper;
import com.movie.mapper.NewsMapper;
import com.movie.mapper.UserMapper;
import com.movie.security.JwtAuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/news")
@RequiredArgsConstructor
public class NewsController {

    private final NewsMapper newsMapper;
    private final NewsCommentMapper newsCommentMapper;
    private final NewsLikeMapper newsLikeMapper;
    private final UserMapper userMapper;
    private final JwtAuthService jwtAuthService;

    @GetMapping
    public Result<Map<String, Object>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        Long userId = resolveOptionalUserId(authorization);

        LambdaQueryWrapper<News> wrapper = new LambdaQueryWrapper<News>()
                .eq(News::getStatus, 1)
                .like(keyword != null && !keyword.isEmpty(), News::getTitle, keyword)
                .eq(category != null && !category.isEmpty(), News::getCategory, category)
                .orderByDesc(News::getPublishTime);

        Page<News> pageInfo = newsMapper.selectPage(new Page<>(page, pageSize), wrapper);
        fillNewsStats(pageInfo.getRecords(), userId);

        Map<String, Object> result = new HashMap<>();
        result.put("total", pageInfo.getTotal());
        result.put("rows", pageInfo.getRecords());
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<News> detail(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        Long userId = resolveOptionalUserId(authorization);
        News news = newsMapper.selectById(id);
        if (news == null) throw new RuntimeException("资讯不存在");
        fillNewsStats(List.of(news), userId);
        return Result.success(news);
    }

    @GetMapping("/{id}/comments")
    public Result<Map<String, Object>> comments(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        if (newsMapper.selectById(id) == null) throw new RuntimeException("资讯不存在");
        Page<NewsComment> pageInfo = newsCommentMapper.selectPage(
                new Page<>(page, pageSize),
                new LambdaQueryWrapper<NewsComment>()
                        .eq(NewsComment::getNewsId, id)
                        .orderByDesc(NewsComment::getCreateTime)
        );
        fillCommentNicknames(pageInfo.getRecords());
        Map<String, Object> result = new HashMap<>();
        result.put("total", pageInfo.getTotal());
        result.put("rows", pageInfo.getRecords());
        return Result.success(result);
    }

    @PostMapping("/{id}/comments")
    public Result<Void> addComment(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authorization,
            @RequestBody NewsCommentRequest req) {
        Long userId = jwtAuthService.getUserId(authorization);
        if (newsMapper.selectById(id) == null) throw new RuntimeException("资讯不存在");
        String content = req.getContent() == null ? "" : req.getContent().trim();
        if (content.length() < 2 || content.length() > 500) {
            throw new RuntimeException("评论内容长度应在2-500字之间");
        }
        NewsComment comment = new NewsComment();
        comment.setNewsId(id);
        comment.setUserId(userId);
        comment.setContent(content);
        newsCommentMapper.insert(comment);
        return Result.success();
    }

    @DeleteMapping("/{newsId}/comments/{commentId}")
    public Result<Void> deleteComment(
            @PathVariable Long newsId,
            @PathVariable Long commentId,
            @RequestHeader("Authorization") String authorization) {
        Long userId = jwtAuthService.getUserId(authorization);
        NewsComment comment = newsCommentMapper.selectById(commentId);
        if (comment == null || !Objects.equals(comment.getNewsId(), newsId)) {
            throw new RuntimeException("评论不存在");
        }
        Integer role = jwtAuthService.getRole(authorization);
        boolean isAdmin = role != null && (role == 2 || role == 3);
        boolean isOwner = userId != null && Objects.equals(comment.getUserId(), userId);
        if (!isAdmin && !isOwner) throw new RuntimeException("无权删除该评论");
        newsCommentMapper.deleteById(commentId);
        return Result.success();
    }

    @PostMapping("/{id}/like")
    public Result<Void> like(@PathVariable Long id, @RequestHeader("Authorization") String authorization) {
        Long userId = jwtAuthService.getUserId(authorization);
        if (newsMapper.selectById(id) == null) throw new RuntimeException("资讯不存在");
        newsLikeMapper.upsertLike(id, userId);
        return Result.success();
    }

    @DeleteMapping("/{id}/like")
    public Result<Map<String, Object>> unlike(@PathVariable Long id, @RequestHeader("Authorization") String authorization) {
        Long userId = jwtAuthService.getUserId(authorization);
        if (newsMapper.selectById(id) == null) throw new RuntimeException("资讯不存在");
        int affected = newsLikeMapper.cancelLike(id, userId);
        Map<String, Object> result = new HashMap<>();
        result.put("deleted", affected > 0);
        return Result.success(result);
    }

    private void fillNewsStats(List<News> rows, Long userId) {
        if (rows == null || rows.isEmpty()) return;
        List<Long> ids = rows.stream().map(News::getId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (ids.isEmpty()) return;

        Map<Long, Long> commentCount = toCountMap(newsCommentMapper.selectMaps(
                new QueryWrapper<NewsComment>()
                        .select("news_id", "COUNT(*) AS cnt")
                        .in("news_id", ids)
                        .groupBy("news_id")
        ));
        Map<Long, Long> likeCount = toCountMap(newsLikeMapper.selectMaps(
                new QueryWrapper<NewsLike>()
                        .select("news_id", "COUNT(*) AS cnt")
                        .in("news_id", ids)
                        .groupBy("news_id")
        ));
        Set<Long> likedNewsIds = Set.of();
        if (userId != null) {
            likedNewsIds = newsLikeMapper.selectList(new LambdaQueryWrapper<NewsLike>()
                            .eq(NewsLike::getUserId, userId)
                            .in(NewsLike::getNewsId, ids))
                    .stream()
                    .map(NewsLike::getNewsId)
                    .collect(Collectors.toSet());
        }
        Set<Long> finalLikedNewsIds = likedNewsIds;
        rows.forEach(n -> {
            Long id = n.getId();
            n.setCommentCount(commentCount.getOrDefault(id, 0L));
            n.setLikeCount(likeCount.getOrDefault(id, 0L));
            n.setLiked(finalLikedNewsIds.contains(id));
        });
    }

    private Map<Long, Long> toCountMap(List<Map<String, Object>> rows) {
        Map<Long, Long> result = new HashMap<>();
        for (Map<String, Object> row : rows) {
            Long id = toLong(row.get("news_id"));
            Long cnt = toLong(row.get("cnt"));
            if (id != null && cnt != null) result.put(id, cnt);
        }
        return result;
    }

    private void fillCommentNicknames(List<NewsComment> comments) {
        if (comments == null || comments.isEmpty()) return;
        Set<Long> userIds = comments.stream()
                .map(NewsComment::getUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, String> nickMap = userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, u -> {
                    if (u.getNickname() == null || u.getNickname().isBlank()) return "用户";
                    return u.getNickname();
                }, (a, b) -> a));
        comments.forEach(c -> c.setNickname(nickMap.getOrDefault(c.getUserId(), "用户")));
    }

    private Long toLong(Object val) {
        if (val == null) return null;
        if (val instanceof Number n) return n.longValue();
        try {
            return Long.parseLong(String.valueOf(val));
        } catch (Exception ignored) {
            return null;
        }
    }

    @lombok.Data
    static class NewsCommentRequest {
        private String content;
    }

    private Long resolveOptionalUserId(String authorization) {
        if (authorization == null || authorization.isBlank()) return null;
        try {
            return jwtAuthService.getUserId(authorization);
        } catch (Exception ignored) {
            return null;
        }
    }
}
