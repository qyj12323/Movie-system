ALTER TABLE `cinema`
ADD COLUMN `applicant_id` BIGINT DEFAULT NULL COMMENT '申请人ID（提交入驻申请的用户）' AFTER `facilities`,
ADD KEY `idx_applicant` (`applicant_id`);

-- 兼容旧数据：历史记录用 manager_id 回填申请人
UPDATE `cinema`
SET `applicant_id` = `manager_id`
WHERE `applicant_id` IS NULL AND `manager_id` IS NOT NULL;

