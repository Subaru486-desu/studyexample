package com.huice.study.setting.application;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
import com.huice.study.support.core.tenant.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor // 自动生成包含所有 final 字段的构造函数，方便依赖注入
public class PurchaseOrderApplicationService {

    private final IPurchaseOrderRepository purchaseOrderRepository;
    private final IPurchaseOrderMapper purchaseOrderMapper;
    private final IPurchaseOrderItemMapper purchaseOrderItemMapper;

    /**
     * 编辑采购单时使用：根据采购单 id 查询主表和明细，返回给前端表单回显。---486desu--
     */
    public PurchaseOrderListVO getPurchaseOrderById(Long id) {
        String tenantId = TenantContextHolder.ensureTenantId();

        PurchaseOrderEntity orderEntity = purchaseOrderMapper.selectOne(
                new LambdaQueryWrapper<PurchaseOrderEntity>()
                        .eq(PurchaseOrderEntity::getId, id)
                        .eq(PurchaseOrderEntity::getTenantId, tenantId)
        );
        if (orderEntity == null) {
            return null;
        }

        PurchaseOrderListVO vo = new PurchaseOrderListVO();
        vo.setId(orderEntity.getId());
        vo.setOrderNo(orderEntity.getOrderNo());
        vo.setPurchaseTime(orderEntity.getPurchaseTime());
        vo.setFreight(orderEntity.getFreight());
        vo.setRemark(orderEntity.getRemark());
        vo.setTotalAmount(orderEntity.getTotalAmount());
        vo.setItems(purchaseOrderItemMapper.selectItemsByOrderId(id));
        return vo;
    }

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
            if (entity != null) {
//Id用于后面修改创建使用的主表
                vo.setId(entity.getId());


                vo.setOrderNo(entity.getOrderNo());
                vo.setPurchaseTime(entity.getPurchaseTime());

                // 给字符串字段设置默认空字符串，防止后续处理报空指针
                vo.setSkuName(entity.getSkuName() != null ? entity.getSkuName() : "");
                vo.setSupplier(entity.getSupplier() != null ? entity.getSupplier() : "");
                vo.setSkuCode(entity.getSkuCode() != null ? entity.getSkuCode() : "");
                vo.setRemark(entity.getRemark() != null ? entity.getRemark() : "");

                // 给数字字段设置默认值（如 0 或 BigDecimal.ZERO），防止计算时报错
                vo.setFreight(entity.getFreight() != null ? entity.getFreight() : BigDecimal.ZERO);
                vo.setTotalAmount(entity.getTotalAmount() != null ? entity.getTotalAmount() : BigDecimal.ZERO);
                vo.setPurchasePrice(entity.getPurchasePrice() != null ? entity.getPurchasePrice() : BigDecimal.ZERO);
                vo.setQuantity(entity.getQuantity() != null ? entity.getQuantity() : 0);
            }



