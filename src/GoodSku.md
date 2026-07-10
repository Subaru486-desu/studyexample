# GoodSku 商品模块后端知识笔记

这份笔记专门记录任务一商品模块的后端知识点，包括接口链路、分层职责、批量启用/停用逻辑、Query/Entity/VO 转换、Mapper/XML 等内容。

## 1. 模块调用链路

商品模块后端常见调用链路：

```text
前端请求
-> GoodSkuApi
-> GoodSkuApplicationService
-> GoodSkuDomainService
-> IGoodSkuRepository
-> GoodSkuRepositoryImpl
-> IGoodSkuMapper
-> GoodSku.xml / MyBatis-Plus
-> 数据库
```

## 2. 分层职责

### GoodSkuApi

负责接收前端请求，校验最基础的参数，然后调用应用服务。

### GoodSkuApplicationService

负责编排业务流程，例如创建、更新、删除、批量启用/停用。

### GoodSkuDomainService

负责领域业务规则，例如商品是否存在、商品编码是否重复、状态是否合法等。

### IGoodSkuRepository

仓储接口，定义商品模块需要的数据操作能力。

### GoodSkuRepositoryImpl

仓储实现类，负责把领域对象和数据库 Entity 互相转换，并调用 Mapper。

### IGoodSkuMapper

MyBatis Mapper 接口，负责和 XML SQL 或 MyBatis-Plus 基础方法绑定。

### GoodSku.xml

负责写复杂 SQL，例如分页查询、按租户更新、按租户删除等。

## 3. 批量启用/停用入口

批量启用/停用的接口路径：

```text
PUT /api/setting/goodSku/batch-status
```

前端请求体通常是：

```json
{
  "ids": ["商品ID1", "商品ID2"],
  "status": 0
}
```

状态约定：

```text
status = 0 表示启用
status = 1 表示停用
```

后续继续分析时，在这里补充具体问题和原理。

## 4. API 类上的常用注解

商品模块 API 类上常见四个注解：

```java
@Slf4j
@RestController
@RequestMapping("/api/setting/goodSku")
@Tag(name = "商品管理", description = "商品信息 CRUD 接口")
```

### 4.1 @Slf4j

功能：给当前类自动生成日志工具 `log`。

有了它，就可以直接在类里写：

```java
log.info("创建商品: {}", goodSku);
log.error("创建商品失败", e);
```

不用自己手动创建日志对象。

简单记：

```text
@Slf4j = 自动准备 log 日志工具
```

### 4.2 @RestController

功能：声明这个类是一个后端接口控制器，并且方法返回值会自动转成 JSON。

例如方法返回：

```java
return ApiResult.ok();
```

前端收到的是 JSON 数据。

简单记：

```text
@RestController = 这是一个返回 JSON 的接口类
```

### 4.3 @RequestMapping

功能：给当前类下面的所有接口方法设置统一路径前缀。

例如类上写：

```java
@RequestMapping("/api/setting/goodSku")
```

方法上写：

```java
@PostMapping("/page")
```

最终接口地址就是：

```text
POST /api/setting/goodSku/page
```

方法上写：

```java
@PutMapping("/batch-status")
```

最终接口地址就是：

```text
PUT /api/setting/goodSku/batch-status
```

简单记：

```text
@RequestMapping = 设置整个接口类的统一路径前缀
```

### 4.4 @Tag

功能：给 Swagger / OpenAPI 接口文档使用，用来给接口分组和添加说明。

例如：

```java
@Tag(name = "商品管理", description = "商品信息 CRUD 接口")
```

表示这些接口在接口文档中归类到“商品管理”。

它主要影响接口文档展示，不直接影响业务逻辑。

简单记：

```text
@Tag = 接口文档里的分类和说明
```

### 4.5 总结

```text
@Slf4j：准备日志工具
@RestController：声明这是返回 JSON 的后端接口类
@RequestMapping：设置统一接口路径前缀
@Tag：给接口文档分类和说明
```

## 5. 方法上的接口注解

商品模块 API 方法上常见两个注解：

```java
@PostMapping("/page")
@Operation(summary = "分页查询商品", operationId = "pageGoodSku")
```

### 5.1 @PostMapping

功能：定义这个方法的访问方式和访问路径。

