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

    const getTemplates = () => {
        const list = state.templates;
        return Array.isArray(list) ? list : [];
    };

    const setTemplates = (list) => {
        state.templates = Array.isArray(list) ? list : [];
    };

    const openModal = (id) => document.getElementById(id)?.classList.remove('hidden');
    const closeModal = (id) => document.getElementById(id)?.classList.add('hidden');

    const state = {
        keyword: '',
        filterType: 'all',
        filterDimension: 'all',
        pendingDeleteId: '',
        createKind: 'job::personal',
        templates: []
    };

    const refreshTemplates = async () => {
        try {
            const list = await apiRequest('/api/report-templates');
            setTemplates(list);
        } catch (e) {
            toast(`加载模板失败：${e?.message || e}`, 'error');
            setTemplates([]);
        }
    };

    const render = () => {
        const tbody = $('#rt-tbody');
        const empty = $('#rt-empty');
        const tableWrap = $('#rt-table-wrap');
        if (!tbody || !empty || !tableWrap) return;

        const list = getTemplates();

        const q = String(state.keyword || '').trim().toLowerCase();
        const ft = String(state.filterType || 'all');
        const fd = String(state.filterDimension || 'all');

        const rows = list.filter(t => {
            if (ft !== 'all' && String(t.type) !== ft) return false;
            if (fd !== 'all' && String(t.dimension) !== fd) return false;
            if (q && !String(t.name || '').toLowerCase().includes(q)) return false;
            return true;
        });

        empty.classList.toggle('hidden', rows.length > 0);
        tableWrap.classList.toggle('hidden', rows.length === 0);

        tbody.innerHTML = rows.map(t => {
            const defHtml = t.isDefault ? '<span class="rt-tag rt-tag--purple">默认</span>' : '<span class="rt-tag rt-tag--gray">-</span>';
            const setDefaultBtn = t.isDefault
                ? `<button class="btn btn-outline btn-sm" type="button" data-act="cancel-default" data-id="${t.id}">取消默认</button>`
                : `<button class="btn btn-outline btn-sm" type="button" data-act="set-default" data-id="${t.id}">设为默认</button>`;
            return `
                <tr>
                    <td style="font-weight:900;color:rgba(17,17,17,.82);">${String(t.name || '')}</td>
                    <td>${typeLabel(t.type)}</td>
                    <td>${dimLabel(t.dimension)}</td>
                    <td>${String(t.createdAt || '')}</td>
                    <td>${String(t.updatedAt || '')}</td>
                    <td>${defHtml}</td>
                    <td>
                        <div style="display:flex;gap:8px;flex-wrap:wrap;">
                            <button class="btn btn-outline btn-sm" type="button" data-act="preview" data-id="${t.id}">预览</button>
                            <button class="btn btn-outline btn-sm" type="button" data-act="edit" data-id="${t.id}">编辑</button>
                            <button class="btn btn-outline btn-sm" type="button" data-act="delete" data-id="${t.id}">删除</button>
                            ${setDefaultBtn}
                        </div>
                    </td>
                </tr>
            `;
        }).join('');
    };

    const getTemplateById = (id) => getTemplates().find(x => String(x.id) === String(id)) || null;

    const buildPreviewHtml = (tpl) => {
        const type = String(tpl?.type || '');
        const dim = String(tpl?.dimension || '');
        const parts = [];
        const add = (title, desc, required = false) => {
            parts.push(`
                <div class="rt-preview-block">
                    <div class="rt-preview-block-title">${title}${required ? '<span class="rt-req">*</span>' : ''}</div>
                    <div class="rt-preview-block-desc">${desc}</div>
                </div>
            `);
        };

        const configured = Array.isArray(tpl?.components) ? tpl.components : [];
        if (type === 'job' && dim === 'personal' && configured.length) {
            configured.filter(c => !c.hidden).forEach((c, i) => {
                const t = String(c?.title || '').trim() || '组件';
                const d = String(c?.desc || '').trim() || '—';
                const chart = String(c?.chart || '').trim();
                const suffix = chart && chart !== 'auto' ? `（图表：${chart}）` : '';
                add(`${i + 1}. ${t}${suffix}`, d, false);
            });
            return parts.join('');
        }

        add('报告头部信息', '姓名/班级/测评名称/测评时间/报告生成时间等', true);

        if (type === 'personality' && dim === 'personal') {
            add('霍兰德性格类型标签', '展示核心性格类型及总分', true);
            add('性格六大维度雷达图', '展示六类型得分分布', true);
            add('个人优势特质', '列出核心优势性格特质', true);
            add('性格综合解读文字', '自动生成完整性格画像解读', true);
            add('隐私提示、免责声明', '仅本人及授权管理员可见', true);
        } else if (type === 'personality' && dim === 'group') {
            add('霍兰德六类型人数统计', '分类型人数、占比', true);
            add('班级整体性格特征总结', '总结整体倾向与建议', true);
            add('学生性格类型列表（脱敏）', '仅展示姓名+类型，不展示隐私详情', false);
        } else if (type === 'job' && dim === 'personal') {
            add('AI综合点评', '自动生成岗位技能综合评价与建议', true);
            add('岗位能力雷达图', '各技能维度得分分布', true);
            add('个人错题列表', '错题内容、解析、技能标签', true);
            add('个人提升建议', '提升步骤与规划', true);
        } else if (type === 'job' && dim === 'group') {
            add('班级分数段分布', '各分数段人数/占比', true);
            add('班级平均分、最高分、最低分', '整体成绩水平与差距', true);
            add('高频错题TopN', '按错误率排序展示', true);
            add('班级共性薄弱技能', '总结共性短板与建议', true);
        } else if (type === 'normal') {
            add('个人组件（个人维度）', '个人总分/排名/错题/学习建议', dim === 'personal');
            add('群体组件（群体维度）', '分数段分布/及格率/学情分析', dim === 'group');
            add('隐藏规则', '生成报告时系统自动隐藏不匹配组件（完全不渲染）', true);
        } else {
            add('组件区', '按模板配置渲染组件', false);
        }

        return parts.join('');
    };

    const openPreview = async (id) => {
        let tpl = getTemplateById(id);
        if (!tpl) return;
        try {
            const full = await apiRequest(`/api/report-templates/${encodeURIComponent(String(id))}`);
            if (full) tpl = full;
        } catch (e) {
            toast(`加载模板详情失败：${e?.message || e}`, 'error');
        }
        const title = $('#rt-preview-title');
        const meta = $('#rt-preview-meta');
        const content = $('#rt-preview-content');
        if (title) title.textContent = `模板预览：${String(tpl.name || '')}`;
        if (meta) meta.textContent = `${typeLabel(tpl.type)} · ${dimLabel(tpl.dimension)}${tpl.isDefault ? ' · 默认模板' : ''}`;
        if (content) {
            const comps = Array.isArray(tpl.components) ? tpl.components : [];
            const rendered = window.ReportRenderer?.renderFromComponents
                ? window.ReportRenderer.renderFromComponents({ report: { ...tpl }, components: comps })
                : '';
            content.innerHTML = `
                <div id="report-detail-page">
                    ${rendered || '<div style="color:rgba(17,17,17,.55);padding:12px;">暂无可渲染内容。</div>'}
                </div>
            `;
        }
        openModal('rt-preview-modal');
    };

    const openDelete = (id) => {
        const tpl = getTemplateById(id);
        if (!tpl) return;
        state.pendingDeleteId = String(id);
        const nameEl = $('#rt-delete-name');
        if (nameEl) nameEl.textContent = String(tpl.name || '');
        openModal('rt-delete-modal');
    };

    const doDelete = () => {
        const id = state.pendingDeleteId;
        if (!id) return;
        apiRequest(`/api/report-templates/${encodeURIComponent(String(id))}`, { method: 'DELETE' })
            .then(() => refreshTemplates())
            .then(() => {
                state.pendingDeleteId = '';
                closeModal('rt-delete-modal');
                render();
                toast('已删除', 'success');
            })
            .catch(e => toast(`删除失败：${e?.message || e}`, 'error'));
    };

    const setDefault = async (id) => {
        try {
            await apiRequest(`/api/report-templates/${encodeURIComponent(String(id))}/set-default`, { method: 'POST' });
            await refreshTemplates();
            render();
            toast('已设为默认模板', 'success');
        } catch (e) {
            toast(`设置默认失败：${e?.message || e}`, 'error');
        }
    };

    const cancelDefault = (id) => {
        apiRequest(`/api/report-templates/${encodeURIComponent(String(id))}/cancel-default`, { method: 'POST' })
            .then(() => refreshTemplates())
            .then(() => {
                render();
                toast('已取消默认', 'success');
            })
            .catch(e => toast(`取消默认失败：${e?.message || e}`, 'error'));
    };

    const openCreate = () => {
        const rawType = String($('#rt-filter-type')?.value || 'all');
        const rawDim = String($('#rt-filter-dimension')?.value || 'all');
        const type = rawType === 'all' ? '' : rawType;
        const dim = rawDim === 'all' ? '' : rawDim;
        const preset = (type && dim) ? `${type}::${dim}` : (type ? `${type}::personal` : 'job::personal');
        state.createKind = preset;
        $$('input[name="rt-create-kind"]').forEach(r => { r.checked = r.value === preset; });
        const nameEl = $('#rt-create-name');
        if (nameEl) nameEl.value = '';
        openModal('rt-create-modal');
    };

    const doCreate = () => {
        const picked = $$('input[name="rt-create-kind"]').find(x => x.checked)?.value || state.createKind || 'job::personal';
        const [type, dimension] = String(picked).split('::');
        const name = String($('#rt-create-name')?.value || '').trim();
        if (!name) {
            toast('请输入模板名称', 'warning');
            return;
        }
        closeModal('rt-create-modal');
        window.location.href = `report-template-editor.html?${new URLSearchParams({ type, dimension, name }).toString()}`;
    };

    const bind = () => {
        $('#rt-back')?.addEventListener('click', () => {
            if (window.parent && window.parent !== window && window.parent.dispatchEvent && window.parent.CustomEvent) {
                window.parent.dispatchEvent(new window.parent.CustomEvent('subModuleChanged', { detail: { subModuleId: 'report-library' } }));
            } else {
                window.location.href = 'report-reports.html';
            }
        });
        $('#rt-create')?.addEventListener('click', () => {
            openCreate();
        });
        $('#rt-search-btn')?.addEventListener('click', () => {
            state.keyword = String($('#rt-search')?.value || '');
            render();
        });
        $('#rt-search')?.addEventListener('input', (e) => {
            state.keyword = String(e.target?.value || '');
            render();
        });
        $('#rt-filter-type')?.addEventListener('change', (e) => {
            state.filterType = String(e.target?.value || 'all');
            render();
        });
        $('#rt-filter-dimension')?.addEventListener('change', (e) => {
            state.filterDimension = String(e.target?.value || 'all');
            render();
        });
        $('#rt-reset')?.addEventListener('click', () => {
            state.keyword = '';
            state.filterType = 'all';
            state.filterDimension = 'all';
            const s = $('#rt-search');
            const t = $('#rt-filter-type');
            const d = $('#rt-filter-dimension');
            if (s) s.value = '';
            if (t) t.value = 'all';
            if (d) d.value = 'all';
            render();
        });

        document.body.addEventListener('click', (e) => {
            const close = e.target?.closest?.('[data-rt-close]');
            if (close) {
                const k = close.getAttribute('data-rt-close');
                if (k === 'preview') closeModal('rt-preview-modal');
                if (k === 'delete') closeModal('rt-delete-modal');
                if (k === 'create') closeModal('rt-create-modal');
                return;
            }
            const act = e.target?.closest?.('[data-act]');
            if (!act) return;
            const a = act.getAttribute('data-act');
            const id = act.getAttribute('data-id');
            if (!a || !id) return;
            if (a === 'preview') openPreview(id);
            if (a === 'edit') window.location.href = `report-template-editor.html?${new URLSearchParams({ id }).toString()}`;
            if (a === 'delete') openDelete(id);
            if (a === 'set-default') setDefault(id);
            if (a === 'cancel-default') cancelDefault(id);
        });

        $('#rt-delete-ok')?.addEventListener('click', doDelete);
        $('#rt-create-ok')?.addEventListener('click', doCreate);
        $$('input[name="rt-create-kind"]').forEach(r => r.addEventListener('change', () => { state.createKind = r.value; }));
    };

    const init = () => {
        if (!(window.FrontAuthz?.isTeacher?.() ?? false)) {
            toast('权限不足，无法访问模板管理', 'warning');
            window.location.href = 'index.html#report-center';
            return;
        }
        bind();
        refreshTemplates().then(render);
    };

    if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', init);
    else init();
})();
