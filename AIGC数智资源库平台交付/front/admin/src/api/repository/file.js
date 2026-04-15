import http from '../http'

// ------- 文件操作（下载和预览） -------

// /**
//  * 下载资源文件
//  * 
//  * @param int id 资源ID
//  * @return Promise
//  */
// export function downloadResourceFile(id) {
//   // return http.get(`/resource/download/${id}`, { responseType: 'blob' })
//   return downloadResourcesFile([id]).then(e => {
//     const url = e?.data?.urls[0]?.downloadUrl
//     if (!url) throw undefined
//     return downloadFileOpen(url)
//   })
// }

// 下载网络文件
export function downloadFileOpen(url) {
  return http.get(url, { responseType: 'blob' })
}

/**
 * 下载资源文件（批量）
 * 
 * @param array resourceIds 资源ID列表
 * @return Promise
 */
// 批量下载资源文件
export function downloadResourcesFile(resourceIds) {
  return http.post('/resource/download/batch', { resourceIds }/*, { responseType: 'blob' }*/)
}

// /**
//  * 获取文件预览URL
//  * 
//  * @param int id 资源ID
//  * @reutrn Promise
//  */
// export function getResourcePreviewUrl(id) {
//   return http.get(`/resource/preview/url/${id}`)
// }

// /**
//  * 获取文本文件内容
//  * 
//  * @param int id 资源ID
//  * @reutrn Promise
//  */
// export function getResourceContent(id) {
//   return http.get(`/resource/content/${id}`)
// }

// /**
//  * 获取文件预览流URL（用于直接在浏览器中显示）
//  * 
//  * @param int id 资源ID
//  * @reutrn Promise
//  */
// // 
// export function getResourceStreamUrl(id) {
//   return http.get(`/resource/preview/${id}`)
// }
