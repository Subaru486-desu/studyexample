
<template>

<EasyForm ref="formRef" name="purchaseOrder-form" :model="formData" :rules="rules" label-width="100px">
    <!-- 上方操作栏目 -->
<FormItems>
      <fi-input name="orderNo" label="采购单号" :maxlength="50" required />
      <fi-date-time name="purchase_time" label="采购时间" :maxlength="100" required />


      <fi-input name="freight" label="运费" :maxlength="50" />
      <fi-input name="remark" label="备注" :maxlength="50" />



    <!-- 采购单号 采购时间 运费 备注 -->
</FormItems>






<TableCmdBar :handles="handles">
      <cmd-menu index="addskuDialog" label="添加商品(弹窗)" text></cmd-menu>
    </TableCmdBar>


<!-- // 下方操作栏目,用于选择商品
<TableCmdBar :handles="handles">

      <cmd-menu index="addGoodSku" label="添加商品(弹窗)" text></cmd-menu>

    </TableCmdBar> -->


<!-- 下方显示数据，方便选中操作,模仿仓库添加工作人员弹窗,数据来源为选中或者get方法 -->
 <FormTable
      ref="formTableRef"

      name="items"
      :column-defs="PurchaseOrderItemClass"
      :row-height="60"
      row-selection="multiple"
      :data="formData.items"
    />

</EasyForm>



</template>

<script lang="ts" setup>
import * as easy from '@/components/easy';
import { reactive, ref } from 'vue';
import { serverApi } from '@/api/server';
import type { PurchaseOrderListVO} from '@openapi/server/models';
  //选择商品弹窗

import { pull, remove } from 'lodash-es';
import { GoodSkuSelectClass } from './GoodSkuSelectClass.ts';
import goodSkuSelect from './goodSkuSelect.vue';


import Big from 'big.js';


// 从 easy 中解构出常用的装饰器和工具函数
// 解构赋值：从对象中提取属性，赋值给同名变量
// 文档：https://developer.mozilla.org/zh-CN/docs/Web/JavaScript/Reference/Operators/Destructuring_assignment
const { RowId, ColInfo, FormParam } = easy;





class PurchaseOrderItemClass {

// @easy.RowId() 标记 id 字段为行标识
  @easy.RowId()
  id = '';

    @ColInfo('商品编码',{width:150})
  skuCode='';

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
quantity = 0;


    @easy.ColInfo('商品名称', {

  cellRendererParams: {
    maxLength: 50,
    withButton: true
  }
})

skuName = '';

    @easy.ColInfo('价格', {
  mode: 'numberEdit',
  cellRendererParams: {
    decimal: 2,
    elMin: 0,
    elMax: 9999,
    withButton: true
  }
})
  purchasePrice
 = 0;


}










////这个是添加商品的操作面板有两种选项，前者是创建，后者是打开弹窗编辑
const props = defineProps<{
  mode: 'create' | 'edit';
  data?: PurchaseOrderListVO;
  popupCtx?: easy.PopupCtx<boolean>;
}>();


// usePopup：内部封装的弹窗逻辑工具，提供 resultDef（确定按钮回调）、done（关闭弹窗）等功能，保证能正常关闭弹窗
const popup = easy.usePopup(props);


const formRef = ref<easy.IEasyForm>();
const formTableRef = ref<easy.IFormTable>();

const handles = new easy.TableCmdHandles();//操作栏的命令处理函数,与刷新出新的数据有关?












//formData是返回的数据,包含采购单号,采购时间,运费,备注,明细列表,现在要找出这个明细中的类型,这个是返回结果

const formData = reactive({
  orderNo: '',
  purchase_time: '',
  freight: 0,

  remark: '',
 items: [] as GoodSkuSelectClass[]
});

if (props.mode === 'edit' && props.data?.items) {         //只有在“编辑模式”，并且传进来的 props.data 里面有 items 明细时，才执行下面的代码。
  // 编辑采购单时，get 接口返回的明细需要先放进 formData.items，FormTable 才能显示。---486desu--
  formData.items = props.data.items.map((item: any) => {
    const row = new GoodSkuSelectClass();
    row.id = item.skuId;
    row.skuCode = item.skuCode;
    row.skuName = item.skuName;
    row.supplier = item.supplier;
    row.quantity = item.quantity;
    row.purchasePrice = item.purchasePrice;
    row.totalAmount = item.totalAmount;
    return row;
  });
}











//完成按钮绑定逻辑 result里面的数据也是在这个步骤产生,await会停止整个过程
handles.$('addskuDialog').handle = async () => {
  const tableApi = formTableRef.value?.api();
  if (!tableApi) return;

  const result = await easy.showDialog(
    goodSkuSelect,
    {},
    {
      title: '选择商品',
      size: '80%',
      defaultFooter: true,
    }
  );

  // 如果用户取消或未选择任何商品，则直接返回
  if (!result || result.length === 0) return;
  // 1. 将弹窗返回的数据转换为表格需要的格式
  const newRowSet: GoodSkuSelectClass[] = result.map(item => {
    const newRow = new GoodSkuSelectClass();
    newRow.id = item.id;
    newRow.skuCode = item.skuCode;
    newRow.skuName = item.skuName;
    newRow.quantity = item.quantity;
    newRow.purchasePrice = item.purchasePrice;
    // 修正了这里，应该是 价格乘以数量
    newRow.totalAmount = item.purchasePrice * item.quantity;
    return newRow;
  });

  // 2. 【优化】增加去重逻辑，避免添加重复商品
  // 假设 skuCode 是商品的唯一标识
  const existingSkuCodes = new Set(formData.items.map(item => item.skuCode));
  const uniqueNewRows = newRowSet.filter(newRow => !existingSkuCodes.has(newRow.skuCode));

  if (uniqueNewRows.length > 0) {
    // 3. 更新表格视图
    tableApi.applyTransaction({ add: uniqueNewRows });
    // 注意：如果 FormTable 正确绑定了 :model-value="formData.items"，
    // 那么下面这行 push 操作就是多余的，因为 applyTransaction 已经更新了数据源。
    // 但为了兼容当前代码结构，暂时保留。
    formData.items.push(...uniqueNewRows);
  } else {
    easy.notifyWarning('所选商品已存在于明细中');
  }
};






//收到数据后调用api创建采购单
popup.resultDef(async () => {
  await formRef.value?.validate();

  if (props.mode === 'create') {
    await serverApi.createPurchaseOrder(formData);
  } else {
    await serverApi.updatePurchaseOrder({ ...formData, id: props.data!.id });
  }
  popup.done(true);
});






</script>
