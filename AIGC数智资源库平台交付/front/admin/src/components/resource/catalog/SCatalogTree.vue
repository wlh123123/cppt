<script setup>
import _ from 'lodash'
import { useConfrimDialog } from '@/composables'
import { PhPlus } from '@phosphor-icons/vue'

// 表单组件
import Form from './SCatalogForm.vue'

// 组件属性
const props = defineProps({
  // data: Array,
  // 对话框里需要显示添加按钮
  dialog: Boolean,
  // 是否可编辑
  editable: Boolean,
})

// 当前编目列表
const catalogs = defineModel({ type: Array, default: [] })

// 编辑
const edit = (index = null) => {
  const isEdit = null !== index
  const source = isEdit ? catalogs.value[index] : null
  useConfrimDialog({
    header: isEdit ? '编辑编目' : '添加编目',
    form: Form,
    formOptions: { source, filterOptionId: catalogs.value?.map(e => e.catalogId) },
    width: 400,
    onConfirm: (catalog) => {
      if (isEdit) {
        catalogs.value[index] = catalog
      } else {
        // catalogs.value.push({ ...catalog })
        catalogs.value = [...catalogs.value, catalog]
      }
    }
  })
}

// 删除
const remove = (index) => {
  catalogs.value = catalogs.value?.filter((_,i) => i != index)
}

// ---- 以下是固定表达，无需更改
const validate = () => {
  if (catalogs.value.length == 0) throw 'empty'
  return {
    data: toValue(catalogs.value),
    overwrite: false
  }
}
defineExpose({ validate, edit })
</script>

<template>
  <div>
    <template v-if="dialog">
      <slot v-if="$slots.button" name="button" />
      <t-button v-else theme="primary" size="small" @click="edit()">
        <span>添加编目</span>
        <template #icon><PhPlus icon-weight="bold" /></template>
      </t-button>
    </template>

    <s-catalog-item
      v-for="(catalog, index) in catalogs"
      :source="catalog"
      :editable="editable"
      @edit="edit(index)"
      @delete="remove(index)"
      class="catalog" />
  </div>
</template>

<style lang="less" scoped>
.catalog {
  margin-top: var(--td-comp-margin-s);
}
</style>
