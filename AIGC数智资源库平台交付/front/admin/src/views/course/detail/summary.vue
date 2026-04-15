<script setup>
import _ from 'lodash'
import { useSortable } from '@vueuse/integrations/useSortable'
import { useConfrimDialog, useConfirmData } from '@/composables'
import TeacherPicker from '../components/teacher/index.vue'
import useCourse from '../index'
import useCourseTeacherApi from '@/api/course/teacher'

// 频道：课程/微课
import { getChannel } from '../channel'
const channel = getChannel()

// 课程基础数据
const detail = inject('course')
const courseId = detail.value?.courseId
const course = ref({ teachers: [], ...detail.value})
const teachers = ref(course.value.teachers)

// 教师接口
const teacherApi = useCourseTeacherApi(courseId)

onMounted(() => {
  // 获取最新老师
  teacherApi.getList().then(e => {
    teachers.value = (e?.data || []).map(e => {
      return {
        id: e.teacherId,
        name: e.teacherName,
        headUrl: e.headUrl,
        titles: e.titles,
        incharge: e.isIncharge == 1,
        introduction: e.introduction,
      }
    })
  })
})

// 添加教师
const addTeacher = () => {
  useConfrimDialog({
    header: '添加教师',
    form: TeacherPicker,
    formOptions: { },
    width: 720,
    onConfirm: (value) => {
      const teacherMap = Object.fromEntries(teachers.value?.map((e,index) => [e.id, index]))
      value.forEach(teacher => {
        const { id } = teacher
        if (teacherMap.hasOwnProperty(id)) {
          Object.assign(teachers.value[teacherMap[id]], teacher)
        } else {
          teachers.value.push(teacher)
        }
      })
      teachers.value = [...teachers.value]
    }
  })
}

// 移除教师
const removeTeacher = (index) => {
  teachers.value = teachers.value.filter((_,i) => i != index)
}

// 提交保存
const form = useTemplateRef('form')
const submitting = ref(false)
const onSubmit = async () => {
  submitting.value = true
  if (true === await form?.value.validate()) {
    const data = _.pick(course.value, [
      'courseKeywords',
      'courseOverview',
      'teachingObjectives',
      'prerequisiteKnowledge',
      'summaryReferences',
    ])
    await useCourse().update(courseId, data)
    await teacherApi.update(teachers.value)
  }
  submitting.value = false
}

// 表单规则
const rules = {
  // courseKeywords: [{ required: true, message: `请输入${channel.title}关键词` }],
  // courseOverview: [{ required: true, message: `请输入${channel.title}概述` }],
  // teachingObjectives: [{ required: true, message: '请输入授课目标' }],
  // prerequisiteKnowledge: [{ required: true, message: '请输入预备知识' }],
  // summaryReferences: [{ required: true, message: '请输入参考资料' }],
  // teachers: [
  //   {
  //     validator: () => Boolean(teachers.value?.length),
  //     message: '请设置教师团队' },
  //   {
  //     validator: () => Boolean(teachers.value?.find(e => e?.incharge)),
  //     message: `请至少设置一个${channel.title}负责人`
  //   }
  // ],
}

// 拖拽排序
const sortable = useTemplateRef('sortable')
watch(teachers, () => {
  useSortable(sortable, teachers.value, { filter: '.teacher-action' })
})
</script>

