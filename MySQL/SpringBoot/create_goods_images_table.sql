-- 创建商品图片表
-- 用于存储商品的图片信息，通过goods_id关联goods表

CREATE TABLE IF NOT EXISTS `goods_images` (
    `id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '图片ID（自增）',
    `goods_id` INT NOT NULL COMMENT '商品ID，关联goods表的id',
    `image_url` VARCHAR(500) NOT NULL COMMENT '图片URL（可以是相对路径或完整URL）',
    `image_order` INT DEFAULT 0 COMMENT '图片排序（用于多图排序）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    -- 外键约束：关联goods表
    CONSTRAINT `fk_goods_images_goods` 
        FOREIGN KEY (`goods_id`) 
        REFERENCES `goods` (`id`) 
        ON DELETE CASCADE 
        ON UPDATE CASCADE,
    
    -- 索引：提高查询性能
    INDEX `idx_goods_id` (`goods_id`),
    INDEX `idx_image_order` (`goods_id`, `image_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品图片表';


