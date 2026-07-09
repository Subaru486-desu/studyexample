package com.huice.study.setting.domain.model.query;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
@Getter
@Setter
public class PurchaseSummaryQuery implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long currentPage = 1L;   // ★ Long（包装类型）— 默认 null，如果前端不传就不分页
    private Long pageSize = 10L;
    //用于分页查询
    private String skuSup;

}
