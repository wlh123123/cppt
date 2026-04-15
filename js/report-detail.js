(() => {
    const STORAGE_REPORTS = 'reportInstances:v1';
    const STORAGE_TEMPLATES = 'reportTemplates:v1';

    const $ = (sel) => document.querySelector(sel);
    const $$ = (sel) => Array.from(document.querySelectorAll(sel));

    const toast = (msg, type = 'info') => window.UiDialog?.toast?.(String(msg || ''), { type });
    const escapeHtml = (s) => String(s ?? '').replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));

    const loadJson = (key, fallback) => {
        try {
            const raw = sessionStorage.getItem(key);
            if (!raw) return fallback;
            return JSON.parse(raw);
        } catch {
            return fallback;
        }
    };

    const saveJson = (key, value) => {
        try {
            sessionStorage.setItem(key, JSON.stringify(value));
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

    const getQuery = () => {
        try {
            return new URLSearchParams(location.search || '');
        } catch {
            return new URLSearchParams();
        }
    };

    const getRole = () => window.FrontAuthz?.getRole?.() || 'admin';

    const getReports = () => {
        const list = loadJson(STORAGE_REPORTS, []);
        return Array.isArray(list) ? list : [];
    };

    const setReports = (list) => saveJson(STORAGE_REPORTS, Array.isArray(list) ? list : []);

    const getTemplates = () => {
        const list = loadJson(STORAGE_TEMPLATES, []);
        return Array.isArray(list) ? list : [];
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
        const d = new Date();
        const yyyy = d.getFullYear();
        const mm = String(d.getMonth() + 1).padStart(2, '0');
        const dd = String(d.getDate()).padStart(2, '0');
        const today = `${yyyy}-${mm}-${dd}`;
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
        const d = new Date();
        const yyyy = d.getFullYear();
        const mm = String(d.getMonth() + 1).padStart(2, '0');
        const dd = String(d.getDate()).padStart(2, '0');
        const today = `${yyyy}-${mm}-${dd}`;
        const next = list.slice();
        next[idx] = { ...cur, components: getJobPersonalComponents(), updatedAt: today };
        saveJson(STORAGE_TEMPLATES, next);
    };

    const ensureJobGroupDefaultTemplateConfigured = () => {
        const list = getTemplates();
        const idx = list.findIndex(t => String(t.type) === 'job' && String(t.dimension) === 'group' && String(t.id || '') === 'tpl-4');
        if (idx === -1) return;
        const cur = list[idx];
        const comps = Array.isArray(cur.components) ? cur.components : [];
        if (comps.length) return;
        const d = new Date();
        const yyyy = d.getFullYear();
        const mm = String(d.getMonth() + 1).padStart(2, '0');
        const dd = String(d.getDate()).padStart(2, '0');
        const today = `${yyyy}-${mm}-${dd}`;
        const next = list.slice();
        next[idx] = { ...cur, components: getJobGroupComponents(), updatedAt: today };
        saveJson(STORAGE_TEMPLATES, next);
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
        return '-';
    };

    const statusLabel = (s) => {
        const v = String(s || '');
        if (v === 'issued') return '已发放';
        return '未发放';
    };

    const openModal = (id) => document.getElementById(id)?.classList.remove('hidden');
    const closeModal = (id) => document.getElementById(id)?.classList.add('hidden');

    const state = {
        role: 'admin',
        reportId: '',
        report: null,
        template: null,
        issuePick: new Set(),
        issueQ: '',
        exportSelected: new Set(),
        backendReady: false,
        allReports: []
    };

    const canManageReport = (report) => window.FrontAuthz?.canManageReport?.(report) ?? false;

    const mkCmp = (defId, title, desc, chart = 'auto') => ({
        id: `cmp-${defId}-${Math.floor(Math.random() * 9000 + 1000)}`,
        defId,
        title,
        desc,
        theme: 'default',
        chart,
        hidden: false
    });

    const buildDefaultComponentsForReport = (r) => {
        const type = String(r?.type || '');
        const dim = String(r?.dimension || '');
        if (type === 'job' && dim === 'personal') return getJobPersonalComponents();
        if (type === 'job' && dim === 'group') return getJobGroupComponents();
        if (type === 'personality' && dim === 'personal') return ([
            mkCmp('header', '报告头部信息', '姓名/班级/测评名称/测评时间/报告生成时间'),
            mkCmp('hollandTag', '霍兰德性格类型标签', '核心性格类型与总分'),
            mkCmp('hollandRadar', '性格六大维度雷达图', '六类型得分分布', 'radar'),
            mkCmp('advantages', '个人优势特质', '优势特质列表'),
            mkCmp('improve', '待提升特质', '提升建议'),
            mkCmp('career', '适配专业/职业推荐', '推荐方向'),
            mkCmp('hollandText', '性格综合解读文字', '综合解读'),
            mkCmp('privacy', '隐私提示、免责声明', '本报告包含学生个人隐私信息，请妥善保管')
        ]);
        if (type === 'personality' && dim === 'group') return ([
            mkCmp('header', '报告头部信息', '群体/测评名称/测评时间/报告生成时间'),
            mkCmp('hollandCount', '霍兰德六类型人数统计', '人数与占比'),
            mkCmp('hollandBar', '性格类型分布柱状图', '人数对比', 'bar'),
            mkCmp('hollandPie', '性格类型分布饼图', '占比', 'pie'),
            mkCmp('maskedList', '学生性格类型列表（脱敏）', '姓名+类型'),
            mkCmp('classSummary', '班级整体性格特征总结', '总结与建议'),
            mkCmp('privacy', '隐私提示、免责声明', '群体报告仅展示统计数据/脱敏信息，不包含个人隐私详情')
        ]);
        if (type === 'normal' && dim === 'personal') return ([
            mkCmp('header', '报告头部信息', '姓名/班级/测评名称/测评时间/报告生成时间'),
            mkCmp('personalScoreRank', '个人总分/排名/班级均分', '个人分数信息'),
            mkCmp('personalWrong', '个人错题/错题解析', '错题解析'),
            mkCmp('personalAdvice', '个人学习建议', '学习建议'),
            mkCmp('privacy', '隐私提示、免责声明', '本报告包含学生个人隐私信息，请妥善保管')
        ]);
        if (type === 'normal' && dim === 'group') return ([
            mkCmp('header', '报告头部信息', '群体/测评名称/测评时间/报告生成时间'),
            mkCmp('passRate', '班级平均分/及格率/优秀率', '班级指标', 'bar'),
            mkCmp('scoreDist', '班级分数段分布', '分布统计', 'bar'),
            mkCmp('classWrong', '班级高频错题', '高频错题'),
            mkCmp('classStudy', '班级整体学情分析', '学情分析'),
            mkCmp('privacy', '隐私提示、免责声明', '群体报告仅展示统计数据/脱敏信息，不包含个人隐私详情')
        ]);
        return [mkCmp('header', '报告头部信息', '基本信息'), mkCmp('privacy', '隐私提示、免责声明', '隐私提示与免责声明')];
    };

    const getComponentsForRender = () => {
        const r = state.report;
        if (!r) return [];
        const snap = Array.isArray(r.components) ? r.components : [];
        if (snap.length) return snap;
        const tpl = state.template;
        const fromTpl = (Array.isArray(tpl?.components) && tpl.components.length) ? tpl.components : [];
        if (fromTpl.length) return fromTpl;
        return buildDefaultComponentsForReport(r);
    };

    const listIssueCandidatesForParent = () => {
        const parent = state.report;
        if (!parent) return [];
        const ids = Array.isArray(parent.personReportIds) ? parent.personReportIds.map(String).filter(Boolean) : [];
        const byId = new Map((Array.isArray(state.allReports) ? state.allReports : []).map(r => [String(r?.id || ''), r]));
        return ids.map(id => byId.get(id)).filter(Boolean).map(r0 => ({
            reportId: String(r0.id || ''),
            studentId: String(r0.studentId || ''),
            name: String(r0.studentName || ''),
            cls: String(r0.studentClass || ''),
            no: String(r0.studentNo || '')
        }));
    };

    const updateButtons = () => {
        const issueBtn = $('#rd-issue');
        const delBtn = $('#rd-delete');
        const regenBtn = $('#rd-regenerate');

        const r = state.report;
        if (!r) return;
        const isPersonal = String(r.dimension) === 'personal';
        const canIssue = canManageReport(r) && !r.archived && isPersonal && String(r.status) === 'unissued';
        const canDelete = false;
        const canRegenerate = false;

        if (issueBtn) issueBtn.style.display = canIssue ? '' : 'none';
        if (delBtn) delBtn.style.display = canDelete ? '' : 'none';
        if (regenBtn) regenBtn.style.display = canRegenerate ? '' : 'none';

        const recordsCard = $('#rd-issue-records-card');
        if (recordsCard) recordsCard.style.display = isPersonal ? '' : 'none';
    };

    const renderContent = () => {
        const box = $('#rd-content');
        if (!box || !state.report) return;
        const components = getComponentsForRender();
        const visible = (components || []).filter(c => !c?.hidden);
        if (!visible.length) {
            box.innerHTML = '<div style="padding:10px;color:rgba(17,17,17,.55);">模板尚未配置组件或组件均隐藏。</div>';
            return;
        }
        const rr = window.ReportRenderer;
        if (rr?.renderFromComponents) {
            box.innerHTML = rr.renderFromComponents({ report: state.report, components: visible });
            return;
        }
        box.innerHTML = visible.map(c => `<div style="padding:10px;color:rgba(17,17,17,.55);">${String(c.title || '')}</div>`).join('');
    };

    const renderMeta = () => {
        const title = $('#rd-title');
        const meta = $('#rd-meta');
        const r = state.report;
        if (!r) return;
        if (title) title.textContent = `报告详情 · ${String(r.name || '')}`;
        if (meta) meta.textContent = `${typeLabel(r.type)} · ${dimLabel(r.dimension)} · 状态：${statusLabel(r.status)} · 创建：${String(r.createdAt || '')}`;
    };

    const renderNoPermission = () => {
        const title = $('#rd-title');
        const meta = $('#rd-meta');
        const box = $('#rd-content');
        if (title) title.textContent = '无权限查看';
        if (meta) meta.textContent = '该报告未发放给当前学生或不符合查看条件。';
        if (box) box.innerHTML = '<div style="padding:10px;color:rgba(17,17,17,.55);">权限不足，无法查看该报告内容。</div>';
        const recordsCard = $('#rd-issue-records-card');
        if (recordsCard) recordsCard.style.display = 'none';
        const issueBtn = $('#rd-issue');
        const delBtn = $('#rd-delete');
        const regenBtn = $('#rd-regenerate');
        if (issueBtn) issueBtn.style.display = 'none';
        if (delBtn) delBtn.style.display = 'none';
        if (regenBtn) regenBtn.style.display = 'none';
    };

    const renderIssueRecords = () => {
        const empty = $('#rd-issue-records-empty');
        const table = $('#rd-issue-records-table');
        const body = $('#rd-issue-records-body');
        if (!empty || !table || !body || !state.report) return;
        const rows = Array.isArray(state.report.issueRecords) ? state.report.issueRecords : [];
        empty.classList.toggle('hidden', rows.length > 0);
        table.classList.toggle('hidden', rows.length === 0);
        body.innerHTML = rows.map(r => `
            <tr>
                <td>${String(r.at || '')}</td>
                <td>${Number(r.count) || 0}</td>
                <td>${String(r.status || '')}</td>
            </tr>
        `).join('');
    };

    const syncExportOkDisabled = () => {
        const btnOk = $('#rd-export-ok');
        if (!btnOk) return;
        const mode = ($$('input[name="rd-export-mode"]').find(x => x.checked)?.value) || 'full';
        const needPrivacy = state.role === 'teacher' && state.report?.dimension === 'personal';
        const privacyOk = Boolean($('#rd-export-privacy-ok')?.checked);
        const needSelect = mode === 'selected';
        const anySelected = state.exportSelected.size > 0;
        btnOk.disabled = (needPrivacy && !privacyOk) || (needSelect && !anySelected);
    };

    const openExport = () => {
        const list = $('#rd-export-selected-list');
        const wrap = $('#rd-export-selected-wrap');
        const privacy = $('#rd-export-privacy-wrap');
        const ok = $('#rd-export-privacy-ok');
        const btnOk = $('#rd-export-ok');
        if (!wrap || !privacy || !btnOk) return;

        const components = getComponentsForRender();
        if (list) {
            const visible = components.filter(c => !c.hidden);
            state.exportSelected = new Set(visible.map(c => String(c.id || '')).filter(Boolean));
            list.innerHTML = visible.map(c => `
                <label class="checkbox-label"><input type="checkbox" data-rd-export-comp="1" value="${String(c.id || '')}" checked> ${String(c.title || '')}</label>
            `).join('') || '<div style="color:rgba(17,17,17,.55);">暂无可选组件</div>';
        }

        const showPrivacy = state.role === 'teacher' && state.report?.dimension === 'personal';
        privacy.classList.toggle('hidden', !showPrivacy);
        if (ok) ok.checked = false;
        syncExportMode();
        syncExportOkDisabled();

        list?.querySelectorAll?.('input[data-rd-export-comp="1"]')?.forEach?.(cb => {
            cb.addEventListener('change', () => {
                const id = String(cb.value || '');
                if (!id) return;
                if (cb.checked) state.exportSelected.add(id);
                else state.exportSelected.delete(id);
                syncExportOkDisabled();
            });
        });

        openModal('rd-export-modal');
    };

    const exportFullPdf = () => {
        if (!state.report) return;
        const rr = window.ReportRenderer;
        const components = getComponentsForRender();
        const html = rr?.renderFromComponents
            ? rr.renderFromComponents({ report: state.report, components, componentIds: null })
            : String($('#rd-content')?.innerHTML || '');
        const win = window.open('', '_blank');
        if (!win) {
            toast('无法打开导出窗口，请检查浏览器拦截设置', 'warning');
            return;
        }
        win.document.open();
        win.document.write(`<!DOCTYPE html><html lang="zh-CN"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"><title>导出PDF</title><link rel="stylesheet" href="css/reset.css"><link rel="stylesheet" href="css/variables.css"><link rel="stylesheet" href="css/layout.css"><link rel="stylesheet" href="css/content.css"><style>body{background:#fff}#print-wrap{padding:14px} @media print{#print-wrap{padding:0}}</style></head><body><div id="print-wrap">${html}</div><script>window.onload=function(){setTimeout(function(){window.print();},200);};<\/script></body></html>`);
        win.document.close();
        toast('已打开打印窗口，请选择“另存为PDF”', 'success');
    };

    const syncExportMode = () => {
        const v = ($$('input[name="rd-export-mode"]').find(x => x.checked)?.value) || 'full';
        const wrap = $('#rd-export-selected-wrap');
        if (wrap) wrap.classList.toggle('hidden', v !== 'selected');
        syncExportOkDisabled();
    };

    const openIssueModal = () => {
        const report = state.report;
        if (!report) return;
        if (String(report.dimension) !== 'personal') {
            toast('群体报告不允许发放', 'warning');
            return;
        }
        if (!canManageReport(report)) {
            toast('权限不足，无法发放', 'warning');
            return;
        }
        if (report.archived) return;
        if (String(report.status) !== 'unissued') return;
        const isParent = Array.isArray(report.personReportIds) && report.personReportIds.length > 0;
        const isChild = !isParent;
        if (isChild) {
            const ok = window.UiDialog?.confirm
                ? window.UiDialog.confirm('确认发放该个人报告给对应学生？')
                : Promise.resolve(confirm('确认发放该个人报告给对应学生？'));
            ok.then((yes) => { if (yes) doIssueChildSelf(); });
            return;
        }

        state.issuePick = new Set();
        state.issueQ = '';
        const title = $('#rd-issue-title');
        if (title) title.textContent = `当前报告：${String(report.name || '')}`;
        const search = $('#rd-issue-search');
        if (search) search.value = '';
        const all = $('#rd-issue-all');
        if (all) all.checked = false;
        renderIssueModalRows();
        openModal('rd-issue-modal');
    };

    const renderIssueModalRows = () => {
        const tbody = $('#rd-issue-tbody');
        if (!tbody || !state.report) return;
        const q = String(state.issueQ || '').trim().toLowerCase();
        const rows = listIssueCandidatesForParent().filter(s => {
            if (!q) return true;
            const hay = `${s.name || ''}${s.no || ''}${s.cls || ''}`.toLowerCase();
            return hay.includes(q);
        });
        tbody.innerHTML = rows.map(s => `
            <tr>
                <td><input type="checkbox" data-rd-stu="1" value="${escapeHtml(String(s.reportId || ''))}" ${state.issuePick.has(String(s.reportId || '')) ? 'checked' : ''}></td>
                <td>${escapeHtml(String(s.name || ''))}</td>
                <td>${escapeHtml(String(s.cls || ''))}</td>
                <td>${escapeHtml(String(s.no || ''))}</td>
            </tr>
        `).join('') || `<tr><td colspan="4" style="padding:14px;color:rgba(17,17,17,.55);">暂无匹配学生。</td></tr>`;
        tbody.querySelectorAll('input[data-rd-stu="1"]').forEach(cb => {
            cb.addEventListener('change', () => {
                const id = String(cb.value || '');
                if (!id) return;
                if (cb.checked) state.issuePick.add(id);
                else state.issuePick.delete(id);
            });
        });
    };

    const doIssueChildSelf = async () => {
        const report = state.report;
        if (!report) return;
        const sid = String(report.studentId || '').trim();
        if (!sid) {
            toast('缺少学生信息，无法发放', 'warning');
            return;
        }
        const now = new Date();
        const yyyy = now.getFullYear();
        const mm = String(now.getMonth() + 1).padStart(2, '0');
        const dd = String(now.getDate()).padStart(2, '0');
        const stamp = `${yyyy}-${mm}-${dd}`;

        const nextChild = {
            ...report,
            status: 'issued',
            issuedAt: stamp,
            recipients: [sid],
            issueRecords: [
                ...(Array.isArray(report.issueRecords) ? report.issueRecords : []),
                { at: stamp, count: 1, status: 'success' }
            ]
        };
        state.report = nextChild;

        const jobs = [];
        if (state.backendReady) {
            jobs.push(apiRequest('/api/report-instances/upsert', { method: 'POST', body: JSON.stringify(nextChild) }));
            const pid = String(report.parentId || '').trim();
            if (pid) {
                try {
                    const parent = await apiRequest(`/api/report-instances/${encodeURIComponent(pid)}`);
                    if (parent) {
                        const recipients = new Set(Array.isArray(parent.recipients) ? parent.recipients.map(String) : []);
                        recipients.add(sid);
                        const nextParent = {
                            ...parent,
                            status: 'issued',
                            issuedAt: parent.issuedAt || stamp,
                            recipients: Array.from(recipients),
                            issueRecords: [
                                ...(Array.isArray(parent.issueRecords) ? parent.issueRecords : []),
                                { at: stamp, count: 1, status: 'success' }
                            ]
                        };
                        jobs.push(apiRequest('/api/report-instances/upsert', { method: 'POST', body: JSON.stringify(nextParent) }));
                    }
                } catch {
                }
            }
            Promise.allSettled(jobs).catch(() => {});
        } else {
            const list = getReports();
            const idx = list.findIndex(x => String(x.id) === String(state.reportId));
            if (idx !== -1) {
                list[idx] = nextChild;
                setReports(list);
            }
        }

        renderMeta();
        renderIssueRecords();
        updateButtons();
        toast('发放成功', 'success');
    };

    const doIssue = () => {
        if (!state.report) return;
        if (!state.issuePick.size) {
            toast('请选择接收人', 'warning');
            return;
        }
        const now = new Date();
        const yyyy = now.getFullYear();
        const mm = String(now.getMonth() + 1).padStart(2, '0');
        const dd = String(now.getDate()).padStart(2, '0');
        const stamp = `${yyyy}-${mm}-${dd}`;
        const byId = new Map((Array.isArray(state.allReports) ? state.allReports : []).map(r => [String(r?.id || ''), r]));
        const pickedChildIds = Array.from(state.issuePick).map(String).filter(Boolean);
        const pickedChildren = pickedChildIds.map(id => byId.get(id)).filter(Boolean);
        const recipientStudentIds = pickedChildren.map(r0 => String(r0?.studentId || '')).filter(Boolean);
        const nextParent = {
            ...state.report,
            status: 'issued',
            issuedAt: stamp,
            recipients: recipientStudentIds,
            issueRecords: [
                ...(Array.isArray(state.report.issueRecords) ? state.report.issueRecords : []),
                { at: stamp, count: recipientStudentIds.length, status: 'success' }
            ]
        };
        state.report = nextParent;

        const nextChildren = pickedChildren.map(r0 => ({
            ...r0,
            status: 'issued',
            issuedAt: stamp,
            recipients: [String(r0.studentId || '')].filter(Boolean),
            issueRecords: [
                ...(Array.isArray(r0.issueRecords) ? r0.issueRecords : []),
                { at: stamp, count: 1, status: 'success' }
            ]
        }));

        if (state.backendReady) {
            const jobs = [
                apiRequest('/api/report-instances/upsert', { method: 'POST', body: JSON.stringify(nextParent) }),
                ...nextChildren.map(r0 => apiRequest('/api/report-instances/upsert', { method: 'POST', body: JSON.stringify(r0) }))
            ];
            Promise.allSettled(jobs).catch(() => {});
        } else {
            const list = getReports();
            const idx = list.findIndex(x => String(x.id) === String(state.reportId));
            if (idx !== -1) {
                list[idx] = nextParent;
                setReports(list);
            }
        }
        closeModal('rd-issue-modal');
        renderMeta();
        renderIssueRecords();
        updateButtons();
        toast('发放成功', 'success');
    };

    const doDelete = () => {
        if (!state.report) return;
        if (!canManageReport(state.report)) {
            toast('权限不足，无法删除', 'warning');
            return;
        }
        if (state.report.archived) return;
        if (state.backendReady) {
            apiRequest(`/api/report-instances/${encodeURIComponent(String(state.reportId))}`, { method: 'DELETE' })
                .catch((e) => toast(`后端删除失败：${e?.message || e}`, 'warning'));
        } else {
            const list = getReports().filter(x => String(x.id) !== String(state.reportId));
            setReports(list);
        }
        toast('已删除', 'success');
        window.location.href = 'index.html#report-center';
    };

    const openDelete = () => {
        if (!state.report) return;
        if (!canManageReport(state.report)) {
            toast('权限不足，无法删除', 'warning');
            return;
        }
        if (state.report.archived) return;
        const nameEl = document.getElementById('rd-delete-name');
        if (nameEl) nameEl.textContent = String(state.report.name || '');
        openModal('rd-delete-modal');
    };

    const doRegenerate = () => {
        if (!state.report) return;
        if (!canManageReport(state.report)) {
            toast('权限不足，无法重新生成', 'warning');
            return;
        }
        if (state.report.archived) return;
        if (!state.backendReady) {
            toast('后端不可用，无法重新生成', 'warning');
            return;
        }
        const rid = String(state.reportId || '').trim();
        if (!rid) return;
        const ok = window.confirm('确认重新生成该报告？重新生成会基于最新作答重新计算并覆盖报告内容。');
        if (!ok) return;
        toast('正在重新生成...', 'info');
        apiRequest(`/api/report-instances/${encodeURIComponent(rid)}/regenerate`, { method: 'POST' })
            .then(() => {
                toast('重新生成成功', 'success');
                window.setTimeout(() => window.location.reload(), 300);
            })
            .catch((e) => toast(`重新生成失败：${e?.message || e}`, 'error'));
    };

    const bind = () => {
        state.role = getRole();

        $('#rd-back')?.addEventListener('click', () => window.location.href = 'index.html#report-center');
        $('#rd-export')?.addEventListener('click', openExport);
        $('#rd-issue')?.addEventListener('click', openIssueModal);
        $('#rd-delete')?.addEventListener('click', openDelete);
        document.getElementById('rd-delete-ok')?.addEventListener('click', doDelete);
        $('#rd-regenerate')?.addEventListener('click', doRegenerate);

        $$('input[name="rd-export-mode"]').forEach(r => r.addEventListener('change', syncExportMode));
        $('#rd-export-privacy-ok')?.addEventListener('change', (e) => {
            syncExportOkDisabled();
        });
        $('#rd-export-ok')?.addEventListener('click', () => {
            const mode = ($$('input[name="rd-export-mode"]').find(x => x.checked)?.value) || 'full';
            if (mode === 'selected' && !state.exportSelected.size) {
                toast('请选择要导出的组件', 'warning');
                return;
            }
            closeModal('rd-export-modal');
            const rr = window.ReportRenderer;
            const components = getComponentsForRender();
            const ids = mode === 'selected' ? Array.from(state.exportSelected) : null;
            const html = rr?.renderFromComponents
                ? rr.renderFromComponents({ report: state.report, components, componentIds: ids })
                : String($('#rd-content')?.innerHTML || '');
            const win = window.open('', '_blank');
            if (!win) {
                toast('无法打开导出窗口，请检查浏览器拦截设置', 'warning');
                return;
            }
            win.document.open();
            win.document.write(`<!DOCTYPE html><html lang="zh-CN"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"><title>导出PDF</title><link rel="stylesheet" href="css/reset.css"><link rel="stylesheet" href="css/variables.css"><link rel="stylesheet" href="css/layout.css"><link rel="stylesheet" href="css/content.css"><style>body{background:#fff}#print-wrap{padding:14px} @media print{#print-wrap{padding:0}}</style></head><body><div id="print-wrap">${html}</div><script>window.onload=function(){setTimeout(function(){window.print();},200);};<\/script></body></html>`);
            win.document.close();
            toast('已打开打印窗口，请选择“另存为PDF”', 'success');
        });

        $('#rd-issue-all')?.addEventListener('change', (e) => {
            const checked = Boolean(e.target?.checked);
            const q = String(state.issueQ || '').trim().toLowerCase();
            const ids = listIssueCandidatesForParent()
                .filter(s => {
                    if (!q) return true;
                    const hay = `${s.name || ''}${s.no || ''}${s.cls || ''}`.toLowerCase();
                    return hay.includes(q);
                })
                .map(x => String(x.reportId || '')).filter(Boolean);
            if (checked) ids.forEach(id => state.issuePick.add(id));
            else ids.forEach(id => state.issuePick.delete(id));
            $('#rd-issue-tbody')?.querySelectorAll?.('input[data-rd-stu="1"]')?.forEach?.(cb => { cb.checked = state.issuePick.has(String(cb.value || '')); });
        });
        $('#rd-issue-search')?.addEventListener('input', (e) => {
            state.issueQ = String(e.target?.value || '');
            renderIssueModalRows();
        });
        $('#rd-issue-ok')?.addEventListener('click', doIssue);

        document.body.addEventListener('click', (e) => {
            const close = e.target?.closest?.('[data-rd-close]');
            if (!close) return;
            const k = close.getAttribute('data-rd-close');
            if (k === 'export') closeModal('rd-export-modal');
            if (k === 'issue') closeModal('rd-issue-modal');
            if (k === 'delete') closeModal('rd-delete-modal');
        });
    };

    const init = () => {
        seedTemplatesIfNeeded();
        ensureJobPersonalDefaultTemplateConfigured();
        ensureJobGroupDefaultTemplateConfigured();
        const id = String(getQuery().get('id') || '').trim();
        state.reportId = id;
        apiRequest(`/api/report-instances/${encodeURIComponent(String(id))}`)
            .then((report) => {
                if (!report) throw new Error('报告不存在');
                state.backendReady = true;
                state.report = report;
                const tplId = report?.templateId;
                const jobs = [];
                jobs.push(apiRequest('/api/report-templates')
                    .then((list) => { if (Array.isArray(list) && list.length) saveJson(STORAGE_TEMPLATES, list); })
                    .catch(() => {}));
                if (tplId != null && String(tplId).trim()) {
                    jobs.push(apiRequest(`/api/report-templates/${encodeURIComponent(String(tplId))}`)
                        .then((tpl) => { state.template = tpl || null; })
                        .catch(() => {}));
                }
                if (String(report?.dimension || '') === 'personal' && Array.isArray(report?.personReportIds) && report.personReportIds.length) {
                    jobs.push(apiRequest('/api/report-instances?dimension=personal')
                        .then((list) => { state.allReports = Array.isArray(list) ? list : []; })
                        .catch(() => { state.allReports = []; }));
                }
                return Promise.allSettled(jobs);
            })
            .catch(() => {
                state.backendReady = false;
                const report = getReports().find(x => String(x.id) === id) || null;
                if (!report) {
                    $('#rd-title').textContent = '报告不存在';
                    $('#rd-content').innerHTML = '<div style="padding:10px;color:rgba(17,17,17,.55);">报告不存在或已删除。</div>';
                    return;
                }
                state.report = report;
                state.allReports = getReports();
                state.template = getTemplates().find(t => String(t.id) === String(report.templateId)) || null;
            })
            .finally(() => {
                if (!state.report) return;
                bind();
                if (!(window.FrontAuthz?.canViewReport?.(state.report) ?? true)) {
                    renderNoPermission();
                    return;
                }
                if (!state.template) {
                    state.template = { id: `tpl-fallback-${state.report.id}`, name: '默认模板', type: String(state.report.type || ''), dimension: String(state.report.dimension || ''), components: [] };
                }
                renderContent();
                const aid = String(state.report.assessmentId || '').trim();
                const sid = String(state.report.studentId || '').trim();
                if (state.backendReady && aid && sid && String(state.report.type || '') === 'job') {
                    apiRequest(`/api/assessments/${encodeURIComponent(aid)}/attempts?userId=${encodeURIComponent(sid)}`)
                        .then((list) => {
                            const arr = Array.isArray(list) ? list : [];
                            const latest = arr[0] || null;
                            if (!latest?.attemptId) return null;
                            return apiRequest(`/api/assessments/${encodeURIComponent(aid)}/attempts/${encodeURIComponent(String(latest.attemptId))}`);
                        })
                        .then((detail) => {
                            if (detail?.jobFit) {
                                state.report.jobFit = detail.jobFit;
                                renderContent();
                            }
                        })
                        .catch(() => {});
                }
                renderMeta();
                renderIssueRecords();
                updateButtons();
                syncExportMode();
                const autoExport = String(getQuery().get('autoExport') || '') === '1';
                if (autoExport) {
                    exportFullPdf();
                    setTimeout(() => {
                        try { window.close(); } catch {
                        }
                    }, 300);
                }
            });
    };

    if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', init);
    else init();
})();
