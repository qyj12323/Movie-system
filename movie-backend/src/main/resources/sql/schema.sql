-- 电影资讯和购票系统数据库初始化脚本

-- 创建数据库
CREATE DATABASE IF NOT EXISTS movie_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE movie_system;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `phone` VARCHAR(11) NOT NULL COMMENT '手机号',
    `password` VARCHAR(255) NOT NULL COMMENT '密码',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    `gender` TINYINT DEFAULT 0 COMMENT '性别 0-未知 1-男 2-女',
    `birthday` VARCHAR(20) DEFAULT NULL COMMENT '生日',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `role` TINYINT NOT NULL DEFAULT 1 COMMENT '角色 1-普通用户 2-影院管理员 3-系统管理员',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态 1-启用 0-禁用',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标识 0-未删除 1-已删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 电影表
CREATE TABLE IF NOT EXISTS `movie` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '电影ID',
    `name` VARCHAR(100) NOT NULL COMMENT '电影名称',
    `poster` VARCHAR(255) DEFAULT NULL COMMENT '海报URL',
    `type` VARCHAR(50) DEFAULT NULL COMMENT '电影类型',
    `director` VARCHAR(100) DEFAULT NULL COMMENT '导演',
    `actors` VARCHAR(255) DEFAULT NULL COMMENT '主演',
    `duration` INT DEFAULT NULL COMMENT '片长(分钟)',
    `release_date` VARCHAR(20) DEFAULT NULL COMMENT '上映日期',
    `rating` DECIMAL(3,1) DEFAULT 0.0 COMMENT '评分',
    `intro` TEXT COMMENT '剧情简介',
    `trailer_url` VARCHAR(255) DEFAULT NULL COMMENT '预告片链接',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态 1-正在热映 2-即将上映 3-已下架',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标识',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_status` (`status`),
    KEY `idx_type` (`type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='电影表';

