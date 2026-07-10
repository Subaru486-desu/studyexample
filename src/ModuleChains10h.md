# 10小时掌握项目主要功能链路

这份笔记的目标不是一次性掌握所有细节，而是在 10 小时内先掌握每个模块的主要功能逻辑。

学习重点：

```text
前端从哪里触发
请求发到哪个 API
后端哪一层处理流程
数据怎么进入数据库
数据库数据怎么返回前端
问题应该从哪一层排查
```

---

## 1. 总体调用链路

大部分功能都可以按下面链路理解：

```text
前端页面
-> serverApi / SearchTable / Form
-> Api 接口层
-> ApplicationService 应用层
-> DomainService 领域服务层
-> Repository 仓储层
-> Mapper
-> XML SQL / MyBatis-Plus
-> 数据库
```

返回时反过来：

```text
数据库
-> Entity
-> Domain 或 VO
-> ApiResult / PagedResult
-> JSON
-> 前端表格或表单
```

简单记：

```text
前端负责发请求和展示
Api 负责接收请求
ApplicationService 负责安排流程
DomainService 负责业务规则
Repository 负责对象转换和调用 Mapper
Mapper/XML 负责执行 SQL
```

---

## 2. 10小时学习安排

### 第 1 小时：掌握页面到 API

目标：

```text
知道按钮、搜索栏、表格怎么发请求
知道请求地址和后端 API 怎么对应
```

重点看：

```text
SearchPanel / SearchCondition
SearchTable
TableCmdBar / handles
serverApi
@RequestMapping / @PostMapping / @PutMapping
```

### 第 2 小时：掌握 Api 接收参数

目标：

```text
知道前端 JSON 怎么进入 Java 对象
```

重点看：

```text
@RequestBody
@JsonArg
ApiResult
PagedResult
Query 对象
VO 对象
```

### 第 3 小时：掌握分页查询

目标：

```text
知道 page 查询如何从前端搜索条件到 SQL
```

重点看：

```text
GoodSku page
Warehouse page
PurchaseOrder page
PurchaseSummary page
```

### 第 4 小时：掌握创建功能

目标：

```text
知道 create 如何把表单数据写入数据库
```

重点看：

```text
GoodSku create
Warehouse create
PurchaseOrder create
```

### 第 5 小时：掌握编辑功能

目标：

```text
知道 get 如何回显
知道 update 如何保存
```

重点看：

```text
get 单条数据
表单回填
update 保存
锁和参数校验
```

### 第 6 小时：掌握删除和批量操作

目标：

```text
知道 delete 和 batch-status 的调用链路
```

重点看：

```text
@JsonArg Long id
BatchStatusRequest
batchUpdateStatus
LambdaUpdateWrapper
```

### 第 7 小时：掌握采购单主表和明细表

目标：

```text
知道一张采购单如何对应多条明细
知道 create / get / update 如何处理 items
```

重点看：

```text
PurchaseOrderListVO.items
purchase_order
purchase_order_item
batchInsertItems
selectItemsByOrderId
```

### 第 8 小时：掌握汇总查询

目标：

```text
知道 GROUP BY 怎么完成汇总
知道 query.skuSup 如何切换汇总方式
```

重点看：

```text
按单品汇总
按供应商 + 单品汇总
SUM(quantity)
SUM(item_total_amount)
GROUP BY sku_id
GROUP BY sku_id, supplier
```

### 第 9 小时：掌握对象转换

目标：

```text
知道 Entity / Domain / VO / Query 分别是什么
```

重点看：

```text
Entity：数据库查询结果
Domain：业务对象
VO：返回前端的数据
Query：前端传来的查询条件
```

### 第 10 小时：掌握排查顺序

目标：

```text
遇到问题知道从哪里开始查
```

排查顺序：

```text
前端请求 URL 对不对
请求方法 GET/POST/PUT 对不对
请求体字段名对不对
Api 方法有没有进入
Service 有没有注入
Repository 方法有没有调用
Mapper 方法名和 XML id 是否一致
SQL 字段名和 Entity 字段是否对应
返回 VO 字段名是否和前端 class 对应
```

---

## 3. 商品模块 GoodSku

### 3.1 分页查询 page

前端：

```text
goodsku/index.vue
SearchTable url="/api/setting/goodSku/page"
SearchCondition 中的 name 字段组成查询条件
```

后端链路：

```text
GoodSkuApi.page
-> GoodSkuApplicationService.queryPage
-> IGoodSkuRepository.findPage
-> GoodSkuRepositoryImpl.findPage
-> IGoodSkuMapper.selectPageByConditions
-> GoodSku.xml
-> cfg_good_sku
```

