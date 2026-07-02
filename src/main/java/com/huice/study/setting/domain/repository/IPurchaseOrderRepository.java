package com.huice.study.setting.domain.repository;

import com.baomidou.mybatisplus.core.metadata.IPage;

import com.huice.study.infrastructure.mapper.entity.PurchaseOrderListEntity;
import com.huice.study.setting.domain.model.query.PurchaseOrderQuery;

public interface IPurchaseOrderRepository {
    // 【修复】：改为接收 Query 对象，返回分页结果
    IPage<PurchaseOrderListEntity> queryOrderPage(PurchaseOrderQuery query);
}