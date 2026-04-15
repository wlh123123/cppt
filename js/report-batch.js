(() => {
    const STORAGE_REPORTS = 'reportInstances:v1';
    const STORAGE_BATCHES = 'reportBatches:v1';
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

    const getQuery = () => {
        try {
            return new URLSearchParams(location.search || '');
        } catch {
            return new URLSearchParams();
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

    const statusTagText = (s) => String(s || '') === 'issued' ? '已发放' : '未发放';

    const getReports = () => {
        if (state.backendReady) return Array.isArray(state.reports) ? state.reports : [];
        const list = loadJson(STORAGE_REPORTS, []);
        return Array.isArray(list) ? list : [];
    };

    const setReports = (list) => saveJson(STORAGE_REPORTS, Array.isArray(list) ? list : []);

    const getTemplates = () => {
        if (state.backendReady) return Array.isArray(state.templates) ? state.templates : [];
        const list = loadJson(STORAGE_TEMPLATES, []);
        return Array.isArray(list) ? list : [];
    };

    const getBatches = () => {
        const list = loadJson(STORAGE_BATCHES, []);
        return Array.isArray(list) ? list : [];
    };

    const state = {
        role: 'admin',
        batchId: '',
        batch: null,
        reportIds: [],
        selected: new Set(),
        q: '',
        cls: 'all',
        backendReady: false,
        reports: [],
        templates: []
    };

    const syncBatchButtons = () => {
        const issueBtn = $('#rb-issue-batch');
        const dlBtn = $('#rb-download-batch');
        const any = state.selected.size > 0;
        const canManage = window.FrontAuthz?.isTeacher?.() ?? false;
        if (issueBtn) issueBtn.disabled = !any || !canManage;
        if (dlBtn) dlBtn.disabled = !any;
    };

    const render = () => {
        const tbody = $('#rb-tbody');
        const empty = $('#rb-empty');
        const wrap = $('#rb-table-wrap');
        const title = $('#rb-title');
        const meta = $('#rb-meta');
        const clsSel = $('#rb-filter-class');
        if (!tbody || !empty || !wrap || !title || !meta) return;

        const reports = getReports();
        const baseRows = reports.filter(r => state.reportIds.includes(String(r.id || '')));
        const classNames = Array.from(new Set(baseRows.map(r => String(r.studentClass || '')).filter(Boolean)));
        if (clsSel) {
            const prev = String(clsSel.value || state.cls || 'all');
            clsSel.innerHTML = `<option value="all">全部班级</option>${classNames.map(c => `<option value="${c.replace(/"/g, '&quot;')}">${c}</option>`).join('')}`;
            if (classNames.includes(prev)) clsSel.value = prev;
            else clsSel.value = 'all';
            state.cls = String(clsSel.value || 'all');
        }

        const q = String(state.q || '').trim();
        const rows = baseRows.filter(r => {
            if (state.cls !== 'all' && String(r.studentClass || '') !== state.cls) return false;
            if (q) {
                const hay = `${r.studentName || ''}${r.studentNo || ''}`.toLowerCase();
                if (!hay.includes(q.toLowerCase())) return false;
            }
            return true;
        });

        title.textContent = state.batch?.name ? `报告预览 · ${String(state.batch.name || '')}` : '报告预览';
        meta.textContent = `共 ${baseRows.length} 份个人报告，当前显示 ${rows.length} 份`;

        empty.classList.toggle('hidden', rows.length > 0);
        wrap.classList.toggle('hidden', rows.length === 0);

        tbody.innerHTML = rows.map(r => {
            const id = String(r.id || '');
            const checked = state.selected.has(id) ? 'checked' : '';
            const name = String(r.studentName || '--');
            const cls = String(r.studentClass || '--');
            const no = String(r.studentNo || '--');
            const status = statusTagText(r.status);
            const issueBtn = String(r.status || '') === 'issued'
                ? `<button class="btn btn-outline btn-sm" type="button" disabled>已发放</button>`
                : `<button class="btn btn-primary btn-sm" type="button" data-act="issue" data-id="${id}">发放</button>`;
            return `
                <tr>
                    <td><input type="checkbox" data-sel="1" value="${id}" ${checked}></td>
                    <td>${name}</td>
                    <td>${cls}</td>
                    <td>${no}</td>
                    <td>${status}</td>
                    <td>
                        <div style="display:flex;gap:8px;flex-wrap:wrap;">
                            <button class="btn btn-outline btn-sm" type="button" data-act="preview" data-id="${id}">预览</button>
                            ${issueBtn}
                            <button class="btn btn-outline btn-sm" type="button" data-act="download" data-id="${id}">下载</button>
                        </div>
                    </td>
                </tr>
            `;
        }).join('');

        tbody.querySelectorAll('input[data-sel="1"]').forEach(cb => {
            cb.addEventListener('change', () => {
                const id = String(cb.value || '');
                if (!id) return;
                if (cb.checked) state.selected.add(id);
                else state.selected.delete(id);
                syncBatchButtons();
            });
        });
        syncBatchButtons();
    };

    const doIssueReports = (ids) => {
        const pick = Array.isArray(ids) ? ids.map(String).filter(Boolean) : [];
        if (!pick.length) return;
        if (!(window.FrontAuthz?.isTeacher?.() ?? false)) {
            toast('权限不足，无法发放', 'warning');
            return;
        }
        const list = getReports();
        const now = new Date();
        const yyyy = now.getFullYear();
        const mm = String(now.getMonth() + 1).padStart(2, '0');
        const dd = String(now.getDate()).padStart(2, '0');
        const stamp = `${yyyy}-${mm}-${dd}`;
        const changed = [];
        const next = list.map(r => {
            const id = String(r.id || '');
            if (!pick.includes(id)) return r;
            if (String(r.status || '') === 'issued') return r;
            const rec = String(r.studentId || id);
            const updated = {
                ...r,
                status: 'issued',
                issuedAt: stamp,
                recipients: [rec],
                issueRecords: [
                    ...(Array.isArray(r.issueRecords) ? r.issueRecords : []),
                    { at: stamp, count: 1, status: 'success' }
                ]
            };
            changed.push(updated);
            return updated;
        });
        if (state.backendReady) {
            state.reports = next;
            Promise.allSettled(changed.map(r => apiRequest('/api/report-instances/upsert', { method: 'POST', body: JSON.stringify(r) }))).catch(() => {});
        } else {
            setReports(next);
        }
        toast(`已发放 ${pick.length} 份报告`, 'success');
        render();
    };

    const doIssueAll = () => {
        if (!(window.FrontAuthz?.isTeacher?.() ?? false)) {
            toast('权限不足，无法发放', 'warning');
            return;
        }
        const reports = getReports();
        const baseRows = reports.filter(r => state.reportIds.includes(String(r.id || '')));
        const ids = baseRows.map(r => String(r.id || '')).filter(Boolean);
        const pending = baseRows.filter(r => String(r.status || '') !== 'issued').length;
        if (!ids.length) {
            toast('暂无可发放的报告', 'warning');
            return;
        }
        if (!pending) {
            toast('全部报告已发放', 'info');
            return;
        }
        doIssueReports(ids);
    };

    const openSingleDownload = (report) => {
        const rr = window.ReportRenderer;
        if (!rr?.renderFromComponents) return;
        const comps = (Array.isArray(report?.components) && report.components.length)
            ? report.components
            : (Array.isArray(getTemplates()) ? (getTemplates().find(x => String(x.id || '') === String(report.templateId || '')) || {}).components : []);
        const html = rr.renderFromComponents({ report, components: comps });
        const win = window.open('', '_blank');
        if (!win) {
            toast('无法打开下载窗口，请检查浏览器拦截设置', 'warning');
            return;
        }
        win.document.open();
        win.document.write(`<!DOCTYPE html><html lang="zh-CN"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"><title>下载</title><link rel="stylesheet" href="css/reset.css"><link rel="stylesheet" href="css/variables.css"><link rel="stylesheet" href="css/layout.css"><link rel="stylesheet" href="css/content.css"><style>body{background:#fff}#print-wrap{padding:14px} @media print{#print-wrap{padding:0}}</style></head><body><div id="print-wrap">${html}</div><script>window.onload=function(){setTimeout(function(){window.print();},200);};<\/script></body></html>`);
        win.document.close();
    };

    const openBatchDownload = (ids) => {
        const pick = Array.isArray(ids) ? ids.map(String).filter(Boolean) : [];
        if (!pick.length) return;
        const rr = window.ReportRenderer;
        if (!rr?.renderFromComponents) return;
        const list = getReports();
        const items = list.filter(r => pick.includes(String(r.id || '')));
        const win = window.open('', '_blank');
        if (!win) {
            toast('无法打开下载窗口，请检查浏览器拦截设置', 'warning');
            return;
        }
        const tplList = getTemplates();
        const html = items.map(r => {
            const comps = (Array.isArray(r?.components) && r.components.length)
                ? r.components
                : (Array.isArray(tplList) ? ((tplList.find(x => String(x.id || '') === String(r.templateId || '')) || {}).components || []) : []);
            return `<div style="page-break-after:always;">${rr.renderFromComponents({ report: r, components: comps })}</div>`;
        }).join('');
        win.document.open();
        win.document.write(`<!DOCTYPE html><html lang="zh-CN"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"><title>批量下载</title><link rel="stylesheet" href="css/reset.css"><link rel="stylesheet" href="css/variables.css"><link rel="stylesheet" href="css/layout.css"><link rel="stylesheet" href="css/content.css"><style>body{background:#fff}#print-wrap{padding:14px} @media print{#print-wrap{padding:0}}</style></head><body><div id="print-wrap">${html}</div><script>window.onload=function(){setTimeout(function(){window.print();},200);};<\/script></body></html>`);
        win.document.close();
    };

    const bind = () => {
        $('#rb-back')?.addEventListener('click', () => {
            window.location.href = 'report-reports.html';
        });
        $('#rb-search')?.addEventListener('input', (e) => {
            state.q = String(e.target?.value || '');
            render();
        });
        $('#rb-filter-class')?.addEventListener('change', (e) => {
            state.cls = String(e.target?.value || 'all');
            render();
        });
        $('#rb-select-all')?.addEventListener('click', () => {
            const tbody = $('#rb-tbody');
            if (!tbody) return;
            const boxes = Array.from(tbody.querySelectorAll('input[data-sel="1"]'));
            const allChecked = boxes.length > 0 && boxes.every(cb => cb.checked);
            boxes.forEach(cb => {
                cb.checked = !allChecked;
                const id = String(cb.value || '');
                if (!id) return;
                if (!allChecked) state.selected.add(id);
                else state.selected.delete(id);
            });
            syncBatchButtons();
        });
        $('#rb-issue-batch')?.addEventListener('click', () => {
            doIssueReports(Array.from(state.selected));
        });
        $('#rb-issue-all')?.addEventListener('click', doIssueAll);
        $('#rb-download-batch')?.addEventListener('click', () => {
            openBatchDownload(Array.from(state.selected));
        });
        document.body.addEventListener('click', (e) => {
            const act = e.target?.closest?.('[data-act]');
            if (!act) return;
            const a = act.getAttribute('data-act');
            const id = String(act.getAttribute('data-id') || '');
            if (!a || !id) return;
            if (a === 'preview') window.open(`report-detail.html?${new URLSearchParams({ id }).toString()}`, '_blank');
            if (a === 'issue') doIssueReports([id]);
            if (a === 'download') {
                const r = getReports().find(x => String(x.id || '') === id) || null;
                if (!r) return;
                openSingleDownload(r);
            }
        });
    };

    const init = () => {
        state.role = window.FrontAuthz?.getRole?.() || state.role;
        const batchId = String(getQuery().get('batchId') || '').trim();
        state.batchId = batchId;
        const bootLocal = () => {
            const batches = getBatches();
            const batch = batches.find(b => String(b.id || '') === batchId) || null;
            state.batch = batch;
            state.reportIds = Array.isArray(batch?.reportIds) ? batch.reportIds.map(String) : [];
            if (!state.reportIds.length) {
                const parent = getReports().find(r => (r?.isBatch && String(r.batchId || r.id || '') === batchId)) || null;
                state.reportIds = Array.isArray(parent?.childReportIds) ? parent.childReportIds.map(String) : [];
                state.batch = state.batch || parent;
            }
            bind();
            render();
        };

        if (!batchId) {
            bootLocal();
            return;
        }

        Promise.allSettled([
            apiRequest('/api/report-templates').then((list) => { state.templates = Array.isArray(list) ? list : []; }).catch(() => {}),
            apiRequest(`/api/report-instances?batchId=${encodeURIComponent(batchId)}`).then((list) => { state.reports = Array.isArray(list) ? list : []; }).catch(() => {}),
            apiRequest(`/api/report-instances/${encodeURIComponent(batchId)}`).then((r) => { state.batch = r || null; }).catch(() => {})
        ]).then(() => {
            if (!Array.isArray(state.reports) || state.reports.length === 0) {
                state.backendReady = false;
                bootLocal();
                return;
            }
            state.backendReady = true;
            state.reportIds = state.reports.map(r => String(r?.id || '')).filter(Boolean);
            if (!state.batch) {
                state.batch = { id: batchId, name: '批量报告', createdAt: '', updatedAt: '' };
            }
            bind();
            render();
        }).catch(() => bootLocal());
    };

    if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', init);
    else init();
})();
