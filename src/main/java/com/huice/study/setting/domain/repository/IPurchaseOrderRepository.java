package com.huice.study.setting.domain.repository;

import com.baomidou.mybatisplus.core.metadata.IPage;

import com.huice.study.infrastructure.mapper.entity.PurchaseOrderEntity;
import com.huice.study.infrastructure.mapper.entity.PurchaseOrderListEntity;
import com.huice.study.setting.domain.model.query.PurchaseOrderQuery;

public interface IPurchaseOrderRepository {
    // 【修复】：改为接收 Query 对象，返回分页结果
    IPage<PurchaseOrderListEntity> queryOrderPage(PurchaseOrderQuery query);

    // 修改：按 id 查询单个采购单主表，租户判断放到仓储层处理，ApplicationService 更容易理解。---486desu--
    PurchaseOrderEntity findById(Long id);
}
