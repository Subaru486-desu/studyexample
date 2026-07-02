# 零基础新人项目教程

## 1. 写在前面

这是一份给完全新人的项目教程。默认你可能还不熟 Java、Vue、数据库、接口、前后端分离这些概念，所以本文会尽量用直白的话解释。

这个项目不是让你背代码，而是让你理解一条完整链路：

```text
用户在页面上操作
-> 前端发请求
-> 后端接收请求
-> 后端执行业务逻辑
-> 后端读写数据库
-> 返回结果给前端
-> 前端刷新页面
```

公司任务里明确要求代码要自己手写。你可以用 AI 查概念、理流程、看报错方向，但不要让 AI 直接替你生成业务代码。验收时别人问你的不是“代码能不能跑”，而是“你是否真的知道它为什么能跑”。

本教程的目标：

- 先知道这个项目是什么。
- 再知道每个目录是干什么的。
- 然后看懂已有的仓库管理样板。
- 最后知道任务一“单品管理”应该怎么一步一步做。

## 2. 这个项目到底是什么

这个项目是一个前后端分离的学习项目。

前后端分离的意思是：

- 前端负责页面：按钮、表格、表单、弹窗、用户交互。
- 后端负责数据和业务：接收请求、校验规则、读写数据库。
- 数据库负责保存数据：比如仓库、单品、采购单这些记录。

本项目里的技术大概是这样：

```text
浏览器页面
-> Vue 3 前端
-> HTTP 接口
-> Spring Boot 后端
-> MyBatis / SQL
-> MySQL 数据库
```

对应到目录：

- `frontend`：前端项目，用户看到的页面在这里。
- `backend`：后端项目，接口和业务逻辑在这里。
- `docs`：说明文档、任务文档、学习资料在这里。

公司已经给了一个完整样板模块：仓库管理 `warehouse`。

你的任务不是凭空发明一套新结构，而是参考仓库管理，完成：

1. 任务一：单品管理。
2. 任务二：采购单。
3. 任务三：采购汇总报表。

对新人来说，先把任务一做好就够你理解这个项目的大半主线。

## 3. 新人必须先懂的词

### 3.1 前端

前端就是浏览器里看到的页面。

比如仓库管理页面里有：

- 搜索条件
- 表格
- 新建按钮
- 编辑按钮
- 删除按钮
- 弹窗表单

这些都属于前端。

本项目的前端主要在：

```text
frontend/src
```

### 3.2 后端

后端就是处理请求、执行业务、读写数据库的 Java 服务。

比如前端点“新建仓库”，后端要负责：

- 接收仓库名称、仓库编码等字段。
- 判断数据是否合法。
- 生成 ID。
- 保存到数据库。
- 告诉前端保存成功或失败。

本项目的后端主要在：

```text
backend/src/main/java
```

### 3.3 接口

接口就是前端和后端约定好的请求地址。

比如仓库分页查询接口：

```text
/api/setting/warehouse/page
```

前端请求这个地址，后端就返回仓库列表。

### 3.4 数据库和表

数据库是保存数据的地方。表是数据库里的数据结构。

比如：

- `cfg_warehouse`：仓库表。
- `goods_sku`：单品表。

一张表可以理解成 Excel 表格：

- 每一列是字段，比如 `warehouse_name`、`merchant_code`。
- 每一行是一条数据，比如一个仓库、一件商品。

### 3.5 SQL

SQL 是操作数据库的语言。

常见操作：

- `SELECT`：查询。
- `INSERT`：新增。
- `UPDATE`：更新。
- `DELETE`：删除。

本项目复杂查询主要写在：

```text
backend/src/main/resources/mapper
```

### 3.6 Controller / Api

在这个项目里，名字一般叫 `Api`。它负责接收前端请求。

比如：

```text
WarehouseApi.java
```

前端请求 `/api/setting/warehouse/page`，就是由 `WarehouseApi` 接住。

### 3.7 Service

Service 是服务层，负责安排业务流程。

本项目里常见两种：

- `ApplicationService`：应用服务，负责编排流程、事务、锁。
- `DomainService`：领域服务，负责具体业务规则。

比如仓库管理：

```text
WarehouseApplicationService.java
WarehouseDomainService.java
```

### 3.8 Repository

