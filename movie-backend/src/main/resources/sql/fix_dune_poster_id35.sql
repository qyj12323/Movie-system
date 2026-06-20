-- 沙丘 = TMDB Dune (2021) (438631)，主海报 poster_path: /r8mrXYnMzaPFCMphAX9G7Z8KJwI.jpg
-- 仅按 movie.id=35 更新，避免片名误匹配
USE movie_system;

UPDATE `movie`
SET `poster` = 'https://image.tmdb.org/t/p/w500/r8mrXYnMzaPFCMphAX9G7Z8KJwI.jpg'
WHERE `id` = 35;

