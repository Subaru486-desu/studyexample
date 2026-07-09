package com.huice.study.infrastructure.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.huice.study.infrastructure.mapper.entity.PurchaseSummaryEntity;
import com.huice.study.setting.domain.model.query.PurchaseSummaryQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.io.Serializable;
@Mapper
public interface IPurchaseSummaryMapper extends Serializable {

    IPage<PurchaseSummaryEntity> selectPageBySkuSupConditions(@Param("page") Page<PurchaseSummaryEntity> page,
                                                              @Param("query") PurchaseSummaryQuery query, @Param("tenantId") String tenantId);



}
