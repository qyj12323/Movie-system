package com.movie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.movie.entity.Comment;
import com.movie.entity.User;
import com.movie.mapper.CommentMapper;
import com.movie.mapper.UserMapper;
import com.movie.service.CommentService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {

    @Resource
    private UserMapper userMapper;
    
    @Override
    public Page<Comment> getMovieComments(Long movieId, Integer page, Integer pageSize) {
        Page<Comment> pageInfo = new Page<>(page, pageSize);
        
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getMovieId, movieId);
        wrapper.orderByDesc(Comment::getCreateTime);

        Page<Comment> result = page(pageInfo, wrapper);
        fillCommentNicknames(result.getRecords());
        return result;
    }
    
    @Override
    public void addComment(Long movieId, Long userId, String content, Double rating, Boolean anonymous) {
        // 验证内容长度
        if (content.length() < 10 || content.length() > 200) {
            throw new RuntimeException("短评内容长度应在10-200字之间");
        }
        
        // 验证评分范围
        if (rating < 0 || rating > 10) {
            throw new RuntimeException("评分应在0-10之间");
        }
        
        Comment comment = new Comment();
        comment.setMovieId(movieId);
        comment.setUserId(userId);
        comment.setContent(content);
        comment.setRating(BigDecimal.valueOf(rating));
        comment.setAnonymous(Boolean.TRUE.equals(anonymous) ? 1 : 0);

        save(comment);
    }

    @Override
    public void deleteComment(Long movieId, Long commentId, Long userId, Integer role) {
        Comment comment = getById(commentId);
        if (comment == null || !Objects.equals(comment.getMovieId(), movieId)) {
            throw new RuntimeException("短评不存在");
        }

        boolean isAdmin = role != null && (role == 2 || role == 3);
        boolean isOwner = userId != null && Objects.equals(comment.getUserId(), userId);
        if (!isAdmin && !isOwner) {
            throw new RuntimeException("无权删除该短评");
        }

        removeById(commentId);
    }

    private void fillCommentNicknames(List<Comment> comments) {
        if (comments == null || comments.isEmpty()) return;
        Set<Long> userIds = comments.stream()
                .map(Comment::getUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (userIds.isEmpty()) {
            comments.forEach(c -> c.setNickname("匿名用户"));
            return;
        }

        Map<Long, String> nickMap = userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, u -> {
                    if (u.getNickname() == null || u.getNickname().isBlank()) return "用户";
                    return u.getNickname();
                }, (a, b) -> a));

        comments.forEach(c -> {
            if (c.getAnonymous() != null && c.getAnonymous() == 1) {
                c.setNickname("匿名用户");
            } else {
                c.setNickname(nickMap.getOrDefault(c.getUserId(), "用户"));
            }
        });
    }
}
