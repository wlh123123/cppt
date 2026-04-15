import http from './http'

/**
 * 标准接口，增删改查
 * 
 * @param string url 接口地址
 * @param string batchKey 批量操作的字段名
 * @return Object
 */
export default function useStandardApi(url, batchKey) {
  url = toValue(url)

  /**
   * 查询列表
   * 
   * @param mixed params 条件参数
   * @return Promise
   */
  const getList = (params) => {
    return http.get(url, { params })
  }

  /**
   * 查询详情
   * 
   * @param int id
   * @param mixed params 条件参数
   * @return Promise
   */
  const find = (id, params) => {
    return http.get(`${url}/${id}`, { params })
  }

  /**
   * 添加
   * 
   * @param object data
   * @return Promise
   */
  const create = (data) =>  {
    return http.post(url, toValue(data))
  }

  /**
   * 更新
   * 
   * @param int id 如果不传请求url不会组成成${url}/${id}
   * @param object data
   * @return Promise
   */
  const update = (id, data) => {
    // 判断是否根据ID修改，设置类的不需要传id
    const _url = id ? `${url}/${id}` : url
    return http.put(_url, toValue(data))
  }

  /**
   * 删除
   * 
   * @param int|array id
   * @return Promise
   */
  const remove = (id) => {
    const data = { [batchKey]: Array.isArray(id) ? id : [id] }
    return http.delete(url, { data })
  }

  // 返回五大函数
  return { getList, find, create, update, remove }
}
