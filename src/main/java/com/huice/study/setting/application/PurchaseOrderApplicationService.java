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
import com.huice.study.support.core.tenant.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor // 自动生成包含所有 final 字段的构造函数，方便依赖注入
public class PurchaseOrderApplicationService {
//不用自己手动写final
    @Resource
    private   IPurchaseOrderRepository purchaseOrderRepository;//主要是page查询要用
    @Resource
    private  IPurchaseOrderMapper purchaseOrderMapper;
    @Resource
    private  IPurchaseOrderItemMapper purchaseOrderItemMapper;

    /**
     * 编辑采购单时使用：根据采购单 id 查询主表和明细，返回给前端表单回显。---486desu--
     */
    public PurchaseOrderListVO getPurchaseOrderById(Long id) {
        // 修改：单个采购单主表查询交给仓储层，ApplicationService 只负责组织业务流程。---486desu--
        PurchaseOrderEntity orderEntity = purchaseOrderRepository.findById(id);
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

        // 修改：用 for 循环，把每条 Entity 转成一条 VO”，
        List<PurchaseOrderListVO> voList = new ArrayList<>();
        for (PurchaseOrderListEntity entity : entityPage.getRecords()) {
            if (entity == null) {
                continue;
            }
            PurchaseOrderListVO vo = buildPurchaseOrderListVO(entity);
            voList.add(vo);
        }

        // 3. 组装返回给前端的分页对象
        Page<PurchaseOrderListVO> voPage = new Page<>(entityPage.getCurrent(), entityPage.getSize(), entityPage.getTotal());
        voPage.setRecords(voList);
        return voPage;
    }

    /**
     * 把查询出来的 ListEntity 转成前端需要的 VO。
     * 修改：把字段转换单独拆出来，分页方法只负责“查数据、组装分页”。---486desu--
     */
    private PurchaseOrderListVO buildPurchaseOrderListVO(PurchaseOrderListEntity entity) {
        PurchaseOrderListVO vo = new PurchaseOrderListVO();

        vo.setId(entity.getId());
        vo.setOrderNo(entity.getOrderNo());
        vo.setPurchaseTime(entity.getPurchaseTime());

        vo.setSkuName(defaultString(entity.getSkuName()));
        vo.setSupplier(defaultString(entity.getSupplier()));
        vo.setSkuCode(defaultString(entity.getSkuCode()));
        vo.setRemark(defaultString(entity.getRemark()));

        vo.setFreight(defaultBigDecimal(entity.getFreight()));
        vo.setTotalAmount(defaultBigDecimal(entity.getTotalAmount()));
        vo.setPurchasePrice(defaultBigDecimal(entity.getPurchasePrice()));
        vo.setQuantity(defaultInteger(entity.getQuantity()));
        return vo;
    }

//    准备三个默认值来处理
    private String defaultString(String value) {
        return value == null ? "" : value;
    }

    private BigDecimal defaultBigDecimal(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private Integer defaultInteger(Integer value) {
        return value == null ? 0 : value;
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

            // 修改：后端根据 quantity * purchasePrice 计算明细金额和采购单总金额，不再使用前端传来的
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
