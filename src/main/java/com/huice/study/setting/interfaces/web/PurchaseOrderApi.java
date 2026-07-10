package com.huice.study.setting.interfaces.web;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.huice.study.setting.application.PurchaseOrderApplicationService;
import com.huice.study.setting.domain.model.query.PurchaseOrderQuery;
import com.huice.study.setting.interfaces.web.vo.PurchaseOrderListVO;
import com.huice.study.support.domain.model.ApiResult;
import com.huice.study.support.domain.model.PagedResult;
import com.huice.study.support.interfaces.annotation.JsonArg;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 采购单管理 RESTful API。
 */
@Slf4j
@RestController
@RequestMapping("/api/setting/purchase-order")
@Tag(name = "PurchaseOrder", description = "采购单的创建、查询、更新、删除等接口")
public class PurchaseOrderApi {

    @Resource
    private PurchaseOrderApplicationService purchaseOrderApplicationService;

    @PostMapping("/page")
    @Operation(summary = "分页查询采购单", operationId = "pagePurchaseOrder")
    public PagedResult<PurchaseOrderListVO> page(@RequestBody PurchaseOrderQuery param) {
        IPage<PurchaseOrderListVO> page = purchaseOrderApplicationService.queryPurchaseOrderPage(param);
        return PagedResult.of(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    @PostMapping("/create")
    @Operation(summary = "新建采购单", operationId = "createPurchaseOrder")
    public ApiResult<Void> create(@RequestBody PurchaseOrderListVO vo) {
        log.info("purchase order create request: {}", vo);
        purchaseOrderApplicationService.createPurchaseOrder(vo);
        return ApiResult.ok();
    }

    @PostMapping("/get")
    @Operation(summary = "获取单个采购单明细", operationId = "getPurchaseOrder")
    public ApiResult<PurchaseOrderListVO> get(@JsonArg Long id) {
        if (id == null) {
            return ApiResult.fail("参数id不能为空");
        }

        // 编辑页面打开前会先调用 get，查询主表和明细后再回显到同一个表单。--
        PurchaseOrderListVO vo = purchaseOrderApplicationService.getPurchaseOrderById(id);
        if (vo == null) {
            return ApiResult.fail("采购单不存在");
        }
        return ApiResult.ok(vo);
    }

    @PostMapping("/update")//单独给采购单用的

    @Operation(summary = "修改采购单", operationId = "updatePurchaseOrder")
    public ApiResult<Void> update(@RequestBody PurchaseOrderListVO vo) {
        if (vo.getId() == null) {
            return ApiResult.fail("参数id不能为空");
        }
        purchaseOrderApplicationService.updatePurchaseOrder(vo);
        return ApiResult.ok();
    }

    @PostMapping("/delete")
    @Operation(summary = "删除采购单", operationId = "deletePurchaseOrder")
    public ApiResult<Void> delete(@JsonArg Long id) {
        if (id == null) {
            return ApiResult.fail("参数id不能为空");
        }
        return ApiResult.fail("删除采购单的接口尚未实现");
    }
}
