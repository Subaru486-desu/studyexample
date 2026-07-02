package com.huice.study.setting.application;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;


import com.huice.study.infrastructure.mapper.IPurchaseOrderItemMapper;
import com.huice.study.infrastructure.mapper.IPurchaseOrderMapper;
import com.huice.study.infrastructure.mapper.entity.PurchaseOrderEntity;
import com.huice.study.infrastructure.mapper.entity.PurchaseOrderItemEntity;
import com.huice.study.infrastructure.mapper.entity.PurchaseOrderListEntity;

import com.huice.study.setting.domain.model.query.PurchaseOrderQuery;
import com.huice.study.setting.domain.repository.IPurchaseOrderRepository;
import com.huice.study.setting.interfaces.web.vo.PurchaseOrderListVO;
import com.huice.study.setting.interfaces.web.vo.PurchaseOrderItemVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor // 自动生成包含所有 final 字段的构造函数，方便依赖注入
public class PurchaseOrderApplicationService {

    private final IPurchaseOrderRepository purchaseOrderRepository;
    private final IPurchaseOrderMapper purchaseOrderMapper;
    private final IPurchaseOrderItemMapper purchaseOrderItemMapper;

    /**
     * 1. 分页查询采购单列表
     * 核心动作：调用仓储层查出 Entity 列表，然后在 Service 层将其转换为 VO 返回给前端。
     */
    public IPage<PurchaseOrderListVO> queryPurchaseOrderPage(PurchaseOrderQuery query) {
        // 1. 调用仓储层查出分页数据（底层是贫血的 ListEntity）
        IPage<PurchaseOrderListEntity> entityPage = purchaseOrderRepository.queryOrderPage(query);

        // 2. 将 Entity 转换为 VO
        List<PurchaseOrderListVO> voList = entityPage.getRecords().stream().map(entity -> {
            PurchaseOrderListVO vo = new PurchaseOrderListVO();

            // 九个字段全部传给VO
            vo.setOrderNo(entity.getOrderNo());
//            vo.setPurchaseTime(entity.getPurchaseTime());
            vo.setFreight(entity.getFreight());
//            vo.setTotalAmount(entity.getTotalAmount());
//            vo.setSkuName(entity.getSkuName());
//            vo.setSupplier(entity.getSupplier());
//            vo.setPurchasePrice(entity.getPurchasePrice());
//            vo.setQuantity(entity.getQuantity());
//            vo.setSkuCode(entity.getSkuCode());



            return vo;
        }).collect(Collectors.toList());

        // 3. 组装返回给前端的分页对象
        Page<PurchaseOrderListVO> voPage = new Page<>(entityPage.getCurrent(), entityPage.getSize(), entityPage.getTotal());
        voPage.setRecords(voList);
        return voPage;
    }

    /**
     * 2. 创建采购单（包含主表和明细表）
     * 核心动作：计算总金额、保存主表、保存明细表。必须加 @Transactional 保证数据一致性。
     */
    @Transactional(rollbackFor = Exception.class)
    public void createPurchaseOrder(PurchaseOrderListVO vo) {
        // 1. 校验明细不能为空
        if (CollectionUtils.isEmpty(vo.getItems())) {
            throw new IllegalArgumentException("采购单明细不能为空");
        }

        // 2. 计算主表总金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (PurchaseOrderItemVO itemVO : vo.getItems()) {
            totalAmount = totalAmount.add(itemVO.getTotalAmount());
        }

        // 3. 组装并保存主表 Entity（传统手动赋值方式）
        PurchaseOrderEntity orderEntity = new PurchaseOrderEntity();
        orderEntity.setOrderNo(vo.getOrderNo());
        orderEntity.setPurchaseTime(vo.getPurchaseTime());
        orderEntity.setFreight(vo.getFreight());
        orderEntity.setRemark(vo.getRemark());

        // ... 其他主表字段请根据实际 VO 和 Entity 补充
        orderEntity.setTotalAmount(totalAmount);
        orderEntity.setTenantId("test");


        purchaseOrderMapper.insertOrder(orderEntity);

        // 4. 组装并批量保存明细表 Entity，这个不能直接用vo了，因为VO里面有多个Item，得提取到list
        List<PurchaseOrderItemEntity> itemEntities = vo.getItems().stream().map(itemVO -> {
            PurchaseOrderItemEntity itemEntity = new PurchaseOrderItemEntity();
            itemEntity.setOrderId(orderEntity.getId()); // 关联主表ID
            itemEntity.setSkuId(itemVO.getSkuId());
            itemEntity.setQuantity(itemVO.getQuantity());
            itemEntity.setPurchasePrice(itemVO.getPurchasePrice());
            itemEntity.setTotalAmount(itemVO.getTotalAmount());
            // ... 其他明细字段请根据实际 VO 和 Entity 补充
            return itemEntity;
        }).collect(Collectors.toList());

        purchaseOrderItemMapper.batchInsertItems(itemEntities);
    }
}