例如类上有：

```java
@RequestMapping("/api/setting/goodSku")
```

方法上有：

```java
@PostMapping("/page")
```

最终接口地址就是：

```text
POST /api/setting/goodSku/page
```

简单记：

```text
@PostMapping 是给 Spring 路由用的
它决定前端用什么路径、什么请求方法访问这个接口
```

### 5.2 @Operation

功能：给 Swagger / OpenAPI 接口文档使用。

```java
@Operation(summary = "分页查询商品", operationId = "pageGoodSku")
```

其中：

```text
summary：接口说明，文档里展示给人看
operationId：接口唯一操作 ID，常用于生成前端接口方法名
```

例如：

```java
operationId = "pageGoodSku"
```

前端 OpenAPI 工具可能会生成：

```ts
serverApi.pageGoodSku(...)
```

简单记：

```text
@Operation 是给接口文档和前端接口生成工具看的
```

## 6. 生成接口的作用

生成接口是指：

```text
根据后端 OpenAPI / Swagger 文档
自动给前端生成请求方法和类型
```

例如后端有：

```java
@PostMapping("/page")
@Operation(summary = "分页查询商品", operationId = "pageGoodSku")
```

前端可能自动生成：

```ts
serverApi.pageGoodSku(query)
```

这样前端就不需要手写：

```ts
axios.post('/api/setting/goodSku/page', query)
```

### 6.1 减少手写接口地址

不用每次手动写：

```ts
'/api/setting/goodSku/page'
```

而是直接调用：

```ts
serverApi.pageGoodSku(...)
```

接口地址由生成代码维护。

### 6.2 减少字段写错

生成工具会根据后端接口生成参数类型。

例如后端需要 `GoodSkuQuery`，前端就能知道应该传：

```ts
serverApi.pageGoodSku({
  currentPage: 1,
  pageSize: 50,
  skuCode: 'SKU001'
});
```

### 6.3 方便前后端同步

后端接口改了，重新生成前端接口代码，前端就能知道哪些方法或字段发生了变化。

例如：

```java
operationId = "pageGoodSku"
```

会影响前端生成的方法名：

```ts
pageGoodSku(...)
```

### 6.4 和 as any 的关系

如果接口没有被 OpenAPI 正常生成，或者生成的类型里没有这个方法，前端可能就需要手动补接口。

例如：

```ts
(serverApi as any).batchUpdateSkuStatus(...)
```

这里用 `as any` 是因为 TypeScript 类型里可能没有 `batchUpdateSkuStatus`。

如果接口生成完整，理论上就可以直接写：

```ts
serverApi.batchUpdateStatus(...)
```

而不需要 `as any`。

### 6.5 总结

```text
生成接口 = 根据后端接口文档，自动给前端生成请求方法和类型

作用：
少写 axios
少写错路径
少写错参数
前后端更容易同步
```

## 7. API 返回类型和泛型

API 层常见返回类型：

```java
PagedResult<GoodSkuVO>
IPage<GoodSku>
ApiResult<Long>
ApiResult<Void>
```

这些写法都用到了泛型。

泛型可以理解为：

```text
外层类型 = 包装盒
泛型 = 盒子里真正装的东西
```

例如：

```java
ApiResult<Long>
```

表示：

```text
外层是 ApiResult
里面真正的数据是 Long
```

### 7.1 ApiResult

`ApiResult` 是普通接口的统一返回包装。

常用于：

```text
新增
修改
删除
获取单个详情
批量启用/停用
```

它主要表达：

```text
这次请求成功了吗？
有没有返回数据？
失败原因是什么？
```

例子：

```java
ApiResult<Long>
```

表示创建成功后返回一个 Long 类型的 ID。

```java
ApiResult<Void>
```

表示只告诉前端成功或失败，不返回具体数据。

```java
ApiResult<GoodSkuVO>
```

表示返回一个商品详情对象。

简单记：

```text
ApiResult = 普通结果盒子
```

### 7.2 PagedResult

`PagedResult` 是分页查询接口的统一返回包装。

常用于：

```text
商品列表
仓库列表
采购单列表
采购汇总列表
```

它主要表达：

```text
当前页有哪些数据？
总共有多少条？
当前第几页？
每页多少条？
```

例如：

