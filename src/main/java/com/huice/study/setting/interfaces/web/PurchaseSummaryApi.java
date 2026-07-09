package com.huice.study.setting.interfaces.web;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.huice.study.infrastructure.mapper.entity.PurchaseSummaryEntity;
import com.huice.study.setting.application.PurchaseSummaryApplicationService;
import com.huice.study.setting.domain.model.query.PurchaseOrderQuery;
import com.huice.study.setting.domain.model.query.PurchaseSummaryQuery;
import com.huice.study.setting.interfaces.web.vo.PurchaseOrderListVO;
import com.huice.study.setting.interfaces.web.vo.PurchaseSummaryVO;
import com.huice.study.support.domain.model.PagedResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@Slf4j
@RestController
@RequestMapping("/api/setting/summary")
@Tag(name = "PurchaseSummary", description = "汇总表查询接口")
public class PurchaseSummaryApi {
    //只准备一个页面查询接口即可

    @Resource
    private PurchaseSummaryApplicationService purchaseSummaryApplicationService;



    @PostMapping("/page")
    @Operation(summary = "分页查询汇总", operationId = "page")
    public PagedResult<PurchaseSummaryVO> page(@RequestBody PurchaseSummaryQuery param) {
        IPage<PurchaseSummaryVO> page = purchaseSummaryApplicationService.queryPurchaseSummaryPage(param);

        //把entity转化成VO就可以输出了
        return PagedResult.of(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }



}
