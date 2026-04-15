<script setup>
import fuzzy from '@/utils/fuzzy'
import { useRouteParams } from '@vueuse/router'
import { getPage } from '@/api/page'
import { getFileViewUrl } from '@/api/common'

const page = ref()

// 文件分类
const fileTypes = ['专业介绍', '专业调研报告', '人才培养方案', '课程标准']
// 分类文件列表
const items = ref([])

// 解析网址参数file
const filename = ref()
// 请求参数
const fileId = useRouteParams('file')

// 侦听数据回调
watch(page, (value) => {
  if (fileId.value) {
    filename.value = fuzzy.decrypt(fileId.value)
  } else if (items.value?.length > 0) {
    filename.value = items.value[0]?.files[0]
  }
})

// 预览地址
const previewUrl = ref()
// 默认打开所有菜单
const activeKey = computed(() => items.value.map(e => e.key))
// 侦听文件名变化
watch(filename, (value) => {
  if (value?.url) {
    getFileViewUrl(value.url).then(e => {
      e && (previewUrl.value = e)
    })
  }
})

// 获取专业园地数据
getPage('majorgroup').then(e => {
  page.value = e

  fileTypes.forEach((name, index) => {
    const key = `files${index+1}`
    const children = []
    if (e.hasOwnProperty(key) && Array.isArray(e[key]) && e[key].length > 0) {
      const files = e[key].map(file => ({ ...file, key: fuzzy.encrypt(file) }))
      items.value.push({ key, name, files  })
    }
  })
})
</script>

<template>
  <div v-if="page" class="page-major">
    <div v-if="page.banner" class="page-major-banner">
      <img :src="$formatFile(page.banner)" />
    </div>

    <page-content width="20%" id="content" tight>
    <!-- <div class="page-major-content"> -->
      <template #sider>
        <div class="file-list">
          <h4 class="file-list-header">
            <ph-certificate weight="bold" />
            <span>专业群园地</span>
          </h4>

          <a-collapse v-model:activeKey="activeKey" collapsible="icon" ghost>
            <a-collapse-panel v-for="item in items" :key="item.key" :header="item.name">
              <router-link
                v-for="file in item.files"
                :to="{name: 'Major', params:{ file: file.key }, hash: '#content'}"
                :class="{ 'router-link-active': filename?.key == file.key }"
                class="file-list-item"
              >
                <a-typography-text :ellipsis="{tooltip: file.name}" :content="file.name"></a-typography-text>
              </router-link>
            </a-collapse-panel>
            <!--去掉箭头-->
            <template #expandIcon></template>
          </a-collapse>
        </div>
      </template>

      <!-- 文件预览 -->
      <fileview v-if="previewUrl" :url="previewUrl" />
    </page-content>
  </div>
</template>

<style lang="less" scoped>
.page-major {
  flex: 1;
  padding: 0 24px 24px;
  display: flex;
  flex-direction: column;
  gap: 16px;

  &-banner {
    img {
      display: block;
      width: 100%;
      border-radius: 20px;
    }
  }

  .file-list {
    display: flex;
    flex-direction: column;
    gap: 20px;

    :deep(.ant-collapse-header-text) {
      font-weight: 500;
    }
    :deep(.ant-collapse-expand-icon) {
      display: none !important;
    }
    :deep(.ant-collapse-content-box) {
      padding: 12px 0 !important;
    }

    &-header {
      display: flex;
      align-items: center;
      gap: 8px;
      padding-bottom: 12px;
      border-bottom: 1px solid var(--aigc-border-color);

      svg { color: var(--aigc-primary-color); font-size: 1.2em }
    }

    // 左边文件菜单
    &-item {
      width: 100%;
      display: flex;
      align-items: center;
      border-radius: 8px;
      padding: 6px 10px;
      margin: 8px 0;
      &:hover {
        background: var(--aigc-background-color);
      }
      &.router-link-active {
        font-weight: 500;
        background: var(--aigc-background-primary-color);
      }
    }
  }
}
</style>
