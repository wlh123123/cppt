// 接口地址，正式的时候请填写使用完整地址
const site = 'https://resource.zhijiaoqiao.cn/api'

export default {
  key: 'mobile-channel',
  title: '数智微课',
  baseUrl: process.env.NODE_ENV === 'development' ? '/api' : site,
  site, // 资源文件（图片/视频）始终使用真实地址
}
