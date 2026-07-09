package com.huice.study.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.huice.study.infrastructure.mapper.entity.PurchaseOrderEntity;
import com.huice.study.infrastructure.mapper.entity.PurchaseOrderListEntity;

import com.huice.study.setting.domain.model.query.PurchaseOrderQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface IPurchaseOrderMapper extends BaseMapper<PurchaseOrderEntity> {

    /**
     * 分页+条件查询采购单列表（联合查询）
     * 【修正】：去掉了 @Param("query")，直接传对象，以配合 XML 中的 test="orderNo"
     */
//        IPage<PurchaseOrderListEntity> selectPageByConditions (@Param("page") Page<PurchaseOrderListEntity> page, @Param("query") PurchaseOrderQuery query);

        // 修改：分页查询增加 tenantId 参数，对应前端请求头 X-Tenant-Id 传来的租户。---486sesu--
        IPage<PurchaseOrderListEntity> orderSelectPageByConditions(@Param("page") Page<PurchaseOrderListEntity> page, @Param("query") PurchaseOrderQuery query, @Param("tenantId") String tenantId);
//
    // 修改：给仓储层使用的单个采购单查询方法，按 id + tenantId 查询。---486desu--
    PurchaseOrderEntity selectByIdAndTenantId(@Param("id") Long id, @Param("tenantId") String tenantId);

    /**
     * 创建采购单
     * 【修正】：去掉了多余的 tenantId 参数，因为 Entity 里已经包含了 tenantId,插入用原版entity
     */
    int insertOrder(PurchaseOrderEntity entity);
//    int insertOrder(PurchaseOrderEntity entity);


    // 修改：根据 id + tenantId 更新采购单主表，防止跨租户更新。---486sesu--
    int updateOrderByIdAndTenantId(@Param("entity") PurchaseOrderEntity entity,
                                   @Param("tenantId") String tenantId);

}
