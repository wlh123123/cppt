import http from './http'

/**
 * 获取资源预览地址
 * 
 * @parma int id 资源ID
 * @retrun Promise
 */
export const getResourceUrl = (id) => {
  const resourceIds = [id]
  return http.post('/resource/download/batch', { resourceIds })
    .then(e => e?.data?.urls[0]?.downloadUrl)
}
