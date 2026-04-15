<script setup>
import { useUserStore } from '@/store'
import { getResourceUrl, getFileViewUrl } from '@/api/common'

// 资源ID
const resourceId = defineModel()

// 课程和目录的资源列表
const props = defineProps({
  course: Object,
  categoryId: [String, Number],
  resources: { type: Array, default: () => [] }
})

// 资源文件
const resourceFile = ref()
// 资源预览网址
const resourcePreviewUrl = ref()

// 侦听资源ID
watch(() => [resourceId.value, props.course], ([value, course]) => {
  if (value && course) {
  console.log('123', value, props)
    // 获取资源详情
    getResourceUrl(value).then(file => {
      resourceFile.value = file
      getFileViewUrl(file, false).then(url => {
        resourcePreviewUrl.value = url
      })
    })

    // 记录足迹
    useUserStore().track({
      courseId: props.course?.courseId,
      catalogId: props.categoryId,
      resourceId: resourceId.value,
      // homeworkId: homeworkId.value
    })
  }
}, { immediate: true })

// 登录用户信息
const { userInfo, checkUser } = useUserStore()
</script>

<template>
  <div v-if="resourceId" class="file-viewer">
    <!-- 当前素材列表 -->
    <div class="resources">
      <a-tabs v-if="resources?.length > 0" v-model:activeKey="resourceId">
        <a-tab-pane v-for="resource in resources" :key="resource.resourceId">
          <template #tab>
            <a-space :size="4">
              <a-typography-text style="max-width: 240px" :ellipsis="{ tooltip: resource.resourceName }" :content="resource.resourceName"></a-typography-text>
              <a-tag v-if="resource.isRequired" :bordered="false" color="blue">必学</a-tag>
              <a-tag v-else :bordered="false" color="default">选学</a-tag>
            </a-space>
          </template>
        </a-tab-pane>
        <template #moreIcon>
          <a-button v-if="course?.resourcePermission == 1" shape="circle" size="small">
            <template #icon><ph-caret-down class="anticon" /></template>
          </a-button>
        </template>
        <template #rightExtra>
          <a-tooltip v-if="course?.resourcePermission == 1" content="下载">
            <primary-button v-if="userInfo" type="primary" shape="circle" size="small" class="download-button" :href="resourceFile" target="download">
              <template #icon><ph-download-simple class="anticon" /></template>
            </primary-button>
            <primary-button v-else type="primary" shape="circle" size="small" @click="checkUser(null, true)">
              <template #icon><ph-download-simple class="anticon" /></template>
            </primary-button>
          </a-tooltip>
        </template>
      </a-tabs>
    </div>

    <!-- 文件预览 -->
    <div v-if="resourceFile" class="file-viewer-content">
      <fileview :url="resourcePreviewUrl" />
    </div>
  </div>
</template>

<style lang="less" scoped>
  .file-viewer {
    display: flex;
    flex-direction: column;
    &-content {
      flex: 1;
      width: 100%;
      aspect-ratio: 16/9;
    }
  }
  .resources {
    .ant-tag { margin: 0 }
    .download-button {
      margin-left: 2px;
    }
    :deep(.ant-tabs-nav) {
      margin: 0 0 16px;
    }
    :deep(.ant-tabs-nav:before) {
      display: none;
    }
    :deep(.ant-tabs-ink-bar) {
      display: none;
      top: 0;
      height: 100%;
      background-color: transparent;
      box-shadow: 0px 2px 4px -2px #1717170F;
      box-shadow: 0px 4px 8px -2px #1717171A;
    }
    :deep(.ant-tabs-nav .ant-tabs-nav-wrap::before) {
      display: none;
    }
    :deep(.ant-tabs-nav .ant-tabs-nav-wrap::after) {
      display: none;
    }
    :deep(.ant-tabs-nav-more) {
      cursor: pointer;
      padding: 8px;
    }
    :deep(.ant-tabs-tab) {
      margin: 8px 0;
      padding: 8px 12px;
      border-radius: 100px;
      font-weight: 500;
    }
    :deep(.ant-tabs-tab+.ant-tabs-tab) {
      margin-left: 12px;
    }
    :deep(.ant-tabs-tab:not(.ant-tabs-tab-active):hover) {
      color: inherit;
      background-color: var(--aigc-background-color);
    }
    :deep(.ant-tabs-tab-active) {
      box-shadow: 0px 2px 4px -2px #1717170F;
      box-shadow: 0px 4px 8px -2px #1717171A;
    }
    :deep(.ant-tabs-tab-active .ant-tabs-tab-btn) {
      color: var(--aigc-header-color);
    }
  }
</style>