Repository 可以理解成“仓库”，负责把业务对象保存到数据库，或者从数据库查出来。

比如：

```text
WarehouseRepositoryImpl.java
```

它会把 Java 里的 `Warehouse` 对象，转换成数据库对应的 `WarehouseEntity`。

### 3.9 Mapper

Mapper 是 MyBatis 用来执行 SQL 的地方。

仓库管理的 SQL 在：

```text
backend/src/main/resources/mapper/infrastructure/WarehouseMapper.xml
```

### 3.10 VO

VO 是返回给前端看的对象。

比如后端内部可能有一个 `Warehouse` 领域对象，但返回给前端时会转成 `WarehouseVO`。

这样做的好处是：后端内部结构和前端展示结构可以分开。

### 3.11 租户 tenant_id

这个项目有多租户概念。

你可以先简单理解成：同一个系统服务多个客户，每个客户的数据不能混在一起。

所以很多表都有：

```text
tenant_id
```

查询和更新时都要带上当前租户，否则可能查不到数据，或者查到别人的数据。

本地前端请求会自动带：

```text
X-Tenant-Id: test
```

### 3.12 OpenAPI

OpenAPI 是后端接口文档，也是前端生成接口代码的来源。

本项目里前端不推荐手写一堆 axios，而是通过后端 Swagger / OpenAPI 自动生成 `serverApi`。

如果你后端新增了接口，前端要重新生成 OpenAPI 客户端，否则前端代码里找不到新接口方法。

## 4. 项目目录怎么读

项目根目录大概是：

```text
example
├── backend
├── frontend
└── docs
```

### 4.1 backend 后端目录

后端入口：

```text
backend/src/main/java/com/huice/study/StudyApplication.java
```

运行这个类，就能启动 Spring Boot 后端服务。

后端业务代码：

```text
backend/src/main/java/com/huice/study
```

里面常见目录：

- `setting`：仓库管理模块，当前最重要的样板。
- `infrastructure`：数据库 Mapper、配置、Redis、锁等基础设施。
- `support`：通用工具、异常、分页、租户等公共代码。

数据库 SQL：

```text
backend/src/main/resources/db
```

MyBatis XML：

```text
backend/src/main/resources/mapper
```

后端配置：

```text
backend/src/main/resources/application.yml
```

### 4.2 frontend 前端目录

前端入口：

```text
frontend/src/main.ts
```

前端页面：

```text
frontend/src/pages
```

仓库管理页面：

```text
frontend/src/pages/setting/warehouse/index.vue
frontend/src/pages/setting/warehouse/WarehouseForm.vue
```

路由和菜单：

```text
frontend/src/router/index.ts
```

后端接口封装：

```text
frontend/src/api/server.ts
frontend/src/api/axios.ts
```

Easy UI 组件：

```text
frontend/src/components/easy
```

### 4.3 docs 文档目录

你应该优先看这些：

- `docs/task.md`：公司给你的任务。
- `docs/architecture.md`：项目架构说明。
- `docs/local-development-guide.md`：本地启动说明。
- `docs/easy-ui.md`：Easy UI 组件说明。
- `docs/my-task-guide.md`：任务路线图。
- `docs/newbie-tutorial.md`：当前这份新人教程。

## 5. 先把项目跑起来

### 5.1 后端启动

用 IntelliJ IDEA 打开项目根目录。

找到：

```text
backend/src/main/java/com/huice/study/StudyApplication.java
```

运行这个类。

如果启动成功，控制台一般会看到类似：

```text
Started StudyApplication
```

后端默认端口一般是：

```text
8080
```

启动后可以访问 Swagger：

```text
http://localhost:8080/swagger-ui.html
```

Swagger 是后端接口页面，你可以在上面看到有哪些接口，也可以手动测试接口。

### 5.2 前端启动

进入前端目录：

```text
frontend
```

首次需要安装依赖：

```text
npm install
```

启动前端开发服务：

```text
npm run dev
```

前端默认地址：

```text
http://localhost:3001/
```

### 5.3 OpenAPI 生成

后端启动后，前端可以从后端拉接口文档并生成接口代码。

在 `frontend` 目录执行：

```text
npm run openapi:fetch
npm run openapi
```

