package com.huice.study.infrastructure.mapper.entity;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;//序列化，可以写入文件
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Getter
@Setter
public class PurchaseOrderListEntity implements Serializable {

    private Long id;
    private String orderNo;
    private LocalDateTime purchaseTime;
    private BigDecimal totalAmount;
    private BigDecimal freight;
    private String remark;

    //    明细表和商品表
    private String skuName;
    private String skuCode;


    private String supplier;

    private BigDecimal purchasePrice;
    private Integer quantity; //数量

}
