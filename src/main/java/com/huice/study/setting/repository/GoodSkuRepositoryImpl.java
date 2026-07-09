package com.huice.study.setting.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.huice.study.infrastructure.mapper.IGoodSkuMapper;
import com.huice.study.infrastructure.mapper.entity.GoodSkuEntity;
import com.huice.study.infrastructure.mapper.entity.WarehouseEntity;
import com.huice.study.setting.domain.model.entity.GoodSku;
import com.huice.study.setting.domain.model.entity.Warehouse;
import com.huice.study.setting.domain.model.query.GoodSkuQuery;
import com.huice.study.setting.domain.model.query.WarehouseQuery;
import com.huice.study.setting.domain.model.types.GoodSkuStatus;
import com.huice.study.setting.domain.repository.IGoodSkuRepository;
import com.huice.study.support.core.tenant.TenantContextHolder;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

@Repository
public class GoodSkuRepositoryImpl implements IGoodSkuRepository {
    @Resource
    private IGoodSkuMapper goodSkuMapper;//声明了应该基础设施层的,用于crud操作

    public IPage<GoodSku> findPage(GoodSkuQuery query) {
        String tenantId = TenantContextHolder.ensureTenantId();
//将四个方法实现
        Page<GoodSkuEntity> page = new Page<>(query.getCurrentPage(), query.getPageSize());
        IPage<GoodSkuEntity> entityPage = goodSkuMapper.selectPageByConditions(page, query, tenantId);
        return entityPage.convert(this::toDomain);
    }

    //这是干啥的？
    @Override
    public GoodSku findById(Long id) {
        String tenantId = TenantContextHolder.ensureTenantId();
        GoodSkuEntity entity = goodSkuMapper.selectByIdAndTenantId(id, tenantId);
        if (entity == null) {
            return null;
        }
        return toDomain(entity);
    }


    //对领域层模型的操作
    @Override
    public Long save(GoodSku goodSku) {
        String tenantId = TenantContextHolder.ensureTenantId();
        GoodSkuEntity entity = toEntity(goodSku);
        entity.setTenantId(tenantId);
        goodSkuMapper.insert(entity);
        return entity.getId();
    }


    @Override
    public void update(GoodSku goodSku) {
        String tenantId = TenantContextHolder.ensureTenantId();
        GoodSkuEntity entity = toEntity(goodSku);
        goodSkuMapper.updateByIdAndTenantId(entity, tenantId);
    }


    @Override
    public void deleteById(Long id) {
        String tenantId = TenantContextHolder.ensureTenantId();
        goodSkuMapper.deleteByIdAndTenantId(id, tenantId);
    }


    //    进行设施层entity到领域层entity的转换  这两个东西要去理解
    private GoodSku toDomain(GoodSkuEntity entity) {
        if (entity == null) {
            return null;
        }
        GoodSku goodSku = new GoodSku();
        goodSku.setId(entity.getId());
        goodSku.setSkuName(entity.getSkuName());
        goodSku.setSkuCode(entity.getSkuCode());
        goodSku.setPurchasePrice(entity.getPurchasePrice());
        goodSku.setSupplier(entity.getSupplier());
        // 将数据库中的整数状态转换为领域层的枚举对象
        goodSku.setStatus(GoodSkuStatus.fromCode(entity.getStatus()));

        // 如果后续需要时间字段，可以在这里补充
        // goodSku.setCreatTime(entity.getCreatTime());
        // goodSku.setUpdateTime(entity.getUpdateTime());

        return goodSku;

    }


    private GoodSkuEntity toEntity(GoodSku goodSku) {
        if (goodSku == null) {
            return null;
        }
        GoodSkuEntity entity = new GoodSkuEntity();
        entity.setId(goodSku.getId());
        entity.setSkuName(goodSku.getSkuName());
        entity.setSkuCode(goodSku.getSkuCode());
        entity.setPurchasePrice(goodSku.getPurchasePrice());
        entity.setSupplier(goodSku.getSupplier());
        // 将领域层的枚举对象转换为数据库中的整数状态
        // 这里做了防御性处理，防止状态为 null 时引发空指针
        if (goodSku.getStatus() != null) {
            entity.setStatus(goodSku.getStatus().getCode());
        }
        return entity;
    }



    // ... 你原有的 findPage, findById, save, update, deleteById, toDomain, toEntity 方法保持不变 ...

    /**
     * 批量更新状态
     * 【修正点】：必须使用 GoodSkuEntity，并且加上租户隔离
     */
    @Override
    public void batchUpdateStatus(List<Long> ids, Integer status) {
        String tenantId = TenantContextHolder.ensureTenantId();

        LambdaUpdateWrapper<GoodSkuEntity> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(GoodSkuEntity::getTenantId, tenantId) // 加上租户隔离
                .in(GoodSkuEntity::getId, ids)            // 注意：这里用的是 Entity
                .set(GoodSkuEntity::getStatus, status);   // 注意：这里用的是 Entity

        goodSkuMapper.update(null, wrapper);
    }

    /**
     * 检查状态码是否被占用
     * 【修正点】：必须使用 GoodSkuEntity，并且加上租户隔离
     */
    @Override
    public boolean existsByStatusCodeAndStatus(String statusCode, Integer status) {
        String tenantId = TenantContextHolder.ensureTenantId();

        LambdaQueryWrapper<GoodSkuEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GoodSkuEntity::getTenantId, tenantId)       // 加上租户隔离
                .eq(GoodSkuEntity::getSkuCode, statusCode)      // 注意：这里用的是 Entity，且字段名是 skuCode
                .eq(GoodSkuEntity::getStatus, status);          // 注意：这里用的是 Entity

        return goodSkuMapper.selectCount(wrapper) > 0;
    }

    @Override
    public boolean existsActiveSkuCodeExceptIds(String skuCode, List<Long> excludeIds) {
        String tenantId = TenantContextHolder.ensureTenantId();

        LambdaQueryWrapper<GoodSkuEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GoodSkuEntity::getTenantId, tenantId)
                .eq(GoodSkuEntity::getSkuCode, skuCode)
                .eq(GoodSkuEntity::getStatus, GoodSkuStatus.ACTIVE.getCode());

        if (excludeIds != null && !excludeIds.isEmpty()) {
            wrapper.notIn(GoodSkuEntity::getId, excludeIds);
        }

        // 修改：启用前排除本次选中的商品，只检查“其他启用商品”是否占用了同一个 skuCode。---486sesu--
        return goodSkuMapper.selectCount(wrapper) > 0;
    }










}
