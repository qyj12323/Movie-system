package com.movie.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.movie.entity.MovieWish;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface MovieWishMapper extends BaseMapper<MovieWish> {
    @Insert("""
            INSERT INTO movie_wish (movie_id, user_id, deleted, create_time, update_time)
            VALUES (#{movieId}, #{userId}, 0, NOW(), NOW())
            ON DUPLICATE KEY UPDATE deleted = 0, update_time = NOW()
            """)
    int upsertWish(Long movieId, Long userId);

    @Update("""
            UPDATE movie_wish
            SET deleted = 1, update_time = NOW()
            WHERE movie_id = #{movieId} AND user_id = #{userId} AND deleted = 0
            """)
    int cancelWish(Long movieId, Long userId);
}
