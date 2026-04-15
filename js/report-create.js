(() => {
    const STORAGE_REPORTS = 'reportInstances:v1';
    const STORAGE_TEMPLATES = 'reportTemplates:v1';
    const STORAGE_BATCHES = 'reportBatches:v1';

    const $ = (sel) => document.querySelector(sel);
    const $$ = (sel) => Array.from(document.querySelectorAll(sel));

    const toast = (msg, type = 'info') => window.UiDialog?.toast?.(String(msg || ''), { type });

    // 需求文档 5.1.3.2-A1：报告创建页不再依赖 sessionStorage（清空 sessionStorage 仍可用）。
    // 说明：真实数据统一走后端接口；页面临时状态通过 URL 参数可恢复（避免刷新丢失关键选择）。
    const memStore = new Map();
    const loadJson = (key, fallback) => {
        try {
            const raw = memStore.get(String(key || ''));
            if (!raw) return fallback;
            return JSON.parse(String(raw));
        } catch {
            return fallback;
        }
    };

    const saveJson = (key, value) => {
        try {
            memStore.set(String(key || ''), JSON.stringify(value));
        } catch {
        }
    };

    const API_BASE = (location.protocol === 'file:' || location.origin === 'null') ? 'http://localhost:8080' : '';
    const API_CREDENTIALS = API_BASE ? 'omit' : 'include';
    const apiRequest = async (url, options) => {
        const tokenName = String(sessionStorage.getItem('tokenName') || 'satoken').trim() || 'satoken';
        const tokenValue = String(sessionStorage.getItem('tokenValue') || '').trim();
        const headers = { 'Content-Type': 'application/json' };
        if (tokenValue) headers[tokenName] = tokenValue;
        const res = await fetch(`${API_BASE}${url}`, {
            method: 'GET',
            credentials: API_CREDENTIALS,
            headers,
            ...(options || {})
        });
        const text = await res.text();
        let json;
        try { json = JSON.parse(text); } catch { json = null; }
        if (!res.ok) throw new Error(`HTTP ${res.status}`);
        if (json && typeof json === 'object' && Object.prototype.hasOwnProperty.call(json, 'code')) {
            if (json.code === 40100) {
                const u = `login.html?returnUrl=${encodeURIComponent(location.href)}`;
                window.location.replace(u);
                throw new Error('未登录');
            }
            if (json.code !== 0) throw new Error(String(json.message || '请求失败'));
            return json.data;
        }
        return json;
    };

    const getToday = () => {
        const d = new Date();
        const yyyy = d.getFullYear();
        const mm = String(d.getMonth() + 1).padStart(2, '0');
        const dd = String(d.getDate()).padStart(2, '0');
        return `${yyyy}-${mm}-${dd}`;
    };

    const typeLabel = (t) => {
        if (t === 'personality') return '性格测评';
        if (t === 'job') return '岗位技能测评';
        if (t === 'normal') return '常规测评';
        return '-';
    };

    const dimLabel = (d) => {
        if (d === 'personal') return '个人';
        if (d === 'group') return '群体';
        if (d === 'class') return '群体';
        if (d === 'grade') return '群体';
        return '-';
    };

    const getRole = () => window.FrontAuthz?.getRole?.() || 'teacher';

    const openModal = (id) => document.getElementById(id)?.classList.remove('hidden');
    const closeModal = (id) => document.getElementById(id)?.classList.add('hidden');

    const getTemplates = () => {
        const list = loadJson(STORAGE_TEMPLATES, []);
        return Array.isArray(list) ? list : [];
    };

    const loadTemplates = async () => {
        try {
            const list = await apiRequest('/api/report-templates');
            if (Array.isArray(list) && list.length) {
                saveJson(STORAGE_TEMPLATES, list);
                return list;
            }
        } catch {
        }
        seedTemplatesIfNeeded();
        ensureJobPersonalDefaultTemplateConfigured();
        ensureJobGroupDefaultTemplateConfigured();
        return getTemplates();
    };

    const getJobPersonalComponents = () => ([
        { id: 'cmp-header', defId: 'header', title: '报告头部信息', desc: '姓名 / 岗位 / 测评名称 / 测评时间 / 报告生成时间', theme: 'default', chart: 'auto', hidden: false },
        { id: 'cmp-fit', defId: 'jobFitGauge', title: '岗位胜任度', desc: '仪表盘展示岗位胜任度与维度得分', theme: 'default', chart: 'auto', hidden: false },
        { id: 'cmp-fit-rank', defId: 'jobFitRank', title: '岗位胜任排名', desc: '展示岗位胜任度在专业/学院范围的排名', theme: 'default', chart: 'auto', hidden: false },
        { id: 'cmp-ai', defId: 'aiComment', title: 'AI综合点评', desc: '基于本次测评结果的综合评价与提升建议', theme: 'primary', chart: 'auto', hidden: false },
        { id: 'cmp-radar', defId: 'jobRadar', title: '岗位能力雷达图', desc: '各核心技能维度得分分布与岗位要求差距（示例）', theme: 'default', chart: 'radar', hidden: false },
        { id: 'cmp-bars', defId: 'scoreBars', title: '各技能维度得分条', desc: '按技能维度展示得分等级（优秀/良好/待提升）', theme: 'default', chart: 'bar', hidden: false },
        { id: 'cmp-wrong', defId: 'wrongList', title: '个人错题列表', desc: '错题内容摘要、解析与关联技能标签（示例）', theme: 'default', chart: 'auto', hidden: false },
        { id: 'cmp-plan', defId: 'improvePlan', title: '个人提升建议', desc: '给出可执行的提升步骤与时间规划（示例）', theme: 'default', chart: 'auto', hidden: false },
        { id: 'cmp-privacy', defId: 'privacy', title: '隐私提示、免责声明', desc: '本报告包含个人隐私信息，请妥善保管', theme: 'muted', chart: 'auto', hidden: false }
    ]);

    const getJobGroupComponents = () => ([
        { id: 'cmp-header', defId: 'header', title: '报告头部信息', desc: '群体/测评名称/测评时间/报告生成时间', theme: 'default', chart: 'auto', hidden: false },
        { id: 'cmp-job-major-fit', defId: 'jobMajorFit', title: '专业岗位胜任情况', desc: '按专业统计胜任情况', theme: 'default', chart: 'auto', hidden: false },
        { id: 'cmp-job-core-skill', defId: 'jobCoreSkill', title: '学院岗位核心技能掌握情况', desc: '按维度统计核心技能掌握情况', theme: 'default', chart: 'auto', hidden: false },
        { id: 'cmp-job-post-fit', defId: 'jobCollegePostFit', title: '学院岗位胜任情况', desc: '按岗位统计胜任情况', theme: 'default', chart: 'auto', hidden: false },
        { id: 'cmp-job-major-dim', defId: 'jobMajorDim', title: '各专业岗位技能胜任情况', desc: '按专业在同一条形图中对比胜任情况', theme: 'default', chart: 'bar', hidden: false },
        { id: 'cmp-scoreSummary', defId: 'scoreSummary', title: '班级平均分/最高分/最低分', desc: '整体成绩', theme: 'default', chart: 'auto', hidden: false },
        { id: 'cmp-scoreDist', defId: 'scoreDist', title: '班级分数段分布', desc: '分布统计', theme: 'default', chart: 'bar', hidden: false },
        { id: 'cmp-classRadar', defId: 'classRadar', title: '班级整体能力雷达图', desc: '平均分布', theme: 'default', chart: 'radar', hidden: false },
        { id: 'cmp-wrongTop', defId: 'wrongTop', title: '高频错题Top10', desc: '高频错题', theme: 'default', chart: 'auto', hidden: false },
        { id: 'cmp-classWeak', defId: 'classWeak', title: '班级共性薄弱技能', desc: '共性短板', theme: 'default', chart: 'auto', hidden: false },
        { id: 'cmp-teachAdvice', defId: 'teachAdvice', title: '班级整体教学/训练建议', desc: '教学建议', theme: 'default', chart: 'auto', hidden: false },
        { id: 'cmp-privacy', defId: 'privacy', title: '隐私提示、免责声明', desc: '群体报告仅展示统计数据/脱敏信息，不包含个人隐私详情', theme: 'muted', chart: 'auto', hidden: false }
    ]);

    const seedTemplatesIfNeeded = () => {
        const cur = getTemplates();
        if (cur.length) return;
        const today = getToday();
        const base = [
            { id: 'tpl-1', name: '性格测评-个人模板（默认）', type: 'personality', dimension: 'personal', createdAt: '2026-03-18', updatedAt: today, isDefault: true },
            { id: 'tpl-2', name: '性格测评-群体模板（默认）', type: 'personality', dimension: 'group', createdAt: '2026-03-18', updatedAt: today, isDefault: true },
            { id: 'tpl-3', name: '岗位技能-个人模板（默认）', type: 'job', dimension: 'personal', createdAt: '2026-03-17', updatedAt: today, isDefault: true, components: getJobPersonalComponents() },
            { id: 'tpl-4', name: '岗位技能-群体模板（默认）', type: 'job', dimension: 'group', createdAt: '2026-03-17', updatedAt: today, isDefault: true, components: getJobGroupComponents() },
            { id: 'tpl-5', name: '常规测评-个人模板（默认）', type: 'normal', dimension: 'personal', createdAt: '2026-03-13', updatedAt: today, isDefault: true },
            { id: 'tpl-6', name: '常规测评-群体模板（默认）', type: 'normal', dimension: 'group', createdAt: '2026-03-13', updatedAt: today, isDefault: true }
        ];
        saveJson(STORAGE_TEMPLATES, base);
    };

    const ensureJobPersonalDefaultTemplateConfigured = () => {
        const list = getTemplates();
        const idx = list.findIndex(t => String(t.type) === 'job' && String(t.dimension) === 'personal' && String(t.id || '') === 'tpl-3');
        if (idx === -1) return;
        const cur = list[idx];
        const comps = Array.isArray(cur.components) ? cur.components : [];
        if (comps.length) return;
        const next = list.slice();
        next[idx] = { ...cur, components: getJobPersonalComponents(), updatedAt: getToday() };
        saveJson(STORAGE_TEMPLATES, next);
    };

    const ensureJobGroupDefaultTemplateConfigured = () => {
        const list = getTemplates();
        const idx = list.findIndex(t => String(t.type) === 'job' && String(t.dimension) === 'group' && String(t.id || '') === 'tpl-4');
        if (idx === -1) return;
        const cur = list[idx];
        const comps = Array.isArray(cur.components) ? cur.components : [];
        if (comps.length) return;
        const next = list.slice();
        next[idx] = { ...cur, components: getJobGroupComponents(), updatedAt: getToday() };
        saveJson(STORAGE_TEMPLATES, next);
    };

    const getReports = () => {
        const list = loadJson(STORAGE_REPORTS, []);
        return Array.isArray(list) ? list : [];
    };

    const setReports = (list) => {
        saveJson(STORAGE_REPORTS, Array.isArray(list) ? list : []);
    };

    const getBatches = () => {
        const list = loadJson(STORAGE_BATCHES, []);
        return Array.isArray(list) ? list : [];
    };

    const setBatches = (list) => {
        saveJson(STORAGE_BATCHES, Array.isArray(list) ? list : []);
    };

    const seedReportDataIfNeeded = () => {
        const existing = getReports();
        if (existing.length) return;
        setReports([]);
    };

    const sampleStudents = () => ([
        { id: 's-01', name: '张三', cls: '计应2301', no: '20260001' },
        { id: 's-02', name: '李四', cls: '计应2301', no: '20260002' },
        { id: 's-03', name: '王五', cls: '计应2302', no: '20260009' },
        { id: 's-04', name: '赵六', cls: '计应2302', no: '20260010' }
    ]);

    const hashNum = (s) => {
        const str = String(s || '');
        let h = 0;
        for (let i = 0; i < str.length; i += 1) h = (h * 31 + str.charCodeAt(i)) >>> 0;
        return h || 1;
    };

    const makeRng = (seed) => {
        let x = (Number(seed) || 1) >>> 0;
        return () => {
            x = (x * 1664525 + 1013904223) >>> 0;
            return x / 4294967296;
        };
    };

    const clamp = (n, a, b) => Math.max(a, Math.min(b, n));

    const parseYmd = (s) => {
        const m = String(s || '').match(/(\d{4})[\/-](\d{1,2})[\/-](\d{1,2})/);
        if (!m) return new Date(2026, 2, 1);
        return new Date(Number(m[1]), Number(m[2]) - 1, Number(m[3]));
    };

    const fmtYmd = (d) => {
        const yyyy = d.getFullYear();
        const mm = String(d.getMonth() + 1).padStart(2, '0');
        const dd = String(d.getDate()).padStart(2, '0');
        return `${yyyy}-${mm}-${dd}`;
    };

    const mkCmp = (defId, title, desc, chart = 'auto') => ({
        id: `cmp-${defId}-${Math.floor(Math.random() * 9000 + 1000)}`,
        defId,
        title,
        desc,
        theme: 'default',
        chart,
        hidden: false
    });

    const buildDefaultComponents = (type, dimension) => {
        const t = String(type || '');
        const dim = String(dimension || '');
        if (t === 'job' && dim === 'personal') return getJobPersonalComponents();
        if (t === 'job' && dim === 'group') return getJobGroupComponents();
        if (t === 'personality' && dim === 'personal') return ([
            mkCmp('header', '报告头部信息', '姓名/班级/测评名称/测评时间/报告生成时间'),
            mkCmp('hollandTag', '霍兰德性格类型标签', '核心性格类型与总分'),
            mkCmp('hollandRadar', '性格六大维度雷达图', '六类型得分分布', 'radar'),
            mkCmp('advantages', '个人优势特质', '优势特质列表'),
            mkCmp('improve', '待提升特质', '提升建议'),
            mkCmp('career', '适配专业/职业推荐', '推荐方向'),
            mkCmp('hollandText', '性格综合解读文字', '综合解读'),
            mkCmp('privacy', '隐私提示、免责声明', '本报告包含学生个人隐私信息，请妥善保管')
        ]);
        if (t === 'personality' && dim === 'group') return ([
            mkCmp('header', '报告头部信息', '群体/测评名称/测评时间/报告生成时间'),
            mkCmp('hollandCount', '霍兰德六类型人数统计', '人数与占比'),
            mkCmp('hollandBar', '性格类型分布柱状图', '人数对比', 'bar'),
            mkCmp('hollandPie', '性格类型分布饼图', '占比', 'pie'),
            mkCmp('maskedList', '学生性格类型列表（脱敏）', '姓名+类型'),
            mkCmp('classSummary', '班级整体性格特征总结', '总结与建议'),
            mkCmp('privacy', '隐私提示、免责声明', '群体报告仅展示统计数据/脱敏信息，不包含个人隐私详情')
        ]);
        if (t === 'normal' && dim === 'personal') return ([
            mkCmp('header', '报告头部信息', '姓名/班级/测评名称/测评时间/报告生成时间'),
            mkCmp('personalScoreRank', '个人总分/排名/班级均分', '个人分数信息'),
            mkCmp('personalWrong', '个人错题/错题解析', '错题解析'),
            mkCmp('personalAdvice', '个人学习建议', '学习建议'),
            mkCmp('privacy', '隐私提示、免责声明', '本报告包含学生个人隐私信息，请妥善保管')
        ]);
        if (t === 'normal' && dim === 'group') return ([
            mkCmp('header', '报告头部信息', '群体/测评名称/测评时间/报告生成时间'),
            mkCmp('passRate', '班级平均分/及格率/优秀率', '班级指标', 'bar'),
            mkCmp('scoreDist', '班级分数段分布', '分布统计', 'bar'),
            mkCmp('classWrong', '班级高频错题', '高频错题'),
            mkCmp('classStudy', '班级整体学情分析', '学情分析'),
            mkCmp('privacy', '隐私提示、免责声明', '群体报告仅展示统计数据/脱敏信息，不包含个人隐私详情')
        ]);
        return [mkCmp('header', '报告头部信息', '基本信息'), mkCmp('privacy', '隐私提示、免责声明', '隐私提示与免责声明')];
    };

    const sampleEvalRecords = () => ([
        { id: 'ev-01', type: 'personality', name: '霍兰德性格测评', paperName: '霍兰德性格测评试卷', time: '2026-03-18', scope: '高一（1）班', participants: 45, metrics: { avgScore: 76, passRate: 82, excellentRate: 20 } },
        { id: 'ev-02', type: 'job', name: '岗位技能测评（Photoshop）', paperName: '岗位技能测评试卷（Photoshop）', time: '2026-03-17', scope: '高一（2）班', participants: 42, metrics: { avgScore: 74, passRate: 78, excellentRate: 18 } },
        { id: 'ev-03', type: 'normal', name: '常规测评（期中）', paperName: '常规测评试卷（期中）', time: '2026-03-13', scope: '高一（全年级）', participants: 420, metrics: { avgScore: 71, passRate: 76, excellentRate: 16 } },
        { id: 'ev-04', type: 'job', name: '岗位技能测评（Office）', paperName: '岗位技能测评试卷（Office）', time: '2026-03-09', scope: '高一（1）班', participants: 44, metrics: { avgScore: 69, passRate: 72, excellentRate: 14 } },
        { id: 'ev-05', type: 'personality', name: '霍兰德性格测评（补测）', paperName: '霍兰德性格测评试卷（补测）', time: '2026-03-05', scope: '高一（1）班', participants: 12, metrics: { avgScore: 70, passRate: 74, excellentRate: 12 } }
    ]);

    const getEvalRecordMap = () => {
        const map = {};
        sampleEvalRecords().forEach(r => {
            const id = String(r?.id || '').trim();
            if (!id) return;
            map[id] = r;
        });
        return map;
    };

    const buildEvalSeries = ({ type, evalIds, dimension, student }) => {
        const ids = Array.isArray(evalIds) ? evalIds.map(String).filter(Boolean) : [];
        const map = getEvalRecordMap();
        const raw = ids.map(id => map[id]).filter(Boolean).filter(r => String(r.type) === String(type));
        const list = raw.length ? raw : sampleEvalRecords().filter(r => String(r.type) === String(type)).slice(0, 1);
        const sorted = list.slice().sort((a, b) => parseYmd(a.time).getTime() - parseYmd(b.time).getTime());
        const isPersonal = String(dimension) === 'personal';
        return sorted.map((r, idx) => {
            const base = r?.metrics && typeof r.metrics === 'object' ? r.metrics : {};
            const avgScore = Number(base.avgScore);
            const passRate = Number(base.passRate);
            const excellentRate = Number(base.excellentRate);
            const seed = `${String(type)}|${String(r.id)}|${String(student?.id || '')}|series`;
            const rng = makeRng(hashNum(seed));
            const avg = Number.isFinite(avgScore) ? avgScore : Math.round(62 + rng() * 26);
            const pass = Number.isFinite(passRate) ? passRate : Math.round(60 + rng() * 30);
            const ex = Number.isFinite(excellentRate) ? excellentRate : Math.round(10 + rng() * 24);
            const max = clamp(avg + Math.round(8 + rng() * 14), 0, 100);
            const min = clamp(avg - Math.round(10 + rng() * 16), 0, 100);
            const total = Math.max(1, Number(r.participants || 1) || 1);
            const score = isPersonal ? clamp(Math.round(avg + (rng() - 0.5) * 26), 0, 100) : null;
            const rank = isPersonal ? clamp(Math.round(1 + rng() * (total - 1)), 1, total) : null;
            const isJobPersonal = String(type) === 'job' && isPersonal;
            const drift = idx * (2 + rng() * 2.6);
            const jobDims = ['规范', '效率', '质量', '协作', '安全'];
            const jobFitByDim = isJobPersonal
                ? jobDims.map((d) => {
                    const baseDim = clamp(52 + rng() * 38 + drift + (rng() - 0.5) * 6, 0, 100);
                    return { dim: d, pct: Math.round(baseDim * 10) / 10 };
                })
                : null;
            const jobFitOverall = isJobPersonal
                ? Math.round((jobFitByDim.reduce((s, x) => s + (Number(x.pct) || 0), 0) / (jobFitByDim.length || 1)) * 10) / 10
                : null;
            return {
                evalId: String(r.id || ''),
                time: String(r.time || ''),
                name: String(r.name || ''),
                scope: String(r.scope || ''),
                participants: total,
                avgScore: avg,
                maxScore: max,
                minScore: min,
                passRate: clamp(pass, 0, 100),
                excellentRate: clamp(ex, 0, 100),
                personalScore: score,
                personalRank: rank,
                personalTotal: isPersonal ? total : null,
                jobFitOverall,
                jobFitByDim
            };
        });
    };

    const state = {
        role: getRole(),
        name: '新建报告',
        templateId: '',
        evalIds: [],
        studentQ: '',
        selectedStudentIds: new Set(),
        assessments: [],
        assessmentDetails: {},
        assessmentStats: {},
        participants: []
    };

    const readStateFromUrl = () => {
        try {
            const q = new URLSearchParams(location.search || '');
            const name = String(q.get('name') || '').trim();
            const templateId = String(q.get('templateId') || '').trim();
            const evalIdsRaw = String(q.get('evalIds') || '').trim();
            const studentIdsRaw = String(q.get('studentIds') || '').trim();
            if (name) state.name = name;
            if (templateId) state.templateId = templateId;
            state.evalIds = evalIdsRaw ? evalIdsRaw.split(',').map(s => String(s || '').trim()).filter(Boolean) : [];
            state.selectedStudentIds = new Set(studentIdsRaw ? studentIdsRaw.split(',').map(s => String(s || '').trim()).filter(Boolean) : []);
        } catch {
        }
    };

    const syncUrlState = () => {
        try {
            const q = new URLSearchParams(location.search || '');
            const name = String(state.name || '').trim();
            const templateId = String(state.templateId || '').trim();
            const evalIds = Array.isArray(state.evalIds) ? state.evalIds.map(String).filter(Boolean) : [];
            const studentIds = Array.from(state.selectedStudentIds || []).map(String).filter(Boolean);
            if (name) q.set('name', name); else q.delete('name');
            if (templateId) q.set('templateId', templateId); else q.delete('templateId');
            if (evalIds.length) q.set('evalIds', evalIds.join(',')); else q.delete('evalIds');
            const dim = getSelectedDimension();
            if (dim === 'personal' && studentIds.length) q.set('studentIds', studentIds.join(','));
            else q.delete('studentIds');
            const next = `${location.pathname}?${q.toString()}`;
            window.history.replaceState({}, '', next);
        } catch {
        }
    };

    const getSelectedTemplate = () => {
        const id = String(state.templateId || '').trim();
        if (!id) return null;
        return getTemplates().find(t => String(t?.id || '') === id) || null;
    };

    const getSelectedType = () => String(getSelectedTemplate()?.type || '');
    const getSelectedDimension = () => String(getSelectedTemplate()?.dimension || '');

    const pickAssessmentTime = (a) => String(a?.endAt || a?.startAt || a?.createdAt || a?.time || getToday());

    const normalizeAssessmentRow = (a) => {
        const id = String(a?.id || '').trim();
        if (!id) return null;
        const name = String(a?.name || '测评').trim();
        const type = String(a?.type || '').trim();
        const scope = String(a?.scope || '').trim();
        const testName = String(a?.testName || a?.paperName || '').trim();
        let peopleCount = 0;
        if (Array.isArray(a?.people)) peopleCount = a.people.length;
        else if (Array.isArray(a?.participants)) peopleCount = a.participants.length;
        else if (Number.isFinite(Number(a?.participants))) peopleCount = Number(a.participants);
        const time = pickAssessmentTime(a || {});
        return { id, name, type, scope, testName, time, peopleCount };
    };

    const loadAssessments = async () => {
        try {
            const list = await apiRequest('/api/assessments');
            const rows = (Array.isArray(list) ? list : [])
                .map(normalizeAssessmentRow)
                .filter(Boolean);
            state.assessments = rows;
            return rows;
        } catch {
            const fallback = sampleEvalRecords()
                .map(r => ({
                    id: String(r.id || ''),
                    name: String(r.name || ''),
                    type: String(r.type || ''),
                    scope: String(r.scope || ''),
                    testName: String(r.paperName || ''),
                    time: String(r.time || ''),
                    peopleCount: Number(r.participants || 0) || 0
                }))
                .filter(r => r.id);
            state.assessments = fallback;
            return fallback;
        }
    };

    const getAssessmentDetail = async (id) => {
        const key = String(id || '').trim();
        if (!key) return null;
        if (Object.prototype.hasOwnProperty.call(state.assessmentDetails, key)) return state.assessmentDetails[key];
        try {
            const d = await apiRequest(`/api/assessments/${encodeURIComponent(key)}`);
            state.assessmentDetails[key] = d || null;
            return d || null;
        } catch {
            state.assessmentDetails[key] = null;
            return null;
        }
    };

    const getAssessmentStats = async (id) => {
        const key = String(id || '').trim();
        if (!key) return null;
        if (Object.prototype.hasOwnProperty.call(state.assessmentStats, key)) return state.assessmentStats[key];
        try {
            const s = await apiRequest(`/api/assessments/${encodeURIComponent(key)}/stats`);
            state.assessmentStats[key] = s || null;
            return s || null;
        } catch {
            state.assessmentStats[key] = null;
            return null;
        }
    };

    const participantsFromAssessment = (a) => {
        const people = Array.isArray(a?.people) ? a.people : (Array.isArray(a?.participants) ? a.participants : []);
        return (people || []).map(p => {
            const id = String(p?.id || p?.userId || '').trim();
            if (!id) return null;
            const name = String(p?.name || id).trim();
            const cls = String(p?.className || p?.cls || p?.class || '').trim();
            const no = String(p?.no || p?.code || p?.studentNo || '').trim();
            return { id, name, cls, no };
        }).filter(Boolean);
    };

    const participantsFromCandidates = (rows) => {
        const arr = Array.isArray(rows) ? rows : [];
        return arr.map(r => {
            const id = String(r?.userId || r?.id || '').trim();
            if (!id) return null;
            const name = String(r?.name || id).trim();
            const cls = String(r?.className || r?.cls || '').trim();
            const no = String(r?.code || r?.no || '').trim();
            return { id, name, cls, no };
        }).filter(Boolean);
    };

    const loadCandidates = async (assessmentId, limit = 1000) => {
        const aid = String(assessmentId || '').trim();
        if (!aid) return [];
        const out = [];
        const pageSize = 100;
        for (let page = 1; page <= 50; page += 1) {
            if (out.length >= limit) break;
            const data = await apiRequest(`/api/marking-jobs/${encodeURIComponent(aid)}/candidates?page=${page}&pageSize=${pageSize}&status=all`);
            const items = Array.isArray(data?.items) ? data.items : [];
            out.push(...items);
            if (items.length < pageSize) break;
        }
        return out.slice(0, limit);
    };

    const refreshParticipants = async () => {
        const dim = getSelectedDimension();
        const evalCount = Array.isArray(state.evalIds) ? state.evalIds.length : 0;
        if (dim !== 'personal' || evalCount === 0) {
            state.participants = [];
            return [];
        }
        const primaryId = String(state.evalIds[0] || '').trim();
        try {
            // 需求文档 5.1.3.2-A3：生成对象必须来自“测评参与名单快照”，包含未作答人员。
            const out = [];
            const pageSize = 200;
            for (let page = 1; page <= 50; page += 1) {
                const data = await apiRequest(`/api/assessments/${encodeURIComponent(primaryId)}/participants?page=${page}&pageSize=${pageSize}&status=all`);
                const items = Array.isArray(data?.items) ? data.items : [];
                out.push(...items);
                if (items.length < pageSize) break;
            }
            const rows = participantsFromCandidates(out);
            state.participants = rows;
            return rows;
        } catch {
            const detail = await getAssessmentDetail(primaryId);
            const rows = participantsFromAssessment(detail || {});
            state.participants = rows;
            return rows;
        }
    };

    const renderDataList = () => {
        const box = $('#rc-data-list');
        const empty = $('#rc-data-empty');
        const tip = $('#rc-data-rule-tip');
        if (!box || !empty || !tip) return;
        const tpl = getSelectedTemplate();
        const studentsCard = $('#rc-students-card');
        if (!tpl) {
            tip.textContent = '请先选择报告模板，系统将按模板类型渲染可选测评记录。';
            tip.className = 'paper-library-msg msg-info';
            box.innerHTML = '';
            empty.classList.remove('hidden');
            if (studentsCard) studentsCard.classList.add('hidden');
            return;
        }

        const templateType = String(tpl.type || '').trim();
        const matchType = (assessmentType) => {
            const at = String(assessmentType || '').trim();
            if (!templateType) return true;
            if (templateType === at) return true;
            if (templateType === 'normal' && at === 'regular') return true;
            if (templateType === 'regular' && at === 'normal') return true;
            return false;
        };
        const rows = (Array.isArray(state.assessments) ? state.assessments : []).filter(x => matchType(x?.type));
        empty.classList.toggle('hidden', rows.length > 0);
        const pickedCount = Array.isArray(state.evalIds) ? state.evalIds.length : 0;
        tip.textContent = `当前模板：${String(tpl.name || '')}（${typeLabel(tpl.type)} · ${dimLabel(tpl.dimension)}）。可多选测评用于趋势（已选 ${pickedCount} 条）。个人报告的人员来自“首个已选测评”的快照名册（含未作答人员）。`;
        tip.className = 'paper-library-msg msg-info';

        box.innerHTML = rows.map(r => {
            const id = String(r.id || '');
            const checked = Array.isArray(state.evalIds) && state.evalIds.includes(id) ? 'checked' : '';
            const paperName = String(r.testName || '') || '-';
            return `
                <label class="checkbox-label rc-data-item" style="display:flex;align-items:flex-start;gap:10px;margin:8px 0;">
                    <input type="checkbox" data-rc-eval="1" value="${id}" ${checked}>
                    <div>
                        <div style="font-weight:900;color:rgba(17,17,17,.82);">${String(r.name || '')}</div>
                        <div style="margin-top:4px;color:rgba(17,17,17,.55);font-size:12px;">测评试卷：${paperName}</div>
                        <div style="margin-top:4px;color:rgba(17,17,17,.55);font-size:12px;">${String(r.time || '')} · ${String(r.scope || '')} · 参与${Number(r.peopleCount) || 0}人</div>
                    </div>
                </label>
            `;
        }).join('');

        box.querySelectorAll('input[data-rc-eval="1"]').forEach(cb => {
            cb.addEventListener('change', () => {
                const id = String(cb.value || '').trim();
                if (!id) return;
                const set = new Set(Array.isArray(state.evalIds) ? state.evalIds.map(String) : []);
                if (cb.checked) set.add(id);
                else set.delete(id);
                state.evalIds = Array.from(set);
                renderDataList();
                refreshParticipants().then(() => renderStudents());
                syncGenerateBtn();
                syncUrlState();
            });
        });
        refreshParticipants().then(() => renderStudents());
        syncGenerateBtn();
    };

    const renderStudents = () => {
        const card = $('#rc-students-card');
        const tbody = $('#rc-student-tbody');
        const empty = $('#rc-student-empty');
        if (!card || !tbody || !empty) return;
        const dim = getSelectedDimension();
        const evalCount = Array.isArray(state.evalIds) ? state.evalIds.length : 0;
        if (dim !== 'personal' || evalCount === 0) {
            card.classList.add('hidden');
            return;
        }
        card.classList.remove('hidden');
        const q = String(state.studentQ || '').trim().toLowerCase();
        const rows = (Array.isArray(state.participants) ? state.participants : []).filter(s => {
            if (!q) return true;
            const hay = `${s.name || ''}${s.no || ''}${s.cls || ''}`.toLowerCase();
            return hay.includes(q);
        });
        empty.classList.toggle('hidden', rows.length > 0);
        tbody.innerHTML = rows.map(s => {
            const id = String(s.id || '');
            const checked = state.selectedStudentIds.has(id) ? 'checked' : '';
            return `
                <tr>
                    <td><input type="checkbox" data-rc-stu="1" value="${id}" ${checked}></td>
                    <td>${String(s.name || '')}</td>
                    <td>${String(s.cls || '')}</td>
                    <td>${String(s.no || '')}</td>
                </tr>
            `;
        }).join('') || `<tr><td colspan="4" style="padding:14px;color:rgba(17,17,17,.55);">暂无匹配人员。</td></tr>`;

        tbody.querySelectorAll('input[data-rc-stu="1"]').forEach(cb => {
            cb.addEventListener('change', () => {
                const id = String(cb.value || '');
                if (!id) return;
                if (cb.checked) state.selectedStudentIds.add(id);
                else state.selectedStudentIds.delete(id);
                syncGenerateBtn();
                syncUrlState();
                const all = $('#rc-student-all');
                if (all) all.checked = false;
            });
        });
    };

    const syncGenerateBtn = () => {
        const btn = $('#rc-generate');
        if (!btn) return;
        const dim = getSelectedDimension();
        if (dim === 'personal') {
            const n = state.selectedStudentIds.size;
            btn.innerHTML = `<i class="ri-play-circle-line"></i> 生成报告${n ? `（共${n}份）` : ''}`;
            return;
        }
        btn.innerHTML = `<i class="ri-play-circle-line"></i> 生成报告`;
    };

    const renderTemplates = () => {
        const box = $('#rc-template-list');
        const empty = $('#rc-template-empty');
        const tip = $('#rc-template-tip');
        if (!box || !empty || !tip) return;
        const list = getTemplates();

        tip.textContent = '先选择报告模板，系统将按模板确定报告测评类型与报告维度。';
        tip.className = 'paper-library-msg msg-info';

        empty.classList.toggle('hidden', list.length > 0);
        box.innerHTML = list.map(t => {
            const checked = String(state.templateId || '') === String(t.id || '') ? 'checked' : '';
            const def = t.isDefault ? '<span class="rt-tag rt-tag--purple" style="margin-left:8px;">默认</span>' : '';
            return `
                <div class="rc-tpl-item">
                    <label class="radio-label" style="align-items:flex-start;">
                        <input type="radio" name="rc-template" value="${t.id}" ${checked}>
                        <div>
                            <div style="font-weight:900;color:rgba(17,17,17,.82);">${t.name}${def}</div>
                            <div style="margin-top:6px;color:rgba(17,17,17,.55);font-size:12px;">${typeLabel(t.type)} · ${dimLabel(t.dimension)} · 更新时间：${t.updatedAt || '-'}</div>
                        </div>
                    </label>
                </div>
            `;
        }).join('');

        box.querySelectorAll('input[name="rc-template"]').forEach(r => {
            r.addEventListener('change', () => {
                state.templateId = String(r.value || '');
                state.evalIds = [];
                state.studentQ = '';
                state.selectedStudentIds = new Set();
                const q = $('#rc-student-search');
                if (q) q.value = '';
                const all = $('#rc-student-all');
                if (all) all.checked = false;
                renderDataList();
                syncGenerateBtn();
                syncUrlState();
            });
        });

    };

    const validateAll = () => {
        const name = String($('#rc-name')?.value || '').trim();
        if (!name) {
            toast('请填写报告名称', 'warning');
            return false;
        }
        state.name = name;
        if (!state.templateId) {
            toast('请选择报告模板', 'warning');
            return false;
        }
        if (!Array.isArray(state.evalIds) || state.evalIds.length === 0) {
            toast('请选择测评记录', 'warning');
            return false;
        }
        if (getSelectedDimension() === 'personal' && state.selectedStudentIds.size === 0) {
            toast('请选择要生成报告的人员', 'warning');
            return false;
        }
        return true;
    };

    const setGenerateUi = ({ step, pct, etaText, successDesc, showPreviewBtn, showBackBtn, showCancelBtn, showPreviewWrap }) => {
        const loading = $('#rc-generate-loading');
        const success = $('#rc-generate-success');
        const bar = $('#rc-generate-progress');
        const eta = $('#rc-generate-eta');
        const successDescEl = $('#rc-generate-success-desc');
        const previewBtn = $('#rc-generate-preview-btn');
        const cancelBtn = $('#rc-generate-cancel-btn');
        const backBtn = $('#rc-generate-back-btn');
        const previewWrap = $('#rc-generate-preview-wrap');

        if (step === 'loading') {
            loading?.classList.remove('hidden');
            success?.classList.add('hidden');
        } else {
            loading?.classList.add('hidden');
            success?.classList.remove('hidden');
        }
        if (bar) bar.style.width = `${Math.max(0, Math.min(100, Number(pct) || 0))}%`;
        if (eta) eta.textContent = String(etaText || '');
        if (successDescEl) successDescEl.textContent = String(successDesc || '');
        previewBtn?.classList.toggle('hidden', !showPreviewBtn);
        cancelBtn?.classList.toggle('hidden', !showCancelBtn);
        backBtn?.classList.toggle('hidden', !showBackBtn);
        previewWrap?.classList.toggle('hidden', !showPreviewWrap);
    };

    const computeComputedTexts = (report) => {
        const r = report || {};
        const dim = String(r.dimension || '');
        const type = String(r.type || '');
        const jobFit = r.jobFit || {};
        const fitOverall = Number(jobFit.overallPct ?? jobFit.fitOverall);
        const fit = Number.isFinite(fitOverall) ? Math.round(fitOverall) : null;
        const score = Number.isFinite(Number(r.personalScore)) ? Number(r.personalScore) : null;
        const rank = Number.isFinite(Number(r.personalRank)) ? Number(r.personalRank) : null;
        const total = Number.isFinite(Number(r.personalTotal)) ? Number(r.personalTotal) : null;
        const byDim = Array.isArray(jobFit.byDim) ? jobFit.byDim.slice() : [];
        byDim.sort((a, b) => Number(a.fit ?? a.pct ?? 0) - Number(b.fit ?? b.pct ?? 0));
        const weak = byDim.slice(0, 2).map(x => String(x?.dim || '').trim()).filter(Boolean);
        const weakText = weak.length ? `薄弱维度为「${weak.join('、')}」。` : '';
        if (type === 'job' && dim === 'personal') {
            const p1 = fit == null ? '本次岗位胜任度暂无可计算结果。' : `本次岗位胜任度为 ${fit}% 。`;
            const p2 = (score != null && rank != null && total != null) ? `本次测评得分 ${score} 分，排名 ${rank}/${total}。` : '';
            const aiComment = `${p1}${p2 ? ` ${p2}` : ''}${weakText ? ` ${weakText}` : ''}`.trim();
            const improvePlan = [
                weak.length ? `优先提升：${weak.join('、')}（每周 3 次针对性练习 + 1 次复盘）。` : '优先提升：梳理错因并按知识点做专项训练（每周 3 次练习 + 1 次复盘）。',
                '形成闭环：训练→小测→复盘→再训练，2–4 周后复测对比提升。',
                '过程指标：记录用时、正确率、返工次数，关注薄弱维度变化。'
            ].join('\n');
            return { aiComment, improvePlan };
        }
        if (dim === 'group') {
            const s = r.stats || {};
            const submitted = Number(s.submittedCount || 0) || 0;
            const avg = s.avgScore == null ? null : Number(s.avgScore);
            const msg = (submitted && avg != null) ? `本次群体共提交 ${submitted} 人，平均分 ${avg} 分。` : '本次群体统计已汇总完成。';
            return { teachAdviceIntro: msg };
        }
        return {};
    };

    const createReportsAfterGenerate = async () => {
        const tpl = getSelectedTemplate();
        if (!tpl) return null;
        const type = String(tpl.type || '');
        const dim = String(tpl.dimension || '');
        const evalIds = Array.isArray(state.evalIds) ? state.evalIds.map(String).filter(Boolean) : [];
        const components = (Array.isArray(tpl?.components) && tpl.components.length)
            ? tpl.components
            : buildDefaultComponents(type, dim);

        const buildPassExcellent = (stats) => {
            const dist = Array.isArray(stats?.scoreDist) ? stats.scoreDist : [];
            const get = (label) => Number((dist.find(x => String(x?.label || '') === label) || {}).count || 0) || 0;
            const lt60 = get('<60');
            const g90 = get('90+');
            const submitted = Number(stats?.submittedCount || 0) || dist.reduce((s, x) => s + (Number(x?.count || 0) || 0), 0) || 0;
            const passRate = submitted ? Math.round(((submitted - lt60) / submitted) * 1000) / 10 : null;
            const excellentRate = submitted ? Math.round((g90 / submitted) * 1000) / 10 : null;
            return { passRate, excellentRate };
        };

        const buildEvalSeriesFromBackend = async () => {
            const rows = [];
            for (let i = 0; i < evalIds.length; i += 1) {
                const id = String(evalIds[i] || '').trim();
                if (!id) continue;
                const a = await getAssessmentDetail(id);
                const stats = await getAssessmentStats(id);
                const time = pickAssessmentTime(a || {});
                const { passRate, excellentRate } = buildPassExcellent(stats || {});
                const jobFitByDim = Array.isArray(stats?.fitByDim)
                    ? stats.fitByDim.map(d => ({ dim: String(d?.dim || ''), pct: Number(d?.avgFit ?? d?.pct ?? d?.fit) }))
                        .filter(d => d.dim && Number.isFinite(d.pct))
                    : [];
                rows.push({
                    evalId: id,
                    time,
                    name: String(a?.name || '测评'),
                    scope: String(a?.scope || ''),
                    participants: Number(stats?.participantCount || stats?.submittedCount || 0) || 0,
                    avgScore: stats?.avgScore == null ? null : Number(stats.avgScore),
                    maxScore: stats?.maxScore == null ? null : Number(stats.maxScore),
                    minScore: stats?.minScore == null ? null : Number(stats.minScore),
                    passRate,
                    excellentRate,
                    personalScore: null,
                    personalRank: null,
                    personalTotal: null,
                    jobFitOverall: type === 'job' && stats?.avgFitOverall != null ? Number(stats.avgFitOverall) : null,
                    jobFitByDim
                });
            }
            return rows;
        };

        const primaryEvalId = String(evalIds[0] || '').trim();
        const primaryAssessment = primaryEvalId ? await getAssessmentDetail(primaryEvalId) : null;
        const primaryJobName = String(primaryAssessment?.testName || primaryAssessment?.testType || '').trim();

        if (dim === 'personal') {
            const parentId = `rep-${Date.now()}-${Math.floor(Math.random() * 9000 + 1000)}`;
            const selected = (Array.isArray(state.participants) ? state.participants : []).filter(s => state.selectedStudentIds.has(String(s.id || '')));
            const reportIds = [];
            const childReports = selected.map(s => {
                const id = `rep-${Date.now()}-${Math.floor(Math.random() * 9000 + 1000)}-${s.id}`;
                reportIds.push(id);
                return {
                    id,
                    parentId,
                    name: state.name,
                    type,
                    dimension: 'personal',
                    evalIds: [...evalIds],
                    evalSeries: [],
                    templateId: String(tpl.id || ''),
                    components,
                    createdAt: getToday(),
                    createdBy: state.role,
                    status: 'generating',
                    issuedAt: '',
                    recipients: [],
                    issueRecords: [],
                    studentId: s.id,
                    studentName: s.name,
                    studentNo: s.no,
                    studentClass: s.cls,
                    assessmentId: primaryEvalId,
                    jobName: primaryJobName,
                    evalName: '',
                    evalTime: '',
                    groupName: '',
                    hiddenInList: true
                };
            });
            const parent = {
                id: parentId,
                name: state.name,
                type,
                dimension: 'personal',
                templateId: String(tpl.id || ''),
                components,
                createdAt: getToday(),
                createdBy: state.role,
                status: 'unissued',
                issuedAt: '',
                recipients: [],
                issueRecords: [],
                personReportIds: reportIds,
                evalIds: [...evalIds],
                assessmentId: primaryEvalId,
                jobName: primaryJobName
            };
            const reports = getReports();
            setReports([parent, ...childReports, ...reports]);
            Promise.allSettled([parent, ...childReports].map(r => apiRequest('/api/report-instances/upsert', { method: 'POST', body: JSON.stringify(r) }))).catch(() => {});

            const evalSeries = await buildEvalSeriesFromBackend();
            const people = participantsFromAssessment(primaryAssessment || {});
            const peopleMap = new Map(people.map(p => [String(p.id), p]));

            for (let i = 0; i < childReports.length; i += 1) {
                const report = childReports[i];
                const sid = String(report.studentId || '').trim();
                const p = peopleMap.get(sid);
                if (p) {
                    report.studentName = p.name;
                    report.studentClass = p.cls;
                    report.studentNo = p.no;
                }
                report.evalSeries = evalSeries.map(x => ({ ...x }));
                const latest = report.evalSeries[report.evalSeries.length - 1] || null;
                report.evalName = latest?.name || '';
                report.evalTime = latest?.time || '';
                report.groupName = latest?.scope || '';

                if (primaryEvalId && sid) {
                    try {
                        const attempts = await apiRequest(`/api/assessments/${encodeURIComponent(primaryEvalId)}/attempts?userId=${encodeURIComponent(sid)}`);
                        const arr = Array.isArray(attempts) ? attempts : [];
                        const first = arr[0] || null;
                        if (first?.attemptId) {
                            const detail = await apiRequest(`/api/assessments/${encodeURIComponent(primaryEvalId)}/attempts/${encodeURIComponent(String(first.attemptId))}`);
                            if (detail) {
                                report.personalScore = Number(detail.totalScore || 0) || 0;
                                report.jobFit = detail.jobFit || null;
                                report.attemptId = first.attemptId;
                                report.reportData = { responses: detail.responses, markingScores: detail.markingScores };
                                const row = report.evalSeries.find(x => String(x.evalId) === primaryEvalId) || report.evalSeries[report.evalSeries.length - 1];
                                if (row) row.personalScore = report.personalScore;
                                if (row && report.jobFit && report.jobFit.fitOverall != null) row.jobFitOverall = Number(report.jobFit.fitOverall);
                            }
                        }
                    } catch {
                    }
                }
                report.status = 'unissued';
                report.computedTexts = computeComputedTexts(report);
                await apiRequest('/api/report-instances/upsert', { method: 'POST', body: JSON.stringify(report) }).catch(() => {});
            }
            return { kind: 'personal', parentId, components };
        }

        const id = `rep-${Date.now()}-${Math.floor(Math.random() * 9000 + 1000)}`;
        const report = {
            id,
            name: state.name,
            type,
            dimension: 'group',
            evalIds: [...evalIds],
            evalSeries: [],
            templateId: String(tpl.id || ''),
            components,
            createdAt: getToday(),
            createdBy: state.role,
            status: 'generating',
            issuedAt: '',
            recipients: [],
            issueRecords: [],
            assessmentId: primaryEvalId,
            jobName: primaryJobName,
            evalName: '',
            evalTime: '',
            groupName: ''
        };
        const reports = getReports();
        setReports([report, ...reports]);
        apiRequest('/api/report-instances/upsert', { method: 'POST', body: JSON.stringify(report) }).catch(() => {});
        const evalSeries = await buildEvalSeriesFromBackend();
        report.evalSeries = evalSeries;
        const latest = report.evalSeries[report.evalSeries.length - 1] || null;
        report.evalName = latest?.name || '';
        report.evalTime = latest?.time || '';
        report.groupName = latest?.scope || '';
        report.status = 'unissued';
        try {
            report.stats = primaryEvalId ? await getAssessmentStats(primaryEvalId) : null;
        } catch {
        }
        try {
            report.questionStats = primaryEvalId ? await apiRequest(`/api/assessments/${encodeURIComponent(primaryEvalId)}/question-stats`) : null;
        } catch {
        }
        report.computedTexts = computeComputedTexts(report);
        await apiRequest('/api/report-instances/upsert', { method: 'POST', body: JSON.stringify(report) }).catch(() => {});
        return { kind: 'group', reportId: id, report, components };
    };

    const runGenerateFlow = () => {
        const modal = $('#rc-generate-modal');
        if (!modal) return;
        openModal('rc-generate-modal');

        const closeBtns = modal.querySelectorAll('[data-rc-generate-close]');
        closeBtns.forEach(b => {
            b.disabled = true;
        });

        const previewBtn = $('#rc-generate-preview-btn');
        const cancelBtn = $('#rc-generate-cancel-btn');
        const backBtn = $('#rc-generate-back-btn');
        const previewBox = $('#rc-generate-preview');

        let created = null;

        setGenerateUi({
            step: 'loading',
            pct: 10,
            etaText: '生成中...',
            showPreviewBtn: false,
            showCancelBtn: false,
            showBackBtn: false,
            showPreviewWrap: false
        });

        const run = async () => {
            try {
                setGenerateUi({ step: 'loading', pct: 25, etaText: '读取测评数据...' });
                created = await createReportsAfterGenerate();
                const isPersonal = created?.kind === 'personal';
                const isGroup = created?.kind === 'group';
                if (isGroup && previewBox && window.ReportRenderer?.renderFromComponents) {
                    previewBox.innerHTML = window.ReportRenderer.renderFromComponents({
                        report: created.report,
                        components: created.components
                    });
                } else if (previewBox) {
                    previewBox.innerHTML = '';
                }
                setGenerateUi({
                    step: 'success',
                    pct: 100,
                    etaText: '',
                    successDesc: isPersonal ? '已生成个人报告，可进入个人名单查看每个人的报告。' : '已生成群体报告，可在弹窗内直接预览。',
                    showPreviewBtn: isPersonal,
                    showCancelBtn: isPersonal,
                    showBackBtn: isGroup,
                    showPreviewWrap: isGroup
                });
                closeBtns.forEach(b => { b.disabled = false; });
                if (isPersonal) {
                    previewBtn.onclick = () => {
                        const parentId = String(created.parentId || '');
                        if (!parentId) return;
                        window.location.href = `report-person-list.html?${new URLSearchParams({ id: parentId }).toString()}`;
                    };
                    cancelBtn.onclick = () => { window.location.href = 'report-reports.html'; };
                } else {
                    backBtn.onclick = () => { window.location.href = 'report-reports.html'; };
                }
                closeBtns.forEach(b => {
                    b.onclick = () => {
                        closeModal('rc-generate-modal');
                        window.location.href = 'report-reports.html';
                    };
                });
            } catch (e) {
                setGenerateUi({
                    step: 'success',
                    pct: 100,
                    etaText: '',
                    successDesc: `生成失败：${e?.message || e}`,
                    showPreviewBtn: false,
                    showCancelBtn: false,
                    showBackBtn: true,
                    showPreviewWrap: false
                });
                closeBtns.forEach(b => { b.disabled = false; });
                backBtn.onclick = () => { window.location.href = 'report-reports.html'; };
            }
        };
        run();
    };

    const bind = () => {
        seedReportDataIfNeeded();
        state.role = getRole();
        if (window.FrontAuthz?.isStudent?.()) {
            toast('学生无权限创建报告', 'warning');
            window.location.href = 'report-reports.html';
            return;
        }

        $('#rc-back')?.addEventListener('click', () => history.back());
        const nameEl = $('#rc-name');
        if (nameEl && !String(nameEl.value || '').trim()) nameEl.value = String(state.name || '新建报告');
        $('#rc-name')?.addEventListener('input', (e) => { state.name = String(e.target?.value || ''); syncUrlState(); });

        $('#rc-student-search')?.addEventListener('input', (e) => {
            state.studentQ = String(e.target?.value || '');
            renderStudents();
        });
        $('#rc-student-all')?.addEventListener('change', (e) => {
            const checked = Boolean(e.target?.checked);
            const q = String(state.studentQ || '').trim().toLowerCase();
            const ids = (Array.isArray(state.participants) ? state.participants : [])
                .filter(s => {
                    if (!q) return true;
                    const hay = `${s.name || ''}${s.no || ''}${s.cls || ''}`.toLowerCase();
                    return hay.includes(q);
                })
                .map(s => String(s.id || ''))
                .filter(Boolean);
            if (checked) ids.forEach(id => state.selectedStudentIds.add(id));
            else ids.forEach(id => state.selectedStudentIds.delete(id));
            renderStudents();
            syncGenerateBtn();
            syncUrlState();
        });

        $('#rc-generate')?.addEventListener('click', () => {
            if (!validateAll()) return;
            runGenerateFlow();
        });

        document.body.addEventListener('click', (e) => {
            const close = e.target?.closest?.('[data-rc-generate-close]');
            if (close) {
                closeModal('rc-generate-modal');
            }
        });
    };

    const init = () => {
        readStateFromUrl();
        bind();
        Promise.all([loadTemplates(), loadAssessments()]).finally(() => {
            renderTemplates();
            renderDataList();
            syncGenerateBtn();
            syncUrlState();
        });
    };

    if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', init);
    else init();
})();
