import Mock from 'mockjs'

export default [
  {
    url: '/api/catalog',
    method: 'get',
    timeout: Mock.Random.integer(1e3, 3e3),
    response: ({query}) => {
      return Mock.mock({
        code: 200,
        message: 'success',
        data: [
          {
            title: '编目名称',
            id: 10000,
            attrs: [
              {
                title: '学科',
                id: 1000,
                options: [
                  { title: '机械工程大类机械工程大类机械工程大类', id: 1, total: 123 },
                  { title: '机械工程大类', id: 2, total: 123 },
                  { title: '机械工程大类', id: 3, total: 123 },
                  { title: '机械工程大类', id: 4, total: 123 },
                  { title: '机械工程大类', id: 5, total: 123 },
                  { title: '机械工程大类', id: 6, total: 123 },
                ]
              },
              {
                title: '资源类型',
                id: 1001,
                options: [
                  { title: '机械工程大类', id: 7, total: 123 },
                  { title: '机械工程大类', id: 8 },
                  { title: '机械工程大类', id: 9, total: 123 },
                  { title: '机械工程大类', id: 10, total: 123 },
                  { title: '机械工程大类', id: 20, total: 123 },
                  { title: '机械工程大类', id: 21, total: 0 },
                ]
              }
            ]
          },


          {
            title: '编目名称',
            id: 10001,
            attrs: [
              {
                title: '学科',
                id: 1002,
                options: [
                  { title: '机械工程大类', id: 11, total: 123 },
                  { title: '机械工程大类', id: 12, total: 123 },
                  { title: '机械工程大类', id: 13, total: 123 },
                  { title: '机械工程大类', id: 14, total: 123 },
                  { title: '机械工程大类', id: 15, total: 123 },
                  { title: '机械工程大类', id: 16, total: 123 },
                ]
              },
            ]
          }
        ]
      })
    }
  }
]