返回：

```text
GoodSkuEntity
-> GoodSku
-> GoodSkuVO
-> PagedResult<GoodSkuVO>
-> 前端表格
```

核心知识：

```text
SearchCondition name 要和 GoodSkuQuery 字段一致
XML 中通过 query.xxx 拼接筛选条件
分页结果用 PagedResult 返回
```

### 3.2 创建商品 create

前端：

```text
GoodSkuForm.vue
serverApi.createGoodSku(formData)
```

后端链路：

```text
GoodSkuApi.create
-> GoodSkuApplicationService.createGoodSku
-> GoodSkuDomainService.createGoodSku
-> GoodSku.initDefaults
-> IGoodSkuRepository.save
-> GoodSkuRepositoryImpl.save
-> GoodSku 转 GoodSkuEntity
-> goodSkuMapper.insert
-> cfg_good_sku
```

核心知识：

```text
@RequestBody GoodSku 接收前端 JSON
Domain 对象负责默认值
Repository 负责转 Entity 并保存
```

### 3.3 获取单个商品 get

前端：

```text
点击编辑前调用 getGoodSku({ id })
```

后端链路：

```text
GoodSkuApi.get
-> @JsonArg Long id
-> GoodSkuApplicationService.getGoodSku
-> GoodSkuDomainService.findById
-> IGoodSkuRepository.findById
-> GoodSkuRepositoryImpl.findById
-> IGoodSkuMapper.selectByIdAndTenantId
-> GoodSku.xml
```

核心知识：

```text
@JsonArg 用来从 JSON 中取 id
selectByIdAndTenantId 用来保证租户隔离
```

### 3.4 修改商品 update

前端：

```text
GoodSkuForm.vue
serverApi.updateGoodSku({ ...formData, id })
```

后端链路：

```text
GoodSkuApi.update
-> GoodSkuApplicationService.updateGoodSku
-> 分布式锁 lock(GOODSKU, id)
-> 查询 existing
-> GoodSkuDomainService.upadteGoodSku
-> IGoodSkuRepository.update
-> GoodSkuRepositoryImpl.update
-> GoodSku 转 GoodSkuEntity
-> updateByIdAndTenantId
-> cfg_good_sku
```

核心知识：

```text
更新前先根据 id 加锁，防止同一商品被并发修改
updateByIdAndTenantId 防止跨租户更新
```

### 3.5 删除商品 delete

前端：

```text
点击删除当前行
serverApi.deleteGoodSku({ id })
```

后端链路：

```text
GoodSkuApi.delete
-> @JsonArg Long id
-> 参数为空则 ApiResult.fail
-> GoodSkuApplicationService.deleteGoodSku
-> GoodSkuDomainService.findById 检查是否存在
-> GoodSkuDomainService.deleteGoodSku
-> IGoodSkuRepository.deleteById
-> deleteByIdAndTenantId
```

核心知识：

```text
一个方法可以有多个 return
第一个 return 处理异常情况
最后一个 return 处理正常成功情况
```

### 3.6 批量启用/停用 batch-status

前端：

```text
TableCmdBar
handles.$('batchEnable')
handles.$('batchDisable')
serverApi.batchUpdateSkuStatus({ ids, status })
```

状态约定：

```text
status = 0 启用
status = 1 停用
```

后端链路：

```text
GoodSkuApi.batchUpdateStatus
-> @RequestBody BatchStatusRequest
-> GoodSkuApplicationService.batchUpdateStatus
-> status=0 时先 checkBeforeBatchEnable
-> GoodSkuDomainService.batchUpdateStatus
-> IGoodSkuRepository.batchUpdateStatus
-> GoodSkuRepositoryImpl.batchUpdateStatus
-> LambdaUpdateWrapper
-> goodSkuMapper.update(null, wrapper)
-> cfg_good_sku
```

核心知识：

```text
批量停用可以直接更新
批量启用需要先检查 skuCode 是否冲突
LambdaUpdateWrapper 用 Java 方式拼 UPDATE SQL
```

### 3.7 生成商品编码 generate-code

前端：

```text
创建表单中需要新编码时调用
```

后端链路：

```text
GoodSkuApi.generateCode
-> GoodSkuApplicationService.generateUniqueStatusCode
-> 生成 SKU 编码
-> 检查编码是否冲突
-> 返回 ApiResult<String>
```

核心知识：

```text
编码生成不是直接保存
只是返回一个可用编码给前端
```

---

## 4. 仓库模块 Warehouse

### 4.1 分页查询 page

前端：

```text
warehouse/index.vue
SearchTable url="/api/setting/warehouse/page"
SearchCondition 搜索条件
```

