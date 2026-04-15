import http from './http'
import { useSystemStore } from '@/store'
/**
 * 获取文件类型
 */
export const getFileTypes = () => {
  return http.get(`/resource/file-types`)
}

/**
 * 获取资源预览地址，给kkFileView用
 * 
 * @parma int id 资源ID
 * @retrun Promise
 */
export const getResourcePreviewUrl = (id) => {
  const resourceIds = [id]
  return http.post('/resource/download/batch', { resourceIds })
    .then(e => e?.data?.urls[0]?.downloadUrl)
    .then(e => getFileViewUrl(e, false))
}

/**
 * 获取重定向地址
 * 
 * @param string file 请求网址
 * @return Promise 返回首层重定向地址
 */
export const getRedirect = (file) => {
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
    return getRedirect(url).then(e => getFileViewUrl(e, false))
  } else {
    const store = useSystemStore()
    if (store.data && store.data.viewer) {
      return store.data.viewer + encodeURIComponent(btoa(url))
    }
  }
}
