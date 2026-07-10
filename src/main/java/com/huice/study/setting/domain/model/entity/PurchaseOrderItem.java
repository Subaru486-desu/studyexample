package com.huice.study.setting.domain.model.entity;



import lombok.Getter;
import java.math.BigDecimal;

/**
 * 采购单明细领域对象
 * 注意：它没有独立的 ID，它的生命周期由 PurchaseOrder 管理
 */
@Getter
public class PurchaseOrderItem {

    private Long skuId; //单品ID
    private String supplier;  //供应商 这两个主要是为了关联
    private BigDecimal purchasePrice;  //价格  两个和钱相关的都都是BigDecimal类型
    private Integer quantity;           //数量
    private BigDecimal itemTotalAmount;  //明细总金额

    // 通过构造器创建，保证创建时数据的完整性，同时也是保证明细总金额的正确性，但是实际上这个并不好用，因为可以直接不去校验
    public PurchaseOrderItem(Long skuId, String supplier, BigDecimal purchasePrice, Integer quantity) {
        if (purchasePrice == null || quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("采购价和数量必须合法");
        }

        this.skuId = skuId;
        this.supplier = supplier;
        this.purchasePrice = purchasePrice;
        this.quantity = quantity;
        this.itemTotalAmount = purchasePrice.multiply(new BigDecimal(quantity));
        /**
         * 这是一个非常关键的细节！
         * 在 Java 中，purchasePrice 是 BigDecimal 类型，而 quantity 是 Integer（或 int）类型。BigDecimal 的 multiply() 方法只接受另一个 BigDecimal 作为参数，不能直接乘以一个普通的整数。
         * 所以，这行代码 purchasePrice.multiply(new BigDecimal(quantity)) 其实包含了两个动作：
         * new BigDecimal(quantity)：把普通的整数（数量）转换成了 BigDecimal 对象。
         * .multiply(...)：让“价格”这个 BigDecimal 对象去调用乘法方法，与转换后的“数量”相乘。
         */

    }
}