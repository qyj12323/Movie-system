-- 修复示例数据中出现的电影名乱码（可重复执行）
USE movie_system;

UPDATE `movie` SET `name` = '速度与激情10' WHERE `id` = 9;
UPDATE `movie` SET `name` = '碟中谍：致命清算（上）' WHERE `id` = 28;
UPDATE `movie` SET `name` = '银河护卫队3' WHERE `id` = 31;
UPDATE `movie` SET `name` = '复仇者联盟4：终局之战' WHERE `id` = 37;
UPDATE `movie` SET `name` = '哥斯拉-1.0' WHERE `id` = 56;

