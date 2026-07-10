<template>

<EasyPage>
    <SearchPanel ref="searchPanel" name="purchase-summary">
      <!--
        SearchCondition：搜索条件区域
        sf-input / sf-select：内部封装的搜索表单组件 这个很重要，关乎传过去的参数名
        name 属性对应后端的查询参数字段名
      -->
      <SearchCondition no-setting no-shortcut>
        <!-- 不能加冒号，否则会去找一个叫 skuSup 的变量 -->
        <sf-select name="skuSup" label="查询类型" clearable>
          <el-option label="单品" value="sku"></el-option>
          <el-option label="单品+供货商" value="skuSup"></el-option>

        </sf-select>
        
      </SearchCondition>

         

      <!--
        SearchTable：数据表格组件
        url：后端分页查询接口
        column-defs：列定义（由 WarehouseClass 的装饰器定义）
        pagination：启用分页
        free-select-text：允许自由选中文字
      -->
      <SearchTable
        url="/api/setting/summary/page"
        :column-defs="PurchaseSummaryClass"
        :row-height="50"
        row-selection="multiple"
        free-select-text
        no-rows-message="暂无数据"
        pagination
        row-multi-select-with-click/>
  </SearchPanel> 
  </EasyPage>


    </template>




<script setup lang="ts">
import { ref } from 'vue'
  import * as easy from '@/components/easy';
import { ColInfo } from '@/components/easy';

import { serverApi } from '@/api/server';

import type { GoodSkuVO } from '@openapi/server/models';
  class PurchaseSummaryClass{
// @easy.RowId() 
  skuId = '';

  @ColInfo('商品编码', { width: 200 })
  skuCode = '';

  @ColInfo('商品名称', { width: 200 })
  skuName = '';

  @ColInfo('供应商', { width: 250 })
  supplier = '';

  @ColInfo('数量', {
    width: 130,
    convert: (params: any) => params.value || '-'
  })
  totalQuantity = 0; 

  @ColInfo('总价', {
    width: 80,
    convert: (params: any) => {
      return params.value || '-';
    }
  })
  totalAmount = 0;
  }
</script>