            return vo;
        }).collect(Collectors.toList());

        // 3. 组装返回给前端的分页对象
        Page<PurchaseOrderListVO> voPage = new Page<>(entityPage.getCurrent(), entityPage.getSize(), entityPage.getTotal());
        voPage.setRecords(voList);
        return voPage;
    }

    /**
     * 创建采购单（包含主表和明细表）
     * 1. 检查明细不能为空
     * 2. 循环明细，计算每条明细金额 itemTotalAmount
     * 3. 累加出采购单明细总金额 totalAmount
     * 4. 运费 freight 为空时按 0 处理
     * 5. 主表 totalAmount = 明细总金额 + 运费
     * 6. 插入 purchase_order，拿到 orderEntity.id
     * 7. 给每条明细设置 orderId
     * 8. 批量插入 purchase_order_item
     */

        @Transactional(rollbackFor = Exception.class)
        public void createPurchaseOrder(PurchaseOrderListVO vo) {
            if (CollectionUtils.isEmpty(vo.getItems())) {
                throw new IllegalArgumentException("purchase order items cannot be empty");
            }

            // 修改：后端根据 quantity * purchasePrice 计算明细金额和采购单总金额，不再使用前端传来的 totalAmount。---486sesu--
            BigDecimal totalAmount = BigDecimal.ZERO;
            List<PurchaseOrderItemEntity> itemEntities = new ArrayList<>();

            for (PurchaseOrderItemVO itemVO : vo.getItems()) {
                PurchaseOrderItemEntity itemEntity = new PurchaseOrderItemEntity();

                Integer quantityValue = itemVO.getQuantity() == null ? 0 : itemVO.getQuantity();
                BigDecimal quantity = new BigDecimal(quantityValue);


                BigDecimal purchasePrice = itemVO.getPurchasePrice() == null ? BigDecimal.ZERO : itemVO.getPurchasePrice();
                BigDecimal itemTotalAmount = quantity.multiply(purchasePrice);

                totalAmount = totalAmount.add(itemTotalAmount);
//这个很重要，用来关联商品表
                itemEntity.setSkuId(itemVO.getSkuId());
//数量计算增减判空
                itemEntity.setQuantity(quantityValue);




                itemEntity.setPurchasePrice(purchasePrice);
                itemEntity.setSupplier(itemVO.getSupplier());
                itemEntity.setTotalAmount(itemTotalAmount);

                itemEntities.add(itemEntity);
            }

            //判断运费是否为空
            BigDecimal freight = vo.getFreight() == null ? BigDecimal.ZERO : vo.getFreight();

            PurchaseOrderEntity orderEntity = new PurchaseOrderEntity();
            orderEntity.setOrderNo(vo.getOrderNo());
            orderEntity.setPurchaseTime(vo.getPurchaseTime());
            orderEntity.setFreight(freight);
            orderEntity.setRemark(vo.getRemark());
            orderEntity.setTotalAmount(totalAmount.add(freight));
            orderEntity.setTenantId(TenantContextHolder.ensureTenantId());

            purchaseOrderMapper.insertOrder(orderEntity);

            for (PurchaseOrderItemEntity itemEntity : itemEntities) {
                itemEntity.setOrderId(orderEntity.getId());
            }

            purchaseOrderItemMapper.batchInsertItems(itemEntities);
        }









        //更新方法，主表update，明细表先删后插
        @Transactional(rollbackFor = Exception.class)
        public void updatePurchaseOrder(PurchaseOrderListVO vo) {
            if (vo.getId() == null) {
                throw new IllegalArgumentException("purchase order id cannot be empty");
            }
            if (CollectionUtils.isEmpty(vo.getItems())) {
                throw new IllegalArgumentException("purchase order items cannot be empty");
            }

            // 修改：更新采购单时重新计算明细金额和主表总金额，然后删除旧明细并插入新明细。---486sesu--
            BigDecimal totalAmount = BigDecimal.ZERO;
            List<PurchaseOrderItemEntity> itemEntities = new ArrayList<>();

            for (PurchaseOrderItemVO itemVO : vo.getItems()) {
                PurchaseOrderItemEntity itemEntity = new PurchaseOrderItemEntity();

                Integer quantityValue = itemVO.getQuantity() == null ? 0 : itemVO.getQuantity();
                BigDecimal quantity = new BigDecimal(quantityValue);
                BigDecimal purchasePrice = itemVO.getPurchasePrice() == null ? BigDecimal.ZERO : itemVO.getPurchasePrice();
                BigDecimal itemTotalAmount = quantity.multiply(purchasePrice);

                totalAmount = totalAmount.add(itemTotalAmount);

                itemEntity.setOrderId(vo.getId());
                itemEntity.setSkuId(itemVO.getSkuId());
                itemEntity.setQuantity(quantityValue);
                itemEntity.setPurchasePrice(purchasePrice);
                itemEntity.setSupplier(itemVO.getSupplier());
                itemEntity.setTotalAmount(itemTotalAmount);

                itemEntities.add(itemEntity);
            }

            BigDecimal freight = vo.getFreight() == null ? BigDecimal.ZERO : vo.getFreight();

            PurchaseOrderEntity orderEntity = new PurchaseOrderEntity();
            orderEntity.setId(vo.getId());
            orderEntity.setOrderNo(vo.getOrderNo());
            orderEntity.setPurchaseTime(vo.getPurchaseTime());
            orderEntity.setFreight(freight);
            orderEntity.setRemark(vo.getRemark());
            orderEntity.setTotalAmount(totalAmount.add(freight));

            String tenantId = TenantContextHolder.ensureTenantId();

            purchaseOrderMapper.updateOrderByIdAndTenantId(orderEntity, tenantId);
            purchaseOrderItemMapper.deleteByOrderId(vo.getId());
            purchaseOrderItemMapper.batchInsertItems(itemEntities);
        }
}
