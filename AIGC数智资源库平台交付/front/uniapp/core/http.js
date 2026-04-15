import { Http } from '@anyup/uni-http'
import { useUserStore } from '@/store/user'
import config from './config'

const http = new Http()
// 设置基础请求路径
http.setBaseURL(config.baseUrl)
// 设置公共请求头
http.setHeader({ 'Content-Type': 'application/json;charset=UTF-8' })

// 配置请求拦截器
http.interceptors.request.use(
  request => {
    // 设置请求header
    request.header['Access-Token'] = useUserStore().token
    return request
  },
  error => Promise.resolve(error)
)

// 配置响应拦截器
http.interceptors.response.use(
  response => {
    // 统一处理响应数据
    if (response.data.code !== 200) {
      return Promise.reject('请求出错')
    }
    return Promise.resolve(response)
  },
  error => {
    if (error.statusCode == 401 && !error.request.silent) {
      uni.showModal({
        title: '登录',
        content: '你还未登录，请先登录',
        confirmText: '去登录',
        success: (res) => {
          if (res.confirm) {
            uni.navigateTo({ url: '/pages/user/login' })
          }
        }
      })
    }
    return Promise.reject(error)
  },
  complete => {
    if (complete.request.loading) {
      // 如果配置了loading，关闭
    }
  }
)

export default http
