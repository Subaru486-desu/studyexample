package com.huice.study.setting.repository;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;


import com.huice.study.infrastructure.mapper.IPurchaseOrderMapper;
import com.huice.study.infrastructure.mapper.entity.PurchaseOrderEntity;
import com.huice.study.infrastructure.mapper.entity.PurchaseOrderListEntity;
import com.huice.study.setting.domain.model.query.PurchaseOrderQuery;
import com.huice.study.setting.domain.repository.IPurchaseOrderRepository;
import com.huice.study.support.core.tenant.TenantContextHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

@Repository
public class PurchaseOrderRepositoryImpl implements IPurchaseOrderRepository {

    // 【修复】：注入正确的 Mapper 接口名
    @Autowired
    private IPurchaseOrderMapper purchaseOrderMapper;
//分页查询采购单列表
    @Override
    public IPage<PurchaseOrderListEntity> queryOrderPage(PurchaseOrderQuery query) {
        // 1. 构建 MyBatis-Plus 的分页对象
        Page<PurchaseOrderListEntity> page = new Page<>(query.getCurrentPage(), query.getPageSize());

        // 2. 调用 Mapper 层执行带动态 SQL 的分页查询,换成
        // 修改：从请求上下文中取租户ID，这个值来自请求头 X-Tenant-Id。---486sesu--
        String tenantId = TenantContextHolder.ensureTenantId();
        return purchaseOrderMapper.orderSelectPageByConditions(page, query, tenantId);
    }

    @Override
    public PurchaseOrderEntity findById(Long id) {
        String tenantId = TenantContextHolder.ensureTenantId();
        // 修改：查询单个采购单时也带上 tenantId，防止查到其他租户的数据。---486desu--
        return purchaseOrderMapper.selectByIdAndTenantId(id, tenantId);
    }
}
