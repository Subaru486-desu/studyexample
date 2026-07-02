package com.huice.study.setting.interfaces.web;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.huice.study.setting.application.GoodSkuApplicationService;
import com.huice.study.setting.domain.model.entity.GoodSku;
import com.huice.study.setting.domain.model.entity.Warehouse;
import com.huice.study.setting.domain.model.query.GoodSkuQuery;
import com.huice.study.setting.domain.model.query.WarehouseQuery;
import com.huice.study.setting.interfaces.web.vo.GoodSkuVO;
import com.huice.study.setting.interfaces.web.vo.WarehouseVO;
import com.huice.study.support.domain.model.ApiResult;
import com.huice.study.support.domain.model.PagedResult;
import com.huice.study.support.interfaces.annotation.JsonArg;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 仓库管理 RESTful API，处理 HTTP 请求并返回 JSON。
 */
// @RestController = @Controller + @ResponseBody，所有方法返回 JSON，无需在每个方法上加 @ResponseBody
// 学习：https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-rest.html
@Slf4j
@RestController
// @RequestMapping：定义这个 Controller 下所有接口的 URL 公共前缀
// 比如 @PostMapping("/page") 对应完整的 POST URL = /api/setting/warehouse/page
// 学习：https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-requestmapping.html
@RequestMapping("/api/setting/goodSku")
// @Tag / @Operation（Swagger OpenAPI 注解）：自动生成 API 文档（在线接口文档工具）
// 启动项目后访问 http://localhost:8080/swagger-ui.html 即可看到所有接口
// 学习 Swagger：https://swagger.io/docs/specification/about/
@Tag(name = "商品管理", description = "商品信息CRUD接口")
public class GoodSkuApi {


