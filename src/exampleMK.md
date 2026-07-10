# 项目问题记录与理解笔记

这份笔记用于记录学习项目中遇到的问题、排查过程、修改方案和背后的前后端原理。

## 记录格式

每个问题都按下面几个部分记录：

1. 问题现象
2. 前端发送了什么
3. 后端接收了什么
4. 调用链路
5. 最终问题点
6. 修改方案
7. 原理总结

---

## 商品模块：批量启用不生效，批量停用正常

### 1. 问题现象

商品模块中，批量停用可以正常工作，但批量启用没有正常工作。

### 2. 当前已确认的信息

前端批量操作会发送：

- `ids`：选中的商品 ID 列表
- `status`：目标状态码

当前约定：

- `status = 0` 表示启用
- `status = 1` 表示停用

### 3. 初步分析方向

因为批量停用正常，而批量启用不正常，所以问题大概率不在“前端是否选中了数据”或者“批量接口是否能调用”这类公共逻辑中。

更值得重点检查的是：

- 启用时是否有额外校验
- `status = 0` 是否被后端某处误判为空或无效
- 启用状态和停用状态的枚举值是否在前后端保持一致
- 最终更新数据库时，`status = 0` 是否真的写入了数据库

### 4. 计划排查链路

按下面顺序一起查看：

```text
前端批量启用按钮
-> 前端 API 请求
-> 后端 GoodSkuApi
-> GoodSkuApplicationService
-> GoodSkuDomainService
-> GoodSkuRepositoryImpl
-> 数据库更新语句
```

### 5. 待继续分析

下一步从前端批量启用按钮开始，确认：

- 选中的 `ids` 是否正确
- 启用时发送的 `status` 是否为 `0`
- 请求地址是否为 `/api/setting/goodSku/batch-status`
- 请求方法是否与后端接口一致

---

## EasyPage作用

任务一的主页面通常可以理解成三块：

```text
搜索区
操作栏
数据面板
```

### 1. 搜索区

搜索区一般由 `SearchPanel` / `SearchCondition` 和里面的搜索组件组成。

搜索区的作用是收集用户输入或选择的查询条件。

前端搜索组件中的 `name` 很重要，它通常要和后端 `Query` 类里的字段名保持一致。

例如：

```text
前端搜索字段 name="skuCode"
后端 Query 字段 skuCode
```

这样搜索时，前端才能把这个字段放进请求负载中发送给后端。

后端接收到请求后，会把这些字段装进对应的 `Query` 对象，例如：

```text
GoodSkuQuery
PurchaseOrderQuery
PurchaseSummaryQuery
```

然后 MyBatis XML 中可以通过动态 SQL 判断这些字段是否有值：

```xml
<if test="query.skuCode != null and query.skuCode != ''">
    AND sku_code LIKE CONCAT('%', #{query.skuCode}, '%')
</if>
```

也就是说：

```text
搜索区输入的内容
-> 加入请求负载
-> 后端 Query 接收
-> XML 中参与 SQL 筛选
```

### 2. 操作栏

操作栏一般由 `TableCmdBar` 和 `cmd-menu` 组成。

`cmd-menu` 上的 `index` 用来和 script 中的 `handles` 绑定。

例如：

```vue
<cmd-menu index="batchEnable" label="批量启用"></cmd-menu>
```

对应 script 中：

```ts
handles.$('batchEnable').handle = async () => {
  // 点击批量启用后执行的逻辑
};
```

所以：

```text
cmd-menu 的 index
要和 handles.$('xxx') 里的 xxx 一致
```

操作栏本身不直接处理业务，它只是提供按钮入口；真正的业务逻辑写在 script 中的 `handles` 里。

### 3. 数据面板

数据面板一般由 `SearchTable` 负责。

它的作用包括：

```text
调用后端 page 接口
展示后端返回的数据
处理分页
处理表格列
处理行选择
```

可以简单理解为：

```text
SearchTable 负责显示数据
SearchCondition 负责收集查询条件
TableCmdBar 负责触发操作
```

