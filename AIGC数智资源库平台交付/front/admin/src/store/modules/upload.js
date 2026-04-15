import { defineStore, storeToRefs } from 'pinia'
import { DialogPlugin, MessagePlugin } from 'tdesign-vue-next'
import { useFileTypeStore } from '@/store'
import { useUploadApi } from '@/api/repository'
const sleep = (time) => new Promise(resolve => setTimeout(resolve, time))

// 上传接口
const uploadApi = useUploadApi()

// @doggy: 切片是2M
const CHUNK_SIZE = 2 * 1024 * 1024
// 小文件2M
const MIN_SIZE = 2 * 1024 * 1024

// 是否允许的上传
const isNotAllowedUploadFile = async (name) => {
  const store = useFileTypeStore()
  await store.load()
  return !store.data.types.hasOwnProperty(name.split('.').pop().toLowerCase()) 
}

// 上传器
export const useUploadStore = defineStore('upload', () => {
  // 待上传
  const uploading = ref([])
  // 已上传
  const uploaded = ref([])
  // 是否正在上传
  const isUploading = ref(false)


  // 追加上传
  const appendFiles = async (files, params = {}) => {
    if (Array.isArray(files) || files instanceof FileList) {
      // 查找禁止的文件类型
      const allowed = []
      const notAllowed = []
      for (const file of files) {
        if (await isNotAllowedUploadFile(file.name)) {
          notAllowed.push(file)
        } else {
          allowed.push(file)
        }
      }

      // 如果存在禁止的文件就弹框提示
      if (notAllowed && notAllowed.length > 0) {
        if (allowed.length == 0) {
          const alert = DialogPlugin.alert({
            header: '文件不允许上传',
            body: () => h('div', notAllowed.map(e => h('div', e.name))),
            confirmBtn: {
              content: '知道了！',
              variant: 'base',
              theme: 'danger',
            },
            width: 400,
            onConfirm: () => alert?.destroy()
          })
        } else {
          const alert = DialogPlugin.confirm({
            header: '以下文件会被忽略',
            body: () => h('div', notAllowed.map(e => h('div', e.name))),
            confirmBtn: `确认上传其余文件`,
            width: 400,
            onConfirm: () => {
              // 逐条插入队列
              allowed.forEach(file => {
                uploading.value.push({ file, params })
              })
              alert?.destroy()
            },
            onClose: () => alert?.destroy()
          })
        }
        return false
      }

      // 逐条插入队列
      Array.from(files).forEach(file => {
        uploading.value.push({ file, params })
      })
    } else {
      appendFiles([files], params)
    }
  }

  // 失败的重试
  const retry = (index) => {
    uploading.value.push({ ...uploaded.value[index] })
    uploaded.value = uploaded.value.filter((_,aIndex) => aIndex != index)
  }

  // 关闭
  const close = () => {
    isUploading.value = false
  }
  // 关闭并清空
  const destroy = () => {
    close()
    uploading.value = []
    uploaded.value = []
  }

  // 上传任务队列
  const startUpload = async () => {
    if (uploading.value?.length == 0 || isUploading.value) {
      return false
    }

    // 开始上传
    isUploading.value = true

    // 拿第一个
    const item = uploading.value[0]
    item.uploaded = false

    // 上传1个文件
    try {
      await uploadChunk(item)
      item.uploaded = true
    } catch(e) {}

    uploaded.value = [...uploaded.value, item]
    uploading.value = uploading.value.slice(1)

    // 继续下一个
    await sleep(1e3)
    isUploading.value = false
    startUpload()
  }

  // 观察变化主动上传
  watch(uploading, (files) => {
    if (files.length > 0 && !isUploading.value) {
      startUpload()
    }
  }, { deep: true })

  // 返回对象
  return { uploading, uploaded, isUploading, appendFiles, retry, close, destroy }
// }, {
//   persist: {
//     paths: ['uploading', 'uploaded', 'isUploading']
//   }
})

/**
 * 断点续传
 * 
 * @param File file 文件
 * @return Promise
 */
export const uploadChunk = async (fileItem) => {
  const { file, params = {}} = fileItem
  const { name, size } = file
  const businessType = params?.businessType || 'resource'
  const formData = {
    fileName: name,
    fileSize: size,
    businessId: params?.libraryId,
    folderId: params?.folderId || null,
    businessType
  }

  // 判断文件是否允许上传
  if (await isNotAllowedUploadFile(name)) {
    return MessagePlugin.warning(`“${name}”属于不允许上传的文件类型`)
  }

  const checkResult = await uploadApi.check(formData)
  const { taskCode, uploadedChunks } = checkResult?.data || {}
  if (taskCode) {
    fileItem.chunkCode = taskCode
    fileItem.chunkIndex = 0//fileItem?.chunkIndex || uploadedChunks?.length || 0
    fileItem.chunkTotal = Math.ceil(size / CHUNK_SIZE)

    // 循环上传
    let chunkIndex = fileItem.chunkIndex
    while (chunkIndex < fileItem.chunkTotal) {
      // 切片数据
      const start = chunkIndex * CHUNK_SIZE
      const end = Math.min(start + CHUNK_SIZE, size)
      const fileData = file.slice(start, end)

      try {
        // 开始上传
        await uploadApi.chunk({...formData, chunkIndex, file: fileData }, (e) => {
          const uploadedSize = start + e.loaded
          fileItem.percent = Math.min(95, Math.round((uploadedSize * 100) / size))
        })
      } catch(err) {
        // 失败可能需要休眠
        await sleep(1e3)
        continue
      }

      fileItem.chunkIndex = chunkIndex++
    }

    try {
      const result = await uploadApi.merge({ taskCode, businessType })
      fileItem = result?.data || {}
      fileItem.percent = 100
      fileItem.success = true
    } catch(err) {
      fileItem.percent = 100
      fileItem.success = false
    }
  } else {
    fileItem.success = false
  }

  return fileItem
}

// /**
//  * 上传方法
//  * 
//  * @param File file 文件
//  * @return Promise
//  */
// const upload = (fileItem) => {
//   const { file, params = {}} = fileItem
//   const formData = new FormData()
//   formData.append('file', file)

//   // 附带所有参数
//   Object.keys(params).forEach(key => {
//     const value = params[key]
//     formData.append(key, typeof value === 'function' ? value() : value)
//   })

//   // 调用接口
//   return uploadApi.uploadSimple(formData, (e) => {
//     fileItem.percent = Math.round((e.loaded * 100) / e.total)
//   }).then(e => {
//     fileItem.success = true
//     return e
//   }).catch(e => {
//     fileItem.success = false
//   }).finally(() => {
//     fileItem.percent = 100
//   })
// }
