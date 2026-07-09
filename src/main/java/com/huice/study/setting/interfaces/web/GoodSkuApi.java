package com.huice.study.setting.interfaces.web;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.huice.study.setting.application.GoodSkuApplicationService;
import com.huice.study.setting.domain.model.entity.GoodSku;
import com.huice.study.setting.domain.model.query.GoodSkuQuery;
import com.huice.study.setting.interfaces.web.vo.GoodSkuVO;
import com.huice.study.support.domain.model.ApiResult;
import com.huice.study.support.domain.model.PagedResult;
import com.huice.study.support.interfaces.annotation.JsonArg;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 商品管理 RESTful API，处理商品相关 HTTP 请求并返回 JSON。  在这一层是直接把查询
 */
@Slf4j
@RestController
@RequestMapping("/api/setting/goodSku")
@Tag(name = "商品管理", description = "商品信息 CRUD 接口")
public class GoodSkuApi {

    @Resource
    private GoodSkuApplicationService goodSkuApplicationService;//需要使用Service层的方法来进行操作，这个是

    @PostMapping("/page")
    @Operation(summary = "分页查询商品", operationId = "pageGoodSku")
    public PagedResult<GoodSkuVO> page(@RequestBody GoodSkuQuery param) {
        IPage<GoodSku> page = goodSkuApplicationService.queryPage(param);
        List<GoodSkuVO> voList = page.getRecords().stream()
                .map(GoodSkuVO::of)
                .collect(Collectors.toList());
        return PagedResult.of(voList, page.getTotal(), page.getCurrent(), page.getSize());
    }

    @PostMapping("/create")
    @Operation(summary = "创建商品", operationId = "createGoodSku")
    public ApiResult<Long> create(@RequestBody GoodSku goodSku) {
        log.info("goodsku create {}", goodSku);
        Long id = goodSkuApplicationService.createGoodSku(goodSku);
        return ApiResult.ok(id);
    }

    /**
     * 单个查询商品。
     */
    @PostMapping("/get")
    @Operation(summary = "获取单个商品", operationId = "getGoodSku")
    public ApiResult<GoodSkuVO> get(@JsonArg Long id) {
        if (id == null) {
            return ApiResult.fail("参数id不能为空");
        }
        GoodSku goodSku = goodSkuApplicationService.getGoodSku(id);
        if (goodSku == null) {
            return ApiResult.fail("商品不存在");
        }
        return ApiResult.ok(GoodSkuVO.of(goodSku));
    }

    @PostMapping("/update")
    @Operation(summary = "修改商品", operationId = "updateGoodSku")
    public ApiResult<Void> update(@RequestBody GoodSku goodSku) {
        if (goodSku.getId() == null) {
            return ApiResult.fail("参数id不能为空");
        }
        goodSkuApplicationService.updateGoodSku(goodSku.getId(), goodSku);
        return ApiResult.ok();
    }

    @PostMapping("/delete")
    @Operation(summary = "删除商品", operationId = "deleteGoodSku")
    public ApiResult<Void> delete(@JsonArg Long id) {
        if (id == null) {
            return ApiResult.fail("参数id不能为空");
        }
        goodSkuApplicationService.deleteGoodSku(id);
        return ApiResult.ok();
    }

    /**
     * 批量启用/停用商品。
     */
    @Getter
    @Setter
    public static class BatchStatusRequest {
        private List<Long> ids;
        private Integer status;
    }//把收到的请求体放到一个类里面，方便后续处理


    @PutMapping("/batch-status")
    @Operation(summary = "批量启用/停用商品", operationId = "batchUpdateStatus")
    public ApiResult<Void> batchUpdateStatus(@RequestBody BatchStatusRequest request) {
        if (request.getIds() == null || request.getIds().isEmpty()) {//如果ID为空
            return ApiResult.fail("ids cannot be empty");
        }

        if (request.getStatus() == null) {
            return ApiResult.fail("status cannot be empty");
        }

        goodSkuApplicationService.batchUpdateStatus(request.getIds(), request.getStatus());
        return ApiResult.ok();
    }


    /**
     * 获取一个新的可用商品编码。
     * 规则：不与启用状态的商品重复，可与停用状态的商品重复。这个考虑是否启用
     */
    @GetMapping("/generate-code")
    @Operation(summary = "生成唯一商品编码", operationId = "generateUniqueStatusCode")
    public ApiResult<String> generateCode() {
        String code = goodSkuApplicationService.generateUniqueStatusCode();
        return ApiResult.ok(code);
    }
}
