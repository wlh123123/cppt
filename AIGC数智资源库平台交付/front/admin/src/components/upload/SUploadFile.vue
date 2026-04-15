<script setup>
import { useSortable } from '@vueuse/integrations/useSortable'
import { uploadChunk } from '@/store'
import http from '@/api/http'
import { getFileViewUrl } from '@/api/common'

const realUrl = (url) => {
  return http.defaults.baseURL + url
}

const model = defineModel()

const props = defineProps({
  type: String,
  multiple: Boolean,
  width: { type: String, default: '320px'},
})

// 文件列表
const files = computed(() => {
  const fileList = Array.isArray(model.value) ? model.value : (model.value ? [model.value] : [])
  return fileList?.map(e => {
    if (props.multiple) {
      return { name: e.name, url: realUrl(e.url), status: 'success' }
    } else {
      return { url: realUrl(e), status: 'success' }
    }
  })
})

// 预览文件
const previewFile = (url) => {
  getFileViewUrl(url).then(e => {
    window.open(e, 'kkview')
  })
}

// 上传状态
const uploading = ref(false)

// 上传文件
const upload = async (file) => {
  file = file[0] ?? file
  // console.log('File', file)
  const formData = {
    file: file.raw,
    params: { businessType: 'attachment' }
  }

  try {
    uploading.value = true
    const { attachmentId } = await uploadChunk(formData)
    uploading.value = false

    const url = `/attachment/file?id=${attachmentId}`

    if (props.multiple) {
      const modelData = Array.isArray(model.value) ? model.value : []
      model.value = [ ...modelData, { url,  name: file.name } ]
      return { status: 'success', response: { files: files.value } }
    } else {
      model.value = url
      return { status: 'success', response: { url } }
    }
  } catch (err) {
    return { status: 'fail', error: '上传失败' }
  }
}

// 修改文件名称
const edit = ref(null)
const save = () => {
  const { index, name } = edit.value
  name && (model.value[index].name = name)
  edit.value = null
}
// 删除文件
const remove = (index) => {
  model.value = model.value?.filter((_,i) => i != index)
}

// 拖拽排序
if (props.multiple) {
  const sortable = useTemplateRef('sortable')
  useSortable(sortable, model)
}
</script>

<template>
  <!-- 视频 -->
  <t-upload
    v-if="type == 'video'"
    :files="files"
    :multiple="multiple"
    :request-method="upload"
    :upload-pasted-files="false"
    accept="video/*"
    theme="custom"
    auto-upload>
    <video v-if="model" controls :style="{ width }">
      <source :src="realUrl(model)" />
    </video>
    <div>
      <t-space :size="6" align="center">
        <t-button :loading="uploading" theme="primary" size="small">{{ model ? '重新上传' : '上传视频'}}</t-button>
        <t-button v-if="model && !uploading" theme="danger" size="small" @click.stop="model = null">删除</t-button>
      </t-space>
    </div>
  </t-upload>
  <!-- 文件上传 -->
  <t-upload
    v-else-if="type == 'file'"
    :files="files"
    :multiple="multiple"
    :request-method="upload"
    :upload-pasted-files="false"
    :theme="multiple ? 'file' : 'file-input'"
    auto-upload>
    <t-button :loading="uploading" theme="primary" size="small">选择文件</t-button>
    <template v-if="multiple" #fileListDisplay>
      <div ref="sortable">
        <div v-for="(file, index) in model" :key="file.url" class="file-row">
          <div class="file-row-content">
            <!-- 编辑状态 -->
            <t-input v-if="edit?.index == index" v-model="edit.name" auto-width autofocus size="small" @enter="save()" @blur="edit = null" placeholder="修改文件名称">
              <template #suffix><ph-check-circle weight="fill" class="save-icon" @mousedown.prevent="save()" /></template>
            </t-input>
            <!-- 文本状态 -->
            <t-link v-else theme="default" hover="color" @click="previewFile(file.url)">
              <t-typography-paragraph ellipsis>{{ file.name }}</t-typography-paragraph>
            </t-link>
          </div>

          <t-link theme="default" hover="color" @click.stop="edit = { index, name: file.name }">
            <ph-pencil-simple-line />
          </t-link>
          <t-link theme="danger" hover="color" @click.stop="remove(index)">
            <ph-trash-simple />
          </t-link>
        </div>
      </div>
    </template>
  </t-upload>
  <!-- 图片 -->
  <t-upload
    v-else
    :files="files"
    :multiple="multiple"
    :request-method="upload"
    :upload-pasted-files="false"
    :show-image-file-name="false"
    :theme="multiple ? 'image-flow' : 'image'"
    @remove="model = null"
    accept="image/*"
    auto-upload
    :style="{ width }" />
</template>

<style lang="less" scoped>
.file-row {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 200px;
  max-width: 500px;
  height: 24px;
  margin-top: 8px;
  // line-height: normal;
  padding: 16px 8px;
  border-radius: 8px;

  &:hover {
    background-color: var(--td-gray-color-2);
  }

  &-content {
    flex: 1;
    display: inline-flex;
    // align-items: center;
    // width: 60px;
    // vertical-align: middle;
    margin-right: 16px;
  }
  a { display: inline-flex; }

  .save-icon {
    cursor: pointer;
    color: var(--td-success-color);
  }
}
:deep(.t-upload__card-content) {
  width: 100% !important;
  height: auto !important;
  min-width: 80px;
  img { display: block }
}
</style>