如果你后端新增或修改了接口，但前端 `serverApi` 找不到新方法，通常就是忘了重新生成 OpenAPI。

### 5.4 常见启动失败点

如果后端启动失败，先检查：

- JDK 版本是不是 Java 11。
- Maven 依赖有没有下载完。
- 数据库和 Redis 是否能访问。
- `application.yml` 配置是否正确。
- 项目文件里是否还有 Git 冲突标记，例如 `<<<<<<<`、`=======`、`>>>>>>>`。

如果前端启动失败，先检查：

- Node.js 和 npm 是否安装。
- 是否在 `frontend` 目录执行命令。
- 是否已经执行 `npm install`。
- 后端没启动时，OpenAPI 拉取会失败，这是正常的。

## 6. 一次请求是怎么跑的

先看总流程：

```text
前端页面
-> serverApi / SearchTable
-> 后端 Api
-> ApplicationService
-> DomainService
-> RepositoryImpl
-> Mapper.xml
-> MySQL 数据库
```

每一层做什么：

- 前端页面：展示按钮、表格、表单，收集用户输入。
- `serverApi` / `SearchTable`：负责向后端发请求。
- `Api`：后端接口入口，接收请求参数。
- `ApplicationService`：组织业务流程，比如事务、锁、调用多个服务。
- `DomainService`：处理业务规则，比如编码唯一、数据是否存在。
- `RepositoryImpl`：负责领域对象和数据库对象之间的转换。
- `Mapper.xml`：写 SQL，真正查库和改库。
- MySQL：保存数据。

你可以把它想成餐厅：

- 前端页面：顾客点菜。
- Api：服务员接单。
- ApplicationService：大堂经理安排流程。
- DomainService：厨师判断菜怎么做。
- Repository / Mapper：去仓库拿食材、记录库存。
- 数据库：真正存东西的仓库。

## 7. 仓库管理样板完整流程

仓库管理是你做任务一时最重要的参考。

### 7.1 仓库列表查询流程

用户打开仓库页面后，前端表格自动查询列表。

前端页面：

```text
frontend/src/pages/setting/warehouse/index.vue
```

里面的关键点：

- `SearchPanel`：搜索区域外壳。
- `SearchCondition`：搜索条件。
- `SearchTable`：表格。
- `url="/api/setting/warehouse/page"`：表格查询接口地址。

流程：

```text
warehouse/index.vue
-> /api/setting/warehouse/page
-> WarehouseApi.page()
-> WarehouseApplicationService.queryPage()
-> WarehouseRepositoryImpl.findPage()
-> WarehouseMapper.xml 的 selectPageByConditions
-> cfg_warehouse 表
-> 返回 WarehouseVO
-> 前端表格显示
```

你需要重点看：

```text
backend/src/main/java/com/huice/study/setting/interfaces/web/WarehouseApi.java
backend/src/main/java/com/huice/study/setting/application/WarehouseApplicationService.java
backend/src/main/java/com/huice/study/setting/repository/WarehouseRepositoryImpl.java
backend/src/main/resources/mapper/infrastructure/WarehouseMapper.xml
```

### 7.2 新增仓库流程

用户点击“新建仓库”。

前端：

```text
frontend/src/pages/setting/warehouse/index.vue
```

这里会打开：

```text
frontend/src/pages/setting/warehouse/WarehouseForm.vue
```

用户填完表单后，点击确定。

流程：

```text
点击新建仓库
-> easy.showDrawer 打开 WarehouseForm
-> 表单校验
-> serverApi.createWarehouse(formData)
-> WarehouseApi.create()
-> WarehouseApplicationService.createWarehouse()
-> WarehouseDomainService.createWarehouse()
-> WarehouseRepositoryImpl.save()
-> Mapper 插入 cfg_warehouse
-> 前端关闭弹窗并刷新列表
```

这里你要看懂三件事：

1. 前端怎么打开弹窗。
2. 表单怎么提交。
3. 后端怎么保存数据。

### 7.3 编辑仓库流程

用户点击某一行的“编辑”。

流程：

