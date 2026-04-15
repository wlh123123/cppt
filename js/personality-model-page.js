document.addEventListener('DOMContentLoaded', () => {
    const root = document.getElementById('view-personality-model');
    if (!root) return;

    const openInviteBtn = document.getElementById('pm-invite-open');
    const exportBtn = document.getElementById('pm-invite-export');
    const copyLinkBtn = document.getElementById('pm-invite-copy-link');
    const showQrBtn = document.getElementById('pm-invite-show-qr');
    const searchInput = document.getElementById('pm-invite-search');
    const searchBtn = document.getElementById('pm-invite-search-btn');
    const selectedEl = document.getElementById('pm-invite-selected');
    const classFilterEl = document.getElementById('pm-filter-class');
    const majorFilterEl = document.getElementById('pm-filter-major');
    const statusFilterEl = document.getElementById('pm-filter-status');
    const tbodyEl = document.getElementById('pm-invite-tbody');

    const STORAGE_KEY = 'pmHollandInvites:v1';

    const safe = (v) => (v == null ? '' : String(v));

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

    if (!(window.FrontAuthz?.isTeacher?.() ?? false)) {
        toast('权限不足，无法访问性格模型配置', 'warning');
        return;
    }

    const buildInviteLink = (assessmentId, assessmentName) => {
        const params = new URLSearchParams({
            assessmentId: String(assessmentId || ''),
            testName: String(assessmentName || '性格测评')
        });
        try {
            return new URL(`mc-assessment-run.html?${params.toString()}`, window.location.href).toString();
        } catch {
            return `mc-assessment-run.html?${params.toString()}`;
        }
    };

    let inviteLink = '';

    const renderStats = async () => {
        const total = invites.length;
        const done = invites.filter(i => i.completed).length;
        const unfinished = invites.filter(i => !i.completed).length;
        const inProgress = 0;

        const vEls = Array.from(root.querySelectorAll('#pm-panel-stats .pm-stats-grid .pm-stat .v'));
        if (vEls[0]) vEls[0].textContent = String(total);
        if (vEls[1]) vEls[1].textContent = String(done);
        if (vEls[2]) vEls[2].textContent = String(inProgress);
        if (vEls[3]) vEls[3].textContent = String(unfinished);

        const title = root.querySelector('#pm-panel-stats .pm-stat-title');
        if (title) title.textContent = '类型分布';

        const labelMap = {
            R: 'R 现实型',
            I: 'I 研究型',
            A: 'A 艺术型',
            S: 'S 社会型',
            E: 'E 企业型',
            C: 'C 常规型'
        };
        const idxMap = { R: 0, I: 1, A: 2, S: 3, E: 4, C: 5 };

        const rows = Array.from(root.querySelectorAll('#pm-panel-stats .pm-riasec-row'));
        rows.forEach((r, i) => {
            const bar = r.querySelector('i');
            const val = r.querySelector('b');
            if (bar) bar.style.width = '0%';
            if (val) val.textContent = '0%';
            const span = r.querySelector('span');
            const key = Object.keys(idxMap).find(k => idxMap[k] === i);
            if (span && key) span.textContent = labelMap[key];
        });

        if (!state.assessmentId) return;
        try {
            const st = await apiRequest(`/api/assessments/${encodeURIComponent(state.assessmentId)}/personality-stats`);
            const dist = Array.isArray(st?.dist) ? st.dist : [];
            dist.forEach(d => {
                const k = String(d?.k || '').trim();
                const i = idxMap[k];
                if (i == null || !rows[i]) return;
                const pct = Number(d?.pct || 0) || 0;
                const bar = rows[i].querySelector('i');
                const val = rows[i].querySelector('b');
                if (bar) bar.style.width = `${Math.max(0, Math.min(100, pct))}%`;
                if (val) val.textContent = `${pct}%`;
            });
        } catch (e) {
            toast(`统计加载失败：${e?.message || e}`, 'warning');
        }
    };

    const setTab = (key) => {
        const tabs = Array.from(root.querySelectorAll('[data-pm-tab]'));
        tabs.forEach(t => t.classList.toggle('active', t.getAttribute('data-pm-tab') === key));
        const invite = root.querySelector('#pm-panel-invite');
        const stats = root.querySelector('#pm-panel-stats');
        invite?.classList.toggle('hidden', key !== 'invite');
        stats?.classList.toggle('hidden', key !== 'stats');
        if (key === 'invite') renderInviteTable();
        if (key === 'stats') renderStats();
    };

    const downloadTextFile = (content, filename, mime = 'text/csv;charset=utf-8') => {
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

    const nowText = () => new Date().toISOString().slice(0, 10);

    const copyText = async (text) => {
        try {
            if (navigator.clipboard && window.isSecureContext) {
                await navigator.clipboard.writeText(text);
                return true;
            }
        } catch {
        }
        try {
            const ta = document.createElement('textarea');
            ta.value = text;
            ta.style.position = 'fixed';
            ta.style.left = '-9999px';
            ta.style.top = '0';
            document.body.appendChild(ta);
            ta.focus();
            ta.select();
            const ok = document.execCommand('copy');
            ta.remove();
            return ok;
        } catch {
            return false;
        }
    };

    const ensureQrModal = () => {
        let modal = document.getElementById('pm-qr-modal');
        if (modal) return modal;
        modal = document.createElement('div');
        modal.className = 'pm-qr-modal';
        modal.id = 'pm-qr-modal';
        modal.innerHTML = `
            <div class="pm-qr-card" role="dialog" aria-modal="true" aria-label="测评链接">
                <div class="pm-qr-head">
                    <div class="pm-qr-title">测评链接与二维码</div>
                    <button class="pm-qr-close" type="button" id="pm-qr-close"><i class="ri-close-line"></i></button>
                </div>
                <div class="pm-qr-body">
                    <div class="pm-qr-row">
                        <div class="pm-qr-label">链接</div>
                        <div class="pm-qr-linkbox">
                            <input type="text" id="pm-qr-link" readonly>
                            <button class="btn btn-outline btn-sm" type="button" id="pm-qr-copy"><i class="ri-link"></i> 复制</button>
                        </div>
                    </div>
                    <div class="pm-qr-grid">
                        <div class="pm-qr-panel">
                            <div class="pm-qr-subtitle">二维码</div>
                            <div class="pm-qr-code">
                                <img id="pm-qr-img" alt="二维码">
                            </div>
                            <div class="pm-qr-hint">所有受邀请人使用同一链接与二维码</div>
                        </div>
                        <div class="pm-qr-panel">
                            <div class="pm-qr-subtitle">说明</div>
                            <div class="pm-qr-note">
                                建议将链接/二维码发送到班级群或学习平台，学生打开后进入测评页面开始作答。
                            </div>
                        </div>
                    </div>
                </div>
                <div class="pm-qr-foot">
                    <button class="btn btn-primary" type="button" id="pm-qr-ok">关闭</button>
                </div>
            </div>
        `;
        document.body.appendChild(modal);
        return modal;
    };

    const openQrModal = () => {
        const modal = ensureQrModal();
        const linkEl = modal.querySelector('#pm-qr-link');
        const imgEl = modal.querySelector('#pm-qr-img');
        if (linkEl) linkEl.value = inviteLink;
        if (imgEl) {
            const api = 'https://api.qrserver.com/v1/create-qr-code/';
            const src = `${api}?${new URLSearchParams({ size: '240x240', data: inviteLink }).toString()}`;
            imgEl.src = src;
        }

        const close = () => modal.classList.remove('open');
        modal.classList.add('open');
        modal.onclick = (e) => {
            if (e.target === modal) close();
        };
        modal.querySelector('#pm-qr-close')?.addEventListener('click', close, { once: true });
        modal.querySelector('#pm-qr-ok')?.addEventListener('click', close, { once: true });
        modal.querySelector('#pm-qr-copy')?.addEventListener('click', async () => {
            const ok = await copyText(inviteLink);
            window.UiDialog?.toast?.(ok ? '链接已复制' : '复制失败，请手动复制', { type: ok ? 'success' : 'error' });
        }, { once: true });
    };

    let orgTree = [
        {
            id: 'dept-a',
            type: 'dept',
            name: '信息工程学院',
            children: [
                {
                    id: 'dept-a1',
                    type: 'dept',
                    name: '软件工程',
                    children: [
                        {
                            id: 'dept-a1c1',
                            type: 'dept',
                            name: '软件 1 班',
                            children: [
                                { id: 'stu-20260001', type: 'person', name: '张三', studentId: '20260001', className: '软件 1 班', major: '软件工程' },
                                { id: 'stu-20260002', type: 'person', name: '李四', studentId: '20260002', className: '软件 1 班', major: '软件工程' },
                                { id: 'stu-20260003', type: 'person', name: '赵六', studentId: '20260003', className: '软件 1 班', major: '软件工程' }
                            ]
                        },
                        {
                            id: 'dept-a1c2',
                            type: 'dept',
                            name: '软件 2 班',
                            children: [
                                { id: 'stu-20260004', type: 'person', name: '王五', studentId: '20260004', className: '软件 2 班', major: '软件工程' },
                                { id: 'stu-20260005', type: 'person', name: '钱七', studentId: '20260005', className: '软件 2 班', major: '软件工程' }
                            ]
                        }
                    ]
                },
                {
                    id: 'dept-a2',
                    type: 'dept',
                    name: '大数据技术',
                    children: [
                        {
                            id: 'dept-a2c1',
                            type: 'dept',
                            name: '数据 1 班',
                            children: [
                                { id: 'stu-20260006', type: 'person', name: '孙八', studentId: '20260006', className: '数据 1 班', major: '大数据技术' },
                                { id: 'stu-20260007', type: 'person', name: '周九', studentId: '20260007', className: '数据 1 班', major: '大数据技术' }
                            ]
                        },
                        {
                            id: 'dept-a2c2',
                            type: 'dept',
                            name: '数据 2 班',
                            children: [
                                { id: 'stu-20260008', type: 'person', name: '吴十', studentId: '20260008', className: '数据 2 班', major: '大数据技术' },
                                { id: 'stu-20260009', type: 'person', name: '郑十一', studentId: '20260009', className: '数据 2 班', major: '大数据技术' }
                            ]
                        }
                    ]
                }
            ]
        },
        {
            id: 'dept-b',
            type: 'dept',
            name: '经济管理学院',
            children: [
                {
                    id: 'dept-b1',
                    type: 'dept',
                    name: '电子商务',
                    children: [
                        {
                            id: 'dept-b1c1',
                            type: 'dept',
                            name: '电商 1 班',
                            children: [
                                { id: 'stu-20260010', type: 'person', name: '冯十二', studentId: '20260010', className: '电商 1 班', major: '电子商务' },
                                { id: 'stu-20260011', type: 'person', name: '陈十三', studentId: '20260011', className: '电商 1 班', major: '电子商务' }
                            ]
                        }
                    ]
                }
            ]
        }
    ];

    const buildNodeMap = (nodes) => {
        const map = new Map();
        const walk = (n) => {
            map.set(n.id, n);
            (n.children || []).forEach(walk);
        };
        nodes.forEach(walk);
        return map;
    };

    let nodeMap = buildNodeMap(orgTree);

    const collectPeopleIds = (node) => {
        const ids = [];
        const walk = (n) => {
            if (n.type === 'person') ids.push(n.id);
            (n.children || []).forEach(walk);
        };
        walk(node);
        return ids;
    };

    const listAllPeople = () => {
        const people = [];
        orgTree.forEach(rootNode => {
            collectPeopleIds(rootNode).forEach(pid => {
                const p = nodeMap.get(pid);
                if (p) people.push(p);
            });
        });
        return people;
    };

    const mapOrgNode = (n, ctx) => {
        const type = String(n?.type || '').toLowerCase();
        if (type === 'person') {
            const uid = String(n?.userId || '').trim();
            return {
                id: uid,
                type: 'person',
                name: String(n?.userName || ''),
                studentId: String(n?.userCode || ''),
                className: String(ctx?.className || ''),
                major: String(ctx?.majorName || '')
            };
        }
        const nextCtx = { ...(ctx || {}) };
        if (type === 'major') nextCtx.majorName = String(n?.name || '');
        if (type === 'class') nextCtx.className = String(n?.name || '');
        const children = Array.isArray(n?.children) ? n.children.map(ch => mapOrgNode(ch, nextCtx)).filter(Boolean) : [];
        return { id: String(n?.id || ''), type: 'dept', name: String(n?.name || ''), children };
    };

    const refreshOrgTree = async () => {
        try {
            const t = await apiRequest('/api/org/tree');
            if (Array.isArray(t) && t.length) {
                orgTree = t.map(x => mapOrgNode(x, {})).filter(Boolean);
                nodeMap = buildNodeMap(orgTree);
            }
        } catch {
        }
    };

    const ensureAssessment = async () => {
        const qs = new URLSearchParams(window.location.search || '');
        const fromUrl = String(qs.get('assessmentId') || '').trim();
        const tryIds = [];
        if (fromUrl) tryIds.push(fromUrl);
        tryIds.push('a-personality-001');
        for (const id of tryIds) {
            try {
                const a = await apiRequest(`/api/assessments/${encodeURIComponent(id)}`);
                if (a?.id) {
                    state.assessmentId = String(a.id);
                    state.assessmentName = String(a.name || a.testName || '性格测评');
                    inviteLink = buildInviteLink(state.assessmentId, state.assessmentName);
                    return;
                }
            } catch {
            }
        }
        try {
            const list = await apiRequest('/api/assessments');
            const picked = Array.isArray(list) ? list.find(x => String(x?.type || '') === 'personality') : null;
            if (picked?.id) {
                state.assessmentId = String(picked.id);
                state.assessmentName = String(picked.name || picked.testName || '性格测评');
                inviteLink = buildInviteLink(state.assessmentId, state.assessmentName);
            }
        } catch {
        }
    };

    const refreshInvitesFromBackend = async () => {
        if (!state.assessmentId) return;
        try {
            const page = await apiRequest(`/api/assessments/${encodeURIComponent(state.assessmentId)}/participants?${new URLSearchParams({ page: '1', pageSize: '200', status: 'all', sortKey: 'submittedAt', sortDir: 'desc' }).toString()}`);
            const items = Array.isArray(page?.items) ? page.items : [];
            invites = items.map(x => ({
                id: String(x?.userId || ''),
                personId: String(x?.userId || ''),
                name: String(x?.name || ''),
                studentId: String(x?.code || ''),
                className: String(x?.className || ''),
                major: String(x?.majorName || ''),
                sentAt: String(x?.invitedAt || '').slice(0, 10) || '',
                completed: String(x?.status || '') === 'done',
                attemptId: x?.attemptId != null ? Number(x.attemptId) : null
            })).filter(x => x.id);
            modalSelected = new Set(invites.map(i => i.personId).filter(Boolean));
            renderSelectedSummary(modalSelected);
            renderInviteTable();
            renderStats();
        } catch (e) {
            toast(e?.message || e, 'error');
        }
    };

    const loadInvites = () => [];

    const saveInvites = () => {};

    let invites = loadInvites();
    const state = { assessmentId: '', assessmentName: '' };
    let inviteSearch = '';

    const setOptions = (selectEl, values, placeholder) => {
        if (!selectEl) return;
        const current = selectEl.value || '';
        selectEl.innerHTML = `<option value="">${safe(placeholder)}</option>` + values.map(v => `<option value="${safe(v)}">${safe(v)}</option>`).join('');
        selectEl.value = values.includes(current) ? current : '';
    };

    const updateFilters = () => {
        const classes = Array.from(new Set(invites.map(i => i.className).filter(Boolean))).sort((a, b) => a.localeCompare(b, 'zh-CN'));
        const majors = Array.from(new Set(invites.map(i => i.major).filter(Boolean))).sort((a, b) => a.localeCompare(b, 'zh-CN'));
        setOptions(classFilterEl, classes, '全部班级');
        setOptions(majorFilterEl, majors, '全部专业');
    };

    const matchesInvite = (inv) => {
        const c = classFilterEl?.value || '';
        const m = majorFilterEl?.value || '';
        const s = statusFilterEl?.value || '';
        if (c && inv.className !== c) return false;
        if (m && inv.major !== m) return false;
        if (s === 'done' && !inv.completed) return false;
        if (s === 'todo' && inv.completed) return false;
        const q = (inviteSearch || '').trim();
        if (q) {
            const hay = `${inv.name} ${inv.studentId} ${inv.className} ${inv.major}`.toLowerCase();
            if (!hay.includes(q.toLowerCase())) return false;
        }
        return true;
    };

    const renderInviteTable = () => {
        if (!tbodyEl) return;
        updateFilters();
        const list = invites.filter(matchesInvite).sort((a, b) => String(b.sentAt).localeCompare(String(a.sentAt)));
        if (list.length === 0) {
            tbodyEl.innerHTML = `<tr><td colspan="7" style="text-align:center;color:rgba(17,17,17,0.55);padding:18px 0;">暂无已发送邀请</td></tr>`;
            return;
        }
        tbodyEl.innerHTML = list.map(inv => `
            <tr>
                <td>${safe(inv.name)}</td>
                <td>${safe(inv.studentId)}</td>
                <td>${safe(inv.className)}</td>
                <td>${safe(inv.major)}</td>
                <td>${inv.completed ? `<span class="pm-badge done">已完成</span>` : `<span class="pm-badge todo">未完成</span>`}</td>
                <td>${safe(inv.sentAt)}</td>
                <td>
                    <div style="display:flex;gap:8px;flex-wrap:wrap;">
                        <button class="btn btn-outline btn-sm" type="button" data-action="attempt" data-id="${safe(inv.id)}" ${inv.attemptId ? '' : 'disabled'}>作答详情</button>
                        <button class="btn btn-primary btn-sm" type="button" data-action="report" data-id="${safe(inv.id)}" ${inv.attemptId ? '' : 'disabled'}>性格报告</button>
                    </div>
                </td>
            </tr>
        `).join('');
    };

    const renderSelectedSummary = (selectedPeopleSet) => {
        if (!selectedEl) return;
        const ids = Array.from(selectedPeopleSet || []);
        if (ids.length === 0) {
            selectedEl.innerHTML = '';
            return;
        }
        const people = ids.map(id => nodeMap.get(id)).filter(p => p && p.type === 'person');
        const names = people.map(p => p.name).slice(0, 6);
        const more = people.length - names.length;
        selectedEl.innerHTML = `
            <span class="k">已选 ${people.length} 人</span>
            ${names.map(n => `<span class="tag">${safe(n)}</span>`).join('')}
            ${more > 0 ? `<span class="k">+${more}</span>` : ''}
        `;
    };

    const ensureOrgModal = () => {
        let modal = document.getElementById('pm-org-modal');
        if (modal) return modal;
        modal = document.createElement('div');
        modal.className = 'pm-org-modal';
        modal.id = 'pm-org-modal';
        modal.innerHTML = `
            <div class="pm-org-card" role="dialog" aria-modal="true" aria-label="测评邀请">
                <div class="pm-org-head">
                    <div class="pm-org-title">发起邀请</div>
                    <button class="pm-org-close" type="button" data-pm-org-close><i class="ri-close-line"></i></button>
                </div>
                <div class="pm-org-body">
                    <div class="pm-org-toolbar">
                        <div class="search-input-wrapper">
                            <i class="ri-search-line"></i>
                            <input type="text" id="pm-org-search" placeholder="搜索部门/姓名/学号...">
                        </div>
                        <button class="btn btn-outline" type="button" id="pm-org-select-all">全选</button>
                        <button class="btn btn-outline" type="button" id="pm-org-invert">反选</button>
                    </div>
                    <div class="pm-org-tree" id="pm-org-tree"></div>
                </div>
                <div class="pm-org-foot">
                    <div class="pm-org-selected" id="pm-org-selected">已选择 0 人</div>
                    <div class="pm-org-actions">
                        <button class="btn btn-outline" type="button" data-pm-org-cancel>取消</button>
                        <button class="btn btn-primary" type="button" id="pm-org-confirm" disabled>确认</button>
                    </div>
                </div>
            </div>
        `;
        document.body.appendChild(modal);
        return modal;
    };

    let modalSnapshot = new Set();
    let modalSelected = new Set();
    let modalExpanded = new Set(['dept-a', 'dept-a1', 'dept-a1c1', 'dept-a2', 'dept-b']);
    let modalQuery = '';

    const filterTree = (nodes, query) => {
        const q = (query || '').trim().toLowerCase();
        if (!q) return nodes;
        const match = (n) => {
            const text = `${n.name || ''} ${(n.studentId || '')}`.toLowerCase();
            return text.includes(q);
        };
        const walk = (n) => {
            const children = (n.children || []).map(walk).filter(Boolean);
            if (match(n) || children.length) {
                return { ...n, children };
            }
            return null;
        };
        return nodes.map(walk).filter(Boolean);
    };

    const countSelectedUnder = (node) => {
        const ids = collectPeopleIds(node);
        const selected = ids.filter(id => modalSelected.has(id)).length;
        return { selected, total: ids.length };
    };

    const renderOrgTree = () => {
        const modal = ensureOrgModal();
        const treeEl = modal.querySelector('#pm-org-tree');
        const selectedTextEl = modal.querySelector('#pm-org-selected');
        const confirmBtn = modal.querySelector('#pm-org-confirm');
        if (!treeEl) return;

        const shown = filterTree(orgTree, modalQuery);
        treeEl.innerHTML = '';

        const renderNodes = (nodes, level = 0) => {
            nodes.forEach(n => {
                const row = document.createElement('div');
                row.className = 'pm-org-row';
                row.style.paddingLeft = `${10 + level * 18}px`;
                const hasChildren = (n.children || []).length > 0;
                const expanded = hasChildren && modalExpanded.has(n.id);
                const isPerson = n.type === 'person';

                const checkbox = document.createElement('input');
                checkbox.type = 'checkbox';
                checkbox.dataset.id = n.id;
                checkbox.dataset.type = n.type;
                checkbox.checked = isPerson ? modalSelected.has(n.id) : false;

                const arrow = document.createElement('span');
                arrow.className = `pm-org-arrow ${hasChildren ? '' : 'leaf'}`;
                arrow.innerHTML = hasChildren ? '<i class="ri-arrow-right-s-line"></i>' : '<i class="ri-record-circle-line"></i>';
                if (hasChildren) arrow.style.transform = expanded ? 'rotate(90deg)' : 'rotate(0deg)';

                const name = document.createElement('span');
                name.className = 'pm-org-name';
                name.textContent = n.name;

                const meta = document.createElement('span');
                meta.className = 'pm-org-meta';
                if (isPerson) meta.textContent = `${safe(n.studentId)} · ${safe(n.major)}`;
                else {
                    const c = countSelectedUnder(n);
                    meta.textContent = `${c.selected}/${c.total}`;
                }

                row.appendChild(checkbox);
                row.appendChild(arrow);
                row.appendChild(name);
                row.appendChild(meta);

                const toggleExpand = () => {
                    if (!hasChildren) return;
                    if (modalExpanded.has(n.id)) modalExpanded.delete(n.id);
                    else modalExpanded.add(n.id);
                    renderOrgTree();
                };

                arrow.addEventListener('click', (e) => {
                    e.stopPropagation();
                    toggleExpand();
                });

                row.addEventListener('click', (e) => {
                    const t = e.target;
                    if (t && t.tagName === 'INPUT') return;
                    checkbox.checked = !checkbox.checked;
                    checkbox.dispatchEvent(new Event('change', { bubbles: true }));
                });

                checkbox.addEventListener('change', () => {
                    if (isPerson) {
                        if (checkbox.checked) modalSelected.add(n.id);
                        else modalSelected.delete(n.id);
                    } else {
                        const baseNode = nodeMap.get(n.id);
                        const ids = baseNode ? collectPeopleIds(baseNode) : [];
                        if (checkbox.checked) ids.forEach(id => modalSelected.add(id));
                        else ids.forEach(id => modalSelected.delete(id));
                    }
                    renderSelectedSummary(modalSelected);
                    renderOrgTree();
                });

                treeEl.appendChild(row);

                if (hasChildren && expanded) renderNodes(n.children, level + 1);
            });
        };

        renderNodes(shown, 0);

        Array.from(treeEl.querySelectorAll('input[type="checkbox"][data-type="dept"]')).forEach(cb => {
            const id = cb.getAttribute('data-id');
            const baseNode = nodeMap.get(id);
            if (!baseNode) return;
            const c = countSelectedUnder(baseNode);
            cb.checked = c.total > 0 && c.selected === c.total;
            cb.indeterminate = c.selected > 0 && c.selected < c.total;
        });

        const peopleCount = Array.from(modalSelected).map(id => nodeMap.get(id)).filter(p => p && p.type === 'person').length;
        if (selectedTextEl) selectedTextEl.textContent = `已选择 ${peopleCount} 人`;
        if (confirmBtn) confirmBtn.disabled = peopleCount === 0;
    };

    const openOrgModal = () => {
        const modal = ensureOrgModal();
        modalSnapshot = new Set(modalSelected);
        modalQuery = '';
        const searchEl = modal.querySelector('#pm-org-search');
        if (searchEl) searchEl.value = '';
        renderOrgTree();
        modal.classList.add('open');

        const close = (apply) => {
            modal.classList.remove('open');
            if (!apply) {
                modalSelected = new Set(modalSnapshot);
                renderSelectedSummary(modalSelected);
            }
        };

        const closeBtn = modal.querySelector('[data-pm-org-close]');
        const cancelBtn = modal.querySelector('[data-pm-org-cancel]');
        if (closeBtn) closeBtn.onclick = () => close(false);
        if (cancelBtn) cancelBtn.onclick = () => close(false);
        modal.onclick = (e) => {
            if (e.target === modal) close(false);
        };

        const selectAllBtn = modal.querySelector('#pm-org-select-all');
        if (selectAllBtn) selectAllBtn.onclick = () => {
            const shown = filterTree(orgTree, modalQuery);
            const visiblePeople = [];
            const walk = (nodes) => nodes.forEach(n => {
                if (n.type === 'person') visiblePeople.push(n.id);
                (n.children || []).forEach(ch => walk([ch]));
            });
            walk(shown);
            visiblePeople.forEach(id => modalSelected.add(id));
            renderSelectedSummary(modalSelected);
            renderOrgTree();
        };

        const invertBtn = modal.querySelector('#pm-org-invert');
        if (invertBtn) invertBtn.onclick = () => {
            const shown = filterTree(orgTree, modalQuery);
            const visiblePeople = [];
            const walk = (nodes) => nodes.forEach(n => {
                if (n.type === 'person') visiblePeople.push(n.id);
                (n.children || []).forEach(ch => walk([ch]));
            });
            walk(shown);
            visiblePeople.forEach(id => {
                if (modalSelected.has(id)) modalSelected.delete(id);
                else modalSelected.add(id);
            });
            renderSelectedSummary(modalSelected);
            renderOrgTree();
        };

        const searchBox = modal.querySelector('#pm-org-search');
        if (searchBox) searchBox.oninput = (e) => {
            modalQuery = e.target.value || '';
            renderOrgTree();
        };

        const confirmBtn = modal.querySelector('#pm-org-confirm');
        if (confirmBtn) confirmBtn.onclick = async () => {
            if (!state.assessmentId) {
                toast('未找到性格测评，请稍后重试', 'warning');
                return;
            }
            const selectedPeople = Array.from(modalSelected).map(id => nodeMap.get(id)).filter(p => p && p.type === 'person');
            if (!selectedPeople.length) return;
            const rules = selectedPeople.map(p => ({ ruleType: 'user', refId: null, refKey: String(p.id) }));
            try {
                await apiRequest(`/api/assessments/${encodeURIComponent(state.assessmentId)}/publish-scope`, {
                    method: 'POST',
                    body: JSON.stringify({ rules })
                });
                await apiRequest(`/api/assessments/${encodeURIComponent(state.assessmentId)}/snapshot-roster?lock=true`, { method: 'POST' });
                toast('邀请名单已保存', 'success');
                await refreshInvitesFromBackend();
                close(true);
            } catch (e) {
                toast(`保存失败：${e?.message || e}`, 'error');
            }
        };
    };

    openInviteBtn?.addEventListener('click', () => openOrgModal());

    copyLinkBtn?.addEventListener('click', async () => {
        if (!inviteLink) {
            toast('链接尚未准备好，请稍后重试', 'warning');
            return;
        }
        const ok = await copyText(inviteLink);
        window.UiDialog?.toast?.(ok ? '链接已复制' : '复制失败，请手动复制', { type: ok ? 'success' : 'error' });
    });

    showQrBtn?.addEventListener('click', () => {
        if (!inviteLink) {
            toast('链接尚未准备好，请稍后重试', 'warning');
            return;
        }
        openQrModal();
    });

    exportBtn?.addEventListener('click', () => {
        const headers = ['姓名', '学号', '班级', '专业', '完成状态', '邀请时间'];
        const rows = invites.filter(matchesInvite).map(i => [
            i.name,
            i.studentId,
            i.className,
            i.major,
            i.completed ? '已完成' : '未完成',
            i.sentAt
        ]);
        const csv = [headers, ...rows]
            .map(r => r.map(v => `"${safe(v).replace(/"/g, '""')}"`).join(','))
            .join('\n');
        downloadTextFile(csv, `霍兰德测评邀请名单-${nowText()}.csv`);
    });

    searchBtn?.addEventListener('click', () => {
        inviteSearch = searchInput?.value || '';
        renderInviteTable();
    });

    searchInput?.addEventListener('keydown', (e) => {
        if (e.key === 'Enter') {
            inviteSearch = searchInput.value || '';
            renderInviteTable();
        }
    });

    classFilterEl?.addEventListener('change', renderInviteTable);
    majorFilterEl?.addEventListener('change', renderInviteTable);
    statusFilterEl?.addEventListener('change', renderInviteTable);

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

    const clamp = (n, min, max) => Math.max(min, Math.min(max, n));

    const ensureReportModal = () => {
        let modal = document.getElementById('pm-report-modal');
        if (modal) return modal;
        modal = document.createElement('div');
        modal.className = 'pm-report-modal';
        modal.id = 'pm-report-modal';
        modal.innerHTML = `
            <div class="pm-report-card" role="dialog" aria-modal="true" aria-label="报告预览">
                <div class="pm-report-head">
                    <div class="pm-report-title" id="pm-report-title">报告预览</div>
                    <div class="pm-report-actions">
                        <button class="btn btn-outline btn-sm" type="button" id="pm-report-poster"><i class="ri-image-2-line"></i> 生成海报</button>
                        <button class="btn btn-outline btn-sm" type="button" id="pm-report-download"><i class="ri-download-2-line"></i> 下载</button>
                        <button class="pm-report-close" type="button" id="pm-report-close"><i class="ri-close-line"></i></button>
                    </div>
                </div>
                <div class="pm-report-body" id="pm-report-body"></div>
            </div>
        `;
        document.body.appendChild(modal);
        return modal;
    };

    const buildRadarSvg = (items, showNorm, activeKey) => {
        const size = 280;
        const center = size / 2;
        const maxR = 100;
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

        const levels = [0.25, 0.5, 0.75, 1];
        const grid = levels.map(l => `<polygon points="${poly(l, false)}" fill="none" stroke="rgba(0,0,0,0.08)"/>`).join('');
        const axes = items.map((_, i) => {
            const p = polar(i, 1);
            return `<line x1="${center}" y1="${center}" x2="${p.x.toFixed(1)}" y2="${p.y.toFixed(1)}" stroke="rgba(0,0,0,0.10)"/>`;
        }).join('');

        const actual = poly(items.map(it => it.score), true);
        const norm = poly(items.map(() => 55), true);

        const labels = items.map((it, i) => {
            const p = polar(i, 1.18);
            const anchor = p.x < center - 6 ? 'end' : (p.x > center + 6 ? 'start' : 'middle');
            const isActive = it.key === activeKey;
            const fill = isActive ? 'rgba(108,93,211,0.95)' : 'rgba(0,0,0,0.65)';
            return `<text data-dim="${it.key}" x="${p.x.toFixed(1)}" y="${p.y.toFixed(1)}" text-anchor="${anchor}" font-size="12" fill="${fill}" style="cursor:pointer;font-weight:900;">${safe(it.key)} ${safe(it.name)}</text>`;
        }).join('');

        const points = items.map((it, i) => {
            const p = polar(i, 1);
            const isActive = it.key === activeKey;
            const dotFill = isActive ? 'rgba(108,93,211,0.95)' : 'rgba(0,0,0,0.25)';
            return `
                <circle cx="${p.x.toFixed(1)}" cy="${p.y.toFixed(1)}" r="4" fill="${dotFill}"/>
                <circle data-dim="${it.key}" cx="${p.x.toFixed(1)}" cy="${p.y.toFixed(1)}" r="16" fill="transparent" style="cursor:pointer;"/>
            `;
        }).join('');

        return `
            <svg width="${size}" height="${size}" viewBox="0 0 ${size} ${size}">
                ${grid}
                ${axes}
                ${showNorm ? `<polygon points="${norm}" fill="rgba(0,0,0,0.03)" stroke="rgba(0,0,0,0.22)" stroke-dasharray="5,4"/>` : ''}
                <polygon points="${actual}" fill="rgba(108,93,211,0.18)" stroke="rgba(108,93,211,0.68)" stroke-width="2"/>
                ${points}
                ${labels}
            </svg>
        `;
    };

    const intensityLabel = (score) => {
        if (score >= 85) return '极高';
        if (score >= 70) return '较高';
        if (score >= 55) return '中等';
        if (score >= 40) return '较低';
        return '较弱';
    };

    const buildReportHtml = (inv) => {
        const seed = `${inv.personId}|${inv.sentAt}|holland`;
        const rand = mulberry32(hashString(seed) || 1);

        const profile = inv?._profile || null;
        const pct = profile && typeof profile === 'object' ? (profile.pct || profile.pctMap || null) : null;
        const fromBackend = pct && typeof pct === 'object';

        const dims = [
            { key: 'R', name: '现实型' },
            { key: 'I', name: '研究型' },
            { key: 'A', name: '艺术型' },
            { key: 'S', name: '社会型' },
            { key: 'E', name: '企业型' },
            { key: 'C', name: '常规型' }
        ].map(d => {
            const v = fromBackend ? Number(pct[d.key] ?? 0) : (38 + rand() * 55 + (d.key === 'E' ? 6 : 0));
            return ({ ...d, score: Math.round(clamp(v, 0, 100)) });
        });

        const top = dims.slice().sort((a, b) => b.score - a.score).slice(0, 3);
        const bottom = dims.slice().sort((a, b) => a.score - b.score).slice(0, 3);

        const code = top.map(d => d.key).join('');
        const roleMap = {
            EAS: '创意操盘手',
            ESA: '影响型创意者',
            ESI: '团队推动者',
            IAS: '洞察型创作者',
            RIC: '务实执行者',
            SEC: '服务型组织者'
        };
        const role = roleMap[code] || '多元探索者';

        const sloganMap = {
            E: '用影响力凝聚资源，把目标变成团队共同的行动。',
            A: '用审美与创意点亮表达，把灵感变成可被看见的作品。',
            S: '用共情与连接推动协作，让每个人都能在团队中发光。',
            I: '用好奇与逻辑拆解问题，让答案更接近真相。',
            R: '用动手与实践验证想法，让结果说话。',
            C: '用秩序与流程守住底线，让系统稳定高效。'
        };
        const slogan = `${sloganMap[top[0].key] || '把兴趣当作起点，把行动当作答案。'}`;

        const defs = {
            R: '偏好动手实践、工具设备与可视化成果，喜欢把事情做出来。',
            I: '偏好探索与分析，享受思考、推理与验证，追求更清晰的答案。',
            A: '偏好创意表达与审美体验，重视独特性、灵感与自由度。',
            S: '偏好帮助他人、协作与沟通，重视关系、共情与影响。',
            E: '偏好组织推动与资源整合，喜欢目标导向、决策与带领。',
            C: '偏好规则与秩序，喜欢流程化、结构化与细致的执行。'
        };

        const coreText = (k) => {
            const d = dims.find(x => x.key === k);
            return `核心结论：${safe(k)} 型得分 ${safe(d?.score)}，${defs[k] || ''}`;
        };

        const moreText = (k) => {
            const templates = {
                E: '典型表现：你更愿意站在“把事推进去”的位置，擅长设定目标、拆解任务与协调资源。\n典型职业案例：项目运营、市场策划、产品经理（偏业务）、社团负责人。',
                A: '典型表现：你对表达方式、作品质感与创意点子更敏感，愿意在“怎么更好看/更有趣”上投入。\n典型职业案例：视觉设计、短视频创作、交互设计、文案策划。',
                S: '典型表现：你擅长理解他人需求与情绪，在沟通与协作中更容易形成信任关系。\n典型职业案例：班助/辅导员助理、客户成功、教育培训、HR 方向。',
                I: '典型表现：你喜欢把问题拆开研究，用证据说话，更享受“找到规律”的过程。\n典型职业案例：数据分析、测试/质量、科研助理、算法/工程分析方向。',
                R: '典型表现：你更偏好可落地的任务与明确的工具方法，愿意通过实践积累熟练度。\n典型职业案例：运维、硬件/设备、工程实施、实验室技术员。',
                C: '典型表现：你擅长按规则与流程推进细节，追求一致性与可控性。\n典型职业案例：行政助理、文档管理、财务助理、数据录入与流程运营。'
            };
            return templates[k] || '';
        };

        const comboTitle = `当 ${top[0].key} 遇见 ${top[1].key} 与 ${top[2].key}`;
        const comboDesc = `你的组合优势是：既能发挥「${top[0].name}」的主导特质，又能融合「${top[1].name}」与「${top[2].name}」的协作/表达能力，在“提出方案→组织推进→落地复盘”链路上更具完整性。`;

        const potentialDesc = bottom.map(d => {
            const hint = d.key === 'C'
                ? '在处理繁琐流程时，试着把流程拆成“可完成的小关卡”，用工具或模板提升效率。'
                : (d.key === 'R'
                    ? '把抽象想法落到可操作步骤：用清单与小实验，把“做出来”当成验证。'
                    : (d.key === 'I'
                        ? '遇到复杂问题时先提出 2-3 个可验证假设，再用资料/数据做快速验证。'
                        : (d.key === 'S'
                            ? '在协作中练习“复述对方需求 + 给出下一步”，让沟通更高效。'
                            : (d.key === 'A'
                                ? '用低成本方式练习表达：每周输出一份小作品或小总结，积累表达肌肉。'
                                : '给自己设定一个可量化的小目标，并定期复盘推进节奏。'))));
            return `潜能激发区：${d.key} ${d.name}（${d.score}）— ${hint}`;
        }).join('\n');

        const industries = {
            E: ['运营/市场', '项目管理', '商务拓展', '创业与管理'],
            A: ['视觉/新媒体', '产品体验', '内容创作', '品牌设计'],
            S: ['教育培训', '用户服务', '组织发展', '公共服务'],
            I: ['数据分析', '测试质量', '研究助理', '工程分析'],
            R: ['工程实施', '设备运维', '实验实训', '制造与工艺'],
            C: ['流程运营', '财务助理', '文档管理', '数据治理']
        };
        const cloud = (industries[top[0].key] || []).slice(0, 4);

        const jobs = [
            { name: '岗位建议：核心推荐岗位', match: 90, gap: '核心能力缺口提示：补齐“数据分析/表达呈现/项目协作”中的一项，会让你更快形成优势闭环。' },
            { name: '岗位建议：潜力发展岗位', match: 82, gap: '核心能力缺口提示：把兴趣转化为作品集或项目经历，用结果证明能力。' },
            { name: '岗位建议：探索尝试岗位', match: 76, gap: '核心能力缺口提示：优先完成一次真实场景的实践任务，验证是否喜欢。' }
        ];

        const tasks = [
            { t: '阅读一本与兴趣相关的入门书/文章', d: '用 30 分钟快速了解该方向的核心概念与典型案例。' },
            { t: '参加一次社团/班级活动并主动承担一个角色', d: '在真实协作中观察自己的偏好：组织、表达还是支持他人。' },
            { t: '用工具完成一个小作品/小项目', d: '比如一份可视化报告、一个小页面、一次流程优化或一次实训记录。' }
        ];

        const cover = `
            <div class="pm-r-card">
                <div class="pm-r-cover">
                    <div class="pm-r-cover-top">
                        <div>
                            <div class="pm-r-code">${safe(code)} · ${safe(role)}</div>
                            <div class="pm-r-role">霍兰德职业兴趣深度分析报告</div>
                            <div class="pm-r-sub">兴趣是起点，行动是答案</div>
                        </div>
                    </div>
                    <div class="pm-r-slogan">${safe(slogan)}</div>
                    <div class="pm-r-meta">
                        <span>${safe(inv.name)} · ${safe(inv.major)}</span>
                        <span>${safe(inv.className)}</span>
                        <span>测评时间：${safe(inv.sentAt)}</span>
                    </div>
                </div>
            </div>
        `;

        const dimCards = top.map(d => `
            <div class="pm-r-dim" id="pm-r-dim-${safe(d.key)}" data-dim="${safe(d.key)}">
                <h4>${safe(d.key)} ${safe(d.name)} · ${safe(intensityLabel(d.score))}</h4>
                <div class="core"><b>${safe(coreText(d.key))}</b></div>
                <div class="pm-r-more">${safe(moreText(d.key)).replace(/\n/g, '<br>')}</div>
                <button class="pm-r-more-btn" type="button" data-action="toggle-more">查看更多</button>
            </div>
        `).join('');

        const barHtml = dims.map(d => `
            <div class="pm-r-bar" data-dim="${safe(d.key)}">
                <div class="n">${safe(d.key)} ${safe(d.name)}</div>
                <div class="t"><div class="f" style="width:${safe(d.score)}%"></div></div>
                <div class="v">${safe(d.score)} · ${safe(intensityLabel(d.score))}</div>
            </div>
        `).join('');

        return {
            title: `${inv.name} · 霍兰德测评报告`,
            code,
            role,
            dims,
            top,
            cover,
            part1: `
                <div class="pm-r-card">
                    <div class="pm-r-section">
                        <div class="pm-r-h3">Part 1：你的能量图谱</div>
                        <div class="pm-r-grid">
                            <div class="pm-r-block">
                                <div class="pm-r-block-title">增强型雷达图</div>
                                <div id="pm-radar" data-show-norm="0" data-active="${safe(top[0].key)}">${buildRadarSvg(dims, false, top[0].key)}</div>
                                <label class="pm-r-toggle"><input type="checkbox" id="pm-norm-toggle"> 查看常模对比</label>
                            </div>
                            <div class="pm-r-block">
                                <div class="pm-r-block-title">能量条（点击聚焦维度）</div>
                                <div class="pm-r-bars">${barHtml}</div>
                            </div>
                        </div>
                    </div>
                </div>
            `,
            part2: `
                <div class="pm-r-card">
                    <div class="pm-r-section">
                        <div class="pm-r-h3">Part 2：深度解码</div>
                        <div class="pm-r-cards">${dimCards}</div>
                        <div class="pm-r-wide">
                            <div class="t">${safe(comboTitle)}</div>
                            <div class="d">${safe(comboDesc)}</div>
                        </div>
                        <div class="pm-r-wide">
                            <div class="t">潜能激发区</div>
                            <div class="d">${safe(potentialDesc).replace(/\n/g, '<br>')}</div>
                        </div>
                    </div>
                </div>
            `,
            part3: `
                <div class="pm-r-card">
                    <div class="pm-r-section">
                        <div class="pm-r-h3">Part 3：行动地图</div>
                        <div class="pm-r-wide">
                            <div class="t">推荐赛道（示例）</div>
                            <div class="d">${cloud.map(t => `<span style="display:inline-flex;margin:4px 6px 0 0;padding:3px 10px;border-radius:999px;border:1px solid rgba(0,0,0,0.08);background:#fff;font-size:12px;">${safe(t)}</span>`).join('')}</div>
                        </div>
                        <div class="pm-r-jobs">
                            ${jobs.map(j => `
                                <div class="pm-r-job">
                                    <div class="name">${safe(j.name)}</div>
                                    <div class="meta"><span>匹配度 ${safe(j.match)}%</span></div>
                                    <div class="gap">${safe(j.gap)}</div>
                                </div>
                            `).join('')}
                        </div>
                        <div class="pm-r-wide">
                            <div class="t">本周挑战</div>
                            <div class="pm-r-actions">
                                ${tasks.map((t, idx) => `
                                    <div class="pm-r-task" data-task="${safe(idx)}">
                                        <input type="checkbox" data-action="task">
                                        <div>
                                            <div class="t">${safe(t.t)}</div>
                                            <div class="d">${safe(t.d)}</div>
                                        </div>
                                    </div>
                                `).join('')}
                            </div>
                        </div>
                    </div>
                </div>
            `,
            footer: `
                <div class="pm-r-card">
                    <div class="pm-r-footer">
                        <div><b>重要声明：</b>本报告揭示的是你的“职业舒适区”，而非“职业技能包”。从兴趣到胜任，还需要刻意练习与实践积累。</div>
                        <div class="pm-r-warn">科学使用指南：兴趣只是起点，建议结合能力、价值观与现实机会，持续迭代你的职业选择。</div>
                        <div style="margin-top:10px;">免责声明：本报告仅供教育与自我探索参考，不作为唯一决策依据。</div>
                    </div>
                </div>
            `
        };
    };

    const openReportPreview = (inv) => {
        const modal = ensureReportModal();
        const titleEl = modal.querySelector('#pm-report-title');
        const bodyEl = modal.querySelector('#pm-report-body');
        const closeBtn = modal.querySelector('#pm-report-close');
        const downloadBtn = modal.querySelector('#pm-report-download');
        const posterBtn = modal.querySelector('#pm-report-poster');

        const report = buildReportHtml(inv);
        if (titleEl) titleEl.textContent = report.title;

        if (bodyEl) {
            bodyEl.innerHTML = `<div class="pm-report-wrap">${report.cover}${report.part1}${report.part2}${report.part3}${report.footer}</div>`;
        }

        const renderRadar = () => {
            const wrap = modal.querySelector('#pm-radar');
            if (!wrap) return;
            const showNorm = wrap.getAttribute('data-show-norm') === '1';
            const activeKey = wrap.getAttribute('data-active') || report.top[0].key;
            wrap.innerHTML = buildRadarSvg(report.dims, showNorm, activeKey);
        };

        const setActiveDim = (key) => {
            const wrap = modal.querySelector('#pm-radar');
            if (!wrap) return;
            wrap.setAttribute('data-active', key);
            renderRadar();
            const dimCard = modal.querySelector(`#pm-r-dim-${key}`);
            dimCard?.scrollIntoView({ behavior: 'smooth', block: 'start' });
        };

        modal.onclick = (e) => {
            if (e.target === modal) modal.classList.remove('open');
        };
        if (closeBtn) closeBtn.onclick = () => modal.classList.remove('open');

        const normToggle = modal.querySelector('#pm-norm-toggle');
        if (normToggle) {
            normToggle.checked = false;
            normToggle.onchange = () => {
                const wrap = modal.querySelector('#pm-radar');
                if (!wrap) return;
                wrap.setAttribute('data-show-norm', normToggle.checked ? '1' : '0');
                renderRadar();
            };
        }

        modal.querySelectorAll('.pm-r-bar[data-dim]').forEach(el => {
            el.addEventListener('click', () => setActiveDim(el.getAttribute('data-dim')));
        });

        modal.querySelector('#pm-radar')?.addEventListener('click', (e) => {
            const t = e.target;
            const key = t?.getAttribute?.('data-dim') || t?.closest?.('[data-dim]')?.getAttribute?.('data-dim');
            if (!key) return;
            setActiveDim(key);
        });

        modal.querySelectorAll('.pm-r-dim [data-action="toggle-more"]').forEach(btn => {
            btn.addEventListener('click', () => {
                const card = btn.closest('.pm-r-dim');
                if (!card) return;
                card.classList.toggle('expanded');
                btn.textContent = card.classList.contains('expanded') ? '收起' : '查看更多';
            });
        });

        modal.querySelectorAll('.pm-r-task input[data-action="task"]').forEach(cb => {
            cb.addEventListener('change', () => {
                const task = cb.closest('.pm-r-task');
                if (!task) return;
                task.classList.toggle('done', cb.checked);
            });
        });

        if (posterBtn) posterBtn.onclick = () => window.UiDialog?.toast?.('可使用“下载”导出报告 HTML（或浏览器打印为 PDF）。', { type: 'info' });

        if (downloadBtn) {
            downloadBtn.onclick = () => {
                const reportCss = `
                    body{margin:0;background:#f6f7fb;font-family:Arial,Helvetica,"Microsoft YaHei",sans-serif;color:rgba(17,17,17,.92)}
                    .pm-report-wrap{max-width:980px;margin:0 auto;padding:16px;display:flex;flex-direction:column;gap:14px}
                    .pm-r-card{background:#fff;border:1px solid rgba(0,0,0,.06);border-radius:16px;box-shadow:0 10px 26px rgba(8,16,50,.05);overflow:hidden}
                    .pm-r-cover{padding:22px 20px;background:radial-gradient(1000px 420px at 0% 0%, rgba(108,93,211,.30), transparent 60%),radial-gradient(900px 380px at 100% 0%, rgba(77,124,255,.22), transparent 58%),linear-gradient(135deg, rgba(17,17,17,.02), rgba(17,17,17,0))}
                    .pm-r-code{font-size:34px;font-weight:900;letter-spacing:2px;color:rgba(17,17,17,.92)}
                    .pm-r-role{font-size:14px;font-weight:900;margin-top:8px;color:rgba(108,93,211,.95)}
                    .pm-r-sub{margin-top:10px;font-size:13px;color:rgba(17,17,17,.62)}
                    .pm-r-slogan{margin-top:14px;padding:12px 14px;border-radius:14px;border:1px solid rgba(108,93,211,.18);background:rgba(108,93,211,.06);font-size:13px;font-weight:800;line-height:1.8}
                    .pm-r-meta{margin-top:14px;display:flex;gap:12px;flex-wrap:wrap;font-size:12px;color:rgba(17,17,17,.60)}
                    .pm-r-meta span{padding:4px 10px;border-radius:999px;border:1px solid rgba(0,0,0,.08);background:rgba(255,255,255,.72)}
                    .pm-r-section{padding:16px}
                    .pm-r-h3{font-size:14px;font-weight:900;margin:0 0 12px}
                    .pm-r-grid{display:grid;grid-template-columns:360px minmax(0,1fr);gap:14px;align-items:start}
                    .pm-r-block{border:1px solid rgba(0,0,0,.08);border-radius:14px;background:rgba(0,0,0,.02);padding:12px}
                    .pm-r-block-title{font-size:13px;font-weight:900;margin:0 0 10px}
                    .pm-r-bars{display:flex;flex-direction:column;gap:10px}
                    .pm-r-bar{display:grid;grid-template-columns:90px 1fr 80px;gap:10px;align-items:center;font-size:12px}
                    .pm-r-bar .t{height:10px;border-radius:999px;background:rgba(0,0,0,.08);border:1px solid rgba(0,0,0,.08);overflow:hidden}
                    .pm-r-bar .f{height:100%;background:linear-gradient(90deg,#6c5dd3,#4d7cff)}
                    .pm-r-cards{display:grid;grid-template-columns:repeat(3,minmax(0,1fr));gap:12px}
                    .pm-r-dim{border:1px solid rgba(0,0,0,.08);border-radius:14px;background:#fff;padding:12px}
                    .pm-r-dim h4{font-size:13px;font-weight:900;margin:0 0 8px}
                    .pm-r-more{margin-top:10px;font-size:13px;line-height:1.7;color:rgba(17,17,17,.70)}
                    .pm-r-wide{margin-top:12px;border:1px solid rgba(0,0,0,.08);border-radius:14px;background:rgba(0,0,0,.02);padding:12px}
                    .pm-r-wide .t{font-size:13px;font-weight:900;margin:0 0 8px}
                    .pm-r-wide .d{font-size:13px;line-height:1.7;color:rgba(17,17,17,.70)}
                    .pm-r-jobs{display:grid;grid-template-columns:repeat(3,minmax(0,1fr));gap:12px}
                    .pm-r-job{border:1px solid rgba(0,0,0,.08);border-radius:14px;background:#fff;padding:12px}
                    .pm-r-job .name{font-weight:900;margin-bottom:8px}
                    .pm-r-job .meta{font-size:12px;color:rgba(17,17,17,.62);margin-bottom:10px}
                    .pm-r-actions{display:grid;grid-template-columns:repeat(3,minmax(0,1fr));gap:12px}
                    .pm-r-task{border:1px solid rgba(0,0,0,.08);border-radius:14px;background:#fff;padding:12px;display:flex;gap:10px}
                    .pm-r-task .t{font-weight:900;margin-bottom:6px}
                    .pm-r-task .d{font-size:13px;line-height:1.7;color:rgba(17,17,17,.70)}
                    .pm-r-footer{border-top:1px solid rgba(0,0,0,.06);background:rgba(0,0,0,.02);padding:14px 16px;font-size:12px;line-height:1.8;color:rgba(17,17,17,.60)}
                    .pm-r-warn{margin-top:10px;border-radius:14px;border:1px solid rgba(250,173,20,.28);background:rgba(250,173,20,.10);padding:12px 14px;font-weight:800;color:rgba(17,17,17,.72)}
                    @media(max-width:980px){.pm-r-grid{grid-template-columns:1fr}.pm-r-cards,.pm-r-jobs,.pm-r-actions{grid-template-columns:1fr}}
                `;
                const html = `<!DOCTYPE html><html lang="zh-CN"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"><title>${safe(report.title)}</title><style>${reportCss}</style></head><body>${modal.querySelector('.pm-report-wrap')?.outerHTML || ''}</body></html>`;
                downloadTextFile(html, `${inv.name}-霍兰德测评报告.html`, 'text/html;charset=utf-8');
            };
        }

        modal.classList.add('open');
        renderRadar();
    };

    tbodyEl?.addEventListener('click', async (e) => {
        const btn = e.target.closest?.('[data-action]');
        if (!btn) return;
        const action = btn.getAttribute('data-action');
        const id = btn.getAttribute('data-id');
        const inv = invites.find(i => String(i.id) === String(id));
        if (!inv || !inv.attemptId || !state.assessmentId) return;

        if (action === 'attempt') {
            const url = `paper-assessment-detail.html?${new URLSearchParams({ assessmentId: state.assessmentId, attemptId: String(inv.attemptId), userId: String(inv.personId || inv.id || '') }).toString()}`;
            window.open(url, '_blank');
            return;
        }
        if (action === 'report') {
            try {
                const detail = await apiRequest(`/api/assessments/${encodeURIComponent(state.assessmentId)}/attempts/${encodeURIComponent(String(inv.attemptId))}`);
                const profile = detail?.personality || null;
                if (!profile) {
                    toast('未获取到性格测评结果', 'warning');
                    return;
                }
                openReportPreview({ ...inv, _profile: profile });
            } catch (e2) {
                toast(e2?.message || e2, 'error');
            }
        }
    });

    root.addEventListener('click', (e) => {
        const btn = e.target.closest?.('[data-pm-tab]');
        if (!btn) return;
        setTab(btn.getAttribute('data-pm-tab'));
    });

    setTab('invite');
    (async () => {
        await refreshOrgTree();
        await ensureAssessment();
        await refreshInvitesFromBackend();
    })();
});
