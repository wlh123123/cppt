import Mock from 'mockjs'

export default [
  {
    url: '/api/tags',
    method: 'get',
    timeout: Mock.Random.integer(1e3, 3e3),
    response: ({query}) => {
      return Mock.mock({
        code: 200,
        message: 'success',
        data: [
          {
            title: '一级标签',
            id: 10000,
            children: [
              {
                title: '二级标签',
                id: 1000,
                children: [
                  { title: '三级标签01三级标签01三级标签01三级标签01', id: 1, total: 123 },
                  { title: '三级标签02', id: 2, total: 123 },
                  { title: '三级标签03', id: 3, total: 123 },
                  { title: '三级标签04', id: 4, total: 123 },
                ]
              },
              {
                title: '二级标签2',
                id: 1001,
                children: [
                  { title: '三级标签11', id: 11, total: 123 },
                  { title: '三级标签12', id: 12, total: 123 },
                  { title: '三级标签13', id: 13, total: 123 },
                  { title: '三级标签14', id: 14, total: 123 },
                ]
              }
            ]
          },

          {
            title: '一级标签02',
            id: 10001,
            children: [
              {
                title: '二级标签02',
                id: 1002,
              },
              {
                title: '二级标签03',
                id: 1003,
              },
            ]
          }
        ]
      })
    }
  }
]
