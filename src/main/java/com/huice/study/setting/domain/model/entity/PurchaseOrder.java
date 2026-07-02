package com.huice.study.setting.domain.model.entity;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 采购单聚合根 (Aggregate Root)
 */
@Getter
@Setter
public class PurchaseOrder {

    // --- 主表属性 ---
    private Long id;
    private String orderNo;
    private BigDecimal freight;
    private String remark;
    private BigDecimal totalAmount;
//明细集合，作用是用来传递采购单的明细数据，与VO中的明细集合保持一致
    private  List<PurchaseOrderItem> items = new ArrayList<>();


}