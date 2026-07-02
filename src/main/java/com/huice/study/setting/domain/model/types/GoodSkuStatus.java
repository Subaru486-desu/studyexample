package com.huice.study.setting.domain.model.types;


import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(type = "integer", enumAsRef = true)//告诉框架这是个整形枚举，要不然后面赋值会出问题
public enum GoodSkuStatus {
    ACTIVE(0,"使用中"),
    INACTIVE(1,"停用");

//    现在有了两个枚举状态，但是不应该只有这些，引入其他方法来增强能力
    private final int code;
    private final String desc;

    //构造函数有参构造来保证final类型非空
    GoodSkuStatus(int code, String desc){
        this.code=code;
        this.desc=desc;

    }

    //只有枚举类型也不行，得把code和枚举类型对应起来，也就是准备一个工厂方法
    @JsonCreator  //序列化
    public static GoodSkuStatus fromCode(Integer code){
        if(code==null){return null;
    }
        for (GoodSkuStatus status: values()){
            if (status.code==code) return status;
        }
        return null;

    }
    @JsonValue
    public int getCode(){return code;}

    public String getDesc(){return desc;}
}
