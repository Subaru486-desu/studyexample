// ============================================================
// WorkerClass.ts —— 作业人员 表格列定义
//
// 【知识点：TypeScript 类 + 装饰器（Decorator）】
// 用"类 + 装饰器"的方式定义表格的列结构。
// @ColInfo 是自定义装饰器，用来描述列的标题、宽度、编辑方式等。
// 装饰器是 TypeScript 的实验特性，以 @ 开头，可以附加到类/属性/方法上。
// 文档：https://www.typescriptlang.org/docs/handbook/decorators.html
//
// 【知识点：ES Module（模块）】
// export 导出类/函数，其他文件可以用 import 引入。
// 这是 JavaScript 的模块化标准。
// 文档：https://developer.mozilla.org/zh-CN/docs/Web/JavaScript/Guide/Modules
// ============================================================
//把组件easy引入
import Big from 'big.js';
import * as easy from '@/components/easy';

// 从 easy 中解构出常用的装饰器和工具函数
// 解构赋值：从对象中提取属性，赋值给同名变量
// 文档：https://developer.mozilla.org/zh-CN/docs/Web/JavaScript/Reference/Operators/Destructuring_assignment
const { RowId, ColInfo, FormParam } = easy;

// -------------------------------------------------------
// WorkerClass：定义作业人员子表的每一列
//
// 每个属性对应表格的一列：
// - 属性名 = 字段名（对应后端数据字段）
// - @ColInfo('标题', { 配置 }) 定义列标题和显示方式
// - @FormParam() 标记该字段为表单参数，提交时会被包含
// -------------------------------------------------------



export class PurchaseOrderItemClass {

// @easy.RowId() 标记 id 字段为行标识
  @easy.RowId()
  id = '';

    @ColInfo('商品编码',{width:150})
  purchaseOrderId='';

    @ColInfo('供应商',{width:120})
  supplier = '';

    @easy.ColInfo('数量', {
  mode: 'numberEdit',
  cellRendererParams: {
    decimal: 2,
    elMin: 0,
    elMax: 9999,
    withButton: true
  }
})
quantity: number = 0;


    @easy.ColInfo('商品名称', {

  cellRendererParams: {
    maxLength: 50,
    withButton: true
  }
})
 
skuName: string = '';

    @easy.ColInfo('价格', {
  mode: 'numberEdit',
  cellRendererParams: {
    decimal: 2,
    elMin: 0,
    elMax: 9999,
    withButton: true
  }
})
  purchasePrice: number = 0;

   






}