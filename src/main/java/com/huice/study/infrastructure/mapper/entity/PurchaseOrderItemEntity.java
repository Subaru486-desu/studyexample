package com.huice.study.infrastructure.mapper.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;

//
@Getter
@Setter
@TableName("purchase_order_item")
//引入接口实现CRUD
public class PurchaseOrderItemEntity implements Serializable {
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    //字段--id，order_id, sku_id用于连接表，供应商，价格，数量，总价
    private Long id;

    private Long orderId;
    private Long skuId;
    private String supplier;
    private BigDecimal purchasePrice;
    private Integer quantity;
    private BigDecimal totalAmount;
}