import { downloadResourcesFile, downloadFileOpen } from '@/api/repository'
// downloadResourceFile, 
import { MessagePlugin } from 'tdesign-vue-next'

/**
 * 下载器
 * 
 * @todo 可能需要支持另存为的方式，当前使用模拟a点击下载
 */
export function useDownload() {

  // 开始下载
  const download = async(params) => {
    try {
      const response = await downloadResourcesFile(params)

      response.data?.urls?.forEach(async file => {
        try {
          const { downloadUrl, fileName, fileType } = file

          const response = await fetch(downloadUrl)
          const blob = await response.blob()
          const url = window.URL.createObjectURL(blob)

          // 模拟点击下载
          const link = document.createElement('a')
          link.href = url
          link.download = fileName
          document.body.appendChild(link)
          link.click()
          document.body.removeChild(link)

          // 清理 URL（重要！避免内存泄漏）
          window.URL.revokeObjectURL(url)
        } catch (err) {}
      })

      // const blob = new Blob([response.data])
      // const url = window.URL.createObjectURL(blob)

      // // 解析文件名
      // const fileName = getFileNameFromHeaders(response.headers)
      // if (!fileName) {
      //   MessagePlugin.warning({ content: '下载失败，请稍后再试' })
      // }

      // // 模拟点击下载
      // const link = document.createElement('a')
      // link.href = url
      // link.download = fileName
      // document.body.appendChild(link)
      // link.click()
      // document.body.removeChild(link)

      // // 下载完成后调用 revokeObjectURL() 释放内存
      // window.URL.revokeObjectURL(url)

      // return { success: true, fileName }
      return { success: true }
    } catch (error) {
      return { success: false, error }
    }
  }

  // // 获取文件名
  // const getFileNameFromHeaders = (headers) => {
  //   const contentDisposition = headers['content-disposition']
  //   if (contentDisposition) {
  //     const match = contentDisposition.match(/filename="(.+)"/)
  //     if (match && match[1]) {
  //       return decodeURIComponent(match[1])
  //     }
  //   }
  //   return null
  // }

  return { download }
}