```java
PagedResult<GoodSkuVO>
```

表示：

```text
分页结果中，records 里的每一条数据都是 GoodSkuVO
```

简单记：

```text
PagedResult = 分页结果盒子
```

### 7.3 IPage

`IPage` 是 MyBatis-Plus 提供的分页对象，通常在后端内部使用。

例如：

```java
IPage<GoodSku>
```

表示：

```text
后端分页对象中，每一条记录是 GoodSku
```

它里面通常也包含：

```text
records
total
current
size
```

API 层经常会把 `IPage` 转成项目统一的 `PagedResult` 返回给前端。

### 7.4 ApiResult 和 PagedResult 的区别

```text
ApiResult：
普通接口使用
关注成功/失败/data

PagedResult：
分页查询使用
关注 records/total/current/size
```

一句话记：

```text
查一页列表 -> PagedResult
其他普通操作 -> ApiResult
```

## 8. @RequestBody 的作用

例如：

```java
public PagedResult<GoodSkuVO> page(@RequestBody GoodSkuQuery query)
```

`@RequestBody` 的作用是：

```text
把前端请求体里的 JSON 数据，自动转换成 Java 对象
```

例如前端发送：

```json
{
  "currentPage": 1,
  "pageSize": 10,
  "skuCode": "SKU001"
}
```

后端方法参数：

```java
@RequestBody GoodSkuQuery query
```

Spring 会自动把 JSON 填进 `GoodSkuQuery` 对象中：

```text
currentPage -> query.currentPage
pageSize -> query.pageSize
skuCode -> query.skuCode
```

所以：

```text
前端请求体字段名
要和后端 Query 对象字段名对应
```

如果字段名不一致，后端对象里对应字段就可能是 `null`。

简单记：

```text
@RequestBody = 从请求体 JSON 中取数据，并转换成 Java 对象
```

常见用途：

```text
分页查询条件 Query
创建表单对象
更新表单对象
批量操作参数
```

### 8.1 @RequestBody 和 @JsonArg 的区别

`@RequestBody` 通常用于接收一个完整对象。

例如：

```java
@RequestBody Warehouse warehouse
```

前端发送：

```json
{
  "warehouseCode": "WH001",
  "warehouseName": "主仓",
  "status": 0
}
```

Spring 会把整个 JSON 自动填充到 `Warehouse` 对象中。

可以理解为：

```text
@RequestBody = 接收整个 JSON 对象
```

`@JsonArg` 通常用于从 JSON 中提取某一个字段。

例如：

```java
@JsonArg Long id
```

前端发送：

```json
{
  "id": 123
}
```

框架会从 JSON 中取出 `id` 字段，并赋值给方法参数 `id`。

可以理解为：

```text
@JsonArg = 从 JSON 里取某一个字段
```

对比总结：

```text
@RequestBody Warehouse warehouse
接收整个对象，适合创建、更新、复杂查询

@JsonArg Long id
只提取某个字段，适合 get/delete 这种只需要 id 的接口
```

## 9. 普通查询接口示例

示例：

```java
public ApiResult<List<WarehouseLog>> getLogs(@JsonArg Long warehouseId) {
    if (warehouseId == null) {
        return ApiResult.fail("参数warehouseId不能为空");
    }
    return ApiResult.ok(logs);
}
```

### 9.1 返回类型

```java
ApiResult<List<WarehouseLog>>
```

表示：

```text
外层是统一返回结果 ApiResult
里面真正的数据是 List<WarehouseLog>
```

也就是成功时返回一组日志数据。

### 9.2 参数接收

```java
@JsonArg Long warehouseId
```

表示从前端 JSON 中提取 `warehouseId` 字段。

前端应发送：

```json
{
  "warehouseId": 123
}
```

### 9.3 参数校验

```java
if (warehouseId == null) {
    return ApiResult.fail("参数warehouseId不能为空");
}
```

这是 API 层的基础参数校验。

如果前端没有传 `warehouseId`，直接返回失败。

### 9.4 成功返回

```java
return ApiResult.ok(logs);
```

表示接口成功，并把日志列表返回给前端。

完整业务中，`logs` 通常应该来自 ApplicationService：

```java
List<WarehouseLog> logs = warehouseApplicationService.getLogs(warehouseId);
```