```text
点击编辑
-> serverApi.getWarehouse({ id })
-> WarehouseApi.get()
-> WarehouseApplicationService.getWarehouse()
-> 查仓库详情和作业人员
-> 打开 WarehouseForm 并回显旧数据
-> 用户修改后提交
-> serverApi.updateWarehouse(...)
-> WarehouseApi.update()
-> WarehouseApplicationService.updateWarehouse()
-> 加分布式锁
-> 查旧数据
-> 计算变化内容
-> 更新仓库
-> 写操作日志
-> 更新作业人员
-> 前端刷新列表
```

编辑比新增复杂，因为它要：

- 先查旧数据。
- 回显到表单。
- 修改后再提交。
- 对比新旧变化。
- 写操作日志。
- 加锁防止多人同时修改。

### 7.4 删除仓库流程

用户点击“删除”。

流程：

```text
点击删除
-> easy.confirm 确认弹窗
-> serverApi.deleteWarehouse({ id })
-> WarehouseApi.delete()
-> WarehouseApplicationService.deleteWarehouse()
-> 加分布式锁
-> 查数据是否存在
-> 删除日志
-> 删除作业人员
-> 删除仓库主表
-> 前端刷新列表
```

任务一没有明确要求删除单品，所以你做任务一时不一定要做删除。你更应该先完成：

- 新建
- 编辑
- 批量停用
- 批量启用

### 7.5 查看仓库日志流程

用户点击“日志”。

流程：

```text
点击日志
-> easy.showDrawer 打开 WarehouseLogDrawer
-> 请求 /api/setting/warehouse/log/list
-> WarehouseApi.getLogs()
-> WarehouseApplicationService.getWarehouseLogs()
-> 查询日志表
-> 前端抽屉展示日志
```

日志功能用于记录编辑时哪些字段发生了变化。任务一没有明确要求日志，你可以先不做。

## 8. 任务一：单品管理应该怎么做

任务一是做：

```text
goods_sku 单品管理
```

你要把仓库管理这套结构，换成单品管理。

对应关系：

```text
Warehouse        -> GoodsSku
cfg_warehouse   -> goods_sku
warehouseName   -> name
warehouseCode   -> merchantCode
status          -> status
```

### 8.1 第一步：建 goods_sku 表

项目已经提供 SQL：

```text
backend/src/main/resources/db/goods_sku.sql
```

你要在自己的数据库里执行这个 SQL。

表里关键字段：

- `id`：主键。
- `tenant_id`：租户 ID。
- `name`：单品名称。
- `merchant_code`：商家编码。
- `status`：状态，0 启用，1 停用。
- `purchase_price`：采购价。
- `supplier`：供货商。

这个表最重要的是商家编码唯一性设计：

- 启用状态下商家编码唯一。
- 停用状态下商家编码允许重复。

### 8.2 第二步：先做后端分页查询

不要一开始就做新增、编辑、启用、停用。先做最简单的列表查询。

目标接口可以设计成类似：

```text
/api/goods/sku/page
```

查询条件：

- 单品名称
- 商家编码

流程应该是：

```text
GoodsSkuApi.page()
-> GoodsSkuApplicationService.queryPage()
-> GoodsSkuRepositoryImpl.findPage()
-> GoodsSkuMapper.xml 查询 goods_sku
-> 返回分页数据
```

这一步跑通后，说明：

- 数据库连通。
- 表存在。
- Mapper 能执行。
- 租户条件能传。
- 后端返回格式没问题。

### 8.3 第三步：做新增单品

新增字段：

- 名称
- 商家编码
- 状态
- 采购价
- 供货商

业务规则：

- 名称必填。
- 状态默认启用。
- 商家编码可以不填。
- 商家编码没填时，后端自动生成。
- 启用状态下，商家编码不能重复。

新增流程：

```text
前端表单提交
-> GoodsSkuApi.create()
-> GoodsSkuApplicationService.createGoodsSku()
-> GoodsSkuDomainService.createGoodsSku()
-> 生成默认值和商家编码
-> Repository 保存
-> 数据库 insert
```

### 8.4 第四步：做编辑单品

编辑字段：

- 名称
- 商家编码
- 状态
- 采购价
- 供货商

编辑流程：

```text
点击编辑
-> 查询详情
-> 表单回显
-> 修改后提交
-> GoodsSkuApi.update()
-> GoodsSkuApplicationService.updateGoodsSku()
-> 校验数据存在
-> 更新数据库
```

