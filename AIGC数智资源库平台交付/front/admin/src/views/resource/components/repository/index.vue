<script setup>
import { PhPencilSimpleLine, PhTrashSimple } from '@phosphor-icons/vue'
import { storeToRefs } from 'pinia'
import { useSettingStore } from '@/store'
import useRepository from './index'

const emit = defineEmits(['change'])
// 当前资源库对象
const model = defineModel()
// 当前资源库对应TAB值
const tabId = ref()

// 使用组件功能接口
const api = useRepository(action => {
  loadData(action == 'remove')
})

// 加载资源库列表
const list = ref([])
const loadData = (first = true) => {
  api.load(true).then(e => {
    list.value = e

    if (e?.length > 0 && (first || !model.value)) {
      model.value = e[0]
      tabId.value = e[0].id
    }
  })
}

// 进入刷新数据
onMounted(() => {
  loadData()
})

// 切换资源库
const onChange = (id) => {
  model.value = list.value.find(e => id == e.id)
  emit('change')
}

// 操作菜单
const options = [
  { content: '编辑', value: 'edit', prefixIcon: () => h(PhPencilSimpleLine) },
  { content: '删除', value: 'remove', prefixIcon: () => h(PhTrashSimple) }
]

// 不是用公共头<SPageHeader>，特殊处理！代码参照SPageHeader的写法
const { sider } = storeToRefs(useSettingStore())
</script>

<template>
  <t-tabs
    v-model="tabId"
    scroll-position="auto"
    @change="onChange"
    :class="{'hide-sider': !sider}"
  >
    <t-tab-panel disabled>
      <template #label>
        <t-button v-if="$hasRole('admin')" size2="medium" variant="text" shape="circle" theme="primary" size="small" @click="api.add()">
        <t-tooltip content="添加素材库">
          <ph-plus-circle weight="bold" style="font-size: 1.65em;" />
        </t-tooltip>
        </t-button>
    </template>
    </t-tab-panel>
    <t-tab-panel
      v-for="item in list"
      :key="item.id"
      :value="item.id">
      <template #label>
        <t-space :size="4">
          <span>{{ item.name }}</span>
          <t-dropdown v-if="$hasRole('admin')" :options="options" :min-column-width="120" :max-column-width="200" trigger="click" @click="e => api[e.value](item)">
            <s-button v-if="tabId == item.id" icon="ph-dots-three-vertical" size="small" />
          </t-dropdown>
        </t-space>
      </template>
    </t-tab-panel>
  </t-tabs>
</template>

<style lang="less" scoped>
.t-tabs :deep {
  &(.t-tabs__nav-container) {
    padding-left: var(--td-comp-paddingLR-m);
  }
  
  &(.t-tabs__operations--right) {
    display: flex;
    align-items: center;
    margin-right: var(--td-comp-margin-s);
    height: var(--td-comp-size-xxl);
    line-height: var(--td-comp-size-xxl);
  }
  &(.t-tabs__nav-wrap .t-tabs__bar+.t-tabs__nav-item) {
    cursor: auto !important;
  }
  &(.t-tabs__nav-wrap .t-tabs__bar+.t-tabs__nav-item .t-tabs__nav-item-wrapper) {
    cursor: auto !important;
    padding: 0;
  }
}
.t-tabs.hide-sider {
  :deep(.t-tabs__nav-container) {
    padding-left: var(--td-size-12);
  }
}
</style>
