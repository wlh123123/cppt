<script setup>
import { useConfirmSubmit } from '@/composables'
import { CatalogAttrTypes } from '@/types/catalog'
import { PhPlus, PhPencilSimpleLine, PhX, PhDotsSixVertical } from '@phosphor-icons/vue'

// 组件属性
const props = defineProps({
  attr: Object
})

// 文本类型
const textMode = 'input'

// 列表rowKey
let rowIndex = 0

// 表单数据
const data = reactive({
  attributeName: props.attr?.attributeName,
  defaultValue: props.attr?.defaultValue,
  attributeType: props.attr?.attributeType || textMode,
  options: Array.from(props.attr?.options || [])
                .map(e => ({index: rowIndex++, value: e?.value || e}))
})

// 表单规则
const rules = {
  attributeName: [{ required: true, message: '请填写属性名称' }],
  attributeType: [{ required: true, message: '请选择属性类型' }],
  options: [{ required: true, message: '至少需要添加1个选项' }],
}

// 添加选项
const addOption = () => {
  data.options = [...data.options, { index: rowIndex++, value: '' }]
}
// 删除选项
const delOption = (index) => {
  data.options = data.options.filter((_,i) => i != index)
}

// ---- 以下是固定表达，无需更改
const validate = useConfirmSubmit('form', data)
defineExpose({ validate })
</script>

<template>
  <t-form ref="form" :data="data" :rules="rules" label-align="top" required-mark-position="right">
    <t-form-item label="属性名称" name="attributeName">
      <t-input v-model="data.attributeName" placeholder="请输入属性名称" :maxcharacter="20" />
    </t-form-item>
    <!-- <t-form-item label="占位符" name="defaultValue">
      <t-input v-model="data.defaultValue" placeholder="留空代表使用浏览器默认" />
    </t-form-item> -->
    <t-form-item label="属性类型" name="attributeType">
      <t-select v-model="data.attributeType" :options="CatalogAttrTypes" />
    </t-form-item>
    <t-form-item v-if="textMode != data.attributeType" label="属性内容" name="options">
      <t-button theme="primary" variant="text" size="small" @click="addOption">
        <template #icon><PhPlus weight="bold" class="t-icon" /></template>
        <span>添加选项</span>
      </t-button>

      <template #help>
        <s-table
          row-key="index"
          v-model:data="data.options"
          :columns="[{colKey: 'default'}]"
          :show-header="false"
          :hover="false"
          :fixed-header="false"
          size="small"
          drag-sort="row"
          empty="请先添加选项"
          borderless
        >
          <template #default="{ row, rowIndex }">
            <div class="option-row">
              <PhDotsSixVertical />
              <t-input v-model="row.value" placeholder="" />
              <s-button :icon="PhX" @click="delOption(rowIndex)" size="small" />
            </div>
          </template>
        </s-table>
      </template>
    </t-form-item>
  </t-form>
</template>

<style lang="less" scoped>
// 选项行样式
.option-row {
  display: flex;
  align-items: center;
  gap: 8px;
  .t-input { flex: auto; }
}
:deep(.t-table td) {
  padding-left: 0;
  padding-right: 0;
}
// 无选项不显示内容
:deep(.t-table__empty) {
  display: none;
}
</style>
