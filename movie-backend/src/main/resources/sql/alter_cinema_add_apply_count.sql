ALTER TABLE `cinema`
ADD COLUMN `apply_count` INT NOT NULL DEFAULT 1 COMMENT '同一申请ID累计申请次数（含首次）' AFTER `reject_reason`;
