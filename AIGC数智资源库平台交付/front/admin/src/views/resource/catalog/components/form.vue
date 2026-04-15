<script setup>
import { useConfirmSubmit } from '@/composables'
import { attrColumns } from '../constants'
import { openAttrForm } from '../index'
import { PhPlus, PhPencilSimpleLine, PhTrashSimple } from '@phosphor-icons/vue'

// 组件属性
const props = defineProps({
  row: Object
})

// 列表rowKey
let rowIndex = 0

// 表单数据
const data = reactive({
  name: props.row?.name,
  attributes: Array.from(props.row?.attributes || [])
                   .map(e => Object.assign({index: rowIndex++}, e))
})

// 表单规则
const rules = {
  name: [{ required: true, message: '请填写编目名称' }],
  attributes: [{ required: true, message: '至少需要添加1个属性' }],
}

// 添加或编辑属性
const editAttr = (row, index = null) => {
  openAttrForm(row).then(row => {
    row.index = rowIndex++
    if (index !== null) {
      data.attributes[index] = row
      // 强制更新
      data.attributes = [...data.attributes]
    } else {
      data.attributes = [...data.attributes, row]
    }
  })
}

// 删除属性
const deleteAttr = (index) => {
  data.attributes = data.attributes.filter((_,i) => i != index)
}

// ---- 以下是固定表达，无需更改
const validate = useConfirmSubmit('form', data)
defineExpose({ validate })
</script>

<template>
  <t-form ref="form" :data="data" :rules="rules" label-align="top" required-mark-position="right">
    <t-form-item label="编目名称" name="name">
      <t-input v-model="data.name" :maxcharacter="40" placeholder="请输入" />
    </t-form-item>
    <t-form-item label="属性" name="attributes">
      <t-button theme="primary" variant="outline" size="small" @click="editAttr()">
        <template #icon><PhPlus weight="bold" class="t-icon" /></template>
        <span>新建属性</span>
      </t-button>
      <template #help>
        <s-table
          row-key="index"
          v-model:data="data.attributes"
          :columns="attrColumns"
          :fixed-header="false"
          empty="请添加属性"
          drag-sort="row"
        >
          <template #action="{ row, rowIndex }">
            <s-button :icon="PhPencilSimpleLine" @click="editAttr(row, rowIndex)" size="small" />
            <s-button :icon="PhTrashSimple" @click="deleteAttr(rowIndex)" size="small" />
          </template>
        </s-table>
      </template>
    </t-form-item>
  </t-form>
</template>
