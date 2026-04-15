<script setup>
const emit = defineEmits(['home', 'path'])

const props = defineProps({
  // 当前资源库
  repository: Object,
  // 是否显示全部
  showHome: Boolean,
  homeTitle: {
    type: String,
    default: '全部文件'
  },
  pathKey: {
    type: String,
    default: 'name'
  },
})

// 目录路径
const pathes = ref([])
// 进入目录
const openPath = (path) => {
  pathes.value.push(path)
}

// 点击全部
const setHome = (refresh = true) => {
  pathes.value = []
  refresh && emit('home')
}

// 点击资源库
const setRepository = () => {
  pathes.value = []
  emit('home', props.repository)
}

// 点击路径
const setPath = (path, index) => {
  pathes.value.splice(index+1)
  emit('path', path)
}

defineExpose({
  setHome,
  openPath,
})
</script>

<template>
  <t-breadcrumb max-item-width="80" separator="/" ellipsis>
    <template #default>
      <template v-if="showHome">
        <t-breadcrumb-item @click="setHome">{{ homeTitle }}</t-breadcrumb-item>
        <t-breadcrumb-item v-if="repository" @click="setRepository">{{ repository.name }}</t-breadcrumb-item>
      </template>
      <t-breadcrumb-item v-else-if="pathes.length > 0" @click="setHome">{{ homeTitle }}</t-breadcrumb-item>
      
      <t-breadcrumb-item
        v-for="(path, index) in pathes"
        :key="index"
        @click="setPath(path, index)"
      >
        {{ path[pathKey] }}
      </t-breadcrumb-item>
    </template>
  </t-breadcrumb>
</template>

<style lang="less" scoped>
.t-breadcrumb {
  padding: var(--td-comp-paddingTB-s) 0;
  // margin-bottom: var(--td-comp-margin-s);
  &:empty {
    display: none;
  }
}
</style>
