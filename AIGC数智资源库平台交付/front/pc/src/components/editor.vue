<script setup>
import { PhListBullets, PhListNumbers,
  PhTextHOne,PhTextHTwo,PhTextHThree,PhTextHFour,PhTextHFive,PhTextHSix,PhTextT
} from '@phosphor-icons/vue'
import { useEditor, EditorContent } from '@tiptap/vue-3'
import StarterKit from '@tiptap/starter-kit'
// import Highlight from '@tiptap/extension-highlight'
import TextAlign from '@tiptap/extension-text-align'
import { Color, TextStyle, FontSize, TextStyleKit } from '@tiptap/extension-text-style'

const model = defineModel({ default: '' })

const props = defineProps({
  tools: Boolean,
  simple: Boolean, // 简约版
  autofocus: Boolean,
})

const editor = useEditor({
  content: model.value,
  autofocus: props.autofocus,
  editorProps: {
    attributes: {
      style: 'min-height: 240px'
    }
  },
  extensions: [
    StarterKit,
    TextStyleKit,
    // Highlight,
    // Subscript,
    // Superscript,
    TextAlign.configure({ types: ['heading', 'paragraph'] }),
  ],
  onUpdate: () => {
    model.value = editor.value.getHTML()
  },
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
  { label: '正文',  key: 0, icon: (e) => h(headerIcons[0])},
  { label: '标题1', key: 1, icon: (e) => h(headerIcons[1])},
  { label: '标题2', key: 2, icon: (e) => h(headerIcons[2])},
  { label: '标题3', key: 3, icon: (e) => h(headerIcons[3])},
  { label: '标题4', key: 4, icon: (e) => h(headerIcons[4])},
  { label: '标题5', key: 5, icon: (e) => h(headerIcons[5])},
  { label: '标题6', key: 6, icon: (e) => h(headerIcons[6])},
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
  <div v-if="(tools || model)" class="editor-controller">
    <!-- 撤回与重做 -->
    <div class="editor-group">
      <a-button
        @click="run('undo')"
        :disabled="!editor.can().chain().focus().undo().run()"
        type="text" size="small">
        <template #icon><ph-arrow-u-up-left weight="bold" class="anticon" /></template>
      </a-button>
      <a-button
        @click="run('redo')"
        :disabled="!editor.can().chain().focus().redo().run()"
        type="text" size="small">
        <template #icon><ph-arrow-u-up-right weight="bold" class="anticon" /></template>
      </a-button>
    </div>

    <!-- 字号 -->
    <div class="editor-group">
      <a-dropdown :trigger="['click']">
        <a-button type="text" size="small" @click.prevent>
          <component v-if="header" :is="headerIcons[header]" weight="bold" class="anticon" />
          <ph-text-t v-else weight="bold" class="anticon" />
          <ph-caret-down weight="bold" class="anticon" />
        </a-button>
        <template #overlay>
          <a-menu :items="headers" @click="e => e.key ? run('toggleHeading', {level: e.key}): run('setParagraph')"></a-menu>
        </template>
      </a-dropdown>
    </div>

    <!-- 加粗/斜体/下划线/删除线 -->
    <div class="editor-group">
      <a-button
        @click="run('toggleBold')"
        :theme="theme('bold')"
        type="text" size="small">
        <template #icon><ph-text-b weight="bold" class="anticon" /></template>
      </a-button>
      <a-button
        @click="run('toggleItalic')"
        :theme="theme('italic')"
        type="text" size="small">
        <template #icon><ph-text-italic weight="bold" class="anticon" /></template>
      </a-button>
      <a-button
        @click="run('toggleUnderline')"
        :theme="theme('underline')"
        type="text" size="small">
        <template #icon><ph-text-underline weight="bold" class="anticon" /></template>
      </a-button>
      <a-button
        @click="run('toggleStrike')"
        :theme="theme('strike')"
        type="text" size="small">
        <template #icon><ph-text-strikethrough weight="bold" class="anticon" /></template>
      </a-button>
    </div>

    <!-- 对齐方式 -->
    <div class="editor-group">
      <a-button
        @click="setAlign('left')"
        :theme="theme({ textAlign: 'left' })"
        type="text" size="small">
        <template #icon><ph-text-align-left weight="bold" class="anticon" /></template>
      </a-button>
      <a-button
        @click="setAlign('center')"
        :theme="theme({ textAlign: 'center' })"
        type="text" size="small">
        <template #icon><ph-text-align-center weight="bold" class="anticon" /></template>
      </a-button>
      <a-button
        @click="setAlign('right')"
        :theme="theme({ textAlign: 'right' })"
        type="text" size="small">
        <template #icon><ph-text-align-right weight="bold" class="anticon" /></template>
      </a-button>
    </div>

    <!-- 清除所有格式 -->
    <div class="editor-group">
      <a-button
        alt="清除格式"
        @click="run('unsetAllMarks')"
        type="text" size="small">
        <template #icon><ph-eraser weight="bold" class="anticon" /></template>
      </a-button>
    </div>
  </div>

  <editor-content :editor="editor" class="editor-content" />
</div>
</template>

<style lang="less" scoped>
.editor {
  width: 100%;
  border-radius: 12px;
  // border: 1px solid var(--aigc-border-color);
  overflow: hidden;

  &-controller {
    display: flex;
    align-items: center;
    border-bottom: 1px solid var(--aigc-border-color);
    flex-wrap: wrap;
    padding-bottom: 2px;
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
  &-content { padding: 16px 0; }
}

:deep(.tiptap) {
  white-space: pre-wrap;
  word-wrap: break-all;
  overflow-wrap: anywhere;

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
  // h1,
  // h2,
  // h3,
  // h4,
  // h5,
  // h6 {
  //   line-height: 1.1;
  //   margin-top: 2.5rem;
  //   text-wrap: pretty;
  // }

  // h1,
  // h2 {
  //   margin-top: 3.5rem;
  //   margin-bottom: 1.5rem;
  // }

  // h1 {
  //   font-size: 1.4rem;
  // }

  // h2 {
  //   font-size: 1.2rem;
  // }

  // h3 {
  //   font-size: 1.1rem;
  // }

  // h4,
  // h5,
  // h6 {
  //   font-size: 1rem;
  // }
  em {
    font-style: italic !important;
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
