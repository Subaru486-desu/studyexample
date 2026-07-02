package com.huice.study.setting.interfaces.web.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class PurchaseOrderItemVO {
    private Long skuId;
    private String supplier;
    private BigDecimal purchasePrice;
    private Integer quantity;
    private BigDecimal totalAmount;
}