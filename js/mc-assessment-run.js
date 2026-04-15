document.addEventListener('DOMContentLoaded', () => {
    const params = new URLSearchParams(window.location.search || '');
    const assessmentId = params.get('assessmentId') || '';
    const userIdFromUrl = params.get('userId') || '';
    const tokenValue = String(sessionStorage.getItem('tokenValue') || '').trim();
    const tokenName = String(sessionStorage.getItem('tokenName') || 'satoken').trim() || 'satoken';
    const userRole = String(sessionStorage.getItem('userRole') || '').trim();
    const sessionUserId = String(sessionStorage.getItem('userId') || '').trim();
    if (!tokenValue || !sessionUserId || userRole !== 'student') {
        const url = `login.html?returnUrl=${encodeURIComponent(location.href)}`;
        window.location.replace(url);
        return;
    }
    const userId = sessionUserId || userIdFromUrl || 'stu-001';
    const testType = params.get('testType') || 'job';
    const testId = params.get('testId') || '';
    const testName = params.get('testName') || '在线测评';
    const totalScore = Number(params.get('totalScore') || '100') || 100;
    const durationMinutes = Number(params.get('duration') || (testType === 'personality' ? '8' : '15')) || 15;
    const studentName = params.get('studentName') || '学生';
    const startedAt = Date.now();
    let deadline = startedAt + durationMinutes * 60 * 1000;
    let serverOffsetMs = 0;
    let viewPolicy = 'after_publish';

    const titleEl = document.getElementById('mc-run-title');
    const timeEl = document.getElementById('mc-run-time-text');
    const progressMetaEl = document.getElementById('mc-run-progress-meta');
    const sheetEl = document.getElementById('mc-run-sheet');
    const listEl = document.getElementById('mc-run-question-list');
    const prevBtn = document.getElementById('mc-run-prev');
    const nextBtn = document.getElementById('mc-run-next');
    const submitBtn = document.getElementById('mc-run-submit');
    const tipEl = document.getElementById('mc-run-tip');

    const submitModal = document.getElementById('mc-run-submit-modal');
    const submitCloseBtn = document.getElementById('mc-run-submit-close');
    const submitMsgEl = document.getElementById('mc-run-submit-msg');
    const backDiagnosisLink = document.getElementById('mc-run-back-diagnosis');

    if (titleEl) titleEl.textContent = testName;
    document.title = `${testName} - 在线测评`;

    const safe = (v) => (v == null ? '' : String(v));
    const clamp = (n, min, max) => Math.max(min, Math.min(max, n));

    try { sessionStorage.setItem('mcCurrentUserId', String(userId || 'stu-001')); } catch { }
    try { sessionStorage.setItem('mcCurrentStudentName', String(studentName || '学生')); } catch { }

    const API_BASE = (location.protocol === 'file:' || location.origin === 'null') ? 'http://localhost:8080' : '';
    const API_CREDENTIALS = API_BASE ? 'omit' : 'include';
    const apiRequest = async (url, options) => {
        const res = await fetch(`${API_BASE}${url}`, {
            method: 'GET',
            credentials: API_CREDENTIALS,
            headers: { 'Content-Type': 'application/json', [tokenName]: tokenValue },
            ...(options || {})
        });
        const text = await res.text();
        let json;
        try { json = JSON.parse(text); } catch { json = null; }
        if (!res.ok) throw new Error(`HTTP ${res.status}`);
        if (json && typeof json === 'object' && Object.prototype.hasOwnProperty.call(json, 'code')) {
            if (json.code === 40100) {
                const url = `login.html?returnUrl=${encodeURIComponent(location.href)}`;
                window.location.replace(url);
                throw new Error('未登录');
            }
            if (json.code !== 0) throw new Error(String(json.message || '请求失败'));
            return json.data;
        }
        return json;
    };

    const hashString = (s) => {
        let h = 2166136261;
        for (let i = 0; i < s.length; i++) {
            h ^= s.charCodeAt(i);
            h = Math.imul(h, 16777619);
        }
        return h >>> 0;
    };

    const mulberry32 = (a) => {
        return () => {
            let t = a += 0x6D2B79F5;
            t = Math.imul(t ^ (t >>> 15), t | 1);
            t ^= t + Math.imul(t ^ (t >>> 7), t | 61);
            return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
        };
    };

    const rand = mulberry32(hashString(`${testType}|${testId}|${testName}`) || 1);

    const pad2 = (n) => String(n).padStart(2, '0');
    const formatTime = (ms) => {
        const t = Math.max(0, Math.floor(ms / 1000));
        const m = Math.floor(t / 60);
        const s = t % 60;
        return `${pad2(m)}:${pad2(s)}`;
    };

    const parseServerTimeMs = (s) => {
        const v = String(s || '').trim();
        if (!v) return NaN;
        const t = Date.parse(v.replace(' ', 'T'));
        return Number.isFinite(t) ? t : NaN;
    };

    const makeImageSvg = () => {
        return `
            <svg viewBox="0 0 640 360" xmlns="http://www.w3.org/2000/svg">
                <rect x="12" y="12" width="616" height="336" rx="18" fill="rgba(255,255,255,0.88)" stroke="rgba(0,0,0,0.12)" stroke-width="2"/>
                <path d="M40 265 L160 210 L290 270 L420 170 L600 260 L600 320 L40 320 Z" fill="rgba(108,93,211,0.38)"/>
                <circle cx="460" cy="120" r="28" fill="rgba(0,0,0,0.12)"/>
                <rect x="40" y="40" width="160" height="18" rx="9" fill="rgba(0,0,0,0.10)"/>
                <rect x="40" y="70" width="240" height="14" rx="7" fill="rgba(0,0,0,0.07)"/>
            </svg>
        `;
    };

    let questionBank = (() => {
        if (testType === 'personality') {
            const stems = [
                '遇到不确定的问题时，我会先梳理信息再行动。',
                '我更喜欢在团队中协作推进任务。',
                '面对压力时，我能保持稳定的节奏完成工作。',
                '我愿意主动复盘并优化自己的学习方法。',
                '我习惯把复杂任务拆解为可执行的小步骤。'
            ];
            const options = ['非常符合', '比较符合', '一般', '不太符合', '完全不符合'];
            return stems.map((s, i) => ({
                id: `p-${i + 1}`,
                kind: 'single',
                typeLabel: '单选题',
                text: s,
                options: options.map((t, idx) => ({ label: String.fromCharCode(65 + idx), text: t })),
                correctIndex: null,
                withImage: i % 2 === 0
            }));
        }

        const stems = [
            '以下关于 HTML 的说法，正确的是：',
            '在浏览器中用于持久化键值对数据的 Web API 之一是：',
            '下列哪些属于常见的 SQL 注入防护措施？（本题按单选展示）',
            '判断：HTTPS 一定能完全防止中间人攻击。',
            '下列关于 Git 的描述，正确的是：',
            '以下关于 Cookie 与 Session 的说法，正确的是：',
            '下列哪项属于“最小权限原则”的实践？'
        ];
        const optSets = [
            ['HTML 是标记语言', 'HTML 是编程语言', 'HTML 等同于 HTTP', 'HTML 只能用于后端'],
            ['localStorage', 'WebSocket', 'Canvas', 'Service Worker'],
            ['拼接 SQL 字符串更灵活', '参数化查询', '把 SQL 放到前端', '禁用输入框'],
            ['正确', '错误', '取决于浏览器版本', '取决于是否使用 CDN'],
            ['Git 只能用于上传文件', 'Git 是分布式版本控制系统', 'Git 不支持分支', 'Git 必须联网才能提交'],
            ['Cookie 一定存服务器', 'Session 一定存客户端', 'Cookie 常用于客户端存储标识，Session 常用于服务端状态', '两者完全一样'],
            ['给所有用户赋予管理员权限', '按角色分配权限，默认拒绝不必要权限', '把权限写死在前端', '在日志中输出用户口令']
        ];
        const answers = [0, 0, 1, 1, 1, 2, 1];
        const base = stems.map((s, i) => ({
            id: `j-${i + 1}`,
            kind: 'single',
            typeLabel: '单选题',
            text: s,
            options: optSets[i].map((t, idx) => ({ label: String.fromCharCode(65 + idx), text: t })),
            correctIndex: answers[i],
            withImage: i % 3 === 0
        }));
        base.push({
            id: 'j-essay-1',
            kind: 'essay',
            typeLabel: '问答题',
            text: '请简述你会如何完成一次需求分析，并说明关键输出物。',
            options: [],
            correctIndex: null,
            withImage: false,
            allowAttachmentUpload: true
        });
        return base;
    })();

    const state = {
        answers: {},
        activeQid: ''
    };

    const attemptKey = `mcRun:${safe(testType)}:${safe(testId || testName)}:${safe(studentName)}`;

    const markingPaperToRunQuestions = (markingPaper) => {
        const qs = Array.isArray(markingPaper?.questions) ? markingPaper.questions : [];
        return qs.map(q => {
            const type = String(q?.type || '');
            const stem = String(q?.stem || '');
            const material = String(q?.materialText || '').trim();
            const text = material ? `${material}\n\n${stem}` : stem;
            if (type === 'single' || type === 'multi') {
                const opts = Array.isArray(q?.options) ? q.options : [];
                return {
                    id: String(q?.id || ''),
                    kind: type,
                    typeLabel: type === 'multi' ? '多选题' : '单选题',
                    text,
                    options: opts.map(o => ({ label: String(o?.k || ''), text: String(o?.t || '') })).filter(o => o.label),
                    correctIndex: null,
                    withImage: false
                };
            }
            if (type === 'judge') {
                return {
                    id: String(q?.id || ''),
                    kind: 'judge',
                    typeLabel: '判断题',
                    text,
                    options: [{ label: '正确', text: '正确' }, { label: '错误', text: '错误' }],
                    correctIndex: null,
                    withImage: false
                };
            }
            if (type === 'blank') {
                return {
                    id: String(q?.id || ''),
                    kind: 'blank',
                    typeLabel: '填空题',
                    text,
                    options: [],
                    correctIndex: null,
                    withImage: false
                };
            }
            return {
                id: String(q?.id || ''),
                kind: 'essay',
                typeLabel: '问答题',
                text,
                options: [],
                correctIndex: null,
                withImage: false,
                allowAttachmentUpload: q?.allowAttachmentUpload === true
            };
        }).filter(q => q.id);
    };

    const resultKeyFor = (t, id) => `mcAssessmentResult:${t}:${id}`;
    const saveResult = (t, id, payload) => {
        try {
            sessionStorage.setItem(resultKeyFor(t, id), JSON.stringify(payload));
        } catch {
        }
    };

    const buildReportHtml = ({ schoolName, testName, studentName, score, totalScore, completedAt, adviceLines }) => {
        const safeText = (s) => safe(s).replace(/</g, '&lt;').replace(/>/g, '&gt;');
        const pct = totalScore ? clamp(Math.round((Number(score) / Number(totalScore)) * 100), 0, 100) : 0;
        const rand2 = mulberry32(hashString(`${testName}|${studentName}|${completedAt}`) || 1);

        const dimDefs = [
            { key: 'tools', name: '工具要求', points: ['环境配置', '版本管理', 'IDE/调试', '构建与发布', '日志与监控', '效率工具'] },
            { key: 'quality', name: '综合素质', points: ['沟通协作', '需求理解', '问题定位', '学习能力', '时间管理', '规范意识'] },
            { key: 'skills', name: '技术技能', points: ['语言基础', '数据结构', '数据库', '网络基础', '工程实践', '系统设计'] }
        ];
        const dims = dimDefs.map((d, idx) => {
            const bias = idx === 2 ? 4 : (idx === 0 ? 1 : 0);
            const points = d.points.map((p, i) => {
                const drift = (rand2() - 0.5) * 26;
                const v = clamp(pct + drift + bias + (i % 2 === 0 ? 2 : -2), 20, 98);
                return { name: p, value: Math.round(v) };
            });
            const avg = points.reduce((s, p) => s + p.value, 0) / points.length;
            return { ...d, value: Math.round(avg), points };
        });

        const makeRadarSvg = (items, activeKey) => {
            const size = 260;
            const center = size / 2;
            const maxR = 92;
            const level = [0.25, 0.5, 0.75, 1];
            const n = items.length;
            const angle0 = -Math.PI / 2;

            const polar = (i, r01) => {
                const a = angle0 + (Math.PI * 2 * i) / n;
                return {
                    x: center + Math.cos(a) * (maxR * r01),
                    y: center + Math.sin(a) * (maxR * r01)
                };
            };

            const poly = (r01OrValues, isValues) => {
                const pts = items.map((_, i) => {
                    const r01 = isValues ? (clamp(Number(r01OrValues[i] || 0), 0, 100) / 100) : r01OrValues;
                    const p = polar(i, r01);
                    return `${p.x.toFixed(1)},${p.y.toFixed(1)}`;
                }).join(' ');
                return pts;
            };

            const grid = level.map(l => `<polygon points="${poly(l, false)}" fill="none" stroke="rgba(0,0,0,0.08)"/>`).join('');
            const axes = items.map((_, i) => {
                const p = polar(i, 1);
                return `<line x1="${center}" y1="${center}" x2="${p.x.toFixed(1)}" y2="${p.y.toFixed(1)}" stroke="rgba(0,0,0,0.10)"/>`;
            }).join('');

            const std = poly(items.map(() => 85), true);
            const actual = poly(items.map(it => it.value), true);

            const labels = items.map((it, i) => {
                const p = polar(i, 1.15);
                const anchor = p.x < center - 6 ? 'end' : (p.x > center + 6 ? 'start' : 'middle');
                const isActive = it.key === activeKey;
                const fill = isActive ? 'rgba(108,93,211,0.95)' : 'rgba(0,0,0,0.65)';
                return `<text data-dim="${it.key}" x="${p.x.toFixed(1)}" y="${p.y.toFixed(1)}" text-anchor="${anchor}" font-size="11" fill="${fill}" style="cursor:pointer;">${safeText(it.name)}</text>`;
            }).join('');

            const points = items.map((it, i) => {
                const p = polar(i, 1);
                const isActive = it.key === activeKey;
                const dotFill = isActive ? 'rgba(108,93,211,0.95)' : 'rgba(0,0,0,0.25)';
                return `
                    <circle cx="${p.x.toFixed(1)}" cy="${p.y.toFixed(1)}" r="4" fill="${dotFill}"/>
                    <circle data-dim="${it.key}" cx="${p.x.toFixed(1)}" cy="${p.y.toFixed(1)}" r="14" fill="transparent" style="cursor:pointer;"/>
                `;
            }).join('');

            return `
                <svg width="${size}" height="${size}" viewBox="0 0 ${size} ${size}">
                    ${grid}
                    ${axes}
                    <polygon points="${std}" fill="rgba(0,0,0,0.03)" stroke="rgba(0,0,0,0.20)" stroke-dasharray="4,4"/>
                    <polygon points="${actual}" fill="rgba(108,93,211,0.18)" stroke="rgba(108,93,211,0.65)" stroke-width="2"/>
                    ${points}
                    ${labels}
                </svg>
            `;
        };

        const errors = Array.from({ length: 6 }).map((_, i) => {
            const types = ['single', 'multi', 'judge', 'blank', 'essay'];
            const type = types[Math.floor(rand2() * types.length)];
            const stems = [
                '请解释并发与并行的区别，并举例说明。',
                '以下关于数据库索引的描述，哪些是正确的？',
                '判断：在 HTTPS 中，数据传输全程都经过加密。',
                '填空：在浏览器端持久化存储的一种方式是 ____ 。',
                '给出一个可扩展的系统设计思路，并说明权衡点。'
            ];
            const dim = dims[Math.floor(rand2() * dims.length)];
            const tags = [
                dim.points[Math.floor(rand2() * dim.points.length)]?.name || dim.name,
                dim.points[Math.floor(rand2() * dim.points.length)]?.name || dim.name
            ].filter(Boolean).slice(0, 2);
            const weak = rand2() > 0.45;
            return {
                id: `e-${i}-${Math.floor(rand2() * 10000)}`,
                type,
                weak,
                stem: stems[i % stems.length],
                tags,
                userAnswer: ['A', 'B', 'C', 'D', '略'][Math.floor(rand2() * 5)],
                correctAnswer: ['A', 'B', 'C', 'D', '参考要点'][Math.floor(rand2() * 5)],
                explain: '建议先回到概念定义与边界条件，再用具体场景验证你的结论。',
                hint: 'AI 点拨：把“结论”拆成 2-3 个可验证的子观点，会更不容易漏项。'
            };
        });

        const css = `
            :root{--border:#e8e8e8;--text:#111;--sub:#666;--bg:#f6f7fb;--primary:#6c5dd3}
            body{font-family:Arial,Helvetica,"Microsoft YaHei",sans-serif;margin:0;color:var(--text);background:var(--bg)}
            .wrap{max-width:1100px;margin:0 auto;padding:18px}
            .paper-report{display:flex;flex-direction:column;gap:14px}
            .paper-report-header{display:flex;justify-content:space-between;align-items:flex-start;gap:12px}
            .paper-report-title{font-size:18px;font-weight:900}
            .paper-report-sub{font-size:12px;color:var(--sub);margin-top:4px}
            .paper-report-card{background:#fff;border:1px solid var(--border);border-radius:14px;padding:14px;box-shadow:0 10px 26px rgba(8,16,50,.05)}
            .paper-report-card-title{font-size:14px;font-weight:900;margin-bottom:12px}
            .paper-report-ai{border:1px solid rgba(51,156,255,.20);background:rgba(51,156,255,.06);border-radius:14px;padding:12px 14px}
            .paper-report-ai-head{display:inline-flex;align-items:center;gap:8px;font-weight:900;color:#1677ff;margin-bottom:8px}
            .paper-report-ai-body{font-size:13px;line-height:1.7;white-space:pre-wrap}
            .paper-report-core{display:grid;grid-template-columns:320px minmax(0,1fr);gap:14px;align-items:start}
            .paper-report-block-title{font-size:13px;font-weight:900;margin-bottom:10px}
            .paper-report-radar-shell{border:1px solid var(--border);border-radius:14px;padding:12px;background:#fafafa;display:flex;align-items:center;justify-content:center}
            .paper-report-dim-title{font-size:12px;color:var(--sub);margin-bottom:10px}
            .paper-report-bar{display:grid;grid-template-columns:120px 1fr 50px;gap:10px;align-items:center;font-size:12px;margin-bottom:10px}
            .paper-report-bar .name{color:var(--sub);overflow:hidden;text-overflow:ellipsis;white-space:nowrap}
            .paper-report-bar .track{height:10px;border-radius:999px;background:#f2f2f2;border:1px solid var(--border);overflow:hidden}
            .paper-report-bar .fill{height:100%;width:0%;background:var(--primary)}
            .paper-report-bar .val{text-align:right;font-weight:800}
            .paper-report-tags{display:flex;flex-wrap:wrap;gap:8px;margin-top:12px}
            .paper-report-tag{font-size:12px;padding:4px 10px;border-radius:999px;border:1px solid var(--border);background:#fff}
            .paper-report-tag.weak{border-color:rgba(245,34,45,.25);background:rgba(245,34,45,.06);color:#cf1322}
            .paper-report-tag.strong{border-color:rgba(82,196,26,.30);background:rgba(82,196,26,.08);color:#389e0d}
            .paper-report-filter{margin-bottom:12px;max-width:260px}
            select{height:34px;border-radius:10px;border:1px solid rgba(0,0,0,.10);padding:0 10px;font-size:13px}
            .paper-report-error{border:1px solid var(--border);border-radius:14px;padding:12px;background:#fff;margin-bottom:10px}
            .paper-report-error-head{display:flex;justify-content:space-between;gap:12px;cursor:pointer}
            .paper-report-error-head .left{display:flex;align-items:center;gap:10px;min-width:0}
            .paper-report-error-head .flag{width:20px;height:20px;border-radius:6px;display:inline-flex;align-items:center;justify-content:center;font-weight:900;font-size:12px;background:rgba(245,34,45,.10);color:#cf1322;flex:0 0 auto}
            .paper-report-error-head .title{font-size:13px;font-weight:900;overflow:hidden;text-overflow:ellipsis;white-space:nowrap}
            .paper-report-error-head .meta{font-size:12px;color:var(--sub);flex:0 0 auto}
            .paper-report-error-tags{display:flex;flex-wrap:wrap;gap:8px;margin-top:10px}
            .paper-report-error-body{display:none;margin-top:10px;border-top:1px dashed var(--border);padding-top:10px;font-size:13px;line-height:1.7;white-space:pre-wrap}
            .paper-report-error.expanded .paper-report-error-body{display:block}
            .paper-report-plan{display:grid;grid-template-columns:1fr 320px;gap:14px;align-items:start}
            .paper-report-step{border:1px solid var(--border);border-radius:14px;padding:12px;background:#fafafa;margin-bottom:10px}
            .paper-report-step .t{font-weight:900;margin-bottom:6px}
            .paper-report-step .d{font-size:13px;color:var(--sub);line-height:1.6}
            .paper-report-resource{border:1px solid var(--border);border-radius:14px;padding:12px;background:#fff;margin-bottom:10px}
            .paper-report-resource .t{font-weight:900;margin-bottom:6px}
            .paper-report-resource .d{font-size:13px;color:var(--sub);line-height:1.6}
            @media(max-width:980px){.paper-report-core{grid-template-columns:1fr}.paper-report-plan{grid-template-columns:1fr}}
        `;

        const dimsForRadar = dims.map(d => ({ key: d.key, name: d.name, value: d.value }));
        const radarSvg = makeRadarSvg(dimsForRadar, 'tools');
        const adviceText = adviceLines && adviceLines.length ? adviceLines.join('\n') : '';

        return `<!DOCTYPE html>
<html lang="zh-CN">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>${safeText(testName)} - 测评报告</title>
<meta name="report-version" content="mc-v2">
<style>${css}</style>
</head>
<body>
<div class="wrap">
  <div class="paper-report" id="paper-report">
    <div class="paper-report-header">
      <div>
        <div class="paper-report-title">${safeText(schoolName)} · 测评报告</div>
        <div class="paper-report-sub">${safeText(testName)} · ${safeText(studentName)} · 得分 ${safeText(score)}/${safeText(totalScore)} · ${safeText(completedAt)}</div>
      </div>
    </div>

    <section class="paper-report-card">
      <div class="paper-report-card-title">AI 综合点评</div>
      <div class="paper-report-ai">
        <div class="paper-report-ai-head">职业规划与补短板建议</div>
        <div class="paper-report-ai-body">${safeText(adviceText)}</div>
      </div>
    </section>

    <section class="paper-report-card">
      <div class="paper-report-card-title">核心画像</div>
      <div class="paper-report-core">
        <div>
          <div class="paper-report-block-title">人岗匹配雷达图</div>
          <div class="paper-report-radar-shell" id="paper-report-radar">${radarSvg}</div>
        </div>
        <div>
          <div class="paper-report-block-title">能力维度详解</div>
          <div class="paper-report-dim-title" id="paper-report-dim-title">当前维度：工具要求（点击雷达图切换）</div>
          <div id="paper-report-bars"></div>
          <div class="paper-report-tags" id="paper-report-tags"></div>
        </div>
      </div>
    </section>

    <section class="paper-report-card">
      <div class="paper-report-card-title">错题复盘</div>
      <div class="paper-report-filter">
        <select id="paper-report-error-filter">
          <option value="all">全部错题</option>
          <option value="weak">只看未达标</option>
          <option value="single">单选题</option>
          <option value="multi">多选题</option>
          <option value="judge">判断题</option>
          <option value="blank">填空题</option>
          <option value="essay">问答题</option>
        </select>
      </div>
      <div id="paper-report-error-list"></div>
    </section>

    <section class="paper-report-card">
      <div class="paper-report-card-title">行动建议</div>
      <div class="paper-report-plan">
        <div>
          <div class="paper-report-block-title">成长路径建议</div>
          <div id="paper-report-timeline"></div>
        </div>
        <div>
          <div class="paper-report-block-title">资源推荐</div>
          <div id="paper-report-resources"></div>
        </div>
      </div>
    </section>
  </div>
</div>

<script>
(() => {
  const dims = ${JSON.stringify(dims)};
  const errors = ${JSON.stringify(errors)};
  const barsEl = document.getElementById('paper-report-bars');
  const tagsEl = document.getElementById('paper-report-tags');
  const dimTitleEl = document.getElementById('paper-report-dim-title');
  const radarWrap = document.getElementById('paper-report-radar');
  const listEl = document.getElementById('paper-report-error-list');
  const filterEl = document.getElementById('paper-report-error-filter');

  const renderBars = (key) => {
    const dim = dims.find(d => d.key === key) || dims[0];
    if (!dim) return;
    if (dimTitleEl) dimTitleEl.textContent = '当前维度：' + dim.name + '（点击雷达图切换）';
    if (barsEl) {
      barsEl.innerHTML = (dim.points || []).map(p => (
        '<div class="paper-report-bar">' +
          '<div class="name" title="' + p.name + '">' + p.name + '</div>' +
          '<div class="track"><div class="fill" style="width:' + p.value + '%"></div></div>' +
          '<div class="val">' + p.value + '%</div>' +
        '</div>'
      )).join('');
    }
    if (tagsEl) {
      const points = (dim.points || []).slice().sort((a,b) => b.value - a.value);
      const top = points.slice(0,2);
      const bottom = points.slice(-2).reverse();
      tagsEl.innerHTML = top.map(p => '<span class="paper-report-tag strong">优势：' + p.name + '</span>').join('') +
        bottom.map(p => '<span class="paper-report-tag weak">需加强：' + p.name + '</span>').join('');
    }
  };

  const renderErrors = () => {
    if (!listEl) return;
    const key = filterEl ? filterEl.value : 'all';
    const filtered = errors.filter(e => {
      if (key === 'all') return true;
      if (key === 'weak') return !!e.weak;
      return e.type === key;
    });
    listEl.innerHTML = filtered.map((e, idx) => (
      '<div class="paper-report-error" data-id="' + e.id + '">' +
        '<div class="paper-report-error-head">' +
          '<div class="left">' +
            '<span class="flag">错</span>' +
            '<span class="title" title="' + e.stem + '">' + e.stem + '</span>' +
          '</div>' +
          '<div class="meta">' + e.type + ' · #' + (idx + 1) + '</div>' +
        '</div>' +
        '<div class="paper-report-error-tags">' +
          (e.tags || []).map(t => '<span class="paper-report-tag ' + (e.weak ? 'weak' : 'strong') + '">' + t + '</span>').join('') +
        '</div>' +
        '<div class="paper-report-error-body">' +
          '用户答案：' + e.userAnswer + '\\n' +
          '正确答案：' + e.correctAnswer + '\\n\\n' +
          '解析：' + e.explain + '\\n\\n' +
          e.hint +
        '</div>' +
      '</div>'
    )).join('');
    Array.from(listEl.querySelectorAll('.paper-report-error')).forEach(card => {
      const head = card.querySelector('.paper-report-error-head');
      if (!head) return;
      head.addEventListener('click', () => card.classList.toggle('expanded'));
    });
  };

  const timelineEl = document.getElementById('paper-report-timeline');
  if (timelineEl) {
    timelineEl.innerHTML = [
      { t: '第一步：复习薄弱知识点', d: '聚焦短板能力，建立清单并按场景复盘。' },
      { t: '第二步：完成专项练习', d: '按错题→同类题→变式题推进，形成错题本。' },
      { t: '第三步：阶段性复测', d: '建议 7 天后复测，对比提升并调整学习策略。' }
    ].map(s => (
      '<div class="paper-report-step"><div class="t">' + s.t + '</div><div class="d">' + s.d + '</div></div>'
    )).join('');
  }

  const resEl = document.getElementById('paper-report-resources');
  if (resEl) {
    resEl.innerHTML = [
      { t: '推荐课程：核心知识梳理', d: '覆盖基础概念与常见题型陷阱，适合快速补齐短板。' },
      { t: '推荐文章：高频错题复盘方法', d: '从“错因→知识点→再练”建立可复用的复盘流程。' },
      { t: '推荐题库：专项练习合集', d: '按能力点拆分训练，支持重复练习与错题归档。' }
    ].map(r => (
      '<div class="paper-report-resource"><div class="t">' + r.t + '</div><div class="d">' + r.d + '</div></div>'
    )).join('');
  }

  filterEl && filterEl.addEventListener('change', renderErrors);
  renderBars('tools');
  renderErrors();

  if (radarWrap) {
    radarWrap.addEventListener('click', (e) => {
      let el = e.target;
      let key = '';
      while (el && el !== radarWrap) {
        if (el.getAttribute) {
          key = el.getAttribute('data-dim') || '';
          if (key) break;
        }
        el = el.parentNode;
      }
      if (!key) return;
      renderBars(key);
      const labels = radarWrap.querySelectorAll('text[data-dim]');
      labels.forEach(t => t.setAttribute('fill', t.getAttribute('data-dim') === key ? 'rgba(108,93,211,0.95)' : 'rgba(0,0,0,0.65)'));
    });
  }
})();
</script>
</body>
</html>`;
    };

    const downloadTextFile = (content, filename, mime = 'text/html;charset=utf-8') => {
        try {
            const blob = new Blob([content], { type: mime });
            const url = URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = url;
            a.download = filename;
            document.body.appendChild(a);
            a.click();
            a.remove();
            setTimeout(() => URL.revokeObjectURL(url), 1000);
        } catch {
        }
    };

    const openSubmittedModal = (message) => {
        if (submitMsgEl) submitMsgEl.textContent = message;
        if (submitModal) {
            submitModal.classList.add('open');
            submitModal.setAttribute('aria-hidden', 'false');
        }
    };

    const closeSubmittedModal = () => {
        submitModal?.classList.remove('open');
        submitModal?.setAttribute('aria-hidden', 'true');
    };

    submitCloseBtn?.addEventListener('click', closeSubmittedModal);
    submitModal?.addEventListener('click', (e) => {
        if (e.target === submitModal) closeSubmittedModal();
    });

    const escapeHtml = (s) => safe(s).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;').replace(/'/g, '&#39;');

    const kindLabel = (k) => {
        const map = { single: '单选题', multi: '多选题', judge: '判断题', blank: '填空题', essay: '问答题' };
        return map[String(k || '')] || '题目';
    };

    const isAnswered = (q) => {
        const a = state.answers[q.id];
        if (q.kind === 'single' || q.kind === 'judge') return typeof a === 'number' && Number.isFinite(a);
        if (q.kind === 'multi') return Array.isArray(a) && a.length > 0;
        if (q.kind === 'blank') return String(a ?? '').trim().length > 0;
        if (q.kind === 'essay') return String(a ?? '').trim().length > 0;
        return a != null;
    };

    const setActive = (qid) => {
        const id = String(qid || '').trim();
        if (!id) return;
        state.activeQid = id;
        Array.from(sheetEl?.querySelectorAll?.('.mc-run-sheet-btn') || []).forEach(b => {
            b.classList.toggle('active', String(b.getAttribute('data-qid') || '') === id);
        });
    };

    const getActiveIdx = () => {
        const id = String(state.activeQid || '').trim();
        const idx = questionBank.findIndex(q => String(q?.id || '') === id);
        return idx >= 0 ? idx : 0;
    };

    const setActiveIdx = (idx) => {
        const i = Math.max(0, Math.min(questionBank.length - 1, Number(idx) || 0));
        const q = questionBank[i];
        if (q) setActive(String(q.id || ''));
    };

    const renderSheet = () => {
        if (!sheetEl) return;
        const order = ['单选题', '多选题', '判断题', '填空题', '问答题', '材料题'];
        const groups = new Map();
        questionBank.forEach((q, idx) => {
            const label = String(q.typeLabel || kindLabel(q.kind) || '题目');
            if (!groups.has(label)) groups.set(label, []);
            groups.get(label).push({ q, idx });
        });
        const labels = Array.from(groups.keys()).sort((a, b) => {
            const ai = order.indexOf(a);
            const bi = order.indexOf(b);
            if (ai === -1 && bi === -1) return a.localeCompare(b, 'zh');
            if (ai === -1) return 1;
            if (bi === -1) return -1;
            return ai - bi;
        });
        sheetEl.innerHTML = labels.map(label => {
            const items = groups.get(label) || [];
            return `
                <div class="mc-run-sheet-sec">
                    <div class="mc-run-sheet-sec-title">${escapeHtml(label)}<span style="font-weight:900;color:rgba(17,17,17,.45);">(${items.length})</span></div>
                    <div class="mc-run-sheet-grid">
                        ${items.map(({ q, idx }) => `
                            <button class="mc-run-sheet-btn ${isAnswered(q) ? 'answered' : ''} ${String(q.id || '') === String(state.activeQid || '') ? 'active' : ''}" type="button" data-qid="${escapeHtml(q.id)}" title="第 ${idx + 1} 题">
                                ${idx + 1}
                            </button>
                        `).join('')}
                    </div>
                </div>
            `;
        }).join('');
    };

    const renderAttachListInto = (qid, listNode) => {
        if (!listNode || !window.AttachmentUtils) return;
        const list = window.AttachmentUtils.getAttachments({ attemptKey, questionId: qid });
        listNode.innerHTML = list.map(it => `
            <div class="mc-run-attach-item">
                <div class="meta">
                    <div class="name">${escapeHtml(it?.name || '')}</div>
                    <div class="sub">${escapeHtml(String(it?.ext || '').toUpperCase())} · ${escapeHtml(window.AttachmentUtils.formatSize(it?.size || 0))}</div>
                </div>
                <div class="actions">
                    <button class="mc-run-btn" type="button" data-mc-att-open="${escapeHtml(it?.id || '')}" data-mc-att-q="${escapeHtml(qid)}">查看</button>
                    <button class="mc-run-btn" type="button" data-mc-att-remove="${escapeHtml(it?.id || '')}" data-mc-att-q="${escapeHtml(qid)}">删除</button>
                </div>
            </div>
        `).join('');
    };

    const renderQuestion = () => {
        if (!listEl) return;
        const accept = '.doc,.docx,.pdf,.xls,.xlsx,.ppt,.pptx,.png,.jpg,.jpeg,.gif,.webp';
        const idx = getActiveIdx();
        const q = questionBank[idx];
        if (!q) {
            listEl.innerHTML = '';
            return;
        }
        const qid = String(q.id || '');
        const tag = q.typeLabel || kindLabel(q.kind);
        const stem = escapeHtml(q.text || '');
        const withImage = q.withImage ? `<div class="mc-run-media" style="height:180px;margin-top:12px;display:flex;">${makeImageSvg()}</div>` : '';

        const body = (() => {
                if (q.kind === 'essay') {
                    const cur = escapeHtml(String(state.answers[qid] ?? ''));
                    const attach = (q.allowAttachmentUpload === true && window.AttachmentUtils)
                        ? `
                            <div class="mc-run-attach" data-mc-att-wrap="1" data-qid="${escapeHtml(qid)}">
                                <div class="mc-run-attach-head">
                                    <div class="mc-run-attach-title">附件上传</div>
                                    <button class="mc-run-btn" type="button" data-mc-att-upload="${escapeHtml(qid)}">上传附件</button>
                                    <input type="file" data-mc-att-input="${escapeHtml(qid)}" accept="${accept}" multiple style="display:none">
                                </div>
                                <div class="mc-run-attach-drop" data-mc-att-drop="${escapeHtml(qid)}">拖拽文件到此处，或点击“上传附件”选择文件</div>
                                <div class="mc-run-attach-tip">支持：word / 图片 / pdf / excel / ppt；单个文件不超过 20MB；最多上传 3 个。</div>
                                <div class="mc-run-attach-list" data-mc-att-list="${escapeHtml(qid)}"></div>
                            </div>
                        `
                        : '';
                    return `
                        <div class="mc-q-body">
                            <textarea class="form-textarea" data-mc-essay="${escapeHtml(qid)}" placeholder="请输入作答内容..." style="min-height:140px;line-height:1.6;">${cur}</textarea>
                            ${attach}
                        </div>
                    `;
                }
                if (q.kind === 'blank') {
                    const cur = escapeHtml(String(state.answers[qid] ?? ''));
                    return `
                        <div class="mc-q-body">
                            <input class="form-input" data-mc-blank="${escapeHtml(qid)}" type="text" placeholder="请输入答案..." value="${cur}">
                        </div>
                    `;
                }
                if (q.kind === 'multi') {
                    const cur = new Set(Array.isArray(state.answers[qid]) ? state.answers[qid].map(Number) : []);
                    const opts = (Array.isArray(q.options) ? q.options : []).map((opt, i) => {
                        const checked = cur.has(i);
                        return `
                            <label class="mc-run-opt ${checked ? 'selected' : ''}" data-mc-opt="${escapeHtml(qid)}">
                                <input type="checkbox" ${checked ? 'checked' : ''} data-mc-multi="${escapeHtml(qid)}" data-idx="${i}">
                                <div class="label">${escapeHtml(opt.label)}</div>
                                <div class="text">${escapeHtml(opt.text)}</div>
                            </label>
                        `;
                    }).join('');
                    return `<div class="mc-q-body">${opts}</div>`;
                }
                const selected = state.answers[qid];
                const opts = (Array.isArray(q.options) ? q.options : []).map((opt, i) => {
                    const checked = typeof selected === 'number' && selected === i;
                    return `
                        <label class="mc-run-opt ${checked ? 'selected' : ''}" data-mc-opt="${escapeHtml(qid)}">
                            <input type="radio" name="ans-${escapeHtml(qid)}" ${checked ? 'checked' : ''} data-mc-single="${escapeHtml(qid)}" data-idx="${i}">
                            <div class="label">${escapeHtml(opt.label)}</div>
                            <div class="text">${escapeHtml(opt.text)}</div>
                        </label>
                    `;
                }).join('');
                return `<div class="mc-q-body">${opts}</div>`;
        })();

        listEl.innerHTML = `
            <section class="mc-q-card" id="mc-q-${escapeHtml(qid)}" data-qid="${escapeHtml(qid)}">
                <div class="mc-q-head">
                    <div class="mc-q-left">
                        <div class="mc-q-no">${idx + 1}.</div>
                        <div class="mc-q-stem">${stem}</div>
                    </div>
                    <div class="mc-q-tag">${escapeHtml(tag)}</div>
                </div>
                ${withImage}
                ${body}
            </section>
        `;

        const listNode = listEl.querySelector('[data-mc-att-list]');
        if (listNode) renderAttachListInto(qid, listNode);
    };

    const updateMeta = () => {
        const idx = getActiveIdx();
        if (progressMetaEl) progressMetaEl.textContent = `第 ${idx + 1}/${questionBank.length} 题`;
        if (prevBtn) prevBtn.disabled = idx <= 0;
        if (nextBtn) nextBtn.disabled = idx >= questionBank.length - 1;
    };

    const syncTip = () => {
        if (!tipEl) return;
        tipEl.textContent = '';
    };

    const renderAll = () => {
        if (!state.activeQid) state.activeQid = String(questionBank[0]?.id || '');
        updateMeta();
        renderQuestion();
        renderSheet();
        syncTip();
        setActive(state.activeQid);
    };

    const computeScore = () => {
        if (testType === 'personality') {
            const answered = Object.keys(state.answers).length;
            const base = 60 + Math.round(rand() * 30);
            const bonus = Math.round((answered / questionBank.length) * 10);
            return clamp(base + bonus, 40, totalScore);
        }
        let correct = 0;
        questionBank.forEach(q => {
            const a = state.answers[q.id];
            if (typeof q.correctIndex === 'number' && typeof a === 'number' && a === q.correctIndex) correct++;
        });
        const ratio = questionBank.length ? correct / questionBank.length : 0;
        return clamp(Math.round(ratio * totalScore), 0, totalScore);
    };

    let submitted = false;
    let reportReady = false;

    backDiagnosisLink?.addEventListener('click', (e) => {
        if (!reportReady) {
            e.preventDefault();
        }
    });

    const submit = () => {
        if (submitted) return;
        submitted = true;

        submitBtn && (submitBtn.disabled = true);
        prevBtn && (prevBtn.disabled = true);
        nextBtn && (nextBtn.disabled = true);
        Array.from(sheetEl?.querySelectorAll?.('button') || []).forEach(b => (b.disabled = true));
        Array.from(listEl?.querySelectorAll?.('input, textarea, button') || []).forEach(el => {
            if (el && el !== submitBtn) el.disabled = true;
        });

        openSubmittedModal('已提交，正在计算成绩…');

        if (assessmentId) {
            const responses = questionBank.map(q => {
                const qid = String(q?.id || '');
                if (!qid) return null;
                const a = state.answers[qid];
                let value = '';
                if (q.kind === 'single' || q.kind === 'judge') {
                    const idx = typeof a === 'number' ? a : -1;
                    const opt = Array.isArray(q.options) ? q.options[idx] : null;
                    value = opt ? String((state.isPersonalityPaper ? opt.text : opt.label) || '') : '';
                } else if (q.kind === 'multi') {
                    const picked = Array.isArray(a) ? a : [];
                    const vals = picked
                        .map(i => state.isPersonalityPaper ? q.options?.[i]?.text : q.options?.[i]?.label)
                        .filter(Boolean);
                    value = vals.join(',');
                } else if (q.kind === 'blank' || q.kind === 'essay') {
                    value = String(a ?? '').trim();
                }
                return { questionId: qid, value };
            }).filter(Boolean);

            apiRequest(`/api/assessments/${encodeURIComponent(String(assessmentId))}/attempts`, {
                method: 'POST',
                body: JSON.stringify({
                    userId: String(userId || 'stu-001'),
                    responses
                })
            })
                .then((r) => {
                    reportReady = true;
                    const needMarking = r?.needMarking === true;
                    const objRaw = r?.objectiveScore;
                    const totalRaw = r?.totalScore;
                    const hasScore = objRaw != null || totalRaw != null;
                    const obj = Number(objRaw || 0);
                    const total = Number(totalRaw || obj);
                    const msg = !hasScore
                        ? (String(viewPolicy || '') === 'never' ? '已提交：成绩不允许查看。' : '已提交：成绩待公布。')
                        : (needMarking
                            ? `已提交：客观题 ${obj} 分${totalRaw == null ? '，总分待阅卷/公布。' : `，总分暂定 ${total} 分（含主观题待阅卷）。`}`
                            : `已提交：客观题 ${obj} 分，总分 ${total} 分。`);
                    if (submitMsgEl) submitMsgEl.textContent = msg;
                })
                .catch((e) => {
                    reportReady = true;
                    if (submitMsgEl) submitMsgEl.textContent = `提交失败：${e?.message || e}`;
                });
            return;
        }

        const score = computeScore();
        const completedAt = new Date().toISOString().slice(0, 16).replace('T', ' ');
        const adviceLines = [
            `职业规划建议：以 ${testName} 的岗位要求为参照，优先明确你希望承担的角色（执行/协作/带教），再补齐对应能力。`,
            `补短板建议：把弱项拆成“知识点清单 + 典型场景 + 练习题 + 复盘记录”，按周循环推进。`,
            `行动节奏：每周 3 次专项练习 + 1 次复盘总结 + 1 次小项目/任务验证，4 周后复测对比提升。`
        ];
        const reportHtml = buildReportHtml({
            schoolName: '学校',
            testName,
            studentName,
            score,
            totalScore,
            completedAt,
            adviceLines
        });
        const result = {
            testType,
            testId: testId || testName,
            testName,
            studentName,
            score,
            totalScore,
            completedAt,
            submittedAt: completedAt,
            questions: Array.isArray(questionBank) ? questionBank.map(q => ({ ...q })) : [],
            answers: { ...(state.answers || {}) },
            reportHtml
        };

        setTimeout(() => {
            saveResult(testType, testId || testName, result);
            reportReady = true;
            if (submitMsgEl) submitMsgEl.textContent = '已提交，报告正在生成中，请返回测评中心查看报告。';
        }, 1000);
    };

    const updateSheetItem = (qid) => {
        const id = String(qid || '').trim();
        if (!id || !sheetEl) return;
        const btn = sheetEl.querySelector(`.mc-run-sheet-btn[data-qid="${CSS.escape(id)}"]`);
        const q = questionBank.find(x => String(x?.id || '') === id);
        if (btn && q) btn.classList.toggle('answered', isAnswered(q));
    };

    sheetEl?.addEventListener('click', (e) => {
        const btn = e.target?.closest?.('.mc-run-sheet-btn[data-qid]');
        if (!btn) return;
        const qid = String(btn.getAttribute('data-qid') || '');
        if (!qid) return;
        setActive(qid);
        updateMeta();
        renderQuestion();
    });

    listEl?.addEventListener('click', (e) => {
        const card = e.target?.closest?.('.mc-q-card[data-qid]');
        const qid = String(card?.getAttribute('data-qid') || '');
        if (qid) setActive(qid);

        const up = e.target?.closest?.('[data-mc-att-upload]');
        if (up) {
            const id = String(up.getAttribute('data-mc-att-upload') || '');
            const input = listEl.querySelector(`input[type="file"][data-mc-att-input="${CSS.escape(id)}"]`);
            input?.click?.();
            return;
        }
        const openBtn = e.target?.closest?.('[data-mc-att-open]');
        if (openBtn && window.AttachmentUtils) {
            const fid = String(openBtn.getAttribute('data-mc-att-open') || '');
            const id = String(openBtn.getAttribute('data-mc-att-q') || '');
            const res = window.AttachmentUtils.openFile({ attemptKey, questionId: id, fileId: fid });
            if (!res.ok && tipEl) tipEl.textContent = '附件内容仅在本次页面会话中可预览';
            return;
        }
        const rmBtn = e.target?.closest?.('[data-mc-att-remove]');
        if (rmBtn && window.AttachmentUtils) {
            const fid = String(rmBtn.getAttribute('data-mc-att-remove') || '');
            const id = String(rmBtn.getAttribute('data-mc-att-q') || '');
            window.AttachmentUtils.removeFile({ attemptKey, questionId: id, fileId: fid });
            const listNode = listEl.querySelector(`[data-mc-att-list="${CSS.escape(id)}"]`);
            renderAttachListInto(id, listNode);
            return;
        }
    });

    listEl?.addEventListener('change', (e) => {
        const single = e.target?.closest?.('input[type="radio"][data-mc-single][data-idx]');
        if (single) {
            const qid = String(single.getAttribute('data-mc-single') || '');
            const idx = Number(single.getAttribute('data-idx'));
            if (qid && Number.isFinite(idx)) {
                state.answers[qid] = idx;
                Array.from(listEl.querySelectorAll(`input[type="radio"][data-mc-single="${CSS.escape(qid)}"]`)).forEach(r => {
                    const lbl = r.closest?.('.mc-run-opt');
                    if (lbl) lbl.classList.toggle('selected', r.checked);
                });
                updateSheetItem(qid);
                syncTip();
            }
            return;
        }
        const multi = e.target?.closest?.('input[type="checkbox"][data-mc-multi][data-idx]');
        if (multi) {
            const qid = String(multi.getAttribute('data-mc-multi') || '');
            const boxes = Array.from(listEl.querySelectorAll(`input[type="checkbox"][data-mc-multi="${CSS.escape(qid)}"][data-idx]`));
            const picked = boxes.filter(b => b.checked).map(b => Number(b.getAttribute('data-idx'))).filter(Number.isFinite);
            state.answers[qid] = picked;
            boxes.forEach(b => {
                const lbl = b.closest?.('.mc-run-opt');
                if (lbl) lbl.classList.toggle('selected', b.checked);
            });
            updateSheetItem(qid);
            syncTip();
            return;
        }
        const fileInput = e.target?.closest?.('input[type="file"][data-mc-att-input]');
        if (fileInput && window.AttachmentUtils) {
            const qid = String(fileInput.getAttribute('data-mc-att-input') || '');
            const r = window.AttachmentUtils.addFiles({ attemptKey, questionId: qid, files: fileInput.files });
            if (!r.ok && tipEl) tipEl.textContent = (r.errors || []).join('\n') || '上传失败';
            if (r.ok && tipEl) tipEl.textContent = '';
            const listNode = listEl.querySelector(`[data-mc-att-list="${CSS.escape(qid)}"]`);
            renderAttachListInto(qid, listNode);
            fileInput.value = '';
        }
    });

    listEl?.addEventListener('input', (e) => {
        const blank = e.target?.closest?.('input[data-mc-blank]');
        if (blank) {
            const qid = String(blank.getAttribute('data-mc-blank') || '');
            state.answers[qid] = String(blank.value || '');
            updateSheetItem(qid);
            syncTip();
            return;
        }
        const essay = e.target?.closest?.('textarea[data-mc-essay]');
        if (essay) {
            const qid = String(essay.getAttribute('data-mc-essay') || '');
            state.answers[qid] = String(essay.value || '');
            updateSheetItem(qid);
            syncTip();
        }
    });

    listEl?.addEventListener('dragover', (e) => {
        const drop = e.target?.closest?.('[data-mc-att-drop]');
        if (!drop) return;
        e.preventDefault();
        drop.classList.add('dragover');
    });
    listEl?.addEventListener('dragleave', (e) => {
        const drop = e.target?.closest?.('[data-mc-att-drop]');
        if (!drop) return;
        drop.classList.remove('dragover');
    });
    listEl?.addEventListener('drop', (e) => {
        const drop = e.target?.closest?.('[data-mc-att-drop]');
        if (!drop || !window.AttachmentUtils) return;
        e.preventDefault();
        drop.classList.remove('dragover');
        const qid = String(drop.getAttribute('data-mc-att-drop') || '');
        const r = window.AttachmentUtils.addFiles({ attemptKey, questionId: qid, files: e.dataTransfer?.files });
        if (!r.ok && tipEl) tipEl.textContent = (r.errors || []).join('\n') || '上传失败';
        if (r.ok && tipEl) tipEl.textContent = '';
        const listNode = listEl.querySelector(`[data-mc-att-list="${CSS.escape(qid)}"]`);
        renderAttachListInto(qid, listNode);
    });

    submitBtn?.addEventListener('click', () => {
        submit();
    });

    prevBtn?.addEventListener('click', () => {
        const idx = getActiveIdx();
        if (idx > 0) {
            setActiveIdx(idx - 1);
            updateMeta();
            renderQuestion();
            renderSheet();
        }
    });
    nextBtn?.addEventListener('click', () => {
        const idx = getActiveIdx();
        if (idx < questionBank.length - 1) {
            setActiveIdx(idx + 1);
            updateMeta();
            renderQuestion();
            renderSheet();
        }
    });

    const timer = setInterval(() => {
        const left = deadline - (Date.now() + serverOffsetMs);
        if (timeEl) timeEl.textContent = formatTime(left);
        if (left <= 0) {
            clearInterval(timer);
            submit();
        }
    }, 250);

    if (assessmentId) {
        Promise.all([
            apiRequest(`/api/assessments/${encodeURIComponent(String(assessmentId))}/run-config`).catch(() => null),
            apiRequest(`/api/assessments/${encodeURIComponent(String(assessmentId))}/paper`)
        ]).then(([cfg, mp]) => {
            const name = String(testName || '在线测评');
            if (titleEl) titleEl.textContent = name;
            document.title = `${name} - 在线测评`;
            if (cfg) {
                viewPolicy = String(cfg.viewPolicy || 'after_publish');
                const serverNowMs = parseServerTimeMs(cfg.serverNow);
                if (Number.isFinite(serverNowMs)) serverOffsetMs = serverNowMs - Date.now();
                const endMs = parseServerTimeMs(cfg.endAt);
                if (Number.isFinite(endMs)) deadline = endMs;
            }
            const isPersonalityPaper = Array.isArray(mp?.questions) && mp.questions.some(q => q && q.hollandDim);
            questionBank = markingPaperToRunQuestions(mp);
            state.isPersonalityPaper = isPersonalityPaper;
            state.answers = {};
            state.activeQid = String(questionBank[0]?.id || '');
            renderAll();
        }).catch(() => renderAll());
    } else {
        renderAll();
    }
});
