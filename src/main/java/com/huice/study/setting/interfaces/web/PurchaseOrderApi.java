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
import java.util.List;
import java.util.stream.Collectors;

/**
 * 采购单管理 RESTful API，处理 HTTP 请求并返回 JSON。
 */
@Slf4j
@RestController
@RequestMapping("/api/setting/purchase-order")
@Tag(name = "PurchaseOrder", description = "采购单的创建、查询、更新、删除等接口")     // 用于 Swagger 文档
public class PurchaseOrderApi {

    @Resource
    private PurchaseOrderApplicationService purchaseOrderApplicationService;

    /**
     * 分页查询采购单列表
     * 使用 POST 请求，因为查询条件可能比较复杂，放在请求体中更合适。
     */
    @PostMapping("/page")
    @Operation(summary = "分页查询采购单", operationId = "pagePurchaseOrder")
    public PagedResult<PurchaseOrderListVO> page(@RequestBody PurchaseOrderQuery param) {
        // 1. 调用应用服务获取分页数据
        IPage<PurchaseOrderListVO> page = purchaseOrderApplicationService.queryPurchaseOrderPage(param);

        // 2. 将 IPage 转换为项目统一的 PagedResult 格式
        // 注意：这里 Application Service 返回的已经是 VO，所以不需要再手动转换
        return PagedResult.of(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    /**
     * 创建采购单
     * 前端传入一个包含主信息和明细列表的 VO 对象。
     */
    @PostMapping("/create")
    @Operation(summary = "新建采购单", operationId = "createPurchaseOrder")
    public ApiResult<Long> create(@RequestBody PurchaseOrderListVO vo) {
        log.info("采购单创建请求: {}", vo);

        // 1. 调用应用服务创建采购单
        // 这里假设 createPurchaseOrder 方法会返回创建成功后的主键 ID
        // 如果你的 Service 方法是 void，这里就返回 ApiResult.ok()
        purchaseOrderApplicationService.createPurchaseOrder(vo);

        // 2. 返回成功结果。如果需要返回新创建的ID，请修改Service方法的返回值。
        return ApiResult.ok();
    }

    /**
     * 获取单个采购单详情
     * 使用 @JsonArg 从 JSON 请求体中提取 id 参数。
     */
    @PostMapping("/get")
    @Operation(summary = "获取单个采购单", operationId = "getPurchaseOrder")
    public ApiResult<PurchaseOrderListVO> get(@JsonArg Long id) {
        if (id == null) {
            return ApiResult.fail("参数id不能为空");
        }
        // 注意：你的 Application Service 目前还没有实现根据 ID 查询单个详情的方法
        // 这里是一个示例调用，你需要在 Service 中补充这个方法
        // PurchaseOrderListVO vo = purchaseOrderApplicationService.getPurchaseOrderById(id);

        // 临时返回，请替换为真实的业务逻辑
        return ApiResult.fail("获取单个采购单详情的接口尚未实现");
    }

    /**
     * 更新采购单
     * 同样传入一个完整的 VO 对象。
     */
    @PostMapping("/update")
    @Operation(summary = "修改采购单", operationId = "updatePurchaseOrder")
    public ApiResult<Void> update(@RequestBody PurchaseOrderListVO vo) {
        if (vo.getId() == null) {
            return ApiResult.fail("参数id不能为空");
        }
        // 注意：你的 Application Service 目前还没有实现更新方法
        // 这里是一个示例调用，你需要在 Service 中补充这个方法
        // purchaseOrderApplicationService.updatePurchaseOrder(vo);

        // 临时返回，请替换为真实的业务逻辑
        return ApiResult.fail("更新采购单的接口尚未实现");
    }

    /**
     * 删除采购单
     * 使用 @JsonArg 从 JSON 请求体中提取 id 参数。
     */
    @PostMapping("/delete")
    @Operation(summary = "删除采购单", operationId = "deletePurchaseOrder")
    public ApiResult<Void> delete(@JsonArg Long id) {
        if (id == null) {
            return ApiResult.fail("参数id不能为空");
        }
        // 注意：你的 Application Service 目前还没有实现删除方法
        // 这里是一个示例调用，你需要在 Service 中补充这个方法
        // purchaseOrderApplicationService.deletePurchaseOrder(id);

        // 临时返回，请替换为真实的业务逻辑
        return ApiResult.fail("删除采购单的接口尚未实现");
    }
}