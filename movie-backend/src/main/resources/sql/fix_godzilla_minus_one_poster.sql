-- 《哥斯拉-1.0》：TMDB 默认主海报常为日/台宣发（画面易为「哥吉拉」）。
-- 改用 TMDB 英文区海报 hkxx…（美版主视觉，英文 GODZILLA MINUS ONE，与大陆译名「哥斯拉」更一致）。
USE movie_system;

UPDATE `movie`
SET `poster` = 'https://image.tmdb.org/t/p/w500/hkxxMIGaiCTmrEArK7J56JTKUlB.jpg'
WHERE `id` = 56;
