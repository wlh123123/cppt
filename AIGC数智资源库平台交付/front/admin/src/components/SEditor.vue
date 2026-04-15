<script setup>
import { PhListBullets, PhListNumbers,
  PhTextHOne,PhTextHTwo,PhTextHThree,PhTextHFour,PhTextHFive,PhTextHSix,PhTextT
} from '@phosphor-icons/vue'
import { useEditor, EditorContent } from '@tiptap/vue-3'
import StarterKit from '@tiptap/starter-kit'
import Highlight from '@tiptap/extension-highlight'
import TextAlign from '@tiptap/extension-text-align'
import { Color, TextStyle, FontSize, TextStyleKit } from '@tiptap/extension-text-style'
import Subscript from '@tiptap/extension-subscript'
import Superscript from '@tiptap/extension-superscript'

const model = defineModel()
const editable = ref(true)

const props = defineProps({
  simple: Boolean, // 简约版
})

const editor = useEditor({
  content: model.value,
  extensions: [
    StarterKit,
    TextStyleKit,
    Highlight,
    Subscript,
    Superscript,
    TextAlign.configure({ types: ['heading', 'paragraph'] }),
    // FileHandler.configure({
    //   allowedMimeTypes: ['image/*', 'video/*', 'audio/*'],
    //   onDrop: (currentEditor, files, pos) => {
    //     files.forEach(file => {
    //       // files.forEach(file => {
    //     })
    //   }
    // })
  ],
  onUpdate: () => {
    model.value = editor.value.getHTML()
  },
  // onFocus: () => editable.value = true,
  // onBlur: () => editable.value = false,
})

const run = (name, options) => editor.value.chain().focus()[name](options).run()
const active = (name, options) => editor.value.isActive(name, options)
const theme = (name, options) => active(name, options) ? 'primary' : 'default'
const setAlign = (textAlign) => run('setTextAlign', active({textAlign}) ? 'justify' : textAlign)
const isCan = () => !editor.value.can().chain().focus().toggleCode().run()

watch(model, () => {
  if (model.value !== editor.value.getHTML()) {
    editor.value.commands.setContent(model.value, false)
  }
})

const headerIcons = [PhTextT, PhTextHOne, PhTextHTwo, PhTextHThree, PhTextHFour, PhTextHFive, PhTextHSix]
const headers = [
  { content: '正文',  value: 0, prefixIcon: (e) => h(headerIcons[0])},
  { content: '标题1', value: 1, prefixIcon: (e) => h(headerIcons[1])},
  { content: '标题2', value: 2, prefixIcon: (e) => h(headerIcons[2])},
  { content: '标题3', value: 3, prefixIcon: (e) => h(headerIcons[3])},
  { content: '标题4', value: 4, prefixIcon: (e) => h(headerIcons[4])},
  { content: '标题5', value: 5, prefixIcon: (e) => h(headerIcons[5])},
  { content: '标题6', value: 6, prefixIcon: (e) => h(headerIcons[6])},
]
const header = computed(() => {
  return headers.filter(e => active('heading', {level: e.value}))?.unshift()
})

onBeforeUnmount(() => {
  editor.value?.destroy()
})
</script>

