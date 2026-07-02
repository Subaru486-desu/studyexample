show databases ;
create database libohan;
use libohan;
show tables ;

show index from cfg_warehouse;



CREATE TABLE IF NOT EXISTS `cfg_warehouse` (
                                               `id`              BIGINT       NOT NULL COMMENT '主键',
                                               `tenant_id`       VARCHAR(32)  NOT NULL COMMENT '租户ID',
                                               `warehouse_code`  VARCHAR(50)  NOT NULL COMMENT '仓库编码',
                                               `warehouse_name`  VARCHAR(100) NOT NULL COMMENT '仓库名称',
                                               `warehouse_type`  INT          NOT NULL DEFAULT 0 COMMENT '仓库类型 0:普通仓库 1:档口仓库 2:分销仓库',
                                               `contact_name`    VARCHAR(50)  DEFAULT NULL COMMENT '联系人',
                                               `contact_mobile`  VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
                                               `province`        VARCHAR(50)  DEFAULT NULL COMMENT '省',
                                               `city`            VARCHAR(50)  DEFAULT NULL COMMENT '市',
                                               `district`        VARCHAR(50)  DEFAULT NULL COMMENT '区',
                                               `address`         VARCHAR(200) DEFAULT NULL COMMENT '详细地址',
                                               `status`          INT          NOT NULL DEFAULT 0 COMMENT '状态 0:使用中 1:停用',
                                               `remark`          VARCHAR(500) DEFAULT NULL COMMENT '备注',
                                               `sort`            INT          DEFAULT 0 COMMENT '排序',
                                               `create_time`     DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                               `update_time`     DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
                                               PRIMARY KEY (`id`),
                                               KEY `idx_tenant_sort` (`tenant_id`, `sort`),
                                               UNIQUE KEY `uk_tenant_code` (`tenant_id`, `warehouse_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='仓库信息表';


-- 仓库操作日志表
CREATE TABLE IF NOT EXISTS `cfg_warehouse_log` (
                                                   `id`              BIGINT       NOT NULL COMMENT '主键',
                                                   `tenant_id`       VARCHAR(32)  NOT NULL COMMENT '租户ID',
                                                   `warehouse_id`   BIGINT       NOT NULL COMMENT '仓库ID',
                                                   `operator`       VARCHAR(50)  DEFAULT NULL COMMENT '操作人',
                                                   `message`        VARCHAR(500) NOT NULL COMMENT '日志内容',
                                                   `create_time`    DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                                   PRIMARY KEY (`id`),
                                                   KEY `idx_tenant_wh_time` (`tenant_id`, `warehouse_id`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='仓库操作日志表';



-- 仓库作业人员表
CREATE TABLE IF NOT EXISTS `cfg_warehouse_worker` (
                                                      `id`              BIGINT       NOT NULL COMMENT '主键',
                                                      `warehouse_id`   BIGINT       NOT NULL COMMENT '仓库ID',
                                                      `worker_no`       VARCHAR(50)  NOT NULL COMMENT '工号',
                                                      `worker_name`     VARCHAR(100) NOT NULL COMMENT '姓名',
                                                      `age`             INT          DEFAULT NULL COMMENT '年龄',
                                                      `hire_date`       DATE         DEFAULT NULL COMMENT '入职日期',
                                                      `base_salary`     DECIMAL(10,2) DEFAULT 0.00 COMMENT '基本工资',
                                                      `performance_salary` DECIMAL(10,2) DEFAULT 0.00 COMMENT '绩效工资',
                                                      `create_time`     DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                                      `update_time`     DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
                                                      PRIMARY KEY (`id`),
                                                      KEY `idx_warehouse_id` (`warehouse_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='仓库作业人员表';


CREATE TABLE IF NOT EXISTS good_sku (
    id BIGINT  UNSIGNED  AUTO_INCREMENT PRIMARY KEY COMMENT "主键id",
    name VARCHAR(100) COMMENT "商家名称",
    merchant_code VARCHAR(50) NOT NULL COMMENT "商品编码",
    status TINYINT NOT NULL DEFAULT 1 COMMENT "状态编码1-启用，0停用",
    purchase_price DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT "采购价格",
    supplier VARCHAR(100) COMMENT "供应商",
    creat_time DATETIME NOT NULL COMMENT "创建时间",
    update_time DATETIME NOT NULL COMMENT "更新时间"

) ENGINE=INNODB CHARSET "utf-8" COMMENT "货品表";



CREATE TABLE IF NOT EXISTS perchase_order(
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT "主键ID",
    order_id VARCHAR(32) NOT NULL UNIQUE COMMENT "采购单号",
    freight DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT "运费",
    purchase_time DATETIME NOT NULL COMMENT "采购时间",
    total_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT "运费",
    remark Varchar(500) DEFAULT NULL COMMENT "备注",
    creat_time DATETIME NOT NULL COMMENT "创建时间",
    update_time DATETIME NOT NULL COMMENT "更新时间"

) ENGINE =INNODB CHARSET  "utf-8" COMMENT ="采购主单表";


CREATE TABLE IF NOT EXISTS purchase_order_item(
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT "主键ID",
    order_id BIGINT NOT NULL COMMENT "用于关联主表ID",
    product_id BIGINT NOT NULL COMMENT "用于追溯",
    merchant_code VARCHAR(50) NOT NULL COMMENT "商品编码",
    supplier_name VARCHAR(100) NOT NULL COMMENT '本次采购供应商（支持修改）',
    purchase_price DECIMAL(10, 2) NOT NULL COMMENT '本次采购价（支持修改）',
    purchase_qty INT NOT NULL COMMENT '采购数量（支持修改）',
    item_total_amount DECIMAL(12, 2) NOT NULL COMMENT '采购总金额（采购价 * 采购数量）',
    creat_time DATETIME NOT NULL COMMENT "创建时间",
    update_time DATETIME NOT NULL COMMENT "更新时间"

)COMMENT ="采购单明细表";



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