简单记：

```text
@JsonArg 提取参数
Api 层做基础校验
Service 层查询数据
ApiResult.ok(...) 返回结果
```

## 10. findById 和 selectById

Mapper 继承 MyBatis-Plus 的 `BaseMapper` 后，自带的是：

```java
selectById(id)
```

不是：

```java
findById(id)
```

例如：

```java
goodSkuMapper.selectById(id)
```

是 MyBatis-Plus 提供的基础数据库方法。

而：

```java
findById(id)
```

通常是 Repository 层自己定义的业务方法。

项目里常见链路：

```text
Repository.findById(id)
-> Mapper.selectByIdAndTenantId(id, tenantId)
-> 数据库查询
```

为什么不直接用 `selectById`？

```text
selectById 只按 id 查询
不会自动带 tenantId 租户隔离
```

所以在当前项目里，更推荐使用：

```java
selectByIdAndTenantId(id, tenantId)
```

简单记：

```text
BaseMapper 自带 selectById
Repository 自己定义 findById
findById 可以包装租户隔离等业务规则
```

## 11. 一个方法为什么会有两个 return

示例：

```java
public ApiResult<Void> delete(@JsonArg Long id) {
    if (id == null) {
        return ApiResult.fail("参数id不能为空");
    }
    goodSkuApplicationService.deleteGoodSku(id);
    return ApiResult.ok();
}
```

这个方法有两个 `return`，是因为它有两种结果：

```text
参数错误：返回失败
参数正常：执行删除后返回成功
```

第一个：

```java
return ApiResult.fail("参数id不能为空");
```

表示前端没有传 `id`，方法提前结束，直接返回失败。

第二个：

```java
return ApiResult.ok();
```

表示参数正常，删除完成后返回成功。

一次方法执行中，只会执行其中一个 `return`。

流程：

```text
进入 delete 方法
-> 判断 id 是否为空
-> 如果为空，return fail，方法结束
-> 如果不为空，调用 Service 删除
-> return ok，方法结束
```

简单记：

```text
第一个 return 是异常情况提前返回
第二个 return 是正常流程成功返回
```

## 12. 商品模块完整调用流程

商品模块中，前端 JSON 进入数据库，再从数据库返回前端，大体会经过下面这条链路：

```text
前端页面
-> serverApi / axios
-> GoodSkuApi
-> GoodSkuApplicationService
-> GoodSkuDomainService
-> IGoodSkuRepository
-> GoodSkuRepositoryImpl
-> IGoodSkuMapper
-> GoodSku.xml / BaseMapper
-> 数据库
```

返回时大体反过来：

```text
数据库
-> GoodSkuEntity
-> GoodSku
-> GoodSkuVO
-> ApiResult / PagedResult
-> JSON
-> 前端表格或表单
```

### 12.1 前端 JSON 进入后端

前端会通过 `serverApi` 或 axios 发送请求。

例如分页查询：

```json
{
  "currentPage": 1,
  "pageSize": 50,
  "skuCode": "SKU001"
}
```

后端 API 层用：

```java
@RequestBody GoodSkuQuery query
```

接收时，Spring 会自动把 JSON 字段填进 `GoodSkuQuery` 对象。

如果前端只传一个 id：

```json
{
  "id": 123
}
```

后端也可以用：

```java
@JsonArg Long id
```

从 JSON 中提取 `id` 字段。

### 12.2 GoodSkuApi

`GoodSkuApi` 是接口入口。

主要职责：

```text
接收前端参数
做基础校验
调用 ApplicationService
把结果包装成 ApiResult 或 PagedResult 返回
```

API 层通常不直接操作数据库。

### 12.3 GoodSkuApplicationService

`GoodSkuApplicationService` 是应用层。

主要职责：

```text
组织业务流程
控制事务
协调多个领域服务或仓储
决定调用顺序
```

例如批量启用/停用时，它会处理：

```text
ids 是否为空
status 是否为空
status 是否只能是 0 或 1
启用时是否需要额外检查商品编码冲突
```

它更像是“流程编排层”。

### 12.4 GoodSkuDomainService

`GoodSkuDomainService` 是领域服务。

主要职责：

```text
处理商品模块的业务规则
```

常见功能包括：

