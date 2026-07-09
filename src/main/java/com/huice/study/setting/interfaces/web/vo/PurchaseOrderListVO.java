package com.huice.study.setting.interfaces.web.vo;

import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 采购单列表展示视图对象，因为不能用一个实体来装，所以用一个视图列表来装返回给前端的数据，但是肯定要有个地方去装配这个VO,
 */

@Getter
@Setter// 如果用了 Lombok，通常会自动生成
@NoArgsConstructor // 确保有无参构造
public class PurchaseOrderListVO {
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
    private Integer quantity;

    private LocalDateTime createTime;






    // 在 PurchaseOrderListVO 中增加：


    // 用于接收前端创建采购单时传入的明细
    private List<PurchaseOrderItemVO> items;







}