package com.huice.study.setting.interfaces.web.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class PurchaseOrderItemVO {
    private Long skuId;
    // 编辑采购单时需要把商品编码和名称回显到明细表格。---486desu--
    private String skuCode;
    private String skuName;
    private String supplier;
    private BigDecimal purchasePrice;
    private Integer quantity;
    private BigDecimal totalAmount;
}