```text
判断商品是否存在
创建商品时设置默认值
检查商品编码是否重复
计算商品变更信息
调用仓储保存、更新、删除商品
```

它不直接写 SQL，而是调用仓储接口：

```java
goodSkuRepository.save(goodSku);
goodSkuRepository.findById(id);
goodSkuRepository.batchUpdateStatus(ids, status);
```

可以这样区分：

```text
ApplicationService：负责“这件事按什么步骤做”
DomainService：负责“商品业务规则是什么”
```

例如：

```text
批量启用商品

ApplicationService：
先检查参数，再决定是否执行启用前校验，最后调用领域服务更新状态

DomainService：
负责调用仓储完成商品状态变更，或提供商品相关业务判断
```

简单记：

```text
DomainService = 放商品业务规则的地方
```

### 12.5 Repository

Repository 分为接口和实现：

```text
IGoodSkuRepository
GoodSkuRepositoryImpl
```

主要职责：

```text
定义数据操作能力
调用 Mapper 访问数据库
负责领域对象 GoodSku 和数据库对象 GoodSkuEntity 的转换
处理租户隔离 tenantId
```

例如：

```text
GoodSku -> GoodSkuEntity -> 数据库
数据库 -> GoodSkuEntity -> GoodSku
```

### 12.6 Mapper 和 XML

`IGoodSkuMapper` 是 MyBatis Mapper 接口。

它继承 `BaseMapper<GoodSkuEntity>` 后，自带一些基础方法：

```text
insert
selectById
updateById
deleteById
```

但当前项目需要租户隔离，所以很多方法会自己定义：

```text
selectByIdAndTenantId
updateByIdAndTenantId
deleteByIdAndTenantId
selectPageByConditions
```

这些方法通常对应 `GoodSku.xml` 中的 SQL。

### 12.7 数据进入数据库

以创建商品为例：

```text
前端 formData JSON
-> GoodSkuApi 接收
-> GoodSkuApplicationService
-> GoodSkuDomainService
-> GoodSkuRepositoryImpl
-> GoodSku 转 GoodSkuEntity
-> IGoodSkuMapper.insert(entity)
-> 数据库 cfg_good_sku 表
```

可以记成：

```text
JSON
-> Java 对象
-> 领域对象
-> 数据库 Entity
-> SQL
-> 数据库
```

### 12.8 数据从数据库返回前端

以分页查询为例：

```text
前端发送查询条件
-> GoodSkuApi.page
-> GoodSkuApplicationService.queryGoodSkuPage
-> GoodSkuDomainService / Repository
-> Mapper 执行分页 SQL
-> 数据库返回 GoodSkuEntity
-> Repository 转成 GoodSku
-> Service 或 API 转成 GoodSkuVO
-> PagedResult<GoodSkuVO>
-> JSON 返回前端
```

前端 `SearchTable` 收到数据后，会根据字段名展示到表格里。

### 12.9 总结

```text
前端传 JSON
API 接收成 Java 对象
Service 组织流程
DomainService 处理业务规则
Repository 转换对象并调用 Mapper
Mapper 执行 SQL 进入数据库
查询时数据库结果再一层层转成 VO 返回给前端
```

## 13. updateGoodSku 中的分布式锁

代码位置：

```text
src/main/java/com/huice/study/setting/application/GoodSkuApplicationService.java
```

相关字段：

```java
@Resource
private IDistributedObjectLock distributedObjectLock;
```

相关代码：

```java
public void updateGoodSku(Long id, GoodSku goodSku) {
    try (ISingleObjectLocker locker = distributedObjectLock.lock(GoodSkuLockKeys.GOODSKU, id)) {
        if (locker.isFail()) {
            throw new SystemException("LOCK_FAILED", "operation is too frequent, please try again later");
        }

        // 后续更新逻辑
    }
}
```

### 13.1 锁从哪里来

这个锁来自 Spring 注入的：

```java
private IDistributedObjectLock distributedObjectLock;
```

`@Resource` 会让 Spring 自动把对应的锁工具对象放进来。

### 13.2 锁的作用

更新商品前，先给当前商品 id 加锁。

例如：

```java
distributedObjectLock.lock(GoodSkuLockKeys.GOODSKU, id)
```

可以理解成：

