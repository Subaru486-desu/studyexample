package com.huice.study.infrastructure.mapper.entity;

import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Repository;

import java.io.Serializable;
import java.math.BigDecimal;
@Getter
@Setter
public class PurchaseSummaryEntity implements Serializable {
    private Long skuId;
    private String skuCode;
    private String skuName;
    private String supplier;
    private Integer totalQuantity;
    private BigDecimal totalAmount;
    //skuId， 商品名称，采购商 ， 数量  总金额
}
