<script setup>
import { getPage } from '@/api/page'
import HotCourseList from './components/hots.vue'

const page = ref()
getPage('homepage').then(e => page.value = e)
</script>

<template>
  <div v-if="page" class="page-home">
    <div v-if="page.banner" class="page-home-banner">
      <img :src="$formatFile(page.banner)" />
    </div>

    <div class="page-home-content">
      <div class="card">
        <h4>
          <ph-devices weight="bold" />
          <span>资源库简介</span>
        </h4>
        <div class="repository">
          <video v-if="page.video" class="cover" controls controlsList="nodownload noremoteplayback" @contextmenu.prevent>
            <source :src="$formatFile(page.video)" />
          </video>
          <img v-else-if="page.cover" :src="$formatFile(page.cover)" class="cover" />
          <div class="intro" v-html="page.repository"></div>
        </div>
      </div>
      <div class="card">
        <h4>
          <ph-certificate weight="bold" />
          <span>专业群简介</span>
        </h4>
        <div class="intro" v-html="page.intro"></div>
      </div>
    </div>

    <div class="page-home-hots">
      <div class="page-home-hots-header">
        <h4>
          <ph-books weight="bold" />
          <span>热门课程</span>
        </h4>
        <router-link :to="{name: 'Course'}">更多 <ph-caret-double-right /></router-link>
      </div>
      <hot-course-list />
    </div>

    <div class="page-home-hots">
      <div class="page-home-hots-header">
        <h4>
          <ph-book weight="bold" />
          <span>热门微课</span>
        </h4>
        <router-link :to="{name: 'Lesson'}">更多 <ph-caret-double-right /></router-link>
      </div>
      <hot-course-list :type="1" />
    </div>
  </div>
</template>

<style lang="less" scoped>
.page-home {
  padding: 0 24px 24px;
  display: flex;
  flex-direction: column;
  gap: 16px;

  &-banner {
    img {
      display: block;
      width: 100%;
      border-radius: 20px;
    }
  }

  &-content, &-hots {
    display: flex;    
    h4 {display: flex; align-items: center; gap: 10px; }
    h4 svg { color: var(--aigc-primary-color); font-size: 1.2em }
  }
  &-hots {
    flex-direction: column;
    gap: 20px;
    &-header {
      display: flex;
      align-items: center;
      padding: 0 16px 12px;
      border-bottom: 1px solid var(--aigc-border-color);
      a { display:flex; align-items:center; }
    }
    h4 {
      flex: 1;
      .more { flex: 1 }
    }
  }

  &-content {
    gap: 20px;
    .card {
      flex: 1;
      display: flex;
      flex-direction: column;
      gap: 12px;
      padding: 16px 20px;
      border-radius: 20px;
      background: white;
      border: 1px solid var(--aigc-border-color);
      
      .repository {
        display: flex;
        gap: 20px;
      }
      video {
        max-height: 300px;
      }

      +.card {
        width: 30%;
        min-width: 200px;
        max-width: 400px;
      }
    }
  }
}
</style>