### 4. 总结

主页面的职责可以这样记：

```text
搜索区负责查什么
操作栏负责做什么
数据面板负责显示什么
```

---

## VUEClass的作用

前端页面中的 TypeScript `class`，例如 `WarehouseClass`，可以理解成：

```text
前端表格的数据结构 + 表格列配置
```

它通常给 `SearchTable` 使用。

后端 `page` 接口返回 VO 数据后，前端表格会根据字段名把响应数据填入对应列。

例如后端返回：

```json
{
  "warehouseCode": "WH001",
  "warehouseName": "主仓",
  "status": 0
}
```

前端 class 中有：

```ts
warehouseCode = '';
warehouseName = '';
status = 0;
```

表格就能通过字段名对应，把后端返回的数据展示出来。

### 1. class 的整体作用

```ts
class WarehouseClass {
}
```

这里的 class 是前端 TypeScript 的 class，不是后端 Java class。

它主要负责：

```text
定义表格有哪些字段
定义哪些字段显示成列
定义列名、宽度、格式化方式
```

可以理解为：

```text
后端 VO 数据
-> 前端 class 字段
-> 表格列显示
```

### 2. RowId 的作用

```ts
@easy.RowId()
id = '';
```

`@easy.RowId()` 表示这个字段是表格每一行的唯一标识。

它常用于：

```text
选中行
编辑
删除
批量操作
```

如果没有稳定的 `id`，前端就很难判断当前操作的是哪一条数据。

### 3. ColInfo 的作用

```ts
@ColInfo('仓库编码', { width: 120 })
warehouseCode = '';
```

`@ColInfo` 表示这个字段要显示成表格列。

上面这段表示：

```text
列标题：仓库编码
列宽：120
字段名：warehouseCode
```

字段名要和后端 VO 返回的字段名一致。

例如：

```text
后端返回 warehouseCode
前端字段也叫 warehouseCode
```

这样表格才能自动把数据放到对应列里。

### 4. convert 的作用

`convert` 用于把后端返回的原始值转换成页面上更容易理解的显示内容。

例如：

```ts
convert: (params: any) => params.value || '-'
```

表示：

```text
有值就显示原值
没有值就显示 -
```

再比如状态字段：

```ts
convert: (params: any) => {
  return params.data.status === 0 ? '使用中' : '停用';
}
```

表示：

```text
0 显示为 使用中
1 显示为 停用
```

所以：

```text
convert 不改变后端数据
只改变前端页面上的显示效果
```

### 5. params.value 和 params.data

`params.value` 表示当前单元格的值。

例如当前列是 `contactName`，那么：

```text
params.value = 当前行的 contactName
```

`params.data` 表示当前整行数据。

当一个显示列需要多个字段共同组成时，就需要用 `params.data`。

例如地址列：

```ts
const data = params.data;
const parts = [data.province, data.city, data.district, data.address].filter(Boolean);
return parts.length > 0 ? parts.join('') : '-';
```

这里地址不是单个字段，而是由多个字段拼接出来的。

### 6. v 开头字段

像下面这种字段：

```ts
vAddress = '';
vWorkers = '';
vOperate = '';
```

通常可以理解为“前端虚拟显示列”。

它们不一定是后端真实返回的字段，而是前端为了展示需要定义的列。

例如：

```ts
@ColInfo('地址', ...)
vAddress = '';
province = '';
city = '';
district = '';
address = '';
```

这里：

```text
vAddress 是页面展示列
province / city / district / address 是后端返回的原始数据字段
```

前端通过 `convert` 把这些原始字段拼成一个地址展示出来。

### 7. 没有 ColInfo 的字段

没有 `@ColInfo` 的字段，一般不会直接显示成表格列。

例如：

```ts
province = '';
city = '';
district = '';
address = '';
workers: any[] = [];
sort = 0;
```

这些字段通常用于：

```text
接收后端数据
给其他显示列使用
编辑表单回填
业务逻辑判断
```

