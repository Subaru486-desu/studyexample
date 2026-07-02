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