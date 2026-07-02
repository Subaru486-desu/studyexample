package com.huice.study.setting.domain.model.query;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;


@Setter
@Getter
public class GoodSkuQuery implements Serializable {

////query 是为了保证前端
    private static final long serialVersionUID = 1L;

    /**
     * 背景：你发现这个 Query 类实现了 Serializable 接口。这意味着这个对象可以被“打包”成字节流，用于网络传输（比如发给前端、发给微服务）或者存入 Redis 缓存。
     * 为什么要有它：当对象被打包后，如果以后你修改了这个类的代码（比如加了一个新的搜索字段），再把它解包还原时，Java 底层会检查版本号。如果版本号对不上，程序就会直接报错（InvalidClassException）。
     * 为什么要写 1L：如果你不手动写这行代码，Java 编译器会根据你的类结构自动生成一个哈希值作为版本号。只要你改了一丁点代码，这个自动生成的版本号就会变，导致旧数据无法还原。手动写死 1L，相当于给这个类发了一张“永久身份证”，以后随便改代码，只要你不手动改这个版本号，旧数据就能正常反序列化。
     */




    // --- 1. 筛选条件 (对应顶部的搜索框) ---

    /**
     * 规格名称 / 单品名称
     * 业务含义：支持模糊搜索。用户输入“剪刀”，应能搜到“剪刀-红色”、“大号剪刀”。
     */
    private String skuName;

    /**
     * 商家编码
     * 业务含义：通常支持精确匹配或前缀匹配。用于快速定位特定商品。
     */
    private String skuCode;

    /**
     * 状态 (可选)
     * 业务含义：虽然截图中没明确画出状态下拉框，但既然有“批量停用/启用”，
     * 列表页通常也需要能筛选出“已停用”的数据。
     * 建议使用 Integer 包装类，null 代表查所有，0/1 代表具体状态。
     */
    private Integer status;

    // --- 2. 分页参数 (对应底部的翻页器) ---

    /**
     * 当前页码
     * 默认第 1 页
     */
    private Long currentPage = 1L;

    /**
     * 每页条数
     * 截图显示默认为 2000条/页（这个数值很大，实际开发建议限制最大值防止OOM）
     */
    private Long pageSize = 20L; // 代码里给个安全默认值，前端可以传 2000
}


