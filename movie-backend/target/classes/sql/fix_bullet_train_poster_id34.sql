-- 子弹列车 = TMDB Bullet Train (718930)，主海报 poster_path: /A66W6jnGhJqS9bHMHjn8jFsHOuS.jpg
-- 旧值 ijdOG… 非该片当前主海报。仅按 movie.id=34 更新。
USE movie_system;

UPDATE `movie`
SET `poster` = 'https://image.tmdb.org/t/p/w500/A66W6jnGhJqS9bHMHjn8jFsHOuS.jpg'
WHERE `id` = 34;
