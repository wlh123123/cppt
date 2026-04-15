document.addEventListener('DOMContentLoaded', async () => {
    const calcImportanceFromPR = (pLabel, rLabel) => {
        const pMap = { '罕见': 1, '核心': 4, '必备': 5 };
        const rMap = { '一般': 2, '熟悉': 3, '精通': 4, '专家': 5 };
        const p = pMap[String(pLabel || '').trim()] || 0;
        const r = rMap[String(rLabel || '').trim()] || 0;
        return Math.max(p, r, 0);
    };

    const standardRowsTemplate = [
        { abilityId: 'std-001', dim: '工具要求', name: '售后服务跟踪与跟进', p: 0.55, pLabel: '核心', r: 0.64, rLabel: '精通', importance: calcImportanceFromPR('核心', '精通'), ai: 11.2, manual: 11.2, active: true },
        { abilityId: 'std-002', dim: '技术技能', name: '专业知识与技能', p: 0.55, pLabel: '核心', r: 0.64, rLabel: '精通', importance: calcImportanceFromPR('核心', '精通'), ai: 11.2, manual: 11.2, active: true },
        { abilityId: 'std-003', dim: '技术技能', name: '车辆检测与评价', p: 0.55, pLabel: '核心', r: 0.64, rLabel: '精通', importance: calcImportanceFromPR('核心', '精通'), ai: 11.2, manual: 11.2, active: true },
        { abilityId: 'std-004', dim: '技术技能', name: '稀有车型发动机调校', p: 0.32, pLabel: '罕见', r: 0.85, rLabel: '专家', importance: calcImportanceFromPR('罕见', '专家'), ai: 11.5, manual: 11.5, active: true },
        { abilityId: 'std-005', dim: '综合素质', name: '服务礼仪规范', p: 0.55, pLabel: '核心', r: 0.85, rLabel: '专家', importance: calcImportanceFromPR('核心', '专家'), ai: 13.6, manual: 13.6, active: true },
        { abilityId: 'std-006', dim: '综合素质', name: '客户关系维护', p: 0.85, pLabel: '必备', r: 0.85, rLabel: '专家', importance: calcImportanceFromPR('必备', '专家'), ai: 16.5, manual: 16.5, active: true },
        { abilityId: 'std-007', dim: '综合素质', name: '问题解决与应对', p: 0.55, pLabel: '核心', r: 0.64, rLabel: '精通', importance: calcImportanceFromPR('核心', '精通'), ai: 11.2, manual: 11.2, active: true },
        { abilityId: 'std-008', dim: '综合素质', name: '沟通协调能力', p: 0.85, pLabel: '必备', r: 0.64, rLabel: '精通', importance: calcImportanceFromPR('必备', '精通'), ai: 13.6, manual: 13.6, active: true }
    ];

    const cloneRows = (templateRows) => templateRows.map(r => ({ ...r }));
    let rows = cloneRows(standardRowsTemplate);

    const tbody = document.getElementById('sm-table-body');
    const totalEl = document.getElementById('sm-total-weight');
    const msgEl = document.getElementById('sm-total-msg');

    const titleEl = document.getElementById('sm-title');
    const jobEl = document.getElementById('sm-job');
    const countEl = document.getElementById('sm-count');
    const jobSelectEl = document.getElementById('sm-job-select');
    const jobInputEl = document.getElementById('sm-job-input');
    const versionSelectEl = document.getElementById('sm-version-select');
    const versionTriggerBtn = document.getElementById('sm-version-trigger');
    const versionTriggerTextEl = document.getElementById('sm-version-trigger-text');
    const versionDropdownEl = document.getElementById('sm-version-dropdown');
    const versionListEl = document.getElementById('sm-version-list');
    const restoreAbilityBtn = document.getElementById('sm-restore-ability');
    const batchImportBtn = document.getElementById('sm-batch-import');
    const addAbilityBtn = document.getElementById('sm-add-ability');
    const aiAssignBtn = document.getElementById('sm-ai-assign');
    const normalizeBtn = document.getElementById('sm-normalize');
    const saveBtn = document.getElementById('sm-save');
    const saveAsBtn = document.getElementById('sm-save-as');
    const tableToolbarEl = document.getElementById('sm-table-toolbar');
    const tableHeadEl = document.getElementById('sm-table-head');
    const customNormalizeBtn = document.getElementById('sm-custom-normalize');
    const rowFilterEl = document.getElementById('sm-row-filter');
    const rowStatsEl = document.getElementById('sm-row-stats');
    const addModalEl = document.getElementById('sm-add-ability-modal');
    const addDimInputEl = document.getElementById('sm-add-dim');
    const addDimDropdownEl = document.getElementById('sm-add-dim-dropdown');
    const addDimSearchEl = document.getElementById('sm-add-dim-search');
    const addDimListEl = document.getElementById('sm-add-dim-list');
    const addNameInputEl = document.getElementById('sm-add-name');
    const addImportanceWrapEl = document.getElementById('sm-add-importance');
    const addMsgEl = document.getElementById('sm-add-msg');
    const addConfirmBtn = document.getElementById('sm-add-confirm');
    const addCancelBtn = document.getElementById('sm-add-cancel');
    const addCloseBtn = document.getElementById('sm-add-ability-close');

    const versionModal = document.getElementById('sm-version-modal');
    const versionTitleEl = document.getElementById('sm-version-title');
    const versionInputEl = document.getElementById('sm-version-modal-input');
    const versionCloseBtn = document.getElementById('sm-version-close');
    const versionCancelBtn = document.getElementById('sm-version-cancel');
    const versionConfirmBtn = document.getElementById('sm-version-confirm');

    const restoreModalEl = document.getElementById('sm-restore-modal');
    const restoreCloseBtn = document.getElementById('sm-restore-close');
    const restoreCancelBtn = document.getElementById('sm-restore-cancel');
    const restoreSearchEl = document.getElementById('sm-restore-search');
    const restoreAllEl = document.getElementById('sm-restore-all');
    const restoreBatchBtn = document.getElementById('sm-restore-batch');
    const restoreEmptyEl = document.getElementById('sm-restore-empty');
    const restoreTableWrapEl = document.getElementById('sm-restore-table-wrap');
    const restoreTbodyEl = document.getElementById('sm-restore-tbody');

    const batchImportModalEl = document.getElementById('sm-batch-import-modal');
    const batchImportCloseBtn = document.getElementById('sm-batch-import-close');
    const batchImportCancelBtn = document.getElementById('sm-batch-import-cancel');
    const batchImportConfirmBtn = document.getElementById('sm-batch-import-confirm');
    const batchImportDownloadBtn = document.getElementById('sm-batch-import-download');
    const batchImportFileEl = document.getElementById('sm-batch-import-file');
    const batchImportMsgEl = document.getElementById('sm-batch-import-msg');

    const tabAbilityBtn = document.getElementById('sm-tab-ability');
    const tabInterestBtn = document.getElementById('sm-tab-interest');
    const panelAbilityEl = document.getElementById('sm-panel-ability');
    const panelInterestEl = document.getElementById('sm-panel-interest');
    const interestCanvasEl = document.getElementById('sm-interest-radar');
    const interestInputs = {
        R: document.getElementById('sm-interest-R'),
        I: document.getElementById('sm-interest-I'),
        A: document.getElementById('sm-interest-A'),
        S: document.getElementById('sm-interest-S'),
        E: document.getElementById('sm-interest-E'),
        C: document.getElementById('sm-interest-C')
    };
    const interestRanges = {
        R: document.getElementById('sm-interest-R-range'),
        I: document.getElementById('sm-interest-I-range'),
        A: document.getElementById('sm-interest-A-range'),
        S: document.getElementById('sm-interest-S-range'),
        E: document.getElementById('sm-interest-E-range'),
        C: document.getElementById('sm-interest-C-range')
    };
    const interestErrors = {
        R: document.getElementById('sm-interest-R-error'),
        I: document.getElementById('sm-interest-I-error'),
        A: document.getElementById('sm-interest-A-error'),
        S: document.getElementById('sm-interest-S-error'),
        E: document.getElementById('sm-interest-E-error'),
        C: document.getElementById('sm-interest-C-error')
    };

    const params = new URLSearchParams(window.location.search || '');
    let editorMeta = null;
    const modeFromParams = params.get('mode') || 'edit';
    const sourceFromParams = (params.get('source') || '').toLowerCase();
    const defaultSource = sourceFromParams || 'standard';
    let source = defaultSource;
    let allowAbilityEdit = false;
    let allowWeightEdit = true;
    let synced = false;
    let syncing = false;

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

    const ensureStandardJobOptions = () => {
        if (!jobSelectEl) return;
        const base = Array.isArray(window.StandardJobOptions) ? window.StandardJobOptions : [];
        if (!base.length) return;
        const existing = Array.from(jobSelectEl.options || []).map(o => String(o.value || ''));
        const hasAny = existing.some(v => String(v).trim() && v !== 'all');
        if (hasAny) return;
        base.forEach(j => {
            const id = String(j?.id || '').trim();
            const name = String(j?.name || '').trim();
            if (!id || !name) return;
            const opt = document.createElement('option');
            opt.value = id;
            opt.textContent = name;
            jobSelectEl.appendChild(opt);
        });
    };

    ensureStandardJobOptions();
    let aiSuggestedReady = modeFromParams !== 'new';
    let importanceWeightSyncOn = false;
    let customWeightReady = false;
    let rowFilter = 'all';
    let addModalImportance = 0;
    let lastAddDim = '';
    const addDimCustomPool = new Set();
    const deletedAbilities = [];
    let deletedSuggestEl = null;
    let deletedSuggestRowIndex = -1;
    let deletedSuggestAnchorEl = null;
    let pendingFocusRowIndex = -1;
    let pendingStandardJobId = '';
    let currentJobName = '';
    let currentProfession = 'auto';
    let baselineRows = null;
    let pendingSaveAction = 'update';
    const interestKeys = ['R', 'I', 'A', 'S', 'E', 'C'];
    const createDefaultInterestProfile = () => ({ R: 50, I: 50, A: 50, S: 50, E: 50, C: 50 });
    let interestProfile = createDefaultInterestProfile();
    let interestInited = false;
    let interestBound = false;
    let lastInterestToastAt = 0;
    let lastInterestToastMsg = '';
    let activeTab = 'ability';

    const toastInterest = (msg) => {
        const m = String(msg || '').trim();
        if (!m) return;
        const now = Date.now();
        if (m === lastInterestToastMsg && (now - lastInterestToastAt) < 1200) return;
        if ((now - lastInterestToastAt) < 700) return;
        lastInterestToastAt = now;
        lastInterestToastMsg = m;
        window.UiDialog?.toast?.(m, { type: 'warning' });
    };

    const setActiveTab = (key) => {
        const k = key === 'interest' ? 'interest' : 'ability';
        activeTab = k;
        tabAbilityBtn?.classList.toggle('active', k === 'ability');
        tabInterestBtn?.classList.toggle('active', k === 'interest');
        panelAbilityEl?.classList.toggle('hidden', k !== 'ability');
        panelInterestEl?.classList.toggle('hidden', k !== 'interest');
    };

    const clampInterestInt = (n) => {
        const v = Number(n);
        if (!Number.isFinite(v)) return null;
        const i = Math.trunc(v);
        if (String(i) !== String(v) && v !== i) return null;
        if (i < 1 || i > 100) return null;
        return i;
    };

    const normalizeInterestProfile = (obj) => {
        const base = createDefaultInterestProfile();
        if (!obj || typeof obj !== 'object') return base;
        interestKeys.forEach(k => {
            const v = clampInterestInt(obj[k]);
            if (v != null) base[k] = v;
        });
        return base;
    };

    const loadInterestProfileFromStore = (modelId) => {
        return null;
    };

    const renderInterestForm = () => {
        interestKeys.forEach(k => {
            const el = interestInputs[k];
            if (!el) return;
            el.value = String(interestProfile[k] ?? 50);
        });
    };

    const clearInterestError = (k) => {
        const input = interestInputs[k];
        const err = interestErrors[k];
        if (input) input.classList.remove('invalid');
        if (err) err.textContent = '';
    };

    const setInterestError = (k, msg) => {
        const input = interestInputs[k];
        const err = interestErrors[k];
        if (input) input.classList.add('invalid');
        if (err) err.textContent = String(msg || '').trim();
    };

    const validateInterestProfile = ({ showToast, focusTab } = { showToast: false, focusTab: false }) => {
        const errors = [];
        interestKeys.forEach(k => {
            const input = interestInputs[k];
            const raw = input ? String(input.value || '').trim() : String(interestProfile[k] ?? '').trim();
            if (!raw) {
                setInterestError(k, `${k} 维度分值不能为空`);
                errors.push(`${k} 维度分值不能为空`);
                return;
            }
            const v = clampInterestInt(raw);
            if (v == null) {
                setInterestError(k, `${k} 维度分值需为 1–100 的整数`);
                errors.push(`${k} 维度分值需为 1–100 的整数`);
                return;
            }
            interestProfile[k] = v;
            clearInterestError(k);
        });
        if (!errors.length) return { ok: true, msg: '' };
        if (focusTab) setActiveTab('interest');
        const msg = errors[0];
        if (showToast) toastInterest(`岗位兴趣画像设置：${msg}`);
        return { ok: false, msg };
    };

    const drawInterestRadar = () => {
        if (!interestCanvasEl) return;
        const ctx = interestCanvasEl.getContext('2d');
        if (!ctx) return;
        const dpr = Number(window.devicePixelRatio) || 1;
        const cssW = interestCanvasEl.clientWidth || Number(interestCanvasEl.getAttribute('width')) || 420;
        const cssH = (cssW * 0.86);
        const w = Math.max(220, Math.floor(cssW));
        const h = Math.max(200, Math.floor(cssH));
        if (interestCanvasEl.width !== Math.floor(w * dpr) || interestCanvasEl.height !== Math.floor(h * dpr)) {
            interestCanvasEl.width = Math.floor(w * dpr);
            interestCanvasEl.height = Math.floor(h * dpr);
        }
        ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
        ctx.clearRect(0, 0, w, h);

        const cx = w / 2;
        const cy = h / 2 + 6;
        const radius = Math.min(w, h) * 0.34;
        const levels = 5;
        const labels = ['R', 'I', 'A', 'S', 'E', 'C'];
        const angleStep = (Math.PI * 2) / labels.length;

        const gridColor = 'rgba(17,17,17,0.08)';
        const axisColor = 'rgba(17,17,17,0.14)';
        const labelColor = 'rgba(17,17,17,0.70)';
        const fillColor = 'rgba(108,93,211,0.18)';
        const strokeColor = 'rgba(108,93,211,0.78)';
        const pointColor = 'rgba(108,93,211,0.95)';

        ctx.lineWidth = 1;
        for (let lv = 1; lv <= levels; lv += 1) {
            const r = (radius * lv) / levels;
            ctx.beginPath();
            labels.forEach((_, i) => {
                const a = -Math.PI / 2 + i * angleStep;
                const x = cx + Math.cos(a) * r;
                const y = cy + Math.sin(a) * r;
                if (i === 0) ctx.moveTo(x, y);
                else ctx.lineTo(x, y);
            });
            ctx.closePath();
            ctx.strokeStyle = gridColor;
            ctx.stroke();
        }

        labels.forEach((lab, i) => {
            const a = -Math.PI / 2 + i * angleStep;
            const x = cx + Math.cos(a) * radius;
            const y = cy + Math.sin(a) * radius;
            ctx.beginPath();
            ctx.moveTo(cx, cy);
            ctx.lineTo(x, y);
            ctx.strokeStyle = axisColor;
            ctx.stroke();

            const tx = cx + Math.cos(a) * (radius + 18);
            const ty = cy + Math.sin(a) * (radius + 18);
            ctx.fillStyle = labelColor;
            ctx.font = '12px -apple-system, BlinkMacSystemFont, Segoe UI, PingFang SC, Microsoft YaHei, sans-serif';
            ctx.textAlign = Math.cos(a) > 0.3 ? 'left' : (Math.cos(a) < -0.3 ? 'right' : 'center');
            ctx.textBaseline = Math.sin(a) > 0.3 ? 'top' : (Math.sin(a) < -0.3 ? 'bottom' : 'middle');
            ctx.fillText(lab, tx, ty);
        });

        const points = labels.map((k, i) => {
            const val = clampInterestInt(interestProfile[k]) ?? 50;
            const ratio = Math.max(0, Math.min(1, val / 100));
            const a = -Math.PI / 2 + i * angleStep;
            return {
                x: cx + Math.cos(a) * radius * ratio,
                y: cy + Math.sin(a) * radius * ratio
            };
        });

        ctx.beginPath();
        points.forEach((p, i) => {
            if (i === 0) ctx.moveTo(p.x, p.y);
            else ctx.lineTo(p.x, p.y);
        });
        ctx.closePath();
        ctx.fillStyle = fillColor;
        ctx.fill();
        ctx.strokeStyle = strokeColor;
        ctx.lineWidth = 2;
        ctx.stroke();

        points.forEach(p => {
            ctx.beginPath();
            ctx.arc(p.x, p.y, 3, 0, Math.PI * 2);
            ctx.fillStyle = pointColor;
            ctx.fill();
            ctx.strokeStyle = 'white';
            ctx.lineWidth = 1.5;
            ctx.stroke();
        });
    };

    const syncInterestFromInput = (k, { showToast } = { showToast: false }) => {
        const input = interestInputs[k];
        if (!input) return;
        const raw = String(input.value || '').trim();
        if (!raw) {
            setInterestError(k, `${k} 维度分值不能为空`);
            if (showToast) toastInterest(`岗位兴趣画像设置：${k} 维度分值不能为空`);
            return;
        }
        const v = clampInterestInt(raw);
        if (v == null) {
            setInterestError(k, `${k} 维度分值需为 1–100 的整数`);
            if (showToast) toastInterest(`岗位兴趣画像设置：${k} 维度分值需为 1–100 的整数`);
            return;
        }
        interestProfile[k] = v;
        const range = interestRanges[k];
        if (range) range.value = String(v);
        clearInterestError(k);
        drawInterestRadar();
    };

    const syncInterestFromRange = (k, { showToast } = { showToast: false }) => {
        const range = interestRanges[k];
        const input = interestInputs[k];
        if (!range || !input) return;
        input.value = String(range.value || '').trim();
        syncInterestFromInput(k, { showToast });
    };

    const initInterestArea = () => {
        if (!interestInited) {
            interestInited = true;
            const fromPayload = editorMeta?.interestProfile || null;
            const fromStore = loadInterestProfileFromStore(editorMeta?.modelId || params.get('modelId') || '');
            interestProfile = normalizeInterestProfile(fromPayload || fromStore || createDefaultInterestProfile());
        }
        renderInterestForm();
        interestKeys.forEach(k => {
            const range = interestRanges[k];
            if (range) range.value = String(interestProfile[k] ?? 50);
        });
        drawInterestRadar();
        if (!interestBound) {
            interestBound = true;
            tabAbilityBtn?.addEventListener('click', () => setActiveTab('ability'));
            tabInterestBtn?.addEventListener('click', () => setActiveTab('interest'));
            interestKeys.forEach(k => {
                const input = interestInputs[k];
                if (!input) return;
                input.addEventListener('input', () => syncInterestFromInput(k, { showToast: true }));
                input.addEventListener('blur', () => syncInterestFromInput(k, { showToast: true }));
            });
            interestKeys.forEach(k => {
                const range = interestRanges[k];
                if (!range) return;
                range.addEventListener('input', () => syncInterestFromRange(k, { showToast: false }));
                range.addEventListener('change', () => syncInterestFromRange(k, { showToast: true }));
            });
            window.addEventListener('resize', () => {
                if (activeTab === 'interest') drawInterestRadar();
            });
        }
        setActiveTab(activeTab);
    };

    const versionIdFromParams = String(params.get('versionId') || '').trim();

    if (versionIdFromParams) {
        try {
            const v = await apiRequest(`/api/job-model-versions/${encodeURIComponent(versionIdFromParams)}`);
            if (v) {
                currentJobName = String(v.jobName || '');
                currentProfession = 'auto';
                const ver = String(v.versionNo || 'v1.0');
                editorMeta = {
                    mode: 'edit',
                    modelId: String(v.modelId || ''),
                    versionId: String(v.versionId || versionIdFromParams),
                    jobName: currentJobName,
                    profession: currentProfession,
                    version: ver,
                    source,
                    dataMode: 'editable',
                    title: `${String(v.modelName || '')} (${ver})`,
                    count: v.abilityCount || 0
                };
                if (v.interestProfile) {
                    interestProfile = normalizeInterestProfile(v.interestProfile);
                    interestInited = true;
                }
                if (Array.isArray(v.abilities)) {
                    rows = v.abilities.map(r => ({
                        abilityId: String(r.abilityId || ''),
                        dim: r.dim,
                        name: r.name,
                        p: r.p == null ? null : Number(r.p),
                        pLabel: r.pLabel,
                        r: r.r == null ? null : Number(r.r),
                        rLabel: r.rLabel,
                        ai: r.ai == null ? null : Number(r.ai),
                        manual: r.weight == null ? (r.manual == null ? 0 : Number(r.manual)) : Number(r.weight),
                        importance: r.importance == null ? calcImportanceFromPR(r.pLabel, r.rLabel) : Number(r.importance),
                        userAdded: r.userAdded === true,
                        importanceLocked: r.importanceLocked === true,
                        active: r.active !== false
                    }));
                    aiSuggestedReady = rows.some(row => Number.isFinite(row.ai));
                    customWeightReady = rows.some(row => (Number(row.manual) || 0) > 0);
                }
                if (titleEl) titleEl.textContent = editorMeta.title;
                if (jobEl) jobEl.textContent = currentJobName;
                if (countEl) countEl.textContent = String(editorMeta.count || rows.length || 0);
            }
        } catch (e) {
            window.UiDialog?.toast?.(`加载岗位模型失败：${e?.message || e}`, { type: 'error' });
        }
    } else {
        const jobName = params.get('jobName');
        const count = params.get('count');
        const version = params.get('version');
        source = defaultSource;
        if (titleEl && jobName && version) titleEl.textContent = `${jobName}岗位模型 (${version})`;
        if (jobEl && jobName) jobEl.textContent = jobName;
        if (countEl && count) countEl.textContent = count;
        if (jobName) currentJobName = jobName;
    }

    const round1 = (n) => Math.round(n * 10) / 10;

    const hash32 = (s) => {
        let h = 2166136261;
        const str = String(s || '');
        for (let i = 0; i < str.length; i += 1) {
            h ^= str.charCodeAt(i);
            h = Math.imul(h, 16777619);
        }
        return h >>> 0;
    };

    const genId = (prefix) => `${prefix}-${Date.now()}-${Math.random().toString(16).slice(2)}`;

    const ensureAbilityId = (r, fallbackKey) => {
        if (!r) return;
        if (String(r.abilityId || '').trim()) return;
        if (r.userAdded === true) {
            r.abilityId = genId('usr');
            return;
        }
        const key = String(fallbackKey || `${r.dim || ''}|${r.name || ''}`).trim();
        r.abilityId = `std-${hash32(key).toString(36)}`;
    };

    const ensureAbilityIds = () => {
        rows.forEach((r, idx) => ensureAbilityId(r, `${idx}|${r.dim || ''}|${r.name || ''}`));
    };

    const setVisible = (el, visible) => {
        if (!el) return;
        el.style.display = visible ? '' : 'none';
    };

    const normalizeVersionInput = (raw) => {
        const v = String(raw || '').trim();
        if (!v) return '';
        if (/^版本[一二三四五六七八九十百千万零]+\+\d{8}$/.test(v)) return v;
        if (/^\d+(\.\d+)?$/.test(v)) return `v${v}`;
        return v;
    };

    const getTodayCompact = () => {
        const d = new Date();
        const yyyy = d.getFullYear();
        const mm = String(d.getMonth() + 1).padStart(2, '0');
        const dd = String(d.getDate()).padStart(2, '0');
        return `${yyyy}${mm}${dd}`;
    };

    const cnToInt = (cn) => {
        const s = String(cn || '').trim();
        const map = { 零: 0, 一: 1, 二: 2, 三: 3, 四: 4, 五: 5, 六: 6, 七: 7, 八: 8, 九: 9 };
        if (!s) return 0;
        if (s === '十') return 10;
        if (s.includes('十')) {
            const [a, b] = s.split('十');
            const ten = a ? (map[a] || 0) : 1;
            const one = b ? (map[b] || 0) : 0;
            return ten * 10 + one;
        }
        return map[s] || 0;
    };

    const intToCn = (n) => {
        const num = Math.max(0, Math.floor(Number(n) || 0));
        const map = ['零', '一', '二', '三', '四', '五', '六', '七', '八', '九'];
        if (num <= 9) return map[num] || '零';
        if (num === 10) return '十';
        if (num < 20) return `十${map[num % 10]}`;
        const ten = Math.floor(num / 10);
        const one = num % 10;
        return `${map[ten]}十${one ? map[one] : ''}`;
    };

    const parseHumanVersion = (raw) => {
        const v = String(raw || '').trim();
        const m = v.match(/^版本([一二三四五六七八九十]+)\+(\d{8})$/);
        if (!m) return null;
        const idx = cnToInt(m[1]);
        if (!idx) return null;
        return { idx, date: m[2] };
    };

    const buildHumanVersion = (idx, date) => `版本${intToCn(idx)}+${String(date || '').trim()}`;

    const getNextHumanVersion = (baseVersion) => {
        const parsed = parseHumanVersion(baseVersion);
        const nextIdx = parsed ? (parsed.idx + 1) : 1;
        return buildHumanVersion(nextIdx, getTodayCompact());
    };

    const loadModelList = () => [];

    const loadRowsMap = () => ({});

    const parseVersionNumber = (v) => {
        const s = String(v || '').trim();
        if (!s) return null;
        const n = Number(s.replace(/^v/i, ''));
        return Number.isFinite(n) ? n : null;
    };

    const sortVersionsDesc = (a, b) => {
        const av = parseVersionNumber(a?.version);
        const bv = parseVersionNumber(b?.version);
        if (av != null && bv != null) return bv - av;
        if (av != null) return -1;
        if (bv != null) return 1;
        return String(b?.version || '').localeCompare(String(a?.version || ''), 'zh-CN');
    };

    const setVersionTriggerLabel = (text) => {
        if (!versionTriggerTextEl) return;
        versionTriggerTextEl.textContent = String(text || '').trim() || '请选择版本';
    };

    const closeVersionDropdown = () => {
        versionDropdownEl?.classList.add('hidden');
    };

    const toggleVersionDropdown = () => {
        if (!versionDropdownEl || !versionSelectEl || versionSelectEl.disabled) return;
        versionDropdownEl.classList.toggle('hidden');
    };

    const renderVersionDropdownFromSelect = () => {
        if (!versionListEl || !versionSelectEl) return;
        const options = Array.from(versionSelectEl.options || []).map(o => ({
            value: String(o.value || ''),
            label: String(o.text || '').trim()
        }));
        versionListEl.innerHTML = '';
        options.forEach(opt => {
            if (!opt.value && opt.label === '暂无版本') return;
            const item = document.createElement('div');
            item.className = 'sm-version-item' + (versionSelectEl.value === opt.value ? ' active' : '');
            item.textContent = opt.label || '未命名版本';
            item.addEventListener('click', (e) => {
                e.stopPropagation();
                if (!opt.value) return;
                versionSelectEl.value = opt.value;
                setVersionTriggerLabel(opt.label);
                closeVersionDropdown();
                versionSelectEl.dispatchEvent(new Event('change'));
            });
            versionListEl.appendChild(item);
        });
        const selected = options.find(o => o.value === String(versionSelectEl.value || ''));
        setVersionTriggerLabel(selected?.label || (options[0]?.label || '请选择版本'));
    };

    const setVersionOptions = (jobModelName, currentId) => {
        if (!versionSelectEl) return;
        const vid = String(currentId || editorMeta?.modelId || '').trim();
        const label = String(editorMeta?.version || params.get('version') || '').trim() || '当前版本';
        versionSelectEl.innerHTML = vid ? `<option value="${vid}">${label}</option>` : `<option value="">${label}</option>`;
        versionSelectEl.disabled = true;
        renderVersionDropdownFromSelect();
    };

    const switchToVersion = (modelId) => {
        return;
    };

    const normalizeKey = (s) => String(s || '').trim().toLowerCase();

    const existsInRows = (dim, name) => {
        const d = normalizeKey(dim);
        const n = normalizeKey(name);
        if (!d || !n) return false;
        return rows.some(r => normalizeKey(r.dim) === d && normalizeKey(r.name) === n);
    };

    const setAddMsg = (text, danger) => {
        if (!addMsgEl) return;
        addMsgEl.textContent = text || '';
        addMsgEl.classList.toggle('danger', Boolean(danger));
    };

    const hideDeletedSuggest = () => {
        if (!deletedSuggestEl) return;
        deletedSuggestEl.classList.add('hidden');
        deletedSuggestEl.innerHTML = '';
        deletedSuggestRowIndex = -1;
        deletedSuggestAnchorEl = null;
    };

    const positionDeletedSuggest = () => {
        if (!deletedSuggestEl || deletedSuggestEl.classList.contains('hidden')) return;
        const anchorEl = deletedSuggestAnchorEl;
        if (!anchorEl || !(anchorEl instanceof HTMLElement) || !document.body.contains(anchorEl)) {
            hideDeletedSuggest();
            return;
        }
        const rect = anchorEl.getBoundingClientRect();
        const width = Math.max(260, Math.min(420, Math.round(rect.width)));
        deletedSuggestEl.style.width = `${width}px`;

        const left = Math.max(10, Math.min(window.innerWidth - width - 10, Math.round(rect.left)));
        deletedSuggestEl.style.left = `${left}px`;

        const desiredHeight = Math.min(260, deletedSuggestEl.scrollHeight || 260);
        const belowTop = Math.round(rect.bottom + 6);
        const aboveTop = Math.round(rect.top - 6 - desiredHeight);
        const canPlaceBelow = belowTop + desiredHeight + 10 <= window.innerHeight;
        deletedSuggestEl.style.top = `${canPlaceBelow ? belowTop : Math.max(10, aboveTop)}px`;
    };

    const ensureDeletedSuggestEl = () => {
        if (deletedSuggestEl) return deletedSuggestEl;
        const el = document.createElement('div');
        el.className = 'sm-deleted-suggest hidden';
        document.body.appendChild(el);
        deletedSuggestEl = el;
        document.addEventListener('click', (e) => {
            if (!deletedSuggestEl || deletedSuggestEl.classList.contains('hidden')) return;
            const target = e.target;
            if (!(target instanceof Node)) return;
            if (deletedSuggestEl.contains(target)) return;
            hideDeletedSuggest();
        });
        window.addEventListener('scroll', positionDeletedSuggest, true);
        window.addEventListener('resize', positionDeletedSuggest);
        return el;
    };

    const showDeletedSuggest = (anchorEl, rowIndex, matches, queryDim, queryName) => {
        const el = ensureDeletedSuggestEl();
        const d = normalizeKey(queryDim);
        const n = normalizeKey(queryName);
        const shouldShow = (Boolean(d) || Boolean(n)) && Boolean(matches.length);
        if (!anchorEl || !shouldShow) {
            hideDeletedSuggest();
            return;
        }
        deletedSuggestRowIndex = rowIndex;
        deletedSuggestAnchorEl = anchorEl;
        el.innerHTML = '';

        matches.slice(0, 6).forEach((m) => {
            const item = document.createElement('div');
            item.className = 'sm-deleted-suggest-item';
            const n = document.createElement('div');
            n.className = 'n';
            n.textContent = `${m.dim} / ${m.name}`;
            const t = document.createElement('div');
            t.className = 't';
            t.textContent = '恢复';
            item.appendChild(n);
            item.appendChild(t);
            item.addEventListener('pointerdown', (e) => {
                e.preventDefault();
                e.stopPropagation();
                const idx = deletedAbilities.findIndex(d => d.__id === m.__id);
                if (idx >= 0) {
                    const restored = deletedAbilities.splice(idx, 1)[0];
                    if (restored && deletedSuggestRowIndex >= 0 && rows[deletedSuggestRowIndex]) {
                        const dup = rows.some((row, i) => {
                            if (i === deletedSuggestRowIndex) return false;
                            return normalizeKey(row?.dim) === normalizeKey(restored.dim) && normalizeKey(row?.name) === normalizeKey(restored.name);
                        });
                        if (dup) {
                            window.UiDialog?.toast?.('该能力点已存在，无法恢复', { type: 'warning' });
                        } else {
                            rows[deletedSuggestRowIndex] = {
                                ...restored,
                                __id: undefined,
                                __deletedAt: undefined
                            };
                        }
                    }
                }
                hideDeletedSuggest();
                refreshHeaderMeta();
                render();
            });
            el.appendChild(item);
        });
        el.classList.remove('hidden');
        positionDeletedSuggest();
    };

    let dimSuggestEl = null;
    let dimSuggestRowIndex = -1;
    let dimSuggestAnchorEl = null;
    let dimSuggestSearchEl = null;
    let dimSuggestListEl = null;

    const hideDimSuggest = () => {
        if (!dimSuggestEl) return;
        dimSuggestEl.classList.add('hidden');
        dimSuggestEl.innerHTML = '';
        dimSuggestRowIndex = -1;
        dimSuggestAnchorEl = null;
        dimSuggestSearchEl = null;
        dimSuggestListEl = null;
    };

    const positionDimSuggest = () => {
        if (!dimSuggestEl || dimSuggestEl.classList.contains('hidden')) return;
        const anchorEl = dimSuggestAnchorEl;
        if (!anchorEl || !(anchorEl instanceof HTMLElement) || !document.body.contains(anchorEl)) {
            hideDimSuggest();
            return;
        }
        const rect = anchorEl.getBoundingClientRect();
        const width = Math.max(260, Math.min(420, Math.round(rect.width)));
        dimSuggestEl.style.width = `${width}px`;

        const left = Math.max(10, Math.min(window.innerWidth - width - 10, Math.round(rect.left)));
        dimSuggestEl.style.left = `${left}px`;

        const desiredHeight = Math.min(300, dimSuggestEl.scrollHeight || 300);
        const belowTop = Math.round(rect.bottom + 6);
        const aboveTop = Math.round(rect.top - 6 - desiredHeight);
        const canPlaceBelow = belowTop + desiredHeight + 10 <= window.innerHeight;
        dimSuggestEl.style.top = `${canPlaceBelow ? belowTop : Math.max(10, aboveTop)}px`;
    };

    const ensureDimSuggestEl = () => {
        if (dimSuggestEl) return dimSuggestEl;
        const el = document.createElement('div');
        el.className = 'sm-dim-suggest hidden';
        document.body.appendChild(el);
        dimSuggestEl = el;
        document.addEventListener('click', (e) => {
            if (!dimSuggestEl || dimSuggestEl.classList.contains('hidden')) return;
            const target = e.target;
            if (!(target instanceof Node)) return;
            if (dimSuggestEl.contains(target)) return;
            if (dimSuggestAnchorEl && dimSuggestAnchorEl.contains(target)) return;
            hideDimSuggest();
        });
        window.addEventListener('scroll', positionDimSuggest, true);
        window.addEventListener('resize', positionDimSuggest);
        return el;
    };

    const renderDimSuggestList = () => {
        if (!dimSuggestListEl || !dimSuggestSearchEl) return;
        const queryRaw = String(dimSuggestSearchEl.value || '').trim();
        const query = queryRaw.toLowerCase();
        const opts = collectDimOptions();
        const filtered = query
            ? opts.filter(x => String(x).toLowerCase().includes(query)).slice(0, 30)
            : opts.slice(0, 30);
        const exact = query ? opts.some(x => String(x).toLowerCase() === query) : false;
        const canCreate = Boolean(queryRaw) && !exact;
        const items = [];
        if (canCreate) items.push({ kind: 'create', value: queryRaw });
        filtered.forEach(v => items.push({ kind: 'pick', value: v }));

        if (!items.length) {
            dimSuggestListEl.innerHTML = '<div class="cascading-empty">无匹配选项</div>';
            return;
        }

        const current = String(dimSuggestAnchorEl?.value || '').trim();
        dimSuggestListEl.innerHTML = items.map(it => {
            const isCreate = it.kind === 'create';
            const label = isCreate ? `创建“${it.value}”` : it.value;
            const active = !isCreate && String(it.value) === current ? 'active' : '';
            const v = String(it.value).replace(/"/g, '&quot;');
            return `
                <div class="sm-dim-suggest-item ${active}" data-sm-dim-suggest-create="${isCreate ? '1' : '0'}" data-sm-dim-suggest-value="${v}">
                    <div class="n">${label}</div>
                    <div class="t">${isCreate ? '创建' : '选择'}</div>
                </div>
            `;
        }).join('');

        Array.from(dimSuggestListEl.querySelectorAll('[data-sm-dim-suggest-value]')).forEach(el => {
            el.addEventListener('pointerdown', (e) => {
                e.preventDefault();
                e.stopPropagation();
                const isCreate = el.getAttribute('data-sm-dim-suggest-create') === '1';
                const v = String(el.getAttribute('data-sm-dim-suggest-value') || '').trim();
                if (!v) return;
                if (dimSuggestAnchorEl) dimSuggestAnchorEl.value = v;
                if (isCreate) addDimCustomPool.add(v);
                if (dimSuggestRowIndex >= 0 && rows[dimSuggestRowIndex]) {
                    rows[dimSuggestRowIndex].dim = v;
                }
                hideDimSuggest();
                render();
            });
        });
    };

    const showDimSuggest = (anchorEl, rowIndex) => {
        if (!allowAbilityEdit) return;
        const el = ensureDimSuggestEl();
        if (!anchorEl) {
            hideDimSuggest();
            return;
        }
        hideDeletedSuggest();
        dimSuggestAnchorEl = anchorEl;
        dimSuggestRowIndex = rowIndex;
        el.innerHTML = `
            <div class="sm-dim-suggest-search">
                <input type="text" class="form-input" placeholder="查找或创建选项" value="">
            </div>
            <div class="sm-dim-suggest-list"></div>
        `;
        dimSuggestSearchEl = el.querySelector('input');
        dimSuggestListEl = el.querySelector('.sm-dim-suggest-list');
        if (dimSuggestSearchEl) dimSuggestSearchEl.value = String(anchorEl.value || '');
        if (dimSuggestSearchEl) {
            dimSuggestSearchEl.addEventListener('input', () => {
                if (dimSuggestAnchorEl) dimSuggestAnchorEl.value = String(dimSuggestSearchEl.value || '');
                renderDimSuggestList();
            });
            dimSuggestSearchEl.addEventListener('keydown', (e) => {
                if (e.key === 'Escape') {
                    e.preventDefault();
                    hideDimSuggest();
                    return;
                }
                if (e.key === 'Enter') {
                    e.preventDefault();
                    const first = dimSuggestListEl?.querySelector?.('[data-sm-dim-suggest-value]');
                    if (first instanceof HTMLElement) first.dispatchEvent(new PointerEvent('pointerdown', { bubbles: true }));
                }
            });
        }
        renderDimSuggestList();
        el.classList.remove('hidden');
        positionDimSuggest();
    };

    const getDeletedMatches = (dim, name) => {
        const d = normalizeKey(dim);
        const n = normalizeKey(name);
        if (!deletedAbilities.length) return [];
        if (!d && !n) return deletedAbilities.slice().sort((a, b) => (Number(b.__deletedAt) || 0) - (Number(a.__deletedAt) || 0));
        return deletedAbilities
            .filter(x => {
                const xd = normalizeKey(x.dim);
                const xn = normalizeKey(x.name);
                const dimOk = d ? (xd.includes(d) || d.includes(xd)) : true;
                const nameOk = n ? (xn.includes(n) || n.includes(xn)) : true;
                return dimOk && nameOk;
            })
            .sort((a, b) => (Number(b.__deletedAt) || 0) - (Number(a.__deletedAt) || 0));
    };

    const renderAddModalImportance = () => {
        if (!addImportanceWrapEl) return;
        addImportanceWrapEl.innerHTML = '';
        const stars = createStarsCell(addModalImportance, true, (v) => {
            addModalImportance = v;
        });
        addImportanceWrapEl.appendChild(stars);
    };

    const closeAddModal = () => {
        if (!addModalEl) return;
        addModalEl.classList.add('hidden');
        if (addDimDropdownEl) addDimDropdownEl.classList.add('hidden');
    };

    const closeRestoreModal = () => {
        if (!restoreModalEl) return;
        restoreModalEl.classList.add('hidden');
    };

    const setBatchImportMsg = (text, danger) => {
        if (!batchImportMsgEl) return;
        batchImportMsgEl.textContent = String(text || '');
        batchImportMsgEl.classList.toggle('danger', Boolean(danger));
    };

    const closeBatchImportModal = () => {
        if (!batchImportModalEl) return;
        batchImportModalEl.classList.add('hidden');
        if (batchImportFileEl) batchImportFileEl.value = '';
        setBatchImportMsg('', false);
    };

    const openBatchImportModal = () => {
        if (source !== 'custom') return;
        if (!allowAbilityEdit) return;
        if (!batchImportModalEl) return;
        if (batchImportFileEl) batchImportFileEl.value = '';
        setBatchImportMsg('', false);
        batchImportModalEl.classList.remove('hidden');
    };

    const downloadBatchImportTemplate = () => {
        const XLSX = window.XLSX;
        if (!XLSX) {
            window.UiDialog?.toast?.('Excel 组件未加载，请刷新重试', { type: 'warning' });
            return;
        }
        const rows = [
            ['所属维度', '能力点名称', '要求程度'],
            ['综合素质', '沟通协调能力', '掌握'],
            ['技术技能', '专业知识与技能', '熟悉']
        ];
        const ws = XLSX.utils.aoa_to_sheet(rows);
        const wb = XLSX.utils.book_new();
        XLSX.utils.book_append_sheet(wb, ws, '模板');
        const out = XLSX.write(wb, { bookType: 'xlsx', type: 'array' });
        const blob = new Blob([out], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' });
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = '岗位模型能力点导入模板.xlsx';
        document.body.appendChild(a);
        a.click();
        a.remove();
        setTimeout(() => URL.revokeObjectURL(url), 600);
    };

    const parseCsvLine = (line) => {
        const out = [];
        let cur = '';
        let inQuote = false;
        for (let i = 0; i < line.length; i += 1) {
            const ch = line[i];
            if (ch === '"') {
                const next = line[i + 1];
                if (inQuote && next === '"') {
                    cur += '"';
                    i += 1;
                } else {
                    inQuote = !inQuote;
                }
                continue;
            }
            if (!inQuote && ch === ',') {
                out.push(cur);
                cur = '';
                continue;
            }
            cur += ch;
        }
        out.push(cur);
        return out.map(s => String(s || '').trim());
    };

    const importAbilitiesFromCsvText = (text) => {
        const raw = String(text || '').replace(/\r\n/g, '\n').replace(/\r/g, '\n');
        const lines = raw.split('\n').map(s => String(s || '').trim()).filter(Boolean);
        if (!lines.length) return { ok: false, msg: '文件内容为空' };
        const head = parseCsvLine(lines[0]);
        const idxDim = head.findIndex(h => h === '所属维度' || h.toLowerCase() === 'dim');
        const idxName = head.findIndex(h => h === '能力点名称' || h.toLowerCase() === 'name');
        const idxDegree = head.findIndex(h => h === '要求程度' || h.toLowerCase() === 'degree' || h.toLowerCase() === 'importance');
        if (idxDim === -1 || idxName === -1 || idxDegree === -1) return { ok: false, msg: '表头不正确，请使用下载模板' };

        const degreeMap = { '了解': 1, '掌握': 2, '熟悉': 3, '精通': 4, '专家': 5 };
        const added = [];
        let skipped = 0;
        let invalid = 0;
        lines.slice(1).forEach((line) => {
            const cols = parseCsvLine(line);
            const dim = String(cols[idxDim] || '').trim();
            const name = String(cols[idxName] || '').trim();
            const degreeRaw = String(cols[idxDegree] || '').trim();
            if (!dim || !name) {
                invalid += 1;
                return;
            }
            if (existsInRows(dim, name)) {
                skipped += 1;
                return;
            }
            const asNum = Number(degreeRaw);
            const v = Number.isFinite(asNum) ? Math.trunc(asNum) : (degreeMap[degreeRaw] || 0);
            if (!v || v < 1 || v > 5) {
                invalid += 1;
                return;
            }
            added.push({
                abilityId: genId('cus'),
                dim,
                name,
                p: 0.55,
                pLabel: '核心',
                r: 0.64,
                rLabel: '精通',
                importance: v,
                ai: null,
                manual: 0,
                userAdded: false,
                active: true
            });
        });

        if (!added.length) {
            if (invalid > 0) return { ok: false, msg: '未导入成功：存在空行或要求程度非法' };
            if (skipped > 0) return { ok: false, msg: '未导入：所有能力点均已存在' };
            return { ok: false, msg: '未导入：无有效数据' };
        }

        rows.push(...added);
        syncWeightsFromImportance();
        refreshHeaderMeta();
        render();
        return { ok: true, msg: `已导入 ${added.length} 条，重复跳过 ${skipped} 条，非法行 ${invalid} 条` };
    };

    const importAbilitiesFromExcelFile = async (file) => {
        const XLSX = window.XLSX;
        if (!XLSX) return { ok: false, msg: 'Excel 组件未加载，请刷新重试' };
        const buf = await file.arrayBuffer();
        const wb = XLSX.read(buf, { type: 'array' });
        const sheetName = wb.SheetNames?.[0];
        if (!sheetName) return { ok: false, msg: '未读取到工作表' };
        const ws = wb.Sheets[sheetName];
        const aoa = XLSX.utils.sheet_to_json(ws, { header: 1, raw: false, defval: '' });
        const rowsAoa = Array.isArray(aoa) ? aoa : [];
        if (!rowsAoa.length) return { ok: false, msg: '文件内容为空' };
        const head = rowsAoa[0].map(h => String(h || '').trim());
        const idxDim = head.findIndex(h => h === '所属维度' || h.toLowerCase() === 'dim');
        const idxName = head.findIndex(h => h === '能力点名称' || h.toLowerCase() === 'name');
        const idxDegree = head.findIndex(h => h === '要求程度' || h.toLowerCase() === 'degree' || h.toLowerCase() === 'importance');
        if (idxDim === -1 || idxName === -1 || idxDegree === -1) return { ok: false, msg: '表头不正确，请使用下载模板' };

        const degreeMap = { '了解': 1, '掌握': 2, '熟悉': 3, '精通': 4, '专家': 5 };
        const added = [];
        let skipped = 0;
        let invalid = 0;
        rowsAoa.slice(1).forEach((r) => {
            const cols = Array.isArray(r) ? r : [];
            const dim = String(cols[idxDim] || '').trim();
            const name = String(cols[idxName] || '').trim();
            const degreeRaw = String(cols[idxDegree] || '').trim();
            if (!dim || !name) {
                invalid += 1;
                return;
            }
            if (existsInRows(dim, name)) {
                skipped += 1;
                return;
            }
            const asNum = Number(degreeRaw);
            const v = Number.isFinite(asNum) ? Math.trunc(asNum) : (degreeMap[degreeRaw] || 0);
            if (!v || v < 1 || v > 5) {
                invalid += 1;
                return;
            }
            added.push({
                abilityId: genId('cus'),
                dim,
                name,
                p: 0.55,
                pLabel: '核心',
                r: 0.64,
                rLabel: '精通',
                importance: v,
                ai: null,
                manual: 0,
                userAdded: false,
                active: true
            });
        });

        if (!added.length) {
            if (invalid > 0) return { ok: false, msg: '未导入成功：存在空行或要求程度非法' };
            if (skipped > 0) return { ok: false, msg: '未导入：所有能力点均已存在' };
            return { ok: false, msg: '未导入：无有效数据' };
        }

        rows.push(...added);
        syncWeightsFromImportance();
        refreshHeaderMeta();
        render();
        return { ok: true, msg: `已导入 ${added.length} 条，重复跳过 ${skipped} 条，非法行 ${invalid} 条` };
    };

    let restoreQuery = '';
    let restorePick = new Set();

    const getRestoreFilteredList = () => {
        const q = String(restoreQuery || '').trim().toLowerCase();
        return (Array.isArray(deletedAbilities) ? deletedAbilities : [])
            .slice()
            .sort((a, b) => (Number(b?.__deletedAt) || 0) - (Number(a?.__deletedAt) || 0))
            .filter(it => {
                if (!q) return true;
                const dim = String(it?.dim || '').toLowerCase();
                const name = String(it?.name || '').toLowerCase();
                return dim.includes(q) || name.includes(q);
            });
    };

    const syncRestoreControls = () => {
        if (restoreAbilityBtn) restoreAbilityBtn.disabled = !deletedAbilities.length || !allowAbilityEdit;
        if (restoreBatchBtn) restoreBatchBtn.disabled = restorePick.size === 0;
        if (restoreAllEl) {
            const list = getRestoreFilteredList();
            restoreAllEl.checked = Boolean(list.length) && list.every(x => restorePick.has(String(x?.__id || '')));
        }
    };

    const renderRestoreList = () => {
        if (!restoreTbodyEl || !restoreEmptyEl || !restoreTableWrapEl) return;
        const list = getRestoreFilteredList();
        restoreEmptyEl.classList.toggle('hidden', list.length > 0);
        restoreTableWrapEl.classList.toggle('hidden', list.length === 0);
        if (!list.length) {
            restoreTbodyEl.innerHTML = '';
            syncRestoreControls();
            return;
        }
        restoreTbodyEl.innerHTML = list.map(item => `
            <tr>
                <td><input type="checkbox" data-sm-restore-pick="1" value="${String(item?.__id || '')}" ${restorePick.has(String(item?.__id || '')) ? 'checked' : ''}></td>
                <td>${String(item?.dim || '')}</td>
                <td>${String(item?.name || '')}</td>
                <td>
                    <button class="btn btn-sm btn-primary" type="button" data-sm-restore="1" data-id="${String(item?.__id || '')}">恢复</button>
                </td>
            </tr>
        `).join('');
        syncRestoreControls();
    };

    const restoreOne = (id, silent = false) => {
        const key = String(id || '');
        if (!key) return;
        const idx = deletedAbilities.findIndex(x => String(x?.__id || '') === key);
        if (idx === -1) return;
        const item = deletedAbilities.splice(idx, 1)[0];
        const dim = String(item?.dim || '').trim();
        const name = String(item?.name || '').trim();
        if (!dim || !name) {
            renderRestoreList();
            return;
        }
        if (existsInRows(dim, name)) {
            if (!silent) window.UiDialog?.toast?.('该能力点已存在，无法恢复', { type: 'warning' });
            renderRestoreList();
            return;
        }
        const restored = { ...item };
        delete restored.__id;
        delete restored.__deletedAt;
        restored.active = true;
        rows.push(restored);
        refreshHeaderMeta();
        if (!silent) render();
        renderRestoreList();
        if (!silent) window.UiDialog?.toast?.('已恢复', { type: 'success' });
    };

    const restoreBatch = () => {
        const ids = Array.from(restorePick);
        if (!ids.length) return;
        restorePick = new Set();
        ids.forEach(id => restoreOne(id, true));
        refreshHeaderMeta();
        render();
        renderRestoreList();
        window.UiDialog?.toast?.('已批量恢复', { type: 'success' });
    };

    const openRestoreModal = () => {
        if (!allowAbilityEdit) return;
        if (!restoreModalEl) return;
        restoreQuery = '';
        if (restoreSearchEl) restoreSearchEl.value = '';
        restorePick = new Set();
        if (restoreAllEl) restoreAllEl.checked = false;
        renderRestoreList();
        restoreModalEl.classList.remove('hidden');
    };

    const validateAddModal = () => {
        const dim = String(addDimInputEl?.value || '').trim();
        const name = String(addNameInputEl?.value || '').trim();
        const canConfirmBase = Boolean(dim && name);
        if (addConfirmBtn) addConfirmBtn.disabled = !canConfirmBase;

        if (!canConfirmBase) {
            setAddMsg('', false);
            return;
        }

        if (existsInRows(dim, name)) {
            setAddMsg('已存在相同的能力点，无法重复添加', true);
            if (addConfirmBtn) addConfirmBtn.disabled = true;
            return;
        }

        setAddMsg('', false);
    };

    const openAddModal = () => {
        if (!allowAbilityEdit) return;
        if (!addModalEl) return;
        if (addDimInputEl) addDimInputEl.value = lastAddDim || '';
        if (addDimSearchEl) addDimSearchEl.value = '';
        if (addDimDropdownEl) addDimDropdownEl.classList.add('hidden');
        if (addNameInputEl) addNameInputEl.value = '';
        addModalImportance = 0;
        renderAddModalImportance();
        setAddMsg('', false);
        if (addConfirmBtn) addConfirmBtn.disabled = true;
        addModalEl.classList.remove('hidden');
        addDimInputEl?.focus?.();
        validateAddModal();
    };

    const confirmAddAbility = () => {
        const dim = String(addDimInputEl?.value || '').trim();
        const name = String(addNameInputEl?.value || '').trim();
        if (!dim || !name) return;
        if (existsInRows(dim, name)) return;

        rows.push({
            abilityId: genId(source === 'standard' ? 'usr' : 'cus'),
            dim,
            name,
            p: 0.55,
            pLabel: '核心',
            r: 0.64,
            rLabel: '精通',
            importance: addModalImportance,
            ai: null,
            manual: 0,
            userAdded: source === 'standard',
            active: true
        });

        refreshHeaderMeta();
        render();
        lastAddDim = dim;
        addDimCustomPool.add(dim);
        closeAddModal();
    };

    const collectDimOptions = () => {
        const set = new Set();
        rows.forEach(r => {
            const d = String(r?.dim || '').trim();
            if (d) set.add(d);
        });
        addDimCustomPool.forEach(d => {
            const v = String(d || '').trim();
            if (v) set.add(v);
        });
        const list = Array.from(set);
        list.sort((a, b) => String(a).localeCompare(String(b), 'zh-CN'));
        return list;
    };

    const hideAddDimDropdown = () => {
        if (addDimDropdownEl) addDimDropdownEl.classList.add('hidden');
    };

    const renderAddDimDropdown = () => {
        if (!addDimListEl || !addDimSearchEl) return;
        const queryRaw = String(addDimSearchEl.value || '').trim();
        const query = queryRaw.toLowerCase();
        const opts = collectDimOptions();
        const filtered = query
            ? opts.filter(x => String(x).toLowerCase().includes(query)).slice(0, 30)
            : opts.slice(0, 30);

        const exact = query ? opts.some(x => String(x).toLowerCase() === query) : false;
        const canCreate = Boolean(queryRaw) && !exact;

        const items = [];
        if (canCreate) items.push({ kind: 'create', value: queryRaw });
        filtered.forEach(v => items.push({ kind: 'pick', value: v }));

        if (!items.length) {
            addDimListEl.innerHTML = '<div class="cascading-empty">无匹配选项</div>';
            return;
        }

        const current = String(addDimInputEl?.value || '').trim();
        addDimListEl.innerHTML = items.map(it => {
            const isCreate = it.kind === 'create';
            const label = isCreate ? `创建“${it.value}”` : it.value;
            const active = !isCreate && String(it.value) === current ? 'active' : '';
            const v = String(it.value).replace(/"/g, '&quot;');
            return `<div class="cascading-item ${active}" data-sm-dim-create="${isCreate ? '1' : '0'}" data-sm-dim-value="${v}">${label}</div>`;
        }).join('');

        Array.from(addDimListEl.querySelectorAll('[data-sm-dim-value]')).forEach(el => {
            el.addEventListener('click', (e) => {
                e.preventDefault();
                e.stopPropagation();
                const isCreate = el.getAttribute('data-sm-dim-create') === '1';
                const v = String(el.getAttribute('data-sm-dim-value') || '').trim();
                if (!v) return;
                if (addDimInputEl) addDimInputEl.value = v;
                if (isCreate) addDimCustomPool.add(v);
                hideAddDimDropdown();
                validateAddModal();
                addNameInputEl?.focus?.();
            });
        });
    };

    const openAddDimDropdown = () => {
        if (!addDimDropdownEl) return;
        addDimDropdownEl.classList.remove('hidden');
        renderAddDimDropdown();
        setTimeout(() => addDimSearchEl?.focus?.(), 0);
    };

    const parseVersion = (v) => {
        if (!v) return null;
        const s = String(v).trim().replace(/^v/i, '');
        const num = Number(s);
        return Number.isFinite(num) ? num : null;
    };

    const formatVersion = (n) => {
        return `v${Number(n).toFixed(1)}`;
    };

    const getNextVersionForJob = (jobModelName, fallbackVersion) => {
        const fv = parseVersion(fallbackVersion);
        const base = fv != null ? fv : 1.0;
        return formatVersion(base + 0.1);
    };

    const calcTotal = () => {
        return round1(rows.reduce((sum, r) => sum + (r.active ? (Number(r.manual) || 0) : 0), 0));
    };

    const buildTableHead = () => {
        if (!tableHeadEl) return;
        const isCustom = source === 'custom';
        const tr = document.createElement('tr');
        const thDim = document.createElement('th');
        thDim.style.width = '120px';
        thDim.textContent = '所属维度';
        const thName = document.createElement('th');
        thName.textContent = '能力点名称';
        tr.appendChild(thDim);
        tr.appendChild(thName);

        const thImp = document.createElement('th');
        thImp.style.width = '180px';
        thImp.textContent = '要求程度';
        tr.appendChild(thImp);
        const thWeight = document.createElement('th');
        thWeight.style.width = isCustom ? '120px' : '260px';
        thWeight.textContent = '权重';
        tr.appendChild(thWeight);

        const thAction = document.createElement('th');
        thAction.style.width = '80px';
        thAction.textContent = '操作';
        tr.appendChild(thAction);

        tableHeadEl.innerHTML = '';
        tableHeadEl.appendChild(tr);
    };

    const refreshHeaderMeta = () => {
        const isCustom = source === 'custom';
        const isStandard = source === 'standard';
        const jobName = isCustom
            ? String(jobInputEl?.value || currentJobName || '').trim()
            : (currentJobName || (jobEl ? String(jobEl.textContent || '').trim() : ''));
        currentJobName = jobName;
        if (jobEl) jobEl.textContent = isCustom ? '' : (jobName || '');
        if (countEl) countEl.textContent = String(rows.length);
        if (titleEl) {
            if (isStandard && modeFromParams === 'new' && !jobName) {
                titleEl.textContent = '';
                titleEl.style.display = 'none';
            } else {
                titleEl.style.display = '';
                const base = jobName ? `${jobName}岗位模型` : '岗位模型';
                titleEl.textContent = `${base}`;
            }
        }
    };

    let customNormalizeHintEl = null;
    const ensureCustomNormalizeHintEl = () => {
        if (customNormalizeHintEl && document.body.contains(customNormalizeHintEl)) return customNormalizeHintEl;
        if (!tableToolbarEl) return null;
        const el = document.createElement('div');
        el.className = 'sm-toolbar-hint';
        tableToolbarEl.insertAdjacentElement('afterend', el);
        customNormalizeHintEl = el;
        return el;
    };

    const applyModeUI = () => {
        const isStandard = source === 'standard';
        const isCustom = source === 'custom';
        if (isStandard) {
            if (modeFromParams === 'new') {
                allowAbilityEdit = synced && !syncing;
                allowWeightEdit = synced && !syncing;
            } else {
                allowAbilityEdit = !syncing;
                allowWeightEdit = !syncing;
            }
        } else if (isCustom) {
            allowAbilityEdit = true;
            allowWeightEdit = true;
        } else {
            allowAbilityEdit = false;
            allowWeightEdit = false;
        }

        setVisible(jobSelectEl, isStandard);
        setVisible(jobInputEl, isCustom);
        setVisible(restoreAbilityBtn, allowAbilityEdit);
        setVisible(batchImportBtn, isCustom && allowAbilityEdit);
        setVisible(addAbilityBtn, allowAbilityEdit);
        if (restoreAbilityBtn) restoreAbilityBtn.disabled = false;
        if (addAbilityBtn) {
            if (isCustom || (isStandard && modeFromParams === 'new')) {
                addAbilityBtn.classList.remove('btn-outline');
                addAbilityBtn.classList.add('btn-primary');
            } else {
                addAbilityBtn.classList.remove('btn-primary');
                addAbilityBtn.classList.add('btn-outline');
            }
        }
        const showStandardTools = !isCustom && (!isStandard || modeFromParams !== 'new' || synced);
        const showCustomTools = isCustom;
        setVisible(tableToolbarEl, showStandardTools || showCustomTools);
        setVisible(aiAssignBtn, showStandardTools);
        setVisible(rowFilterEl, isStandard);
        setVisible(rowStatsEl, isStandard);
        if (aiAssignBtn) {
            if (isStandard && modeFromParams === 'new') {
                aiAssignBtn.classList.remove('btn-outline');
                aiAssignBtn.classList.add('btn-primary');
            } else {
                aiAssignBtn.classList.remove('btn-primary');
                aiAssignBtn.classList.add('btn-outline');
            }
        }
        setVisible(customNormalizeBtn, isCustom);
        if (customNormalizeBtn) {
            customNormalizeBtn.classList.remove('btn-outline');
            customNormalizeBtn.classList.add('btn-primary');
            customNormalizeBtn.title = '按比例调整所有能力点权重，使总和为100%，不改变相对比例';
        }
        const hint = ensureCustomNormalizeHintEl();
        if (hint) {
            hint.textContent = '';
            setVisible(hint, false);
        }
        if (normalizeBtn) normalizeBtn.disabled = !allowWeightEdit;
        if (saveBtn) saveBtn.disabled = syncing;
        if (saveAsBtn) saveAsBtn.disabled = syncing;
        setVisible(saveAsBtn, modeFromParams === 'edit');
        if (aiAssignBtn) aiAssignBtn.disabled = syncing || !rows.length;
        if (customNormalizeBtn) customNormalizeBtn.disabled = !rows.length;

        if (jobEl) setVisible(jobEl, !isStandard && !isCustom);

        if (isStandard) {
            if (jobSelectEl) jobSelectEl.disabled = modeFromParams === 'new';
        }
        buildTableHead();
    };

    const standardJobRowsById = {
        'job-001': cloneRows(standardRowsTemplate),
        'job-002': cloneRows(standardRowsTemplate),
        'job-003': cloneRows(standardRowsTemplate)
    };

    const setStandardJobBySelect = () => {
        if (!jobSelectEl) return;
        const jobId = jobSelectEl.value;
        const jobName = jobSelectEl.options[jobSelectEl.selectedIndex]?.text || '';
        if (!jobId) {
            rows = [];
            currentJobName = '';
            pendingStandardJobId = '';
            refreshHeaderMeta();
            render();
            return;
        }
        currentJobName = jobName;
        pendingStandardJobId = jobId;
        if (source !== 'standard' || modeFromParams !== 'new' || synced) {
            rows = (standardJobRowsById[jobId] ? cloneRows(standardJobRowsById[jobId]) : cloneRows(standardRowsTemplate));
        } else {
            rows = [];
        }
        refreshHeaderMeta();
        render();
    };

    const setCustomJobByInput = () => {
        if (!jobInputEl) return;
        currentJobName = String(jobInputEl.value || '').trim();
        refreshHeaderMeta();
    };

    const updateFooter = () => {
        const total = calcTotal();
        if (totalEl) totalEl.textContent = `${total}%`;
        if (!msgEl) return;
        msgEl.classList.remove('text-danger', 'text-success');
        if (Math.abs(total - 100) < 0.1) {
            msgEl.textContent = '总分正常';
            msgEl.classList.add('text-success');
        } else {
            msgEl.textContent = '总分不为100%';
            msgEl.classList.add('text-danger');
        }
    };

    const createPrCell = (num, label) => {
        const wrap = document.createElement('div');
        wrap.className = 'sm-pr-tag';
        const n = document.createElement('span');
        n.className = 'sm-pr-num';
        n.textContent = num.toFixed(2);
        const l = document.createElement('span');
        l.className = 'sm-pr-label';
        l.textContent = label;
        wrap.appendChild(n);
        wrap.appendChild(l);
        return wrap;
    };

    const calcWeightsByImportance = () => {
        const eligible = rows
            .map((r, idx) => ({ r, idx }))
            .filter(x => x.r && x.r.active !== false)
            .filter(x => String(x.r.dim || '').trim() && String(x.r.name || '').trim());

        if (!eligible.length) return new Map();

        const stars = eligible.map(({ r }) => clampInt(r.importance == null ? 0 : r.importance, 0, 5));
        const totalStars = stars.reduce((sum, s) => sum + s, 0);
        if (totalStars <= 0) return new Map();

        const allocateByLargestRemainder = (weights, totalUnits) => {
            const items = weights.map((exact, idx) => {
                const floored = Math.floor(exact);
                const rem = exact - floored;
                return { idx, floored, rem };
            });
            let used = items.reduce((sum, it) => sum + it.floored, 0);
            let left = totalUnits - used;
            if (left < 0) left = 0;
            if (left > 0) {
                items
                    .slice()
                    .sort((a, b) => {
                        if (b.rem !== a.rem) return b.rem - a.rem;
                        return a.idx - b.idx;
                    })
                    .slice(0, left)
                    .forEach(it => {
                        items[it.idx].floored += 1;
                    });
            }
            return items.map(it => it.floored);
        };

        const scale = 10;
        const totalUnits = 100 * scale;
        const exactUnits = stars.map(s => (s * totalUnits) / totalStars);
        const units = allocateByLargestRemainder(exactUnits, totalUnits);
        const weights = units.map(u => u / scale);

        const map = new Map();
        eligible.forEach(({ idx }, i) => {
            map.set(idx, weights[i]);
        });
        return map;
    };

    const syncWeightsFromImportance = () => {
        const map = calcWeightsByImportance();
        if (!map.size) return false;
        rows.forEach((r, idx) => {
            if (!r || r.active === false) return;
            const w = map.get(idx);
            if (w == null) {
                r.ai = null;
                r.manual = 0;
                return;
            }
            r.ai = w;
            r.manual = w;
        });
        customWeightReady = true;
        return true;
    };

    const hasStandardRowChangedBeforeFirstAssign = () => {
        if (source !== 'standard' || modeFromParams !== 'new') return false;
        if (!baselineById || baselineById.size === 0) return false;
        return rows.some(r => {
            if (!r || r.active === false) return false;
            if (r.userAdded === true) return false;
            const id = String(r.abilityId || '').trim();
            if (!id) return false;
            const base = baselineById.get(id);
            if (!base) return false;
            const dimChanged = String(base.dim || '') !== String(r.dim || '');
            const nameChanged = String(base.name || '') !== String(r.name || '');
            const impChanged = (Number(base.importance) || 0) !== (Number(r.importance) || 0);
            return dimChanged || nameChanged || impChanged;
        });
    };

    const assignAiWeights = () => {
        if (!rows.length) return;
        if (source !== 'standard') return;
        const ok = syncWeightsFromImportance();
        if (!ok) return;
        aiSuggestedReady = true;
        importanceWeightSyncOn = true;
        if (modeFromParams === 'new' && !hasStandardRowChangedBeforeFirstAssign()) {
            baselineRows = clonePlainRows(rows);
            rebuildBaselineById();
        }
        render();
    };

    const clampInt = (v, min, max) => {
        const n = Math.trunc(Number(v) || 0);
        return Math.max(min, Math.min(max, n));
    };

    const createStarsCell = (value, editable, onChange) => {
        const degreeText = (n) => {
            const map = {
                1: '了解',
                2: '掌握',
                3: '熟悉',
                4: '精通',
                5: '专家'
            };
            return map[n] || '未选择';
        };

        const root = document.createElement('div');
        root.className = 'sm-stars-wrap';
        root.tabIndex = -1;
        const wrap = document.createElement('div');
        wrap.className = 'sm-stars';
        const label = document.createElement('div');
        label.className = 'sm-star-label';
        let current = clampInt(value, 0, 5);
        label.textContent = degreeText(current);

        const stars = [];
        for (let i = 1; i <= 5; i += 1) {
            const star = document.createElement('span');
            star.className = 'sm-star' + (i <= current ? ' active' : '') + (!editable ? ' readonly' : '');
            star.innerHTML = '<i class="ri-star-fill"></i>';
            if (editable) {
                star.addEventListener('click', () => {
                    current = i;
                    label.textContent = degreeText(current);
                    stars.forEach((sEl, idx) => {
                        sEl.classList.toggle('active', (idx + 1) <= current);
                    });
                    onChange(i);
                });
            }
            stars.push(star);
            wrap.appendChild(star);
        }

        root.appendChild(wrap);
        root.appendChild(label);
        return root;
    };


    const highlightRow = (tr) => {
        if (!tr) return;
        tr.classList.add('sm-row-highlight');
        window.setTimeout(() => {
            tr.classList.remove('sm-row-highlight');
        }, 900);
    };

    const locateRow = (rowIndex, field) => {
        if (!tbody) return;
        let tr = tbody.querySelector(`tr[data-row-idx="${String(rowIndex)}"]`);
        if (!tr && rowFilter !== 'all') {
            rowFilter = 'all';
            if (rowFilterEl) rowFilterEl.value = 'all';
            render();
            tr = tbody.querySelector(`tr[data-row-idx="${String(rowIndex)}"]`);
        }
        if (!tr) return;
        highlightRow(tr);
        tr.scrollIntoView({ block: 'center' });

        const inputs = Array.from(tr.querySelectorAll('input.sm-cell-input'));
        const stars = tr.querySelector('.sm-stars-wrap');
        const weight = tr.querySelector('.sm-weight-input');

        if (field === 'dim') (inputs[0] || tr).focus?.();
        else if (field === 'name') (inputs[1] || inputs[0] || tr).focus?.();
        else if (field === 'importance') (stars || inputs[1] || inputs[0] || tr).focus?.();
        else if (field === 'weight') (weight || inputs[1] || inputs[0] || tr).focus?.();
        else tr.focus?.();
    };

    const validateBeforeAiAssign = () => {
        const active = rows.map((r, idx) => ({ r, idx })).filter(x => x.r && x.r.active !== false);
        if (!active.length) {
            window.UiDialog?.toast?.('请先添加能力点', { type: 'warning' });
            return false;
        }
        const missing = active.find(x => !String(x.r.dim || '').trim() || !String(x.r.name || '').trim() || (Number(x.r.importance) || 0) <= 0);
        if (!missing) return true;
        render();
        const r = missing.r;
        if (!String(r.dim || '').trim()) {
            window.UiDialog?.toast?.('请填写所属维度', { type: 'warning' });
            locateRow(missing.idx, 'dim');
            return false;
        }
        if (!String(r.name || '').trim()) {
            window.UiDialog?.toast?.('请填写能力点名称', { type: 'warning' });
            locateRow(missing.idx, 'name');
            return false;
        }
        window.UiDialog?.toast?.('请为能力点设置要求程度', { type: 'warning' });
        locateRow(missing.idx, 'importance');
        return false;
    };

    const validateBeforeSaveConfig = () => {
        const ip = validateInterestProfile({ showToast: true, focusTab: true });
        if (!ip.ok) return false;
        const active = rows.map((r, idx) => ({ r, idx })).filter(x => x.r && x.r.active !== false);
        if (!active.length) {
            window.UiDialog?.toast?.('请至少保留 1 个能力点', { type: 'warning' });
            return false;
        }
        const missing = active.find(x => {
            const dimOk = Boolean(String(x.r.dim || '').trim());
            const nameOk = Boolean(String(x.r.name || '').trim());
            const impOk = (Number(x.r.importance) || 0) > 0;
            const w = Number(x.r.manual);
            const weightOk = Number.isFinite(w) && w > 0;
            return !(dimOk && nameOk && impOk && weightOk);
        });
        if (!missing) return true;
        render();
        const r = missing.r;
        if (!String(r.dim || '').trim()) {
            window.UiDialog?.toast?.('请填写所属维度', { type: 'warning' });
            locateRow(missing.idx, 'dim');
            return false;
        }
        if (!String(r.name || '').trim()) {
            window.UiDialog?.toast?.('请填写能力点名称', { type: 'warning' });
            locateRow(missing.idx, 'name');
            return false;
        }
        if ((Number(r.importance) || 0) <= 0) {
            window.UiDialog?.toast?.('请为能力点设置要求程度', { type: 'warning' });
            locateRow(missing.idx, 'importance');
            return false;
        }
        if (source === 'standard' && !aiSuggestedReady) {
            window.UiDialog?.toast?.('请先点击【智能赋权】生成权重', { type: 'warning' });
        } else {
            window.UiDialog?.toast?.('请填写权重', { type: 'warning' });
        }
        locateRow(missing.idx, 'weight');
        return false;
    };

    const render = () => {
        if (!tbody) return;
        ensureAbilityIds();
        hideDeletedSuggest();
        hideDimSuggest();
        tbody.innerHTML = '';
        const isCustom = source === 'custom';
        if (!rows.length) {
            const tr = document.createElement('tr');
            const td = document.createElement('td');
            td.colSpan = 5;
            td.style.textAlign = 'center';
            td.style.color = 'rgba(17, 17, 17, 0.58)';
            td.style.padding = '20px 0';
            if (source === 'standard' && modeFromParams === 'new' && !synced) {
                td.textContent = syncing ? '正在同步能力点数据...' : '请选择岗位、原有数据方式并填写版本号，点击“同步数据”后加载能力点';
            } else if (source === 'custom') {
                td.textContent = '请新增能力点';
            } else {
                td.textContent = '暂无能力点数据';
            }
            tr.appendChild(td);
            tbody.appendChild(tr);
            updateFooter();
            return;
        }
        const decorated = rows.map((r, idx) => ({ r, idx, s: getRowStatus(r) }));
        const counts = decorated.reduce((acc, x) => {
            acc.total += 1;
            if (x.s.kind === 'added') acc.added += 1;
            else if (x.s.kind === 'adjusted') acc.adjusted += 1;
            else acc.standard += 1;
            return acc;
        }, { total: 0, standard: 0, added: 0, adjusted: 0 });
        if (rowStatsEl) rowStatsEl.textContent = `标准 ${counts.standard} · 新增 ${counts.added} · 调整 ${counts.adjusted}`;

        const view = decorated.filter(x => {
            if (rowFilter === 'added') return x.s.kind === 'added';
            if (rowFilter === 'adjusted') return x.s.kind === 'adjusted';
            return true;
        });

        if (!view.length) {
            const tr = document.createElement('tr');
            const td = document.createElement('td');
            td.colSpan = 5;
            td.style.textAlign = 'center';
            td.style.color = 'rgba(17, 17, 17, 0.58)';
            td.style.padding = '20px 0';
            td.textContent = '无匹配能力点';
            tr.appendChild(td);
            tbody.appendChild(tr);
            updateFooter();
            return;
        }

        view.forEach(({ r, idx, s }) => {
            const tr = document.createElement('tr');
            tr.setAttribute('data-row-idx', String(idx));
            const dimTd = document.createElement('td');
            let dimInputRef = null;
            let nameInputRef = null;
            if (allowAbilityEdit) {
                const dimInput = document.createElement('input');
                dimInput.type = 'text';
                dimInput.className = 'sm-cell-input';
                dimInput.value = r.dim;
                dimInput.addEventListener('blur', () => {
                    r.dim = String(dimInput.value || '').trim() || r.dim;
                    render();
                });
                if (source === 'custom' || source === 'standard') {
                    dimInput.addEventListener('focus', () => showDimSuggest(dimInput, idx));
                    dimInput.addEventListener('click', (e) => {
                        e.stopPropagation();
                        showDimSuggest(dimInput, idx);
                    });
                    dimInput.addEventListener('input', () => {
                        if (dimSuggestAnchorEl === dimInput && dimSuggestSearchEl) {
                            dimSuggestSearchEl.value = String(dimInput.value || '');
                            renderDimSuggestList();
                            positionDimSuggest();
                        }
                    });
                }
                dimInputRef = dimInput;
                dimTd.appendChild(dimInput);
            } else {
                dimTd.textContent = r.dim;
            }

            const nameTd = document.createElement('td');
            const nameWrap = document.createElement('div');
            nameWrap.className = 'sm-name-cell';
            if (!isCustom) {
                const tag = document.createElement('span');
                tag.className = `sm-origin-tag ${s.kind === 'added' ? 'kind-added' : (s.kind === 'adjusted' ? 'kind-adjusted' : 'kind-standard')}`;
                tag.textContent = s.label;
                if (s.kind === 'adjusted' && s.diff.length) {
                    tag.setAttribute('data-tip', s.diff.join('\n'));
                }
                nameWrap.appendChild(tag);
            }
            if (allowAbilityEdit) {
                const nameInput = document.createElement('input');
                nameInput.type = 'text';
                nameInput.className = 'sm-cell-input';
                nameInput.value = r.name;
                nameInput.addEventListener('blur', () => {
                    r.name = String(nameInput.value || '').trim() || r.name;
                });
                nameInputRef = nameInput;
                if (pendingFocusRowIndex === idx) {
                    setTimeout(() => nameInput.focus(), 0);
                }
                nameWrap.appendChild(nameInput);
            } else {
                const txt = document.createElement('span');
                txt.textContent = r.name;
                nameWrap.appendChild(txt);
            }
            nameTd.appendChild(nameWrap);

            if (allowAbilityEdit && dimInputRef && nameInputRef && source === 'standard' && modeFromParams === 'new' && r.userAdded) {
                const suggest = () => {
                    const matches = getDeletedMatches(dimInputRef.value, nameInputRef.value);
                    const anchor = document.activeElement === dimInputRef ? dimInputRef : nameInputRef;
                    showDeletedSuggest(anchor, idx, matches, dimInputRef.value, nameInputRef.value);
                };
                dimInputRef.addEventListener('focus', suggest);
                dimInputRef.addEventListener('input', suggest);
                nameInputRef.addEventListener('focus', suggest);
                nameInputRef.addEventListener('input', suggest);
            }
            let impTd = null;
            let manualTd = null;
            if (isCustom) {
                impTd = document.createElement('td');
                const editableStars = Boolean(allowAbilityEdit);
                impTd.appendChild(createStarsCell(r.importance || 0, editableStars, (v) => {
                    r.importance = v;
                    syncWeightsFromImportance();
                    render();
                }));

                const weightTd = document.createElement('td');
                const w = Number(r.manual);
                weightTd.textContent = customWeightReady && Number.isFinite(w) ? `${round1(w)}%` : '';
                manualTd = weightTd;
            } else {
                impTd = document.createElement('td');
                const editableStars = Boolean(allowAbilityEdit) && r.importanceLocked !== true;
                impTd.appendChild(createStarsCell(r.importance || 0, editableStars, (v) => {
                    r.importance = v;
                    if (aiSuggestedReady) {
                        syncWeightsFromImportance();
                        render();
                    }
                }));

                manualTd = document.createElement('td');
                const cell = document.createElement('div');
                cell.className = 'sm-weight-cell';
                const enabled = aiSuggestedReady;
                const input = document.createElement('input');
                input.type = 'number';
                input.className = 'sm-weight-input';
                input.value = enabled ? String(round1(r.manual)) : '';
                input.min = '0';
                input.max = '100';
                input.step = '0.1';
                input.disabled = !enabled || !allowWeightEdit || !r.active;

                const syncFromInput = () => {
                    const v = Number(String(input.value).replace(/[^\d.]/g, ''));
                    if (Number.isNaN(v)) return;
                    const clamped = Math.max(0, Math.min(100, round1(v)));
                    r.manual = clamped;
                    input.value = String(clamped);
                    updateFooter();
                };

                input.addEventListener('blur', syncFromInput);
                input.addEventListener('keydown', (e) => {
                    if (e.key === 'Enter') {
                        syncFromInput();
                        input.blur();
                    }
                });

                cell.appendChild(input);
                manualTd.appendChild(cell);
            }

            const actionTd = document.createElement('td');
            const actionWrap = document.createElement('div');
            actionWrap.className = 'sm-row-actions';
            if (allowAbilityEdit) {
                const delBtn = document.createElement('button');
                delBtn.className = 'btn-icon';
                delBtn.type = 'button';
                delBtn.title = '删除';
                delBtn.innerHTML = '<i class="ri-delete-bin-line danger"></i>';
                delBtn.addEventListener('click', () => {
                    const removed = rows[idx];
                    if (removed && String(removed.name || '').trim()) {
                        deletedAbilities.unshift({
                            abilityId: String(removed.abilityId || ''),
                            dim: removed.dim,
                            name: removed.name,
                            p: removed.p,
                            pLabel: removed.pLabel,
                            r: removed.r,
                            rLabel: removed.rLabel,
                            ai: removed.ai,
                            manual: removed.manual,
                            importance: removed.importance,
                            userAdded: removed.userAdded === true,
                            importanceLocked: removed.importanceLocked === true,
                            active: true,
                            __id: `${Date.now()}-${Math.random().toString(16).slice(2)}`,
                            __deletedAt: Date.now()
                        });
                    }
                    rows.splice(idx, 1);
                    refreshHeaderMeta();
                    render();
                });
                actionWrap.appendChild(delBtn);
            }
            actionTd.appendChild(actionWrap);

            tr.appendChild(dimTd);
            tr.appendChild(nameTd);
            if (impTd) tr.appendChild(impTd);
            if (manualTd) tr.appendChild(manualTd);
            tr.appendChild(actionTd);
            tbody.appendChild(tr);
        });

        updateFooter();
        if (aiAssignBtn) aiAssignBtn.disabled = syncing || !rows.length;
        if (customNormalizeBtn) customNormalizeBtn.disabled = !rows.length;
        if (restoreAbilityBtn) restoreAbilityBtn.disabled = !allowAbilityEdit;
        pendingFocusRowIndex = -1;
    };

    const normalize = () => {
        if (!allowWeightEdit) return;
        const active = rows.filter(r => r.active);
        const total = active.reduce((sum, r) => sum + (Number(r.manual) || 0), 0) || 1;
        active.forEach(r => {
            r.manual = round1((Number(r.manual) || 0) * 100 / total);
        });

        const after = active.reduce((sum, r) => sum + (Number(r.manual) || 0), 0);
        const delta = round1(100 - after);
        if (active.length) {
            active[active.length - 1].manual = round1((Number(active[active.length - 1].manual) || 0) + delta);
        }
        render();
    };

    const normalizeByImportance = () => {
        if (source !== 'custom') return;
        const eligible = rows
            .map((r, idx) => ({ r, idx }))
            .filter(x => x.r.active && String(x.r.name || '').trim() && String(x.r.dim || '').trim());

        if (!eligible.length) {
            window.UiDialog?.toast?.('请先新增并填写能力点', { type: 'warning' });
            return;
        }

        const allocateByLargestRemainder = (weights, totalUnits) => {
            const items = weights.map((exact, idx) => {
                const floored = Math.floor(exact);
                const rem = exact - floored;
                return { idx, floored, rem };
            });
            let used = items.reduce((sum, it) => sum + it.floored, 0);
            let left = totalUnits - used;
            if (left < 0) left = 0;
            if (left > 0) {
                items
                    .slice()
                    .sort((a, b) => {
                        if (b.rem !== a.rem) return b.rem - a.rem;
                        return a.idx - b.idx;
                    })
                    .slice(0, left)
                    .forEach(it => {
                        items[it.idx].floored += 1;
                    });
            }
            return items.map(it => it.floored);
        };

        const stars = eligible.map(({ r }) => {
            const s = clampInt(r.importance == null ? 0 : r.importance, 0, 5);
            r.importance = s;
            return s;
        });
        const totalStars = stars.reduce((sum, s) => sum + s, 0);
        if (totalStars <= 0) {
            window.UiDialog?.toast?.('请至少选择一个重要能力点', { type: 'warning' });
            return;
        }

        const unique = Array.from(new Set(stars));
        if (unique.length === 1 && unique[0] === 1) {
            window.UiDialog?.toast?.('您对所有能力项评价一致，系统将自动平均分配权重。', { type: 'info' });
        }

        const scale = 10;
        const totalUnits = 100 * scale;
        const exactUnits = stars.map(s => (s * totalUnits) / totalStars);
        const units = allocateByLargestRemainder(exactUnits, totalUnits);
        const weights = units.map(u => u / scale);

        rows.forEach(r => {
            if (!r.active) return;
            if (!String(r.name || '').trim() || !String(r.dim || '').trim()) {
                r.manual = 0;
            }
        });
        eligible.forEach(({ r }, i) => {
            r.manual = weights[i];
        });
        customWeightReady = true;
        render();
    };

    document.getElementById('sm-normalize')?.addEventListener('click', normalize);
    aiAssignBtn?.addEventListener('click', () => {
        if (!validateBeforeAiAssign()) return;
        assignAiWeights();
    });
    customNormalizeBtn?.addEventListener('click', normalizeByImportance);
    restoreAbilityBtn?.addEventListener('click', openRestoreModal);
    batchImportBtn?.addEventListener('click', openBatchImportModal);
    batchImportCloseBtn?.addEventListener('click', closeBatchImportModal);
    batchImportCancelBtn?.addEventListener('click', closeBatchImportModal);
    batchImportModalEl?.addEventListener('click', (e) => {
        if (e.target === batchImportModalEl) closeBatchImportModal();
    });
    batchImportDownloadBtn?.addEventListener('click', downloadBatchImportTemplate);
    batchImportConfirmBtn?.addEventListener('click', async () => {
        if (source !== 'custom') return;
        const file = batchImportFileEl?.files?.[0] || null;
        if (!file) {
            setBatchImportMsg('请选择 Excel 文件', true);
            window.UiDialog?.toast?.('请选择 Excel 文件', { type: 'warning' });
            return;
        }
        try {
            const lower = String(file.name || '').toLowerCase();
            const isExcel = lower.endsWith('.xlsx') || lower.endsWith('.xls');
            const r = isExcel ? await importAbilitiesFromExcelFile(file) : importAbilitiesFromCsvText(await file.text());
            setBatchImportMsg(r.msg, !r.ok);
            if (r.ok) {
                window.UiDialog?.toast?.(r.msg, { type: 'success' });
                closeBatchImportModal();
            } else {
                window.UiDialog?.toast?.(r.msg, { type: 'warning' });
            }
        } catch {
            setBatchImportMsg('读取文件失败', true);
            window.UiDialog?.toast?.('读取文件失败', { type: 'warning' });
        }
    });
    restoreCloseBtn?.addEventListener('click', closeRestoreModal);
    restoreCancelBtn?.addEventListener('click', closeRestoreModal);
    restoreBatchBtn?.addEventListener('click', restoreBatch);
    restoreSearchEl?.addEventListener('input', (e) => {
        restoreQuery = String(e.target?.value || '');
        restorePick = new Set();
        if (restoreAllEl) restoreAllEl.checked = false;
        renderRestoreList();
    });
    restoreAllEl?.addEventListener('change', (e) => {
        const checked = Boolean(e.target?.checked);
        const list = getRestoreFilteredList();
        const ids = list.map(x => String(x?.__id || '')).filter(Boolean);
        if (checked) ids.forEach(id => restorePick.add(id));
        else ids.forEach(id => restorePick.delete(id));
        renderRestoreList();
    });
    restoreModalEl?.addEventListener('click', (e) => {
        if (e.target === restoreModalEl) closeRestoreModal();
    });
    restoreTbodyEl?.addEventListener('click', (e) => {
        const btn = e.target?.closest?.('button[data-sm-restore="1"]');
        if (!btn) return;
        const id = btn.getAttribute('data-id') || '';
        restoreOne(id);
    });
    restoreTbodyEl?.addEventListener('change', (e) => {
        const cb = e.target?.closest?.('input[data-sm-restore-pick="1"]');
        if (!cb) return;
        const id = String(cb.value || '');
        if (!id) return;
        if (cb.checked) restorePick.add(id);
        else restorePick.delete(id);
        syncRestoreControls();
    });
    addAbilityBtn?.addEventListener('click', () => {
        if (!allowAbilityEdit) return;
        if (source === 'standard' && !String(currentJobName || '').trim()) {
            window.UiDialog?.toast?.('请先选择岗位', { type: 'warning' });
            return;
        }
        if (source === 'standard') {
            rows.push({
                dim: '',
                name: '',
                p: 0.55,
                pLabel: '核心',
                r: 0.64,
                rLabel: '精通',
                importance: 0,
                userAdded: true,
                importanceLocked: false,
                ai: null,
                manual: 0,
                active: true
            });
            pendingFocusRowIndex = rows.length - 1;
            refreshHeaderMeta();
            render();
            return;
        }
        if (source === 'custom') {
            rows.push({
                dim: '',
                name: '',
                p: 0.55,
                pLabel: '核心',
                r: 0.64,
                rLabel: '精通',
                importance: 0,
                ai: null,
                manual: 0,
                active: true
            });
            refreshHeaderMeta();
            render();
            return;
        }
        rows.push({
            dim: '',
            name: '',
            p: 0.55,
            pLabel: '核心',
            r: 0.64,
            rLabel: '精通',
            importance: 0,
            ai: null,
            manual: 0,
            active: true
        });
        pendingFocusRowIndex = rows.length - 1;
        refreshHeaderMeta();
        render();
    });
    document.getElementById('sm-cancel')?.addEventListener('click', () => history.back());

    const clonePlainRows = (list) => (list || []).map(r => ({
        abilityId: String(r.abilityId || ''),
        dim: String(r.dim || ''),
        name: String(r.name || ''),
        p: Number(r.p) || 0,
        pLabel: String(r.pLabel || ''),
        r: Number(r.r) || 0,
        rLabel: String(r.rLabel || ''),
        ai: r.ai == null ? null : Number(r.ai),
        manual: r.manual == null ? 0 : Number(r.manual),
        importance: r.importance == null ? 0 : Number(r.importance),
        userAdded: r.userAdded === true,
        active: r.active !== false
    }));

    let baselineById = new Map();
    const rebuildBaselineById = () => {
        baselineById = new Map();
        (baselineRows || []).forEach(r => {
            const id = String(r?.abilityId || '').trim();
            if (!id) return;
            baselineById.set(id, {
                dim: String(r.dim || ''),
                name: String(r.name || ''),
                importance: Number(r.importance) || 0,
                manual: Number(r.manual) || 0
            });
        });
    };

    const diffLinesFor = (base, cur) => {
        const lines = [];
        if (!base || !cur) return lines;
        const bDim = String(base.dim || '');
        const bName = String(base.name || '');
        const bImp = Number(base.importance) || 0;
        const bW = round1(Number(base.manual) || 0);

        const cDim = String(cur.dim || '');
        const cName = String(cur.name || '');
        const cImp = Number(cur.importance) || 0;
        const cW = round1(Number(cur.manual) || 0);

        if (bDim !== cDim) lines.push(`维度：${bDim || '-'} → ${cDim || '-'}`);
        if (bName !== cName) lines.push(`名称：${bName || '-'} → ${cName || '-'}`);
        if (bImp !== cImp) lines.push(`要求程度：${bImp || '-'} → ${cImp || '-'}`);
        if (bW !== cW) lines.push(`权重：${bW}% → ${cW}%`);
        return lines;
    };

    const getRowStatus = (r) => {
        if (!r) return { kind: 'standard', label: '标准', diff: [] };
        if (source === 'custom') return { kind: 'added', label: '新增', diff: [] };
        if (r.userAdded === true) return { kind: 'added', label: '新增', diff: [] };
        const id = String(r.abilityId || '').trim();
        const base = id ? baselineById.get(id) : null;
        if (!base) return { kind: 'standard', label: '标准', diff: [] };
        const diff = diffLinesFor(base, r);
        if (!diff.length) return { kind: 'standard', label: '标准', diff: [] };
        return { kind: 'adjusted', label: '调整', diff };
    };

    const validateBeforeSave = () => {
        const isNew = modeFromParams === 'new';
        if (!isNew) {
            const ip = validateInterestProfile({ showToast: false, focusTab: false });
            if (!ip.ok) return { ok: false, msg: `岗位兴趣画像设置：${ip.msg}` };
            return { ok: true, msg: '' };
        }

        const jobName = String(currentJobName || '').trim();
        if (!jobName) return { ok: false, msg: '请先填写或选择岗位名称' };
        const ip = validateInterestProfile({ showToast: false, focusTab: false });
        if (!ip.ok) return { ok: false, msg: `岗位兴趣画像设置：${ip.msg}` };
        const active = rows.filter(r => r && r.active !== false);
        if (!active.length) return { ok: false, msg: '请至少保留 1 个能力点' };

        const incomplete = active.find(r => !String(r.dim || '').trim() || !String(r.name || '').trim());
        if (incomplete) return { ok: false, msg: '请完善能力点所属维度与名称' };

        const missingImportance = active.find(r => {
            const v = Number(r.importance) || 0;
            return v <= 0;
        });
        if (missingImportance) return { ok: false, msg: '请为所有能力点设置要求程度' };

        const hasAi = active.every(r => Number.isFinite(Number(r.ai)));
        if (!hasAi) return { ok: false, msg: '请先点击【智能赋权】生成权重' };

        const total = active.reduce((sum, r) => sum + (Number(r.manual) || 0), 0);
        if (Math.abs(total - 100) > 0.15) return { ok: false, msg: '当前总权重不为 100%，请先调整后再保存' };

        return { ok: true, msg: '' };
    };

    const computeStandardDataMode = () => {
        if (source !== 'standard') return 'editable';
        const a = JSON.stringify(clonePlainRows(rows));
        const b = JSON.stringify(clonePlainRows(baselineRows || []));
        return a === b ? 'readonly' : 'editable';
    };

    const closeVersionModal = () => {
        versionModal?.classList.add('hidden');
    };

    const openVersionModal = (action) => {
        if (!versionModal || !versionInputEl || !versionTitleEl) return;
        if (syncing) {
            window.UiDialog?.toast?.('正在同步能力点数据，请稍后…', { type: 'warning' });
            return;
        }
        const v = validateBeforeSave();
        if (!v.ok) {
            window.UiDialog?.toast?.(v.msg || '请完善配置后再保存', { type: 'warning' });
            return;
        }
        if (source === 'standard' && modeFromParams === 'new' && !synced) {
            window.UiDialog?.toast?.('能力点数据尚未加载完成', { type: 'warning' });
            return;
        }
        pendingSaveAction = action === 'saveAs' ? 'saveAs' : 'update';
        versionTitleEl.textContent = pendingSaveAction === 'saveAs' ? '另存版本' : '设置版本号';

        const jobName = String(currentJobName || '').trim();
        const modelName = jobName ? `${jobName}岗位模型` : '';
        const fallbackVersion = params.get('version') || editorMeta?.version || '版本一+20240812';
        const current = editorMeta?.version || params.get('version') || fallbackVersion;
        const suggested = pendingSaveAction === 'saveAs'
            ? getNextHumanVersion(current)
            : (String(current || '').trim() || fallbackVersion);
        versionInputEl.value = suggested;

        versionModal.classList.remove('hidden');
        setTimeout(() => versionInputEl.focus(), 0);
    };

    const persistSaveToList = (version) => {
        const versionId = String(params.get('versionId') || editorMeta?.versionId || '').trim();
        if (!versionId) {
            window.UiDialog?.toast?.('缺少 versionId，无法保存', { type: 'error' });
            return;
        }

        const jobName = String(currentJobName || editorMeta?.jobName || params.get('jobName') || (jobEl ? jobEl.textContent : '') || '').trim();
        const jobModelName = `${jobName}岗位模型`;

        if (!jobName) {
            window.UiDialog?.toast?.('请填写或选择岗位名称', { type: 'warning' });
            return;
        }

        const payload = rows.map(r => ({
            abilityId: String(r.abilityId || ''),
            dim: r.dim,
            name: r.name,
            p: r.p,
            pLabel: r.pLabel,
            r: r.r,
            rLabel: r.rLabel,
            ai: r.ai,
            manual: r.manual,
            importance: r.importance,
            userAdded: r.userAdded === true,
            importanceLocked: r.importanceLocked === true,
            active: r.active !== false,
            weight: r.manual
        }));

        apiRequest(`/api/job-model-versions/${encodeURIComponent(versionId)}`, {
            method: 'PUT',
            body: JSON.stringify({
                modelName: jobModelName,
                jobName: jobName,
                versionNo: version,
                enabled: true,
                interestProfile: interestProfile,
                abilities: payload
            })
        })
            .then(() => {
                window.UiDialog?.toast?.('保存成功', { type: 'success' });
                setTimeout(() => {
                    window.location.href = 'index.html';
                }, 250);
            })
            .catch((e) => window.UiDialog?.toast?.(`保存失败：${e?.message || e}`, { type: 'error' }));
    };

    const persistSaveAsToNewModel = async (version) => {
        // “另存版本”在后端的落点是“复制为一个新岗位模型”（/api/job-models/{modelId}/copy）。
        // 由于当前后端未提供“同 modelId 下创建新 version”接口，前端以 copy 的方式达成“保留一份新版本”的效果。
        const modelId = String(params.get('modelId') || editorMeta?.modelId || '').trim();
        if (!modelId) {
            window.UiDialog?.toast?.('缺少 modelId，无法另存版本', { type: 'error' });
            return;
        }
        const jobName = String(currentJobName || editorMeta?.jobName || params.get('jobName') || (jobEl ? jobEl.textContent : '') || '').trim();
        const jobModelName = `${jobName}岗位模型`;
        if (!jobName) {
            window.UiDialog?.toast?.('请填写或选择岗位名称', { type: 'warning' });
            return;
        }
        const payload = rows.map(r => ({
            abilityId: String(r.abilityId || ''),
            dim: r.dim,
            name: r.name,
            p: r.p,
            pLabel: r.pLabel,
            r: r.r,
            rLabel: r.rLabel,
            ai: r.ai,
            manual: r.manual,
            importance: r.importance,
            userAdded: r.userAdded === true,
            importanceLocked: r.importanceLocked === true,
            active: r.active !== false,
            weight: r.manual
        }));
        try {
            const newModelId = await apiRequest(`/api/job-models/${encodeURIComponent(modelId)}/copy`, {
                method: 'POST',
                body: JSON.stringify({ name: jobModelName, versionNo: version })
            });
            const list = await apiRequest('/api/job-models');
            const item = (Array.isArray(list) ? list : []).find(x => String(x?.modelId || x?.id || '') === String(newModelId));
            const newVersionId = String(item?.latestVersionId || item?.versionId || '').trim();
            if (!newVersionId) {
                window.UiDialog?.toast?.('另存成功，但未获取到新版本号', { type: 'warning' });
                window.location.href = 'index.html';
                return;
            }
            await apiRequest(`/api/job-model-versions/${encodeURIComponent(newVersionId)}`, {
                method: 'PUT',
                body: JSON.stringify({
                    modelName: jobModelName,
                    jobName: jobName,
                    versionNo: version,
                    enabled: true,
                    interestProfile: interestProfile,
                    abilities: payload
                })
            });
            window.UiDialog?.toast?.('另存成功', { type: 'success' });
            setTimeout(() => window.location.href = 'index.html', 250);
        } catch (e) {
            window.UiDialog?.toast?.(`另存失败：${e?.message || e}`, { type: 'error' });
        }
    };

    saveBtn?.addEventListener('click', () => {
        if (!validateBeforeSaveConfig()) return;
        if (modeFromParams !== 'new') {
            if (syncing) {
                window.UiDialog?.toast?.('正在同步能力点数据，请稍后…', { type: 'warning' });
                return;
            }
            pendingSaveAction = 'update';
            const v = normalizeVersionInput(editorMeta?.version || params.get('version') || '');
            persistSaveToList(v || 'v1.0');
            return;
        }
        window.UiDialog?.toast?.('暂不支持新建岗位模型，请在列表中使用“创建副本”后再编辑保存。', { type: 'warning' });
    });
    saveAsBtn?.addEventListener('click', () => {
        if (!validateBeforeSaveConfig()) return;
        openVersionModal('saveAs');
    });

    const initEditor = () => {
        initInterestArea();
        if (source === 'standard') {
            if (modeFromParams === 'new') {
                synced = Boolean(editorMeta?.rows?.length);
                syncing = false;
                if (!synced) rows = [];
            } else {
                synced = rows.length > 0;
                syncing = false;
            }
        }
        if (source === 'standard') {
            if (jobSelectEl && currentJobName) {
                const options = Array.from(jobSelectEl.options || []);
                const match = options.find(o => String(o.text || '').trim() === String(currentJobName).trim());
                if (match) {
                    jobSelectEl.value = match.value;
                } else {
                    const val = `__custom_job_${currentJobName}`;
                    const existing = options.find(o => o.value === val);
                    if (!existing) {
                        const opt = document.createElement('option');
                        opt.value = val;
                        opt.textContent = currentJobName;
                        if (jobSelectEl.options.length > 1) {
                            jobSelectEl.insertBefore(opt, jobSelectEl.options[1]);
                        } else {
                            jobSelectEl.appendChild(opt);
                        }
                    }
                    jobSelectEl.value = val;
                }
            }
        }
        if (source === 'custom') {
            if (jobInputEl && currentJobName) jobInputEl.value = currentJobName;
            if (!editorMeta?.rows?.length && !params.get('jobName')) rows = [];
        }

        ensureAbilityIds();
        applyModeUI();
        refreshHeaderMeta();
        render();

        baselineRows = clonePlainRows(rows);
        rebuildBaselineById();

        const jobModelName = currentJobName ? `${currentJobName}岗位模型` : '';
        const currentModelId = editorMeta?.modelId || params.get('modelId') || '';
        if (jobModelName) setVersionOptions(jobModelName, currentModelId);

        if (source === 'standard' && modeFromParams === 'new' && !synced && !syncing) {
            const jobIdFromUrl = params.get('jobId') || editorMeta?.jobId || '';
            if (jobSelectEl && jobIdFromUrl) {
                jobSelectEl.value = jobIdFromUrl;
                setStandardJobBySelect();
            }
            const jobId = jobSelectEl?.value || jobIdFromUrl;
            if (!jobId) {
                window.UiDialog?.toast?.('未获取到目标岗位，请返回列表重新创建', { type: 'warning' });
                return;
            }
            syncing = true;
            applyModeUI();
            render();
            setTimeout(() => {
                syncing = false;
                synced = true;
                aiSuggestedReady = false;
                customWeightReady = false;
                rows = (standardJobRowsById[jobId] ? cloneRows(standardJobRowsById[jobId]) : cloneRows(standardRowsTemplate)).map(r => ({
                    ...r,
                    userAdded: false,
                    importanceLocked: false,
                    ai: null,
                    manual: 0
                }));
                ensureAbilityIds();
                baselineRows = clonePlainRows(rows);
                rebuildBaselineById();
                applyModeUI();
                refreshHeaderMeta();
                render();
                if (jobModelName) setVersionOptions(jobModelName, '');
            }, 1500);
        }
    };

    jobSelectEl?.addEventListener('change', setStandardJobBySelect);
    jobInputEl?.addEventListener('input', () => {
        setCustomJobByInput();
    });
    versionSelectEl?.addEventListener('change', () => {
        if (modeFromParams === 'new') return;
        const id = versionSelectEl.value;
        if (!id) return;
        const currentId = editorMeta?.modelId || params.get('modelId') || '';
        if (String(id) === String(currentId)) return;
        switchToVersion(id);
    });
    versionTriggerBtn?.addEventListener('click', (e) => {
        e.stopPropagation();
        renderVersionDropdownFromSelect();
        toggleVersionDropdown();
    });
    rowFilterEl?.addEventListener('change', (e) => {
        rowFilter = String(e.target?.value || 'all');
        if (rowFilter !== 'added' && rowFilter !== 'adjusted') rowFilter = 'all';
        render();
    });

    addCancelBtn?.addEventListener('click', closeAddModal);
    addCloseBtn?.addEventListener('click', closeAddModal);
    addModalEl?.addEventListener('click', (e) => {
        if (e.target === addModalEl) closeAddModal();
    });
    addDimInputEl?.addEventListener('click', (e) => {
        e.stopPropagation();
        openAddDimDropdown();
    });
    addDimInputEl?.addEventListener('keydown', (e) => {
        if (e.key === 'Enter') {
            e.preventDefault();
            openAddDimDropdown();
        }
        if (e.key === 'Escape') {
            hideAddDimDropdown();
        }
    });
    addDimSearchEl?.addEventListener('input', () => {
        renderAddDimDropdown();
    });
    addDimSearchEl?.addEventListener('keydown', (e) => {
        if (e.key === 'Escape') {
            e.preventDefault();
            hideAddDimDropdown();
            addDimInputEl?.focus?.();
            return;
        }
        if (e.key === 'Enter') {
            e.preventDefault();
            const first = addDimListEl?.querySelector?.('[data-sm-dim-value]');
            if (first instanceof HTMLElement) first.click();
        }
    });
    addNameInputEl?.addEventListener('input', () => {
        validateAddModal();
    });
    addNameInputEl?.addEventListener('keydown', (e) => {
        if (e.key === 'Enter') confirmAddAbility();
    });
    addConfirmBtn?.addEventListener('click', confirmAddAbility);

    document.addEventListener('click', (e) => {
        if (!addDimDropdownEl || addDimDropdownEl.classList.contains('hidden')) return;
        const t = e.target;
        if (!(t instanceof Node)) return;
        if (addDimDropdownEl.contains(t)) return;
        if (addDimInputEl && addDimInputEl.contains(t)) return;
        hideAddDimDropdown();
    });

    document.addEventListener('click', (e) => {
        if (!versionDropdownEl || versionDropdownEl.classList.contains('hidden')) return;
        const t = e.target;
        if (!(t instanceof Node)) return;
        if (versionDropdownEl.contains(t)) return;
        if (versionTriggerBtn && versionTriggerBtn.contains(t)) return;
        closeVersionDropdown();
    });

    versionCloseBtn?.addEventListener('click', closeVersionModal);
    versionCancelBtn?.addEventListener('click', closeVersionModal);
    versionModal?.addEventListener('click', (e) => {
        if (e.target === versionModal) closeVersionModal();
    });
    versionConfirmBtn?.addEventListener('click', () => {
        const v = normalizeVersionInput(versionInputEl?.value || '');
        if (!v) {
            window.UiDialog?.toast?.('请填写版本号', { type: 'warning' });
            return;
        }
        closeVersionModal();
        if (pendingSaveAction === 'saveAs') {
            persistSaveAsToNewModel(v);
            return;
        }
        persistSaveToList(v);
    });

    initEditor();
});
