import useStandardApi from '../standard'

/**
 * 作业分类
 * 
 * @return Object
 */
export default function useHomeworkCategoryApi() {
  return useStandardApi(`/evaluate/homeworks/categories`, 'categoryIds')
}
