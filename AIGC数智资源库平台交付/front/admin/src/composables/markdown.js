import MarkdownIt from 'markdown-it'
import hljs from 'markdown-it-highlightjs' // 代码高亮
import latex from 'markdown-it-katex' // LaTeX公式
import mark from 'markdown-it-mark'

export const useMarkdown = (content) => {
  const md = MarkdownIt({
    html: true,
    linkify: true,
    typographer: true,
  })
  
  md.use(hljs)
    .use(latex)
    .use(mark)

  return md.render(content)
}