```text
给 GoodSku 模块中 id 这条商品加锁
```

这样可以防止同一个商品被多个请求同时修改。

### 13.3 为什么需要锁

如果两个用户几乎同时修改同一个商品：

```text
用户 A 修改商品名称
用户 B 修改商品价格
```

没有锁时，可能出现后保存的人覆盖前一个人的修改。

加锁后：

```text
A 先拿到锁，执行更新
B 暂时拿不到锁
A 更新完成释放锁
B 后续再执行
```

### 13.4 locker.isFail()

```java
if (locker.isFail()) {
    throw new SystemException("LOCK_FAILED", "operation is too frequent, please try again later");
}
```

表示：

```text
如果没有拿到锁，就不继续执行更新
直接提示操作太频繁
```

### 13.5 try (...) 的作用

```java
try (ISingleObjectLocker locker = ...) {
}
```

这是 Java 的自动关闭语法。

当代码离开 `try` 代码块时，会自动释放锁。

所以不用手动写：

```java
unlock()
```

简单记：

```text
锁的作用：防止同一条商品被并发修改
拿到锁：继续更新
拿不到锁：返回操作频繁
try (...)：保证最后自动释放锁
```

## 14. LambdaUpdateWrapper 批量更新状态

代码位置：

```text
GoodSkuRepositoryImpl.batchUpdateStatus
```

示例代码：

```java
@Override
public void batchUpdateStatus(List<Long> ids, Integer status) {
    String tenantId = TenantContextHolder.ensureTenantId();

    LambdaUpdateWrapper<GoodSkuEntity> wrapper = new LambdaUpdateWrapper<>();
    wrapper.eq(GoodSkuEntity::getTenantId, tenantId)
            .in(GoodSkuEntity::getId, ids)
            .set(GoodSkuEntity::getStatus, status);

    goodSkuMapper.update(null, wrapper);
}
```

这段代码是真正执行批量启用/停用数据库更新的地方。

作用：

```text
把当前租户下，指定 id 列表里的商品状态，批量更新为传入的 status
```

例如前端传：

```json
{
  "ids": [1, 2, 3],
  "status": 1
}
```

大概等价于 SQL：

```sql
UPDATE cfg_good_sku
SET status = 1
WHERE tenant_id = 当前租户
  AND id IN (1, 2, 3)
```

### 14.1 LambdaUpdateWrapper

```java
LambdaUpdateWrapper<GoodSkuEntity> wrapper = new LambdaUpdateWrapper<>();
```

可以理解为：

```text
准备一个 UPDATE 语句的条件包装器
```

它用 Java 代码来描述 SQL 的更新条件和更新内容。

### 14.2 eq

```java
.eq(GoodSkuEntity::getTenantId, tenantId)
```

等价于：

```sql
WHERE tenant_id = #{tenantId}
```

作用：

```text
只更新当前租户的数据
```

### 14.3 in

```java
.in(GoodSkuEntity::getId, ids)
```

等价于：

```sql
AND id IN (...)
```

作用：

```text
只更新前端选中的那些商品
```

### 14.4 set

```java
.set(GoodSkuEntity::getStatus, status)
```

等价于：

```sql
SET status = #{status}
```

作用：

```text
把商品状态改成传入的 status
```

当前约定：

```text
status = 0 表示启用
status = 1 表示停用
```

### 14.5 update(null, wrapper)

```java
goodSkuMapper.update(null, wrapper);
```

表示真正执行更新。

这里第一个参数传 `null`，是因为：

```text
要更新的字段已经写在 wrapper.set(...) 里
不需要额外传一个 Entity 对象
```

### 14.6 方法引用

代码里这种写法：

```java
GoodSkuEntity::getStatus
GoodSkuEntity::getTenantId
GoodSkuEntity::getId
```

叫方法引用。

MyBatis-Plus 会根据这些 getter 找到对应的数据库字段。

例如：

```text
GoodSkuEntity::getStatus -> status
GoodSkuEntity::getTenantId -> tenant_id
GoodSkuEntity::getId -> id
```

简单记：

```text
LambdaUpdateWrapper = 用 Java 方式拼 UPDATE SQL

eq  = 等于条件
in  = IN 条件
set = 要更新的字段
update(null, wrapper) = 执行更新
```