<template>
  <div v-if="editor" class="editor">
  <div v-if="model && editable" class="editor-controller">
    <!-- <div v-if="!simple" class="editor-group">
      <t-button
        @click=""
        class="editor-group-insert"
        theme="default" variant="text" size="small" shadowless>
        <template #icon><ph-plus-circle weight="bold" /></template>
        <span>插入</span>
      </t-button>
    </div> -->
    <!-- 撤回与重做 -->
    <div class="editor-group">
      <t-button
        @click="run('undo')"
        :disabled="!editor.can().chain().focus().undo().run()"
        theme="default" variant="text" size="small" shadowless>
        <template #icon><ph-arrow-u-up-left weight="bold" /></template>
      </t-button>
      <t-button
        @click="run('redo')"
        :disabled="!editor.can().chain().focus().redo().run()"
        theme="default" variant="text" size="small" shadowless>
        <template #icon><ph-arrow-u-up-right weight="bold" /></template>
      </t-button>
    </div>

    <!-- 字号 -->
    <div class="editor-group">
      <t-dropdown :options="headers" trigger="click" @click="e => e.value ? run('toggleHeading', {level: e.value}): run('setParagraph')">
        <t-button variant="text" size="small" shadowless>
          <template #suffix><ph-caret-down weight="bold" /></template>
          <component v-if="header" :is="headerIcons[header]" weight="bold" />
          <ph-text-t v-else weight="bold" />
        </t-button>
      </t-dropdown>
    </div>

    <!-- 加粗/斜体/下划线/删除线 -->
    <div class="editor-group">
      <t-button
        @click="run('toggleBold')"
        :theme="theme('bold')"
        variant="text" size="small" shadowless>
        <template #icon><ph-text-b weight="bold" /></template>
      </t-button>
      <t-button
        @click="run('toggleItalic')"
        :theme="theme('italic')"
        variant="text" size="small" shadowless>
        <template #icon><ph-text-italic weight="bold" /></template>
      </t-button>
      <t-button
        @click="run('toggleUnderline')"
        :theme="theme('underline')"
        variant="text" size="small" shadowless>
        <template #icon><ph-text-underline weight="bold" /></template>
      </t-button>
      <t-button
        @click="run('toggleStrike')"
        :theme="theme('strike')"
        variant="text" size="small" shadowless>
        <template #icon><ph-text-strikethrough weight="bold" /></template>
      </t-button>
    </div>

    <!-- 上下标 -->
    <div v-if="!simple" class="editor-group">
      <t-button
        @click="run('toggleSuperscript')"
        :theme="theme('superscript')"
        variant="text" size="small" shadowless>
        <template #icon><ph-text-superscript weight="bold" /></template>
      </t-button>
      <t-button
        @click="run('toggleSubscript')"
        :theme="theme('subscript')"
        variant="text" size="small" shadowless>
        <template #icon><ph-text-subscript weight="bold" /></template>
      </t-button>
    </div>

    <!-- code和高亮 -->
    <div class="editor-group">
      <!-- <t-button
        @click="run('toggleCode')"
        :theme="theme('code')"
        variant="text" size="small" shadowless>
        <template #icon><ph-code-block weight="bold" /></template>
      </t-button> -->
      <t-button v-if="!simple"
        @click="run('toggleBlockquote')"
        :theme="theme('blockquote')"
        variant="text" size="small" shadowless>
        <template #icon><ph-align-left weight="bold" /></template>
      </t-button>
      <t-button
        @click="$refs.background?.$el?.nextElementSibling?.click()"
        variant="text" size="small" shadowless>
        <template #icon><ph-highlighter weight="bold" :style="{ color: editor.getAttributes('textStyle').backgroundColor }" /></template>
        <div class="hidden-color-input">
          <t-color-picker
            ref="background"
            @change="e => run('setBackgroundColor', e)"
            :color-modes="['monochrome']"
            :recentColors="null" />
         </div>
        <!-- <input
          ref="background"
          type="color"
          @input="e => run('setBackgroundColor', e.target.value)"
          class="hidden-color-input" /> -->
      </t-button>
      <t-button
        @click="$refs.color?.$el?.nextElementSibling?.click()"
        variant="text" size="small" shadowless>
        <template #icon><ph-palette weight="bold" :style="{ color: editor.getAttributes('textStyle').color }" /></template>
        <div class="hidden-color-input">
          <t-color-picker
            ref="color"
            @change="e => run('setColor', e)"
            :color-modes="['monochrome']"
            :recentColors="null" />
         </div>
      </t-button>
    </div>

    <!-- 对齐方式 -->
    <div class="editor-group">
      <t-button
        @click="setAlign('left')"
        :theme="theme({ textAlign: 'left' })"
        variant="text" size="small" shadowless>
        <template #icon><ph-text-align-left weight="bold" /></template>
      </t-button>
      <t-button
        @click="setAlign('center')"
        :theme="theme({ textAlign: 'center' })"
        variant="text" size="small" shadowless>
        <template #icon><ph-text-align-center weight="bold" /></template>
      </t-button>
      <t-button
        @click="setAlign('right')"
        :theme="theme({ textAlign: 'right' })"
        variant="text" size="small" shadowless>
        <template #icon><ph-text-align-right weight="bold" /></template>
      </t-button>
    </div>

    <!-- 有序列表 -->
    <div v-if="!simple" class="editor-group">
      <t-button
        @click="run('toggleBulletList')"
        :theme="theme('bulletList')"
        variant="text" size="small" shadowless>
        <template #icon><ph-list-bullets weight="bold" /></template>
      </t-button>
      <t-button
        @click="run('toggleOrderedList')"
        :theme="theme('orderedList')"
        variant="text" size="small" shadowless>
        <template #icon><ph-list-numbers weight="bold" /></template>
      </t-button>
    </div>
    <!-- 清除所有格式 -->
    <div class="editor-group">
      <t-button
        alt="清除格式"
        @click="run('unsetAllMarks')"
        theme="default" variant="text" size="small" shadowless>
        <template #icon><ph-eraser weight="bold" /></template>
      </t-button>
    </div>
  </div>

  <editor-content :editor="editor" class="editor-content" />
