package com.huice.study.infrastructure.mapper.entity;


//只包含数据，没有行为，单纯的映射工具

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Getter
@Setter
@TableName("cfg_good_sku")
//继承Serializable，可以被序列化
public class GoodSkuEntity implements Serializable {
    private static final long serialVersionUID = 1L;//序列化
//    反序列化和雪花模型后面再导入，先处理数据
@TableId(value = "id", type = IdType.ASSIGN_ID)//id设为主键
private Long id;
private String tenantId;

    private String skuName;
    private String skuCode;
    private Integer status;       //不用布尔型是为了未来可扩展，如果增加休整中这种操作不用改那么多
    private BigDecimal purchasePrice;
    private String supplier;

//用于保证商家编码唯一
    private LocalDateTime create_time;
    private LocalDateTime update_time;
}
