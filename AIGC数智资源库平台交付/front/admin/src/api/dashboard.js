import http from './http'

/**
 * 控制台
 */
export default function useDashboardApi() {
  /**
   * 资源库概览
   * 
   * @return Promise
   */
  const getOverview = () => {
    return http.get('/resource/library/overview')
  }

  /**
   * 获取容量情况
   * 
   * @return Promise
   */
  const getCapacity = () => {
    return http.get('/storage/capacity')
  }

  /**
   * 热门标签
   * @param int limit 条数
   */
  const getLabels = (limit = 15) => {
    const params = { limit }
    return http.get('/resource/tag/popular', { params })
  }

  /**
   * 获取最近操作
   * 
   * @param mixed params 过滤参数
   * @return Promise
   */
  const getRecents = (params) => {
    return http.get('/activity/recent', { params })
  }

  return { getOverview, getCapacity, getLabels, getRecents }
}
