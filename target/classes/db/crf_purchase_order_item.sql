CREATE TABLE `purchase_order_item` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '明细行ID',
  `order_id` BIGINT UNSIGNED NOT NULL COMMENT '关联采购单主表ID',

  -- 关联商品表
  `sku_id` BIGINT UNSIGNED NOT NULL COMMENT '关联商品表(cfg_good_sku)的ID',

  -- 业务要求：明细字段
  `purchase_price` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '采购价',
      supplier VARCHAR(100) COMMENT "供应商",
  `quantity` INT NOT NULL DEFAULT 0 COMMENT '采购数量',
  `item_total_amount` DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '明细总金额 (采购价 * 采购数量)',

  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购单明细表';