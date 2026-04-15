<script setup>
import { getCourseToc, getCourseTocResource, getCourseTocHomework } from '@/api/course'

const resourceId = defineModel()
const categoryId = defineModel('categoryId')
const resourceList = defineModel('resources')

// 组件属性
const props = defineProps({
  courseId: [ String, Number ]
})

// 课程目录原始数据
const data = {}
// 组织好的目录
const toc = ref([])

// 侦听目录变化
watch(categoryId, async (cateId) => {
  if (!data.tree) {
    await getCourseToc(props.courseId).then(e => {
      console.log(e)
      Object.assign(data, e)
      // 课程详情点击【去学习】没有传任何节点的时候
      if (!categoryId.value) {
        categoryId.value = data?.tree[0]?.id ?? null
      }
    })
  }

  if (cateId && data.tree) {
    // 重置目录选择框
    toc.value = []
    // 生成选择框列表
    generateTocLevels(cateId)
  }
}, { immediate: true })

// 生成目录选择框
const generateTocLevels = (cateId) => {

  // 生成开头目录
  generatePreToc(cateId)
  // 生成末尾目录
  generateSuffixToc(cateId)
}

const generateSuffixToc = (cateId) => {
  if (cateId && data.map.hasOwnProperty(cateId)) {
    // 当前分类的资源列表
    if (!resourceList.value) {
      resourceList.value = data.map[cateId]?.resources || null
    }

    // 获取下级目录
    const options = data?.list?.filter(e => e.parentId == cateId)

    if (options?.length > 0) {
      // 是否找到资源所在目录需要停止了
      const found = resourceList.value?.find(e => e.resourceId == resourceId.value)

      if (found) {
        // 添加到目录末尾
        toc.value.push({ options, value: null })
      } else {
        // const find = (children) => {
        //   for (var child in children) {

        //   }
        // }
        // if (!resourceList.value) {
        //   resourceList.value = data.map[cateId]?.resources || null
        // }
        // const result = findSuffixToc(options)
      }
    }
  }
}

const findSuffixToc = (options, arr) => {
  for (var option in options) {

  }
}

// 循环生成目录
const generatePreToc = (cateId) => {
  if (cateId && data.map.hasOwnProperty(cateId)) {
    const { parentId, resources } = data.map[cateId]

    // 相同父ID的成为一组
    const options = data?.list?.filter(e => e.parentId == parentId)

    if (options?.length > 0) {
      // 添加到数组开头以保证层次数据是从顶到底的
      toc.value.unshift({ options, value: cateId })

      // 继续生成父层的组
      if (parentId > 0) {
        generatePreToc(parentId)
      }
    }
  }
}

// // 深度查询资源
// const getResourceNode = (tree) => {
//   for (const node in tree) {
//     if (node?.resources?.length > 0) {
//       return node
//     } else if (node?.children?.length > 0) {
//       return getResourceNode(node.children)
//     } else {
//       return false
//     }
//   }
// }

// // 生成整体层次目录
// const generateTocLevels2 = (categoryId) => {
//   // 循环生成层次
//   generateTocLevel(categoryId)

//   // 再把当前目录的下层并插到末尾
//   const lastLevel = data?.list?.filter(e => e.parentId == categoryId)
//   if (lastLevel?.length > 0) {
//     toc.value.push({ data: lastLevel })
//   }
// }
</script>

<template>
  <a-space :size="5" align="center" class="course-top-line">
    <span>课件{{ categoryId }}</span>
    <a-select
      v-for="(item,index) in toc"
      :value="item.value"
      :options="item.options"
      :field-names="{ label: 'name', value: 'id' }"
      @change="e => categoryId = e"
      :placeholder="`选择目录`"
      :dropdown-match-select-width="false"
      >
    </a-select>
    <template #split>
      <a-typography-text disabled><small>/</small></a-typography-text>
    </template>
  </a-space>
</template>

<style lang="less" scoped>
.course-top-line {
  .ant-select {
    min-width: 80px;
  }
  :deep(.ant-select-selector) {
    border-radius: 20px;
  }
}
</style>