注意：如果编辑后状态是启用，商家编码仍然不能和其他启用商品重复。

### 8.5 第五步：做批量停用

批量停用比较简单。

流程：

```text
前端选中多行
-> 点击批量停用
-> 后端收到 id 列表
-> 按当前 tenant_id 更新状态为停用
-> 前端刷新列表
```

状态：

```text
0 = 启用
1 = 停用
```

### 8.6 第六步：做批量启用

批量启用比批量停用复杂。

因为启用时要重新检查商家编码是否冲突。

例子：

```text
A 商品：启用，商家编码 SKU001
B 商品：停用，商家编码 SKU001
```

现在如果启用 B，就会出现两个启用商品都叫 `SKU001`，所以应该失败。

批量启用流程：

```text
前端选中多行
-> 点击批量启用
-> 后端收到 id 列表
-> 查出这些单品
-> 检查商家编码是否会和已有启用商品冲突
-> 没冲突才更新状态为启用
-> 有冲突就返回友好提示
```

### 8.7 第七步：生成前端 OpenAPI

后端接口完成并启动后，在 `frontend` 目录执行：

```text
npm run openapi:fetch
npm run openapi
```

这样前端才能通过 `serverApi` 调你的新接口。

### 8.8 第八步：写前端单品页面

参考仓库页面：

```text
frontend/src/pages/setting/warehouse/index.vue
```

你要做一个单品页面。

页面应该有：

- 搜索条件：单品名称、商家编码。
- 表格列：名称、商家编码、状态、采购价、供货商、操作。
- 顶部按钮：新建、批量启用、批量停用。
- 行操作：编辑。

注意：任务要求使用公司封装的 Easy UI，不要直接用 Element Plus 原生表格。

### 8.9 第九步：写前端单品表单

参考仓库表单：

```text
frontend/src/pages/setting/warehouse/WarehouseForm.vue
```

单品表单字段：

- 名称：必填。
- 商家编码：可不填。
- 状态：启用 / 停用。
- 采购价。
- 供货商。

新增时打开空表单。

编辑时先查询详情，再回显旧数据。

### 8.10 第十步：加路由菜单

前端页面写好后，还要在路由里挂上。

路由文件：

```text
frontend/src/router/index.ts
```

如果不加路由，你页面写好了也进不去。

## 9. 任务一重点业务规则

任务一最重要的是商家编码。

规则一：未填写时系统生成。

```text
新增单品时，如果用户没有填商家编码，后端自动生成一个唯一编码。
```

规则二：启用状态下唯一。

```text
只要商品是启用状态，商家编码就不能和其他启用商品重复。
```

规则三：停用后允许重复。

```text
如果旧商品已经停用，它的商家编码可以被新商品再次使用。
```

规则四：批量启用要检查冲突。

```text
停用商品重新启用时，可能会和现在已经启用的商品编码冲突。
所以批量启用不能直接 update status = 0。
```

## 10. 怎么调试

### 10.1 前端看请求

打开浏览器开发者工具，进入 Network 面板。

你要看：

- 请求地址是不是对的。
- 请求方法是不是 POST。
- 请求参数有没有传。
- 响应结果有没有报错。
- 后端返回的 `code` 是不是 0。

如果前端点了按钮但 Network 没请求，说明前端事件可能没绑定好。

如果请求发出去了但后端没收到，可能是接口地址不对。

### 10.2 后端打断点

用 IDEA 在这些地方打断点：

- `Api` 方法入口。
- `ApplicationService` 方法。
- `DomainService` 方法。
- `RepositoryImpl` 方法。
- Mapper 调用前后。

比如仓库查询可以在：

```text
WarehouseApi.page()
WarehouseApplicationService.queryPage()
WarehouseRepositoryImpl.findPage()
```

断点调试时重点看：

- 参数有没有传进来。
- `tenantId` 有没有值。
- 查询条件是不是你想要的。
- 返回结果有没有数据。

### 10.3 用 Swagger 测接口

后端启动后打开：

```text
http://localhost:8080/swagger-ui.html
```

Swagger 可以直接测试后端接口，不经过前端页面。

如果 Swagger 能成功，但前端失败，问题多半在前端请求或 OpenAPI。

如果 Swagger 也失败，问题多半在后端逻辑或数据库。

