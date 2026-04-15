import useStandardApi from '../standard'

/**
 * 作业分类
 * 
 * @return Object
 */
export default function useQuestionCategoryApi() {
  return useStandardApi(`/evaluate/questions/categories`, 'categoryIds')
}
