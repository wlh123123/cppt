<script setup>
import { PhPencilSimpleLine, PhTrashSimple } from '@phosphor-icons/vue'

const emit = defineEmits(['edit', 'delete'])

// 组件属性
const props = defineProps({
  source: Object,
  editable: Boolean,
})

// 编目明细
const items = computed(() => {
  return props.source?.attributes?.map(e => ({
    label: e.attributeName,
    content: Array.isArray(e.attributeValue) ? e.attributeValue : [e.attributeValue]
  }))
})
</script>

<template>
  <div class="catalog">
    <div class="catalog-title">
      <h5>{{ source.catalogName }}</h5>
      <t-space v-if="editable" :size="0">
        <s-button icon-tip="编辑" :icon="PhPencilSimpleLine" size="small" @click="emit('edit')" />
        <s-button icon-tip="删除" :icon="PhTrashSimple" size="small" danger @click="emit('delete')" />
      </t-space>
    </div>
    <div class="catalog-body">
      <t-space v-for="item in items" class="catalog-item" :size="12">
        <div class="catalog-item-title">{{ item.label }}</div>
        <div class="catalog-item-body">
          <t-space :size="4" break-line separator>
            <span v-for="attr in item.content">{{ attr }}</span>
          </t-space>
        </div>
      </t-space>
    </div>
  </div>
</template>
<style lang="less" scoped>
.catalog {
  padding: var(--td-comp-paddingTB-s) var(--td-comp-paddingLR-m);
  background: var(--td-gray-color-2);
  border: 1px solid var(--td-gray-color-3);
  border-radius: 12px;

  +.catalog {
    margin-top: var(--td-comp-margin-s);
  }

  h5 {
    font-size: var(--td-font-size-m);
  }
  &-body {
    padding: var(--td-comp-paddingTB-xs) var(--td-comp-paddingLR-s);
    background: var(--td-bg-color-specialcomponent);
    border-radius: 8px;
  }

  &-title {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: var(--td-comp-margin-s);
  }

  &-item {
    display: flex;
    padding: var(--td-comp-paddingTB-xxs) var(--td-comp-paddingLR-xs);

    &-title {
      color: var(--td-gray-color-5);
      min-width: 5em;
      white-space: nowrap;
    }
    &-body {
      // 
    }
  }
}
</style>
