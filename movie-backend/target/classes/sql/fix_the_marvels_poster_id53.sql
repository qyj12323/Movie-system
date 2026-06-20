-- 惊奇队长2 = TMDB The Marvels (609681)，主海报 poster_path: /foglorizpSLT8y4hvV2PmFSIk8k.jpg
-- 仅按本库 movie.id 修正，不使用片名模糊匹配。
USE movie_system;

UPDATE `movie`
SET `poster` = 'https://image.tmdb.org/t/p/w500/foglorizpSLT8y4hvV2PmFSIk8k.jpg'
WHERE `id` = 53;
