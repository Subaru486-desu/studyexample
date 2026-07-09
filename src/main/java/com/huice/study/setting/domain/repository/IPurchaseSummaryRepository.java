package com.huice.study.setting.domain.repository;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.huice.study.infrastructure.mapper.entity.PurchaseOrderListEntity;
import com.huice.study.infrastructure.mapper.entity.PurchaseSummaryEntity;
import com.huice.study.setting.domain.model.query.PurchaseOrderQuery;
import com.huice.study.setting.domain.model.query.PurchaseSummaryQuery;

public interface IPurchaseSummaryRepository {

    IPage<PurchaseSummaryEntity> queryPurchaseSummaryPage(PurchaseSummaryQuery query);
}
