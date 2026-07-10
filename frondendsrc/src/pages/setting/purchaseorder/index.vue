


<template>
    <EasyPage>
<SearchPanel
    ref="searchPanel" 
    name="purchase-basic">
<!-- 这个栏框设置的name会直接作为返回的名称,必须和后端的查询参数字段名一致 -->
<SearchCondition no-setting no-shortcut>
    <sf-input name="orderNo" label="采购单号"/>
    <sf-input name="supplier" label="供应商"/>
</SearchCondition>

<!--表格操作工具，只有个增加吧-->
<TableCmdBar :handles="handles">  <!--这个是什么？-->
    <cmd-menu index="create" label="新建采购单" primary></cmd-menu>
    
</TableCmdBar>

<!--dearchtable 数据表格组件，用来呈现内容-->
 <!--
        SearchTable：数据表格组件
        url：后端分页查询接口
        column-defs：列定义（由 Class 的装饰器定义）看看要不要复用warehouse的
        pagination：启用分页
        free-select-text：允许自由选中文字
      -->
      <SearchTable
        ref="searchTableRef"
        url="/api/setting/purchase-order/page"
        :column-defs="PurchaseOrderClass"
        :row-height="50"
        row-selection="multiple"
        
        free-select-text
        no-rows-message="暂无数据"
        pagination
        
      />
    </SearchPanel>


    </EasyPage>
</template>




<script lang="tsx" setup>

import PurchaseOrderForm from './purchaseOrderForm.vue';
import EasyPage from '@/components/easy/common/EasyPage.vue';
import TableCmdBar from '@/components/easy/common/TableCmdBar.vue';
import SearchCondition from '@/components/easy/search/SearchCondition.vue';
import SearchPanel from '@/components/easy/search/SearchPanel.vue';
import SearchTable from '@/components/easy/search/SearchTable.vue';
import { ColInfo } from '@/components/easy';


import * as easy from '@/components/easy';

import { ref } from 'vue';
// ref：Vue 3 的响应式引用，用于获取子组件实例,这个可能涉及了抽屉



import { serverApi } from '@/api/server';
import type { PurchaseOrderListVO } from '@openapi/server/models';
import purchaseOrderForm from './purchaseOrderForm.vue';





//
const searchPanel = ref<easy.ISearchPanel>();

 class PurchaseOrderClass {

// @easy.RowId() 标记 id 字段为行标识
  @easy.RowId()
  id = '';

    @ColInfo('采购单编号',{width:150})
  orderNo='';

    @ColInfo('供应商',{width:200})
  supplier = '';
 @easy.ColInfo('数量',{width:200})
// OpenAPI 里 PurchaseOrderListVO.quantity 是 string，这里保持一致，避免编辑传参时报类型错误。---486desu--
quantity = '';



@easy.ColInfo('采购时间',{width:120})
purchaseTime = '';
//     @easy.ColInfo('采购时间', {
//   mode: 'dateEdit',
//   cellRendererParams: {
//     valueFormat: 'YYYY-MM-DD',
//     format: 'YYYY-MM-DD'
//   }
// })
// date = '';


@easy.ColInfo('运费', {width:120})
  freight = 0;
//     @easy.ColInfo('运费', {
//   mode: 'numberEdit',
//   cellRendererParams: {
//     decimal: 2,
//     elMin: 0,
//     elMax: 9999,
//     withButton: true
//   }
// })
//   freight = 0;
@easy.ColInfo('备注', {width:170})
remark = '';

@easy.ColInfo('总价', {width:100})
  totalAmount = 0;


@ColInfo('操作', { pinned: 'right', width: 200 })
  vOperate = '';

  sort = 0;



}




// =============================================
const handles = new easy.TableCmdHandles<PurchaseOrderClass>();
// 新建仓库：打开弹窗，成功后刷新表格
handles.$('create').handle = async () => {
  const result = await easy.showDrawer(
    purchaseOrderForm,
    { mode: 'create' },
    { title: '新建采购单', size: '60%', defaultFooter: true }
  );
  if (result) {
    searchPanel.value?.search(); // 重新搜索刷新数据
  }
};

// 编辑：打开编辑弹窗，传入get方法
const handleEdit = async (row: PurchaseOrderListVO) => {
  // 模仿仓库模块：编辑前先根据 id 查询详情，page 列表没有完整明细 items。---486desu--
  const { data } = await serverApi.getPurchaseOrder({ id: row.id! });

  const result = await easy.showDrawer(
    purchaseOrderForm,
    { mode: 'edit', data: data.data },
    { title: '编辑采购单', size: '60%', defaultFooter: true }
  );
  if (result) {
    searchPanel.value?.search();
  }
};


easy.columnRenderer(PurchaseOrderClass, 'vOperate').jsx((param) => {
  const data = param.data!;
  return () => (
    <div>
      <el-button type="primary" link size="small" onClick={() => handleEdit(data)}>
        编辑
      </el-button>
      
    </div>
  );
});



</script>
