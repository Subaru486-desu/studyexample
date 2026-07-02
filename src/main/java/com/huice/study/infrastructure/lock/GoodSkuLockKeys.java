package com.huice.study.infrastructure.lock;

public class GoodSkuLockKeys {

    public static final String GOODSKU = "GOODSKU";

    // private 构造方法：防止外部通过 new WarehouseLockKeys() 创建实例
    // 这样工具类/常量类就只能通过类名.常量名访问，不能实例化
    // 这是一种常见的设计模式：Utility Class / Constants Holder
    private GoodSkuLockKeys() {
    }
}
