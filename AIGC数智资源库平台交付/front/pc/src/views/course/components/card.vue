<script setup>
import fuzzy from '@/utils/fuzzy'
import CourseStatus from './status.vue'
import defaultImage from '@/assets/course/default.jpg'

defineProps({
  data: Object,
  reverse: Boolean,
})

// 是否微课
const isLesson = inject('lesson')
</script>

<template>
  <router-link :to="{name: isLesson ? 'LessonDetail' : 'CourseDetail', params: {path: fuzzy.encrypt(data.courseId)}}">
    <flex :gap="8" column class="card" :class="{ reverse }">
      <div class="cover">
        <a-image :src="data?.courseCover ? $formatFile(data?.courseCover) : defaultImage" :preview="false" class="cover-image" />
        <course-status :status="data?.courseStatus" />
      </div>

      <flex :gap="4" align="center">
        <a-tag v-if="data?.creditHoursSetting">{{data.creditHoursSetting}} 学时</a-tag>
        <a-tag v-if="data?.creditSetting">{{data.creditSetting}} 学分</a-tag>
        <!-- <a-typography-text type="primary" :content="data.courseCategory" ellipsis class="category" /> -->
        <a-typography-text type="secondary" class="author">
          <template v-if="data?.createBy">
            <ph-student class="anticon" />
            <span>{{ data.createBy.userName }}</span>
          </template>
        </a-typography-text>
      </flex>

      <a-typography-title :level="5" :content="data.courseName" ellipsis />

      <a-typography-text type="secondary">
        <flex :gap="6" align="center">
          <ph-eye class="anticon" />
          <span>{{ data?.studentCount || 0 }}</span>
        </flex>
      </a-typography-text>
    </flex>
  </router-link>
</template>

<style lang="less" scoped>
.card {
  padding: 12px;
  border-radius: 20px;
  background: var(--aigc-background-color);
  border: 1px solid var(--aigc-border-color);

  &.reverse { background: white; }

  .cover {
    position: relative;

    .ant-tag {
      position: absolute;
      bottom: 1em;
      right: 1em;
    }

    :deep(.ant-image) {
      display:block; 
      img {
        border-radius: 12px;
        aspect-ratio: 16/9;
        object-fit: cover;
        overflow: hidden;
      }
    }
  }

  // 创建者
  .author {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: flex-end;
    gap: 4px;
  }

  .ant-typography, .ant-tag {
    margin: 0;
  }
}
</style>