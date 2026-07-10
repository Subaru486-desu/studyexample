<template>
  <EasyPage>
    <SearchPanel ref="searchPanel" name="goodsku-basic">
      <!-- 搜索区域 -->
      <SearchCondition no-setting no-shortcut>
        <sf-input name="skuName" label="商品名称" />
        <sf-input name="skuCode" label="商品编码" /> 
      </SearchCondition>

      <!-- 操作栏 -->
      <TableCmdBar :handles="handles">
        <cmd-menu index="create" label="新建规格" primary></cmd-menu>
        <cmd-menu index="batchEnable" label="批量启用" type="success"></cmd-menu>
        <cmd-menu index="batchDisable" label="批量停用" type="danger"></cmd-menu>
      </TableCmdBar>

      <!-- 表格区域 -->
      <!-- 关键点：用row-selection表示选择 -->
      <SearchTable
        ref="searchTableRef"
        url="/api/setting/goodSku/page"
        :column-defs="GoodSkuClass"
        :row-height="50"
        row-selection="multiple"
        :more="searchTableMore"
        
        free-select-text
        no-rows-message="暂无数据"
        pagination
        row-multi-select-with-click
      />
    </SearchPanel>
  </EasyPage>
</template>









<script lang="tsx" setup>
import * as easy from '@/components/easy';
import { ColInfo } from '@/components/easy';
import { ref } from 'vue';
import { serverApi } from '@/api/server';
import GoodSkuForm from './GoodSkuForm.vue';
import type { GoodSkuVO } from '@openapi/server/models';

// =============================================
// 1. 基础引用与状态管理
// =============================================
const searchPanel = ref<easy.ISearchPanel>();


// 手动维护一个选中 ID 的集合，批量启用/停用时就从这里取 id。---486desu--
const selectedIdSet = ref<Set<string | number>>(new Set());

// SearchTable 会把 more 传给 ag-grid；行选中变化时，从表格 API 直接读取当前选中的行。---486desu--
const searchTableMore = {
  onRowSelected(event: any) {
    const selectedRows = event.api.getSelectedRows();
    selectedIdSet.value = new Set(selectedRows.map((row: any) => row.id));
  }
};

// =============================================
// 2. 表格列定义类
// =============================================
class GoodSkuClass {
  @easy.RowId()
  id = '';

  @ColInfo('商品编码', { width: 120 })
  skuCode = '';

  @ColInfo('商品名称', { width: 150 })
  skuName = '';

  @ColInfo('供应商', { width: 100 })
  supplier = '';

  @ColInfo('采购价', {
    width: 130,
    convert: (params: any) => params.value || '-'
  })
  purchasePrice = 0; 

  @ColInfo('状态', {
    width: 80,
    convert: (params: any) => {
      return params.data.status === 0 ? '启用' : '停用';
    }
  })
  status = 0;

  @ColInfo('操作', { pinned: 'right', width: 150 })
  vOperate = '';
}

// =============================================
// 3. 操作按钮逻辑
// =============================================
// 创建一个能保存数据的操作栏对象
const handles = new easy.TableCmdHandles<GoodSkuClass>();

// 1. 新建
handles.$('create').handle = async () => {
  const result = await easy.showDrawer(
    GoodSkuForm,
    { mode: 'create' },
    { title: '新增商品规格', size: '60%', defaultFooter: true }
  );
  if (result) {
    searchPanel.value?.search();
  }
};

// 2. 批量启用
handles.$('batchEnable').handle = async () => {
  // 从我们维护的 Set 中获取 ID 列表
  const ids = Array.from(selectedIdSet.value);
  //如果没有获取到数据，提示用户勾选商品
  if (ids.length === 0) {
    return easy.notifyWarning('请先在表格中勾选要启用的商品');
  }
//获取到之后，
  try {
    await easy.confirm(`确定启用选中的 ${ids.length} 个商品吗？`);
    // 调用修正后的 API 方法名
    // batchUpdateSkuStatus 是在 api/server.ts 里手动补充的方法，类型文件里没有声明，所以这里用 any 调用。---486desu--
    await (serverApi as any).batchUpdateSkuStatus({ 
      ids: ids, 
      status: 0 // 0 代表启用
    });
    easy.notifySuccess('启用成功');
    // 清空选中状态并刷新表格
    selectedIdSet.value.clear();
    searchPanel.value?.search();
  } catch (e) {
    // 用户取消或报错
  }
};

// 3. 批量停用
handles.$('batchDisable').handle = async () => {
  const ids = Array.from(selectedIdSet.value);
  
  if (ids.length === 0) {
    return easy.notifyWarning('请先在表格中勾选要停用的商品');
  }

  try {
    await easy.confirm(`确定停用选中的 ${ids.length} 个商品吗？`);
    // batchUpdateSkuStatus 是在 api/server.ts 里手动补充的方法，类型文件里没有声明，所以这里用 any 调用。---486desu--
    await (serverApi as any).batchUpdateSkuStatus({ 
      ids: ids, 
      status: 1 // 1 代表停用
    });
    easy.notifySuccess('停用成功');
    selectedIdSet.value.clear();
    searchPanel.value?.search();
  } catch (e) {
    // 用户取消或报错
  }
};

// 4. 编辑
const handleEdit = async (row: GoodSkuVO) => {
  const result = await easy.showDrawer(
    GoodSkuForm,
    { mode: 'edit', data: row },
    { title: '编辑商品规格', size: '60%', defaultFooter: true }
  );
  if (result) {
    searchPanel.value?.search();
  }
};

// 5. 删除
const handleDelete = async (row: GoodSkuVO) => {
  try {
    await easy.confirm('确定删除该商品规格吗？删除后不可恢复');
    await serverApi.deleteGoodSku({ id: row.id! });
    easy.notifySuccess('删除成功');
    searchPanel.value?.search();
  } catch (e) {
    // 忽略错误
  }
};

// 自定义操作列渲染
easy.columnRenderer(GoodSkuClass, 'vOperate').jsx((param) => {
  const data = param.data!;
  return () => (
    <div>
      <el-button type="primary" link size="small" onClick={() => handleEdit(data)}>
        编辑
      </el-button>
      <el-button type="danger" link size="small" onClick={() => handleDelete(data)}>
        删除
      </el-button>
    </div>
  );
});
</script>
