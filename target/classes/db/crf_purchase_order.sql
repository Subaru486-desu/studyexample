CREATE TABLE `purchase_order` (
                                  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                  `order_no` VARCHAR(64) NOT NULL COMMENT '采购单号 (业务要求唯一)',
                                  `tenant_id` VARCHAR(64) DEFAULT 'test' COMMENT '租户ID',
                                  `purchase_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '采购时间',
                                  `freight` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '运费',
                                  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
                                  `total_amount` DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '整单采购总金额',
                                  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
                                  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

                                  PRIMARY KEY (`id`),
                                  UNIQUE KEY `uk_order_no` (`order_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购单主表';