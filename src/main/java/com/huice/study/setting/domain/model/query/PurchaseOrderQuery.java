package com.huice.study.setting.domain.model.query;

import lombok.Getter;
import lombok.Setter;
import java.io.Serializable;

@Getter
@Setter
public class PurchaseOrderQuery implements Serializable {

    private static final long serialVersionUID = 1L;
    private String orderNo;   // 采购单号
    private String skuCode;   // 商品编码
    private String skuName;   // 商品名称
    private String supplier;  // 供应商

    // 分页参数
    private Integer currentPage;
    private Integer pageSize;
}