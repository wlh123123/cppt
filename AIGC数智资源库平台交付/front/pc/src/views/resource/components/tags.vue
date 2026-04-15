<script setup>
import { getTags } from '@/api/catalog'
const model = defineModel()

// 可选参数
const props = defineProps({
  param: Object,
  search: { type: [String, null], default: '' }
})

// 标签树数据
const tags = ref([])
// 加载数据
watchEffect(() => {
  getTags(props.param).then(res => {
    tags.value = res.data
  })
})
</script>

<template>
  <div class="tags">
    <flex v-if="search != null" justify="between" align="center" class="tags-header">
      <div>
        <span>标签</span>
        <a-tag v-if="model.length > 0" :bordered="false" style="margin-left:4px">{{ model.length }}</a-tag>
      </div>
      <span>搜索</span>
    </flex>

    <a-tree
      v-model:checkedKeys="model"
      :treeData="tags"
      :fieldNames="{children:'children', title:'title', key:'id'}"
      checkable
      :selectable="false"
      block-node
    >
      <!-- 自定义标题   -->
      <template #title="{ dataRef }">
        <flex :gap="8" justify="between" align="center">
          <a-typography-text :content="dataRef.title" class="title" ellipsis />
          <a-tag v-if="dataRef?.total" :bordered="false" :color="model.includes(dataRef.id)?'geekblue':''">{{ dataRef.total }}</a-tag>
        </flex>
      </template>
      <!-- 自定义树节点的展开/折叠图标 -->
      <template #switcherIcon="{ switcherCls }">
        <span :class="switcherCls">
          <ph-caret-down weight="bold"/>
        </span>
      </template>
    </a-tree>
  </div>
</template>

<style lang="less" scoped>
.tags {
  .ant-tag {
    margin-right: 0;
  }

  &-header {
    align-items: center;
    line-height: 28px;
    font-size: 14px;
    font-weight: 500;
    padding: 4px 8px;
    border-radius: 6px;
    background: #F1F5F9;
    margin-bottom: 10px;

    .ant-tag {
      color: #4F46E5;
      background: #EEF2FF;
    }
  }

  .title {
    flex: 1;
  }

  :deep(.ant-tree-treenode) {
    align-items: center;
    padding-bottom: 8px;
    .ant-tree-switcher-icon {
      font-size: 12px;
      vertical-align: middle;
    }
  }
  :deep(.ant-tree-checkbox) {
    margin-block: 0;
  }
  :deep(.ant-tree-treenode-checkbox-checked) {
    color: #4F46E5;
  }
  :deep(.ant-tree-node-content-wrapper) {
    padding: 0;
    &:hover, &.ant-tree-node-selected {
      background-color: transparent;
    }
  }
}
</style>
