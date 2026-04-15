import {
  useFileDialog as createFileDialog,
  useDropZone as createDropZone
} from '@vueuse/core'

// 主动上传
export const useFileDialog = (option = {}) => {
  const { open, reset, onChange } = createFileDialog(option)

  // 文件选择
  option?.onDrop && onChange(async (files) => {
    if (files && files.length > 0) {
      await option.onDrop(files)
    }
    reset()
  })

  return { open }
}

// 拖放上传
export const useDropZone = (refName, option = {}) => {
  const dropZone = useTemplateRef(refName)
  // console.log(dropZone)
  return createDropZone(dropZone, Object.assign({
    // onDrop,
    // dataTypes: ['image/jpeg'],
    multiple: true,
    preventDefaultForUnhandled: false,
  }, option))
}
