import http from '../http'

/**
 * 断点续传
 */
export const useUploadApi = () => {
  const url = '/common/upload/task'
  const headers = {
    'Content-Type': 'multipart/form-data'
  }

  // 检查已上传的分片
  const check = (data) => {
    return http.post(`${url}/check`, data)
  }

  // 分片上传
  const chunk = (data, onUploadProgress = null) => {
    return http.post(`${url}/chunk`, data, { headers, timeout: 3e5/*300秒*/, onUploadProgress })
  }

  // 上传成功
  const merge = (data) => {
    return http.post(`${url}/merge`, data)
  }

  // 查询上传状态
  const status = (code) => {
    return http.get(`${url}/status/${code}`)
  }

  /**
   * 上传文件
   * 
   * @param FormData formData
   * @return Promise
   */
  const uploadSimple = (formData, onUploadProgress = null) => {
    return http.post('/resource/upload', formData, { headers, timeout: 1e5/*100秒*/, onUploadProgress })
  }

  /**
   * 上传图片
   * 
   * @param FormData formData
   * @return Promise
   */
  const uploadImage = (file, onUploadProgress) => {
    const formData = new FormData()
    formData.append('file', file)
    return http.post(`/common/upload/course/cover`, formData, { headers, timeout: 1e5/*100秒*/, onUploadProgress })
      .then(e => e.data?.url)
  }

  return { check, chunk, merge, status, uploadImage, uploadSimple }
}