<template>
  <s-page>
    <t-form ref="form" :data="course" :rules="rules" label-align="left" required-mark-position="right">
      <h4>{{channel.title}}概述</h4>
      <t-form-item :label="`${channel.title}关键词`" :help="`添加后在${channel.title}详情页展示，最多可添加 6个关键词`" name="courseKeywords">
        <s-tag-input v-model="course.courseKeywords" :max="6" :input-props="{maxlength:15}" excess-tags-display-type="break-line" placeholder="请输入并回车，每个关键词不超过15字" />
      </t-form-item>
      <t-form-item :label="`${channel.title}概述`" name="courseOverview">
        <t-textarea v-model="course.courseOverview" :autosize="{minRows: 3}" :maxlength="1000" />
      </t-form-item>
      <t-form-item label="授课目标" name="teachingObjectives">
        <t-textarea v-model="course.teachingObjectives" :autosize="{minRows: 3}" :maxlength="1000" />
      </t-form-item>
      <t-form-item label="预备知识" name="prerequisiteKnowledge">
        <t-textarea v-model="course.prerequisiteKnowledge" :autosize="{minRows: 3}" :maxlength="1000" />
      </t-form-item>
      <t-form-item label="参考资料" name="summaryReferences">
        <t-textarea v-model="course.summaryReferences" :autosize="{minRows: 3}" :maxlength="1000" />
      </t-form-item>

      <h4>教师团队</h4>
      <t-form-item label="教师设置" name="teachers">
        <t-button theme="primary" variant="outline" size="small" @click="addTeacher()">
          <template #icon><PhPlus weight="bold" class="t-icon" /></template>
          <span>添加老师</span>
        </t-button>

        <template #help>
          <div ref="sortable">
            <div v-for="(teacher, index) in teachers" :key="teacher.teacherId" class="teacher">
              <div class="teacher-icon">
                <s-avatar :name="teacher.name" :avatar="teacher.headUrl" size="48px" shape="round" />
              </div>
              <div class="teacher-body">
                <div class="teacher-header">
                  <h4>{{ teacher.name }}</h4>
                  <t-space :size="6" align="center">
                    <!-- 课程负责人 -->
                    <div @click="teacher.incharge = !teacher.incharge" class="pointer">
                      <t-tag v-if="teacher.incharge" theme="success" variant="light">{{channel.title}}负责人</t-tag>
                      <t-tag v-else theme="default" variant="light">设为{{channel.title}}负责人</t-tag>
                    </div>
                    <t-space :size="6" align="center" class="teacher-action">
                      <!-- 头衔 -->
                      <t-tag v-if="teacher.roleName" theme="primary" variant="light">{{ teacher.roleName }}</t-tag>
                      <t-tag v-if="teacher.titles" theme="primary" variant="light">
                        <t-space>
                          <span v-for="title in teacher.titles">{{ title }}</span>
                        </t-space>
                      </t-tag>
                      <!-- 删除按钮 -->
                      <s-button icon="ph-trash-simple" size="small" @click="removeTeacher(index)" />
                    </t-space>
                  </t-space>
                </div>
                <div class="teacher-intro">{{ teacher?.introduction || '暂无介绍' }}</div>
              </div>
            </div>
          </div>
        </template>
      </t-form-item>
    </t-form>

    <template #bottom>
      <div class="page-bottom">
        <t-button theme="primary" :loading="submitting" @click="onSubmit">保存</t-button>
      </div>
    </template>
  </s-page>
</template>

<style lang="less" scoped>
.s-page {
  .t-form {
    width: 60%;
    max-width: 960px;
    margin: 0 auto;
    padding-bottom: 20px;
  }

  .page-bottom {
    display: flex;
    justify-content: center;
    padding: 20px;
    gap: 12px;
    box-shadow: 0px -1px 2px 0px #17171708;
    box-shadow: 0px -1px 3px 0px #1717170D;
  }

  .t-table {
    :deep(td) {
      padding: 6px 0 !important;
    }
    :deep(.t-table__empty-row) {
      display: none;
    }
  }

  .teacher {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 16px;
    border-radius: 12px;
    border: 1px solid var(--td-gray-color-3);
    background: white;
    margin-top: 12px;

    &-icon {
      flex-shrink: 0;
      cursor: move;
    }

    &-body {
      flex: 1;
      display: flex;
      flex-direction: column;
      gap: 6px;
    }
    &-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
    }

    &-intro {
      color: var(--td-text-color-secondary);
    }
  }
}
</style>
