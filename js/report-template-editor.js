(() => {
    const $ = (sel) => document.querySelector(sel);
    const $$ = (sel) => Array.from(document.querySelectorAll(sel));

    const toast = (msg, type = 'info') => window.UiDialog?.toast?.(String(msg || ''), { type });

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

    const nowDate = () => {
        const d = new Date();
        const yyyy = d.getFullYear();
        const mm = String(d.getMonth() + 1).padStart(2, '0');
        const dd = String(d.getDate()).padStart(2, '0');
        return `${yyyy}-${mm}-${dd}`;
    };

    const getQuery = () => {
        try {
            return new URLSearchParams(location.search || '');
        } catch {
            return new URLSearchParams();
        }
    };

    const openModal = (id) => document.getElementById(id)?.classList.remove('hidden');
    const closeModal = (id) => document.getElementById(id)?.classList.add('hidden');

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

    const makeComponentDefs = () => {
        const defs = [
            { id: 'header', title: '报告头部信息', cat: 'common', required: true, desc: '姓名/班级/测评名称/测评时间/报告生成时间' },
            { id: 'privacy', title: '隐私提示、免责声明', cat: 'common', required: true, desc: '隐私提示与免责声明' },

            { id: 'hollandTag', title: '霍兰德性格类型标签', cat: 'personal', required: true, desc: '核心性格类型与总分' },
            { id: 'hollandRadar', title: '性格六大维度雷达图', cat: 'personal', required: true, desc: '六类型得分分布' },
            { id: 'advantages', title: '个人优势特质', cat: 'personal', required: true, desc: '优势特质列表' },
            { id: 'improve', title: '待提升特质', cat: 'personal', required: false, desc: '提升建议' },
            { id: 'career', title: '适配专业/职业推荐', cat: 'personal', required: false, desc: '推荐方向' },
            { id: 'hollandText', title: '性格综合解读文字', cat: 'personal', required: true, desc: '综合解读' },

            { id: 'hollandCount', title: '霍兰德六类型人数统计', cat: 'group', required: true, desc: '人数与占比' },
            { id: 'hollandBar', title: '性格类型分布柱状图', cat: 'group', required: true, desc: '人数对比' },
            { id: 'hollandPie', title: '性格类型分布饼图', cat: 'group', required: false, desc: '占比' },
            { id: 'maskedList', title: '学生性格类型列表（脱敏）', cat: 'group', required: false, desc: '姓名+类型' },
            { id: 'classSummary', title: '班级整体性格特征总结', cat: 'group', required: true, desc: '总结与建议' },

            { id: 'aiComment', title: 'AI综合点评', cat: 'personal', required: true, desc: '综合评价与建议' },
            { id: 'jobFitGauge', title: '岗位胜任度（仪表盘）', cat: 'personal', required: false, desc: '仪表盘展示胜任度与维度得分' },
            { id: 'jobFitRank', title: '岗位胜任排名', cat: 'personal', required: false, desc: '展示专业/学院范围排名' },
            { id: 'jobRadar', title: '岗位能力雷达图', cat: 'personal', required: true, desc: '技能分布与差距' },
            { id: 'scoreBars', title: '各技能维度得分条', cat: 'personal', required: true, desc: '得分等级' },
            { id: 'wrongList', title: '个人错题列表', cat: 'personal', required: true, desc: '错题与解析' },
            { id: 'weakPoint', title: '薄弱知识点/技能点说明', cat: 'personal', required: false, desc: '薄弱分析' },
            { id: 'improvePlan', title: '个人提升建议', cat: 'personal', required: true, desc: '提升步骤与规划' },
            { id: 'resource', title: '学习/练习资源推荐', cat: 'personal', required: false, desc: '推荐资源' },

            { id: 'scoreDist', title: '班级分数段分布', cat: 'group', required: true, desc: '分布统计' },
            { id: 'scoreSummary', title: '班级平均分/最高分/最低分', cat: 'group', required: true, desc: '整体成绩' },
            { id: 'classRadar', title: '班级整体能力雷达图', cat: 'group', required: true, desc: '平均分布' },
            { id: 'wrongTop', title: '高频错题TopN', cat: 'group', required: true, desc: '高频错题' },
            { id: 'classWeak', title: '班级共性薄弱技能', cat: 'group', required: true, desc: '共性短板' },
            { id: 'teachAdvice', title: '班级整体教学/训练建议', cat: 'group', required: false, desc: '教学建议' },
            { id: 'jobMajorFit', title: '专业岗位胜任情况', cat: 'group', required: false, desc: '按专业统计胜任情况' },
            { id: 'jobCoreSkill', title: '学院岗位核心技能掌握情况', cat: 'group', required: false, desc: '按维度统计核心技能掌握情况' },
            { id: 'jobCollegePostFit', title: '学院岗位胜任情况', cat: 'group', required: false, desc: '按岗位统计胜任情况' },
            { id: 'jobMajorDim', title: '各专业岗位技能胜任情况', cat: 'group', required: false, desc: '按维度对比各专业胜任情况' },

            { id: 'personalScoreRank', title: '个人总分/排名/班级均分', cat: 'personal', required: true, desc: '个人分数信息' },
            { id: 'personalWrong', title: '个人错题/错题解析', cat: 'personal', required: false, desc: '错题解析' },
            { id: 'personalAdvice', title: '个人学习建议', cat: 'personal', required: false, desc: '学习建议' },
            { id: 'passRate', title: '班级平均分/及格率/优秀率', cat: 'group', required: true, desc: '班级指标' },
            { id: 'classWrong', title: '班级高频错题', cat: 'group', required: false, desc: '高频错题' },
            { id: 'classStudy', title: '班级整体学情分析', cat: 'group', required: false, desc: '学情分析' }
        ];

        const byId = new Map(defs.map(d => [d.id, d]));
        return { defs, byId };
    };

    const pickAllowedDefs = (tpl, defs) => {
        const type = String(tpl.type || '');
        const dim = String(tpl.dimension || '');
        const allowedCats = new Set(['common']);
        if (type === 'normal') {
            allowedCats.add('personal');
            allowedCats.add('group');
        } else {
            if (dim === 'personal') allowedCats.add('personal');
            if (dim === 'group') allowedCats.add('group');
        }

        const allowByType = (d) => {
            if (d.id === 'header' || d.id === 'privacy') return true;
            if (type === 'personality') return new Set(['hollandTag', 'hollandRadar', 'advantages', 'improve', 'career', 'hollandText', 'hollandCount', 'hollandBar', 'hollandPie', 'maskedList', 'classSummary']).has(d.id);
            if (type === 'job') return new Set(['aiComment', 'jobFitGauge', 'jobFitRank', 'jobRadar', 'scoreBars', 'wrongList', 'weakPoint', 'improvePlan', 'resource', 'scoreDist', 'scoreSummary', 'classRadar', 'wrongTop', 'classWeak', 'teachAdvice', 'jobMajorFit', 'jobCoreSkill', 'jobCollegePostFit', 'jobMajorDim']).has(d.id);
            if (type === 'normal') return new Set(['personalScoreRank', 'personalWrong', 'personalAdvice', 'scoreDist', 'passRate', 'classWrong', 'classStudy']).has(d.id);
            return true;
        };

        return defs.filter(d => allowedCats.has(d.cat) && allowByType(d));
    };

    const requiredByTemplate = () => [];

    const state = {
        tpl: null,
        components: [],
        selectedId: '',
        draggingId: '',
        previewDimension: 'personal',
        draggingDefId: ''
    };

    const buildTemplateFromQuery = () => {
        const q = getQuery();
        const id = String(q.get('id') || '').trim();
        const type = String(q.get('type') || 'personality');
        const dimension = String(q.get('dimension') || 'personal');
        const name = String(q.get('name') || '').trim() || `${typeLabel(type)}-${dimLabel(dimension)}模板`;
        return {
            id: id || `tpl-${Date.now()}`,
            name,
            type,
            dimension,
            createdAt: nowDate(),
            updatedAt: nowDate(),
            isDefault: false
        };
    };

    const fetchTemplate = async (id) => {
        if (!id) return null;
        return apiRequest(`/api/report-templates/${encodeURIComponent(String(id))}`);
    };

    const createTemplate = async (tpl) => {
        return apiRequest('/api/report-templates', {
            method: 'POST',
            body: JSON.stringify({
                name: String(tpl.name || '').trim(),
                type: String(tpl.type || '').trim(),
                dimension: String(tpl.dimension || '').trim()
            })
        });
    };

    const saveTemplate = async (tpl, components) => {
        const id = tpl?.id;
        if (!id) return null;
        return apiRequest(`/api/report-templates/${encodeURIComponent(String(id))}`, {
            method: 'PUT',
            body: JSON.stringify({
                name: String(tpl.name || '').trim(),
                components: (components || []).map(c => ({
                    id: null,
                    defId: c.defId,
                    title: c.title,
                    desc: c.desc,
                    theme: c.theme,
                    chart: c.chart,
                    hidden: Boolean(c.hidden)
                }))
            })
        });
    };

    const normalizeComponents = (tpl, allowedById) => {
        const list = Array.isArray(tpl.components) ? tpl.components : [];
        return list
            .filter(c => c && typeof c === 'object' && allowedById.has(String(c.defId)))
            .map(c => ({
                id: String(c.id || `cmp-${Date.now()}-${Math.floor(Math.random() * 9000 + 1000)}`),
                defId: String(c.defId),
                title: String(c.title || ''),
                desc: String(c.desc || ''),
                theme: String(c.theme || 'default'),
                chart: String(c.chart || 'auto'),
                hidden: Boolean(c.hidden)
            }));
    };

    const ensureDefaultCanvas = (tpl, allowedById) => {
        if (!tpl) return;
        if ((state.components || []).length) return;
        const type = String(tpl.type || '');
        const dim = String(tpl.dimension || '');
        const pick = (arr) => arr.filter(id => allowedById.has(id));
        let defIds = [];
        if (type === 'personality') {
            if (dim === 'group') defIds = pick(['header', 'hollandCount', 'hollandBar', 'classSummary', 'privacy']);
            else defIds = pick(['header', 'hollandTag', 'hollandRadar', 'advantages', 'hollandText', 'privacy']);
        } else if (type === 'job') {
            if (dim === 'group') defIds = pick(['header', 'scoreDist', 'scoreSummary', 'classRadar', 'wrongTop', 'classWeak', 'teachAdvice', 'privacy']);
            else defIds = pick(['header', 'jobFitGauge', 'jobFitRank', 'aiComment', 'jobRadar', 'scoreBars', 'wrongList', 'improvePlan', 'privacy']);
        } else if (type === 'normal') {
            if (dim === 'group') defIds = pick(['header', 'scoreDist', 'passRate', 'classWrong', 'classStudy', 'privacy']);
            else defIds = pick(['header', 'personalScoreRank', 'personalWrong', 'personalAdvice', 'privacy']);
        } else {
            defIds = pick(['header', 'privacy']);
        }
        const { byId } = makeComponentDefs();
        state.components = defIds.map(defId => {
            const def = byId.get(defId);
            return {
                id: `cmp-${Date.now()}-${Math.floor(Math.random() * 9000 + 1000)}`,
                defId,
                title: String(def?.title || ''),
                desc: String(def?.desc || ''),
                theme: 'default',
                chart: 'auto',
                hidden: false
            };
        });
    };

    const setSelected = (id) => {
        state.selectedId = String(id || '');
        renderCanvas();
        renderProps();
    };

    const renderHeader = () => {
        const title = $('#rte-page-title');
        const meta = $('#rte-page-meta');
        if (!state.tpl) return;
        if (title) title.textContent = `模板编辑器 · ${state.tpl.name}`;
        if (meta) meta.textContent = `${typeLabel(state.tpl.type)} · ${dimLabel(state.tpl.dimension)}`;
    };

    const renderComponentsPanel = () => {
        const personalBox = $('#rte-components-personal');
        const groupBox = $('#rte-components-group');
        const commonBox = $('#rte-components-common');
        if (!personalBox || !groupBox || !commonBox) return;
        if (!state.tpl) return;

        const { defs } = makeComponentDefs();
        const allowed = pickAllowedDefs(state.tpl, defs);

        const mkBtn = (d) => {
            return `
                <div class="rte-component" draggable="true" data-def="${d.id}">
                    <div class="rte-component-title">${d.title}</div>
                    <div class="rte-component-desc">${d.desc}</div>
                </div>
            `;
        };

        const personal = allowed.filter(x => x.cat === 'personal').map(mkBtn).join('');
        const group = allowed.filter(x => x.cat === 'group').map(mkBtn).join('');
        const common = allowed.filter(x => x.cat === 'common').map(mkBtn).join('');
        personalBox.innerHTML = personal || '<div style="padding:8px 0;color:rgba(17,17,17,.45);font-size:12px;">无可用个人组件</div>';
        groupBox.innerHTML = group || '<div style="padding:8px 0;color:rgba(17,17,17,.45);font-size:12px;">无可用群体组件</div>';
        commonBox.innerHTML = common || '';

        const canvasDefs = new Set((state.components || []).map(x => String(x.defId)));
        $$('.rte-component[data-def]').forEach(btn => {
            const id = btn.getAttribute('data-def');
            if (!id) return;
            btn.classList.toggle('is-used', canvasDefs.has(id));
        });

        $$('.rte-component[data-def]').forEach(el => {
            el.addEventListener('dragstart', (e) => {
                const defId = String(el.getAttribute('data-def') || '');
                if (!defId) return;
                state.draggingDefId = defId;
                try {
                    if (e.dataTransfer) {
                        e.dataTransfer.effectAllowed = 'copy';
                        try { e.dataTransfer.setData('application/x-rte-def', defId); } catch { }
                        try { e.dataTransfer.setData('text/plain', defId); } catch { }
                        try { e.dataTransfer.setData('text', defId); } catch { }
                    }
                } catch {
                }
                el.classList.add('is-dragging');
            });
            el.addEventListener('dragend', () => {
                el.classList.remove('is-dragging');
                state.draggingDefId = '';
            });
        });
    };

    const renderCanvas = () => {
        const canvas = $('#rte-canvas');
        if (!canvas) return;
        const { byId } = makeComponentDefs();
        const selected = String(state.selectedId || '');
        const list = state.components || [];

        const renderFullReport = (components) => {
            const rr = window.ReportRenderer;
            if (!rr?.renderFromComponents || !state.tpl) {
                return '';
            }
            const report = {
                id: String(state.tpl.id || ''),
                name: String(state.tpl.name || ''),
                type: String(state.tpl.type || 'job'),
                dimension: String(state.tpl.type) === 'normal' ? 'personal' : (String(state.tpl.dimension || 'personal') === 'group' ? 'group' : 'personal'),
                evalSeries: []
            };
            const html = rr.renderFromComponents({ report, components: components || [] });
            try {
                const doc = new DOMParser().parseFromString(html, 'text/html');
                doc.querySelectorAll('.rr-empty').forEach(x => x.remove());
                const wrap = doc.querySelector('.rr-wrap');
                return `<div id="report-detail-page">${wrap ? wrap.outerHTML : html}</div>`;
            } catch {
                return `<div id="report-detail-page">${html}</div>`;
            }
        };

        const introOrder = ['header', 'jobFitGauge', 'jobFitRank', 'aiComment'];
        const introSet = new Set(introOrder);
        const intro = introOrder.flatMap(defId => list.filter(c => String(c?.defId || '') === defId));
        const introIds = new Set(intro.map(x => String(x?.id || '')));
        const rest = list.filter(c => !introIds.has(String(c?.id || '')));
        const ordered = intro.concat(rest);
        state.components = ordered;

        canvas.innerHTML = renderFullReport(ordered);

        const reportRoot = canvas.querySelector('#report-detail-page');
        const grid = reportRoot?.querySelector('.rr-grid') || null;
        if (grid) {
            const kids = Array.from(grid.children).filter(n => n && n.nodeType === 1);
            const n = Math.min(kids.length, ordered.length);
            for (let i = 0; i < n; i += 1) {
                const comp = ordered[i];
                const def = byId.get(String(comp?.defId || '')) || null;
                const wrap = document.createElement('div');
                wrap.className = `rte-canvas-item${String(comp?.id || '') === selected ? ' active' : ''}`;
                wrap.setAttribute('data-id', String(comp?.id || ''));
                wrap.innerHTML = `
                    <div class="rte-item-overlay">
                        <span class="rte-item-chip">${i + 1}</span>
                        <button class="rte-ov-btn danger" type="button" title="删除" data-del="1" data-id="${String(comp?.id || '')}">删除</button>
                    </div>
                `;
                const node = kids[i];
                grid.insertBefore(wrap, node);
                wrap.appendChild(node);
            }
        }

        const clearDropPlaceholder = () => {
            canvas.classList.remove('is-dropzone');
            canvas.querySelectorAll('.rte-drag-placeholder[data-drop="1"]').forEach(x => x.remove());
        };

        const getDropDefId = (e) => {
            if (state.draggingDefId) return String(state.draggingDefId || '').trim();
            try {
                const v1 = e.dataTransfer.getData('application/x-rte-def');
                const v2 = e.dataTransfer.getData('text/plain');
                return String(v1 || v2 || '').trim();
            } catch {
                return '';
            }
        };

        const ensurePlaceholder = (h) => {
            const root = canvas.querySelector('#report-detail-page .rr-grid') || canvas;
            let ph = root.querySelector('.rte-drag-placeholder[data-drop="1"]');
            if (!ph) {
                ph = document.createElement('div');
                ph.className = 'rte-drag-placeholder';
                ph.setAttribute('data-drop', '1');
                root.appendChild(ph);
            }
            ph.style.height = `${Math.max(44, Math.round(Number(h) || 64))}px`;
            return ph;
        };

        const moveDropPlaceholder = (ph, clientY) => {
            const snap = 5;
            const root = canvas.querySelector('#report-detail-page .rr-grid') || canvas;
            const candidates = Array.from(root.querySelectorAll('.rte-canvas-item')).filter(x => x.style.display !== 'none');
            let inserted = false;
            for (const el of candidates) {
                const r = el.getBoundingClientRect();
                const mid = r.top + r.height / 2;
                if (clientY <= mid - snap) {
                    root.insertBefore(ph, el);
                    inserted = true;
                    break;
                }
            }
            if (!inserted) root.appendChild(ph);
        };

        const clampIndex = (n, a, b) => {
            const x = Number(n);
            if (!Number.isFinite(x)) return a;
            return Math.max(a, Math.min(b, x));
        };

        const addComponentByDrop = (defId, toIdx) => {
            if (!state.tpl) return;
            const { defs, byId: defsById } = makeComponentDefs();
            const allowed = pickAllowedDefs(state.tpl, defs);
            const allowedById = new Set(allowed.map(x => x.id));
            if (!allowedById.has(defId)) {
                toast('该组件不适用于当前模板类型/维度', 'warning');
                return;
            }
            const def = defsById.get(defId);
            if (!def) return;
            const next = {
                id: `cmp-${Date.now()}-${Math.floor(Math.random() * 9000 + 1000)}`,
                defId,
                title: def.title,
                desc: def.desc,
                theme: 'default',
                chart: 'auto'
            };
            const idx = clampIndex(toIdx, 0, state.components.length);
            state.components.splice(idx, 0, next);
            setSelected(next.id);
            renderComponentsPanel();
        };

        canvas.ondragenter = (e) => {
            const defId = getDropDefId(e);
            if (!defId) return;
            e.preventDefault();
            canvas.classList.add('is-dropzone');
        };

        canvas.ondragover = (e) => {
            const defId = getDropDefId(e);
            if (!defId) return;
            e.preventDefault();
            e.dataTransfer.dropEffect = 'copy';
            canvas.classList.add('is-dropzone');
            const first = canvas.querySelector('.rte-canvas-item');
            const h = first ? first.getBoundingClientRect().height : 68;
            const ph = ensurePlaceholder(h);
            moveDropPlaceholder(ph, e.clientY || 0);
        };

        canvas.ondragleave = (e) => {
            const rel = e.relatedTarget;
            if (rel && canvas.contains(rel)) return;
            clearDropPlaceholder();
        };

        canvas.ondrop = (e) => {
            const defId = getDropDefId(e);
            if (!defId) return;
            e.preventDefault();
            const ph = canvas.querySelector('.rte-drag-placeholder[data-drop="1"]');
            let toIdx = state.components.length;
            if (ph) {
                toIdx = 0;
                const root = canvas.querySelector('#report-detail-page .rr-grid') || canvas;
                for (const el of Array.from(root.children)) {
                    if (el === ph) break;
                    if (el.classList.contains('rte-canvas-item')) toIdx += 1;
                }
            }
            clearDropPlaceholder();
            addComponentByDrop(defId, toIdx);
            state.draggingDefId = '';
        };

        canvas.onclick = (e) => {
            if (canvas.getAttribute('data-rte-dragging') === '1') return;
            const item = e.target?.closest?.('.rte-canvas-item');
            if (item) {
                const id = item.getAttribute('data-id');
                if (id) setSelected(id);
            }
            const del = e.target?.closest?.('[data-del="1"]');
            if (del) {
                const id = del.getAttribute('data-id');
                if (id) removeComponent(id);
                return;
            }
        };
    };

    const renderProps = () => {
        const empty = $('#rte-props-empty');
        const box = $('#rte-props-box');
        if (!empty || !box) return;
        const id = String(state.selectedId || '');
        const comp = (state.components || []).find(x => String(x.id) === id) || null;
        empty.classList.toggle('hidden', Boolean(comp));
        box.classList.toggle('hidden', !comp);
        if (!comp) return;

        const t = $('#rte-prop-title');
        const d = $('#rte-prop-desc');
        if (t) t.value = String(comp.title || '');
        if (d) d.value = String(comp.desc || '');
    };

    const updateSelected = (patch) => {
        const id = String(state.selectedId || '');
        const idx = (state.components || []).findIndex(x => String(x.id) === id);
        if (idx === -1) return;
        state.components[idx] = { ...state.components[idx], ...(patch || {}) };
        renderCanvas();
        renderComponentsPanel();
    };

    const removeComponent = (id) => {
        const idx = (state.components || []).findIndex(x => String(x.id) === String(id));
        if (idx === -1) return;
        state.components.splice(idx, 1);
        if (state.selectedId === id) state.selectedId = '';
        renderCanvas();
        renderProps();
        renderComponentsPanel();
        toast('已删除', 'info');
    };

    const validateBeforeSave = () => ({ ok: true, missing: [] });

    const showGuard = (text) => {
        const el = $('#rte-guard-text');
        if (el) el.textContent = String(text || '');
        openModal('rte-save-guard-modal');
    };

    const buildPreview = (tpl, allowedById) => {
        const { byId } = makeComponentDefs();
        const title = $('#rte-preview-title');
        const box = $('#rte-preview-content');
        const toolbar = $('#rte-preview-toolbar');
        const dimSel = $('#rte-preview-dimension');
        if (title) title.textContent = `模板预览：${tpl.name}`;
        if (!box) return;

        if (toolbar) toolbar.style.display = tpl.type === 'normal' ? '' : 'none';
        if (tpl.type !== 'normal') state.previewDimension = tpl.dimension === 'group' ? 'group' : 'personal';
        if (dimSel) dimSel.value = state.previewDimension;

        const isNormal = tpl.type === 'normal';
        const dim = isNormal ? state.previewDimension : (tpl.dimension === 'group' ? 'group' : 'personal');
        const list = (state.components || [])
            .filter(x => {
                if (!isNormal) return true;
                const def = byId.get(String(x.defId));
                if (!def) return true;
                if (def.cat === 'common') return true;
                if (dim === 'personal') return def.cat !== 'group';
                return def.cat !== 'personal';
            });
        const rr = window.ReportRenderer;
        if (rr?.renderFromComponents) {
            const html = rr.renderFromComponents({
                report: {
                    name: `预览：${tpl.name}`,
                    type: tpl.type,
                    dimension: dim
                },
                components: list
            });
            box.innerHTML = `<div id="report-detail-page">${html}</div>`;
            return;
        }
        box.innerHTML = `<div class="rte-preview-meta">${typeLabel(tpl.type)} · ${dimLabel(isNormal ? dim : tpl.dimension)} · 组件数：${list.length}</div>`;
    };

    const gotoTemplateList = () => {
        try {
            if (window.parent && window.parent !== window && window.parent.dispatchEvent && window.parent.CustomEvent) {
                window.parent.dispatchEvent(new window.parent.CustomEvent('subModuleChanged', { detail: { subModuleId: 'report-templates' } }));
            }
        } catch {
        }
        window.location.href = 'report-templates.html';
    };

    const bind = () => {
        $('#rte-cancel')?.addEventListener('click', () => {
            gotoTemplateList();
        });

        $('#rte-prop-title')?.addEventListener('input', (e) => updateSelected({ title: String(e.target?.value || '') }));
        $('#rte-prop-desc')?.addEventListener('input', (e) => updateSelected({ desc: String(e.target?.value || '') }));

        document.body.addEventListener('click', (e) => {
            const close = e.target?.closest?.('[data-rte-close]');
            if (!close) return;
            const k = close.getAttribute('data-rte-close');
            if (k === 'preview') closeModal('rte-preview-modal');
            if (k === 'guard') closeModal('rte-save-guard-modal');
        });

        $('#rte-preview')?.addEventListener('click', () => {
            if (!state.tpl) return;
            const { defs } = makeComponentDefs();
            const allowed = pickAllowedDefs(state.tpl, defs);
            const allowedById = new Set(allowed.map(x => x.id));
            buildPreview(state.tpl, allowedById);
            openModal('rte-preview-modal');
        });

        $('#rte-preview-dimension')?.addEventListener('change', (e) => {
            if (!state.tpl) return;
            state.previewDimension = String(e.target?.value || 'personal') === 'group' ? 'group' : 'personal';
            const { defs } = makeComponentDefs();
            const allowed = pickAllowedDefs(state.tpl, defs);
            const allowedById = new Set(allowed.map(x => x.id));
            buildPreview(state.tpl, allowedById);
        });

        $('#rte-save')?.addEventListener('click', () => {
            if (!state.tpl) return;
            const curComponents = (state.components || []).map(c => ({ ...c }));
            saveTemplate(state.tpl, curComponents)
                .then((saved) => {
                    if (saved) state.tpl = { ...saved };
                    toast('保存成功', 'success');
                    window.setTimeout(() => {
                        gotoTemplateList();
                    }, 450);
                })
                .catch((e) => toast(`保存失败：${e?.message || e}`, 'error'));
        });
    };

    const init = async () => {
        if (!(window.FrontAuthz?.isTeacher?.() ?? false)) {
            toast('权限不足，无法编辑模板', 'warning');
            window.location.href = 'report-templates.html';
            return;
        }
        const q = getQuery();
        const id = String(q.get('id') || '').trim();
        let tpl = null;
        if (id) {
            try {
                tpl = await fetchTemplate(id);
            } catch (e) {
                toast(`加载模板失败：${e?.message || e}`, 'error');
            }
        }
        if (!tpl) {
            const fromQuery = buildTemplateFromQuery();
            try {
                tpl = await createTemplate(fromQuery);
                if (tpl?.id) {
                    const nextUrl = `report-template-editor.html?${new URLSearchParams({ id: String(tpl.id) }).toString()}`;
                    try { window.history.replaceState(null, '', nextUrl); } catch { }
                }
            } catch (e) {
                toast(`创建模板失败：${e?.message || e}`, 'error');
                tpl = fromQuery;
            }
        }
        state.tpl = { ...tpl };

        const { defs } = makeComponentDefs();
        const allowed = pickAllowedDefs(state.tpl, defs);
        const allowedById = new Set(allowed.map(x => x.id));
        state.components = normalizeComponents(state.tpl, allowedById);
        ensureDefaultCanvas(state.tpl, allowedById);

        renderHeader();
        renderCanvas();
        renderProps();
        renderComponentsPanel();
        bind();
    };

    if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', init);
    else init();
})();
