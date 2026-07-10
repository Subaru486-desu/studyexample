
import Big from 'big.js';
import * as easy from '@/components/easy';

// 从 easy 中解构出常用的装饰器和工具函数
// 解构赋值：从对象中提取属性，赋值给同名变量
// 文档：https://developer.mozilla.org/zh-CN/docs/Web/JavaScript/Reference/Operators/Destructuring_assignment
const { RowId, ColInfo, FormParam } = easy;

//用于选择商品时展示商品数据
export class GoodSkuSelectClass {
  @easy.RowId()
  id: string = '';

  @ColInfo('商品编码', { width: 120 })
  skuCode: string = '';

  @ColInfo('商品名称', { width: 150 })
  skuName: string = '';

  @ColInfo('供应商', { width: 100 })
  supplier: string = '';

  // ✅ 显式声明为 number，防止被赋值为 string
  @ColInfo('采购价', {
    width: 130,
    convert: (params: any) => params.value || '-'
  })
  purchasePrice: number = 0; 

  // ✅ 明确这是数量，必须是数字
  @ColInfo('数量', { width: 80 })
  quantity: number = 0;

  // ✅ 明确这是总价，必须是数字
  @ColInfo('总价', { width: 80 })
  totalAmount: number = 0;
}
