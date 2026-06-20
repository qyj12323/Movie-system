package com.movie.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.movie.entity.NewsLike;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface NewsLikeMapper extends BaseMapper<NewsLike> {
    @Insert("""
            INSERT INTO news_like (news_id, user_id, deleted, create_time, update_time)
            VALUES (#{newsId}, #{userId}, 0, NOW(), NOW())
            ON DUPLICATE KEY UPDATE deleted = 0, update_time = NOW()
            """)
    int upsertLike(Long newsId, Long userId);

    @Update("""
            UPDATE news_like
            SET deleted = 1, update_time = NOW()
            WHERE news_id = #{newsId} AND user_id = #{userId} AND deleted = 0
            """)
    int cancelLike(Long newsId, Long userId);
}
