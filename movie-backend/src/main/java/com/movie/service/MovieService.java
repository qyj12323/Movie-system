package com.movie.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.movie.entity.Movie;

public interface MovieService extends IService<Movie> {
    
    /**
     * 分页查询电影列表
     */
    Page<Movie> getMovieList(String keyword, Integer status, String type, Boolean sortByWish, Integer page, Integer pageSize);

    /**
     * 查询用户的想看电影列表
     */
    Page<Movie> getUserWishedMovies(Long userId, Integer page, Integer pageSize);

    /**
     * 用户标记想看
     */
    void markWish(Long movieId, Long userId);

    /**
     * 用户取消想看
     */
    boolean unmarkWish(Long movieId, Long userId);

    /**
     * 查询用户是否已标记想看
     */
    boolean hasWished(Long movieId, Long userId);
}
