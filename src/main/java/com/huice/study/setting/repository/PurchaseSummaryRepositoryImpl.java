package com.huice.study.setting.repository;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.huice.study.infrastructure.mapper.IPurchaseSummaryMapper;
import com.huice.study.infrastructure.mapper.entity.PurchaseSummaryEntity;
import com.huice.study.setting.domain.model.query.PurchaseSummaryQuery;
import com.huice.study.setting.domain.repository.IPurchaseSummaryRepository;
import com.huice.study.support.core.tenant.TenantContextHolder;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;

@Repository
public class PurchaseSummaryRepositoryImpl implements IPurchaseSummaryRepository {

    @Resource//自动注入
private IPurchaseSummaryMapper purchaseSummaryMapper;
    @Override
    public IPage<PurchaseSummaryEntity> queryPurchaseSummaryPage(PurchaseSummaryQuery query) {


        Page<PurchaseSummaryEntity> page = new Page<>(query.getCurrentPage(), query.getPageSize());

        String tenantId = TenantContextHolder.ensureTenantId();

        return purchaseSummaryMapper.selectPageBySkuSupConditions(page, query, tenantId);
    }
}