-- 影院表
CREATE TABLE IF NOT EXISTS `cinema` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '影院ID',
    `name` VARCHAR(100) NOT NULL COMMENT '影院名称',
    `address` VARCHAR(255) DEFAULT NULL COMMENT '详细地址',
    `region` VARCHAR(50) DEFAULT NULL COMMENT '地区',
    `district` VARCHAR(50) DEFAULT NULL COMMENT '商圈',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    `longitude` DECIMAL(10,6) DEFAULT NULL COMMENT '经度',
    `latitude` DECIMAL(10,6) DEFAULT NULL COMMENT '纬度',
    `facilities` VARCHAR(255) DEFAULT NULL COMMENT '设施服务',
    `applicant_id` BIGINT DEFAULT NULL COMMENT '申请人ID（提交入驻申请的用户）',
    `manager_id` BIGINT DEFAULT NULL COMMENT '管理员ID',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '审核状态 0-待审核 1-已通过 2-已拒绝',
    `reject_reason` VARCHAR(500) DEFAULT NULL COMMENT '拒绝原因',
    `apply_count` INT NOT NULL DEFAULT 1 COMMENT '同一申请ID累计申请次数（含首次）',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标识',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_region` (`region`),
    KEY `idx_applicant` (`applicant_id`),
    KEY `idx_manager` (`manager_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='影院表';

-- 影厅表
CREATE TABLE IF NOT EXISTS `hall` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '影厅ID',
    `cinema_id` BIGINT NOT NULL COMMENT '影院ID',
    `name` VARCHAR(50) NOT NULL COMMENT '影厅名称',
    `total_rows` INT NOT NULL COMMENT '总排数',
    `total_cols` INT NOT NULL COMMENT '每排座位数',
    `total_seats` INT NOT NULL COMMENT '总座位数',
    `hall_type` VARCHAR(50) DEFAULT NULL COMMENT '影厅类型',
    `seat_layout` TEXT COMMENT '座位布局JSON',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态 1-启用 0-禁用',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标识',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_cinema` (`cinema_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='影厅表';

-- 场次表
CREATE TABLE IF NOT EXISTS `schedule` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '场次ID',
    `movie_id` BIGINT NOT NULL COMMENT '电影ID',
    `cinema_id` BIGINT NOT NULL COMMENT '影院ID',
    `hall_id` BIGINT NOT NULL COMMENT '影厅ID',
    `show_time` DATETIME NOT NULL COMMENT '放映时间',
    `language` VARCHAR(20) DEFAULT NULL COMMENT '语言版本',
    `version` VARCHAR(20) DEFAULT NULL COMMENT '放映版本',
    `price` DECIMAL(10,2) NOT NULL COMMENT '票价',
    `total_seats` INT NOT NULL COMMENT '总座位数',
    `available_seats` INT NOT NULL COMMENT '剩余座位数',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标识',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_movie` (`movie_id`),
    KEY `idx_cinema` (`cinema_id`),
    KEY `idx_show_time` (`show_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='场次表';

-- 订单表
CREATE TABLE IF NOT EXISTS `order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单ID',
    `order_no` VARCHAR(50) NOT NULL COMMENT '订单号',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `schedule_id` BIGINT NOT NULL COMMENT '场次ID',
    `movie_id` BIGINT NOT NULL COMMENT '电影ID',
    `cinema_id` BIGINT NOT NULL COMMENT '影院ID',
    `seats` VARCHAR(255) NOT NULL COMMENT '座位信息',
    `total_amount` DECIMAL(10,2) NOT NULL COMMENT '订单总金额',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '订单状态 0-待支付 1-已支付 2-退款审核中 3-已取消 4-已退款',
    `ticket_code` VARCHAR(50) DEFAULT NULL COMMENT '取票码',
    `qr_code` VARCHAR(255) DEFAULT NULL COMMENT '取票二维码URL',
    `pay_time` DATETIME DEFAULT NULL COMMENT '支付时间',
    `pay_type` TINYINT DEFAULT NULL COMMENT '支付方式 1-支付宝 2-微信 3-银行卡',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标识',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user` (`user_id`),
    KEY `idx_schedule` (`schedule_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 如果已存在旧表，补充 phone 字段（MySQL 8.0.3以下请手动执行）
ALTER TABLE `order` ADD COLUMN `phone` VARCHAR(20) DEFAULT NULL COMMENT '联系手机号' AFTER `pay_type`;

-- 评论表
CREATE TABLE IF NOT EXISTS `comment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '评论ID',
    `movie_id` BIGINT NOT NULL COMMENT '电影ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `content` VARCHAR(500) NOT NULL COMMENT '评论内容',
    `rating` DECIMAL(3,1) NOT NULL COMMENT '评分',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标识',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_movie` (`movie_id`),
    KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';

-- 用户电影想看关系表
CREATE TABLE IF NOT EXISTS `movie_wish` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `movie_id` BIGINT NOT NULL COMMENT '电影ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标识',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_movie_user` (`movie_id`, `user_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户想看记录表';

-- 资讯表
CREATE TABLE IF NOT EXISTS `news` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '资讯ID',
    `title` VARCHAR(200) NOT NULL COMMENT '资讯标题',
    `cover` VARCHAR(255) DEFAULT NULL COMMENT '封面图URL',
    `category` VARCHAR(50) DEFAULT NULL COMMENT '资讯分类',
    `summary` VARCHAR(500) DEFAULT NULL COMMENT '摘要',
    `content` TEXT COMMENT '资讯内容',
    `view_count` INT DEFAULT 0 COMMENT '浏览次数',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态 1-已发布 0-草稿',
    `publish_time` DATETIME DEFAULT NULL COMMENT '发布时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标识',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_category` (`category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资讯表';

-- 资讯评论表
CREATE TABLE IF NOT EXISTS `news_comment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '评论ID',
    `news_id` BIGINT NOT NULL COMMENT '资讯ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `content` VARCHAR(500) NOT NULL COMMENT '评论内容',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标识',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_news_id` (`news_id`),
    KEY `idx_news_comment_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资讯评论表';

-- 资讯点赞表
CREATE TABLE IF NOT EXISTS `news_like` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '点赞ID',
    `news_id` BIGINT NOT NULL COMMENT '资讯ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标识',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_news_user` (`news_id`, `user_id`),
    KEY `idx_news_like_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资讯点赞表';

-- 通知表
CREATE TABLE IF NOT EXISTS `notice` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '通知ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `content` VARCHAR(500) NOT NULL COMMENT '通知内容',
    `type` TINYINT NOT NULL COMMENT '通知类型 1-购票成功 2-退票审核 3-系统公告',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '通知状态 0-未读 1-已读',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标识',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知表';

-- 退票申请表
CREATE TABLE IF NOT EXISTS `refund` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '退票申请ID',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `reason` VARCHAR(500) NOT NULL COMMENT '退票原因',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '审核状态 0-待审核 1-已通过 2-已拒绝',
    `reject_reason` VARCHAR(500) DEFAULT NULL COMMENT '拒绝原因',
    `apply_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
    `audit_time` DATETIME DEFAULT NULL COMMENT '审核时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标识',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_order` (`order_id`),
    KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='退票申请表';

-- 插入测试数据
-- 管理员账号 (密码: 123456, BCrypt加密后)
INSERT INTO `user` (`phone`, `password`, `nickname`, `role`, `status`) VALUES
('13800000001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '系统管理员', 3, 1),
('13800000002', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '系统管理员2', 3, 1);

-- 测试用户
INSERT INTO `user` (`phone`, `password`, `nickname`, `role`, `status`) VALUES
('13800138000', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '张三', 1, 1),
('13900139000', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '李四', 1, 1);
