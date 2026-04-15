import Mock from 'mockjs'

export default [
  {
    url: '/api/resourse',
    method: 'get',
    timeout: Mock.Random.integer(1e3, 3e3),
    response: ({query}) => {
      const total = 853 // 设定总数量
      const page = parseInt(query.page || 1) //当前页码
      const size = parseInt(query.size || 15) //每页数量
      
      return Mock.mock({
        code: 200,
        message: 'success',
        data: {
          // 分页数据
          page, total, size,
          // 数据列表
          'list|15': [{
            'id|+1': (page - 1) * size + 1,
            title: '@ctitle(6,50)',
            'tags|1-3': ['@pick(["基础内容", "双专业", "办公软件", "其他"])'],
            time: `@date()`,
            size: '@float(0.1, 100, 2,2) @pick(["GB","MB","KB","B"])',
            quotes: '@integer(0, 1e3)',
            download: '@integer(0, 1e4)'
          }],
        },
        query
      })
    }
  }
]
