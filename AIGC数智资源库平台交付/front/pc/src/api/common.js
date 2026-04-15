import http from './http'
import { useSystemStore } from '@/store'

/**
 * 获取资源预览地址，给kkFileView用
 * 
 * @parma int id 资源ID
 * @retrun Promise
 */
export const getResourceUrl = (id) => {
  const resourceIds = [id]
  return http.post('/resource/download/batch', { resourceIds })
    .then(e => e?.data?.urls[0]?.downloadUrl)
}

/**
 * 获取资源预览地址，给kkFileView用
 * 
 * @parma int id 资源ID
 * @retrun Promise
 */
export const getResourcePreviewUrl = (id) => {
  return getResourceUrl(id).then(e => getFileViewUrl(e, false))
}

/**
 * 获取重定向地址
 * 
 * @param string file 请求网址
 * @return Promise 返回首层重定向地址
 */
const getRedirectUrl = (file) => {
  // return http.get(file.replace('/file?id=', '/url/')).then(e => e?.data?.url)
  return http.get(file, { location: true })
}

/**
 * 获取kkFileView地址
 * 
 * @param string url 请求网址
 * @param boolean redirect 是否需要获取重定向地址
 * @return Promise 返回首层重定向地址
 */
export const getFileViewUrl = (url, redirect = true) => {
  if (redirect) {
    return getRedirectUrl(url).then(e => {
      return getFileViewUrl(e, false)
    })
  } else {
    const store = useSystemStore()
    if (store.data && store.data.viewer) {
      return Promise.resolve(store.data.viewer + encodeURIComponent(btoa(url)))
    }
  }
}

/**
 * 下载资源
 */
export const download = (id, name) => {
  return getResourceUrl(id).then(async e => {
    const response = await fetch(e)
    const blob = await response.blob()
    const url = window.URL.createObjectURL(blob)

    // 模拟点击下载
    const link = document.createElement('a')
    link.href = url
    link.download = name
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)

    // 清理 URL（重要！避免内存泄漏）
    setTimeout(() => {
      window.URL.revokeObjectURL(url)
    }, 100)
  })
}
