import axios from 'axios'
import fuzzy from '@/utils/fuzzy'
import router from '@/router'
import Logo from '@/assets/logo.svg'
import { useUserStore, useGlobalStore, useSystemStore } from '@/store'

// 授权登录
export const oauth = (immediate = false) => {
  useUserStore().logout()
  
  // 跳去授权登录网址
  const login = () => router.replace({
    name: 'authorize',
    params: { channel: useUserStore().channel || 1 },
    // params: { path: fuzzy.encrypt(window.location.href) }
    query: { redirect: encodeURIComponent(window.location.href) }
  })

  // 立即登录
  if (immediate) {
    return login()
  }

  // 登录提示框
  return new Promise((resolve, reject) => {
    useGlobalStore().modal.confirm({
      title: useSystemStore()?.data?.title || import.meta.env.VITE_APP_TITLE,
      content: '当前访问需要先登录账号',
      okText: '去登录',
      icon: () => h('img', { src: Logo, class: 'anticon', width: '22px' }),
      width: 350,
      onOk: () => {
        resolve()
        login()
      },
      onCancel: () => reject('未登录')
    })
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
  // console.log('repsonse', res)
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
  if (code !== 200) {
    return Promise.reject(message)
  } else {
    return res.data
  }
}, error => {
  // console.log('repsonse-error', error)
  if (error?.status == 401 && !error.config?.silent) {
    return oauth()
  } else if (error.response && error.response.status === 302) {
    return Promise.resolve({ code: 302, url: error.response.headers.location })
  } else {
    return Promise.reject(error)
  }
})

export function abortable(abc) {
  if (abc?.signal) {
    abc.abort()
  }
  return new AbortController()
}

export default service
