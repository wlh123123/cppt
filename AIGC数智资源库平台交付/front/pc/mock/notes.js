import Mock from 'mockjs'

export default [
  {
    url: '/api/notes',
    method: 'get',
    timeout: Mock.Random.integer(1e3, 3e3),
    response: ({query}) => {
      const total = 318 // 设定总数量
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
            title: '@csentence(10,200)',
            time: `@date('yyyy-MM-dd')`
          }],
        },
        query
      })
    }
  }
]
