package com.huice.study.setting.domain.model.entity;

//充血模型，要包含数据和业务逻辑

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.huice.study.setting.domain.model.types.GoodSkuStatus;
import com.huice.study.support.core.IdGenerator;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@ToString
public class GoodSku {

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;
    /**
     * 这个类要包括数据和方法
     *
     * */
    private String tenantId;//租户ID，看来还是无法避免

    private String skuName;
    private String skuCode;
    private GoodSkuStatus status;          //枚举类型，用于后续赋值
    private BigDecimal purchasePrice;
    private String supplier;
    private LocalDateTime creatTime;
    private LocalDateTime updateTime;





    /**
     * 一个方法初始化默认值
     * 一个方法打印变化日志
     * */
    public void initDefaults(){
if (this.status == null){
    this.status= GoodSkuStatus.ACTIVE;
}

///雪花模型保证ID唯一
        this.setId(IdGenerator.nextId());
    }

    /**
     * 充血模型特点，日志排查
     * old是什么
     */


    //保证打印工单
    public String computeChangeMessage(GoodSku old) {
        if (old == null) {
            return "";
        }
        List<String> changes = new ArrayList<>();
//三个字符串字段
        if (!equals(old.getSkuName(), this.getSkuName())) {
            changes.add("商品名称" + nullToEmpty(old.getSkuName()) + "更改为" + nullToEmpty(this.getSkuName()));
        }
        if (!equals(old.getSkuCode(), this.getSkuCode())) {
            changes.add("商品编码" + nullToEmpty(old.getSkuCode()) + "更改为" + nullToEmpty(this.getSkuCode()));
        }

        if (!equals(old.getSupplier(), this.getSupplier())) {
            changes.add("供应商" + nullToEmpty(old.getSupplier())+ "更改为" + nullToEmpty(this.getSupplier()));
        }
        if(!equals(old.getStatus(),this.getStatus())){
            changes.add("商品状态"+statusName(old.getStatus())+"更改为"+statusName(this.getStatus()));
        }

        return ""+changes;
    }
//比较函数equals

    private boolean equals(Object a, Object b) {
        if (a == null && b == null) return true;
        if (a == null || b == null) return false;
        return a.equals(b);
    }
//有没有更改，没改用之前的，改了返回新的
    //处理字符串字段
    private String nullToEmpty(String s){
        return s == null ? "" : s;
    }
    //处理状态字段
    private String statusName(GoodSkuStatus status){
        return status != null ? status.getDesc() : "";
    }

}
