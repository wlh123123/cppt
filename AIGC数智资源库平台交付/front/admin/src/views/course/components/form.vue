<script setup>
import { storeToRefs } from 'pinia'
import { useConfrimDialog } from '@/composables'
import { useCourseCategoryStore, useLessonCategoryStore } from '@/store'
import { useUploadApi } from '@/api/repository'
import { uploadChunk } from '@/store'
import SCategoryTree from '@/components/category/SCategoryTree.vue'

// 频道：课程/微课
import { getChannel } from '../channel'
const channel = getChannel()

const model = defineModel({ type: Object })

// 起止时间
const dateRange = ref([model.value?.startDate, model.value?.endDate])
watch(dateRange, () => {
  model.value.startDate = dateRange.value[0]
  model.value.endDate = dateRange.value[1]
})

// 表单验证规则
const rules = computed(() => ({
  courseCategoryId: model.value?.courseId ? [] : [
    { required: true, message: `请选择${channel.title}分类` }
  ],
  courseName: [{ required: true, message: `请填写${channel.title}名称` }],
  startDate: [{ required: true, message: '请设置起止时间' }],
  // courseCover: [{ required: true, message: `请上传${channel.title}封面` }],
  creditSetting: [{ required: true, message: '请填写学分' }],
  creditHoursSetting: [{ required: true, message: '请填写学时' }],
  publicSetting: [{
    validator: () => Boolean(model.value?.publicSetting != 1 || model.value?.publicSettingIds?.length > 0),
    message: '请至少设置1个公开范围'
  }],
}))

// 创建时需要加载课程分类
const categories = ref()

onMounted(() => {
  if (!model.value?.courseId) {
    const defaultData = {
      creditSetting: 0,//学分
      creditHoursSetting: 0,//学时
      publicSetting: '2',//全网公开
      publicSettingIds: [], //公开范围
      resourcePermission: '0',//可查看和下载
      allowViewAfterEnd: '1',//结束后允许查看
    }
    // 自动选择分类
    const { categoryId } = useRoute().query
    if (categoryId) {
      defaultData.courseCategoryId = parseInt(categoryId)
    }
    // 赋值
    model.value = { ...defaultData }


    const store = channel?.type == 1 ? useLessonCategoryStore() : useCourseCategoryStore()
    store.load().then(e => {
      categories.value = e

      // 查找分类名称
      if (categoryId) {
        const category = store?.list?.find(cate => cate.id == categoryId)
        if (category) {
          model.value = { ...defaultData, courseCategory: category.name }
        } else {
          delete model.value?.courseCategoryId
        }
      }
    })
  }
})


/**
 * 编辑标签，支持批量
 * 
 * @param object|array row
 * @return Promise
 */
// const publicSettings = ref([])
const setPublicSetting = () => {
  useConfrimDialog({
    header: '选择公开范围',
    form: SCategoryTree,
    formOptions: {
      type: 'student',
      modelValue: model.value?.publicSettingIds?.map(e => e.id),
      checkable: true,
      expandAll: true
    },
    // width: 500,
    onConfirm: (data) => {
      model.value.publicSettingIds = data
    }
  })
}

// 暴露表单方法，外部调用
const form = useTemplateRef('form')
defineExpose({
  validate: () => form.value?.validate(),
})
</script>

<template>
  <t-form ref="form" :data="model" :rules="rules" :label-width="150" label-align="left" required-mark-position="right">
    <h4>{{channel.title}}信息</h4>
    <t-form-item v-if="!model?.courseId" :label="`${channel.title}分类`" name="courseCategoryId">
      <t-cascader
        v-model="model.courseCategoryId"
        :options="categories"
        :keys="{ label: 'name', value: 'id', children: 'child' }"
        :placeholder="`${channel.title}分类`"
        check-strictly
        clearable
        @change="(_,{node}) => model.courseCategory = node?.label" />
    </t-form-item>
    <t-form-item :label="`${channel.title}名称`" name="courseName">
      <t-input v-model="model.courseName" :maxcharacter="200" placeholder="请输入" />
    </t-form-item>
    <t-form-item label="起止时间" name="startDate">
      <t-date-range-picker v-model="dateRange" />
    </t-form-item>

    <t-form-item :label="`${channel.title}封面`" name="courseCover">
      <s-upload-file v-model="model.courseCover" :placeholder="`上传${channel.title}封面`" tips="标准尺寸是480*270" />
    </t-form-item>
    <t-form-item label="宣传视频">
      <s-upload-file v-model="model.promoVideo" type="video" title="上传宣传视频" :tips="`宣传视频优先级高于${channel.title}封面，视频规格16:9`" />
    </t-form-item>
    <t-form-item label="学分设置" name="creditSetting">
      <t-input-number v-model="model.creditSetting" theme="normal" :min="0" :decimal-places="0" align="center"/>
    </t-form-item>
    <t-form-item label="学时设置" name="creditHoursSetting">
      <t-input-number v-model="model.creditHoursSetting" theme="normal" :min="0" :decimal-places="0" align="center"/>
    </t-form-item>

    <h4>{{channel.title}}权限</h4>
    <t-form-item :label="`${channel.title}公开设置`" name="publicSetting" required-mark>
      <div style="width: 100%">
        <t-radio-group v-model="model.publicSetting">
          <t-radio value="2">全网公开</t-radio>
          <!-- <t-radio value="1">范围公开</t-radio>
          <t-radio value="0">不公开</t-radio> -->
        </t-radio-group>
        <div v-if="model.publicSetting == 1" class="public-setting">
          <div v-for="item in model.publicSettingIds">{{ item.name }}</div>
          <t-link theme="primary" hover="color" @click.present="setPublicSetting">设置公开范围</t-link>
        </div>
      </div>
    </t-form-item>
    <t-form-item label="资源权限设置" name="resourcePermission" required-mark>
      <t-radio-group v-model="model.resourcePermission">
        <t-radio value="0">仅查看</t-radio>
        <t-radio value="1">可查看和下载</t-radio>
      </t-radio-group>
    </t-form-item>
    <t-form-item :label="`${channel.title}结束后允许查看`" name="allowViewAfterEnd" required-mark>
      <t-radio-group v-model="model.allowViewAfterEnd">
        <t-radio value="1">是</t-radio>
        <t-radio value="0">否</t-radio>
      </t-radio-group>
    </t-form-item>
  </t-form>
</template>

<style lang="less" scoped>
.public-setting {
  width: 100%;
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px;
  padding: 12px;
  margin-top: 16px;
  border-radius: 12px;
  border: 1px solid var(--td-gray-color-3);
}
</style>