后端链路：

```text
WarehouseApi.page
-> WarehouseApplicationService.queryWarehousePage
-> WarehouseDomainService / Repository
-> WarehouseMapper.selectPageByConditions
-> WarehouseMapper.xml
-> warehouse 表
```

返回：

```text
WarehouseEntity
-> Warehouse
-> WarehouseVO
-> PagedResult<WarehouseVO>
```

### 4.2 新建仓库 create

前端：

```text
handles.$('create')
-> WarehouseForm
-> serverApi.createWarehouse
```

后端链路：

```text
WarehouseApi.create
-> WarehouseApplicationService.createWarehouse
-> WarehouseDomainService.createWarehouse
-> WarehouseRepository.save
-> WarehouseEntity
-> warehouse 表
```

核心知识：

```text
仓库创建可能包含 workers 子表数据
主表和子表保存需要事务保证一致
```

### 4.3 编辑仓库 update

前端：

```text
行内编辑按钮 handleEdit(row)
-> getWarehouse({ id })
-> 打开 WarehouseForm 回显
-> updateWarehouse
```

后端链路：

```text
WarehouseApi.get
-> WarehouseApplicationService.getWarehouse
-> WarehouseDomainService.findById
-> Repository.findById

WarehouseApi.update
-> WarehouseApplicationService.updateWarehouse
-> 分布式锁
-> 查询旧数据
-> 计算变更信息
-> 更新主表/子表
-> 记录日志
```

核心知识：

```text
仓库模块是参考模块
包含主表、子表、日志、锁、编辑回显
```

### 4.4 日志查询

前端：

```text
传 warehouseId
```

后端链路：

```text
WarehouseApi.getLogs
-> @JsonArg Long warehouseId
-> WarehouseApplicationService.getWarehouseLogs
-> WarehouseLogRepository
-> WarehouseLogMapper.xml
```

核心知识：

```text
ApiResult<List<WarehouseLog>>
表示普通接口返回一组日志数据
不是分页接口
```

---

## 5. 采购单模块 PurchaseOrder

### 5.1 分页查询 page

前端：

```text
purchaseorder/index.vue
SearchTable url="/api/setting/purchase-order/page"
```

后端链路：

```text
PurchaseOrderApi.page
-> PurchaseOrderApplicationService.queryPurchaseOrderPage
-> IPurchaseOrderRepository.queryOrderPage
-> PurchaseOrderRepositoryImpl
-> PurchaseOrderMapper.orderSelectPageByConditions
-> PurchaseOrderMapper.xml
```

核心知识：

```text
page 主要展示采购单主信息
列表不一定包含完整明细 items
```

### 5.2 创建采购单 create

前端：

```text
purchaseOrderForm.vue
formData 包含主表字段和 items 明细
serverApi.createPurchaseOrder(formData)
```

后端链路：

```text
PurchaseOrderApi.create
-> PurchaseOrderApplicationService.createPurchaseOrder
-> 校验 items 不为空
-> 计算每条明细金额
-> 计算采购单总金额
-> 插入 purchase_order 主表
-> 拿到 orderId
-> 批量插入 purchase_order_item 明细表
```

核心知识：

```text
采购单是一张主表对应多条明细
主表 id 要作为明细表 order_id
主表和明细表保存要放在事务里
```

### 5.3 获取单个采购单 get

前端：

```text
点击编辑
-> getPurchaseOrder({ id })
-> 把 data 传给 purchaseOrderForm
```

后端链路：

```text
PurchaseOrderApi.get
-> @JsonArg Long id
-> PurchaseOrderApplicationService.getPurchaseOrderById
-> IPurchaseOrderRepository.findById
-> PurchaseOrderMapper.selectByIdAndTenantId
-> purchase_order 主表
-> PurchaseOrderItemMapper.selectItemsByOrderId
-> purchase_order_item + cfg_good_sku
-> 返回 PurchaseOrderListVO + items
```

核心知识：

```text
编辑采购单需要主表数据 + 明细 items
get 方法不是 page 方法
page 用来列表展示
get 用来表单回显
```

### 5.4 修改采购单 update

前端：

```text
编辑表单提交
serverApi.updatePurchaseOrder({ ...formData, id })
```

后端链路：

```text
PurchaseOrderApi.update
-> PurchaseOrderApplicationService.updatePurchaseOrder
-> 校验 id 和 items
-> 重新计算明细金额
-> 更新 purchase_order 主表
-> 删除旧 purchase_order_item
-> 插入新 purchase_order_item
```

核心知识：

