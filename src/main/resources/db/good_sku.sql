CREATE TABLE IF NOT EXISTS cfg_good_sku (
                                        id BIGINT  UNSIGNED  AUTO_INCREMENT PRIMARY KEY COMMENT "主键id",
                                        `tenant_id`       VARCHAR(64)   COMMENT '租户ID',
                                        sku_name VARCHAR(100) COMMENT "商家名称",
    sku_code VARCHAR(50) NOT NULL COMMENT "商品编码",
    status TINYINT NOT NULL DEFAULT 0 COMMENT "状态编码0-启用，1-停用",
    purchase_price DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT "采购价格",
    supplier VARCHAR(100) COMMENT "供应商",
    creat_time DATETIME DEFAULT NULL COMMENT "创建时间",
    update_time DATETIME DEFAULT NULL COMMENT "更新时间"

    ) ENGINE=INNODB CHARSET "utf8" COMMENT "货品表";

insert into cfg_good_sku

show databases
use libohan
show tables
drop table cfg_good_sku
#时间还是保留，准备一个时间也好

INSERT INTO `cfg_good_sku` (
    `id`,
    `tenant_id`,
    `sku_name`,
    `sku_code`,
    `status`,
    `purchase_price`,
    `supplier`,
    `create_time`,
    `update_time`
) VALUES (
             1800000000000000001,           -- 模拟雪花算法生成的 ID
             'default',                     -- 默认租户 ID
             '测试商品A',                    -- 商品名称
             'SKU-TEST-001',                -- 商品编码
             0,                             -- 状态：0-启用
             99.50,                         -- 采购价
             '测试供应商',                   -- 供应商
             NOW(),                         -- 创建时间：当前时间
             NOW()                          -- 更新时间：当前时间
         );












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