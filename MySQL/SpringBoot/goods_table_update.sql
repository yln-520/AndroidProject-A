-- 更新goods表，添加user_id字段
-- 如果字段已存在，可以忽略此脚本

ALTER TABLE `goods` 
ADD COLUMN IF NOT EXISTS `user_id` VARCHAR(100) NULL AFTER `price`;

-- 添加索引以提高查询性能
CREATE INDEX IF NOT EXISTS `idx_user_id` ON `goods` (`user_id`);


