</div>
</template>

<style lang="less" scoped>
.editor {
  width: 100%;
  border-radius: 12px;
  border: 1px solid var(--td-gray-color-3);
  overflow: hidden;

  &-controller {
    display: flex;
    align-items: center;
    border-bottom: 1px solid var(--td-gray-color-3);
    flex-wrap: wrap;
    // background: var(--td-gray-color-1);
    &-right {
      flex: 1;
      display: flex;
      align-items: center;
      justify-content: flex-end;
    }
    .t-button svg:not(.t-button__suffix svg) {
      font-size: 14px;
    }
    :deep(.t-button__suffix) {
      margin-left: 2px;
      font-size: .75em;
    }
  }
  &-group {
    &:first-child {
      margin-left: 2px;
    }

    display: flex;
    align-items: center;
    border-right: 1px solid var(--td-gray-color-3);
    &-insert {
      svg:not(.t-button__suffix svg) {
        margin-left: 2px;
        margin-right: 6px;
      }
    }

    // :deep(.hidden-color-input .t-input__wrap) {
    .hidden-color-input {
      position: absolute;
      opacity: 0;
      width: 0;
      height: 0;
      pointer-events: none;
    }
  }
  &-content { padding: 16px; }
}

:deep(.tiptap) {
  &:focus-visible { outline: none; }

  :first-child {
    margin-top: 0;
  }

  /* List styles */
  ul,
  ol {
    padding: 0 1rem;
    margin: 1.25rem 1rem 1.25rem 0.4rem;

    li p {
      margin-top: 0.25em;
      margin-bottom: 0.25em;
    }
  }

  /* Heading styles */
  h1,
  h2,
  h3,
  h4,
  h5,
  h6 {
    line-height: 1.1;
    margin-top: 2.5rem;
    text-wrap: pretty;
  }

  h1,
  h2 {
    margin-top: 3.5rem;
    margin-bottom: 1.5rem;
  }

  h1 {
    font-size: 1.4rem;
  }

  h2 {
    font-size: 1.2rem;
  }

  h3 {
    font-size: 1.1rem;
  }

  h4,
  h5,
  h6 {
    font-size: 1rem;
  }

  /* Code and preformatted text styles */
  code {
    background-color: var(--td-brand-color-1);
    border-radius: 0.4rem;
    color: var(--black);
    font-size: 0.85rem;
    padding: 0.25em 0.3em;
  }

  pre {
    background: var(--black);
    border-radius: 0.5rem;
    color: var(--td-bg-color-specialcomponent);
    // font-family: 'JetBrainsMono', monospace;
    margin: 1.5rem 0;
    padding: 0.75rem 1rem;

    code {
      background: none;
      color: inherit;
      font-size: 0.8rem;
      padding: 0;
    }
  }

  blockquote {
    border-left: 3px solid var(--td-gray-color-3);
    margin: 1.5rem 0;
    padding-left: 1rem;
  }

  // 分隔符
  hr {
    border: none;
    border-top: 1px solid var(--td-gray-color-2);
    margin: 2rem 0;
  }

  /* Table-specific styling */
  table {
    border-collapse: collapse;
    margin: 0;
    overflow: hidden;
    table-layout: fixed;
    width: 100%;

    td,
    th {
      border: 1px solid var(--td-gray-color-2);
      box-sizing: border-box;
      min-width: 1em;
      padding: 6px 8px;
      position: relative;
      vertical-align: top;

      > * {
        margin-bottom: 0;
      }
    }

    th {
      background-color: var(--td-gray-color-1);
      font-weight: bold;
      text-align: left;
    }

    .selectedCell:after {
      background: var(--td-gray-color-1);
      content: '';
      left: 0;
      right: 0;
      top: 0;
      bottom: 0;
      pointer-events: none;
      position: absolute;
      z-index: 2;
    }

    .column-resize-handle {
      background-color: var(--td-brand-color);
      bottom: -2px;
      pointer-events: none;
      position: absolute;
      right: -2px;
      top: 0;
      width: 4px;
    }
  }

  .tableWrapper {
    margin: 1.5rem 0;
    overflow-x: auto;
  }

  &.resize-cursor {
    cursor: ew-resize;
    cursor: col-resize;
  }
}
</style>
