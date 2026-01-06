-- 收藏表结构（MySQL）
-- 适配goods表，只需要存储物品ID、物品名、价格和用户ID

CREATE TABLE IF NOT EXISTS `favorites` (
  `id` VARCHAR(64) PRIMARY KEY COMMENT '收藏ID，格式：userId_itemId_timestamp',
  `user_id` VARCHAR(64) NOT NULL COMMENT '用户ID',
  `item_id` VARCHAR(64) NOT NULL COMMENT '商品ID（对应goods表的id，存储为String）',
  `item_name` VARCHAR(100) NOT NULL COMMENT '商品名称（从goods表的goods_name同步）',
  `item_price` DECIMAL(10,2) NOT NULL COMMENT '商品价格（从goods表的price同步，不能为NULL）',
  `created_at` BIGINT NOT NULL COMMENT '收藏时间戳',
  `updated_at` BIGINT NOT NULL COMMENT '更新时间戳',
  UNIQUE KEY `uk_user_item` (`user_id`, `item_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_item_id` (`item_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';

-- 示例数据
-- INSERT INTO `favorites` (`id`, `user_id`, `item_id`, `item_name`, `item_price`, `created_at`, `updated_at`) 
-- VALUES ('user1_1_1234567890', 'user1', '1', '二手笔记本电脑', 2500.00, 1234567890, 1234567890);

