import Mock from 'mockjs'
// import { tagColors } from 'colors'

export default [
  {
    url: '/api/course',
    method: 'get',
    timeout: Mock.Random.integer(1e3, 3e3),
    response: ({query}) => {
      const total = 269 // 设定总数量
      const page = parseInt(query.page || 1) //当前页码
      const size = parseInt(query.size || 20) //每页数量
      
      return Mock.mock({
        code: 200,
        message: 'success',
        data: {
          // 分页数据
          page, total, size,
          // 数据列表
          'list|20': [{
            'id|+1': (page - 1) * size + 1,
            title: '@ctitle(6,20)',
            cover: () => Mock.Random.image('326x188', Mock.Random.pick(['#6366F1','#F43F5E','#F59E0B','#22C55E','#A855F7'])),
            category: {
              'title|1': ['语文', '数学', '英语', '计算机基础', 'Python基础课']
            },
            author: {
              name: '@cname()'
            },
            state: {
              'title|1': ['', '进行中', '已结束', '已修完'],
              'value|1': [0, 1, 2, 3]
            },
            time: `@date()`,
            view: '@integer(0, 1e4)',
            class_hour: '@natural(2, 8)',
            credit_hour: '@natural(2, 8)',
          }],
        },
        query
      })
    }
  }
]
