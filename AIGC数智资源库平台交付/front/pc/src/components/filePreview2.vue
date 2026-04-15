<script setup>
// import { downloadResourcesFile, downloadFileOpen } from '@/api/repository'
import { useFileTypeStore } from '@/store'
import { useMarkdown } from '@/composables'

import VueOfficeDocx from '@vue-office/docx'
// import VueOfficeExcel from '@vue-office/excel'
import VueOfficePdf from '@vue-office/pdf'
// import VueOfficePptx from '@vue-office/pptx'

// import { VideoPlayer } from "@videojs-player/vue"
// import 'video.js/dist/video-js.css'

/* 引入样式 */
import '@vue-office/docx/lib/index.css'
import '@vue-office/excel/lib/index.css'

// 组件属性
const props = defineProps({
  type: String, //文件类型
  source: [Object, String], //文件地址
})

// 最终可预览的地址
const file = ref()

// 文件类型：office、excel、text、image等
const type = ref()
const loading = ref(false)
const unSuport = ref(false)
const tooLarge = ref(false)
const store = useFileTypeStore()

if (typeof props.source !== 'string') {
  const { fileSize, resourceId } = props.source
  loading.value = true

  store.load().then(async ({ typesMap }) => {
    if (typesMap.hasOwnProperty(props.type)) {
      type.value = typesMap[props.type]
      
      if (fileSize > 20*1024*1024 && type.value != 'video') {
        tooLarge.value = true
      } else {
        await downloadResourcesFile([resourceId]).then(async e => {
          const fileUrl = e?.data?.urls[0]?.downloadUrl
          if (type.value == 'text') {
            await downloadFileOpen(fileUrl).then(e => {
              const reader = new FileReader()
              reader.onload = () => {
                file.value = useMarkdown(reader.result)
              }
              reader.readAsText(e.data)
            })
          } else {
            file.value = fileUrl
          }
        })
        loading.value = false
      }
    } else {
      unSuport.value = true
    }
  })
}

// 视频播放器
const playerOptions = computed(() => ({
  autoplay: 'muted',
  controls: true,
  responsive: true,
  fluid: true,
  sources: [{
    src: file.value
  }]
}))

// 释放
onUnmounted(() => {
  if (type.value == 'image') {
    window.URL.revokeObjectURL(file.value)
  }
})
</script>

<template>
  <div class="s-file-preview">
    <template v-if="file">
      <div v-if="type == 'text'" v-html="file" class="html markdown-body"></div>
      <div v-else-if="type == 'image'" class="image fill">
        <img :src="file" />
      </div>
      <div v-else-if="type == 'video'" class="video fill">
        <video-player :options="playerOptions" />
      </div>
      <vue-office-docx
        v-else-if="type == 'word'"
        :src="file"
        :options="{}"
        class="office" />
      <vue-office-excel
        v-else-if="type == 'excel'"
        :src="file"
        :options="{ minColLength: 0, minRowLength: 0 }"
        class="office excel" />
      <vue-office-pdf
        v-if="type == 'pdf'"
        :src="file"
        class="office" />
      <vue-office-pptx
        v-if="type == 'powerpoint'"
        :src="file"
        class="office ppt" />
    </template>
    <div v-else-if="tooLarge" class="too-large fill">
      {{props.type?.toUpperCase()}}文件过大，请下载后用电脑打开
    </div>
    <div v-else-if="unSuport" class="un-suport fill">
      文件类型{{props.type?.toUpperCase()}}不支持预览，你可以下载后用电脑打开
    </div>
    <div v-else class="unknow fill">
      <t-loading v-if="loading" size="small" text="正在载入" />
      <span v-else>
        文件类型{{props.type?.toUpperCase()}}不支持预览，你可以下载后用电脑打开
      </span>
    </div>
  </div>
</template>

<style lang="less" scoped>
@import 'github-markdown-css/github-markdown.css'; // Markdown主题
// @import 'highlight.js/styles/color-brewer.min.css'; // 代码高亮主题
@import 'highlight.js/styles/github.min.css'; // 代码高亮主题
@import 'katex/dist/katex.min.css'; // LaTeX样式

.s-file-preview {
  // flex: 1;
  height: 100%;
  max-width: 100%;
  // display: flex;
  // flex-direction: column;
  // align-items: center;

  .fill {
    flex: 1;
    display: flex;
    flex-direction: column;
    justify-content: center;
    align-items: center;
    min-height: 100%;
  }

  .html {
    max-width: 100%;
    word-break: break-all;
    overflow-x: hidden;
    padding: 12px 16px;
  }

  .image {
    img {
      max-width: 100%;
    }
  }

  .video {
    video {
      max-height: 100%;
      max-width: 100%;
    }
  }

  .too-large, .un-suport {}

  .vue-office-docx { overflow: initial; }
  :deep(.pptx-preview-wrapper) { background: white !important; }
}
</style>