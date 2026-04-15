import axios from 'axios'
import router from '@/router'
import { useUserStore } from '@/store'
import { useConfrimDialog } from '@/composables'
import { MessagePlugin } from 'tdesign-vue-next'

// 跳转授权登录
export const oauth = () => {
  router.replace({
    name: 'authorize',
    params: { channel: useUserStore().channel || 1 },
    query: { redirect: encodeURIComponent(window.location.href) }
  })
}

// 创建实例
const service = axios.create({
  // 请求配置URL公共部分
  baseURL: import.meta.env.VITE_APP_BASE_API,
  // 请求超时时间60秒, 如果上传大文件需要更长
  timeout: 60 * 1000,
  // 禁用Cookie
  // withCredentials: false,
  // 默认请求头
  headers: {
    'Content-Type': 'application/json;charset=utf-8',
  },
  paramsSerializer: {
    indexes: null // 重要：禁用索引格式
  }
})

// 请求拦截器
service.interceptors.request.use(config => {
  const token = useUserStore().token
  if (token) {
    config.headers['Access-Token'] = token
  }

  return config
})

// 响应拦截器
service.interceptors.response.use(res => {
  // 获取重定向地址
  if (res.config?.location && res.request?.responseURL) {
    return res.request?.responseURL
  }

  // 服务端没有返回200
  // const { code = 200, message = '系统未知错误，请反馈给管理员' } = res?.data
  // 未设置状态码则默认成功状态
  const code = res.data.code || 200
  // 获取错误信息
  const message = res.data.message || '系统未知错误，请反馈给管理员'
  
  // 二进制数据则直接返回
  if (res.request.responseType === 'blob' || res.request.responseType === 'arraybuffer') {
    return res
  }
  
  if (code === 401) {
    // 这里应该不会进入，在error里面处理
    // useConfrimDialog({
    //   header: '登录过期',
    //   body: '当前会话已过期，请重新登录',
    //   width: 300,
    //   oauth
    // })
    return Promise.reject('无效的会话，或者会话已过期，请重新登录。')
  } else if (code === 5000) {
    MessagePlugin.error({ content: message })
    return Promise.reject(message)
  } else if (code === 601) {
    MessagePlugin.warning({ content: message })
    return Promise.reject('error')
  } else if (code !== 200) {
    MessagePlugin.info({ content: message })
    return Promise.reject('error')
  } else {
    return res.data
  }
}, error => {
  if (error?.status == 401) {
    useConfrimDialog({
      name: 'unAuthorized',
      header: '登录过期',
      body: '当前会话已过期，请重新登录',
      width: 300,
      onConfirm() {
        oauth()
      }
    })
  }
  return Promise.reject(error)
})

export default service
