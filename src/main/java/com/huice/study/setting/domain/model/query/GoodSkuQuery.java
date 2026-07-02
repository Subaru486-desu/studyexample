package com.huice.study.setting.domain.model.query;

import java.io.Serializable;
import java.math.BigDecimal;

public class GoodSkuQuery implements Serializable {
    private long id;
    private String name;
    private String sku_code;
    private Integer status;       //不用布尔型是为了未来可扩展，如果增加休整中这种操作不用改那么多
    private BigDecimal purchase_price;
    private String supplier;

}
