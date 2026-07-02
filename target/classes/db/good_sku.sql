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