### 10.4 看数据库数据

用 DBeaver 或其他数据库客户端连接 MySQL。

重点看：

- 表是否存在。
- `tenant_id` 是否正确。
- 新增后有没有插入数据。
- 更新后状态是否变化。
- 商家编码是否重复。

### 10.5 看后端日志

后端控制台会输出请求和异常信息。

如果出现异常，不要只看最后一行，要往上找真正的原因。

常见关键词：

- `DuplicateKeyException`：唯一键冲突。
- `NullPointerException`：空指针。
- `SQLSyntaxErrorException`：SQL 写错或表字段不存在。
- `Table doesn't exist`：表不存在。
- `Column not found`：字段不存在。

## 11. 验收前自查清单

任务一完成后，逐项检查：

- 页面能进入。
- 列表能显示数据。
- 能按单品名称搜索。
- 能按商家编码搜索。
- 新增单品成功。
- 新增不填商家编码时，系统能自动生成。
- 新增启用商品时，重复商家编码会失败。
- 停用商品后，相同商家编码允许再次使用。
- 编辑单品成功。
- 编辑后列表能刷新。
- 批量停用成功。
- 批量启用成功。
- 批量启用遇到商家编码冲突会失败。
- 后端接口能在 Swagger 中看到。
- 前端 `serverApi` 能调用新接口。
- 数据库中的 `tenant_id` 正确。

## 12. 新人常见坑

### 12.1 后端接口写了，前端找不到方法

原因通常是没有重新生成 OpenAPI。

处理方式：

```text
先启动后端
再进入 frontend
执行 npm run openapi:fetch
执行 npm run openapi
```

### 12.2 页面写了，但是菜单里看不到

通常是忘了加路由。

检查：

```text
frontend/src/router/index.ts
```

### 12.3 数据库明明有数据，页面查不到

常见原因是 `tenant_id` 不一致。

前端本地请求默认带：

```text
X-Tenant-Id: test
```

如果你数据库里的数据不是这个租户，就可能查不到。

### 12.4 状态字段默认值不对

查询条件里的状态建议用 `Integer`，不要用 `int`。

原因：

```text
int 默认值是 0
0 又代表启用
这样无法区分“用户没传状态”和“用户选择了启用”
```

### 12.5 批量启用直接更新，导致编码冲突

批量启用不能只写：

```text
update goods_sku set status = 0 where id in (...)
```

因为启用前要检查商家编码是否和已有启用商品重复。

### 12.6 后端启动失败

先检查项目里是否还有 Git 冲突标记：

```text
<<<<<<<
=======
>>>>>>>
```

如果这些标记还在 Java、XML、YML 文件里，项目通常无法正常启动。

### 12.7 改了 SQL 但没生效

检查：

- Mapper XML 的 namespace 是否对应 Mapper 接口。
- 方法名是否一致。
- XML 文件是否在 `mapper-locations` 配置范围内。
- 后端是否重新启动。

### 12.8 前端请求 404

检查：

- URL 是否写错。
- 后端接口路径是否一致。
- Vite 代理是否把 `/api` 转发到后端。
- 后端是否已经启动。

## 13. 推荐学习顺序

如果你完全没基础，建议按这个顺序学：

1. 先看 `docs/task.md`，知道任务要求。
2. 再看本教程，建立整体地图。
3. 打开仓库管理页面，点一遍查询、新增、编辑、删除。
4. 对照代码看仓库管理流程。
5. 在 Swagger 里测试仓库接口。
6. 在数据库里看 `cfg_warehouse` 表变化。
7. 按任务一顺序做单品管理。
8. 每做完一个小功能就调试一次。
9. 做完后用验收清单逐项检查。
10. 最后复盘自己是否能讲清楚每一层职责。

## 14. 最后记住一句话

这个项目真正要训练的是完整链路思维：

```text
页面怎么收集数据
-> 接口怎么传数据
-> 后端怎么接数据
-> 业务规则在哪里处理
-> SQL 怎么查库和写库
-> 数据库结果怎么返回页面
```

任务一不是从零发明新系统，而是参考仓库管理样板，手写一套单品管理。

先跑通查询，再写新增；先跑通后端，再写前端；先做小闭环，再扩展完整功能。