```text
当前设计是明细先删后插
比逐条判断新增/修改/删除更简单
适合学习项目
```

---

## 6. 采购汇总模块 PurchaseSummary

### 6.1 汇总分页 page

前端：

```text
PurchaseSummary/index.vue
SearchTable url="/api/setting/summary/page"
搜索条件 skuSup
```

后端链路：

```text
PurchaseSummaryApi.page
-> PurchaseSummaryApplicationService.queryPurchaseSummaryPage
-> IPurchaseSummaryRepository.queryPurchaseSummaryPage
-> PurchaseSummaryRepositoryImpl
-> IPurchaseSummaryMapper.selectPageBySkuSupConditions
-> IPurchaseSummaryMapper.xml
```

### 6.2 两种汇总方式

按单品汇总：

```text
skuSup = "sku"
GROUP BY sku_id
```

含义：

```text
同一个商品，不管供应商是谁，都合并成一行
```

按供应商 + 单品汇总：

```text
skuSup = "skuSup"
GROUP BY sku_id, supplier
```

含义：

```text
同一个商品，不同供应商分开显示
```

### 6.3 SQL 核心

```sql
SUM(quantity) AS total_quantity
SUM(item_total_amount) AS total_amount
```

核心知识：

```text
WHERE 决定哪些数据参与统计
GROUP BY 决定按什么维度合并
SUM 决定数量和金额如何汇总
```

---

## 7. 前端主页面功能链路

### 7.1 搜索区

```text
SearchCondition
-> sf-input / sf-select
-> name 字段进入请求体
-> 后端 Query 接收
-> XML 动态 SQL 筛选
```

关键：

```text
前端 name 要和后端 Query 字段名一致
```

### 7.2 操作栏

```text
TableCmdBar
-> cmd-menu index
-> handles.$('xxx').handle
```

关键：

```text
cmd-menu 的 index 要和 handles.$('xxx') 一致
```

### 7.3 数据面板

```text
SearchTable
-> 调 page 接口
-> 展示 PagedResult.records
-> 处理分页
-> 处理选中行
```

### 7.4 表格 Class

```text
@RowId：标记行 ID
@ColInfo：定义表格列
字段名：对应后端 VO 字段名
convert：把原始值转换成展示值
v 开头字段：常用于虚拟显示列
```

---

## 8. 后端对象职责

### 8.1 Query

```text
接收前端查询条件
```

例如：

```text
GoodSkuQuery
PurchaseOrderQuery
PurchaseSummaryQuery
```

### 8.2 Entity

```text
对应数据库表或 SQL 查询结果
```

例如：

```text
GoodSkuEntity
PurchaseOrderEntity
PurchaseSummaryEntity
```

### 8.3 Domain

```text
领域业务对象
保存业务数据和部分业务方法
```

例如：

```text
GoodSku
Warehouse
```

### 8.4 VO

```text
返回给前端的数据对象
```

例如：

```text
GoodSkuVO
WarehouseVO
PurchaseOrderListVO
PurchaseSummaryVO
```

---

## 9. 常见问题排查表

### 9.1 前端没有传字段

检查：

```text
搜索组件 name 是否正确
formData 字段名是否正确
请求体 payload 是否有该字段
```

### 9.2 后端接不到字段

检查：

```text
@RequestBody 对象字段名是否匹配
@JsonArg 参数名是否匹配 JSON 字段
Query 是否有 getter/setter
```

### 9.3 查询没有结果

检查：

```text
XML 中 query.xxx 是否写对
SQL 字段名是否正确
tenantId 是否正确
JOIN 条件是否正确
```

### 9.4 页面不显示

检查：

```text
后端 VO 是否有字段
前端 class 是否有同名字段
FormTable / SearchTable 是否绑定了正确数据
编辑模式是否把 props.data 回填到 formData
```

### 9.5 Mapper 报错

检查：

```text
Mapper 接口全路径是否等于 XML namespace
接口方法名是否等于 XML select/update id
@Param 名是否和 XML 中使用的变量名一致
resultMap 字段是否和 SQL 别名一致
```

---

## 10. 10小时目标

10 小时内不追求把所有代码背下来。

目标是能做到：

```text
看到一个功能，能说出它从前端到数据库的主链路
看到一个报错，能判断大概是哪一层的问题
能照着已有模块仿写 page/create/get/update/delete
能看懂 Query / Entity / Domain / VO 的流转
能看懂 Mapper/XML 的基本对应关系
```

最终记忆：

```text
前端发 JSON
Api 接收
ApplicationService 编排
DomainService 管业务规则
Repository 管数据访问和对象转换
Mapper/XML 执行 SQL
VO 返回前端
```