    @Resource
    private GoodSkuApplicationService goodSkuApplicationService;



/**
    // @PostMapping("/page")：完整 URL = /api/setting/warehouse/page，处理 POST 请求
    // 虽然这是"查询"操作，因为请求体复杂（含筛选条件），项目统一用 POST 而非 GET
    // 学习 HTTP 方法：https://developer.mozilla.org/zh-CN/docs/Web/HTTP/Methods
    @PostMapping("/page")
    @Operation(summary = "分页查询仓库", operationId = "pageWarehouse")
    // @RequestBody：将 HTTP 请求中的 JSON 自动反序列化为 Java 对象（由 Jackson 库完成）
    // 例如前端 POST {"currentPage":1,"pageSize":10} 会自动填到 WarehouseQuery 对象中
    // 学习 @RequestBody：https://www.baeldung.com/spring-request-response-body
    public PagedResult<GoodSkuVO> page(@RequestBody GoodSkuQuery param) {
        IPage<GoodSkuVO> page = goodSkuApplicationService.queryPage(param);
        // Stream API 链式编程（Java 8 函数式特性）：
        //   .stream()               → 将集合转为流（Stream），每个元素逐一处理
        //   .map(WarehouseVO::of)    → 对每个 Warehouse 元素调用 WarehouseVO.of() 转为 VO
        //                               WarehouseVO::of 是"方法引用"，等价于 .map(w -> WarehouseVO.of(w))
        //   .collect(Collectors.toList()) → 把处理后的流收集回 List 集合
        // 学习 Java Stream API：https://docs.oracle.com/javase/tutorial/collections/streams/
        // 学习 Stream 教程：https://www.baeldung.com/java-8-streams
        List<GoodSkuVO> voList = page.getRecords().stream()
                .map(GoodSkuVO::of)
                .collect(Collectors.toList());
        return PagedResult.of(voList, page.getTotal(), page.getCurrent(), page.getSize());
    }

*/


//@PostMapping("/page")
//        @Operation(sum)
//public PagedResult<GoodSkuVO>()page(@RequestBody GoodSkuQuery param) {
//        IPage<GoodSku> page =goodSkuApplicationService.queryPage(param);
//
//        List<GoodSkuVO> voList = page.getRecords().stream()
//                .map(GoodSkuVO::of)
//                .collect(Collectors.toList());
//        return PagedResult.of(voList, page.getTotal(), page.getCurrent(), page.getSize());
//    }
    //



@PostMapping("/page")
@Operation(summary = "分页查询商品", operationId = "pageGoodSku")
// @RequestBody：将 HTTP 请求中的 JSON 自动反序列化为 Java 对象（由 Jackson 库完成）
// 例如前端 POST {"currentPage":1,"pageSize":10} 会自动填到 WarehouseQuery 对象中
// 学习 @RequestBody：https://www.baeldung.com/spring-request-response-body
public PagedResult<GoodSkuVO> page(@RequestBody GoodSkuQuery param) {
    IPage<GoodSku> page = goodSkuApplicationService.queryPage(param);
    // Stream API 链式编程（Java 8 函数式特性）：
    //   .stream()               → 将集合转为流（Stream），每个元素逐一处理
    //   .map(WarehouseVO::of)    → 对每个 Warehouse 元素调用 WarehouseVO.of() 转为 VO
    //                               WarehouseVO::of 是"方法引用"，等价于 .map(w -> WarehouseVO.of(w))
    //   .collect(Collectors.toList()) → 把处理后的流收集回 List 集合
    // 学习 Java Stream API：https://docs.oracle.com/javase/tutorial/collections/streams/
    // 学习 Stream 教程：https://www.baeldung.com/java-8-streams
    List<GoodSkuVO> voList = page.getRecords().stream()
            .map(GoodSkuVO::of)
            .collect(Collectors.toList());
    return PagedResult.of(voList, page.getTotal(), page.getCurrent(), page.getSize());
}


@PostMapping("/create")
@Operation(summary = "新建商品", operationId = "createGoodSku")
// @RequestBody Warehouse warehouse：前端 POST 的 JSON 数据自动填充到这个对象
// Spring 通过 Jackson 库根据字段名匹配（如 JSON 的 "warehouseName" 对应 warehouse.setWarehouseName()）
// 需要被转的对象必须有 getter/setter（Lombok @Getter @Setter 自动生成）
public ApiResult<Long> create(@RequestBody GoodSku goodSku) {

    log.info("goodsku create {}",goodSku);

    Long id = goodSkuApplicationService.createGoodSku(goodSku);
    return ApiResult.ok(id);
}

/**单个查询商品
 *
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

//更新和删除
@PostMapping("/update")
@Operation(summary = "修改仓库", operationId = "updateGoodSku")
    public ApiResult<Void> update(@RequestBody GoodSku goodSku) {
        if (goodSku.getId() == null) {
            return ApiResult.fail("参数id不能为空");
        }
        goodSkuApplicationService.updateGoodSku(goodSku.getId(), goodSku);
        return ApiResult.ok();
    }

    // 删除接口：同样用 POST + @JsonArg 从 JSON 体中取 id
    @PostMapping("/delete")
    @Operation(summary = "删除商品", operationId = "deleteGoodSku")
    // @JsonArg Long id：前端 POST {"id": 123}，框架从 JSON 中提取 id 字段
    public ApiResult<Void> delete(@JsonArg Long id) {
        if (id == null) {
            return ApiResult.fail("参数id不能为空");
        }
        goodSkuApplicationService.deleteGoodSku(id);
        return ApiResult.ok();
    }



    /**
     * 批量启用/停用商品
     */
    @PutMapping("/batch-status")
    @Operation(summary = "批量启用/停用商品", operationId = "batchUpdateStatus")
    public ApiResult<Void> batchUpdateStatus(@RequestBody Map<String, Object> params) {
        // 从 Map 中安全提取参数
        List<Long> ids = (List<Long>) params.get("ids");
        Integer status = (Integer) params.get("status");

        goodSkuApplicationService.batchUpdateStatus(ids, status);
        return ApiResult.ok(null);
    }

    /**
     * 获取一个新的可用状态码
     * 规则：不与“启用”状态的商品重复，可与“停用”的重复
     */
    @GetMapping("/generate-code")
    @Operation(summary = "生成唯一状态码", operationId = "generateUniqueStatusCode")
    public ApiResult<String> generateCode() {
        String code = goodSkuApplicationService.generateUniqueStatusCode();
        return ApiResult.ok(code);
    }


}
