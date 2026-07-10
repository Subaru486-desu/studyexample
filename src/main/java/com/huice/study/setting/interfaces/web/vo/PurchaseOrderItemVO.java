package com.huice.study.setting.interfaces.web.vo;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class PurchaseOrderItemVO {
    private Long skuId;
    // 编辑采购单时需要把商品编码和名称回显到明细表格。
    private String skuCode;
    private String skuName;
    private String supplier;
    private BigDecimal purchasePrice;
    private Integer quantity;
    private BigDecimal totalAmount;
}
