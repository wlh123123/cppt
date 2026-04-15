(() => {
    const STORAGE_TEMPLATES = 'reportTemplates:v1';

    const $ = (sel) => document.querySelector(sel);

    const toast = (msg, type = 'info') => window.UiDialog?.toast?.(String(msg || ''), { type });

    const openModal = (id) => document.getElementById(id)?.classList.remove('hidden');
    const closeModal = (id) => document.getElementById(id)?.classList.add('hidden');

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

    const saveJson = (key, value) => {
        try { sessionStorage.setItem(key, JSON.stringify(value)); } catch { }
    };

    const getTagHtml = (s) => {
        const v = String(s || '');
        if (v === 'issued') return '<span class="rc-tag rc-tag--green">已发放</span>';
        if (v === 'unissued') return '<span class="rc-tag rc-tag--gray">未发放</span>';
        if (v === 'generating') return '<span class="rc-tag rc-tag--blue">生成中</span>';
        if (v === 'failed') return '<span class="rc-tag rc-tag--red">生成失败</span>';
        return '<span class="rc-tag rc-tag--gray">-</span>';
    };

    const getTypeLabel = (t) => {
        if (t === 'personality') return '性格测评';
        if (t === 'job') return '岗位技能测评';
        if (t === 'normal') return '常规测评';
        if (t === 'regular') return '常规测评';
        return '-';
    };

    const getDimLabel = (d) => {
        if (d === 'personal') return '个人';
        if (d === 'group') return '群体';
        return '-';
    };

    const state = {
        role: 'admin',
        view: 'loading',
        q: '',
        type: 'all',
        dimension: 'all',
        status: 'all',
        rows: [],
        pendingDeleteId: '',
        pendingIssueId: '',
        issuePick: new Set(),
        issueQ: '',
        allPersonalReports: []
    };

    const showView = (view) => {
        state.view = view;
        const listWrap = $('#rc-kit-list-wrap');
        const empty = $('#rc-kit-empty');
        const loading = $('#rc-kit-loading');
        const error = $('#rc-kit-error');
        if (!listWrap || !empty || !loading || !error) return;
        listWrap.classList.toggle('hidden', view !== 'normal');
        empty.classList.toggle('hidden', view !== 'empty');
        loading.classList.toggle('hidden', view !== 'loading');
        error.classList.toggle('hidden', view !== 'error');
    };

    const refreshTemplates = async () => {
        const list = await apiRequest('/api/report-templates');
        if (Array.isArray(list)) saveJson(STORAGE_TEMPLATES, list);
    };

    const refreshList = async () => {
        showView('loading');
        const qs = new URLSearchParams();
        if (state.q && String(state.q).trim()) qs.set('q', String(state.q).trim());
        if (state.type && state.type !== 'all') qs.set('type', String(state.type));
        if (state.dimension && state.dimension !== 'all') qs.set('dimension', String(state.dimension));
        if (state.status && state.status !== 'all') qs.set('status', String(state.status));
        const url = `/api/report-instances${qs.toString() ? `?${qs.toString()}` : ''}`;
        const list = await apiRequest(url);
        state.rows = Array.isArray(list) ? list.filter(r => !r?.hiddenInList) : [];
        showView(state.rows.length ? 'normal' : 'empty');
        renderTable();
    };

    const renderTable = () => {
        const tbody = $('#rc-kit-tbody');
        if (!tbody) return;
        if (state.view !== 'normal') {
            tbody.innerHTML = '';
            return;
        }
        const rows = Array.isArray(state.rows) ? state.rows : [];
        tbody.innerHTML = rows.map(r => {
            const id = String(r?.id || '');
            const dim = String(r?.dimension || '');
            const isPersonal = dim === 'personal';
            const isParent = isPersonal && Array.isArray(r?.personReportIds) && r.personReportIds.length > 0;
            const canManage = window.FrontAuthz?.canManageReport?.(r) ?? false;
            const canIssue = canManage && isPersonal && !r.archived && String(r.status) === 'unissued';
            const canDelete = canManage && !r.archived;
            const canRegenerate = canManage && !r.archived;
            const previewBtn = isParent
                ? `<button class="btn btn-primary btn-sm" type="button" data-act="detail" data-id="${id}">详情</button>`
                : `<button class="btn btn-outline btn-sm" type="button" data-act="preview" data-id="${id}">预览</button>`;
            const regenBtn = canRegenerate ? `<button class="btn btn-outline btn-sm" type="button" data-act="regen" data-id="${id}">重新生成</button>` : '';
            const issueBtn = canIssue ? `<button class="btn btn-primary btn-sm" type="button" data-act="issue" data-id="${id}">发放</button>` : '';
            const exportBtn = `<button class="btn btn-outline btn-sm" type="button" data-act="export" data-id="${id}">导出</button>`;
            const delBtn = canDelete ? `<button class="btn btn-outline btn-sm" type="button" data-act="delete" data-id="${id}">删除</button>` : '';
            const createdAt = String(r?.createdAt || r?.updatedAt || '');
            return `
                <tr>
                    <td style="font-weight:800;color:rgba(17,17,17,.82);">${String(r?.name || '')}${r.archived ? '<span class="rc-tag rc-tag--gray" style="margin-left:8px;">旧版</span>' : ''}</td>
                    <td>${getTypeLabel(r?.type)}</td>
                    <td>${getDimLabel(r?.dimension)}</td>
                    <td>${getTagHtml(r?.status)}</td>
                    <td>${createdAt || '-'}</td>
                    <td>
                        <div style="display:flex;gap:8px;flex-wrap:wrap;">
                            ${previewBtn}
                            ${regenBtn}
                            ${issueBtn}
                            ${exportBtn}
                            ${delBtn}
                        </div>
                    </td>
                </tr>
            `;
        }).join('');
    };

    const newReportId = (suffix = '') => {
        const base = `rep-${Date.now()}-${Math.floor(Math.random() * 9000 + 1000)}`;
        return suffix ? `${base}-${suffix}` : base;
    };

    const doRegenerate = async (id) => {
        const list = state.rows;
        const cur = list.find(x => String(x?.id || '') === String(id)) || null;
        if (!cur) return;
        if (cur.archived) return;
        if (!(window.FrontAuthz?.canManageReport?.(cur) ?? false)) {
            toast('权限不足，无法重新生成', 'warning');
            return;
        }
        const ok = await (window.UiDialog?.confirm?.('确认重新生成该报告？将生成新版本，旧版本标记为“旧版”。') ?? Promise.resolve(confirm('确认重新生成该报告？将生成新版本，旧版本标记为“旧版”。')));
        if (!ok) return;

        const archived = { ...cur, name: `${String(cur.name || '')}-旧版`, archived: true };
        const newId = newReportId();

        const isPersonalParent = String(cur.dimension) === 'personal' && Array.isArray(cur.personReportIds) && cur.personReportIds.length > 0;
        if (isPersonalParent) {
            if (!Array.isArray(state.allPersonalReports) || state.allPersonalReports.length === 0) {
                try {
                    const list0 = await apiRequest('/api/report-instances?dimension=personal');
                    state.allPersonalReports = Array.isArray(list0) ? list0 : [];
                } catch {
                    state.allPersonalReports = [];
                }
            }
            const byId = new Map(state.allPersonalReports.map(r => [String(r?.id || ''), r]));
            const oldChildIds = cur.personReportIds.map(String).filter(Boolean);
            const newChildIds = [];
            const newChildren = oldChildIds.map((cid) => {
                const child = byId.get(String(cid));
                if (!child) return null;
                const sid = String(child.studentId || child.studentNo || '');
                const cid2 = newReportId(sid || Math.floor(Math.random() * 9000 + 1000));
                newChildIds.push(cid2);
                return {
                    ...child,
                    id: cid2,
                    parentId: newId,
                    name: String(cur.name || child.name || ''),
                    status: 'generating',
                    issuedAt: '',
                    recipients: [],
                    issueRecords: [],
                    archived: false,
                    hiddenInList: true
                };
            }).filter(Boolean);

            const nextParent = {
                ...cur,
                id: newId,
                status: 'generating',
                issuedAt: '',
                recipients: [],
                issueRecords: [],
                archived: false,
                personReportIds: newChildIds
            };

            await Promise.allSettled([
                apiRequest('/api/report-instances/upsert', { method: 'POST', body: JSON.stringify(archived) }),
                apiRequest('/api/report-instances/upsert', { method: 'POST', body: JSON.stringify(nextParent) }),
                ...newChildren.map(r => apiRequest('/api/report-instances/upsert', { method: 'POST', body: JSON.stringify(r) }))
            ]);
            window.location.href = `report-generate.html?${new URLSearchParams({ id: newId }).toString()}`;
            return;
        }

        const next = { ...cur, id: newId, status: 'generating', issuedAt: '', recipients: [], issueRecords: [], archived: false };
        await Promise.allSettled([
            apiRequest('/api/report-instances/upsert', { method: 'POST', body: JSON.stringify(archived) }),
            apiRequest('/api/report-instances/upsert', { method: 'POST', body: JSON.stringify(next) })
        ]);
        window.location.href = `report-generate.html?${new URLSearchParams({ id: newId }).toString()}`;
    };

    const renderIssueModalRows = (parent) => {
        const tbody = $('#rc-kit-issue-tbody');
        if (!tbody) return;
        const byId = new Map(state.allPersonalReports.map(r => [String(r?.id || ''), r]));
        const q = String(state.issueQ || '').trim().toLowerCase();
        const childIds = Array.isArray(parent?.personReportIds) ? parent.personReportIds.map(String).filter(Boolean) : [];
        const rows = childIds.map(id => byId.get(id)).filter(Boolean).map(r => ({
            reportId: String(r.id || ''),
            studentId: String(r.studentId || ''),
            name: String(r.studentName || ''),
            cls: String(r.studentClass || ''),
            no: String(r.studentNo || '')
        })).filter(s => {
            if (!q) return true;
            const hay = `${s.name}${s.no}${s.cls}`.toLowerCase();
            return hay.includes(q);
        });
        tbody.innerHTML = rows.map(s => `
            <tr>
                <td><input type="checkbox" data-rc-person="1" value="${s.reportId}" ${state.issuePick.has(s.reportId) ? 'checked' : ''}></td>
                <td>${s.name}</td>
                <td>${s.cls}</td>
                <td>${s.no}</td>
            </tr>
        `).join('') || `<tr><td colspan="4" style="padding:14px;color:rgba(17,17,17,.55);">暂无匹配学生。</td></tr>`;
        tbody.querySelectorAll('input[data-rc-person="1"]').forEach(cb => {
            cb.addEventListener('change', () => {
                const rid = String(cb.value || '');
                if (!rid) return;
                if (cb.checked) state.issuePick.add(rid);
                else state.issuePick.delete(rid);
            });
        });
    };

    const openIssue = async (id) => {
        const report = state.rows.find(x => String(x?.id || '') === String(id)) || null;
        if (!report) return;
        if (!(window.FrontAuthz?.canManageReport?.(report) ?? false)) {
            toast('权限不足，无法发放', 'warning');
            return;
        }
        if (String(report.dimension) !== 'personal') {
            toast('群体报告不允许发放', 'warning');
            return;
        }
        if (report.archived) return;
        if (String(report.status) !== 'unissued') return;

        if (!Array.isArray(report.personReportIds) || report.personReportIds.length === 0) {
            toast('该个人报告缺少子报告清单', 'warning');
            return;
        }
        state.pendingIssueId = String(id);
        state.issuePick = new Set();
        state.issueQ = '';
        $('#rc-kit-issue-search') && ($('#rc-kit-issue-search').value = '');
        $('#rc-kit-issue-all') && ($('#rc-kit-issue-all').checked = false);
        try {
            const list = await apiRequest('/api/report-instances?dimension=personal');
            state.allPersonalReports = Array.isArray(list) ? list : [];
        } catch {
            state.allPersonalReports = [];
        }
        renderIssueModalRows(report);
        openModal('rc-kit-issue-modal');
    };

    const doIssue = async () => {
        const id = String(state.pendingIssueId || '').trim();
        if (!id) return;
        const parent = state.rows.find(x => String(x?.id || '') === id) || null;
        if (!parent) return;
        if (!state.issuePick.size) {
            toast('请选择接收人', 'warning');
            return;
        }
        const now = new Date();
        const yyyy = now.getFullYear();
        const mm = String(now.getMonth() + 1).padStart(2, '0');
        const dd = String(now.getDate()).padStart(2, '0');
        const stamp = `${yyyy}-${mm}-${dd}`;

        const byId = new Map(state.allPersonalReports.map(r => [String(r?.id || ''), r]));
        const pickedChildIds = Array.from(state.issuePick).map(String).filter(Boolean);
        const pickedChildren = pickedChildIds.map(cid => byId.get(cid)).filter(Boolean);
        const recipientStudentIds = pickedChildren.map(r => String(r?.studentId || '')).filter(Boolean);

        const nextParent = {
            ...parent,
            status: 'issued',
            issuedAt: stamp,
            recipients: recipientStudentIds,
            issueRecords: [
                ...(Array.isArray(parent.issueRecords) ? parent.issueRecords : []),
                { at: stamp, count: recipientStudentIds.length, status: 'success' }
            ]
        };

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

        await Promise.allSettled([
            apiRequest('/api/report-instances/upsert', { method: 'POST', body: JSON.stringify(nextParent) }),
            ...nextChildren.map(r => apiRequest('/api/report-instances/upsert', { method: 'POST', body: JSON.stringify(r) }))
        ]);
        closeModal('rc-kit-issue-modal');
        toast('发放成功', 'success');
        await refreshList().catch(() => {});
    };

    const openDelete = async (id) => {
        const report = state.rows.find(x => String(x?.id || '') === String(id)) || null;
        if (!report) return;
        if (!(window.FrontAuthz?.canManageReport?.(report) ?? false)) {
            toast('权限不足，无法删除', 'warning');
            return;
        }
        if (report.archived) return;
        state.pendingDeleteId = String(id);
        openModal('rc-kit-confirm-modal');
    };

    const doDelete = async () => {
        const id = String(state.pendingDeleteId || '').trim();
        if (!id) return;
        try {
            await apiRequest(`/api/report-instances/${encodeURIComponent(id)}`, { method: 'DELETE' });
            closeModal('rc-kit-confirm-modal');
            toast('已删除', 'success');
            await refreshList();
        } catch (e) {
            toast(`删除失败：${e?.message || e}`, 'error');
        }
    };

    const bind = () => {
        state.role = window.FrontAuthz?.getRole?.() || 'admin';

        $('#rc-kit-back')?.addEventListener('click', () => window.location.href = 'index.html#report-center');

        $('#rc-kit-create')?.addEventListener('click', () => {
            if (!(window.FrontAuthz?.isTeacher?.() ?? false)) {
                toast('权限不足，无法创建报告', 'warning');
                return;
            }
            window.location.href = 'report-create.html';
        });
        $('#rc-kit-template')?.addEventListener('click', () => {
            if (!(window.FrontAuthz?.isTeacher?.() ?? false)) {
                toast('权限不足，无法管理模板', 'warning');
                return;
            }
            window.location.href = 'report-templates.html';
        });

        $('#rc-kit-search-btn')?.addEventListener('click', () => {
            state.q = String($('#rc-kit-search')?.value || '');
            refreshList().catch((e) => { showView('error'); toast(e?.message || e, 'error'); });
        });
        $('#rc-kit-search')?.addEventListener('input', (e) => {
            state.q = String(e.target?.value || '');
        });
        $('#rc-kit-filter-type')?.addEventListener('change', (e) => { state.type = String(e.target?.value || 'all'); refreshList().catch(() => showView('error')); });
        $('#rc-kit-filter-dimension')?.addEventListener('change', (e) => { state.dimension = String(e.target?.value || 'all'); refreshList().catch(() => showView('error')); });
        $('#rc-kit-filter-status')?.addEventListener('change', (e) => { state.status = String(e.target?.value || 'all'); refreshList().catch(() => showView('error')); });
        $('#rc-kit-filter-reset')?.addEventListener('click', () => {
            state.q = '';
            state.type = 'all';
            state.dimension = 'all';
            state.status = 'all';
            const s = $('#rc-kit-search'); if (s) s.value = '';
            const t = $('#rc-kit-filter-type'); if (t) t.value = 'all';
            const d = $('#rc-kit-filter-dimension'); if (d) d.value = 'all';
            const st = $('#rc-kit-filter-status'); if (st) st.value = 'all';
            refreshList().catch(() => showView('error'));
        });

        document.body.addEventListener('click', (e) => {
            const close = e.target?.closest?.('[data-rc-kit-close]');
            if (close) {
                const k = close.getAttribute('data-rc-kit-close');
                if (k === 'confirm') closeModal('rc-kit-confirm-modal');
                if (k === 'issue') closeModal('rc-kit-issue-modal');
                return;
            }
            const btn = e.target?.closest?.('[data-act]');
            if (!btn) return;
            const act = btn.getAttribute('data-act');
            const id = btn.getAttribute('data-id');
            if (!act || !id) return;
            if (act === 'detail') window.location.href = `report-person-list.html?${new URLSearchParams({ id }).toString()}`;
            if (act === 'preview') window.location.href = `report-detail.html?${new URLSearchParams({ id }).toString()}`;
            if (act === 'export') {
                const report = state.rows.find(x => String(x?.id || '') === String(id)) || null;
                if (!report) return;
                if (String(report.dimension) === 'group') {
                    const url = `report-detail.html?${new URLSearchParams({ id, autoExport: '1' }).toString()}`;
                    window.open(url, '_blank');
                } else {
                    window.location.href = `report-detail.html?${new URLSearchParams({ id }).toString()}`;
                }
            }
            if (act === 'regen') doRegenerate(id).catch((e2) => toast(e2?.message || e2, 'error'));
            if (act === 'issue') openIssue(id).catch((e2) => toast(e2?.message || e2, 'error'));
            if (act === 'delete') openDelete(id).catch((e2) => toast(e2?.message || e2, 'error'));
        });

        $('#rc-kit-confirm-ok')?.addEventListener('click', () => doDelete());

        $('#rc-kit-issue-search')?.addEventListener('input', (e) => {
            state.issueQ = String(e.target?.value || '');
            const parent = state.rows.find(x => String(x?.id || '') === String(state.pendingIssueId)) || null;
            if (parent) renderIssueModalRows(parent);
        });

        $('#rc-kit-issue-all')?.addEventListener('change', (e) => {
            const checked = Boolean(e.target?.checked);
            const parent = state.rows.find(x => String(x?.id || '') === String(state.pendingIssueId)) || null;
            if (!parent) return;
            const byId = new Map(state.allPersonalReports.map(r => [String(r?.id || ''), r]));
            const q = String(state.issueQ || '').trim().toLowerCase();
            const childIds = Array.isArray(parent?.personReportIds) ? parent.personReportIds.map(String).filter(Boolean) : [];
            const ids = childIds.map(cid => byId.get(cid)).filter(Boolean).map(r => ({
                reportId: String(r.id || ''),
                name: String(r.studentName || ''),
                cls: String(r.studentClass || ''),
                no: String(r.studentNo || '')
            })).filter(s => {
                if (!q) return true;
                const hay = `${s.name}${s.no}${s.cls}`.toLowerCase();
                return hay.includes(q);
            }).map(x => x.reportId);
            if (checked) ids.forEach(x => state.issuePick.add(x));
            else ids.forEach(x => state.issuePick.delete(x));
            $('#rc-kit-issue-tbody')?.querySelectorAll?.('input[data-rc-person="1"]')?.forEach?.(cb => { cb.checked = state.issuePick.has(String(cb.value || '')); });
        });

        $('#rc-kit-issue-ok')?.addEventListener('click', () => doIssue().catch((e2) => toast(e2?.message || e2, 'error')));
    };

    const init = () => {
        bind();
        Promise.allSettled([refreshTemplates(), refreshList()])
            .catch(() => showView('error'));
    };

    if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', init);
    else init();
})();