### 8. 操作列

```ts
@ColInfo('操作', { pinned: 'right', width: 200 })
vOperate = '';
```

操作列一般用来放：

```text
编辑
删除
查看
```

`pinned: 'right'` 表示固定在表格右侧。

操作列通常不直接依赖后端字段，而是后续通过渲染函数生成按钮。

### 9. 总结

可以这样记：

```text
有 @ColInfo：显示成表格列
没有 @ColInfo：只是接收和保存数据
字段名：负责和后端 VO 对应
convert：负责把原始值转换成页面展示值
v 开头字段：通常是前端虚拟展示列
```

---

## handles和普通函数的区别

前端页面中常见两种按钮逻辑写法：

```ts
handles.$('create').handle = async () => {
  // 上方操作栏按钮逻辑
};
```

和：

```ts
const handleEdit = async (row: WarehouseVO) => {
  // 某一行的编辑逻辑
};
```

它们本质上都是“点击后执行的函数”，但绑定方式和使用场景不同。

### 1. handles 绑定的是上方操作栏按钮

例如页面模板中有：

```vue
<cmd-menu index="create" label="新建仓库"></cmd-menu>
```

script 中写：

```ts
handles.$('create').handle = async () => {
  // 点击新建仓库后执行
};
```

这里的关键是：

```text
cmd-menu 的 index
对应
handles.$('xxx') 里的 xxx
```

例如：

```text
index="create"
对应
handles.$('create')
```

这种方式通常用于页面上方的操作栏按钮。

常见场景：

```text
新建
批量启用
批量停用
导出
刷新
```

这些操作一般是页面级操作，不一定依赖某一行数据。

### 2. 普通函数通常用于行内操作

例如：

```ts
const handleEdit = async (row: WarehouseVO) => {
  // 编辑当前这一行
};
```

这个函数本身只是普通函数，不会自动绑定到按钮。

它通常会在操作列中被手动调用：

```tsx
<el-button onClick={() => handleEdit(data)}>
  编辑
</el-button>
```

这里的 `data` 就是当前行数据。

所以普通行操作函数通常需要参数：

```ts
row: WarehouseVO
```

因为它需要知道当前操作的是哪一条数据。

常见场景：

```text
编辑当前行
删除当前行
查看当前行
```

### 3. 核心区别

```text
handles.$('create').handle
是把函数登记到上方操作栏按钮中

const handleEdit = async (row) => {}
是定义一个普通函数，后面由行内按钮手动调用
```

可以这样记：

```text
上方按钮：用 handles 绑定
行内按钮：定义 handleXxx(row)，点击时传入当前行
```

### 4. 为什么新建通常不用 row

新建操作一般是创建一条新数据，不依赖当前行。

所以可以写成：

```ts
handles.$('create').handle = async () => {
  // 打开新建表单
};
```

### 5. 为什么编辑需要 row

编辑操作必须知道要编辑哪一条数据。

所以通常写成：

```ts
const handleEdit = async (row: WarehouseVO) => {
  // row 就是当前行数据
};
```

一句话总结：

```text
handles 管页面级按钮
普通函数管具体行操作
```

### 6. as any 的作用

例如：

```ts
await (serverApi as any).batchUpdateSkuStatus({
  ids: ids,
  status: 1
});
```

真正调用后端的是：

```ts
batchUpdateSkuStatus(...)
```

`as any` 的作用是临时绕过 TypeScript 类型检查。

因为 `batchUpdateSkuStatus` 是手动补充到 `serverApi` 上的方法，原本的类型声明里可能没有它。

如果去掉 `as any`，写成：

```ts
serverApi.batchUpdateSkuStatus(...)
```

运行逻辑可能一样，但 TypeScript 可能报错：

```text
serverApi 上不存在 batchUpdateSkuStatus 方法
```

简单记：

```text
as any：让 TypeScript 先别检查这个对象的类型
括号：先把 serverApi 当成 any，再调用它的方法
```
