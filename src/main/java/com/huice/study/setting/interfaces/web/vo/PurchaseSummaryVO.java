package com.huice.study.setting.interfaces.web.vo;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

//用于给前端传数据
@Getter
@Setter
public class PurchaseSummaryVO {
//    和Entity几乎一样
private Long skuId;
    private String skuCode;
    private String skuName;
    private String supplier;
    private Integer totalQuantity;
    private BigDecimal totalAmount;
    //skuId， 商品名称，采购商 ， 数量  总金额
}
