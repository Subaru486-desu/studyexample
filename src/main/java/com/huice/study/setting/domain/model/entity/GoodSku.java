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




}
