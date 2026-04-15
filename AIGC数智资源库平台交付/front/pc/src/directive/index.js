import theme from '@/theme'
import http from '@/api/http'

// 网址组装
const gernerateFileUrl = (url) => http.defaults.baseURL + url

// // 使用 Design Token
// const { useToken } = da
// const token = theme.useToken()

export default {
  install(app, options) {
    app.config.globalProperties.$formatFile = gernerateFileUrl

    // 使用 Design Token
    app.config.globalProperties.$token = theme.token
  }
}
