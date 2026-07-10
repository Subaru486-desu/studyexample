<template>
  <EasyPage>
    <!-- name 使用字符串，不要写成 :name="items"，否则 Vue 会去找不存在的 items 变量。---486desu-- -->
    <SearchPanel
      ref="searchPanel"
      name="items"
    >

<!-- 选择商品工具 关闭筛选功能-->
    
      <!-- <SearchCondition>

        <sf-input
          name="workerNo"
          label="编号"

        ></sf-input>
        
        <sf-input
          name="workerName"
          label="名称"
        ></sf-input>
      </SearchCondition> -->



<!-- 用于展示商品url选择商品的page方法，这里选择和任务一相同的 -->

      <SearchTable
          ref="searchTable"
           name="items" 
          style="height: 100%"
          :url="'/api/setting/goodSku/page'"
          :column-defs="GoodSkuSelectClass"
          :row-height="40"
          :row-selection="props?.rowSelection"
          :row-multi-select-with-click="true"
          :free-select-text="true"
          :page-sizes="[50, 100, 200, 500, 1000]"
          :seq="false"
          :show-config="false"
        />
    </SearchPanel>
  </EasyPage>
</template>
<script lang="tsx" setup>
import { GoodSkuSelectClass } from './GoodSkuSelectClass';//选择商品弹窗的列定义
import * as easy from '@/components/easy';
import { ref, onMounted } from 'vue';


// 选择商品弹窗的属性
const props = withDefaults(
  defineProps<{
    rowSelection: 'single' | 'multiple'; // 表格单选/多选
    popupCtx?: easy.PopupCtx<any[]>;
    url?: string;
  }>(),
  {
    rowSelection: 'multiple'
  }
);





const searchTable = ref<easy.ISearchTable<GoodSkuSelectClass>>();
const popup = easy.usePopup(props);
popup.resultDef(() => {
  const skuitems = searchTable.value?.api().getSelectedRows();
  console.log(skuitems)
  if (!skuitems?.length) {
    return easy.notifyError('请选择商品')
  };
  console.log('选择的商品2:',skuitems);

  popup.done(skuitems)
});




</script>
