<script setup>
import _ from 'lodash'
import { storeToRefs } from 'pinia'
import { useCatalogStore } from '@/store'
import { useConfirmSubmit } from '@/composables'

// 组件属性
const props = defineProps({
  source: Object,
  filterOptionId: Array,
})

// 所有编目
const store = useCatalogStore()
const { data: catalogs } = storeToRefs(store)
// 加载数据
store.load()

// 编目选项
const options = computed(() => catalogs.value?.filter(e => !props.filterOptionId.includes(e.id)).map(e => ({label: e.name, value: e.id})))

// 当前编目
const data = ref({
  catalogId: props.source?.catalogId,
  catalogName: props.source?.catalogName,
  attributes: [],
  // ..._.cloneDeep(props.source)
})

watch (() => catalogs.value, () => {
  if (props.source && catalogs.value) {
    const { attributes, catalogId } = props.source
    const catalog = catalogs.value.find(e => e.id == catalogId)

    data.value.attributes = catalog.attributes?.map(e => {
      const attribute = attributes.find(attr => attr.attributeId == e.attributeId)
      if (attribute) {
        e.attributeValue = e.attributeType == 'checkbox' ? attribute.attributeValue : (Array.isArray(attribute?.attributeValue) ? attribute?.attributeValue.shift() : attribute.attributeValue)
      }
      return e
    })
  }
}, { immediate: true })

// 选择编目
const change = (id) => {
  const row = catalogs.value.find(e => e.id == id)
  data.value.catalogName = row.name
  data.value.attributes = _.cloneDeep(row.attributes)
}

// 表单规则
const rules = computed(() => ({
  catalogId: [{ required: true, message: '请选择编目' }],
}))

// ---- 以下是固定表达，无需更改
const validate = useConfirmSubmit('form', () => toValue(data))
defineExpose({ validate })
</script>

<template>
  <t-form ref="form" :data="data" :rules="rules" label-align="top" required-mark-position="right">
    <t-form-item v-if="!source?.catalogId" label="选择编目" name="catalogId">
      <t-select v-model="data.catalogId" :options="options" @change="change" />
    </t-form-item>
    <t-form-item v-for="attr in data.attributes" :label="attr.attributeName">
      <!-- 多选 -->
      <t-select v-if="attr.attributeType == 'checkbox'" v-model="attr.attributeValue" :options="attr.options" :placeholder="`请选择${attr.attributeName}`" multiple />
      <!-- 单选 -->
      <t-select v-else-if="attr.attributeType == 'radio'" v-model="attr.attributeValue" :options="attr.options" :placeholder="`请选择${attr.attributeName}`" />
      <!-- 文本 -->
      <t-input v-else-if="attr.attributeType == 'input'" v-model="attr.attributeValue" :placeholder="`请输入${attr.attributeName}`" :maxcharacter="120" />
    </t-form-item>
  </t-form>
</template>
