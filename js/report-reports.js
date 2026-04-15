(() => {
    const STORAGE_REPORTS = 'reportInstances:v1';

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

    const statusTag = (s) => {
        const v = String(s || '');
        if (v === 'issued') return '<span class="rc-tag rc-tag--green">已发放</span>';
        return '<span class="rc-tag rc-tag--gray">未发放</span>';
    };

    const getReports = () => {
        if (state.backendReady) return Array.isArray(state.reports) ? state.reports : [];
        const list = loadJson(STORAGE_REPORTS, []);
        return Array.isArray(list) ? list : [];
    };

    const setReports = (list) => {
        state.reports = Array.isArray(list) ? list : [];
        if (!state.backendReady) {
            saveJson(STORAGE_REPORTS, state.reports);
        }
    };

    const state = {
        role: 'admin',
        q: '',
        type: 'all',
        dimension: 'all',
        status: 'all',
        pendingIssueId: '',
        issuePick: new Set(),
        pendingDeleteId: '',
        issueQ: '',
        reports: [],
        backendReady: false
    };

    const openModal = (id) => document.getElementById(id)?.classList.remove('hidden');
    const closeModal = (id) => document.getElementById(id)?.classList.add('hidden');

    const canCreate = () => window.FrontAuthz?.isTeacher?.() ?? false;

    const normalizeVisibleReports = (list) => {
        const arr = Array.isArray(list) ? list : [];
        return arr.filter(r => !r?.hiddenInList);
    };

    const seedReportsIfNeeded = () => {
        const cur = getReports();
        if (cur.length) return;
        const base = [
            {
                id: 'rep-20260318-01',
                templateId: 'tpl-3',
                name: '岗位技能测评个人报告',
                type: 'job',
                dimension: 'personal',
                status: 'issued',
                createdAt: '2026-03-18',
                createdBy: 'teacher',
                issuedAt: '2026-03-19',
                recipients: ['s-01'],
                issueRecords: [{ at: '2026-03-19', count: 1, status: 'success' }]
            },
            {
                id: 'rep-20260318-02',
                templateId: 'tpl-5',
                name: '常规测评个人报告',
                type: 'normal',
                dimension: 'personal',
                status: 'unissued',
                createdAt: '2026-03-18',
                createdBy: 'teacher',
                issuedAt: '',
                recipients: [],
                issueRecords: []
            },
            {
                id: 'rep-20260317-01',
                templateId: 'tpl-4',
                name: '岗位技能测评班级报告（计应2301）',
                type: 'job',
                dimension: 'group',
                status: 'unissued',
                createdAt: '2026-03-17',
                createdBy: 'admin',
                issuedAt: '',
                recipients: [],
                issueRecords: []
            },
            {
                id: 'rep-20260316-01',
                templateId: 'tpl-1',
                name: '性格测评个人报告',
                type: 'personality',
                dimension: 'personal',
                status: 'unissued',
                createdAt: '2026-03-16',
                createdBy: 'teacher',
                issuedAt: '',
                recipients: [],
                issueRecords: []
            },
            {
                id: 'rep-20260315-01',
                templateId: 'tpl-2',
                name: '性格测评群体报告（高一（2）班）',
                type: 'personality',
                dimension: 'group',
                status: 'unissued',
                createdAt: '2026-03-15',
                createdBy: 'admin',
                issuedAt: '',
                recipients: [],
                issueRecords: []
            }
        ];
        setReports(base);
    };

    const render = () => {
        const tbody = $('#rr-tbody');
        const empty = $('#rr-empty');
        const wrap = $('#rr-table-wrap');
        if (!tbody || !empty || !wrap) return;

        const q = String(state.q || '').trim().toLowerCase();
        const list = normalizeVisibleReports(getReports()).filter(r => {
            if (state.type !== 'all' && String(r.type) !== state.type) return false;
            if (state.dimension !== 'all' && String(r.dimension) !== state.dimension) return false;
            if (state.status !== 'all') {
                const st = String(r.status || '');
                if (state.status === 'issued' && st !== 'issued') return false;
                if (state.status === 'unissued' && st === 'issued') return false;
            }
            if (q && !String(r.name || '').toLowerCase().includes(q)) return false;
            return true;
        });

        empty.classList.toggle('hidden', list.length > 0);
        wrap.classList.toggle('hidden', list.length === 0);

        const canDelete = (r) => window.FrontAuthz?.canManageReport?.(r) ?? false;

        tbody.innerHTML = list.map(r => {
            const isPersonal = String(r.dimension) === 'personal';
            const isGroup = String(r.dimension) === 'group';
            const displayName = isPersonal
                ? String(r.name || '').replace(/\s*[（(][^）)]*[）)]\s*$/, '')
                : String(r.name || '');
            const btnDetail = isPersonal ? `<button class="btn btn-primary btn-sm" type="button" data-act="detail" data-id="${r.id}">详情</button>` : '';
            const btnPreview = !isPersonal ? `<button class="btn btn-outline btn-sm" type="button" data-act="preview" data-id="${r.id}">预览</button>` : '';
            const btnDownloadPdf = isGroup ? `<button class="btn btn-outline btn-sm" type="button" data-act="download_pdf" data-id="${r.id}">下载PDF</button>` : '';
            const btnRegen = canDelete(r) && !r.archived ? `<button class="btn btn-outline btn-sm" type="button" data-act="regenerate" data-id="${r.id}">重新生成</button>` : '';
            const btnDelete = canDelete(r) ? `<button class="btn btn-outline btn-sm" type="button" data-act="delete" data-id="${r.id}">删除</button>` : '';
            const archivedTag = r.archived ? '<span class="rc-tag rc-tag--gray" style="margin-left:8px;">旧版</span>' : '';
            const errTip = String(r.status) === 'failed' && r.errorReason ? ` title="失败原因：${String(r.errorReason).replace(/"/g, '&quot;')}"` : '';
            return `
                <tr>
                    <td style="font-weight:900;color:rgba(17,17,17,.82);"${errTip}>${displayName}${archivedTag}</td>
                    <td>${typeLabel(r.type)}</td>
                    <td>${dimLabel(r.dimension)}</td>
                    <td>${statusTag(r.status)}</td>
                    <td>${String(r.createdAt || '')}</td>
                    <td>${String(r.createdBy || '')}</td>
                    <td>
                        <div style="display:flex;gap:8px;flex-wrap:wrap;">
                            ${btnDetail}${btnPreview}${btnDownloadPdf}${btnRegen}${btnDelete}
                        </div>
                    </td>
                </tr>
            `;
        }).join('');
    };

    const openIssue = (reportId) => {
        const report = getReports().find(x => String(x.id) === String(reportId));
        if (!report) return;
        if (!(window.FrontAuthz?.canManageReport?.(report) ?? false)) return;
        if (report.archived) return;
        if (String(report.dimension) !== 'personal' || String(report.status) !== 'unissued') return;
        state.pendingIssueId = String(reportId);
        state.issuePick = new Set();
        state.issueQ = '';
        const title = $('#rr-issue-title');
        const tbody = $('#rr-issue-tbody');
        const msg = $('#rr-issue-msg');
        if (title) title.textContent = `当前报告：${report.name}`;
        if (msg) {
            msg.textContent = '群体报告禁止发放；个人报告将按学生发放对应的个人子报告。';
            msg.className = 'paper-library-msg msg-info';
        }
        const search = $('#rr-issue-search');
        if (search) search.value = '';

        const renderIssueRows = () => {
            if (!tbody) return;
            const q = String(state.issueQ || '').trim();
            const childIds = Array.isArray(report.personReportIds) ? report.personReportIds.map(String).filter(Boolean) : [];
            const byId = new Map(getReports().map(r => [String(r?.id || ''), r]));
            const rows = childIds.map(id => byId.get(id)).filter(Boolean).map(r0 => ({
                reportId: String(r0.id || ''),
                studentId: String(r0.studentId || ''),
                name: String(r0.studentName || ''),
                cls: String(r0.studentClass || ''),
                no: String(r0.studentNo || '')
            })).filter(s => {
                if (!q) return true;
                const hay = `${s.name}${s.no}${s.cls}`.toLowerCase();
                return hay.includes(String(q).toLowerCase());
            });
            tbody.innerHTML = rows.map(s => `
                    <tr>
                        <td><input type="checkbox" data-rr-stu="1" value="${s.reportId}" ${state.issuePick.has(s.reportId) ? 'checked' : ''}></td>
                        <td>${s.name}</td>
                        <td>${s.cls}</td>
                        <td>${s.no}</td>
                    </tr>
                `).join('') || `<tr><td colspan="4" style="padding:14px;color:rgba(17,17,17,.55);">暂无匹配学生。</td></tr>`;
            tbody.querySelectorAll('input[data-rr-stu="1"]').forEach(cb => {
                cb.addEventListener('change', () => {
                    const id = String(cb.value || '');
                    if (!id) return;
                    if (cb.checked) state.issuePick.add(id);
                    else state.issuePick.delete(id);
                });
            });
        };
        renderIssueRows();
        const all = $('#rr-issue-all');
        if (all) all.checked = false;
        openModal('rr-issue-modal');

        if (search) {
            search.oninput = (e) => {
                state.issueQ = String(e.target?.value || '');
                renderIssueRows();
            };
        }
    };

    const doIssue = () => {
        const id = state.pendingIssueId;
        if (!id) return;
        const list = getReports();
        const idx = list.findIndex(x => String(x.id) === String(id));
        if (idx === -1) return;
        if (!state.issuePick.size) {
            toast('请选择接收人', 'warning');
            return;
        }
        const now = new Date();
        const yyyy = now.getFullYear();
        const mm = String(now.getMonth() + 1).padStart(2, '0');
        const dd = String(now.getDate()).padStart(2, '0');
        const stamp = `${yyyy}-${mm}-${dd}`;
        const parent = { ...list[idx] };
        const pickedChildIds = Array.from(state.issuePick).map(String).filter(Boolean);
        const byId = new Map(list.map(r => [String(r?.id || ''), r]));
        const pickedChildren = pickedChildIds.map(id0 => byId.get(id0)).filter(Boolean);
        const recipientStudentIds = pickedChildren.map(r0 => String(r0?.studentId || '')).filter(Boolean);
        parent.status = 'issued';
        parent.issuedAt = stamp;
        parent.recipients = recipientStudentIds;
        parent.issueRecords = [
            ...(Array.isArray(parent.issueRecords) ? parent.issueRecords : []),
            { at: stamp, count: recipientStudentIds.length, status: 'success' }
        ];
        list[idx] = parent;

        pickedChildren.forEach((r0) => {
            r0.status = 'issued';
            r0.issuedAt = stamp;
            r0.recipients = [String(r0.studentId || '')].filter(Boolean);
            r0.issueRecords = [
                ...(Array.isArray(r0.issueRecords) ? r0.issueRecords : []),
                { at: stamp, count: 1, status: 'success' }
            ];
        });
        setReports(list);
        if (state.backendReady) {
            const jobs = [
                apiRequest('/api/report-instances/upsert', { method: 'POST', body: JSON.stringify(parent) }),
                ...pickedChildren.map(r0 => apiRequest('/api/report-instances/upsert', { method: 'POST', body: JSON.stringify(r0) }))
            ];
            Promise.allSettled(jobs)
                .catch((e) => toast(`同步后端失败：${e?.message || e}`, 'warning'));
        }
        closeModal('rr-issue-modal');
        render();
        toast('发放成功', 'success');
    };

    const doDelete = (id) => {
        const list = getReports();
        const idx = list.findIndex(x => String(x.id) === String(id));
        if (idx === -1) return;
        list.splice(idx, 1);
        setReports(list);
        if (state.backendReady) {
            apiRequest(`/api/report-instances/${encodeURIComponent(String(id))}`, { method: 'DELETE' })
                .catch((e) => toast(`后端删除失败：${e?.message || e}`, 'warning'));
        }
        render();
        toast('已删除', 'success');
    };

    const openDelete = (id) => {
        state.pendingDeleteId = String(id || '');
        const report = getReports().find(x => String(x.id) === String(id)) || null;
        if (!report) return;
        if (!(window.FrontAuthz?.canManageReport?.(report) ?? false)) return;
        const nameEl = document.getElementById('rr-delete-name');
        if (nameEl) nameEl.textContent = String(report?.name || '');
        openModal('rr-delete-modal');
    };

    const doDeleteConfirm = () => {
        const id = String(state.pendingDeleteId || '');
        if (!id) return;
        state.pendingDeleteId = '';
        closeModal('rr-delete-modal');
        doDelete(id);
    };

    const doRegenerate = (id) => {
        const list = getReports();
        const idx = list.findIndex(x => String(x.id) === String(id));
        if (idx === -1) return;
        const cur = list[idx];
        if (!(window.FrontAuthz?.canManageReport?.(cur) ?? false)) return;
        if (cur.archived) return;
        if (!state.backendReady) {
            toast('后端不可用，无法重新生成', 'warning');
            return;
        }
        const ok = window.confirm('确认重新生成该报告？重新生成会基于最新作答重新计算并覆盖报告内容。');
        if (!ok) return;

        toast('正在重新生成...', 'info');
        apiRequest(`/api/report-instances/${encodeURIComponent(String(id))}/regenerate`, { method: 'POST' })
            .then(() => {
                toast('重新生成成功', 'success');
                load().then(render).catch(() => {});
            })
            .catch((e) => toast(`重新生成失败：${e?.message || e}`, 'error'));
    };

    const bind = () => {
        state.role = window.FrontAuthz?.getRole?.() || state.role;
        $('#rr-create')?.addEventListener('click', () => {
            if (!canCreate()) return;
            window.location.href = 'report-create.html';
        });
        $('#rr-search-btn')?.addEventListener('click', () => {
            state.q = String($('#rr-search')?.value || '');
            render();
        });
        $('#rr-search')?.addEventListener('input', (e) => {
            state.q = String(e.target?.value || '');
            render();
        });
        $('#rr-filter-type')?.addEventListener('change', (e) => { state.type = String(e.target?.value || 'all'); render(); });
        $('#rr-filter-dimension')?.addEventListener('change', (e) => { state.dimension = String(e.target?.value || 'all'); render(); });
        $('#rr-filter-status')?.addEventListener('change', (e) => { state.status = String(e.target?.value || 'all'); render(); });
        $('#rr-reset')?.addEventListener('click', () => {
            state.q = '';
            state.type = 'all';
            state.dimension = 'all';
            state.status = 'all';
            const s = $('#rr-search');
            if (s) s.value = '';
            const t = $('#rr-filter-type'); if (t) t.value = 'all';
            const d = $('#rr-filter-dimension'); if (d) d.value = 'all';
            const st = $('#rr-filter-status'); if (st) st.value = 'all';
            render();
        });

        document.body.addEventListener('click', (e) => {
            const close = e.target?.closest?.('[data-rr-close]');
            if (close) {
                const k = close.getAttribute('data-rr-close');
                if (k === 'issue') closeModal('rr-issue-modal');
                if (k === 'delete') closeModal('rr-delete-modal');
                return;
            }
            const act = e.target?.closest?.('[data-act]');
            if (!act) return;
            const a = act.getAttribute('data-act');
            const id = act.getAttribute('data-id');
            if (!a || !id) return;
            if (a === 'detail') {
                window.location.href = `report-person-list.html?${new URLSearchParams({ id }).toString()}`;
            }
            if (a === 'preview') {
                const report = getReports().find(x => String(x.id) === String(id)) || null;
                if (report?.isBatch) {
                    const batchId = String(report.batchId || report.id || '');
                    window.location.href = `report-batch.html?${new URLSearchParams({ batchId }).toString()}`;
                } else {
                    window.location.href = `report-detail.html?${new URLSearchParams({ id }).toString()}`;
                }
            }
            if (a === 'download_pdf') {
                const report = getReports().find(x => String(x.id) === String(id)) || null;
                if (!report) return;
                if (String(report.dimension) !== 'group') return;
                const url = `report-detail.html?${new URLSearchParams({ id, autoExport: '1' }).toString()}`;
                window.open(url, '_blank');
            }
            if (a === 'regenerate') doRegenerate(id);
            if (a === 'delete') openDelete(id);
        });

        $('#rr-issue-all')?.addEventListener('change', (e) => {
            const checked = Boolean(e.target?.checked);
            const q = String(state.issueQ || '').trim();
            const report = getReports().find(x => String(x.id) === String(state.pendingIssueId)) || null;
            const childIds = report && Array.isArray(report.personReportIds) ? report.personReportIds.map(String).filter(Boolean) : [];
            const byId = new Map(getReports().map(r => [String(r?.id || ''), r]));
            const ids = childIds.map(id => byId.get(id)).filter(Boolean).map(r0 => ({
                reportId: String(r0.id || ''),
                name: String(r0.studentName || ''),
                cls: String(r0.studentClass || ''),
                no: String(r0.studentNo || '')
            })).filter(s => {
                if (!q) return true;
                const hay = `${s.name}${s.no}${s.cls}`.toLowerCase();
                return hay.includes(String(q).toLowerCase());
            }).map(x => x.reportId);
            if (checked) ids.forEach(id => state.issuePick.add(id));
            else ids.forEach(id => state.issuePick.delete(id));
            $('#rr-issue-tbody')?.querySelectorAll?.('input[data-rr-stu="1"]')?.forEach?.(cb => { cb.checked = checked ? state.issuePick.has(String(cb.value || '')) : state.issuePick.has(String(cb.value || '')); });
        });

        $('#rr-issue-ok')?.addEventListener('click', doIssue);
        document.getElementById('rr-delete-ok')?.addEventListener('click', doDeleteConfirm);
    };

    const init = () => {
        const migrateLocalIfAny = async () => {
            const local = loadJson(STORAGE_REPORTS, []);
            if (!Array.isArray(local) || !local.length) return;
            const jobs = local.map(r => apiRequest('/api/report-instances/upsert', { method: 'POST', body: JSON.stringify(r) }));
            await Promise.allSettled(jobs);
            try { sessionStorage.removeItem(STORAGE_REPORTS); } catch { }
        };
        apiRequest('/api/report-instances')
            .then(async (list) => {
                state.backendReady = true;
                if (Array.isArray(list)) state.reports = list;
                else state.reports = [];
                await migrateLocalIfAny();
                const refreshed = await apiRequest('/api/report-instances').catch(() => state.reports);
                state.reports = Array.isArray(refreshed) ? refreshed : state.reports;
            })
            .catch(() => {
                state.backendReady = false;
                seedReportsIfNeeded();
                state.reports = getReports();
            })
            .finally(() => {
                bind();
                render();
            });
    };

    if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', init);
    else init();
})();
