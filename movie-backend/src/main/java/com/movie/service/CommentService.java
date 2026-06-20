package com.movie.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.movie.entity.Comment;

public interface CommentService extends IService<Comment> {
    
    /**
     * 查询电影短评
     */
    Page<Comment> getMovieComments(Long movieId, Integer page, Integer pageSize);
    
    /**
     * 发布电影短评
     */
    void addComment(Long movieId, Long userId, String content, Double rating, Boolean anonymous);

    /**
     * 删除短评（本人或管理员）
     */
    void deleteComment(Long movieId, Long commentId, Long userId, Integer role);
}
