package com.huice.study.setting.interfaces.web.vo;

import com.huice.study.setting.domain.model.entity.GoodSku;
import com.huice.study.setting.domain.model.types.GoodSkuStatus;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

//这个是给前端展示的内容
@Getter
@Setter
public class GoodSkuVO {
    private Long id;
    private String skuName;
    private String skuCode;
    private GoodSkuStatus status;          //枚举类型，用于后续赋值
    private BigDecimal purchasePrice;
    private String supplier;
    private LocalDateTime creatTime;
    private LocalDateTime updateTime;


    public static GoodSkuVO of(GoodSku goodSku){
        GoodSkuVO vo=new GoodSkuVO();
        vo.setId(goodSku.getId());
        vo.setStatus(goodSku.getStatus());//这个要修改为能给前端看的类型

        vo.setSkuCode(goodSku.getSkuCode());
        vo.setSkuName(goodSku.getSkuName());
        vo.setPurchasePrice(goodSku.getPurchasePrice());
        vo.setSupplier(goodSku.getSupplier());
        vo.setCreatTime(goodSku.getCreatTime());
        vo.setUpdateTime(goodSku.getUpdateTime());
        return vo;


    }
}
