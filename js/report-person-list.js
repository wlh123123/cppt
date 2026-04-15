(() => {
    const STORAGE_REPORTS = 'reportInstances:v1';
    const STORAGE_TEMPLATES = 'reportTemplates:v1';

    const $ = (sel) => document.querySelector(sel);

    const toast = (msg, type = 'info') => window.UiDialog?.toast?.(String(msg || ''), { type });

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

    const getToday = () => {
        const d = new Date();
        const yyyy = d.getFullYear();
        const mm = String(d.getMonth() + 1).padStart(2, '0');
        const dd = String(d.getDate()).padStart(2, '0');
        return `${yyyy}-${mm}-${dd}`;
    };

    const statusText = (s) => (String(s || '') === 'issued' ? '已发放' : '未发放');

    const sampleStudents = () => ([
        { id: 's-01', name: '张三', cls: '高一（1）班', no: '20260001' },
        { id: 's-02', name: '李四', cls: '高一（1）班', no: '20260002' },
        { id: 's-03', name: '王五', cls: '高一（2）班', no: '20260009' },
        { id: 's-04', name: '赵六', cls: '高一（2）班', no: '20260010' }
    ]);

    const getReports = () => {
        if (state.backendReady) return Array.isArray(state.reports) ? state.reports : [];
        const list = loadJson(STORAGE_REPORTS, []);
        return Array.isArray(list) ? list : [];
    };

    const setReports = (list) => {
        state.reports = Array.isArray(list) ? list : [];
        if (!state.backendReady) saveJson(STORAGE_REPORTS, state.reports);
    };

    const getTemplates = () => {
        const list = loadJson(STORAGE_TEMPLATES, []);
        return Array.isArray(list) ? list : [];
    };

    const sampleEvalRecords = () => ([
        { id: 'ev-01', type: 'personality', name: '霍兰德性格测评', time: '2026-03-18', scope: '高一（1）班', participants: 45, paperName: '霍兰德性格测评试卷' },
        { id: 'ev-02', type: 'job', name: '岗位技能测评（Photoshop）', time: '2026-03-17', scope: '高一（2）班', participants: 42, paperName: '岗位技能测评试卷（Photoshop）' },
        { id: 'ev-03', type: 'normal', name: '常规测评（期中）', time: '2026-03-13', scope: '高一（全年级）', participants: 420, paperName: '常规测评试卷（期中）' },
        { id: 'ev-04', type: 'job', name: '岗位技能测评（Office）', time: '2026-03-09', scope: '高一（1）班', participants: 44, paperName: '岗位技能测评试卷（Office）' },
        { id: 'ev-05', type: 'personality', name: '霍兰德性格测评（补测）', time: '2026-03-05', scope: '高一（1）班', participants: 12, paperName: '霍兰德性格测评试卷（补测）' }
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

    const renderHeaderCards = () => {
        const reportNameEl = $('#rpl-info-report-name');
        const tplNameEl = $('#rpl-info-template-name');
        const evalNameEl = $('#rpl-info-eval-name');
        if (!reportNameEl || !tplNameEl || !evalNameEl) return;

        const p = state.parent;
        reportNameEl.textContent = String(p?.name || '-') || '-';

        const tplId = String(p?.templateId || '').trim();
        const tpl = tplId ? getTemplates().find(t => String(t?.id || '') === tplId) : null;
        tplNameEl.textContent = String(tpl?.name || '-') || '-';

        const evalIds = Array.isArray(p?.evalIds) ? p.evalIds.map(String).filter(Boolean) : [];
        const nameMap = state.assessmentNameMap && typeof state.assessmentNameMap === 'object' ? state.assessmentNameMap : null;
        const map = nameMap || getEvalRecordMap();
        const names = evalIds.map(id => nameMap ? map[id] : map[id]?.name).filter(Boolean);
        if (!names.length) {
            evalNameEl.textContent = '-';
            return;
        }
        evalNameEl.textContent = names.length === 1 ? String(names[0]) : `${String(names[0])} 等${names.length}条`;
    };

    const state = {
        parentId: '',
        parent: null,
        childIds: [],
        selected: new Set(),
        reports: [],
        backendReady: false,
        assessmentNameMap: null,
        regenerating: false
    };

    const syncBatchButtons = () => {
        const btn = $('#rpl-issue-batch');
        const regenBtn = $('#rpl-regenerate-batch');
        if (!btn) return;
        const any = state.selected.size > 0;
        const canManage = window.FrontAuthz?.canManageReport?.(state.parent) ?? false;
        btn.disabled = !any || state.regenerating || !canManage;
        if (regenBtn) regenBtn.disabled = !any || state.regenerating || !canManage;
    };

    const ensurePersonalChildren = () => {
        const p = state.parent;
        if (!p) return;
        const list = getReports();
        const byId = new Map(list.map(r => [String(r?.id || ''), r]));
        const existing = Array.isArray(p.personReportIds) ? p.personReportIds.map(String).filter(Boolean) : [];
        const keep = existing.filter(id => byId.has(id));
        state.childIds = keep;
    };

    const render = () => {
        const tbody = $('#rpl-tbody');
        const empty = $('#rpl-empty');
        const wrap = $('#rpl-table-wrap');
        if (!tbody || !empty || !wrap) return;
        const list = getReports();
        const rows = state.childIds
            .map(id => list.find(r => String(r.id) === String(id)))
            .filter(Boolean);
        const validRowIds = new Set(rows.map(r => String(r.id || '')).filter(Boolean));
        state.selected.forEach(id => {
            if (!validRowIds.has(String(id))) state.selected.delete(String(id));
        });
        const canManage = window.FrontAuthz?.canManageReport?.(state.parent) ?? false;
        empty.classList.toggle('hidden', rows.length > 0);
        wrap.classList.toggle('hidden', rows.length === 0);
        tbody.innerHTML = rows.map(r => {
            const id = String(r.id || '');
            const isIssued = String(r.status || '') === 'issued';
            const issueDisabled = isIssued ? 'disabled' : '';
            const checked = state.selected.has(id) ? 'checked' : '';
            const selDisabled = (!canManage || isIssued) ? 'disabled' : '';
            return `
                <tr>
                    <td><input type="checkbox" data-rpl-sel="1" value="${id}" ${checked} ${selDisabled}></td>
                    <td style="font-weight:900;color:rgba(17,17,17,.82);">${String(r.studentName || '--')}</td>
                    <td>${String(r.studentNo || '--')}</td>
                    <td>${statusText(r.status)}</td>
                    <td>
                        <div style="display:flex;gap:8px;flex-wrap:wrap;">
                            <button class="btn btn-outline btn-sm" type="button" data-act="preview" data-id="${id}">预览</button>
                            ${canManage ? `<button class="btn btn-outline btn-sm" type="button" data-act="regenerate" data-id="${id}">重新生成</button>` : ''}
                            ${canManage ? `<button class="btn btn-outline btn-sm" type="button" data-act="delete" data-id="${id}">删除</button>` : ''}
                            ${canManage ? `<button class="btn btn-primary btn-sm" type="button" data-act="issue" data-id="${id}" ${issueDisabled}>发放</button>` : ''}
                        </div>
                    </td>
                </tr>
            `;
        }).join('');

        tbody.querySelectorAll('input[data-rpl-sel="1"]').forEach(cb => {
            cb.addEventListener('change', () => {
                const id = String(cb.value || '');
                if (!id) return;
                if (cb.checked) state.selected.add(id);
                else state.selected.delete(id);
                syncBatchButtons();
                const all = $('#rpl-select-all');
                if (all) all.checked = false;
            });
        });
        syncBatchButtons();
    };

    const getQueue = () => {
        try {
            const raw = sessionStorage.getItem('reportGenerateQueue:v1');
            const arr = raw ? JSON.parse(raw) : [];
            return Array.isArray(arr) ? arr.map(String).filter(Boolean) : [];
        } catch {
            return [];
        }
    };

    const setQueue = (ids) => {
        try {
            sessionStorage.setItem('reportGenerateQueue:v1', JSON.stringify(Array.isArray(ids) ? ids : []));
        } catch {
        }
    };

    const newReportId = (suffix = '') => {
        const base = `rep-${Date.now()}-${Math.floor(Math.random() * 9000 + 1000)}`;
        return suffix ? `${base}-${suffix}` : base;
    };

    const upsertMany = async (rows) => {
        if (!state.backendReady) return;
        const jobs = (Array.isArray(rows) ? rows : []).filter(Boolean).map(r => apiRequest('/api/report-instances/upsert', { method: 'POST', body: JSON.stringify(r) }));
        await Promise.allSettled(jobs);
    };

    const regenerateChild = async (childId) => {
        const list = getReports();
        const idx = list.findIndex(x => String(x.id) === String(childId));
        if (idx === -1) return null;
        const cur = list[idx];
        if (cur.archived) return null;
        const parentId = String(cur.parentId || state.parentId || '').trim();
        if (!parentId) return null;
        const pIdx = list.findIndex(x => String(x.id) === parentId);
        const parent = pIdx !== -1 ? list[pIdx] : state.parent;
        if (!parent || !Array.isArray(parent.personReportIds)) return null;

        const archived = { ...cur, archived: true, name: `${String(cur.name || '')}-旧版` };
        const newId = newReportId(String(cur.studentId || cur.studentNo || ''));
        const next = { ...cur, id: newId, status: 'generating', issuedAt: '', recipients: [], issueRecords: [], archived: false };
        const nextParentIds = parent.personReportIds.map(x => (String(x) === String(childId) ? newId : x));
        const nextParent = { ...parent, personReportIds: nextParentIds };

        list[idx] = archived;
        list.unshift(next);
        if (pIdx !== -1) list[pIdx] = nextParent;
        setReports(list);
        state.parent = nextParent;
        state.childIds = nextParentIds.map(String).filter(Boolean);
        state.selected.delete(String(childId));

        await upsertMany([archived, next, nextParent]).catch(() => {});
        return newId;
    };

    const doRegenerateBatch = async () => {
        const ids = Array.from(state.selected).map(String).filter(Boolean);
        if (!ids.length || state.regenerating) return;
        if (!(window.FrontAuthz?.canManageReport?.(state.parent) ?? false)) {
            toast('权限不足，无法重新生成', 'warning');
            return;
        }
        const ok = await (window.UiDialog?.confirm?.(`确认重新生成已选 ${ids.length} 份个人报告？将生成新版本，旧版本标记为“旧版”。`) ?? Promise.resolve(confirm(`确认重新生成已选 ${ids.length} 份个人报告？将生成新版本，旧版本标记为“旧版”。`)));
        if (!ok) return;
        state.regenerating = true;
        syncBatchButtons();
        const created = [];
        for (let i = 0; i < ids.length; i += 1) {
            const nid = await regenerateChild(ids[i]);
            if (nid) created.push(nid);
        }
        state.regenerating = false;
        state.selected = new Set();
        const all = $('#rpl-select-all');
        if (all) all.checked = false;
        render();
        if (!created.length) return;
        setQueue(created.slice(1));
        window.location.href = `report-generate.html?${new URLSearchParams({ id: created[0], returnUrl: `report-person-list.html?${new URLSearchParams({ id: state.parentId }).toString()}` }).toString()}`;
    };

    const doIssue = (id) => {
        if (!(window.FrontAuthz?.canManageReport?.(state.parent) ?? false)) {
            toast('权限不足，无法发放', 'warning');
            return;
        }
        const list = getReports();
        const idx = list.findIndex(x => String(x.id) === String(id));
        if (idx === -1) return;
        const cur = list[idx];
        if (String(cur.status || '') === 'issued') return;
        const stamp = getToday();
        const rec = String(cur.studentId || cur.id);
        const next = {
            ...cur,
            status: 'issued',
            issuedAt: stamp,
            recipients: [rec],
            issueRecords: [
                ...(Array.isArray(cur.issueRecords) ? cur.issueRecords : []),
                { at: stamp, count: 1, status: 'success' }
            ]
        };
        list[idx] = next;
        setReports(list);
        if (state.backendReady) {
            apiRequest('/api/report-instances/upsert', { method: 'POST', body: JSON.stringify(next) })
                .catch((e) => toast(`同步后端失败：${e?.message || e}`, 'warning'));
        }
        render();
        toast('发放成功', 'success');
    };

    const doIssueBatch = () => {
        const ids = Array.from(state.selected).map(String).filter(Boolean);
        if (!ids.length) return;
        if (!(window.FrontAuthz?.canManageReport?.(state.parent) ?? false)) {
            toast('权限不足，无法发放', 'warning');
            return;
        }
        const list = getReports();
        const stamp = getToday();
        let changed = 0;
        const next = list.map(r => {
            const rid = String(r?.id || '');
            if (!ids.includes(rid)) return r;
            if (String(r.status || '') === 'issued') return r;
            changed += 1;
            const rec = String(r.studentId || rid);
            return {
                ...r,
                status: 'issued',
                issuedAt: stamp,
                recipients: [rec],
                issueRecords: [
                    ...(Array.isArray(r.issueRecords) ? r.issueRecords : []),
                    { at: stamp, count: 1, status: 'success' }
                ]
            };
        });
        setReports(next);
        if (state.backendReady) {
            Promise.allSettled(next.filter(r => ids.includes(String(r?.id || ''))).map(r => apiRequest('/api/report-instances/upsert', { method: 'POST', body: JSON.stringify(r) })))
                .catch(() => {});
        }
        state.selected = new Set();
        const all = $('#rpl-select-all');
        if (all) all.checked = false;
        render();
        toast(`已批量发放 ${changed} 份报告`, 'success');
    };

    const doDelete = (id) => {
        if (!(window.FrontAuthz?.canManageReport?.(state.parent) ?? false)) {
            toast('权限不足，无法删除', 'warning');
            return;
        }
        const list = getReports();
        const idx = list.findIndex(x => String(x.id) === String(id));
        if (idx === -1) return;
        list.splice(idx, 1);
        const pid = String(state.parent?.id || '');
        const pidx = list.findIndex(x => String(x.id) === pid);
        const nextChildIds = state.childIds.filter(x => String(x) !== String(id));
        state.childIds = nextChildIds;
        state.selected.delete(String(id));
        if (pidx !== -1) list[pidx] = { ...list[pidx], personReportIds: nextChildIds };
        setReports(list);
        if (state.backendReady) {
            apiRequest(`/api/report-instances/${encodeURIComponent(String(id))}`, { method: 'DELETE' })
                .catch((e) => toast(`后端删除失败：${e?.message || e}`, 'warning'));
            if (pidx !== -1) {
                apiRequest('/api/report-instances/upsert', { method: 'POST', body: JSON.stringify(list[pidx]) }).catch(() => {});
            }
        }
        render();
        toast('已删除', 'success');
    };

    const bind = () => {
        $('#rpl-back')?.addEventListener('click', () => window.location.href = 'index.html#report-center');
        $('#rpl-issue-batch')?.addEventListener('click', doIssueBatch);
        $('#rpl-regenerate-batch')?.addEventListener('click', doRegenerateBatch);
        $('#rpl-select-all')?.addEventListener('change', (e) => {
            if (!(window.FrontAuthz?.canManageReport?.(state.parent) ?? false)) {
                e.target.checked = false;
                toast('权限不足，无法选择', 'warning');
                return;
            }
            const checked = Boolean(e.target?.checked);
            const list = getReports();
            const rows = state.childIds
                .map(id => list.find(r => String(r.id) === String(id)))
                .filter(Boolean)
                .filter(r => String(r.status || '') !== 'issued')
                .map(r => String(r.id || ''))
                .filter(Boolean);
            if (checked) rows.forEach(id => state.selected.add(id));
            else rows.forEach(id => state.selected.delete(id));
            render();
        });
        document.body.addEventListener('click', async (e) => {
            const act = e.target?.closest?.('[data-act]');
            if (!act) return;
            const a = act.getAttribute('data-act');
            const id = act.getAttribute('data-id');
            if (!a || !id) return;
            if (a === 'preview') window.location.href = `report-detail.html?${new URLSearchParams({ id }).toString()}`;
            if (a === 'issue') doIssue(id);
            if (a === 'regenerate') {
                if (!(window.FrontAuthz?.canManageReport?.(state.parent) ?? false)) {
                    toast('权限不足，无法重新生成', 'warning');
                    return;
                }
                const ok = await (window.UiDialog?.confirm?.('确认重新生成该个人报告？将生成新版本，旧版本标记为“旧版”。') ?? Promise.resolve(confirm('确认重新生成该个人报告？将生成新版本，旧版本标记为“旧版”。')));
                if (!ok) return;
                state.regenerating = true;
                syncBatchButtons();
                const newId = await regenerateChild(id);
                state.regenerating = false;
                render();
                if (newId) {
                    setQueue([]);
                    window.location.href = `report-generate.html?${new URLSearchParams({ id: newId, returnUrl: `report-person-list.html?${new URLSearchParams({ id: state.parentId }).toString()}` }).toString()}`;
                }
            }
            if (a === 'delete') {
                const ok = await (window.UiDialog?.confirm?.('确认删除该个人报告？') ?? Promise.resolve(confirm('确认删除该个人报告？')));
                if (!ok) return;
                doDelete(id);
            }
        });
    };

    const init = () => {
        const id = String(getQuery().get('id') || '').trim();
        if (!id) {
            $('#rpl-title').textContent = '个人报告列表';
            $('#rpl-meta').textContent = '缺少报告ID';
            $('#rpl-empty').classList.remove('hidden');
            $('#rpl-table-wrap').classList.add('hidden');
            return;
        }
        state.parentId = id;
        apiRequest(`/api/report-instances/${encodeURIComponent(String(id))}`)
            .then(async (parent) => {
                if (!parent) throw new Error('not found');
                state.backendReady = true;
                state.parent = parent;
                const all = await apiRequest('/api/report-instances').catch(() => []);
                state.reports = Array.isArray(all) ? all : [];
                const templates = await apiRequest('/api/report-templates').catch(() => []);
                if (Array.isArray(templates) && templates.length) saveJson(STORAGE_TEMPLATES, templates);
                const assessments = await apiRequest('/api/assessments').catch(() => []);
                if (Array.isArray(assessments) && assessments.length) {
                    const m = {};
                    assessments.forEach(a => {
                        const aid = String(a?.id || '').trim();
                        if (!aid) return;
                        const nm = String(a?.name || '').trim();
                        if (nm) m[aid] = nm;
                    });
                    state.assessmentNameMap = m;
                }
            })
            .catch(() => {
                state.backendReady = false;
                state.reports = loadJson(STORAGE_REPORTS, []);
                state.parent = getReports().find(r => String(r.id) === id) || null;
            })
            .finally(() => {
                const parent = state.parent;
                if (!parent || String(parent.dimension) !== 'personal') {
                    $('#rpl-title').textContent = '个人报告列表';
                    $('#rpl-meta').textContent = '报告不存在或不是个人维度';
                    $('#rpl-empty').classList.remove('hidden');
                    $('#rpl-table-wrap').classList.add('hidden');
                    bind();
                    return;
                }
                $('#rpl-title').textContent = '个人报告列表';
                $('#rpl-meta').textContent = '';
                renderHeaderCards();
                ensurePersonalChildren();
                bind();
                render();
            });
    };

    if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', init);
    else init();
})();
