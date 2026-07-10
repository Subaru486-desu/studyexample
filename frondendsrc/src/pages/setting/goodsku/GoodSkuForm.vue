<template>
  <EasyForm ref="formRef" name="goodsku-form" :model="formData" :rules="rules" label-width="100px">
    <FormItems>
      <fi-input name="skuCode" label="商品编码" :maxlength="50"  />
      <fi-input name="skuName" label="商品名称" :maxlength="100" required />
      
      <fi-select name="status" label="状态" required>
        <el-option label="启用" :value="0"></el-option>
        <el-option label="停用" :value="1"></el-option>
      </fi-select>
      
      <fi-input name="supplier" label="供应商" :maxlength="50" />
      <fi-input name="purchasePrice" label="采购价" :maxlength="20" />
    </FormItems>
  </EasyForm>
</template>

<script lang="ts" setup>
import * as easy from '@/components/easy';
import { reactive, ref } from 'vue';
import { serverApi } from '@/api/server';
import type { GoodSkuVO } from '@openapi/server/models';

const props = defineProps<{
  mode: 'create' | 'edit';
  data?: GoodSkuVO;
  popupCtx?: easy.PopupCtx<boolean>;
}>();

const popup = easy.usePopup(props);
const formRef = ref<easy.IEasyForm>();

// 表单数据模型 (字段名与后端 GoodSkuVO 完全一致)
const formData = reactive({
  skuCode: '',
  skuName: '',
  status: 0,
  supplier: '',
  // purchasePrice 后端需要 number，不能用空字符串初始化。---486desu--
  purchasePrice: 0
});

// 校验规则
const rules: easy.FormRules = {
  skuCode: [{ required: true, message: '请输入商品编码', trigger: 'blur' }],
  skuName: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }],
};

// 编辑模式下，回显数据
if (props.mode === 'edit' && props.data) {
  Object.assign(formData, {
    skuCode: props.data.skuCode || '',
    skuName: props.data.skuName || '',
    status: props.data.status ?? 0,
    supplier: props.data.supplier || '',
    // 编辑回显时用 ??，避免价格为 0 时被误换成其他默认值。---486desu--
    purchasePrice: props.data.purchasePrice ?? 0
  });
}

// 提交逻辑
popup.resultDef(async () => {
  await formRef.value?.validate();

  if (props.mode === 'create') {
    await serverApi.createGoodSku(formData);
  } else {
    await serverApi.updateGoodSku({ ...formData, id: props.data!.id });
  }
  popup.done(true);
});
</script>
