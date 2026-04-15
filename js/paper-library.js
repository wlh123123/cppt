(() => {
    const typeDefs = [
        { key: 'single', label: '单选题' },
        { key: 'multi', label: '多选题' },
        { key: 'judge', label: '判断题' },
        { key: 'blank', label: '填空题' },
        { key: 'essay', label: '问答题' },
        { key: 'material', label: '材料题' }
    ];

    const escapeHtml = (text) => {
        return String(text ?? '')
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#39;');
    };

    const pad2 = (n) => String(n).padStart(2, '0');

    // 支持配置 API_BASE：
    // 1) URL 参数 apiBase（优先），例如：index.html?apiBase=http://localhost:8081
    // 2) localStorage: cpptApiBase
    // 3) 默认 http://localhost:8080（file:// 打开页面时）
    const resolveApiBase = () => {
        try {
            const sp = new URLSearchParams(window.location.search || '');
            const byQuery = String(sp.get('apiBase') || '').trim();
            if (byQuery) {
                try { localStorage.setItem('cpptApiBase', byQuery); } catch { }
                return byQuery;
            }
        } catch {
        }
        try {
            const byStore = String(localStorage.getItem('cpptApiBase') || '').trim();
            if (byStore) return byStore;
        } catch {
        }
        return 'http://localhost:8080';
    };
    const API_BASE = (location.protocol === 'file:' || location.origin === 'null') ? resolveApiBase() : '';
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

    const parseEssayRubricScore = (text) => {
        const raw = String(text || '').trim();
        if (!raw) return { ok: false, total: 0, items: [], msg: '评判标准为空，无法解析分值' };
        const normalized = raw
            .replace(/\r\n/g, '\n')
            .replace(/\n+/g, '；')
            .replace(/;+?/g, '；')
            .replace(/；+/g, '；')
            .trim();
        const parts = normalized.split('；').map(s => String(s || '').trim()).filter(Boolean);
        if (!parts.length) return { ok: false, total: 0, items: [], msg: '评判标准为空，无法解析分值' };
        const items = [];
        for (const part of parts) {
            const m = part.match(/^采分点\s*(\d+)\s*[，,]\s*(.*?)\s*(\d+(?:\.\d+)?)\s*分$/);
            if (!m) return { ok: false, total: 0, items: [], msg: '评判标准格式不符合“采分点1，XXX 2分；采分点2，XXX 2分”模板' };
            const idx = Number(m[1]);
            const content = String(m[2] || '').trim();
            const score = Number(m[3]);
            if (!content) return { ok: false, total: 0, items: [], msg: '评判标准存在采分点描述为空' };
            if (!Number.isFinite(score) || score <= 0) return { ok: false, total: 0, items: [], msg: '评判标准存在非法分值' };
            items.push({ index: idx, text: content, score });
        }
        const total = items.reduce((s, it) => s + (Number(it.score) || 0), 0);
        if (!Number.isFinite(total) || total <= 0) return { ok: false, total: 0, items: [], msg: '评判标准未能解析出有效总分' };
        return { ok: true, total: Math.round(total * 10) / 10, items, msg: '' };
    };

    const ensureEssayScoreModal = () => {
        const existing = document.getElementById('paper-essay-score-modal');
        if (existing) return existing;
        const el = document.createElement('div');
        el.id = 'paper-essay-score-modal';
        el.className = 'paper-essay-score-modal';
        el.innerHTML = `
            <div class="paper-essay-score-panel" role="dialog" aria-modal="true">
                <div class="paper-essay-score-title">请手动输入分值</div>
                <div class="paper-essay-score-desc" id="paper-essay-score-desc"></div>
                <div class="paper-essay-score-input">
                    <input class="form-input" type="number" id="paper-essay-score-input" min="0" step="0.1">
                </div>
                <div class="paper-essay-score-error" id="paper-essay-score-error"></div>
                <div class="paper-essay-score-actions">
                    <button class="btn btn-outline" type="button" id="paper-essay-score-cancel">取消</button>
                    <button class="btn btn-primary" type="button" id="paper-essay-score-ok">确定</button>
                </div>
            </div>
        `;
        document.body.appendChild(el);
        el.addEventListener('click', (e) => {
            if (e.target === el) el.classList.remove('active');
        });
        return el;
    };

    const askEssayScoreManually = (maxScore, message) => {
        const modal = ensureEssayScoreModal();
        const desc = modal.querySelector('#paper-essay-score-desc');
        const input = modal.querySelector('#paper-essay-score-input');
        const err = modal.querySelector('#paper-essay-score-error');
        const btnCancel = modal.querySelector('#paper-essay-score-cancel');
        const btnOk = modal.querySelector('#paper-essay-score-ok');

        if (desc) desc.textContent = String(message || '未能从评判标准中解析出明确分值，请手动输入该题分值。');
        if (input) {
            input.value = '';
            input.removeAttribute('max');
        }
        if (err) err.textContent = '';

        return new Promise((resolve) => {
            const close = (v) => {
                modal.classList.remove('active');
                btnCancel?.removeEventListener('click', onCancel);
                btnOk?.removeEventListener('click', onOk);
                input?.removeEventListener('keydown', onKeydown);
                resolve(v);
            };
            const onCancel = () => close(null);
            const onOk = () => {
                const v = Number(String(input?.value || '').trim());
                if (!Number.isFinite(v)) {
                    if (err) err.textContent = '请输入合法数字';
                    return;
                }
                if (v < 0) {
                    if (err) err.textContent = '分值不能小于 0';
                    return;
                }
                close(Math.round(v * 10) / 10);
            };
            const onKeydown = (e) => {
                if (e.key === 'Enter') onOk();
                if (e.key === 'Escape') onCancel();
            };
            btnCancel?.addEventListener('click', onCancel);
            btnOk?.addEventListener('click', onOk);
            input?.addEventListener('keydown', onKeydown);
            modal.classList.add('active');
            setTimeout(() => input?.focus?.(), 0);
        });
    };

    const getJobModels = () => {
        const models = Array.isArray(window.ModelManager?.models) ? window.ModelManager.models : [];
        return (models || [])
            .filter(m => m && m.deleted !== true)
            .map(m => ({
                id: m.id,
                name: m.name || '',
                version: m.version || '',
                label: `${m.name || ''}${m.version ? ` (${m.version})` : ''}`.trim()
            }))
            .filter(m => m.id && m.label);
    };

    const getAbilityTree = (modelId) => {
        const mid = String(modelId || '');
        const qb = window.QuestionBankManager;
        const job = qb?.competencies?.find?.(j => String(j.id) === mid) || null;
        if (!job) return [];
        return (job.children || []).map(d => ({
            dim: d.name,
            abilities: (d.children || []).map(c => ({ id: String(c.id), name: c.name }))
        }));
    };

    const state = {
        createOpen: false,
        editorOpen: false,
        paper: null,
        selected: null,
        expandedId: null,
        locateId: null,
        validationMap: {},
        editorMsg: '',
        editorDrag: { qid: '', typeKey: '', beforeIds: [], dropPos: 'after' },
        topCompetenciesCache: {},
        topCompetenciesInFlight: {},
        typeOrder: typeDefs.map(t => t.key),
        drag: { kind: '', typeKey: '', qid: '' },
        paperAbilityOutsideBound: false,
        paperMaterialAbilityOutsideBound: false,
        paperAbilityDim: '',
        aiAbilityDim: '',
        drawAbilityDim: '',
        drawGroupPath: [],
        drawGroupIds: [],
        drawGroupQuery: '',
        drawGroupOutsideBound: false,
        saveBankGroupPath: [],
        importTab: 'manual',
        importSelectedIds: new Set(),
        pendingAfterSave: null,
        materials: [
            { id: 'mat-001', course: '新能源汽车检测与维修', name: '第1章.pdf', type: 'pdf' },
            { id: 'mat-002', course: '工业机器人系统运维', name: '设备维护.pptx', type: 'ppt' },
            { id: 'mat-003', course: '大数据工程技术', name: '数据清洗.docx', type: 'word' }
        ],
        aiConfig: {
            sources: { ability: true, material: false, upload: false },
            order: ['ability', 'material', 'upload'],
            advanced: false,
            essayAbilityCount: 2,
            abilityIds: [],
            materialIds: [],
            uploads: [],
        },
        aiAbilityOutsideBound: false,
        aiMaterialSelectedNode: '__all__',
        aiMaterialSearchQ: '',
        materialCatalog: { items: [], loadedAt: 0, lastQ: '' },
        _materialSearchTimer: null,
        aiMaterialSelectedIds: [],
        aiTasks: [],
        aiTaskOnlyUncovered: false,
        aiTaskUserTouched: false,
        aiNormalReview: null,
        drawPreview: null,
        aiBatch: null,
    };

    const els = () => {
        return {
            openBtn: document.querySelector('[data-open-paper-library-create]'),
            createModal: document.getElementById('paper-library-create-modal'),
            createClose: Array.from(document.querySelectorAll('[data-close-paper-library-create]')),
            createTypeWrap: document.getElementById('paper-library-type'),
            createName: document.getElementById('paper-library-name'),
            createModelRow: document.getElementById('paper-library-model-row'),
            createModelSelect: document.getElementById('paper-library-model-select'),
            createMsg: document.getElementById('paper-library-create-msg'),
            createNext: document.getElementById('paper-library-create-next'),

            editorModal: document.getElementById('paper-library-editor-modal'),
            editorClose: Array.from(document.querySelectorAll('[data-close-paper-library-editor]')),
            editorNameText: document.getElementById('paper-library-editor-name-text'),
            typeTree: document.getElementById('paper-library-type-tree'),
            questionEditor: document.getElementById('paper-library-question-editor'),
            scorePanel: document.getElementById('paper-library-score-panel'),
            sideActions: document.getElementById('paper-library-side-actions'),
            btnAdd: document.getElementById('paper-library-add-question'),
            btnAi: document.getElementById('paper-library-ai-generate'),
            btnImport: document.getElementById('paper-library-import-bank'),
            btnSave: document.getElementById('paper-library-save'),
            btnPublish: document.getElementById('paper-library-publish'),
            btnCopy: document.getElementById('paper-library-copy'),
            btnCoverage: document.getElementById('paper-library-coverage-analysis'),

            aiModal: document.getElementById('paper-library-ai-modal'),
            aiClose: Array.from(document.querySelectorAll('[data-close-paper-library-ai]')),
            aiModeWrap: document.getElementById('paper-ai-mode'),
            aiModelSelect: document.getElementById('paper-ai-ability-model-select'),
            aiAbilityWrap: document.getElementById('paper-ai-ability-wrap'),
            aiAbilityInput: document.getElementById('paper-ai-ability-input'),
            aiAbilityDropdown: document.getElementById('paper-ai-ability-dropdown'),
            aiAbilityDim: document.getElementById('paper-ai-ability-dim'),
            aiAbilityList: document.getElementById('paper-ai-ability-list'),
            aiAbilitySelected: document.getElementById('paper-ai-ability-selected'),
            aiMaterialWrap: document.getElementById('paper-ai-material-wrap'),
            aiMaterialInput: document.getElementById('paper-ai-material-input'),
            aiMaterialDropdown: document.getElementById('paper-ai-material-dropdown'),
            aiMaterialSearch: document.getElementById('paper-ai-material-search'),
            aiMaterialCourse: document.getElementById('paper-ai-material-course'),
            aiMaterialList: document.getElementById('paper-ai-material-list'),
            aiMaterialSelected: document.getElementById('paper-ai-material-selected'),
            aiUploadWrap: document.getElementById('paper-ai-upload-wrap'),
            aiUploadInput: document.getElementById('paper-ai-upload-input'),
            aiUploadSelected: document.getElementById('paper-ai-upload-selected'),
            aiAdvancedToggle: document.getElementById('paper-ai-advanced-toggle'),
            aiAdvancedWrap: document.getElementById('paper-ai-advanced-wrap'),
            aiAdvancedTable: document.getElementById('paper-ai-advanced-table'),
            aiDefaultWrap: document.getElementById('paper-ai-default-wrap'),
            aiEssayKWrap: document.getElementById('paper-ai-essay-k-wrap'),
            aiEssayKSelect: document.getElementById('paper-ai-essay-k'),
            aiMsg: document.getElementById('paper-ai-msg'),
            aiConfirm: document.getElementById('paper-ai-generate-confirm'),
            aiBackground: document.getElementById('paper-ai-generate-background'),

            aiReviewModal: document.getElementById('paper-ai-review-modal'),
            aiReviewClose: Array.from(document.querySelectorAll('[data-close-paper-ai-review]')),
            aiReviewTitle: document.getElementById('paper-ai-review-title'),
            aiReviewLoading: document.getElementById('paper-ai-review-loading'),
            aiReviewLoadingText: document.getElementById('paper-ai-review-loading-text'),
            aiReviewMeta: document.getElementById('paper-ai-review-meta'),
            aiReviewList: document.getElementById('paper-ai-review-list'),
            aiReviewLog: document.getElementById('paper-ai-review-log'),
            aiReviewMsg: document.getElementById('paper-ai-review-msg'),
            aiReviewConfirm: document.getElementById('paper-ai-review-confirm'),
            aiReviewRegenerate: document.getElementById('paper-ai-review-regenerate'),

            scoreConfigPanel: document.getElementById('paper-library-score-config-panel'),
            scoreConfigModal: document.getElementById('paper-library-score-config-modal'),
            scoreConfigClose: Array.from(document.querySelectorAll('[data-close-paper-library-score-config]')),

            importModal: document.getElementById('paper-library-import-modal'),
            importClose: Array.from(document.querySelectorAll('[data-close-paper-library-import]')),
            importTabBtns: Array.from(document.querySelectorAll('[data-paper-import-tab]')),
            importManualWrap: document.getElementById('paper-import-manual'),
            importSystemWrap: document.getElementById('paper-import-system'),
            importList: document.getElementById('paper-import-list'),
            importTypeFilter: document.getElementById('paper-import-type-filter'),
            importDiffFilter: document.getElementById('paper-import-diff-filter'),
            importKeyword: document.getElementById('paper-import-keyword'),
            importManualMsg: document.getElementById('paper-import-manual-msg'),
            importSystemMsg: document.getElementById('paper-import-system-msg'),
            importRelaxLog: document.getElementById('paper-import-relax-log'),
            importConfirm: document.getElementById('paper-import-confirm'),
            drawStats: document.getElementById('paper-draw-stats'),

            drawPreviewModal: document.getElementById('paper-library-draw-preview-modal'),
            drawPreviewClose: Array.from(document.querySelectorAll('[data-close-paper-library-draw-preview]')),
            drawPreviewMeta: document.getElementById('paper-draw-preview-meta'),
            drawPreviewRelax: document.getElementById('paper-draw-preview-relax'),
            drawPreviewList: document.getElementById('paper-draw-preview-list'),
            drawPreviewMsg: document.getElementById('paper-draw-preview-msg'),
            drawPreviewConfirm: document.getElementById('paper-draw-preview-confirm'),

            drawEvalRow: document.getElementById('paper-draw-eval-row'),
            drawGroupInput: document.getElementById('paper-draw-group-input'),
            drawGroupDropdown: document.getElementById('paper-draw-group-dropdown'),
            drawGroupSearch: document.getElementById('paper-draw-group-search'),
            drawGroupCols: [
                document.getElementById('paper-draw-group-l1'),
                document.getElementById('paper-draw-group-l2'),
                document.getElementById('paper-draw-group-l3'),
                document.getElementById('paper-draw-group-l4')
            ],

            saveBankModal: document.getElementById('paper-library-savebank-modal'),
            saveBankClose: Array.from(document.querySelectorAll('[data-close-paper-library-savebank]')),
            saveBankSummary: document.getElementById('paper-savebank-summary'),
            saveBankMsg: document.getElementById('paper-savebank-msg'),
            saveBankGroupInput: document.getElementById('paper-savebank-group-input'),
            saveBankGroupDropdown: document.getElementById('paper-savebank-group-dropdown'),
            saveBankGroupCols: [
                document.getElementById('paper-savebank-group-l1'),
                document.getElementById('paper-savebank-group-l2'),
                document.getElementById('paper-savebank-group-l3'),
                document.getElementById('paper-savebank-group-l4')
            ],
            saveBankConfirm: document.getElementById('paper-savebank-confirm')
            ,
            addTypeModal: document.getElementById('paper-library-addtype-modal'),
            addTypeClose: Array.from(document.querySelectorAll('[data-close-paper-library-addtype]')),
            addTypeBtns: Array.from(document.querySelectorAll('[data-paper-addtype]'))
        };
    };

    const setCreateMsg = (text) => {
        const { createMsg } = els();
        if (createMsg) createMsg.textContent = text || '';
    };

    const openCreate = () => {
        const { createModal, createName } = els();
        if (!createModal || !createName) return;
        setCreateMsg('');
        createName.value = '';
        state.createOpen = true;
        createModal.classList.remove('hidden');
        setTimeout(() => createName.focus(), 0);
    };

    const closeCreate = () => {
        const { createModal } = els();
        if (!createModal) return;
        state.createOpen = false;
        createModal.classList.add('hidden');
    };

    const syncSideTabsByPaperType = () => {
        const { editorModal } = els();
        if (!editorModal) return;
        const tabTree = editorModal.querySelector('[data-paper-library-side-tab="tree"]');
        const treePanel = document.getElementById('paper-library-side-tree');
        if (treePanel) treePanel.classList.remove('hidden');
        if (tabTree) tabTree.classList.add('active');
    };

    const openEditor = () => {
        const { editorModal } = els();
        if (!editorModal) return;
        state.editorOpen = true;
        document.body.classList.toggle('paper-type-normal', state.paper?.type === 'normal');
        document.body.classList.toggle('paper-type-evaluation', state.paper?.type === 'evaluation');
        editorModal.classList.remove('hidden');
        renderEditor();
        syncSideTabsByPaperType();
    };

    const closeEditor = () => {
        const { editorModal } = els();
        if (!editorModal) return;
        state.editorOpen = false;
        document.body.classList.remove('paper-type-normal', 'paper-type-evaluation');
        editorModal.classList.add('hidden');
    };

    const getToday = () => {
        try {
            const qb = window.QuestionBankManager;
            if (qb && typeof qb.getToday === 'function') return qb.getToday();
        } catch {
        }
        const d = new Date();
        const yyyy = d.getFullYear();
        const mm = String(d.getMonth() + 1).padStart(2, '0');
        const dd = String(d.getDate()).padStart(2, '0');
        return `${yyyy}-${mm}-${dd}`;
    };

    const isPublished = () => state.paper?.status === 'published';

    const getGroups = () => {
        const qb = window.QuestionBankManager;
        if (qb && Array.isArray(qb.groups)) return qb.groups;
        return [];
    };

    const findGroupPathById = (id) => {
        const target = Number(id);
        if (!Number.isFinite(target)) return null;
        const walk = (nodes, path) => {
            for (const n of (nodes || [])) {
                const next = path.concat(n);
                if (n.id === target) return next;
                if (n.children) {
                    const found = walk(n.children, next);
                    if (found) return found;
                }
            }
            return null;
        };
        return walk(getGroups(), []);
    };

    const collectGroupIdsInclusive = (rootId) => {
        const target = Number(rootId);
        if (!Number.isFinite(target)) return new Set();
        const groups = getGroups();
        let rootNode = null;
        const find = (nodes) => {
            for (const n of (nodes || [])) {
                if (Number(n.id) === target) return n;
                const found = n.children ? find(n.children) : null;
                if (found) return found;
            }
            return null;
        };
        rootNode = find(groups);
        const set = new Set();
        const walk = (node) => {
            if (!node) return;
            set.add(Number(node.id));
            (node.children || []).forEach(walk);
        };
        walk(rootNode);
        return set;
    };

    const setEditorPublishedUi = () => {
        const { editorModal, btnCopy, btnSave, btnPublish } = els();
        const container = editorModal?.querySelector?.('.paper-library-editor');
        if (container) {
            if (isPublished()) container.classList.add('published');
            else container.classList.remove('published');
        }
        if (btnCopy) btnCopy.style.display = isPublished() ? '' : 'none';
        if (btnSave) btnSave.disabled = isPublished();
        if (btnPublish) btnPublish.disabled = isPublished();
    };

    const syncCreateTypeVisibility = () => {
        const { createTypeWrap, createModelRow } = els();
        if (!createTypeWrap || !createModelRow) return;
        const type = createTypeWrap.querySelector('input[name="paper-library-type"]:checked')?.value || 'evaluation';
        createModelRow.style.display = type === 'evaluation' ? '' : 'none';
    };

    const createPaperDraft = (name) => {
        const nm = String(name || '').trim();
        if (!nm) return { ok: false, msg: '请输入试卷名称', paper: null };
        const paper = {
            id: `paper-${Date.now()}`,
            type: 'normal',
            name: nm,
            modelId: '',
            modelLabel: '',
            status: 'draft',
            typeOrder: typeDefs.map(t => t.key),
            questions: [],
            scoring: {
                mode: 'by_type',
                byType: { single: 2, multi: 2, judge: 1, blank: 2, essay: 5 },
                targetTotal: ''
            }
        };
        return { ok: true, paper };
    };

    const openAiModal = () => {
        const { aiModal, aiMsg, aiModeWrap, aiAdvancedToggle, aiEssayKSelect, aiModelSelect, aiMaterialSearch } = els();
        if (!aiModal || !state.paper || isPublished()) return;
        if (aiMsg) aiMsg.textContent = '';
        state.aiConfig = {
            sources: { ability: true, material: false, upload: false },
            order: ['ability', 'material', 'upload'],
            advanced: false,
            essayAbilityCount: 2,
            modelId: '',
            abilityIds: [],
            materialIds: [],
            uploads: [],
        };
        state.aiAbilityDim = '';
        state.aiAbilityOutsideBound = false;
        state.aiMaterialSelectedNode = '__all__';
        state.aiMaterialSearchQ = '';
        state.aiMaterialSelectedIds = [];
        if (aiMaterialSearch) aiMaterialSearch.value = '';
        if (aiAdvancedToggle) aiAdvancedToggle.checked = false;
        if (aiEssayKSelect) aiEssayKSelect.value = '2';
        if (aiModeWrap) {
            Array.from(aiModeWrap.querySelectorAll('input[data-paper-ai-source]')).forEach(el => {
                const v = String(el.value || '');
                el.checked = v === 'ability';
            });
        }
        if (aiModelSelect) {
            const models = getJobModels();
            aiModelSelect.innerHTML = ['<option value="">请选择岗位模型（含版本）...</option>']
                .concat(models.map(m => `<option value="${escapeHtml(m.id)}">${escapeHtml(m.label)}</option>`))
                .join('');
            aiModelSelect.value = state.aiConfig.modelId || '';
        }
        aiModal.classList.remove('hidden');
        renderAiModeUI();
    };

    const closeAiModal = () => {
        const { aiModal } = els();
        if (!aiModal) return;
        aiModal.classList.add('hidden');
    };

    const getAiEnabledSources = () => {
        const { aiModeWrap } = els();
        const keys = ['ability', 'material', 'upload'];
        if (aiModeWrap) {
            const next = { ability: false, material: false, upload: false };
            Array.from(aiModeWrap.querySelectorAll('input[data-paper-ai-source]')).forEach(el => {
                const k = String(el.value || '');
                if (k in next) next[k] = !!el.checked;
            });
            state.aiConfig.sources = next;
        }
        const enabled = keys.filter(k => !!state.aiConfig.sources?.[k]);
        const order = Array.isArray(state.aiConfig.order) ? state.aiConfig.order.slice() : [];
        const normalized = order.filter(k => keys.includes(k));
        keys.forEach(k => { if (!normalized.includes(k)) normalized.push(k); });
        state.aiConfig.order = normalized;
        return enabled;
    };

    const getAiSameSourceFallbackRule = () => {
        const presets = {
            objectiveFirst: {
                material: {
                    essay: ['single', 'judge', 'multi', 'blank'],
                    blank: ['single', 'judge', 'multi'],
                    multi: ['single', 'judge'],
                    judge: ['single', 'multi'],
                    single: ['judge', 'multi']
                },
                upload: {
                    essay: ['single', 'judge', 'multi', 'blank'],
                    blank: ['single', 'judge', 'multi'],
                    multi: ['single', 'judge'],
                    judge: ['single', 'multi'],
                    single: ['judge', 'multi']
                }
            }
        };
        return presets.objectiveFirst;
    };

    const getAiSameSourceTypeChain = (source, baseType) => {
        const src = String(source || '');
        const t = String(baseType || '');
        const rule = getAiSameSourceFallbackRule();
        const list = (rule?.[src]?.[t] || []).map(String).filter(Boolean);
        const uniq = [];
        list.forEach(x => {
            if (x !== t && !uniq.includes(x)) uniq.push(x);
        });
        return [t].concat(uniq);
    };

    const toggleAiAbilityDropdown = (force) => {
        const { aiAbilityDropdown } = els();
        if (!aiAbilityDropdown) return;
        if (!String(state.aiConfig?.modelId || '').trim()) return;
        const hidden = aiAbilityDropdown.classList.contains('hidden');
        const next = typeof force === 'boolean' ? force : hidden;
        if (next) aiAbilityDropdown.classList.remove('hidden');
        else aiAbilityDropdown.classList.add('hidden');
        if (next) renderAiAbilityPicker();
    };

    const renderAiModelPicker = () => {
        const { aiModelSelect } = els();
        if (!aiModelSelect) return;
        const models = getJobModels();
        aiModelSelect.innerHTML = ['<option value="">请选择岗位模型（含版本）...</option>']
            .concat(models.map(m => `<option value="${escapeHtml(m.id)}">${escapeHtml(m.label)}</option>`))
            .join('');
        aiModelSelect.value = String(state.aiConfig?.modelId || '');
    };

    const updateAiAbilityInput = () => {
        const { aiAbilityInput, aiAbilitySelected } = els();
        if (!aiAbilityInput || !aiAbilitySelected) return;
        const modelId = String(state.aiConfig?.modelId || '').trim();
        if (!modelId) {
            aiAbilityInput.value = '';
            aiAbilityInput.placeholder = '请先选择岗位模型...';
            aiAbilitySelected.innerHTML = '';
            return;
        }
        const tree = getAbilityTree(modelId);
        const map = new Map();
        tree.forEach(d => (d.abilities || []).forEach(a => map.set(String(a.id), { dim: d.dim, name: a.name })));
        const ids = (state.aiConfig.abilityIds || []).map(String);
        const names = ids.map(id => map.get(String(id))?.name || String(id)).filter(Boolean);
        aiAbilityInput.value = !names.length ? '' : (names.length === 1 ? names[0] : `已选 ${names.length} 个能力点`);
        aiAbilitySelected.innerHTML = ids.map(id => {
            const info = map.get(String(id));
            const text = `${info?.dim ? `${info.dim} / ` : ''}${info?.name || id}`;
            return `
                <span class="qb-tag">
                    ${escapeHtml(text)}
                    <i class="ri-close-line" style="margin-left: 4px; cursor: pointer" data-paper-ai-ability-remove="${escapeHtml(id)}"></i>
                </span>
            `;
        }).join('');
    };

    const renderAiAbilityPicker = () => {
        const { aiAbilityDim, aiAbilityList, aiAbilityDropdown, aiAbilityInput, aiAbilitySelected } = els();
        const p = state.paper;
        if (!p || !aiAbilityDim || !aiAbilityList) return;
        const modelId = String(state.aiConfig?.modelId || '').trim();
        if (!modelId) {
            if (aiAbilityInput) {
                aiAbilityInput.value = '';
                aiAbilityInput.placeholder = '请先选择岗位模型...';
            }
            if (aiAbilityDropdown) aiAbilityDropdown.classList.add('hidden');
            aiAbilityDim.innerHTML = '<div class="cascading-empty">请先选择岗位模型</div>';
            aiAbilityList.innerHTML = '<div class="cascading-empty">请先选择岗位模型</div>';
            if (aiAbilitySelected) aiAbilitySelected.innerHTML = '';
            return;
        }
        const tree = getAbilityTree(modelId);
        const dims = tree.map(d => d.dim);
        if (!state.aiAbilityDim) state.aiAbilityDim = dims[0] || '';
        const selected = new Set((state.aiConfig.abilityIds || []).map(String));
        aiAbilityDim.innerHTML = dims.map(d => {
            const active = d === state.aiAbilityDim ? 'active' : '';
            return `<div class="cascading-item ${active}" data-paper-ai-dim="${encodeURIComponent(d)}">${escapeHtml(d)}</div>`;
        }).join('');
        const cur = tree.find(d => d.dim === state.aiAbilityDim) || tree[0] || { abilities: [] };
        aiAbilityList.innerHTML = (cur.abilities || []).map(a => {
            const checked = selected.has(String(a.id)) ? 'checked' : '';
            return `<label class="qb-ai-item"><input type="checkbox" value="${escapeHtml(String(a.id))}" ${checked}><span>${escapeHtml(String(a.name || ''))}</span></label>`;
        }).join('');
        Array.from(aiAbilityDim.querySelectorAll('[data-paper-ai-dim]')).forEach(el => {
            el.addEventListener('click', (e) => {
                e.stopPropagation();
                state.aiAbilityDim = decodeURIComponent(el.getAttribute('data-paper-ai-dim') || '');
                renderAiAbilityPicker();
            });
        });
        Array.from(aiAbilityList.querySelectorAll('input[type="checkbox"]')).forEach(cb => {
            cb.addEventListener('change', () => {
                const id = String(cb.value || '');
                const set = new Set((state.aiConfig.abilityIds || []).map(String));
                if (cb.checked) set.add(id);
                else set.delete(id);
                state.aiConfig.abilityIds = Array.from(set);
                updateAiAbilityInput();
                renderAiAdvancedTable();
            });
        });
        updateAiAbilityInput();
    };

    const readAiUploadFiles = () => {
        const { aiUploadInput } = els();
        if (!aiUploadInput) return;
        const files = Array.from(aiUploadInput.files || []);
        state.aiConfig.uploads = files.map((f, i) => ({
            id: `up-${Date.now()}-${i + 1}`,
            name: String(f?.name || ''),
            size: Number(f?.size || 0) || 0,
            type: String(f?.type || ''),
            ok: (Number(f?.size || 0) || 0) > 0
        }));
    };

    const renderAiUploadList = () => {
        const { aiUploadSelected } = els();
        if (!aiUploadSelected) return;
        const list = Array.isArray(state.aiConfig.uploads) ? state.aiConfig.uploads : [];
        aiUploadSelected.innerHTML = list.map(f => `
            <span class="qb-tag">
                ${escapeHtml(String(f?.name || ''))}${f?.ok === false ? '<span style="margin-left:6px;color:rgba(239,68,68,.95);font-weight:900;">解析失败</span>' : ''}
                <i class="ri-close-line" style="margin-left: 4px; cursor: pointer" data-paper-ai-upload-remove="${escapeHtml(String(f?.id || ''))}"></i>
            </span>
        `).join('');
    };

    const renderAiEssayKUI = () => {
        const { aiEssayKWrap } = els();
        if (!aiEssayKWrap) return;
        const enabled = getAiEnabledSources();
        const essayQty = Number(document.getElementById('paper-ai-qty-essay')?.value || 0) || 0;
        const show = !state.aiConfig.advanced && enabled.includes('ability') && essayQty > 0;
        aiEssayKWrap.style.display = show ? '' : 'none';
    };

    const readAiAdvancedCounts = () => {
        const { aiAdvancedTable } = els();
        const types = ['single', 'multi', 'judge', 'blank', 'essay'];
        const out = { material: {}, upload: {}, ability: {} };
        if (!aiAdvancedTable) return out;
        const inputs = Array.from(aiAdvancedTable.querySelectorAll('input[data-paper-ai-adv-row][data-paper-ai-adv-type]'));
        inputs.forEach(el => {
            const row = String(el.getAttribute('data-paper-ai-adv-row') || '');
            const type = String(el.getAttribute('data-paper-ai-adv-type') || '');
            const v = Number(el.value || 0);
            const n = Number.isFinite(v) && v > 0 ? Math.floor(v) : 0;
            if (!types.includes(type)) return;
            if (row === 'material') {
                const mid = String(el.getAttribute('data-paper-ai-adv-material-id') || '').trim();
                if (!mid) return;
                if (!out.material[mid]) out.material[mid] = { single: 0, multi: 0, judge: 0, blank: 0, essay: 0 };
                out.material[mid][type] = n;
            }
            if (row === 'upload') {
                const uid = String(el.getAttribute('data-paper-ai-adv-upload-id') || '').trim();
                if (!uid) return;
                if (!out.upload[uid]) out.upload[uid] = { single: 0, multi: 0, judge: 0, blank: 0, essay: 0 };
                out.upload[uid][type] = n;
            }
            if (row === 'ability') {
                const aid = String(el.getAttribute('data-paper-ai-adv-ability-id') || '').trim();
                if (!aid) return;
                if (!out.ability[aid]) out.ability[aid] = { single: 0, multi: 0, judge: 0, blank: 0, essay: 0 };
                out.ability[aid][type] = n;
            }
        });
        return out;
    };

    const getAiAdvancedTotalQty = () => {
        const c = readAiAdvancedCounts();
        const sumObj = (o) => Object.values(o || {}).reduce((s, n) => s + (Number(n) || 0), 0);
        const sumAbility = Object.values(c.ability || {}).reduce((s, row) => s + sumObj(row), 0);
        const sumMaterial = Object.values(c.material || {}).reduce((s, row) => s + sumObj(row), 0);
        const sumUpload = Object.values(c.upload || {}).reduce((s, row) => s + sumObj(row), 0);
        return sumMaterial + sumUpload + sumAbility;
    };

    const renderAiAdvancedTable = () => {
        const { aiAdvancedTable } = els();
        if (!aiAdvancedTable) return;
        if (!state.aiConfig.advanced) {
            aiAdvancedTable.innerHTML = '';
            return;
        }
        const prev = readAiAdvancedCounts();
        const enabled = getAiEnabledSources();
        const types = [
            ['single', '单选'],
            ['multi', '多选'],
            ['judge', '判断'],
            ['blank', '填空'],
            ['essay', '问答']
        ];
        const abilityEnabled = enabled.includes('ability');
        const materialEnabled = enabled.includes('material');
        const uploadEnabled = enabled.includes('upload');
        const tree = abilityEnabled ? getAbilityTree(String(state.aiConfig?.modelId || '').trim()) : [];
        const map = new Map();
        tree.forEach(d => (d.abilities || []).forEach(a => map.set(String(a.id), `${d.dim ? `${d.dim} / ` : ''}${a.name}`)));
        const abilityIds = abilityEnabled ? (state.aiConfig.abilityIds || []).map(String) : [];
        const materialItems = materialEnabled
            ? getMaterialItems().filter(m => (state.aiConfig.materialIds || []).includes(String(m?.refId || '')))
            : [];
        const uploadItems = uploadEnabled
            ? (Array.isArray(state.aiConfig.uploads) ? state.aiConfig.uploads : []).filter(f => f && f.ok !== false)
            : [];
        const head = `
            <table class="qb-ai-matrix">
                <thead>
                    <tr>
                        <th style="width:240px;text-align:left;">出题依据 / 能力点</th>
                        ${types.map(([, t]) => `<th>${t}</th>`).join('')}
                    </tr>
                </thead>
                <tbody>
        `;
        const row = (label, attrs) => `
            <tr>
                <th style="text-align:left;">${label}</th>
                ${types.map(([k]) => `<td><input type="number" class="form-input" min="0" value="0" ${attrs} data-paper-ai-adv-type="${escapeHtml(k)}"></td>`).join('')}
            </tr>
        `;
        const sourceRows = []
            .concat(materialEnabled
                ? (materialItems.length
                    ? [
                        `<tr><th colspan="${types.length + 1}" style="text-align:left;background:rgba(0,0,0,.02);font-weight:900;">按素材出题</th></tr>`,
                        ...materialItems.map((m, i) => row(
                            `${escapeHtml(getMaterialDisplayPath(m))}${getMaterialDisplayPath(m) ? ' / ' : ''}${escapeHtml(String(m?.name || ''))}`,
                            `data-paper-ai-adv-row="material" data-paper-ai-adv-material-id="${escapeHtml(String(m?.refId || ''))}" data-paper-ai-adv-idx="${i}"`
                        ))
                    ]
                    : [`<tr><td colspan="${types.length + 1}" style="padding:12px;color:rgba(17,17,17,.55);">请先选择素材后再设置按素材题量。</td></tr>`])
                : [])
            .concat(uploadEnabled
                ? (uploadItems.length
                    ? [
                        `<tr><th colspan="${types.length + 1}" style="text-align:left;background:rgba(0,0,0,.02);font-weight:900;">上传材料出题</th></tr>`,
                        ...uploadItems.map((f, i) => row(
                            escapeHtml(String(f?.name || '上传材料')),
                            `data-paper-ai-adv-row="upload" data-paper-ai-adv-upload-id="${escapeHtml(String(f?.id || ''))}" data-paper-ai-adv-idx="${i}"`
                        ))
                    ]
                    : [`<tr><td colspan="${types.length + 1}" style="padding:12px;color:rgba(17,17,17,.55);">请先上传材料后再设置上传材料题量。</td></tr>`])
                : []);
        const abilityRows = abilityEnabled && abilityIds.length
            ? `
                <tr><th colspan="${types.length + 1}" style="text-align:left;background:rgba(0,0,0,.02);">
                    <div style="display:flex;align-items:center;gap:10px;">
                        <div style="font-weight:900;">按能力点出题</div>
                        <button class="btn btn-outline btn-sm" type="button" data-paper-ai-adv-copy>复制第一行到全部</button>
                    </div>
                </th></tr>
                ${abilityIds.map((id, i) => row(`${escapeHtml(map.get(String(id)) || String(id))}`, `data-paper-ai-adv-row="ability" data-paper-ai-adv-ability-id="${escapeHtml(String(id))}" data-paper-ai-adv-idx="${i}"`)).join('')}
            `
            : (abilityEnabled ? `<tr><td colspan="${types.length + 1}" style="padding:12px;color:rgba(17,17,17,.55);">请先选择能力点后再设置按能力点题量。</td></tr>` : '');
        aiAdvancedTable.innerHTML = head + sourceRows.join('') + abilityRows + `
                </tbody>
            </table>
        `;
        const setRow = (rowKey, typeKey, v, ids) => {
            const aid = ids?.aid;
            const mid = ids?.mid;
            const uid = ids?.uid;
            const sel = aid
                ? `input[data-paper-ai-adv-row="${rowKey}"][data-paper-ai-adv-ability-id="${CSS.escape(String(aid))}"][data-paper-ai-adv-type="${typeKey}"]`
                : mid
                    ? `input[data-paper-ai-adv-row="${rowKey}"][data-paper-ai-adv-material-id="${CSS.escape(String(mid))}"][data-paper-ai-adv-type="${typeKey}"]`
                    : uid
                        ? `input[data-paper-ai-adv-row="${rowKey}"][data-paper-ai-adv-upload-id="${CSS.escape(String(uid))}"][data-paper-ai-adv-type="${typeKey}"]`
                        : `input[data-paper-ai-adv-row="${rowKey}"][data-paper-ai-adv-type="${typeKey}"]`;
            const el = aiAdvancedTable.querySelector(sel);
            if (el) el.value = String(Number(v || 0) || 0);
        };
        types.forEach(([t]) => {
            materialItems.forEach((m, idx) => {
                const mid = String(m?.refId || '');
                const legacy = idx === 0 ? (prev.material?.[t] || 0) : 0;
                setRow('material', t, prev.material?.[mid]?.[t] || legacy, { mid });
            });
            uploadItems.forEach((f, idx) => {
                const uid = String(f?.id || '');
                const legacy = idx === 0 ? (prev.upload?.[t] || 0) : 0;
                setRow('upload', t, prev.upload?.[uid]?.[t] || legacy, { uid });
            });
        });
        Object.entries(prev.ability || {}).forEach(([aid, rowObj]) => {
            types.forEach(([t]) => setRow('ability', t, rowObj?.[t] || 0, { aid }));
        });
    };

    const aiAdvCopyFirstRow = () => {
        const { aiAdvancedTable } = els();
        if (!aiAdvancedTable) return;
        const types = ['single', 'multi', 'judge', 'blank', 'essay'];
        const base = {};
        types.forEach(t => {
            const el = aiAdvancedTable.querySelector(`input[data-paper-ai-adv-row="ability"][data-paper-ai-adv-idx="0"][data-paper-ai-adv-type="${t}"]`);
            base[t] = Number(el?.value || 0) || 0;
        });
        const rest = Array.from(aiAdvancedTable.querySelectorAll('input[data-paper-ai-adv-row="ability"][data-paper-ai-adv-idx]')).filter(el => String(el.getAttribute('data-paper-ai-adv-idx')) !== '0');
        rest.forEach(el => {
            const t = String(el.getAttribute('data-paper-ai-adv-type') || '');
            if (t in base) el.value = String(base[t]);
        });
    };

    const renderAiModeUI = () => {
        const { aiAbilityWrap, aiMaterialWrap, aiUploadWrap, aiAdvancedToggle, aiAdvancedWrap, aiDefaultWrap } = els();
        const enabled = getAiEnabledSources();
        state.aiConfig.advanced = Boolean(aiAdvancedToggle?.checked);
        if (aiAbilityWrap) aiAbilityWrap.style.display = enabled.includes('ability') ? '' : 'none';
        if (aiMaterialWrap) aiMaterialWrap.style.display = enabled.includes('material') ? '' : 'none';
        if (aiUploadWrap) aiUploadWrap.style.display = enabled.includes('upload') ? '' : 'none';
        if (aiAdvancedWrap) aiAdvancedWrap.style.display = state.aiConfig.advanced ? '' : 'none';
        if (aiDefaultWrap) aiDefaultWrap.style.display = state.aiConfig.advanced ? 'none' : '';
        renderAiEssayKUI();
        if (enabled.includes('ability')) {
            renderAiModelPicker();
            renderAiAbilityPicker();
        }
        if (enabled.includes('material')) renderAiMaterialPicker();
        if (enabled.includes('upload')) renderAiUploadList();
        renderAiAdvancedTable();
    };

    const openImportModal = () => {
        const { importModal } = els();
        if (!importModal || !state.paper || isPublished()) return;
        state.importTab = 'manual';
        state.importSelectedIds = new Set();
        importModal.classList.remove('hidden');
        switchImportTab('manual');
        renderImportList();
        renderDrawPickers();
    };

    const closeImportModal = () => {
        const { importModal } = els();
        if (!importModal) return;
        importModal.classList.add('hidden');
    };

    const openSaveBankModal = (after) => {
        const { saveBankModal, saveBankMsg } = els();
        if (!saveBankModal || !state.paper) return;
        state.pendingAfterSave = typeof after === 'function' ? after : null;
        if (saveBankMsg) saveBankMsg.textContent = '';
        state.saveBankGroupPath = [];
        state.saveBankGroupId = null;
        const baseGroup = window.QuestionBankManager?.currentGroup || null;
        const path = baseGroup ? findGroupPathById(baseGroup) : null;
        if (path && path.length) {
            state.saveBankGroupPath = path;
            state.saveBankGroupId = path[path.length - 1].id;
        }
        syncSaveBankGroupInput();
        renderSaveBankSummary();
        renderSaveBankGroupCascader();
        saveBankModal.classList.remove('hidden');
    };

    const closeSaveBankModal = () => {
        const { saveBankModal } = els();
        if (!saveBankModal) return;
        saveBankModal.classList.add('hidden');
        if (state.pendingAfterSave) {
            const fn = state.pendingAfterSave;
            state.pendingAfterSave = null;
            fn();
        }
    };

    const openAddTypeModal = () => {
        const { addTypeModal } = els();
        if (!addTypeModal || !state.paper || isPublished()) return;
        addTypeModal.classList.remove('hidden');
    };

    const closeAddTypeModal = () => {
        const { addTypeModal } = els();
        if (!addTypeModal) return;
        addTypeModal.classList.add('hidden');
    };

    const getBankQuestions = () => {
        const qb = window.QuestionBankManager;
        if (qb && Array.isArray(qb.questions)) return qb.questions;
        return [];
    };

    const getTypeLabel = (t) => typeDefs.find(x => x.key === t)?.label || t;

    const getDifficultyLabel = (d) => {
        const map = { easy: '简单', medium: '中等', hard: '难', veryhard: '较难' };
        return map[String(d || '')] || String(d || '-');
    };

    const getPaperAnswerDisplay = (q) => {
        if (!q) return '—';
        const type = String(q.type || '');
        const v = (() => {
            if (type === 'blank') {
                const list = Array.isArray(q.blankAnswers) ? q.blankAnswers : [];
                return list.length ? list.join('|') : '';
            }
            if (type === 'essay') {
                return String(q.refAnswer || '').trim();
            }
            return q.answer;
        })();
        const tmp = { answer: v };
        const text = window.ScoringEngine?.getQuestionAnswerDisplay?.(tmp);
        return String(text || '').trim() || '—';
    };

    const normalizeFingerprintText = (v) => {
        return String(v ?? '')
            .replace(/\r\n/g, '\n')
            .replace(/\r/g, '\n')
            .replace(/[ \t]+/g, ' ')
            .replace(/\n{3,}/g, '\n\n')
            .trim();
    };

    const hashFnv1a = (s) => {
        let h = 2166136261;
        const str = String(s ?? '');
        for (let i = 0; i < str.length; i += 1) {
            h ^= str.charCodeAt(i);
            h = Math.imul(h, 16777619);
        }
        return (h >>> 0).toString(16);
    };

    const normalizeAnswerForFingerprint = (answer) => {
        if (answer === true) return 'T';
        if (answer === false) return 'F';
        if (Array.isArray(answer)) return answer.map(a => String(a).trim()).filter(Boolean).sort().join(',');
        const s = String(answer ?? '').trim();
        return s || '';
    };

    const fingerprintPaperQuestion = (q) => {
        const type = String(q?.type || '').trim();
        const stem = normalizeFingerprintText(q?.stem || '');
        const analysis = normalizeFingerprintText(q?.analysis || '');
        const payload = [
            `t=${type}`,
            `stem=${stem}`,
            `analysis=${analysis}`
        ].join('§');
        return hashFnv1a(payload);
    };

    const fingerprintBankQuestion = (q) => {
        const type = String(q?.type || '').trim();
        const stem = normalizeFingerprintText(q?.fullContent || q?.content || '');
        const analysis = normalizeFingerprintText(q?.analysis || '');
        const payload = [
            `t=${type}`,
            `stem=${stem}`,
            `analysis=${analysis}`
        ].join('§');
        return hashFnv1a(payload);
    };

    const normalizeWeights = (w) => {
        const keys = ['easy', 'medium', 'hard', 'veryhard'];
        const sum = keys.reduce((s, k) => s + (Number(w[k]) || 0), 0);
        if (sum <= 0) return { sum: 0, keys, weights: keys.reduce((o, k) => (o[k] = 0, o), {}) };
        const weights = {};
        keys.forEach(k => weights[k] = (Number(w[k]) || 0) / sum);
        return { sum, keys, weights };
    };

    const expandPlan = (qty, ratio) => {
        const diffKeys = ['easy', 'medium', 'hard', 'veryhard'];
        const out = [];
        const { sum } = normalizeWeights(ratio);
        const weightSum = sum || 1;
        typeDefs.forEach(t => {
            const total = Number(qty[t.key]) || 0;
            if (total <= 0) return;
            const raw = diffKeys.map(k => (total * (Number(ratio[k]) || 0)) / weightSum);
            const floors = raw.map(Math.floor);
            let left = total - floors.reduce((s, n) => s + n, 0);
            const remainders = raw.map((v, i) => ({ i, rem: v - floors[i] })).sort((a, b) => b.rem - a.rem);
            for (let i = 0; i < left; i += 1) floors[remainders[i]?.i ?? 0] += 1;
            diffKeys.forEach((k, i) => {
                for (let c = 0; c < floors[i]; c += 1) out.push({ type: t.key, difficulty: k });
            });
        });
        return out;
    };

    const markModifiedIfImported = (q) => {
        if (!q) return;
        if (q.source === 'bank') q.modified = true;
    };

    const cloneDeep = (obj) => JSON.parse(JSON.stringify(obj));

    const loadPaperLibraryPaperMap = () => {
        try {
            const raw = sessionStorage.getItem('paperLibraryPaperMap');
            if (!raw) return {};
            const parsed = JSON.parse(raw);
            return parsed && typeof parsed === 'object' ? parsed : {};
        } catch {
            return {};
        }
    };

    const persistPaperLibraryPaperMap = (map) => {
        try {
            sessionStorage.setItem('paperLibraryPaperMap', JSON.stringify(map || {}));
        } catch {
        }
    };

    const upsertPaperToStore = (paper) => {
        if (!paper || !paper.id) return;
        try {
            const map = loadPaperLibraryPaperMap();
            map[String(paper.id)] = paper;
            persistPaperLibraryPaperMap(map);
        } catch {
        }
    };

    const loadAssessmentsStore = () => {
        try {
            const raw = sessionStorage.getItem('amDemoAssessments');
            if (!raw) return [];
            const parsed = JSON.parse(raw);
            return Array.isArray(parsed) ? parsed : [];
        } catch {
            return [];
        }
    };

    const saveAssessmentsStore = (items) => {
        try { sessionStorage.setItem('amDemoAssessments', JSON.stringify(items || [])); } catch { }
        try { window.dispatchEvent(new Event('amStoreUpdated')); } catch { }
    };

    const fmtYmd = (d) => {
        const x = d instanceof Date ? d : new Date(d);
        if (Number.isNaN(x.getTime())) return '--';
        return `${x.getFullYear()}-${pad2(x.getMonth() + 1)}-${pad2(x.getDate())}`;
    };
    const fmtNow = () => {
        const d = new Date();
        return `${d.getFullYear()}-${pad2(d.getMonth() + 1)}-${pad2(d.getDate())} ${pad2(d.getHours())}:${pad2(d.getMinutes())}`;
    };

    const buildDefaultPeople = () => ([
        { id: 'stu-001', name: '张三', className: '计应2301' },
        { id: 'stu-002', name: '李四', className: '计应2301' },
        { id: 'stu-003', name: '王五', className: '计应2302' },
        { id: 'stu-004', name: '赵六', className: '计应2302' }
    ]);

    const hasSubjectiveQuestions = (paper) => {
        const p = paper || {};
        const tmPaper = window.QuestionSchemaAdapter?.paperToMarkingPaper?.(p) || null;
        const list = Array.isArray(tmPaper?.questions) ? tmPaper.questions : [];
        return list.some(q => !['single', 'multi', 'judge', 'blank'].includes(String(q?.type || '')));
    };

    const upsertPaperToBackend = async (paper) => {
        const p = paper || {};
        if (!p.id) return;
        const tmPaper = window.QuestionSchemaAdapter?.paperToMarkingPaper?.(p) || null;
        // 试卷库分组/文件夹归属：由列表页或调用方写入 paper.groupId/paper.folderId 后一并落库（需求文档 3.4）
        await apiRequest('/api/papers/upsert', {
            method: 'POST',
            body: JSON.stringify({
                id: String(p.id),
                name: String(p.name || ''),
                type: String(p.type || ''),
                status: String(p.status || 'draft'),
                groupId: p.groupId == null ? undefined : Number(p.groupId),
                folderId: p.folderId == null ? null : String(p.folderId || ''),
                paper: p,
                markingPaper: tmPaper
            })
        });
    };

    const upsertAssessmentFromPaper = async (paper) => {
        const p = paper;
        if (!p || !p.id) return;
        const items = loadAssessmentsStore();
        const id = `am-paper-${String(p.id)}`;
        const idx = items.findIndex(x => String(x?.id || '') === id);
        const existing = idx >= 0 ? items[idx] : null;

        const tmPaper = window.QuestionSchemaAdapter?.paperToMarkingPaper?.(p) || { id: String(p.id), name: String(p.name || ''), type: p.type === 'evaluation' ? 'evaluation' : 'normal', questions: [] };
        const needMarking = hasSubjectiveQuestions(p);
        const now = Date.now();
        const startAt = `${fmtYmd(new Date(now))} 08:00`;
        const endAt = `${fmtYmd(new Date(now + 3 * 86400000))} 23:59`;

        const fallbackPeople = buildDefaultPeople().map(x => ({ ...x, status: 'submitted' }));
        const people = Array.isArray(existing?.people) && existing.people.length
            ? existing.people.map(x => ({ ...x, status: x.status || 'submitted' }))
            : fallbackPeople;

        const type = p.type === 'evaluation' ? 'job' : 'regular';
        const modelName = String(p.modelLabel || p.modelName || '').trim();
        const name = modelName ? `${modelName}·${String(p.name || '').trim()}` : String(p.name || '').trim();
        const keepCompleted = existing?.markingCompleted === true && existing?.needMarking === true;
        const next = {
            ...(existing || {}),
            id,
            name: name || '试卷批阅任务',
            type,
            required: true,
            runStatus: keepCompleted ? 'ended' : (needMarking ? 'marking' : 'ended'),
            scoreStatus: String(existing?.scoreStatus || 'unpublished') === 'published' ? 'published' : 'unpublished',
            status: keepCompleted ? 'ended' : (needMarking ? 'marking' : 'ended'),
            startAt,
            endAt,
            maxAttempts: 1,
            attemptStrategy: 'last',
            content: { testType: type, testId: String(p.id), testName: String(p.name || '') },
            needMarking,
            markingCompleted: keepCompleted ? true : (needMarking ? false : true),
            createdAt: existing?.createdAt || fmtNow(),
            people,
            tmPaper
        };

        const nextItems = items.slice();
        if (idx >= 0) nextItems[idx] = next;
        else nextItems.unshift(next);
        saveAssessmentsStore(nextItems);

        try {
            await apiRequest('/api/papers/upsert', {
                method: 'POST',
                body: JSON.stringify({
                    id: String(p.id),
                    name: String(p.name || ''),
                    type: String(tmPaper.type || (p.type === 'evaluation' ? 'evaluation' : 'normal')),
                    status: String(p.status || 'published'),
                    paper: p,
                    markingPaper: tmPaper
                })
            });
            await apiRequest('/api/assessments/upsert', {
                method: 'POST',
                body: JSON.stringify({
                    id: String(next.id),
                    name: String(next.name || ''),
                    type: String(next.type || ''),
                    required: Boolean(next.required),
                    scope: 'class',
                    status: String(next.status || 'draft'),
                    testType: String(next.content?.testType || ''),
                    testId: String(next.content?.testId || ''),
                    testName: String(next.content?.testName || ''),
                    startAt: String(next.startAt || ''),
                    endAt: String(next.endAt || ''),
                    needMarking: Boolean(next.needMarking),
                    participants: next.people || [],
                    raw: next
                })
            });
        } catch (e) {
            window.UiDialog?.toast?.(`同步到后端失败：${e?.message || e}`, { type: 'error' });
        }
    };

    const flattenAbilities = (modelId) => {
        const tree = getAbilityTree(modelId);
        const out = [];
        (tree || []).forEach(d => {
            (d.abilities || []).forEach(a => {
                out.push({
                    abilityId: String(a.id),
                    abilityDim: String(d.dim || ''),
                    abilityName: String(a.name || '')
                });
            });
        });
        return out;
    };

    const loadModelRowsMap = () => {
        try {
            const raw = sessionStorage.getItem('modelManagementModelRows');
            if (!raw) return {};
            const parsed = JSON.parse(raw);
            return parsed && typeof parsed === 'object' ? parsed : {};
        } catch {
            return {};
        }
    };

    const getModelRows = (modelId) => {
        const map = loadModelRowsMap();
        const rows = map && map[String(modelId)];
        return Array.isArray(rows) ? rows : [];
    };

    const loadAiTaskSettingsMap = () => {
        try {
            const raw = sessionStorage.getItem('paperAiTaskSettingsMap');
            if (!raw) return {};
            const parsed = JSON.parse(raw);
            return parsed && typeof parsed === 'object' ? parsed : {};
        } catch {
            return {};
        }
    };

    const persistAiTaskSettingsMap = (modelId, tasks) => {
        const mid = String(modelId || '');
        if (!mid) return;
        const map = loadAiTaskSettingsMap();
        const next = {};
        (tasks || []).forEach(t => {
            next[String(t.abilityId)] = {
                selected: Boolean(t.selected),
                qty: t.qty || {},
                ratio: t.ratio || {},
                requirement: String(t.requirement || '')
            };
        });
        map[mid] = next;
        try {
            sessionStorage.setItem('paperAiTaskSettingsMap', JSON.stringify(map));
        } catch {
        }
    };

    const ensureAiTasks = () => {
        const p = state.paper;
        if (!p || p.type !== 'evaluation') return;
        const rows = getModelRows(p.modelId);
        const abilities = rows.length
            ? rows.map(r => ({
                abilityId: String(String(r.abilityId || '').trim() || `${String(r.dim || '').trim()}::${String(r.name || '').trim()}`),
                abilityDim: String(r.dim || '').trim(),
                abilityName: String(r.name || '').trim(),
                ai: Number(r.ai) || 0,
                manual: Number(r.manual) || 0,
                active: r.active !== false,
                is_security: r.is_security === true
            })).filter(a => a.abilityDim && a.abilityName)
            : flattenAbilities(p.modelId).map(a => ({ ...a, ai: 0, manual: 0, active: true, is_security: false }));

        const savedMap = loadAiTaskSettingsMap();
        const saved = savedMap[String(p.modelId)] || {};

        state.aiTasks = abilities.map(a => {
            const old = saved[String(a.abilityId)] || null;
            return {
                abilityId: a.abilityId,
                abilityDim: a.abilityDim,
                abilityName: a.abilityName,
                ai: a.ai,
                manual: a.manual,
                active: a.active,
                is_security: a.is_security,
                selected: Boolean(old?.selected) && a.active,
                qty: { single: 0, multi: 0, judge: 0, blank: 0, essay: 0, ...(old?.qty || {}) },
                ratio: { easy: 0, medium: 0, hard: 0, veryhard: 0, ...(old?.ratio || {}) },
                requirement: String(old?.requirement || '')
            };
        });
    };

    const getTaskRatio = (task) => {
        const r = task?.ratio || {};
        const sum = ['easy', 'medium', 'hard', 'veryhard'].reduce((s, k) => s + (Number(r[k]) || 0), 0);
        if (sum > 0) return { ...r };
        return { easy: 0, medium: 100, hard: 0, veryhard: 0 };
    };

    const resetAiBatchTimers = () => {
    };

    const openAiReviewModal = () => {
        const { aiReviewModal, aiReviewMsg } = els();
        if (!aiReviewModal) return;
        if (aiReviewMsg) aiReviewMsg.textContent = '';
        aiReviewModal.classList.remove('hidden');
    };

    const closeAiReviewModal = () => {
        const { aiReviewModal } = els();
        if (!aiReviewModal) return;
        aiReviewModal.classList.add('hidden');
        resetAiBatchTimers();
        state.aiBatch = null;
        state.aiNormalReview = null;
    };

    const openDrawPreviewModal = () => {
        const { drawPreviewModal, drawPreviewMsg } = els();
        if (!drawPreviewModal) return;
        if (drawPreviewMsg) drawPreviewMsg.textContent = '';
        drawPreviewModal.classList.remove('hidden');
    };

    const closeDrawPreviewModal = () => {
        const { drawPreviewModal } = els();
        if (!drawPreviewModal) return;
        drawPreviewModal.classList.add('hidden');
        state.drawPreview = null;
    };

    const renderDrawPreview = () => {
        const { drawPreviewMeta, drawPreviewRelax, drawPreviewList, drawPreviewMsg, drawPreviewConfirm } = els();
        const p = state.paper;
        const dp = state.drawPreview;
        if (!p || !dp || !drawPreviewList) return;
        const list = dp.preview || [];
        const total = list.length;
        const typeCount = {};
        const diffCount = {};
        list.forEach(q => {
            typeCount[q.type] = (typeCount[q.type] || 0) + 1;
            diffCount[q.difficulty] = (diffCount[q.difficulty] || 0) + 1;
        });
        const typeText = Object.keys(typeCount).map(k => `${getTypeLabel(k)} ${typeCount[k]}`).join('，') || '—';
        const diffOrder = ['easy', 'medium', 'hard', 'veryhard'];
        const diffText = diffOrder.map(k => `${getDifficultyLabel(k)} ${diffCount[k] || 0}`).join('，');
        if (drawPreviewMeta) {
            drawPreviewMeta.innerHTML = `
                <div><span class="k">本次题量</span>${total}</div>
                <div><span class="k">题型分布</span>${escapeHtml(typeText)}</div>
                <div><span class="k">难度分布</span>${escapeHtml(diffText)}</div>
            `;
        }
        if (drawPreviewRelax) drawPreviewRelax.textContent = String(dp.relaxLog || '');
        if (drawPreviewMsg) drawPreviewMsg.textContent = String(dp.message || '');
        if (drawPreviewConfirm) drawPreviewConfirm.disabled = total <= 0;
        drawPreviewList.innerHTML = list.map((q, i) => {
            const stem = String(q.stem || '').trim() || '—';
            const opts = Array.isArray(q.options) ? q.options.map(o => `${o.label}. ${o.text}`).join('\n') : '';
            const ans = getPaperAnswerDisplay(q);
            const tagText = p.type === 'evaluation' ? `${q.tagDim || ''}${q.tagDim ? ' / ' : ''}${q.tagName || ''}` : '';
            const materialText = (q.materials || []).map(m => `${m.course ? `${m.course} / ` : ''}${m.name || ''}`).filter(Boolean).join('，');
            const body = [stem, opts ? `\n${opts}` : '', `\n答案：${ans}`, q.analysis ? `\n解析：${String(q.analysis).trim()}` : ''].join('');
            const fieldHtml = `
                <div class="paper-ai-review-fields">
                    <div><span class="k">能力点关联</span>${escapeHtml(tagText || '—')}</div>
                    <div><span class="k">素材关联</span>${escapeHtml(materialText || '—')}</div>
                </div>
            `;
            return `
                <div class="paper-ai-review-item" data-draw-idx="${i}">
                    <div class="paper-ai-review-item-head">
                        <div class="paper-ai-review-item-title">第 ${i + 1} 题</div>
                        <div class="paper-ai-review-item-right">
                            <div class="paper-ai-review-item-tags">${escapeHtml(getTypeLabel(q.type))} / ${escapeHtml(getDifficultyLabel(q.difficulty))}${tagText ? ` / ${escapeHtml(tagText)}` : ''}</div>
                            <div class="paper-ai-review-item-actions">
                                <button class="btn btn-outline btn-sm" type="button" data-draw-action="del" data-draw-idx="${i}">删除</button>
                            </div>
                        </div>
                    </div>
                    <div class="paper-ai-review-item-body">${escapeHtml(body)}</div>
                    ${fieldHtml}
                </div>
            `;
        }).join('');
    };

    const renderAiReview = () => {
        const { aiReviewTitle, aiReviewLoading, aiReviewLoadingText, aiReviewMeta, aiReviewList, aiReviewLog, aiReviewConfirm, aiReviewRegenerate, aiReviewMsg } = els();
        const b = state.aiBatch;
        const n = state.aiNormalReview;
        if (!b && !n) return;

        if (b) {
        const task = b.queue[b.index] || null;
        if (aiReviewTitle) {
            const name = task ? `${task.abilityDim} / ${task.abilityName}` : '';
            aiReviewTitle.textContent = name ? `题目生成确认：${name}` : '题目生成确认';
        }
        if (aiReviewMsg) aiReviewMsg.textContent = b.message || '';
        if (aiReviewLoading) {
            if (b.status === 'generating' || b.status === 'committing') aiReviewLoading.classList.remove('hidden');
            else aiReviewLoading.classList.add('hidden');
        }
        if (aiReviewLoadingText) {
            if (b.status === 'generating') aiReviewLoadingText.textContent = '生成中，请稍候…';
            if (b.status === 'committing') aiReviewLoadingText.textContent = '正在写入试卷...';
        }
        if (!task) return;

        const total = b.preview?.length || 0;
        const typeCount = {};
        const diffCount = {};
        (b.preview || []).forEach(q => {
            typeCount[q.type] = (typeCount[q.type] || 0) + 1;
            diffCount[q.difficulty] = (diffCount[q.difficulty] || 0) + 1;
        });
        const typeText = Object.keys(typeCount).map(k => `${getTypeLabel(k)} ${typeCount[k]}`).join('，') || '—';
        const diffOrder = ['easy', 'medium', 'hard', 'veryhard'];
        const diffText = diffOrder
            .map(k => `${getDifficultyLabel(k)} ${diffCount[k] || 0}`)
            .join('，');
        if (aiReviewMeta) {
            aiReviewMeta.innerHTML = `
                <div><span class="k">当前进度</span>${b.index + 1}/${b.queue.length}</div>
                <div><span class="k">本次题量</span>${total}</div>
                <div><span class="k">题型分布</span>${escapeHtml(typeText)}</div>
                <div><span class="k">难度分布</span>${escapeHtml(diffText)}</div>
            `;
        }
        if (aiReviewList) {
            aiReviewList.innerHTML = (b.preview || []).map((q, i) => {
                const stem = String(q.stem || '').trim() || '—';
                const opts = Array.isArray(q.options) ? q.options.map(o => `${o.label}. ${o.text}`).join('\n') : '';
                const ans = getPaperAnswerDisplay(q);
                const body = [stem, opts ? `\n${opts}` : '', `\n答案：${ans}`, q.analysis ? `\n解析：${String(q.analysis).trim()}` : ''].join('');
                const tagText = `${q.tagDim || ''}${q.tagDim ? ' / ' : ''}${q.tagName || ''}`.trim();
                const materialText = (q.materials || []).map(m => `${m.course ? `${m.course} / ` : ''}${m.name || ''}`).filter(Boolean).join('，');
                const fieldHtml = `
                    <div class="paper-ai-review-fields">
                        <div><span class="k">能力点关联</span>${escapeHtml(tagText || '—')}</div>
                        <div><span class="k">素材关联</span>${escapeHtml(materialText || '—')}</div>
                    </div>
                `;
                const actDisabled = (b.status !== 'awaiting' || b.actionLock) ? 'disabled' : '';
                return `
                    <div class="paper-ai-review-item" data-ai-batch-idx="${i}">
                        <div class="paper-ai-review-item-head">
                            <div class="paper-ai-review-item-title">第 ${i + 1} 题</div>
                            <div class="paper-ai-review-item-right">
                                <div class="paper-ai-review-item-tags">${escapeHtml(getTypeLabel(q.type))} / ${escapeHtml(getDifficultyLabel(q.difficulty))}</div>
                                <div class="paper-ai-review-item-actions">
                                    <button class="btn btn-outline btn-sm" type="button" data-ai-batch-action="regen" data-ai-batch-idx="${i}" ${actDisabled}>重生成</button>
                                    <button class="btn btn-outline btn-sm" type="button" data-ai-batch-action="del" data-ai-batch-idx="${i}" ${actDisabled}>删除</button>
                                </div>
                            </div>
                        </div>
                        <div class="paper-ai-review-item-body">${escapeHtml(body)}</div>
                        ${fieldHtml}
                    </div>
                `;
            }).join('');
        }
        if (aiReviewLog) {
            const text = (b.logs || []).slice(-6).join('\n');
            aiReviewLog.textContent = text;
        }
        const awaiting = b.status === 'awaiting';
        if (aiReviewConfirm) aiReviewConfirm.disabled = !awaiting || b.actionLock || total <= 0;
        if (aiReviewRegenerate) aiReviewRegenerate.disabled = !awaiting || b.actionLock || total <= 0;
        if (aiReviewRegenerate) aiReviewRegenerate.textContent = '重新生成该能力点题目';
        if (aiReviewConfirm) aiReviewConfirm.textContent = '确认写入试卷';
        return;
        }

        if (n) {
            if (aiReviewTitle) aiReviewTitle.textContent = '题目生成预览';
            if (aiReviewMsg) aiReviewMsg.textContent = n.message || '';
            if (aiReviewLoading) {
                if (n.status === 'generating' || n.status === 'committing') aiReviewLoading.classList.remove('hidden');
                else aiReviewLoading.classList.add('hidden');
            }
            if (aiReviewLoadingText) {
                if (n.status === 'generating') aiReviewLoadingText.textContent = '生成中，请稍候…';
                if (n.status === 'committing') aiReviewLoadingText.textContent = '正在写入试卷...';
            }

            const total = n.preview?.length || 0;
            const typeCount = {};
            const diffCount = {};
            (n.preview || []).forEach(q => {
                typeCount[q.type] = (typeCount[q.type] || 0) + 1;
                diffCount[q.difficulty] = (diffCount[q.difficulty] || 0) + 1;
            });
            const typeText = Object.keys(typeCount).map(k => `${getTypeLabel(k)} ${typeCount[k]}`).join('，') || '—';
            const diffOrder = ['easy', 'medium', 'hard', 'veryhard'];
            const diffText = diffOrder
                .map(k => `${getDifficultyLabel(k)} ${diffCount[k] || 0}`)
                .join('，');
            if (aiReviewMeta) {
                const sum = n.summary || {};
                const basisCount = sum?.countsByBasis || {};
                const basisText = ['ability', 'material', 'upload']
                    .filter(k => Number(basisCount?.[k] || 0) > 0)
                    .map(k => `${{ ability: '能力点', material: '素材', upload: '上传材料' }[k] || k} ${Number(basisCount[k] || 0)}`)
                    .join('，') || '—';
                aiReviewMeta.innerHTML = `
                    <div><span class="k">本次题量</span>${total}</div>
                    <div><span class="k">题型分布</span>${escapeHtml(typeText)}</div>
                    <div><span class="k">难度分布</span>${escapeHtml(diffText)}</div>
                    <div><span class="k">来源命中</span>${escapeHtml(basisText)}</div>
                `;
            }
            if (aiReviewList) {
                aiReviewList.innerHTML = (n.preview || []).map((q, i) => {
                    const stem = String(q.stem || '').trim() || '—';
                    const opts = Array.isArray(q.options) ? q.options.map(o => `${o.label}. ${o.text}`).join('\n') : '';
                    const ans = getPaperAnswerDisplay(q);
                    const body = [stem, opts ? `\n${opts}` : '', `\n答案：${ans}`, q.analysis ? `\n解析：${String(q.analysis).trim()}` : ''].join('');
                    const abilityNames = Array.isArray(q.aiAbilityNames) ? q.aiAbilityNames.map(String).filter(Boolean) : [];
                    const tagText = abilityNames.length ? abilityNames.join('、') : `${q.tagDim || ''}${q.tagDim ? ' / ' : ''}${q.tagName || ''}`.trim();
                    const materialText = (q.materials || []).map(m => `${m.course ? `${m.course} / ` : ''}${m.name || ''}`).filter(Boolean).join('，');
                    const basisLabel = String(q.aiBasisLabel || '');
                    const replacedText = q.aiTypeReplacedFrom && q.aiTypeReplacedTo
                        ? `已替换：${getTypeLabel(q.aiTypeReplacedFrom)}→${getTypeLabel(q.aiTypeReplacedTo)}`
                        : '';
                    const abilityIds = Array.isArray(q.aiAbilityIds) ? q.aiAbilityIds.map(String).filter(Boolean) : [];
                    const canAddAbility = String(q.aiBasis || '') === 'ability' && String(q.type) === 'essay' && abilityIds.length < 3;
                    const canPickAbility = String(q.aiBasis || '') === 'ability' && String(q.type) !== 'essay' && abilityIds.length === 0;
                    const abilityChipHtml = String(q.aiBasis || '') === 'ability'
                        ? `
                            <div class="qb-ai-selected" style="margin-top:8px;">
                                ${abilityIds.map((id, j) => `
                                    <span class="qb-tag">
                                        ${escapeHtml(abilityNames[j] || id)}
                                        <i class="ri-close-line" style="margin-left: 4px; cursor: pointer" data-ai-review-ability-remove="${escapeHtml(encodeURIComponent(id))}" data-ai-review-idx="${i}"></i>
                                    </span>
                                `).join('')}
                                ${canAddAbility ? `<button class="btn btn-outline btn-sm" type="button" data-ai-review-ability-add data-ai-review-idx="${i}">新增能力点</button>` : ''}
                                ${canPickAbility ? `<button class="btn btn-outline btn-sm" type="button" data-ai-review-ability-pick data-ai-review-idx="${i}">选择能力点</button>` : ''}
                            </div>
                        `
                        : '';
                    const fieldHtml = `
                        <div class="paper-ai-review-fields">
                            <div><span class="k">出题依据</span>${escapeHtml(basisLabel || '—')}</div>
                            <div><span class="k">题型替换</span>${escapeHtml(replacedText || '—')}</div>
                            <div><span class="k">能力点关联</span>${escapeHtml(tagText || '—')}</div>
                            <div><span class="k">素材关联</span>${escapeHtml(materialText || '—')}</div>
                        </div>
                    `;
                    const actDisabled = (n.status !== 'awaiting' || n.actionLock) ? 'disabled' : '';
                    return `
                        <div class="paper-ai-review-item" data-ai-normal-idx="${i}">
                            <div class="paper-ai-review-item-head">
                                <div class="paper-ai-review-item-title">第 ${i + 1} 题</div>
                                <div class="paper-ai-review-item-right">
                                    <div class="paper-ai-review-item-tags">${escapeHtml(getTypeLabel(q.type))} / ${escapeHtml(getDifficultyLabel(q.difficulty))}${basisLabel ? ` / ${escapeHtml(basisLabel)}` : ''}${replacedText ? ` / ${escapeHtml(replacedText)}` : ''}</div>
                                    <div class="paper-ai-review-item-actions">
                                        <button class="btn btn-outline btn-sm" type="button" data-ai-normal-action="regen" data-ai-normal-idx="${i}" ${actDisabled}>重生成</button>
                                        <button class="btn btn-outline btn-sm" type="button" data-ai-normal-action="del" data-ai-normal-idx="${i}" ${actDisabled}>删除</button>
                                    </div>
                                </div>
                            </div>
                            <div class="paper-ai-review-item-body">${escapeHtml(body)}</div>
                            ${fieldHtml}
                            ${abilityChipHtml}
                        </div>
                    `;
                }).join('');
            }
            if (aiReviewLog) {
                const text = (n.logs || []).slice(-6).join('\n');
                aiReviewLog.textContent = text;
            }
            const awaiting = n.status === 'awaiting';
            if (aiReviewConfirm) aiReviewConfirm.disabled = !awaiting || n.actionLock || total <= 0;
            if (aiReviewRegenerate) aiReviewRegenerate.disabled = !awaiting || n.actionLock || total <= 0;
            if (aiReviewRegenerate) aiReviewRegenerate.textContent = '全部重新生成';
            if (aiReviewConfirm) aiReviewConfirm.textContent = '确认写入试卷';
        }
    };

    const generateQuestionsForTask = (task) => {
        const p = state.paper;
        if (!p) return Promise.resolve([]);
        const plan = expandPlan(task.qty || {}, getTaskRatio(task));
        const ability = { id: task.abilityId, dim: task.abilityDim || '', name: task.abilityName || '' };
        const qs = plan.map(slot => {
            const q = makePaperAiQuestion({ type: slot.type, difficulty: slot.difficulty, ability, material: null });
            q.taskAbilityId = task.abilityId;
            q.requirement = task.requirement || '';
            q.__aiBatchSlot = { type: slot.type, difficulty: slot.difficulty };
            const defaultScore = p.scoring.byType[slot.type];
            q.score = Number.isFinite(Number(defaultScore)) ? Number(defaultScore) : 0;
            return q;
        });
        return new Promise(resolve => {
            window.setTimeout(() => resolve(qs), 1200);
        });
    };

    const startAiTaskGeneration = () => {
        const b = state.aiBatch;
        if (!b) return;
        const task = b.queue[b.index];
        if (!task) return;
        b.status = 'generating';
        b.actionLock = true;
        b.message = '';
        b.preview = [];
        renderAiReview();
        generateQuestionsForTask(task).then(qs => {
            if (state.aiBatch !== b) return;
            if (b.status !== 'generating') return;
            b.preview = qs;
            b.status = 'awaiting';
            b.actionLock = false;
            renderAiReview();
        });
    };

    const confirmAiReviewWrite = () => {
        const b = state.aiBatch;
        const p = state.paper;
        if (!b || !p) return;
        if (b.status !== 'awaiting' || b.actionLock) return;
        const task = b.queue[b.index];
        b.actionLock = true;
        b.status = 'committing';
        renderAiReview();
        window.setTimeout(() => {
            if (state.aiBatch !== b) return;
            const qs = b.preview || [];
            qs.forEach(q => p.questions.push(q));
            b.logs.push(`已写入：${task.abilityDim} / ${task.abilityName}（${qs.length}题）`);
            b.preview = [];
            b.index += 1;
            b.actionLock = false;
            if (b.index >= b.queue.length) {
                resetAiBatchTimers();
                renumber();
                renderEditor();
                closeAiReviewModal();
                return;
            }
            renumber();
            renderEditor();
            startAiTaskGeneration();
        }, 250);
    };

    const regenerateAiReview = () => {
        const b = state.aiBatch;
        if (!b) return;
        if (b.status !== 'awaiting' || b.actionLock) return;
        const task = b.queue[b.index];
        b.logs.push(`重新生成：${task.abilityDim} / ${task.abilityName}`);
        startAiTaskGeneration();
    };

    const regenerateAiBatchOne = (idx) => {
        const b = state.aiBatch;
        const p = state.paper;
        if (!b || !p) return;
        if (b.status !== 'awaiting' || b.actionLock) return;
        const i = Number(idx);
        if (!Number.isFinite(i) || i < 0 || i >= (b.preview || []).length) return;
        const task = b.queue[b.index];
        if (!task) return;
        const old = b.preview[i];
        const slot = old?.__aiBatchSlot || { type: old?.type, difficulty: old?.difficulty };
        const ability = { id: task.abilityId, dim: task.abilityDim || '', name: task.abilityName || '' };
        const q = makePaperAiQuestion({ type: slot.type, difficulty: slot.difficulty, ability, material: null });
        q.taskAbilityId = task.abilityId;
        q.requirement = task.requirement || '';
        q.__aiBatchSlot = { type: slot.type, difficulty: slot.difficulty };
        const defaultScore = p.scoring.byType[slot.type];
        q.score = Number.isFinite(Number(defaultScore)) ? Number(defaultScore) : 0;
        b.preview[i] = q;
        b.logs.push(`重生成：第 ${i + 1} 题`);
        renderAiReview();
    };

    const deleteAiBatchOne = (idx) => {
        const b = state.aiBatch;
        if (!b) return;
        if (b.status !== 'awaiting' || b.actionLock) return;
        const i = Number(idx);
        if (!Number.isFinite(i) || i < 0 || i >= (b.preview || []).length) return;
        b.preview.splice(i, 1);
        b.logs.push(`删除：第 ${i + 1} 题`);
        renderAiReview();
    };

    const buildAiBackendPayload = ({ count, qty, ratio, summary, slots, slot }) => {
        const enabled = Array.isArray(summary?.sources) ? summary.sources : getAiEnabledSources();
        const total = Number(count || 0) || 1;
        const baseQty = qty && typeof qty === 'object' ? qty : (summary?.qty || {});
        const baseRatio = ratio && typeof ratio === 'object' ? ratio : (summary?.ratio || {});

        const byAbility = enabled.includes('ability');
        const allAbilityIds = Array.isArray(summary?.abilityIds) ? summary.abilityIds.map(String) : [];
        const allMaterialIds = Array.isArray(summary?.materialIds) ? summary.materialIds.map(String) : [];

        // 单题重生成时，按 slot 的来源缩小上下文，尽量贴近原型“按能力点/按素材”策略
        const basis = String(slot?.source || '');
        const abilities = basis === 'ability'
            ? (Array.isArray(slot?.abilityIds) ? slot.abilityIds.map(String).map(id => ({ id })) : allAbilityIds.map(id => ({ id })))
            : (byAbility ? allAbilityIds.map(id => ({ id })) : []);
        const materialRefIds = basis === 'material'
            ? (slot?.material?.id ? [String(slot.material.id)] : allMaterialIds)
            : allMaterialIds;

        const payload = {
            count: total,
            byAbility: Boolean(byAbility),
            abilities,
            materialRefIds,
            difficultyRatio: { ...baseRatio },
            typeQty: { ...baseQty },
            advanced: Boolean(summary?.advanced)
        };

        // 严格模式：当传入 slots（高级表格/逐题重生成），后端将按 slots 的顺序与数量生成并校验
        const srcSlots = Array.isArray(slots) && slots.length ? slots : (slot ? [slot] : []);
        if (srcSlots.length) {
            payload.slots = srcSlots.map(s => ({
                source: String(s?.source || ''),
                type: String(s?.type || ''),
                difficulty: String(s?.difficulty || ''),
                abilityIds: Array.isArray(s?.abilityIds) ? s.abilityIds.map(String).filter(Boolean) : [],
                materialRefId: (s?.material && s.material.id) ? String(s.material.id) : '',
                uploadId: String(s?.uploadId || '')
            }));
        } else {
            // 兼容：无 slots 时仍按 count+ratio+qty 的老协议生成
            if (slot && slot.type) {
                payload.typeQty = { [String(slot.type)]: 1 };
            }
            if (slot && slot.difficulty) {
                payload.difficultyRatio = { easy: 0, medium: 0, hard: 0, veryhard: 0, [String(slot.difficulty)]: 100 };
            }
        }
        return payload;
    };

    const mapBackendQuestionToPaperQuestion = ({ backendQuestion, slot, summary }) => {
        const p = state.paper;
        const s = slot || {};
        const bq = backendQuestion || {};
        const type = String(bq.type || s.type || 'single');
        const q = makeNewQuestion(type);
        q.source = 'ai';
        q.difficulty = String(bq.difficulty || s.difficulty || 'medium');
        q.stem = String(bq.fullContent || bq.content || '');
        q.analysis = String(bq.analysis || '');

        if (type === 'single' || type === 'multi') {
            const opts = Array.isArray(bq.options) ? bq.options : [];
            q.options = opts.map(o => ({ label: String(o?.label || ''), text: String(o?.text || '') })).filter(o => o.label);
            ensureMinOptions(q, 4);
            if (type === 'single') {
                if (Array.isArray(bq.answer)) q.answer = String(bq.answer[0] || 'A');
                else q.answer = String(bq.answer || 'A');
            }
            if (type === 'multi') {
                if (Array.isArray(bq.answer)) q.answer = bq.answer.map(String).filter(Boolean);
                else q.answer = [];
            }
            if (type === 'multi' && bq.multiScoring) {
                const ms = bq.multiScoring;
                const mode = String(ms.missMode || 'strict') === 'partial' ? 'partial' : 'strict';
                const pct = Number(ms.missPercent || 0);
                q.multiScoring = { missMode: mode, missPercent: mode === 'partial' && Number.isFinite(pct) ? Math.max(0, Math.min(100, pct)) : 0 };
            }
        }
        if (type === 'judge') {
            q.answer = bq.answer === true;
        }
        if (type === 'blank') {
            const items = Array.isArray(bq.blankItems) ? bq.blankItems : [];
            q.blankAnswers = Array.isArray(items[0]?.answers) ? items[0].answers.map(String).filter(Boolean) : [];
        }
        if (type === 'essay') {
            q.refAnswer = String(bq.essayRefAnswer || '');
            q.rubric = String(bq.rubric || '');
        }

        // 关联信息以 slot 为准（保证与原型“按能力点/按素材/按上传”策略一致）
        const basis = String(s.source || '');
        if (basis === 'ability') {
            q.aiBasis = 'ability';
            q.aiBasisLabel = '能力点';
            const ids = Array.isArray(s.abilityIds) ? s.abilityIds.map(String).filter(Boolean) : [];
            q.aiAbilityIds = ids;
            const modelId = String(summary?.modelId || state.aiConfig?.modelId || '').trim();
            const tree = getAbilityTree(modelId);
            const map = new Map();
            tree.forEach(d => (d.abilities || []).forEach(a => map.set(String(a.id), { dim: d.dim, name: a.name })));
            if (ids[0]) {
                q.tagId = String(ids[0]);
                q.tagName = map.get(String(ids[0]))?.name || '';
                q.tagDim = map.get(String(ids[0]))?.dim || '';
            }
            q.aiAbilityNames = ids.map(id => map.get(String(id))?.name || '').filter(Boolean);
        } else if (basis === 'material') {
            q.aiBasis = 'material';
            q.aiBasisLabel = '素材';
            if (s.material) q.materials = [{ ...s.material }];
        } else if (basis === 'upload') {
            q.aiBasis = 'upload';
            q.aiBasisLabel = '上传材料';
            if (s.material) q.materials = [{ ...s.material }];
        }
        if (s.replacedFrom && s.replacedTo) {
            q.aiTypeReplacedFrom = String(s.replacedFrom);
            q.aiTypeReplacedTo = String(s.replacedTo);
        }

        // 默认分值按试卷/作业评分配置填充（与原型一致）
        if (p && p.scoring && p.scoring.byType) {
            const defaultScore = p.scoring.byType[type];
            q.score = Number.isFinite(Number(defaultScore)) ? Number(defaultScore) : 0;
        }
        return q;
    };

    const startNormalAiPreviewGeneration = ({ slots, summary, backendDraft }) => {
        const p = state.paper;
        if (!p) return;
        const planSlots = Array.isArray(slots) ? slots : [];
        state.aiNormalReview = {
            status: 'generating',
            actionLock: true,
            message: String(summary?.message || ''),
            logs: [],
            summary: summary || null,
            slots: planSlots,
            preview: []
        };
        openAiReviewModal();
        renderAiReview();

        const applyDraft = (draft) => {
                const cur = state.aiNormalReview;
                if (!cur || cur.status !== 'generating') return;
                const qs = Array.isArray(draft?.questions) ? draft.questions : [];
                const created = cur.slots.map((s, idx) => mapBackendQuestionToPaperQuestion({ backendQuestion: qs[idx] || {}, slot: s, summary: cur.summary }));
                cur.preview = created;
                cur.status = 'awaiting';
                cur.actionLock = false;
                const skipped = Array.isArray(draft?.skippedMaterialRefIds) ? draft.skippedMaterialRefIds : [];
                if (skipped.length) cur.message = `已跳过解析失败素材：${skipped.slice(0, 5).join('、')}${skipped.length > 5 ? '…' : ''}`;
                renderAiReview();
        };

        // 阶段 A：同步真 AI 生成。失败时退化为 mock 生成，保证页面可用。
        if (backendDraft) {
            applyDraft(backendDraft);
            return;
        }

        const payload = buildAiBackendPayload({ summary, slots: planSlots });
        apiRequest('/api/ai/questions/generate', { method: 'POST', body: JSON.stringify(payload) })
            .then(applyDraft)
            .catch(() => {
                const cur = state.aiNormalReview;
                if (!cur || cur.status !== 'generating') return;
                const created = (cur.slots || []).map(s => {
                    const q = makePaperAiQuestion({ type: s.type, difficulty: s.difficulty, ability: null, material: null });
                    const defaultScore = p.scoring.byType[s.type];
                    q.score = Number.isFinite(Number(defaultScore)) ? Number(defaultScore) : 0;
                    q.aiBasis = String(s.source || '');
                    q.aiBasisLabel = { ability: '能力点', material: '素材', upload: '上传材料' }[String(s.source || '')] || '';
                    if (s.source === 'ability') q.aiAbilityIds = Array.isArray(s.abilityIds) ? s.abilityIds.map(String) : [];
                    if ((s.source === 'material' || s.source === 'upload') && s.material) q.materials = [{ ...s.material }];
                    return q;
                });
                cur.preview = created;
                cur.status = 'awaiting';
                cur.actionLock = false;
                renderAiReview();
            });
    };

    const regenerateNormalAiAll = () => {
        const n = state.aiNormalReview;
        const p = state.paper;
        if (!n || !p) return;
        if (n.status !== 'awaiting' || n.actionLock) return;
        n.status = 'generating';
        n.actionLock = true;
        n.message = '';
        n.logs.push('重新生成：全部题目');
        renderAiReview();
        const payload = buildAiBackendPayload({ summary: n.summary, slots: (n.slots || []) });
        apiRequest('/api/ai/questions/generate', { method: 'POST', body: JSON.stringify(payload) })
            .then((draft) => {
                const cur = state.aiNormalReview;
                if (!cur || cur.status !== 'generating') return;
                const qs = Array.isArray(draft?.questions) ? draft.questions : [];
                cur.preview = (cur.slots || []).map((s, idx) => mapBackendQuestionToPaperQuestion({ backendQuestion: qs[idx] || {}, slot: s, summary: cur.summary }));
                cur.status = 'awaiting';
                cur.actionLock = false;
                renderAiReview();
            })
            .catch(() => {
                const cur = state.aiNormalReview;
                if (!cur || cur.status !== 'generating') return;
                cur.status = 'awaiting';
                cur.actionLock = false;
                cur.message = 'AI 未启用或生成失败，请稍后重试';
                renderAiReview();
            });
    };

    const regenerateNormalAiOne = (idx) => {
        const n = state.aiNormalReview;
        const p = state.paper;
        if (!n || !p) return;
        if (n.status !== 'awaiting' || n.actionLock) return;
        const i = Number(idx);
        if (!Number.isFinite(i) || i < 0 || i >= (n.slots || []).length) return;
        const slot = n.slots[i];
        n.actionLock = true;
        n.logs.push(`重生成：第 ${i + 1} 题`);
        renderAiReview();
        const payload = buildAiBackendPayload({ summary: n.summary, slot });
        apiRequest('/api/ai/questions/generate', { method: 'POST', body: JSON.stringify(payload) })
            .then((draft) => {
                const cur = state.aiNormalReview;
                if (!cur) return;
                const one = Array.isArray(draft?.questions) ? draft.questions[0] : null;
                cur.preview[i] = mapBackendQuestionToPaperQuestion({ backendQuestion: one || {}, slot, summary: cur.summary });
                cur.actionLock = false;
                renderAiReview();
            })
            .catch(() => {
                const cur = state.aiNormalReview;
                if (!cur) return;
                cur.actionLock = false;
                cur.message = 'AI 未启用或生成失败，请稍后重试';
                renderAiReview();
            });
    };

    const deleteNormalAiOne = (idx) => {
        const n = state.aiNormalReview;
        if (!n) return;
        if (n.status !== 'awaiting' || n.actionLock) return;
        const i = Number(idx);
        if (!Number.isFinite(i) || i < 0 || i >= (n.preview || []).length) return;
        n.preview.splice(i, 1);
        n.slots.splice(i, 1);
        n.logs.push(`删除：第 ${i + 1} 题`);
        renderAiReview();
    };

    const confirmNormalAiWrite = () => {
        const n = state.aiNormalReview;
        const p = state.paper;
        if (!n || !p) return;
        if (n.status !== 'awaiting' || n.actionLock) return;
        if (!n.preview || !n.preview.length) {
            n.message = '暂无题目可写入';
            renderAiReview();
            return;
        }
        const invalid = (n.preview || []).find(q => {
            const basis = String(q?.aiBasis || '');
            if (basis !== 'ability') return false;
            const ids = Array.isArray(q.aiAbilityIds) ? q.aiAbilityIds : (q.tagId ? [q.tagId] : []);
            const count = ids.length;
            if (String(q.type) === 'essay') return count < 1 || count > 3;
            return count !== 1;
        });
        if (invalid) {
            n.message = '按能力点出题的题目需关联能力点：单选/多选/判断/填空 1 个，问答 1–3 个。';
            renderAiReview();
            return;
        }
        n.status = 'committing';
        n.actionLock = true;
        renderAiReview();
        window.setTimeout(() => {
            const cur = state.aiNormalReview;
            if (!cur || cur.status !== 'committing') return;
            (cur.preview || []).forEach(q => p.questions.push(q));
            renumber();
            renderEditor();
            closeAiReviewModal();
        }, 200);
    };

    const renderAiTaskSheet = () => {
        const { aiTaskTbody, aiTaskSelectAll, aiTaskOnlyUncovered } = els();
        const p = state.paper;
        if (!aiTaskTbody || !p || p.type !== 'evaluation') return;
        ensureAiTasks();
        const cov = computeAbilityCoverageCounts();
        const tasks = state.aiTasks || [];
        const onlyUncovered = Boolean(state.aiTaskOnlyUncovered);
        if (aiTaskOnlyUncovered) aiTaskOnlyUncovered.checked = onlyUncovered;
        const shown = onlyUncovered
            ? tasks.filter(t => (cov.countById.get(String(t.abilityId)) || 0) <= 0)
            : tasks;
        if (!tasks.length) {
            aiTaskTbody.innerHTML = `<tr><td colspan="8" style="padding:14px;color:rgba(17,17,17,0.55);">当前岗位模型无能力点</td></tr>`;
            if (aiTaskSelectAll) aiTaskSelectAll.checked = false;
            return;
        }
        if (!shown.length) {
            aiTaskTbody.innerHTML = `<tr><td colspan="8" style="padding:14px;color:rgba(17,17,17,0.55);">暂无未覆盖能力点</td></tr>`;
            if (aiTaskSelectAll) aiTaskSelectAll.checked = false;
            persistAiTaskSettingsMap(p.modelId, tasks);
            return;
        }
        const badgeHtml = (abilityId) => {
            const n = cov.countById.get(String(abilityId)) || 0;
            if (n > 0) return `<span class="paper-ability-badge covered">已覆盖 ${n}题</span>`;
            return `<span class="paper-ability-badge uncovered">未覆盖</span>`;
        };
        aiTaskTbody.innerHTML = shown.map(t => {
            const disabled = t.active === false ? 'disabled' : '';
            const rowStyle = t.active === false ? 'style="opacity:0.55"' : '';
            const q = t.qty || {};
            return `
                <tr data-ability-id="${escapeHtml(t.abilityId)}" ${rowStyle}>
                    <td>${escapeHtml(t.abilityDim)}</td>
                    <td>${escapeHtml(t.abilityName)} ${badgeHtml(t.abilityId)}</td>
                    <td><input type="number" class="form-input" min="0" data-field="qty" data-k="single" value="${q.single ? escapeHtml(q.single) : ''}" ${disabled}></td>
                    <td><input type="number" class="form-input" min="0" data-field="qty" data-k="multi" value="${q.multi ? escapeHtml(q.multi) : ''}" ${disabled}></td>
                    <td><input type="number" class="form-input" min="0" data-field="qty" data-k="judge" value="${q.judge ? escapeHtml(q.judge) : ''}" ${disabled}></td>
                    <td><input type="number" class="form-input" min="0" data-field="qty" data-k="blank" value="${q.blank ? escapeHtml(q.blank) : ''}" ${disabled}></td>
                    <td><input type="number" class="form-input" min="0" data-field="qty" data-k="essay" value="${q.essay ? escapeHtml(q.essay) : ''}" ${disabled}></td>
                    <td><input type="text" class="form-input" data-field="requirement" value="${escapeHtml(t.requirement || '')}" placeholder="命题要求..." ${disabled}></td>
                </tr>
            `;
        }).join('');
        persistAiTaskSettingsMap(p.modelId, tasks);
    };

    const computeTotals = () => {
        const p = state.paper;
        if (!p) return { total: 0, counts: {} };
        const counts = {};
        typeDefs.forEach(t => (counts[t.key] = 0));
        const forEachScorable = (cb) => {
            p.questions.forEach(q => {
                if (q.type === 'material') {
                    (Array.isArray(q.subQuestions) ? q.subQuestions : []).forEach(sq => cb(sq));
                    return;
                }
                cb(q);
            });
        };
        forEachScorable(q => {
            counts[q.type] = (counts[q.type] || 0) + 1;
        });
        let total = 0;
        forEachScorable(q => {
            const score = Number.isFinite(Number(q.score)) ? Number(q.score) : 0;
            total += score;
        });
        return { total: Math.round(total * 10) / 10, counts };
    };

    const computeAbilityCoverageCounts = () => {
        const p = state.paper;
        if (!p || p.type !== 'evaluation') {
            return { countById: new Map(), allIds: new Set(), uncoveredIds: new Set() };
        }
        const tree = getAbilityTree(p.modelId);
        const allIds = new Set();
        tree.forEach(d => (d.abilities || []).forEach(a => allIds.add(String(a.id))));
        const countById = new Map();
        const forEachScorable = (cb) => {
            p.questions.forEach(q => {
                if (!q) return;
                if (q.type === 'material') {
                    (Array.isArray(q.subQuestions) ? q.subQuestions : []).forEach(sq => cb(sq));
                    return;
                }
                cb(q);
            });
        };
        forEachScorable(q => {
            const id = String(q?.tagId || '').trim();
            if (!id) return;
            countById.set(id, (countById.get(id) || 0) + 1);
        });
        const uncoveredIds = new Set(Array.from(allIds).filter(id => (countById.get(id) || 0) <= 0));
        return { countById, allIds, uncoveredIds };
    };

    const computeCoverageStats = () => {
        const p = state.paper;
        if (!p || p.type !== 'evaluation') {
            return {
                hasModel: false,
                totalAbilities: 0,
                coveredAbilities: 0,
                uncoveredTop: [],
                weightTotal: 0,
                weightCovered: 0,
                weightCoveredPct: 0,
                unlinkedQuestions: 0,
                invalidLinkedQuestions: 0
            };
        }

        const rows = getModelRows(p.modelId);
        const abilities = (rows || [])
            .filter(r => (r?.active !== false))
            .map(r => ({
                id: String(String(r.abilityId || '').trim() || `${String(r.dim || '').trim()}::${String(r.name || '').trim()}`),
                dim: String(r.dim || '').trim(),
                name: String(r.name || '').trim(),
                manual: Number(r.manual) || 0
            }))
            .filter(a => a.dim && a.name);

        const idSet = new Set(abilities.map(a => a.id));
        const scorable = [];
        p.questions.forEach(q => {
            if (q.type === 'material') {
                (Array.isArray(q.subQuestions) ? q.subQuestions : []).forEach(sq => scorable.push(sq));
                return;
            }
            scorable.push(q);
        });
        const linked = scorable.map(q => String(q.tagId || '')).filter(Boolean);
        const linkedSet = new Set(linked);
        const unlinkedQuestions = scorable.filter(q => !q.tagId).length;
        const invalidLinkedQuestions = scorable.filter(q => q.tagId && !idSet.has(String(q.tagId))).length;

        const covered = abilities.filter(a => linkedSet.has(a.id));
        const uncovered = abilities.filter(a => !linkedSet.has(a.id));

        const weightTotal = abilities.reduce((s, a) => s + (Number(a.manual) || 0), 0);
        const weightCovered = covered.reduce((s, a) => s + (Number(a.manual) || 0), 0);
        const weightCoveredPct = weightTotal > 0 ? Math.round((weightCovered / weightTotal) * 1000) / 10 : 0;

        const uncoveredTop = uncovered
            .slice()
            .sort((a, b) => (Number(b.manual) || 0) - (Number(a.manual) || 0))
            .slice(0, 8);

        return {
            hasModel: abilities.length > 0,
            totalAbilities: abilities.length,
            coveredAbilities: covered.length,
            uncoveredTop,
            weightTotal,
            weightCovered,
            weightCoveredPct,
            unlinkedQuestions,
            invalidLinkedQuestions
        };
    };

    const normalizeTopCompetencyItems = (items) => {
        const list = Array.isArray(items) ? items : [];
        return list.map(it => ({
            competencyId: String(it?.competencyId ?? it?.id ?? ''),
            name: String(it?.name ?? ''),
            weight: Number(it?.weight) || 0,
            covered: it?.covered === true
        })).filter(it => it.competencyId || it.name);
    };

    const getFallbackTopCompetencies = (limit = 20) => {
        const p = state.paper;
        if (!p || p.type !== 'evaluation') return [];
        const rows = getModelRows(p.modelId);
        const abilities = (rows || [])
            .filter(r => (r?.active !== false))
            .map(r => ({
                competencyId: String(String(r.abilityId || '').trim() || `${String(r.dim || '').trim()}::${String(r.name || '').trim()}`),
                name: `${String(r.dim || '').trim()}/${String(r.name || '').trim()}`.replace(/^\/|\/$/g, ''),
                weight: Number(r.manual) || 0
            }))
            .filter(a => a.competencyId && a.name);

        const scorable = [];
        p.questions.forEach(q => {
            if (q.type === 'material') {
                (Array.isArray(q.subQuestions) ? q.subQuestions : []).forEach(sq => scorable.push(sq));
                return;
            }
            scorable.push(q);
        });
        const linkedSet = new Set(scorable.map(q => String(q.tagId || '')).filter(Boolean));
        return abilities
            .slice()
            .sort((a, b) => (Number(b.weight) || 0) - (Number(a.weight) || 0))
            .slice(0, limit)
            .map(a => ({ ...a, covered: linkedSet.has(String(a.competencyId)) }));
    };

    const resolveJobModelVersionId = async (modelId) => {
        const mid = String(modelId || '').trim();
        if (!mid) return '';
        try {
            const raw = sessionStorage.getItem('modelManagementModels');
            if (raw) {
                const list = JSON.parse(raw);
                const hit = Array.isArray(list) ? list.find(m => String(m?.id || '') === mid) : null;
                const vid = String(hit?.versionId || '').trim();
                if (vid) return vid;
            }
        } catch {
        }
        try {
            const list = await apiRequest('/api/job-models');
            const hit = Array.isArray(list) ? list.find(m => String(m?.id || '') === mid) : null;
            const vid = String(hit?.versionId || '').trim();
            if (vid) {
                try {
                    sessionStorage.setItem('modelManagementModels', JSON.stringify(list || []));
                } catch {
                }
                return vid;
            }
        } catch {
        }
        return '';
    };

    const fetchTopCompetencies = async (modelId, limit = 20) => {
        const vid = await resolveJobModelVersionId(modelId);
        if (!vid) throw new Error('no versionId');
        const detail = await apiRequest(`/api/job-model-versions/${encodeURIComponent(vid)}`);
        const abilities = Array.isArray(detail?.abilities) ? detail.abilities : [];
        const p = state.paper;
        const scorable = [];
        (p?.questions || []).forEach(q => {
            if (q?.type === 'material') {
                (Array.isArray(q.subQuestions) ? q.subQuestions : []).forEach(sq => scorable.push(sq));
                return;
            }
            scorable.push(q);
        });
        const linkedSet = new Set(scorable.map(q => String(q?.tagId || '')).filter(Boolean));
        const items = abilities
            .filter(a => a && a.active !== false)
            .map(a => {
                const competencyId = String(a?.abilityId || '').trim();
                const dim = String(a?.dim || '').trim();
                const name = String(a?.name || '').trim();
                const weight = Number(a?.manual ?? a?.weight ?? 0) || 0;
                const covered = linkedSet.has(competencyId);
                return { competencyId, name: `${dim}/${name}`.replace(/^\/|\/$/g, ''), weight, covered };
            })
            .filter(it => it.competencyId && it.name);
        return normalizeTopCompetencyItems(items)
            .slice()
            .sort((a, b) => (Number(b.weight) || 0) - (Number(a.weight) || 0))
            .slice(0, limit);
    };

    const ensureTopCompetenciesLoaded = (positionId, limit = 20) => {
        const pid = String(positionId || '');
        if (!pid) return;
        const key = `${pid}::${limit}`;
        if (state.topCompetenciesCache[key]?.loaded) return;
        if (state.topCompetenciesInFlight[key]) return;
        state.topCompetenciesInFlight[key] = fetchTopCompetencies(pid, limit)
            .then(items => {
                state.topCompetenciesCache[key] = { items, at: Date.now(), loaded: true, error: false };
            })
            .catch(() => {
                state.topCompetenciesCache[key] = { items: [], at: Date.now(), loaded: true, error: true };
            })
            .finally(() => {
                delete state.topCompetenciesInFlight[key];
                const p = state.paper;
                if (p && p.type === 'evaluation' && String(p.modelId) === pid) renderCoveragePanel();
            });
    };

    const renderCoveragePanel = () => {
        const { coverPanel } = els();
        if (!coverPanel) return;
        const p = state.paper;
        if (!p || p.type !== 'evaluation') {
            coverPanel.innerHTML = '';
            return;
        }
        const cov = computeCoverageStats();
        ensureTopCompetenciesLoaded(p.modelId, 20);
        const key = `${String(p.modelId || '')}::20`;
        const cached = state.topCompetenciesCache[key];
        const topItems = (cached && cached.loaded && !cached.error)
            ? (cached.items || [])
            : getFallbackTopCompetencies(20);
        if (!cov.hasModel) {
            coverPanel.innerHTML = `
                <div class="paper-cover-hint">
                    <i class="ri-information-line"></i>
                    <span>建议完整的岗位技能测评需覆盖80%以上的能力点，以确保评估结果准确有效。</span>
                </div>
                <div class="paper-cover-bar">
                    <div class="paper-cover-bar-title">能力点覆盖提醒</div>
                    <div class="paper-cover-bar-empty">未获取到岗位模型能力点数据</div>
                </div>
            `;
            return;
        }
        const coverText = `${cov.coveredAbilities}/${cov.totalAbilities}`;
        const weightText = cov.weightTotal > 0 ? `${cov.weightCoveredPct}%` : '—';
        const listHtml = topItems.map(it => {
            const covered = it.covered === true;
            const icon = covered ? '√' : '×';
            const cls = covered ? 'is-covered' : 'is-uncovered';
            const name = it.name || it.competencyId || '';
            const w = Number.isFinite(Number(it.weight)) ? Math.round(Number(it.weight) * 10) / 10 : 0;
            const tag = covered ? '' : '<span class="paper-cover-row-tag">未关联题目</span>';
            return `
                <div class="paper-cover-row ${cls}">
                    <span class="paper-cover-row-icon">${escapeHtml(icon)}</span>
                    <span class="paper-cover-row-name">${escapeHtml(name)}</span>
                    <span class="paper-cover-row-weight">${escapeHtml(w)}%</span>
                    ${tag}
                </div>
            `;
        }).join('');
        coverPanel.innerHTML = `
            <div class="paper-cover-hint">
                <i class="ri-information-line"></i>
                <span>建议完整的岗位技能测评需覆盖80%以上的能力点，以确保评估结果准确有效。</span>
            </div>
            <div class="paper-cover-bar">
                <div class="paper-cover-bar-title">能力点覆盖提醒</div>
                <div class="paper-cover-bar-metrics">
                    <div class="paper-cover-pill"><span class="k">能力点覆盖</span><span class="v">${escapeHtml(coverText)}</span></div>
                    <div class="paper-cover-pill"><span class="k">权重覆盖</span><span class="v">${escapeHtml(weightText)}</span></div>
                    <div class="paper-cover-pill"><span class="k">未关联题目</span><span class="v">${cov.unlinkedQuestions}</span></div>
                    <div class="paper-cover-pill"><span class="k">无效关联</span><span class="v">${cov.invalidLinkedQuestions}</span></div>
                </div>
                <div class="paper-cover-toplist-wrap">
                    <div class="paper-cover-toplist-head">岗位模型权重Top20能力点</div>
                    <div class="paper-cover-toplist">
                        <div class="paper-cover-toplist-inner">
                            ${listHtml || '<div class="paper-cover-bar-empty">暂无数据</div>'}
                        </div>
                    </div>
                </div>
            </div>
        `;
    };

    const renderScoreConfigPanel = () => {
        const { scoreConfigPanel } = els();
        const p = state.paper;
        if (!scoreConfigPanel) return;
        if (!p) {
            scoreConfigPanel.style.display = 'none';
            scoreConfigPanel.innerHTML = '';
            return;
        }
        scoreConfigPanel.style.display = '';
        if (!p.scoring) p.scoring = { mode: 'by_type', byType: {}, targetByType: {} };
        if (!p.scoring.byType) p.scoring.byType = { single: 2, multi: 2, judge: 1, blank: 2, essay: 5 };
        if (!p.scoring.targetByType) p.scoring.targetByType = {};
        if (!p.scoring.mode) p.scoring.mode = 'by_type';

        const totals = computeTotals();
        const presentTypes = typeDefs
            .filter(t => t.key !== 'material')
            .filter(t => (totals.counts[t.key] || 0) > 0);

        const mode = p.scoring.mode === 'by_total' ? 'by_total' : 'by_type';
        const tabs = `
            <div class="paper-score-tabs">
                <button class="paper-score-tab ${mode === 'by_type' ? 'active' : ''}" type="button" data-score-tab="by_type">按题型设分</button>
                <button class="paper-score-tab ${mode === 'by_total' ? 'active' : ''}" type="button" data-score-tab="by_total">按题型总分分配</button>
            </div>
        `;

        const byTypeBody = `
            ${presentTypes.length ? `
                <div class="paper-score-grid">
                    ${presentTypes.map(t => `
                        <div class="paper-score-item">
                            <div class="paper-score-type">
                                <span class="paper-score-type-name">${escapeHtml(t.label)}（${totals.counts[t.key] || 0}）</span>
                            </div>
                            <input class="form-input" type="number" step="0.1" min="0" data-score-type="${t.key}" value="${escapeHtml(p.scoring.byType[t.key] ?? '')}">
                        </div>
                    `).join('')}
                </div>
            ` : '<div class="paper-cover-bar-empty">暂无可设分题目</div>'}
            ${presentTypes.length ? `
                <div class="paper-editor-actions">
                    <button class="btn btn-primary" type="button" data-score-action="apply-type">应用到题目</button>
                </div>
            ` : ''}
        `;

        const byTotalBody = `
            ${presentTypes.length ? `
                <div class="paper-score-grid">
                    ${presentTypes.map(t => `
                        <div class="paper-score-item">
                            <div class="paper-score-type">
                                <span class="paper-score-type-name">${escapeHtml(t.label)}（${totals.counts[t.key] || 0}）</span>
                            </div>
                            <input class="form-input" type="number" step="0.1" min="0" data-target-type="${t.key}" value="${escapeHtml(p.scoring.targetByType[t.key] ?? '')}">
                        </div>
                    `).join('')}
                </div>
            ` : '<div class="paper-cover-bar-empty">暂无可设分题目</div>'}
            ${presentTypes.length ? `
                <div class="paper-editor-actions">
                    <button class="btn btn-primary" type="button" data-score-action="allocate">均分到每题</button>
                </div>
            ` : ''}
        `;

        scoreConfigPanel.innerHTML = `
            <div class="paper-score-config-card" data-score-config>
                ${tabs}
                <div class="paper-score-hint-lite">按题型设分：设置“每题分值”，点击“应用到题目”后会覆盖该题型题目分值，总分自动汇总</div>
                <div class="paper-score-hint-lite">按题型总分分配：先填“每题型总分”，点击“均分到每题”自动分配（保留 1 位小数，最后一题补差）</div>
                <div class="paper-score-hint-lite">材料题按子题计分，上述分值设置将应用到子题题型</div>
                <div class="paper-score-tab-body">
                    ${mode === 'by_type' ? byTypeBody : byTotalBody}
                </div>
            </div>
        `;
    };

    const openScoreConfigModal = () => {
        const { scoreConfigModal, scoreConfigPanel } = els();
        if (!scoreConfigModal || !scoreConfigPanel) return;
        if (!state.paper || isPublished()) return;
        renderScoreConfigPanel();
        scoreConfigModal.classList.remove('hidden');
    };

    const openScoreConfig = () => {
        const { scoreConfigPanel } = els();
        if (scoreConfigPanel) scoreConfigPanel.style.display = 'block';
        openScoreConfigModal();
    };

    const closeScoreConfigModal = () => {
        const { scoreConfigModal } = els();
        if (!scoreConfigModal) return;
        scoreConfigModal.classList.add('hidden');
    };

    const openScoreByType = () => {
        const p = state.paper;
        if (!p) return;
        p.scoring.mode = 'by_type';
        renderScoreConfigPanel();
    };

    const openScoreByTotal = () => {
        const p = state.paper;
        if (!p) return;
        p.scoring.mode = 'by_total';
        renderScoreConfigPanel();
    };

    const renumber = () => {
        const p = state.paper;
        if (!p) return;
        const grouped = new Map();
        typeDefs.forEach(t => grouped.set(t.key, []));
        p.questions.forEach(q => grouped.get(q.type)?.push(q));
        grouped.forEach((list, typeKey) => {
            list.forEach((q, idx) => {
                q.no = `${typeDefs.find(t => t.key === typeKey)?.label || typeKey}-${pad2(idx + 1)}`;
            });
        });
    };

    const ensureMinOptions = (q, min = 4) => {
        if (!Array.isArray(q.options)) q.options = [];
        const labels = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ'.split('');
        while (q.options.length < min) {
            const label = labels[q.options.length];
            q.options.push({ label, text: '' });
        }
        q.options.forEach((o, idx) => {
            o.label = o.label || labels[idx] || String(idx + 1);
        });
    };

    const makeNewQuestion = (typeKey) => {
        const q = {
            id: `q-${Date.now()}-${Math.floor(Math.random() * 1000)}`,
            type: typeKey,
            source: 'new',
            bankId: null,
            modified: false,
            difficulty: 'medium',
            stem: '',
            analysis: '',
            score: null,
            tagId: '',
            tagDim: '',
            tagName: ''
        };
        if (typeKey === 'single' || typeKey === 'multi') {
            q.options = [];
            ensureMinOptions(q, 4);
            q.answer = typeKey === 'single' ? 'A' : ['A', 'C'];
            if (typeKey === 'multi') {
                q.multiScoring = { missMode: 'strict', missPercent: 0 };
            }
        } else if (typeKey === 'judge') {
            q.answer = true;
        } else if (typeKey === 'blank') {
            q.blankAnswers = [''];
        } else if (typeKey === 'essay') {
            q.refAnswer = '';
            q.rubric = '';
        } else if (typeKey === 'material') {
            q.subQuestions = [];
        }
        return q;
    };

    const makeMaterialSubQuestion = (typeKey) => {
        const sq = makeNewQuestion(typeKey);
        sq.id = `sq-${Date.now()}-${Math.floor(Math.random() * 1000)}`;
        return sq;
    };

    const addQuestion = (typeKey) => {
        const p = state.paper;
        if (!p) return;
        const q = makeNewQuestion(typeKey);
        if (typeKey === 'material') {
            q.score = 0;
        } else {
            const defaultScore = p.scoring.byType[typeKey];
            q.score = Number.isFinite(Number(defaultScore)) ? Number(defaultScore) : 0;
        }
        p.questions.push(q);
        renumber();
        state.selected = q.id;
        renderEditor();
    };

    const getSelectedNode = () => {
        const p = state.paper;
        if (!p) return null;
        const id = state.selected;
        if (!id) {
            const first = p.questions[0] || null;
            return first ? { kind: 'question', node: first, parent: null } : null;
        }
        const top = p.questions.find(q => q.id === id) || null;
        if (top) return { kind: 'question', node: top, parent: null };
        for (const q of p.questions) {
            if (q.type !== 'material') continue;
            const subs = Array.isArray(q.subQuestions) ? q.subQuestions : [];
            const found = subs.find(sq => sq.id === id) || null;
            if (found) return { kind: 'sub', node: found, parent: q };
        }
        const first = p.questions[0] || null;
        return first ? { kind: 'question', node: first, parent: null } : null;
    };

    const renderTypeTree = () => {
        const { typeTree } = els();
        if (!typeTree) return;
        const p = state.paper;
        if (!p) return;

        const grouped = new Map();
        typeDefs.forEach(t => grouped.set(t.key, []));
        p.questions.forEach(q => grouped.get(q.type)?.push(q));

        typeTree.innerHTML = state.typeOrder.map(typeKey => {
            const def = typeDefs.find(t => t.key === typeKey);
            const list = grouped.get(typeKey) || [];
            const rows = list.map(q => {
                const active = q.id === state.selected ? 'active' : '';
                const preview = escapeHtml((q.stem || '').replace(/<[^>]*>/g, '').trim()).slice(0, 18) || '未填写题干';
                const base = `
                    <div class="paper-tree-item ${active}" draggable="true" data-drag-kind="question" data-type="${typeKey}" data-id="${q.id}">
                        <div class="paper-tree-no">${escapeHtml(q.no || '')}</div>
                        <div class="paper-tree-text">${preview}</div>
                    </div>
                `;
                if (typeKey !== 'material') return base;
                const subs = Array.isArray(q.subQuestions) ? q.subQuestions : [];
                const subRows = subs.map((sq, idx) => {
                    const subActive = sq.id === state.selected ? 'active' : '';
                    const typeLabel = typeDefs.find(t => t.key === sq.type)?.label || sq.type;
                    const subPreview = escapeHtml((sq.stem || '').replace(/<[^>]*>/g, '').trim()).slice(0, 18) || '未填写题干';
                    return `
                        <div class="paper-tree-item paper-tree-sub ${subActive}" data-type="${sq.type}" data-id="${sq.id}">
                            <div class="paper-tree-no">子题${idx + 1}</div>
                            <div class="paper-tree-text">${escapeHtml(typeLabel)}：${subPreview}</div>
                        </div>
                    `;
                }).join('');
                return base + (subRows ? `<div class="paper-tree-subwrap">${subRows}</div>` : '');
            }).join('');

            return `
                <div class="paper-tree-group" draggable="true" data-drag-kind="type" data-type="${typeKey}">
                    <div class="paper-tree-group-head">
                        <div class="paper-tree-group-title">${escapeHtml(def?.label || typeKey)}</div>
                        <div class="paper-tree-group-count">${list.length}</div>
                    </div>
                    <div class="paper-tree-group-body" data-drop-zone="question" data-type="${typeKey}">
                        ${rows || '<div class="paper-tree-empty">暂无题目</div>'}
                    </div>
                </div>
            `;
        }).join('');
    };

    const renderScorePanel = () => {
        const { scorePanel, sideActions } = els();
        if (!scorePanel) return;
        const p = state.paper;
        if (!p) return;
        const totals = computeTotals();
        const scorableCount = typeDefs
            .filter(t => t.key !== 'material')
            .reduce((s, t) => s + (Number(totals.counts?.[t.key]) || 0), 0);

        const mode = p.scoring?.mode === 'by_total' ? 'by_total' : 'by_type';
        let targetTotal = null;
        if (mode === 'by_total') {
            const presentTypes = typeDefs
                .filter(t => t.key !== 'material')
                .filter(t => (Number(totals.counts?.[t.key]) || 0) > 0);
            const sum = presentTypes.reduce((s, t) => {
                const v = Number(p.scoring?.targetByType?.[t.key]);
                return s + (Number.isFinite(v) ? v : 0);
            }, 0);
            if (sum > 0) targetTotal = Math.round(sum * 10) / 10;
        }
        const delta = targetTotal == null ? 0 : Math.round((totals.total - targetTotal) * 10) / 10;
        const deltaText = delta === 0 ? '0' : (delta > 0 ? `+${delta}` : String(delta));
        const deltaCls = delta === 0 ? '' : 'text-danger';

        if (sideActions) {
            sideActions.innerHTML = `<button class="btn btn-outline btn-sm" type="button" data-paper-score-open>一键赋分</button>`;
        }
        scorePanel.innerHTML = `
            <div class="paper-score-box">
                <div class="paper-score-kpi"><span class="k">题量</span><span class="v">${escapeHtml(String(scorableCount))}</span></div>
                <div class="paper-score-kpi"><span class="k">总分</span><span class="v">${escapeHtml(String(totals.total))}</span></div>
                ${targetTotal == null ? '' : `
                    <div class="paper-score-kpi"><span class="k">目标</span><span class="v">${escapeHtml(String(targetTotal))}</span></div>
                    <div class="paper-score-kpi ${deltaCls}"><span class="k">差值</span><span class="v">${escapeHtml(deltaText)}</span></div>
                `}
            </div>
        `;
    };

    const validatePicked = (picked) => {
        const p = state.paper;
        if (!p || !picked || !picked.node) return { ok: true, msg: '' };
        const q = picked.node;
        const isEval = p.type === 'evaluation';
        const missing = [];
        const checkCommon = (qq) => {
            if (!String(qq.stem || '').trim()) missing.push('题干');
            if (isEval && !qq.tagId) missing.push('能力点');
            if (qq.type === 'single') {
                ensureMinOptions(qq, 4);
                if (qq.options.some(o => !String(o.text || '').trim())) missing.push('选项');
                if (!qq.answer) missing.push('答案');
            }
            if (qq.type === 'multi') {
                ensureMinOptions(qq, 4);
                if (qq.options.some(o => !String(o.text || '').trim())) missing.push('选项');
                if (!Array.isArray(qq.answer) || qq.answer.length < 2) missing.push('答案');
            }
            if (qq.type === 'judge') {
                if (qq.answer !== true && qq.answer !== false) missing.push('答案');
            }
            if (qq.type === 'blank') {
                const ok = Array.isArray(qq.blankAnswers) && qq.blankAnswers.some(a => String(a || '').trim());
                if (!ok) missing.push('参考答案');
            }
            if (qq.type === 'essay' && isEval) {
                if (!String(qq.refAnswer || '').trim()) missing.push('参考答案');
                if (!String(qq.rubric || '').trim()) missing.push('评判标准');
            }
        };

        if (picked.kind === 'sub') {
            checkCommon(q);
        } else if (q.type === 'material') {
            if (!String(q.stem || '').trim()) missing.push('材料内容');
            const subs = Array.isArray(q.subQuestions) ? q.subQuestions : [];
            if (!subs.length) missing.push('子题目');
        } else {
            checkCommon(q);
        }
        const unique = Array.from(new Set(missing));
        return unique.length ? { ok: false, msg: `未完成：${unique.join('、')}` } : { ok: true, msg: '' };
    };

    const persistCollapse = (id) => {
        if (!id) return;
        try {
            state.editorMsg = '';
            renumber();
        } catch {
            state.editorMsg = '自动保存失败，请重试';
        }
    };

    const renderEditorRight = (containerOverride) => {
        const container = containerOverride || els().questionEditor;
        if (!container) return;
        const p = state.paper;
        if (!p) return;
        const picked = getSelectedNode();
        if (!picked || !picked.node) {
            container.innerHTML = '<div class="paper-empty">暂无题目，请添加题目</div>';
            return;
        }

        const isEval = p.type === 'evaluation';
        const allowAbility = true;
        const modelAbilities = getAbilityTree(p.modelId);

        if (picked.kind === 'sub') {
            const sq = picked.node;
            const parent = picked.parent;
            const materialText = String(parent?.stem || '').trim();
            const base = `
                <div class="paper-editor-card">
                    <div class="paper-editor-card-head">
                        <div class="paper-editor-card-title">材料题子题目编辑</div>
                        <div class="paper-editor-card-tools">
                            <div class="paper-editor-score">
                                <span class="k">分值</span>
                                <input type="number" class="form-input" id="paper-q-score" value="${escapeHtml(sq.score ?? '')}" placeholder="例如：2" step="0.1" min="0">
                            </div>
                            <button class="btn btn-outline btn-sm" type="button" id="paper-q-delete">删除子题目</button>
                        </div>
                    </div>
                    <div class="form-row">
                        <div class="form-group col-half">
                            <label>题型</label>
                            <input class="form-input" value="${escapeHtml(typeDefs.find(t => t.key === sq.type)?.label || sq.type)}" readonly>
                        </div>
                        <div class="form-group col-half">
                            <label>所属材料</label>
                            <input class="form-input" value="${escapeHtml(parent?.no || '')}" readonly>
                        </div>
                    </div>
                    <div class="form-group">
                        <label>材料内容</label>
                        <textarea class="form-textarea" readonly>${escapeHtml(materialText)}</textarea>
                    </div>
                    <div class="form-group">
                        <label>题干 <span class="required">*</span></label>
                        <textarea class="form-textarea" id="paper-q-stem" placeholder="请输入题干...">${escapeHtml(sq.stem || '')}</textarea>
                    </div>
            `;
            const abilityValue = sq.tagId ? `${escapeHtml(sq.tagDim || '')}${sq.tagDim ? ' / ' : ''}${escapeHtml(sq.tagName || '')}` : '';
            const ability = allowAbility ? `
                    <div class="form-group paper-ability-wrap">
                        <label>能力点关联</label>
                        <div class="competency-selector-wrapper paper-ability-selector">
                            <input type="text" class="form-input" id="paper-q-ability-input" placeholder="请选择能力点..." readonly value="${abilityValue}">
                            <div class="dropdown-panel hidden" id="paper-q-ability-dropdown">
                                <div class="cascading-container">
                                    <div class="cascading-column" id="paper-q-ability-dim"></div>
                                    <div class="cascading-column" id="paper-q-ability-list"></div>
                                </div>
                            </div>
                        </div>
                    </div>
            ` : '';
            const options = (() => {
                if (sq.type !== 'single' && sq.type !== 'multi') return '';
                ensureMinOptions(sq, 4);
                const allowMore = sq.type === 'multi';
                const rows = (sq.options || []).map((o, idx) => {
                    const checked = sq.type === 'single'
                        ? (String(sq.answer) === o.label)
                        : (Array.isArray(sq.answer) && sq.answer.includes(o.label));
                    const inputType = sq.type === 'single' ? 'radio' : 'checkbox';
                    return `
                        <div class="paper-opt-row">
                            <div class="paper-opt-label">${escapeHtml(o.label)}</div>
                            <input class="form-input" type="text" data-opt-idx="${idx}" value="${escapeHtml(o.text || '')}" placeholder="选项内容">
                            <label class="${sq.type === 'single' ? 'radio-label' : 'checkbox-label'}">
                                <input type="${inputType}" name="paper-opt-answer" data-opt-answer="${escapeHtml(o.label)}" ${checked ? 'checked' : ''}>
                                正确
                            </label>
                            ${allowMore && (sq.options || []).length > 4 ? `<button class="btn-icon" type="button" data-opt-del="${idx}" title="删除选项"><i class="ri-delete-bin-line"></i></button>` : '<span></span>'}
                        </div>
                    `;
                }).join('');
                return `
                    <div class="form-group">
                        <label>选项与答案 <span class="required">*</span></label>
                        <div class="paper-opt-grid">${rows}</div>
                        ${allowMore ? `<div style="margin-top:10px;"><button class="btn btn-outline btn-sm" type="button" id="paper-opt-add">+ 增加选项</button></div>` : ''}
                    </div>
                `;
            })();
            const multiScoring = sq.type === 'multi' ? (() => {
                const ms = sq.multiScoring || { missMode: 'strict', missPercent: 0 };
                const mode = String(ms.missMode || 'strict') === 'partial' ? 'partial' : 'strict';
                const pct = Number(ms.missPercent || 0);
                return `
                    <div class="form-group">
                        <label>评分标准</label>
                        <div class="radio-group">
                            <label class="radio-label"><input type="radio" name="paper-multi-miss" value="strict" ${mode === 'strict' ? 'checked' : ''}> 漏选不得分</label>
                            <label class="radio-label"><input type="radio" name="paper-multi-miss" value="partial" ${mode === 'partial' ? 'checked' : ''}> 漏选得 <input type="number" class="form-input" id="paper-multi-miss-percent" value="${escapeHtml(String(mode === 'partial' && Number.isFinite(pct) ? pct : 0))}" min="0" max="100" style="width: 90px; display: inline-block; margin: 0 6px;" ${mode === 'partial' ? '' : 'disabled'}>% 的分数</label>
                        </div>
                    </div>
                `;
            })() : '';
            const judge = sq.type === 'judge' ? `
                    <div class="form-group">
                        <label>答案 <span class="required">*</span></label>
                        <div class="radio-group">
                            <label class="radio-label"><input type="radio" name="paper-judge" value="1" ${sq.answer === true ? 'checked' : ''}> 正确</label>
                            <label class="radio-label"><input type="radio" name="paper-judge" value="0" ${sq.answer === false ? 'checked' : ''}> 错误</label>
                        </div>
                    </div>
            ` : '';
            const blank = sq.type === 'blank' ? `
                    <div class="form-group">
                        <label>参考答案（用 | 分隔多个答案） <span class="required">*</span></label>
                        <input class="form-input" id="paper-blank-answers" value="${escapeHtml((sq.blankAnswers || []).join('|'))}" placeholder="答案1|答案2">
                    </div>
            ` : '';
            const essay = sq.type === 'essay' ? `
                    <div class="form-group">
                        <label>参考答案 ${isEval ? '<span class="required">*</span>' : ''}</label>
                        <textarea class="form-textarea" id="paper-essay-ref" placeholder="请输入参考答案...">${escapeHtml(sq.refAnswer || '')}</textarea>
                    </div>
                    <div class="form-group">
                        <label>评判标准 ${isEval ? '<span class="required">*</span>' : ''} <button class="btn btn-outline btn-sm paper-essay-ai-score-btn" type="button" id="paper-essay-ai-score-btn">AI赋分</button></label>
                        <textarea class="form-textarea" id="paper-essay-rubric" placeholder="请输入评判标准（可多行）...">${escapeHtml(sq.rubric || '')}</textarea>
                    </div>
            ` : '';
            const tail = `
                    <div class="form-group">
                        <label>解析</label>
                        <textarea class="form-textarea" id="paper-q-analysis" placeholder="请输入解析...">${escapeHtml(sq.analysis || '')}</textarea>
                    </div>
                </div>
            `;
            container.innerHTML = base + ability + options + multiScoring + judge + blank + essay + tail;
            bindEditorEvents();
            return;
        }

        const q = picked.node;
        if (q.type === 'material') {
            const typeOptions = typeDefs.filter(t => t.key !== 'material');
            const sub = Array.isArray(q.subQuestions) ? q.subQuestions : [];
            container.innerHTML = `
                <div class="paper-editor-card">
                    <div class="paper-editor-card-head">
                        <div class="paper-editor-card-title">材料题编辑</div>
                        <div class="paper-editor-card-tools">
                            <button class="btn btn-outline btn-sm" type="button" id="paper-q-delete">删除题目</button>
                        </div>
                    </div>
                    <div class="form-row">
                        <div class="form-group col-half">
                            <label>题型</label>
                            <input class="form-input" value="材料题" readonly>
                        </div>
                        <div class="form-group col-half">
                            <label>编号</label>
                            <input class="form-input" value="${escapeHtml(q.no || '')}" readonly>
                        </div>
                    </div>
                    <div class="form-group">
                        <label>材料内容 <span class="required">*</span></label>
                        <textarea class="form-textarea" id="paper-mat-stem" placeholder="请输入材料内容...">${escapeHtml(q.stem || '')}</textarea>
                    </div>
                    <div class="paper-mat-subhead">
                        <div class="paper-mat-subtitle">子题目</div>
                        <div class="paper-mat-subactions">
                            <select class="form-input" id="paper-mat-add-type">
                                ${typeOptions.map(t => `<option value="${escapeHtml(t.key)}">${escapeHtml(t.label)}</option>`).join('')}
                            </select>
                            <button class="btn btn-outline btn-sm" type="button" id="paper-mat-add-sub">添加子题目</button>
                        </div>
                    </div>
                    <div id="paper-mat-sublist">
                        ${sub.length ? sub.map((sq, idx) => {
                            const typeLabel = typeDefs.find(t => t.key === sq.type)?.label || sq.type;
                            const abilityValue = sq.tagId ? `${escapeHtml(sq.tagDim || '')}${sq.tagDim ? ' / ' : ''}${escapeHtml(sq.tagName || '')}` : '';
                            const ability = allowAbility ? `
                                <div class="form-group paper-mat-sub-ability">
                                    <label>能力点</label>
                                    <div class="competency-selector-wrapper paper-material-ability-selector">
                                        <input type="text" class="form-input" id="paper-sub-ability-input-${escapeHtml(sq.id)}" placeholder="请选择能力点..." readonly value="${abilityValue}">
                                        <div class="dropdown-panel hidden" id="paper-sub-ability-dropdown-${escapeHtml(sq.id)}">
                                            <div class="cascading-container">
                                                <div class="cascading-column" id="paper-sub-ability-dim-${escapeHtml(sq.id)}"></div>
                                                <div class="cascading-column" id="paper-sub-ability-list-${escapeHtml(sq.id)}"></div>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            ` : '';

                            const score = `
                                <div class="form-group paper-mat-sub-score">
                                    <label>分值</label>
                                    <input type="number" class="form-input" data-sub-field="score" value="${escapeHtml(sq.score ?? '')}" placeholder="例如：2" step="0.1" min="0">
                                </div>
                            `;

                            const common = `
                                <div class="form-group">
                                    <label>题干 <span class="required">*</span></label>
                                    <textarea class="form-textarea" data-sub-field="stem" placeholder="请输入题干...">${escapeHtml(sq.stem || '')}</textarea>
                                </div>
                            `;

                            const options = (() => {
                                if (sq.type !== 'single' && sq.type !== 'multi') return '';
                                ensureMinOptions(sq, 4);
                                const allowMore = sq.type === 'multi';
                                const rows = (sq.options || []).map((o, oidx) => {
                                    const checked = sq.type === 'single'
                                        ? (String(sq.answer) === o.label)
                                        : (Array.isArray(sq.answer) && sq.answer.includes(o.label));
                                    const inputType = sq.type === 'single' ? 'radio' : 'checkbox';
                                    return `
                                        <div class="paper-opt-row">
                                            <div class="paper-opt-label">${escapeHtml(o.label)}</div>
                                            <input class="form-input" type="text" data-sub-opt-idx="${oidx}" value="${escapeHtml(o.text || '')}" placeholder="选项内容">
                                            <label class="${sq.type === 'single' ? 'radio-label' : 'checkbox-label'}">
                                                <input type="${inputType}" name="paper-sub-opt-answer-${escapeHtml(sq.id)}" data-sub-opt-answer="${escapeHtml(o.label)}" ${checked ? 'checked' : ''}>
                                                正确
                                            </label>
                                            ${allowMore && (sq.options || []).length > 4 ? `<button class="btn-icon" type="button" data-sub-opt-del="${oidx}" title="删除选项"><i class="ri-delete-bin-line"></i></button>` : '<span></span>'}
                                        </div>
                                    `;
                                }).join('');
                                return `
                                    <div class="form-group">
                                        <label>选项与答案 <span class="required">*</span></label>
                                        <div class="paper-opt-grid">${rows}</div>
                                        ${allowMore ? `<div style="margin-top:10px;"><button class="btn btn-outline btn-sm" type="button" data-sub-opt-add>+ 增加选项</button></div>` : ''}
                                    </div>
                                `;
                            })();

                            const judge = sq.type === 'judge' ? `
                                <div class="form-group">
                                    <label>答案 <span class="required">*</span></label>
                                    <div class="radio-group">
                                        <label class="radio-label"><input type="radio" name="paper-sub-judge-${escapeHtml(sq.id)}" value="1" ${sq.answer === true ? 'checked' : ''}> 正确</label>
                                        <label class="radio-label"><input type="radio" name="paper-sub-judge-${escapeHtml(sq.id)}" value="0" ${sq.answer === false ? 'checked' : ''}> 错误</label>
                                    </div>
                                </div>
                            ` : '';

                            const blank = sq.type === 'blank' ? `
                                <div class="form-group">
                                    <label>参考答案（用 | 分隔多个答案） <span class="required">*</span></label>
                                    <input class="form-input" data-sub-field="blank" value="${escapeHtml((sq.blankAnswers || []).join('|'))}" placeholder="答案1|答案2">
                                </div>
                            ` : '';

                            const essay = sq.type === 'essay' ? `
                                <div class="form-group">
                                    <label>参考答案 ${isEval ? '<span class="required">*</span>' : ''}</label>
                                    <textarea class="form-textarea" data-sub-field="ref" placeholder="请输入参考答案...">${escapeHtml(sq.refAnswer || '')}</textarea>
                                </div>
                                <div class="form-group">
                                    <label>评判标准 ${isEval ? '<span class="required">*</span>' : ''}</label>
                                    <textarea class="form-textarea" data-sub-field="rubric" placeholder="请输入评判标准（可多行）...">${escapeHtml(sq.rubric || '')}</textarea>
                                </div>
                            ` : '';

                            const analysis = `
                                <div class="form-group">
                                    <label>解析</label>
                                    <textarea class="form-textarea" data-sub-field="analysis" placeholder="请输入解析...">${escapeHtml(sq.analysis || '')}</textarea>
                                </div>
                            `;

                            return `
                                <div class="paper-mat-sub" data-sub-id="${escapeHtml(sq.id)}">
                                    <div class="paper-mat-sub-head">
                                        <div class="paper-mat-sub-title">子题目 ${idx + 1}（${escapeHtml(typeLabel)}）</div>
                                        <button class="btn-icon" type="button" data-sub-del title="删除子题目"><i class="ri-delete-bin-line"></i></button>
                                    </div>
                                    <div class="paper-mat-sub-meta">
                                        ${ability}
                                        ${score}
                                    </div>
                                    ${common}
                                    ${options}
                                    ${judge}
                                    ${blank}
                                    ${essay}
                                    ${analysis}
                                </div>
                            `;
                        }).join('') : '<div class="paper-cover-bar-empty">暂无子题目</div>'}
                    </div>
                </div>
            `;
            bindEditorEvents();
            return;
        }

        const base = `
            <div class="paper-editor-card">
                <div class="paper-editor-card-head">
                    <div class="paper-editor-card-title">题目编辑</div>
                    <div class="paper-editor-card-tools">
                        <div class="paper-editor-score">
                            <span class="k">分值</span>
                            <input type="number" class="form-input" id="paper-q-score" value="${escapeHtml(q.score ?? '')}" placeholder="例如：2" step="0.1" min="0">
                        </div>
                        <button class="btn btn-outline btn-sm" type="button" id="paper-q-delete">删除题目</button>
                    </div>
                </div>
                <div class="form-row">
                    <div class="form-group col-half">
                        <label>题型</label>
                        <input class="form-input" value="${escapeHtml(typeDefs.find(t => t.key === q.type)?.label || q.type)}" readonly>
                    </div>
                    <div class="form-group col-half">
                        <label>编号</label>
                        <input class="form-input" value="${escapeHtml(q.no || '')}" readonly>
                    </div>
                </div>
                <div class="form-group">
                    <label>题干 <span class="required">*</span></label>
                    <textarea class="form-textarea" id="paper-q-stem" placeholder="请输入题干...">${escapeHtml(q.stem || '')}</textarea>
                </div>
        `;

        const abilityValue = q.tagId ? `${escapeHtml(q.tagDim || '')}${q.tagDim ? ' / ' : ''}${escapeHtml(q.tagName || '')}` : '';
        const ability = allowAbility ? `
                <div class="form-group paper-ability-wrap">
                    <label>能力点关联</label>
                    <div class="competency-selector-wrapper paper-ability-selector">
                        <input type="text" class="form-input" id="paper-q-ability-input" placeholder="请选择能力点..." readonly value="${abilityValue}">
                        <div class="dropdown-panel hidden" id="paper-q-ability-dropdown">
                            <div class="cascading-container">
                                <div class="cascading-column" id="paper-q-ability-dim"></div>
                                <div class="cascading-column" id="paper-q-ability-list"></div>
                            </div>
                        </div>
                    </div>
                </div>
        ` : '';

        const options = (() => {
            if (q.type !== 'single' && q.type !== 'multi') return '';
            ensureMinOptions(q, 4);
            const allowMore = q.type === 'multi';
            const rows = q.options.map((o, idx) => {
                const checked = q.type === 'single'
                    ? (String(q.answer) === o.label)
                    : (Array.isArray(q.answer) && q.answer.includes(o.label));
                const inputType = q.type === 'single' ? 'radio' : 'checkbox';
                return `
                    <div class="paper-opt-row">
                        <div class="paper-opt-label">${escapeHtml(o.label)}</div>
                        <input class="form-input" type="text" data-opt-idx="${idx}" value="${escapeHtml(o.text || '')}" placeholder="选项内容">
                        <label class="${q.type === 'single' ? 'radio-label' : 'checkbox-label'}">
                            <input type="${inputType}" name="paper-opt-answer" data-opt-answer="${escapeHtml(o.label)}" ${checked ? 'checked' : ''}>
                            正确
                        </label>
                        ${allowMore && q.options.length > 4 ? `<button class="btn-icon" type="button" data-opt-del="${idx}" title="删除选项"><i class="ri-delete-bin-line"></i></button>` : '<span></span>'}
                    </div>
                `;
            }).join('');
            return `
                <div class="form-group">
                    <label>选项与答案 <span class="required">*</span></label>
                    <div class="paper-opt-grid">${rows}</div>
                    ${allowMore ? `<div style="margin-top:10px;"><button class="btn btn-outline btn-sm" type="button" id="paper-opt-add">+ 增加选项</button></div>` : ''}
                </div>
            `;
        })();
        const multiScoring = q.type === 'multi' ? (() => {
            const ms = q.multiScoring || { missMode: 'strict', missPercent: 0 };
            const mode = String(ms.missMode || 'strict') === 'partial' ? 'partial' : 'strict';
            const pct = Number(ms.missPercent || 0);
            return `
                <div class="form-group">
                    <label>评分标准</label>
                    <div class="radio-group">
                        <label class="radio-label"><input type="radio" name="paper-multi-miss" value="strict" ${mode === 'strict' ? 'checked' : ''}> 漏选不得分</label>
                        <label class="radio-label"><input type="radio" name="paper-multi-miss" value="partial" ${mode === 'partial' ? 'checked' : ''}> 漏选得 <input type="number" class="form-input" id="paper-multi-miss-percent" value="${escapeHtml(String(mode === 'partial' && Number.isFinite(pct) ? pct : 0))}" min="0" max="100" style="width: 90px; display: inline-block; margin: 0 6px;" ${mode === 'partial' ? '' : 'disabled'}>% 的分数</label>
                    </div>
                </div>
            `;
        })() : '';

        const judge = q.type === 'judge' ? `
                <div class="form-group">
                    <label>答案 <span class="required">*</span></label>
                    <div class="radio-group">
                        <label class="radio-label"><input type="radio" name="paper-judge" value="1" ${q.answer === true ? 'checked' : ''}> 正确</label>
                        <label class="radio-label"><input type="radio" name="paper-judge" value="0" ${q.answer === false ? 'checked' : ''}> 错误</label>
                    </div>
                </div>
        ` : '';

        const blank = q.type === 'blank' ? `
                <div class="form-group">
                    <label>参考答案（用 | 分隔多个答案） <span class="required">*</span></label>
                    <input class="form-input" id="paper-blank-answers" value="${escapeHtml((q.blankAnswers || []).join('|'))}" placeholder="答案1|答案2">
                </div>
        ` : '';

        const essay = q.type === 'essay' ? `
                <div class="form-group">
                    <label>参考答案 <span class="required">*</span></label>
                    <textarea class="form-textarea" id="paper-essay-ref" placeholder="请输入参考答案...">${escapeHtml(q.refAnswer || '')}</textarea>
                </div>
                <div class="form-group">
                    <label>评判标准 <span class="required">*</span> <button class="btn btn-outline btn-sm paper-essay-ai-score-btn" type="button" id="paper-essay-ai-score-btn">AI赋分</button></label>
                    <textarea class="form-textarea" id="paper-essay-rubric" placeholder="请输入评判标准（可多行）...">${escapeHtml(q.rubric || '')}</textarea>
                </div>
        ` : '';

        const tail = `
                <div class="form-group">
                    <label>解析</label>
                    <textarea class="form-textarea" id="paper-q-analysis" placeholder="请输入解析...">${escapeHtml(q.analysis || '')}</textarea>
                </div>
            </div>
        `;

        container.innerHTML = base + ability + options + multiScoring + judge + blank + essay + tail;

        bindEditorEvents();
    };

    const renderQuestionListEditor = () => {
        const { questionEditor } = els();
        const p = state.paper;
        if (!questionEditor || !p) return;

        const expandedId = state.expandedId || null;
        state.selected = expandedId;

        const grouped = new Map();
        typeDefs.forEach(t => grouped.set(t.key, []));
        p.questions.forEach(q => grouped.get(q.type)?.push(q));

        const msg = state.editorMsg ? `<div class="paper-q-msg">${escapeHtml(state.editorMsg)}</div>` : '';
        questionEditor.innerHTML = `
            ${msg}
            ${state.typeOrder.map(typeKey => {
                const def = typeDefs.find(t => t.key === typeKey);
                const list = grouped.get(typeKey) || [];
                const cards = list.map(q => {
                    const active = String(q.id) === String(expandedId) ? 'expanded' : '';
                    const preview = escapeHtml((q.stem || '').replace(/<[^>]*>/g, '').trim()).slice(0, 48) || (typeKey === 'material' ? '未填写材料内容' : '未填写题干');
                    const unlinkedTag = (state.paper?.type === 'evaluation' && !q.tagId) ? '<span class="paper-q-flag">未关联能力点</span>' : '';
                    const err = unlinkedTag;
                    const base = `
                        <div class="paper-q-card ${active}" data-qid="${escapeHtml(q.id)}" data-type="${escapeHtml(typeKey)}">
                            <div class="paper-q-head" draggable="${isPublished() ? 'false' : 'true'}" data-q-head>
                                <div class="paper-q-no">${escapeHtml(q.no || '')}</div>
                                <div class="paper-q-preview">${preview}</div>
                                ${err}
                            </div>
                            <div class="paper-q-body">
                                ${String(q.id) === String(expandedId) ? '<div class="paper-q-editor-host" data-q-host></div>' : ''}
                            </div>
                        </div>
                    `;
                    if (typeKey !== 'material') return base;
                    const subs = Array.isArray(q.subQuestions) ? q.subQuestions : [];
                    const subWrap = subs.map((sq, idx) => {
                        const subActive = String(sq.id) === String(expandedId) ? 'expanded' : '';
                        const typeLabel = typeDefs.find(t => t.key === sq.type)?.label || sq.type;
                        const subPreview = escapeHtml((sq.stem || '').replace(/<[^>]*>/g, '').trim()).slice(0, 48) || '未填写题干';
                        const subUnlinkedTag = (state.paper?.type === 'evaluation' && !sq.tagId) ? '<span class="paper-q-flag">未关联能力点</span>' : '';
                        const subErr = subUnlinkedTag;
                        return `
                            <div class="paper-q-card paper-q-subcard ${subActive}" data-qid="${escapeHtml(sq.id)}" data-type="${escapeHtml(sq.type)}" data-kind="sub" data-parent="${escapeHtml(q.id)}">
                                <div class="paper-q-head" draggable="false" data-q-head>
                                    <div class="paper-q-no">子题${idx + 1}</div>
                                    <div class="paper-q-preview">${escapeHtml(typeLabel)}：${subPreview}</div>
                                    ${subErr}
                                </div>
                                <div class="paper-q-body">
                                    ${String(sq.id) === String(expandedId) ? '<div class="paper-q-editor-host" data-q-host></div>' : ''}
                                </div>
                            </div>
                        `;
                    }).join('');
                    return base + (subWrap ? `<div class="paper-q-subwrap">${subWrap}</div>` : '');
                }).join('') || '<div class="paper-tree-empty">暂无题目</div>';
                return `
                    <div class="paper-q-section" data-type-section="${escapeHtml(typeKey)}">
                        <div class="paper-q-section-head">
                            <div class="paper-q-section-title">${escapeHtml(def?.label || typeKey)}</div>
                            <div class="paper-q-section-count">${list.length}</div>
                        </div>
                        <div class="paper-q-section-body">${cards}</div>
                    </div>
                `;
            }).join('')}
        `;

        const host = questionEditor.querySelector('[data-q-host]');
        if (host) {
            renderEditorRight(host);
        }

        if (state.locateId) {
            const id = state.locateId;
            state.locateId = null;
            const card = questionEditor.querySelector(`.paper-q-card[data-qid="${id}"]`);
            if (card) {
                requestAnimationFrame(() => {
                    card.classList.add('locate');
                    card.scrollIntoView({ block: 'center', behavior: 'smooth' });
                    window.setTimeout(() => card.classList.remove('locate'), 900);
                });
            }
        }

        if (!questionEditor.dataset.bound) {
            questionEditor.dataset.bound = '1';
            questionEditor.addEventListener('click', (e) => {
                const head = e.target.closest?.('[data-q-head]');
                if (head) {
                    const card = head.closest('.paper-q-card');
                    if (!card) return;
                    const id = card.getAttribute('data-qid') || '';
                    const prev = state.expandedId;
                    if (prev && prev !== id) persistCollapse(prev);
                    if (prev === id) {
                        persistCollapse(prev);
                        state.expandedId = null;
                        state.selected = null;
                    } else {
                        state.expandedId = id;
                        state.selected = id;
                    }
                    renderTypeTree();
                    renderQuestionListEditor();
                    return;
                }
                const expanded = questionEditor.querySelector('.paper-q-card.expanded');
                if (!expanded) return;
                if (e.target.closest('.paper-q-editor-host')) return;
                if (e.target.closest('.paper-editor-card')) return;
                persistCollapse(state.expandedId);
                state.expandedId = null;
                state.selected = null;
                renderTypeTree();
                renderQuestionListEditor();
            });

            questionEditor.addEventListener('dragstart', (e) => {
                if (isPublished()) return;
                const head = e.target.closest?.('[data-q-head]');
                if (!head) return;
                const card = head.closest('.paper-q-card');
                if (!card) return;
                if (card.getAttribute('data-kind') === 'sub') return;
                const qid = card.getAttribute('data-qid') || '';
                const typeKey = card.getAttribute('data-type') || '';
                const p = state.paper;
                if (!p || !qid || !typeKey) return;
                state.editorDrag = {
                    qid,
                    typeKey,
                    beforeIds: p.questions.filter(q => q.type === typeKey).map(q => q.id),
                    dropPos: 'after'
                };
                card.classList.add('dragging');
                e.dataTransfer?.setData('text/plain', qid);
                if (e.dataTransfer) e.dataTransfer.effectAllowed = 'move';
            });

            questionEditor.addEventListener('dragover', (e) => {
                const drag = state.editorDrag;
                if (!drag.qid) return;
                const card = e.target.closest?.('.paper-q-card');
                if (!card) return;
                if (card.getAttribute('data-kind') === 'sub') {
                    if (e.dataTransfer) e.dataTransfer.dropEffect = 'none';
                    return;
                }
                const typeKey = card.getAttribute('data-type') || '';
                card.classList.remove('drag-over-top', 'drag-over-bottom', 'drag-forbidden');
                if (typeKey !== drag.typeKey) {
                    card.classList.add('drag-forbidden');
                    if (e.dataTransfer) e.dataTransfer.dropEffect = 'none';
                    return;
                }
                e.preventDefault();
                if (e.dataTransfer) e.dataTransfer.dropEffect = 'move';
                const rect = card.getBoundingClientRect();
                const topHalf = (e.clientY - rect.top) < rect.height / 2;
                drag.dropPos = topHalf ? 'before' : 'after';
                card.classList.add(topHalf ? 'drag-over-top' : 'drag-over-bottom');
            });

            questionEditor.addEventListener('dragleave', (e) => {
                const card = e.target.closest?.('.paper-q-card');
                if (!card) return;
                card.classList.remove('drag-over-top', 'drag-over-bottom', 'drag-forbidden');
            });

            questionEditor.addEventListener('drop', (e) => {
                const drag = state.editorDrag;
                if (!drag.qid || isPublished()) return;
                const card = e.target.closest?.('.paper-q-card');
                if (!card) return;
                if (card.getAttribute('data-kind') === 'sub') return;
                const toId = card.getAttribute('data-qid') || '';
                const toType = card.getAttribute('data-type') || '';
                if (!toId || !toType || toType !== drag.typeKey) return;
                e.preventDefault();
                const p = state.paper;
                if (!p) return;
                try {
                    const list = p.questions.filter(q => q.type === drag.typeKey);
                    const fromIdx = list.findIndex(q => String(q.id) === String(drag.qid));
                    const toIdx0 = list.findIndex(q => String(q.id) === String(toId));
                    if (fromIdx === -1 || toIdx0 === -1) return;
                    const ordered = list.slice();
                    const [moved] = ordered.splice(fromIdx, 1);
                    let toIdx = toIdx0;
                    if (fromIdx < toIdx) toIdx -= 1;
                    if (drag.dropPos === 'after') toIdx += 1;
                    if (toIdx < 0) toIdx = 0;
                    if (toIdx > ordered.length) toIdx = ordered.length;
                    ordered.splice(toIdx, 0, moved);
                    const byType = new Map();
                    state.typeOrder.forEach(tk => byType.set(tk, p.questions.filter(q => q.type === tk)));
                    byType.set(drag.typeKey, ordered);
                    p.questions = state.typeOrder.flatMap(tk => byType.get(tk) || []);
                    renumber();
                    renderTypeTree();
                    renderQuestionListEditor();
                    state.editorMsg = '';
                } catch {
                    try {
                        const p2 = state.paper;
                        if (p2) {
                            const map = new Map(p2.questions.filter(q => q.type === drag.typeKey).map(q => [String(q.id), q]));
                            const restored = drag.beforeIds.map(id => map.get(String(id))).filter(Boolean);
                            const byType = new Map();
                            state.typeOrder.forEach(tk => byType.set(tk, p2.questions.filter(q => q.type === tk)));
                            byType.set(drag.typeKey, restored);
                            p2.questions = state.typeOrder.flatMap(tk => byType.get(tk) || []);
                            renumber();
                        }
                    } catch {
                    }
                    state.editorMsg = '拖拽排序失败，已回滚';
                    renderTypeTree();
                    renderQuestionListEditor();
                } finally {
                    state.editorDrag = { qid: '', typeKey: '', beforeIds: [], dropPos: 'after' };
                }
            });

            questionEditor.addEventListener('dragend', () => {
                state.editorDrag = { qid: '', typeKey: '', beforeIds: [], dropPos: 'after' };
                Array.from(questionEditor.querySelectorAll('.paper-q-card')).forEach(el => {
                    el.classList.remove('dragging', 'drag-over-top', 'drag-over-bottom', 'drag-forbidden');
                });
            });
        }
    };

    const bindEditorEvents = () => {
        const p = state.paper;
        if (!p) return;
        const picked = getSelectedNode();
        const q = picked?.node;
        if (!picked || !q) return;
        const parent = picked.parent;

        if (picked.kind === 'sub') {
            const stem = document.getElementById('paper-q-stem');
            const analysis = document.getElementById('paper-q-analysis');
            const score = document.getElementById('paper-q-score');
            const abilityInput = document.getElementById('paper-q-ability-input');
            const abilityDropdown = document.getElementById('paper-q-ability-dropdown');
            const abilityDimEl = document.getElementById('paper-q-ability-dim');
            const abilityListEl = document.getElementById('paper-q-ability-list');
            const delBtn = document.getElementById('paper-q-delete');

            if (stem) stem.oninput = () => { q.stem = stem.value; markModifiedIfImported(q); if (parent) markModifiedIfImported(parent); renumber(); renderTypeTree(); };
            if (analysis) analysis.oninput = () => { q.analysis = analysis.value; markModifiedIfImported(q); if (parent) markModifiedIfImported(parent); };
            if (score) score.oninput = () => { q.score = score.value === '' ? null : Number(score.value); markModifiedIfImported(q); if (parent) markModifiedIfImported(parent); renderScoreConfigPanel(); renderScorePanel(); };
            if (delBtn) delBtn.onclick = () => {
                if (parent && Array.isArray(parent.subQuestions)) {
                    parent.subQuestions = parent.subQuestions.filter(sq => sq.id !== q.id);
                    markModifiedIfImported(parent);
                    state.selected = parent.id;
                    renumber();
                    renderEditor();
                }
            };

            if (abilityInput && abilityDropdown && abilityDimEl && abilityListEl) {
                renderAbilityCascader({
                    modelId: p.modelId,
                    inputEl: abilityInput,
                    dropdownEl: abilityDropdown,
                    dimEl: abilityDimEl,
                    listEl: abilityListEl,
                    selectedId: q.tagId,
                    dimStateKey: 'paperAbilityDim',
                    onSelect: ({ id, dim, name }) => {
                        q.tagId = id;
                        q.tagDim = dim;
                        q.tagName = name;
                        markModifiedIfImported(q);
                        if (parent) markModifiedIfImported(parent);
                        if (abilityInput) abilityInput.value = `${dim}${dim ? ' / ' : ''}${name}`;
                        renumber();
                        renderTypeTree();
                    }
                });

                if (!state.paperAbilityOutsideBound) {
                    state.paperAbilityOutsideBound = true;
                    document.addEventListener('click', (e) => {
                        const wrap = document.querySelector('.paper-ability-selector');
                        const dropdown = document.getElementById('paper-q-ability-dropdown');
                        if (!wrap || !dropdown) return;
                        if (!wrap.contains(e.target) && !dropdown.classList.contains('hidden')) dropdown.classList.add('hidden');
                    });
                }
            }

            if (q.type === 'single' || q.type === 'multi') {
                const addBtn = document.getElementById('paper-opt-add');
                const grid = document.querySelector('.paper-opt-grid');
                if (grid) {
                    grid.addEventListener('input', (e) => {
                        const t = e.target;
                        if (!(t instanceof HTMLInputElement)) return;
                        const idx = t.getAttribute('data-opt-idx');
                        if (idx == null) return;
                        const i = Number(idx);
                        if (!q.options[i]) return;
                        q.options[i].text = t.value;
                        markModifiedIfImported(q);
                        if (parent) markModifiedIfImported(parent);
                    });
                    grid.addEventListener('change', (e) => {
                        const t = e.target;
                        if (!(t instanceof HTMLInputElement)) return;
                        const ans = t.getAttribute('data-opt-answer');
                        if (!ans) return;
                        if (q.type === 'single') {
                            if (t.checked) q.answer = ans;
                        } else {
                            const checked = Array.from(document.querySelectorAll('input[name="paper-opt-answer"][data-opt-answer]:checked'))
                                .map(el => el.getAttribute('data-opt-answer'))
                                .filter(Boolean);
                            q.answer = checked;
                        }
                        markModifiedIfImported(q);
                        if (parent) markModifiedIfImported(parent);
                    });
                    grid.addEventListener('click', (e) => {
                        const btn = e.target.closest('[data-opt-del]');
                        if (!btn) return;
                        const idx = Number(btn.getAttribute('data-opt-del'));
                        if (!Number.isFinite(idx)) return;
                        if (q.options.length <= 4) return;
                        q.options.splice(idx, 1);
                        ensureMinOptions(q, 4);
                        if (q.type === 'multi' && Array.isArray(q.answer)) {
                            q.answer = q.answer.filter(a => q.options.some(o => o.label === a));
                        }
                        markModifiedIfImported(q);
                        if (parent) markModifiedIfImported(parent);
                        renderQuestionListEditor();
                    });
                }
                if (addBtn) {
                    addBtn.onclick = () => {
                        if (q.type !== 'multi') return;
                        const labels = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ'.split('');
                        const label = labels[q.options.length] || String(q.options.length + 1);
                        q.options.push({ label, text: '' });
                        markModifiedIfImported(q);
                        if (parent) markModifiedIfImported(parent);
                        renderQuestionListEditor();
                    };
                }
            }

            if (q.type === 'multi') {
                if (!q.multiScoring) q.multiScoring = { missMode: 'strict', missPercent: 0 };
                const pctInput = document.getElementById('paper-multi-miss-percent');
                const syncDisable = () => {
                    const mode = String(document.querySelector('input[name="paper-multi-miss"]:checked')?.value || 'strict');
                    q.multiScoring.missMode = mode === 'partial' ? 'partial' : 'strict';
                    if (q.multiScoring.missMode !== 'partial') q.multiScoring.missPercent = 0;
                    if (pctInput instanceof HTMLInputElement) {
                        pctInput.disabled = q.multiScoring.missMode !== 'partial';
                        if (q.multiScoring.missMode !== 'partial') pctInput.value = '0';
                    }
                    markModifiedIfImported(q);
                    if (parent) markModifiedIfImported(parent);
                };
                Array.from(document.querySelectorAll('input[name="paper-multi-miss"]')).forEach(r => {
                    r.addEventListener('change', () => syncDisable());
                });
                if (pctInput instanceof HTMLInputElement) {
                    pctInput.addEventListener('input', () => {
                        const n = Number(String(pctInput.value).replace(/[^\d.]/g, ''));
                        const pct = Number.isFinite(n) ? Math.max(0, Math.min(100, n)) : 0;
                        q.multiScoring.missPercent = pct;
                        pctInput.value = String(pct);
                        markModifiedIfImported(q);
                        if (parent) markModifiedIfImported(parent);
                    });
                }
                syncDisable();
            }

            if (q.type === 'judge') {
                Array.from(document.querySelectorAll('input[name="paper-judge"]')).forEach(r => {
                    r.addEventListener('change', () => {
                        if (!(r instanceof HTMLInputElement) || !r.checked) return;
                        q.answer = r.value === '1';
                        markModifiedIfImported(q);
                        if (parent) markModifiedIfImported(parent);
                    });
                });
            }

            if (q.type === 'blank') {
                const inp = document.getElementById('paper-blank-answers');
                if (inp) inp.oninput = () => { q.blankAnswers = String(inp.value || '').split('|').map(s => s.trim()).filter(Boolean); markModifiedIfImported(q); if (parent) markModifiedIfImported(parent); };
            }

            if (q.type === 'essay') {
                const ref = document.getElementById('paper-essay-ref');
                const rubric = document.getElementById('paper-essay-rubric');
                if (ref) ref.oninput = () => { q.refAnswer = ref.value; markModifiedIfImported(q); if (parent) markModifiedIfImported(parent); };
                if (rubric) rubric.oninput = () => { q.rubric = rubric.value; markModifiedIfImported(q); if (parent) markModifiedIfImported(parent); };
                const aiBtn = document.getElementById('paper-essay-ai-score-btn');
                if (aiBtn) {
                    aiBtn.onclick = async () => {
                        const parsed = parseEssayRubricScore(q.rubric);
                        if (parsed.ok) {
                            q.score = parsed.total;
                            markModifiedIfImported(q);
                            if (parent) markModifiedIfImported(parent);
                            const scoreEl = document.getElementById('paper-q-score');
                            if (scoreEl) scoreEl.value = String(parsed.total);
                            renderScoreConfigPanel();
                        renderScorePanel();
                            return;
                        }
                        const p = state.paper;
                        const max = Number.isFinite(Number(q.score)) && Number(q.score) > 0
                            ? Number(q.score)
                            : Number(p?.scoring?.byType?.essay) || 0;
                        const v = await askEssayScoreManually(max, parsed.msg || '');
                        if (v == null) return;
                        q.score = v;
                        markModifiedIfImported(q);
                        if (parent) markModifiedIfImported(parent);
                        const scoreEl = document.getElementById('paper-q-score');
                        if (scoreEl) scoreEl.value = String(v);
                        renderScoreConfigPanel();
                    renderScorePanel();
                    };
                }
            }
            return;
        }
        if (q.type === 'material') {
            if (!Array.isArray(q.subQuestions)) q.subQuestions = [];


            const matStem = document.getElementById('paper-mat-stem');
            const delBtn = document.getElementById('paper-q-delete');
            const addType = document.getElementById('paper-mat-add-type');
            const addBtn = document.getElementById('paper-mat-add-sub');
            const list = document.getElementById('paper-mat-sublist');

            if (matStem) matStem.oninput = () => { q.stem = matStem.value; markModifiedIfImported(q); };
            if (delBtn) delBtn.onclick = () => {
                const idx = p.questions.findIndex(x => x.id === q.id);
                if (idx !== -1) p.questions.splice(idx, 1);
                state.selected = p.questions[0]?.id || null;
                renumber();
                renderEditor();
            };
            if (addBtn) {
                addBtn.onclick = () => {
                    const typeKey = String(addType?.value || 'single');
                    const sq = makeMaterialSubQuestion(typeKey);
                    const defaultScore = p.scoring?.byType?.[typeKey];
                    sq.score = Number.isFinite(Number(defaultScore)) ? Number(defaultScore) : 0;
                    q.subQuestions.push(sq);
                    markModifiedIfImported(q);
                    renderQuestionListEditor();
                    renderScoreConfigPanel();
                    renderScorePanel();
                };
            }

            q.subQuestions.forEach(sq => {
                const inputEl = document.getElementById(`paper-sub-ability-input-${sq.id}`);
                const dropdownEl = document.getElementById(`paper-sub-ability-dropdown-${sq.id}`);
                const dimEl = document.getElementById(`paper-sub-ability-dim-${sq.id}`);
                const listEl = document.getElementById(`paper-sub-ability-list-${sq.id}`);
                renderAbilityCascader({
                    modelId: p.modelId,
                    inputEl,
                    dropdownEl,
                    dimEl,
                    listEl,
                    selectedId: sq.tagId,
                    dimStateKey: `paperSubAbilityDim_${sq.id}`,
                    onSelect: ({ id, dim, name }) => {
                        sq.tagId = id;
                        sq.tagDim = dim;
                        sq.tagName = name;
                        markModifiedIfImported(sq);
                        markModifiedIfImported(q);
                        if (inputEl) inputEl.value = `${dim}${dim ? ' / ' : ''}${name}`;
                        renumber();
                        renderTypeTree();
                    }
                });
            });

            if (!state.paperMaterialAbilityOutsideBound) {
                state.paperMaterialAbilityOutsideBound = true;
                document.addEventListener('click', (e) => {
                    const dropdowns = Array.from(document.querySelectorAll('.paper-material-ability-selector .dropdown-panel'));
                    dropdowns.forEach(dd => {
                        const wrap = dd.closest('.paper-material-ability-selector');
                        if (!wrap) return;
                        if (!wrap.contains(e.target) && !dd.classList.contains('hidden')) {
                            dd.classList.add('hidden');
                        }
                    });
                });
            }

            if (list) {
                const findSub = (sid) => q.subQuestions.find(x => String(x.id) === String(sid));
                list.addEventListener('input', (e) => {
                    const wrap = e.target.closest?.('.paper-mat-sub');
                    if (!wrap) return;
                    const sid = wrap.getAttribute('data-sub-id') || '';
                    const sq = findSub(sid);
                    if (!sq) return;
                    const t = e.target;
                    if (!(t instanceof HTMLInputElement) && !(t instanceof HTMLTextAreaElement)) return;
                    const field = t.getAttribute('data-sub-field') || '';
                    if (field === 'stem') sq.stem = t.value;
                    if (field === 'analysis') sq.analysis = t.value;
                    if (field === 'score') sq.score = t.value === '' ? null : Number(t.value);
                    if (field === 'blank') sq.blankAnswers = String(t.value || '').split('|').map(s => s.trim()).filter(Boolean);
                    if (field === 'ref') sq.refAnswer = t.value;
                    if (field === 'rubric') sq.rubric = t.value;
                    markModifiedIfImported(sq);
                    markModifiedIfImported(q);
                    renderScoreConfigPanel();
                    renderScorePanel();
                });

                list.addEventListener('change', (e) => {
                    const wrap = e.target.closest?.('.paper-mat-sub');
                    if (!wrap) return;
                    const sid = wrap.getAttribute('data-sub-id') || '';
                    const sq = findSub(sid);
                    if (!sq) return;
                    const t = e.target;
                    if (!(t instanceof HTMLInputElement)) return;

                    const optAnswer = t.getAttribute('data-sub-opt-answer');
                    if (optAnswer) {
                        if (sq.type === 'single') {
                            if (t.checked) sq.answer = optAnswer;
                        } else if (sq.type === 'multi') {
                            const checked = Array.from(wrap.querySelectorAll(`input[name="paper-sub-opt-answer-${sid}"][data-sub-opt-answer]:checked`))
                                .map(el => el.getAttribute('data-sub-opt-answer'))
                                .filter(Boolean);
                            sq.answer = checked;
                        }
                        markModifiedIfImported(sq);
                        markModifiedIfImported(q);
                        return;
                    }

                    if (sq.type === 'judge' && t.name === `paper-sub-judge-${sid}` && t.checked) {
                        sq.answer = t.value === '1';
                        markModifiedIfImported(sq);
                        markModifiedIfImported(q);
                    }
                });

                list.addEventListener('click', (e) => {
                    const wrap = e.target.closest?.('.paper-mat-sub');
                    if (!wrap) return;
                    const sid = wrap.getAttribute('data-sub-id') || '';
                    const sq = findSub(sid);
                    if (!sq) return;

                    const del = e.target.closest?.('[data-sub-del]');
                    if (del) {
                        q.subQuestions = q.subQuestions.filter(x => x.id !== sid);
                        markModifiedIfImported(q);
                        renderQuestionListEditor();
                        renderScoreConfigPanel();
                        renderScorePanel();
                        return;
                    }

                    const optDel = e.target.closest?.('[data-sub-opt-del]');
                    if (optDel) {
                        const idx = Number(optDel.getAttribute('data-sub-opt-del'));
                        if (!Number.isFinite(idx)) return;
                        if (!Array.isArray(sq.options)) sq.options = [];
                        if (sq.options.length <= 4) return;
                        sq.options.splice(idx, 1);
                        ensureMinOptions(sq, 4);
                        if (sq.type === 'multi' && Array.isArray(sq.answer)) {
                            sq.answer = sq.answer.filter(a => sq.options.some(o => o.label === a));
                        }
                        markModifiedIfImported(sq);
                        markModifiedIfImported(q);
                        renderQuestionListEditor();
                        return;
                    }

                    const optAdd = e.target.closest?.('[data-sub-opt-add]');
                    if (optAdd) {
                        if (sq.type !== 'multi') return;
                        if (!Array.isArray(sq.options)) sq.options = [];
                        const labels = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ'.split('');
                        const label = labels[sq.options.length] || String(sq.options.length + 1);
                        sq.options.push({ label, text: '' });
                        markModifiedIfImported(sq);
                        markModifiedIfImported(q);
                        renderQuestionListEditor();
                    }
                });

                list.addEventListener('input', (e) => {
                    const wrap = e.target.closest?.('.paper-mat-sub');
                    if (!wrap) return;
                    const sid = wrap.getAttribute('data-sub-id') || '';
                    const sq = findSub(sid);
                    if (!sq) return;
                    const t = e.target;
                    if (!(t instanceof HTMLInputElement)) return;
                    const idx = t.getAttribute('data-sub-opt-idx');
                    if (idx == null) return;
                    const i = Number(idx);
                    if (!Array.isArray(sq.options) || !sq.options[i]) return;
                    sq.options[i].text = t.value;
                    markModifiedIfImported(sq);
                    markModifiedIfImported(q);
                });
            }
            return;
        }

        const stem = document.getElementById('paper-q-stem');
        const analysis = document.getElementById('paper-q-analysis');
        const score = document.getElementById('paper-q-score');
        const abilityInput = document.getElementById('paper-q-ability-input');
        const abilityDropdown = document.getElementById('paper-q-ability-dropdown');
        const abilityDimEl = document.getElementById('paper-q-ability-dim');
        const abilityListEl = document.getElementById('paper-q-ability-list');
        const delBtn = document.getElementById('paper-q-delete');

        if (stem) stem.oninput = () => { q.stem = stem.value; markModifiedIfImported(q); renumber(); renderTypeTree(); };
        if (analysis) analysis.oninput = () => { q.analysis = analysis.value; markModifiedIfImported(q); };
        if (score) score.oninput = () => { q.score = score.value === '' ? null : Number(score.value); markModifiedIfImported(q); renderScorePanel(); };
        if (abilityInput && abilityDropdown && abilityDimEl && abilityListEl) {
            renderAbilityCascader({
                modelId: p.modelId,
                inputEl: abilityInput,
                dropdownEl: abilityDropdown,
                dimEl: abilityDimEl,
                listEl: abilityListEl,
                selectedId: q.tagId,
                dimStateKey: 'paperAbilityDim',
                onSelect: ({ id, dim, name }) => {
                    q.tagId = id;
                    q.tagDim = dim;
                    q.tagName = name;
                    markModifiedIfImported(q);
                    if (abilityInput) abilityInput.value = `${dim}${dim ? ' / ' : ''}${name}`;
                    renumber();
                    renderTypeTree();
                    renderScorePanel();
                }
            });

            if (!state.paperAbilityOutsideBound) {
                state.paperAbilityOutsideBound = true;
                document.addEventListener('click', (e) => {
                    const wrap = document.querySelector('.paper-ability-selector');
                    const dropdown = document.getElementById('paper-q-ability-dropdown');
                    if (!wrap || !dropdown) return;
                    if (!wrap.contains(e.target) && !dropdown.classList.contains('hidden')) {
                        dropdown.classList.add('hidden');
                    }
                });
            }
        }
        if (delBtn) delBtn.onclick = () => {
            const idx = p.questions.findIndex(x => x.id === q.id);
            if (idx !== -1) p.questions.splice(idx, 1);
            state.selected = p.questions[0]?.id || null;
            renumber();
            renderEditor();
        };

        if (q.type === 'single' || q.type === 'multi') {
            const addBtn = document.getElementById('paper-opt-add');
            const grid = document.querySelector('.paper-opt-grid');
            if (grid) {
                grid.addEventListener('input', (e) => {
                    const t = e.target;
                    if (!(t instanceof HTMLInputElement)) return;
                    const idx = t.getAttribute('data-opt-idx');
                    if (idx == null) return;
                    const i = Number(idx);
                    if (!q.options[i]) return;
                    q.options[i].text = t.value;
                    markModifiedIfImported(q);
                });
                grid.addEventListener('change', (e) => {
                    const t = e.target;
                    if (!(t instanceof HTMLInputElement)) return;
                    const ans = t.getAttribute('data-opt-answer');
                    if (!ans) return;
                    if (q.type === 'single') {
                        if (t.checked) q.answer = ans;
                    } else {
                        const checked = Array.from(document.querySelectorAll('input[name="paper-opt-answer"][data-opt-answer]:checked'))
                            .map(el => el.getAttribute('data-opt-answer'))
                            .filter(Boolean);
                        q.answer = checked;
                    }
                    markModifiedIfImported(q);
                });
                grid.addEventListener('click', (e) => {
                    const btn = e.target.closest('[data-opt-del]');
                    if (!btn) return;
                    const idx = Number(btn.getAttribute('data-opt-del'));
                    if (!Number.isFinite(idx)) return;
                    if (q.options.length <= 4) return;
                    q.options.splice(idx, 1);
                    ensureMinOptions(q, 4);
                    if (q.type === 'multi' && Array.isArray(q.answer)) {
                        q.answer = q.answer.filter(a => q.options.some(o => o.label === a));
                    }
                    markModifiedIfImported(q);
                    renderQuestionListEditor();
                });
            }
            if (addBtn) {
                addBtn.onclick = () => {
                    if (q.type !== 'multi') return;
                    const labels = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ'.split('');
                    const label = labels[q.options.length] || String(q.options.length + 1);
                    q.options.push({ label, text: '' });
                    markModifiedIfImported(q);
                    renderQuestionListEditor();
                };
            }
        }

        if (q.type === 'multi') {
            if (!q.multiScoring) q.multiScoring = { missMode: 'strict', missPercent: 0 };
            const pctInput = document.getElementById('paper-multi-miss-percent');
            const syncDisable = () => {
                const mode = String(document.querySelector('input[name="paper-multi-miss"]:checked')?.value || 'strict');
                q.multiScoring.missMode = mode === 'partial' ? 'partial' : 'strict';
                if (q.multiScoring.missMode !== 'partial') q.multiScoring.missPercent = 0;
                if (pctInput instanceof HTMLInputElement) {
                    pctInput.disabled = q.multiScoring.missMode !== 'partial';
                    if (q.multiScoring.missMode !== 'partial') pctInput.value = '0';
                }
                markModifiedIfImported(q);
            };
            Array.from(document.querySelectorAll('input[name="paper-multi-miss"]')).forEach(r => {
                r.addEventListener('change', () => syncDisable());
            });
            if (pctInput instanceof HTMLInputElement) {
                pctInput.addEventListener('input', () => {
                    const n = Number(String(pctInput.value).replace(/[^\d.]/g, ''));
                    const pct = Number.isFinite(n) ? Math.max(0, Math.min(100, n)) : 0;
                    q.multiScoring.missPercent = pct;
                    pctInput.value = String(pct);
                    markModifiedIfImported(q);
                });
            }
            syncDisable();
        }

        if (q.type === 'judge') {
            Array.from(document.querySelectorAll('input[name="paper-judge"]')).forEach(r => {
                r.addEventListener('change', () => {
                    if (!(r instanceof HTMLInputElement) || !r.checked) return;
                    q.answer = r.value === '1';
                    markModifiedIfImported(q);
                });
            });
        }

        if (q.type === 'blank') {
            const inp = document.getElementById('paper-blank-answers');
            if (inp) inp.oninput = () => { q.blankAnswers = String(inp.value || '').split('|').map(s => s.trim()).filter(Boolean); markModifiedIfImported(q); };
        }

        if (q.type === 'essay') {
            const ref = document.getElementById('paper-essay-ref');
            const rubric = document.getElementById('paper-essay-rubric');
            if (ref) ref.oninput = () => { q.refAnswer = ref.value; markModifiedIfImported(q); };
            if (rubric) rubric.oninput = () => { q.rubric = rubric.value; markModifiedIfImported(q); };
            const aiBtn = document.getElementById('paper-essay-ai-score-btn');
            if (aiBtn) {
                aiBtn.onclick = async () => {
                    const parsed = parseEssayRubricScore(q.rubric);
                    if (parsed.ok) {
                        q.score = parsed.total;
                        markModifiedIfImported(q);
                        const scoreEl = document.getElementById('paper-q-score');
                        if (scoreEl) scoreEl.value = String(parsed.total);
                        renderScoreConfigPanel();
                        renderScorePanel();
                        return;
                    }
                    const p = state.paper;
                    const max = Number.isFinite(Number(q.score)) && Number(q.score) > 0
                        ? Number(q.score)
                        : Number(p?.scoring?.byType?.essay) || 0;
                    const v = await askEssayScoreManually(max, parsed.msg || '');
                    if (v == null) return;
                    q.score = v;
                    markModifiedIfImported(q);
                    const scoreEl = document.getElementById('paper-q-score');
                    if (scoreEl) scoreEl.value = String(v);
                    renderScoreConfigPanel();
                    renderScorePanel();
                };
            }
        }
    };

    const renderSideSummary = () => {
        const { editorNameText, btnPublish } = els();
        const p = state.paper;
        if (!p) return;
        if (editorNameText) editorNameText.textContent = String(p.name || '');
        if (btnPublish) {
            btnPublish.disabled = !canPublish();
        }
    };

    const canPublish = () => {
        const p = state.paper;
        if (!p) return false;
        if (!p.name) return false;
        if (p.type === 'evaluation' && !p.modelId) return false;
        if (!p.questions.length) return false;
        for (const q of p.questions) {
            if (q.type === 'material') {
                if (!String(q.stem || '').trim()) return false;
                const subs = Array.isArray(q.subQuestions) ? q.subQuestions : [];
                if (!subs.length) return false;
                for (const sq of subs) {
                    if (!String(sq.stem || '').trim()) return false;
                    if (p.type === 'evaluation' && !sq.tagId) return false;
                    if (sq.type === 'single') {
                        ensureMinOptions(sq, 4);
                        if (sq.options.some(o => !String(o.text || '').trim())) return false;
                        if (!sq.answer) return false;
                    }
                    if (sq.type === 'multi') {
                        ensureMinOptions(sq, 4);
                        if (sq.options.some(o => !String(o.text || '').trim())) return false;
                        if (!Array.isArray(sq.answer) || sq.answer.length < 2) return false;
                    }
                    if (sq.type === 'judge') {
                        if (sq.answer !== true && sq.answer !== false) return false;
                    }
                    if (sq.type === 'blank') {
                        const ok = Array.isArray(sq.blankAnswers) && sq.blankAnswers.some(a => String(a || '').trim());
                        if (!ok) return false;
                    }
                    if (sq.type === 'essay' && p.type === 'evaluation') {
                        if (!String(sq.refAnswer || '').trim()) return false;
                        if (!String(sq.rubric || '').trim()) return false;
                    }
                }
                continue;
            }

            if (!String(q.stem || '').trim()) return false;
            if (p.type === 'evaluation') {
                if (!q.tagId) return false;
            }
            if (q.type === 'single') {
                ensureMinOptions(q, 4);
                if (q.options.some(o => !String(o.text || '').trim())) return false;
                if (!q.answer) return false;
            }
            if (q.type === 'multi') {
                ensureMinOptions(q, 4);
                if (q.options.some(o => !String(o.text || '').trim())) return false;
                if (!Array.isArray(q.answer) || q.answer.length < 2) return false;
            }
            if (q.type === 'judge') {
                if (q.answer !== true && q.answer !== false) return false;
            }
            if (q.type === 'blank') {
                const ok = Array.isArray(q.blankAnswers) && q.blankAnswers.some(a => String(a || '').trim());
                if (!ok) return false;
            }
            if (q.type === 'essay' && p.type === 'evaluation') {
                if (!String(q.refAnswer || '').trim()) return false;
                if (!String(q.rubric || '').trim()) return false;
            }
        }
        return true;
    };

    const readQtyInputs = (prefix) => {
        const getNum = (id) => Number(document.getElementById(id)?.value || 0);
        return {
            single: getNum(`${prefix}-qty-single`),
            multi: getNum(`${prefix}-qty-multi`),
            judge: getNum(`${prefix}-qty-judge`),
            blank: getNum(`${prefix}-qty-blank`),
            essay: getNum(`${prefix}-qty-essay`),
            material: getNum(`${prefix}-qty-material`)
        };
    };

    const readRatioInputs = (prefix) => {
        const getNum = (id) => {
            const v = Number(document.getElementById(id)?.value || 0);
            const n = Number.isFinite(v) ? Math.floor(v) : 0;
            return Math.max(0, Math.min(100, n));
        };
        return {
            easy: getNum(`${prefix}-ratio-easy`),
            medium: getNum(`${prefix}-ratio-medium`),
            hard: getNum(`${prefix}-ratio-hard`),
            veryhard: getNum(`${prefix}-ratio-veryhard`)
        };
    };

    const renderAbilityCascader = ({ modelId, inputEl, dropdownEl, dimEl, listEl, selectedId, onSelect, dimStateKey, getBadgeHtml }) => {
        if (!inputEl || !dropdownEl || !dimEl || !listEl) return;
        const tree = getAbilityTree(modelId);
        const idToDim = new Map();
        const idToName = new Map();
        tree.forEach(d => (d.abilities || []).forEach(a => {
            idToDim.set(String(a.id), d.dim);
            idToName.set(String(a.id), a.name);
        }));

        const render = () => {
            if (!tree.length) {
                dimEl.innerHTML = '<div class="cascading-empty">无数据</div>';
                listEl.innerHTML = '<div class="cascading-empty">无数据</div>';
                return;
            }
            if (!state[dimStateKey]) {
                state[dimStateKey] = selectedId ? (idToDim.get(String(selectedId)) || '') : (tree[0]?.dim || '');
            }
            if (!state[dimStateKey]) state[dimStateKey] = tree[0]?.dim || '';

            dimEl.innerHTML = tree.map(d => {
                const active = d.dim === state[dimStateKey] ? 'active' : '';
                return `<div class="cascading-item ${active}" data-dim="${encodeURIComponent(d.dim)}">${escapeHtml(d.dim)}</div>`;
            }).join('');
            Array.from(dimEl.querySelectorAll('.cascading-item')).forEach(el => {
                el.addEventListener('click', (e) => {
                    e.stopPropagation();
                    state[dimStateKey] = decodeURIComponent(el.getAttribute('data-dim') || '');
                    render();
                });
            });

            const current = tree.find(d => d.dim === state[dimStateKey]) || tree[0];
            const list = current?.abilities || [];
            listEl.innerHTML = list.map(a => {
                const active = String(a.id) === String(selectedId) ? 'active' : '';
                const badge = typeof getBadgeHtml === 'function' ? (getBadgeHtml(String(a.id)) || '') : '';
                return `<div class="cascading-item ${active}" data-aid="${encodeURIComponent(String(a.id))}"><span class="paper-ability-name">${escapeHtml(a.name)}</span>${badge}</div>`;
            }).join('');
            Array.from(listEl.querySelectorAll('.cascading-item')).forEach(el => {
                el.addEventListener('click', (e) => {
                    e.stopPropagation();
                    const id = decodeURIComponent(el.getAttribute('data-aid') || '');
                    const dim = idToDim.get(String(id)) || state[dimStateKey] || '';
                    const name = idToName.get(String(id)) || '';
                    onSelect({ id, dim, name });
                    dropdownEl.classList.add('hidden');
                });
            });
        };

        inputEl.onclick = (e) => {
            e.stopPropagation();
            const hidden = dropdownEl.classList.contains('hidden');
            if (hidden) {
                dropdownEl.classList.remove('hidden');
                state[dimStateKey] = '';
                render();
            } else {
                dropdownEl.classList.add('hidden');
            }
        };
    };

    const getMaterialDisplayPath = (m) => {
        const course = String(m?.courseName || m?.courseId || m?.course || '').trim();
        const path = String(m?.path || '').trim();
        if (course && path) return `${course} / ${path}`;
        if (course) return course;
        if (path) return path;
        return '未分类';
    };

    const getMaterialItems = () => {
        const items = Array.isArray(state.materialCatalog?.items) ? state.materialCatalog.items : [];
        if (items.length) return items;
        // 后端素材中心未配置/不可用时，回退到旧的 mock 素材（便于演示/不阻塞功能）
        const legacy = Array.isArray(state.materials) ? state.materials : [];
        return legacy.map(m => ({
            refId: String(m?.id || ''),
            name: String(m?.name || ''),
            mime: String(m?.type || ''),
            updatedAt: '',
            courseId: '',
            courseName: String(m?.course || ''),
            path: ''
        })).filter(x => x.refId);
    };

    const ensureMaterialCatalogLoaded = async (q) => {
        const qq = String(q == null ? '' : q).trim();
        const now = Date.now();
        const cachedQ = String(state.materialCatalog?.lastQ || '');
        const cachedAt = Number(state.materialCatalog?.loadedAt || 0);
        if (qq === cachedQ && now - cachedAt < 30_000 && Array.isArray(state.materialCatalog?.items) && state.materialCatalog.items.length) return;
        try {
            const params = new URLSearchParams();
            if (qq) params.set('q', qq);
            params.set('pageSize', '200');
            const list = await apiRequest(`/api/materials?${params.toString()}`);
            if (Array.isArray(list)) {
                state.materialCatalog.items = list.map(x => ({
                    refId: String(x?.refId || x?.id || ''),
                    name: String(x?.name || ''),
                    mime: String(x?.mime || ''),
                    updatedAt: String(x?.updatedAt || ''),
                    courseId: String(x?.courseId || ''),
                    courseName: String(x?.courseName || ''),
                    path: String(x?.path || '')
                })).filter(x => x.refId);
                state.materialCatalog.loadedAt = now;
                state.materialCatalog.lastQ = qq;
                return;
            }
        } catch {
        }
        state.materialCatalog.items = [];
        state.materialCatalog.loadedAt = now;
        state.materialCatalog.lastQ = qq;
    };

    const buildMaterialTree = (items, q) => {
        const query = String(q || '').trim().toLowerCase();
        const list = Array.isArray(items) ? items : [];
        const filtered = !query ? list : list.filter(m => {
            const name = String(m?.name || '').toLowerCase();
            const path = getMaterialDisplayPath(m).toLowerCase();
            return name.includes(query) || path.includes(query);
        });

        const nodeMap = new Map();
        const nodes = [];
        const addNode = (key, label, level, refIds) => {
            const n = { key, label, level, refIds: Array.from(new Set(refIds || [])) };
            nodeMap.set(String(key), n);
            nodes.push(n);
        };
        addNode('__all__', '全部', 0, filtered.map(m => String(m.refId)));

        const byCourse = new Map();
        filtered.forEach(m => {
            const cid = String(m.courseName || m.courseId || '未分类').trim() || '未分类';
            if (!byCourse.has(cid)) byCourse.set(cid, []);
            byCourse.get(cid).push(m);
        });

        Array.from(byCourse.keys()).sort().forEach(cid => {
            const courseKey = `course:${cid}`;
            const courseItems = byCourse.get(cid) || [];
            addNode(courseKey, cid, 0, courseItems.map(m => String(m.refId)));

            const folderMap = new Map();
            courseItems.forEach(m => {
                const p = String(m.path || '').trim();
                if (!p) return;
                const segs = p.split(/[\\/>\|]/).map(s => s.trim()).filter(Boolean);
                let acc = '';
                segs.forEach((seg) => {
                    acc = acc ? `${acc}/${seg}` : seg;
                    const k = `folder:${cid}:${acc}`;
                    if (!folderMap.has(k)) folderMap.set(k, { label: seg, refIds: [] });
                    folderMap.get(k).refIds.push(String(m.refId));
                });
            });
            Array.from(folderMap.keys()).sort((a, b) => a.localeCompare(b)).forEach(k => {
                const f = folderMap.get(k);
                const level = (k.split(':')[2] || '').split('/').filter(Boolean).length;
                addNode(k, f.label, level, f.refIds);
            });
        });

        return { nodes, nodeMap };
    };

    const renderAiMaterialPicker = () => {
        const { aiMaterialInput, aiMaterialDropdown, aiMaterialCourse, aiMaterialList, aiMaterialSelected, aiMaterialSearch } = els();
        if (!aiMaterialInput || !aiMaterialDropdown || !aiMaterialCourse || !aiMaterialList) return;

        if (aiMaterialSearch && !aiMaterialSearch.dataset.bound) {
            aiMaterialSearch.dataset.bound = '1';
            aiMaterialSearch.addEventListener('input', () => {
                const q = String(aiMaterialSearch.value || '').trim();
                state.aiMaterialSearchQ = q;
                if (state._materialSearchTimer) clearTimeout(state._materialSearchTimer);
                state._materialSearchTimer = setTimeout(() => {
                    ensureMaterialCatalogLoaded(q).finally(() => render());
                }, 250);
            });
        }

        const render = () => {
            const selectedSet = new Set((state.aiConfig.materialIds || []).map(String));
            const items = getMaterialItems();
            const tree = buildMaterialTree(items, state.aiMaterialSearchQ);
            if (!state.aiMaterialSelectedNode) state.aiMaterialSelectedNode = '__all__';
            if (!tree.nodeMap.has(String(state.aiMaterialSelectedNode))) state.aiMaterialSelectedNode = '__all__';

            aiMaterialCourse.innerHTML = tree.nodes.map(n => {
                const active = String(n.key) === String(state.aiMaterialSelectedNode) ? 'active' : '';
                const ids = n.refIds || [];
                const hasAny = ids.some(id => selectedSet.has(String(id)));
                const hasAll = ids.length > 0 && ids.every(id => selectedSet.has(String(id)));
                const ck = hasAll ? 'checked' : '';
                const ind = (!hasAll && hasAny) ? 'data-ind="1"' : '';
                const pad = 10 + (Number(n.level) || 0) * 14;
                return `
                    <div class="cascading-item ${active}" data-node="${escapeHtml(String(n.key))}" style="padding-left:${pad}px;">
                        <input type="checkbox" class="qb-ai-parent-check" data-node-check="${escapeHtml(String(n.key))}" ${ck} ${ind}>
                        <span class="t">${escapeHtml(String(n.label || ''))}</span>
                    </div>
                `;
            }).join('');
            Array.from(aiMaterialCourse.querySelectorAll('.cascading-item')).forEach(el => {
                el.addEventListener('click', (e) => {
                    e.stopPropagation();
                    if (e.target && (e.target instanceof HTMLInputElement)) return;
                    state.aiMaterialSelectedNode = String(el.getAttribute('data-node') || '');
                    render();
                });
            });

            Array.from(aiMaterialCourse.querySelectorAll('input[data-node-check]')).forEach(cb => {
                const key = String(cb.getAttribute('data-node-check') || '');
                const node = tree.nodeMap.get(key);
                if (!node) return;
                if (cb.getAttribute('data-ind') === '1') cb.indeterminate = true;
                cb.addEventListener('change', (e) => {
                    e.stopPropagation();
                    const ids = node.refIds || [];
                    const set = new Set((state.aiConfig.materialIds || []).map(String));
                    if (cb.checked) ids.forEach(id => set.add(String(id)));
                    else ids.forEach(id => set.delete(String(id)));
                    state.aiConfig.materialIds = Array.from(set);
                    state.aiMaterialSelectedIds = state.aiConfig.materialIds.slice();
                    syncAiMaterialInput(items);
                    renderAiAdvancedTable();
                    render();
                });
            });

            const pickedNode = tree.nodeMap.get(String(state.aiMaterialSelectedNode));
            const showIds = pickedNode ? new Set((pickedNode.refIds || []).map(String)) : new Set();
            const list = items.filter(m => showIds.has(String(m.refId || '')));
            if (!list.length) {
                aiMaterialList.innerHTML = '<div class="cascading-empty">无数据</div>';
            } else {
                aiMaterialList.innerHTML = list.map(m => {
                    const id = String(m.refId || '');
                    const checked = selectedSet.has(id) ? 'checked' : '';
                    const path = getMaterialDisplayPath(m);
                    return `<label class="qb-ai-item"><input type="checkbox" value="${escapeHtml(id)}" ${checked}><span title="${escapeHtml(path)}">${escapeHtml(String(m.name || ''))}</span></label>`;
                }).join('');
                Array.from(aiMaterialList.querySelectorAll('input[type="checkbox"]')).forEach(cb => {
                    cb.addEventListener('change', () => {
                        const id = String(cb.value);
                        const set = new Set((state.aiConfig.materialIds || []).map(String));
                        if (cb.checked) set.add(id);
                        else set.delete(id);
                        state.aiConfig.materialIds = Array.from(set);
                        state.aiMaterialSelectedIds = state.aiConfig.materialIds.slice();
                        syncAiMaterialInput(items);
                        renderAiAdvancedTable();
                        render();
                    });
                });
            }
        };

        const syncAiMaterialInput = (items) => {
            const list = Array.isArray(items) ? items : getMaterialItems();
            const ids = (state.aiConfig.materialIds || []).map(String);
            const n = ids.length;
            if (!n) aiMaterialInput.value = '';
            else if (n === 1) {
                const m = list.find(x => String(x?.refId || '') === String(ids[0]));
                aiMaterialInput.value = m ? `${getMaterialDisplayPath(m)} / ${String(m.name || '')}` : '已选 1 个';
            } else {
                aiMaterialInput.value = `已选 ${n} 个`;
            }
            if (aiMaterialSelected) {
                aiMaterialSelected.innerHTML = ids.map(id => {
                    const m = list.find(x => String(x?.refId || '') === String(id));
                    const text = m ? `${getMaterialDisplayPath(m)} / ${String(m.name || '')}` : id;
                    return `
                        <span class="qb-tag">
                            ${escapeHtml(text)}
                            <i class="ri-close-line" style="margin-left: 4px; cursor: pointer" data-paper-ai-material-remove="${escapeHtml(String(id))}"></i>
                        </span>
                    `;
                }).join('');
            }
        };

        aiMaterialInput.onclick = (e) => {
            e.stopPropagation();
            const hidden = aiMaterialDropdown.classList.contains('hidden');
            if (hidden) {
                aiMaterialDropdown.classList.remove('hidden');
                ensureMaterialCatalogLoaded(String(aiMaterialSearch?.value || '')).finally(() => render());
            } else {
                aiMaterialDropdown.classList.add('hidden');
            }
        };

        syncAiMaterialInput(getMaterialItems());
    };

    const switchImportTab = (tab) => {
        const { importTabBtns, importManualWrap, importSystemWrap, importManualMsg, importSystemMsg, importRelaxLog } = els();
        state.importTab = tab;
        importTabBtns.forEach(b => b.classList.toggle('active', b.getAttribute('data-paper-import-tab') === tab));
        if (importManualWrap) importManualWrap.style.display = tab === 'manual' ? '' : 'none';
        if (importSystemWrap) importSystemWrap.style.display = tab === 'system' ? '' : 'none';
        if (importManualMsg) importManualMsg.textContent = '';
        if (importSystemMsg) importSystemMsg.textContent = '';
        if (importRelaxLog) importRelaxLog.textContent = '';
        if (tab === 'manual') renderImportList();
        else renderDrawPickers();
    };

    const renderImportList = () => {
        const { importList, importTypeFilter, importDiffFilter, importKeyword } = els();
        if (!importList) return;
        const p = state.paper;
        if (!p) return;
        const bank = getBankQuestions();
        const type = String(importTypeFilter?.value || '');
        const diff = String(importDiffFilter?.value || '');
        const kw = String(importKeyword?.value || '').trim().toLowerCase();
        const isEval = p.type === 'evaluation';
        const modelId = p.modelId;
        const allowedAbilityIds = new Set();
        if (isEval) {
            getAbilityTree(modelId).forEach(d => (d.abilities || []).forEach(a => allowedAbilityIds.add(String(a.id))));
        }

        const filtered = bank.filter(q => {
            if (type && String(q.type) !== type) return false;
            if (diff && String(q.difficulty) !== diff) return false;
            const text = `${q.title || ''} ${q.content || ''} ${q.fullContent || ''}`.toLowerCase();
            if (kw && !text.includes(kw)) return false;
            if (isEval) {
                const tag = Array.isArray(q.tags) ? q.tags[0] : null;
                if (!tag) return false;
                if (!allowedAbilityIds.has(String(tag.id))) return false;
            }
            return true;
        }).slice(0, 200);

        importList.innerHTML = filtered.map(q => {
            const tag = Array.isArray(q.tags) ? q.tags[0] : null;
            const tagText = tag ? escapeHtml(tag.name) : '-';
            const checked = state.importSelectedIds.has(String(q.id)) ? 'checked' : '';
            const stem = escapeHtml(String(q.content || '').trim()).slice(0, 34) || '—';
            return `
                <div class="paper-import-row">
                    <input type="checkbox" data-bank-id="${escapeHtml(q.id)}" ${checked}>
                    <div class="t">${escapeHtml(getTypeLabel(q.type))}</div>
                    <div class="t">${escapeHtml(getDifficultyLabel(q.difficulty))}</div>
                    <div class="s">${stem} <span class="t">（${tagText}）</span></div>
                </div>
            `;
        }).join('');

        Array.from(importList.querySelectorAll('input[type="checkbox"][data-bank-id]')).forEach(cb => {
            cb.addEventListener('change', () => {
                const id = String(cb.getAttribute('data-bank-id'));
                if (cb.checked) state.importSelectedIds.add(id);
                else state.importSelectedIds.delete(id);
            });
        });
    };

    const renderDrawPickers = () => {
        const p = state.paper;
        const { drawEvalRow } = els();
        if (!p || !drawEvalRow) return;
        drawEvalRow.style.display = '';
        renderDrawGroupPicker();
    };

    const renderDrawAbilityPicker = () => {
        const p = state.paper;
        const { drawAbilityInput, drawAbilityDropdown, drawAbilityDim, drawAbilityList } = els();
        if (!p || p.type !== 'evaluation') return;
        renderAbilityCascader({
            modelId: p.modelId,
            inputEl: drawAbilityInput,
            dropdownEl: drawAbilityDropdown,
            dimEl: drawAbilityDim,
            listEl: drawAbilityList,
            selectedId: state.drawAbilityId,
            dimStateKey: 'drawAbilityDim',
            onSelect: ({ id, dim, name }) => {
                state.drawAbilityId = id;
                state.drawAbilityDimName = dim;
                state.drawAbilityName = name;
                if (drawAbilityInput) drawAbilityInput.value = `${dim}${dim ? ' / ' : ''}${name}`;
            }
        });
    };

    const renderGroupCascader = ({ dropdownEl, cols, pathStateKey, inputEl, onSelect, includeAllOption = false }) => {
        if (!dropdownEl || !cols || cols.length < 1 || !inputEl) return;
        const rawGroups = getGroups();
        const groups = includeAllOption
            ? [{ id: '__all__', name: '全部', children: [] }].concat(rawGroups)
            : rawGroups;

        const renderLevel = (level, nodes) => {
            const el = cols[level - 1];
            if (!el) return;
            el.innerHTML = '';
            if (!nodes || !nodes.length) {
                el.innerHTML = '<div class="cascading-empty">无数据</div>';
                return;
            }
            nodes.forEach(node => {
                const item = document.createElement('div');
                item.className = 'cascading-item';
                const activeNode = state[pathStateKey]?.[level - 1];
                if (activeNode && activeNode.id === node.id) item.classList.add('active');
                item.textContent = node.name;
                item.onclick = (e) => {
                    e.stopPropagation();
                    state[pathStateKey] = (state[pathStateKey] || []).slice(0, level - 1).concat(node);
                    inputEl.value = (state[pathStateKey] || []).map(n => n.name).join(' / ');
                    if (typeof onSelect === 'function') onSelect(node.id);
                    for (let i = level; i < cols.length; i += 1) if (cols[i]) cols[i].innerHTML = '';
                    const children = Array.isArray(node.children) ? node.children : [];
                    if (children.length && level < cols.length) renderLevel(level + 1, children);
                    renderLevel(level, nodes);
                };
                el.appendChild(item);
            });
        };

        renderLevel(1, groups);
        for (let i = 2; i <= cols.length; i += 1) {
            const selected = state[pathStateKey]?.[i - 2];
            const children = selected && Array.isArray(selected.children) ? selected.children : [];
            renderLevel(i, children);
        }

        inputEl.onclick = (e) => {
            e.stopPropagation();
            const hidden = dropdownEl.classList.contains('hidden');
            if (hidden) dropdownEl.classList.remove('hidden');
            else dropdownEl.classList.add('hidden');
        };
    };

    const renderDrawGroupPicker = () => {
        const { drawGroupInput, drawGroupDropdown, drawGroupSearch, drawGroupCols, drawStats } = els();
        if (!drawGroupInput || !drawGroupDropdown || !drawGroupCols) return;

        const groups = getGroups();
        const flat = [];
        const walk = (nodes, path) => {
            (nodes || []).forEach(n => {
                const next = path.concat(n);
                flat.push({ id: n.id, name: n.name, pathText: next.map(x => x.name).join(' / '), level: next.length });
                if (Array.isArray(n.children) && n.children.length) walk(n.children, next);
            });
        };
        walk(groups, []);

        const selected = new Set((state.drawGroupIds || []).map(v => String(v)));
        const q = String(state.drawGroupQuery || '').trim().toLowerCase();
        if (drawGroupSearch) drawGroupSearch.value = String(state.drawGroupQuery || '');
        const selectedText = flat
            .filter(x => selected.has(String(x.id)))
            .map(x => x.pathText)
            .join('，');
        drawGroupInput.value = selectedText;
        if (drawStats) {
            const ids = Array.isArray(state.drawGroupIds) ? state.drawGroupIds : [];
            if (!ids.length) {
                drawStats.textContent = '';
            } else {
                const groupSet = new Set();
                ids.forEach(id => {
                    collectGroupIdsInclusive(id).forEach(v => groupSet.add(v));
                });
                const counts = { single: 0, multi: 0, blank: 0, judge: 0, essay: 0, material: 0 };
                let total = 0;
                getBankQuestions().forEach(q => {
                    if (!groupSet.has(Number(q.group))) return;
                    total += 1;
                    const t = String(q.type || '');
                    if (t in counts) counts[t] += 1;
                });
                drawStats.textContent = `共${total}道题，${counts.single}道单选题、${counts.multi}道多选题、${counts.blank}道填空题、${counts.judge}道判断题、${counts.essay}道问答题、${counts.material}道材料题。`;
            }
        }

        const cols = drawGroupCols.filter(Boolean);
        cols.forEach(c => (c.innerHTML = ''));

        const toggleId = (id, checked) => {
            const set = new Set((state.drawGroupIds || []).map(v => String(v)));
            if (checked) set.add(String(id));
            else set.delete(String(id));
            state.drawGroupIds = Array.from(set);
        };

        if (q) {
            const visible = flat.filter(x => String(x.pathText || '').toLowerCase().includes(q) || String(x.name || '').toLowerCase().includes(q));
            const html = visible.map(x => {
                const checked = selected.has(String(x.id)) ? 'checked' : '';
                return `
                    <div class="cascading-item search-result" data-search-id="${escapeHtml(x.id)}">
                        <div style="display:flex;justify-content:space-between;gap:10px;align-items:center;width:100%;">
                            <div class="match-name">${escapeHtml(x.name)}</div>
                            <input type="checkbox" data-group-check value="${escapeHtml(x.id)}" ${checked}>
                        </div>
                        <div class="match-path">${escapeHtml(x.pathText)}</div>
                    </div>
                `;
            }).join('') || '<div class="cascading-empty">无数据</div>';
            if (cols[0]) cols[0].innerHTML = `<div class="search-results-list">${html}</div>`;
        } else {
            const path = Array.isArray(state.drawGroupPath) ? state.drawGroupPath : [];
            const getNodesByPath = (level) => {
                if (level === 1) return groups || [];
                const prev = path[level - 2];
                if (!prev) return [];
                return Array.isArray(prev.children) ? prev.children : [];
            };
            for (let level = 1; level <= cols.length; level += 1) {
                const nodes = getNodesByPath(level);
                const col = cols[level - 1];
                if (!col) continue;
                if (!nodes.length) {
                    col.innerHTML = '<div class="cascading-empty">无数据</div>';
                    continue;
                }
                col.innerHTML = nodes.map(n => {
                    const active = path[level - 1] && String(path[level - 1].id) === String(n.id) ? 'active' : '';
                    const checked = selected.has(String(n.id)) ? 'checked' : '';
                    const hasChildren = Array.isArray(n.children) && n.children.length;
                    return `
                        <div class="cascading-item ${active}" data-level="${level}" data-group-id="${escapeHtml(n.id)}">
                            <span>${escapeHtml(n.name)}</span>
                            <span style="display:inline-flex;gap:8px;align-items:center;">
                                <input type="checkbox" data-group-check value="${escapeHtml(n.id)}" ${checked}>
                                ${hasChildren ? '<span style="color:rgba(17,17,17,0.35)">›</span>' : '<span style="width:10px;"></span>'}
                            </span>
                        </div>
                    `;
                }).join('');
            }
        }

        cols.forEach(col => {
            Array.from(col.querySelectorAll('input[data-group-check]')).forEach(cb => {
                cb.addEventListener('click', (e) => e.stopPropagation());
                cb.addEventListener('change', () => {
                    toggleId(cb.value, cb.checked);
                    renderDrawGroupPicker();
                });
            });
            Array.from(col.querySelectorAll('.cascading-item[data-group-id]')).forEach(item => {
                item.addEventListener('click', () => {
                    const level = Number(item.getAttribute('data-level'));
                    const id = item.getAttribute('data-group-id');
                    if (!Number.isFinite(level) || !id) return;
                    const path = Array.isArray(state.drawGroupPath) ? state.drawGroupPath.slice(0, level - 1) : [];
                    const found = findGroupPathById(id);
                    if (!found || !found.length) return;
                    state.drawGroupPath = found.slice(0, level);
                    renderDrawGroupPicker();
                });
            });
        });

        if (drawGroupSearch && !drawGroupSearch.dataset.bound) {
            drawGroupSearch.dataset.bound = '1';
            drawGroupSearch.addEventListener('input', () => {
                state.drawGroupQuery = String(drawGroupSearch.value || '');
                renderDrawGroupPicker();
            });
            drawGroupSearch.addEventListener('click', (e) => e.stopPropagation());
        }

        drawGroupInput.onclick = (e) => {
            e.stopPropagation();
            const hidden = drawGroupDropdown.classList.contains('hidden');
            if (hidden) drawGroupDropdown.classList.remove('hidden');
            else drawGroupDropdown.classList.add('hidden');
        };

        if (!state.drawGroupOutsideBound) {
            state.drawGroupOutsideBound = true;
            document.addEventListener('click', (e) => {
                const modal = document.getElementById('paper-library-import-modal');
                if (!modal || modal.classList.contains('hidden')) return;
                const wrap = e.target.closest?.('.paper-draw-group-selector');
                if (wrap) return;
                drawGroupDropdown.classList.add('hidden');
            });
        }
    };

    const syncSaveBankGroupInput = () => {
        const { saveBankGroupInput } = els();
        if (!saveBankGroupInput) return;
        saveBankGroupInput.value = (state.saveBankGroupPath || []).map(n => n.name).join(' / ');
    };

    const renderSaveBankSummary = () => {
        const { saveBankSummary } = els();
        if (!saveBankSummary) return;
        const p = state.paper;
        if (!p) return;
        const qb = window.QuestionBankManager;
        const bankQuestions = qb && Array.isArray(qb.questions) ? qb.questions : [];
        const bankFpMap = new Map();
        const bankIdToStem = new Map();
        bankQuestions.forEach(bq => {
            const fp = fingerprintBankQuestion(bq);
            if (!fp) return;
            if (!bankFpMap.has(fp)) bankFpMap.set(fp, []);
            bankFpMap.get(fp).push(String(bq?.id || ''));
            bankIdToStem.set(String(bq?.id || ''), String(bq?.fullContent || bq?.content || '').trim());
        });

        const eligibleRaw = p.questions.filter(q => q.source === 'new' || q.source === 'ai' || (q.source === 'bank' && q.modified));
        const seen = new Map();
        let collapsed = 0;
        const eligible = [];
        eligibleRaw.forEach(q => {
            const fp = fingerprintPaperQuestion(q);
            if (seen.has(fp)) {
                collapsed += 1;
                return;
            }
            seen.set(fp, true);
            eligible.push({ q, fp });
        });

        const a = eligibleRaw.filter(q => q.source === 'ai').length;
        const n = eligibleRaw.filter(q => q.source === 'new').length;
        const m = eligibleRaw.filter(q => q.source === 'bank' && q.modified).length;
        const duplicateCount = eligible.reduce((s, it) => s + (bankFpMap.has(it.fp) ? 1 : 0), 0);
        saveBankSummary.innerHTML = `
            <div>本次可回存题库题目：${eligible.length} 道（AI出题 ${a}，新建题目 ${n}，导入后修改 ${m}）</div>
            <div class="t">回存为新题，不影响原题库题。</div>
            ${duplicateCount ? `<div class="paper-savebank-tip">检测到疑似重复题：${duplicateCount} 道（默认不勾选，可手动强制回存）</div>` : ''}
            <div class="paper-savebank-list">
                ${eligible.length ? eligible.map(({ q, fp }) => {
                    const id = String(q?.id || '');
                    const type = escapeHtml(getTypeLabel(q?.type));
                    const stem = escapeHtml(String(q?.stem || '').replace(/<[^>]*>?/gm, '').trim().slice(0, 60) || '—');
                    const dupHit = bankFpMap.get(fp) || null;
                    const checked = dupHit ? '' : 'checked';
                    const dupBadge = dupHit ? `<button class="paper-savebank-dup" type="button" data-savebank-dup-toggle="0">疑似重复（${dupHit.length}）</button>` : '';
                    const dupList = dupHit ? `
                        <div class="paper-savebank-dup-list hidden">
                            ${dupHit.slice(0, 8).map(bid => {
                                const fullStem = bankIdToStem.get(String(bid)) || '';
                                const stemText = escapeHtml(fullStem || '—');
                                return `<div class="paper-savebank-dup-stem">${stemText}</div>`;
                            }).join('')}
                            ${dupHit.length > 8 ? `<div class="paper-savebank-dup-more">仅展示前 8 条命中</div>` : ''}
                        </div>
                    ` : '';
                    return `
                        <label class="paper-savebank-item">
                            <input type="checkbox" data-savebank-pick value="${escapeHtml(id)}" ${checked}>
                            <span class="paper-savebank-item-text">[${type}] ${stem}</span>
                            ${dupBadge}
                        </label>
                        ${dupList}
                    `;
                }).join('') : '<div class="paper-savebank-empty">暂无可回存题目</div>'}
            </div>
        `;

        if (!saveBankSummary.dataset.boundDupToggle) {
            saveBankSummary.dataset.boundDupToggle = '1';
            saveBankSummary.addEventListener('click', (e) => {
                const btn = e.target.closest?.('button.paper-savebank-dup');
                if (!btn) return;
                e.preventDefault();
                e.stopPropagation();
                const row = btn.closest?.('.paper-savebank-item');
                if (!row) return;
                const list = row.nextElementSibling;
                if (!list || !list.classList.contains('paper-savebank-dup-list')) return;
                const open = !list.classList.contains('hidden');
                if (open) {
                    list.classList.add('hidden');
                    btn.textContent = btn.textContent.replace('收起', '疑似重复');
                } else {
                    list.classList.remove('hidden');
                    const base = btn.textContent.replace('疑似重复', '').trim();
                    btn.textContent = `收起${base ? ' ' + base : ''}`.trim();
                }
            });
        }
    };

    const renderSaveBankGroupCascader = () => {
        const { saveBankGroupInput, saveBankGroupDropdown, saveBankGroupCols } = els();
        if (!saveBankGroupInput || !saveBankGroupDropdown || !saveBankGroupCols) return;
        renderGroupCascader({
            dropdownEl: saveBankGroupDropdown,
            cols: saveBankGroupCols,
            pathStateKey: 'saveBankGroupPath',
            inputEl: saveBankGroupInput,
            includeAllOption: true,
            onSelect: (id) => { state.saveBankGroupId = id; }
        });
    };

    const confirmSaveBank = async () => {
        const { saveBankMsg } = els();
        const p = state.paper;
        if (!p) return;
        const rawGroupId = state.saveBankGroupId;
        const groupId = rawGroupId === '__all__' ? 0 : Number(rawGroupId);
        if (!Number.isFinite(groupId)) {
            if (saveBankMsg) saveBankMsg.textContent = '请选择保存到题库分组';
            return;
        }
        const qb = window.QuestionBankManager;
        if (!qb || !Array.isArray(qb.questions)) {
            if (saveBankMsg) saveBankMsg.textContent = '题库模块未初始化';
            return;
        }
        const today = getToday();
        const now = Date.now();
        let seq = 0;
        const picked = Array.from(document.querySelectorAll('#paper-savebank-summary input[data-savebank-pick]:checked'))
            .map(el => String(el.value || ''))
            .filter(Boolean);
        if (!picked.length) {
            if (saveBankMsg) saveBankMsg.textContent = '请选择要回存的题目';
            return;
        }
        const pickedSet = new Set(picked);
        const eligible = p.questions
            .filter(q => q.source === 'new' || q.source === 'ai' || (q.source === 'bank' && q.modified))
            .filter(q => pickedSet.has(String(q?.id || '')));
        const syncJobs = [];
        eligible.forEach(q => {
            seq += 1;
            const id = now + seq;
            const base = {
                id,
                title: String(q.stem || '').trim().slice(0, 20) || `试卷题目${seq}`,
                content: String(q.stem || '').replace(/<[^>]*>?/gm, '').trim(),
                fullContent: String(q.stem || '').trim(),
                type: q.type,
                difficulty: q.difficulty || 'medium',
                group: groupId,
                folderId: null,
                source: q.source === 'ai' ? 'AI_GENERATED' : 'MANUAL',
                creator: 'Admin',
                updatedAt: today,
                lock: false,
                refCount: 0,
                status: true,
                analysis: q.analysis || ''
            };
            if (p.type === 'evaluation') {
                base.tags = q.tagId ? [{ id: q.tagId, name: q.tagName || '', status: 'active' }] : [];
            } else {
                base.tags = [];
            }
            base.materials = Array.isArray(q.materials)
                ? q.materials.map(m => ({ id: String(m?.id || ''), course: String(m?.course || ''), name: String(m?.name || ''), type: String(m?.type || '') }))
                : [];
            if (q.type === 'single' || q.type === 'multi') {
                base.options = Array.isArray(q.options) ? q.options.map(o => ({ label: o.label, text: o.text })) : [];
                if (q.type === 'single') base.answer = [String(q.answer || 'A')];
                else base.answer = Array.isArray(q.answer) ? q.answer.map(String) : [];
                if (q.type === 'multi') {
                    const ms = q.multiScoring || { missMode: 'strict', missPercent: 0 };
                    const mode = String(ms.missMode || 'strict') === 'partial' ? 'partial' : 'strict';
                    const pct = Number(ms.missPercent || 0);
                    base.multiScoring = { missMode: mode, missPercent: mode === 'partial' && Number.isFinite(pct) ? Math.max(0, Math.min(100, pct)) : 0 };
                }
            }
            if (q.type === 'judge') base.answer = q.answer === true;
            if (q.type === 'blank') {
                const answers = Array.isArray(q.blankAnswers) ? q.blankAnswers.map(a => String(a || '')) : [''];
                base.blankItems = [{ answers }];
            }
            if (q.type === 'essay') {
                base.essayRefAnswer = String(q.refAnswer || '');
                base.rubric = String(q.rubric || '');
            }
            qb.questions.unshift(base);
            // 回存到后端题库：保证“题库管理→试卷库”的验收链路可复现（刷新后仍存在）
            if (typeof qb.upsertQuestionToBackend === 'function') {
                syncJobs.push(qb.upsertQuestionToBackend(base));
            }
        });
        if (syncJobs.length) {
            try {
                const results = await Promise.allSettled(syncJobs);
                const failed = results.filter(r => r.status === 'rejected');
                if (failed.length) {
                    window.UiDialog?.toast?.(`题库回存部分失败：${failed.length} 条（已保留本地可用性）`, { type: 'warning' });
                }
            } catch {
            }
        }
        try {
            qb.renderGroupTree?.();
            qb.renderQuestionList?.();
        } catch {
        }
        closeSaveBankModal();
    };

    const makePaperAiQuestion = ({ type, difficulty, ability, material }) => {
        const q = makeNewQuestion(type);
        q.difficulty = difficulty;
        q.source = 'ai';
        const abilities = Array.isArray(ability) ? ability.filter(Boolean) : (ability ? [ability] : []);
        if (abilities.length) {
            q.tagId = abilities[0].id;
            q.tagDim = abilities[0].dim;
            q.tagName = abilities[0].name;
            q.aiAbilityIds = abilities.map(a => String(a.id));
            q.aiAbilityNames = abilities.map(a => String(a.name || ''));
        }
        if (material) {
            q.materials = [{
                id: String(material.id || ''),
                course: String(material.course || ''),
                name: String(material.name || ''),
                type: String(material.type || '')
            }];
        }
        const isEval = abilities.length > 0;
        const ctx = isEval ? abilities.map(a => String(a.name || '')).filter(Boolean).join('、') : (material ? `${material.course}《${material.name}》` : '');
        const prefix = ctx ? (isEval ? `在${ctx}相关场景中，` : `根据${ctx}内容，`) : '';
        const levelText = { easy: '基础', medium: '常见', hard: '进阶', veryhard: '综合' }[String(difficulty || '')] || '常见';
        const seed = String(q.id).split('').reduce((s, c) => s + c.charCodeAt(0), 0);
        const pick = (arr) => arr[Math.abs(seed) % arr.length];

        if (type === 'single') {
            q.stem = pick([
                `${prefix}下列哪项做法最符合规范？`,
                `${prefix}为减少返工并提高质量，应优先做哪一步？`,
                `${prefix}遇到信息不完整的情况，应采取哪种处理方式更合理？`
            ]);
            q.options = [
                { label: 'A', text: pick(['先澄清目标与边界，再确定验收标准', '先复述需求并确认理解，再提出分步计划', '先梳理输入输出与异常，再推进实现']) },
                { label: 'B', text: pick(['直接开始实现，问题出现再调整', '只考虑主流程，暂时忽略异常', '先按个人理解做完再让对方验收']) },
                { label: 'C', text: pick(['不记录关键决策，依赖口头确认', '跳过测试，认为能跑通即可', '只关注功能点，不考虑维护性']) },
                { label: 'D', text: pick(['把不确定点留到最后统一处理', '不与相关方沟通，独立推进', '不做复盘总结以节省时间']) }
            ];
            q.answer = 'A';
            q.analysis = `解析：${levelText}题围绕“目标-边界-验收-风险”说明选择依据。`;
        } else if (type === 'multi') {
            q.stem = pick([
                `${prefix}下列哪些做法有助于提升交付可控性？（多选）`,
                `${prefix}下列哪些属于需求澄清阶段应确认的关键项？（多选）`,
                `${prefix}下列哪些做法有助于降低遗漏风险？（多选）`
            ]);
            q.options = [
                { label: 'A', text: pick(['明确验收标准并记录关键决策', '对输入输出与边界条件做清单', '拆分任务并设置里程碑']) },
                { label: 'B', text: pick(['跳过评审直接上线', '只讨论方案不明确责任人', '遇到问题再追溯原因即可']) },
                { label: 'C', text: pick(['补充异常场景并验证', '用示例/反例对齐理解', '对关键风险提前预案']) },
                { label: 'D', text: pick(['不写说明文档减少负担', '只关注结果不关注过程', '不做回归验证']) }
            ];
            q.answer = ['A', 'C'];
            q.analysis = `解析：${levelText}题建议逐项说明“为什么有助于达成目标/降低风险”。`;
        } else if (type === 'judge') {
            q.stem = pick([
                `${prefix}“明确验收标准能减少返工并提高协作效率。”（判断）`,
                `${prefix}“开始实现前对齐输入输出与边界条件是必要的。”（判断）`,
                `${prefix}“记录关键决策有助于后续追溯与协作。”（判断）`
            ]);
            q.answer = true;
            q.analysis = `解析：${levelText}题说明结论成立的关键依据即可。`;
        } else if (type === 'blank') {
            q.stem = pick([
                `${prefix}为保证交付一致性，需求澄清阶段应明确____（填写关键输出）。`,
                `${prefix}为降低遗漏风险，评审记录中应包含____（填写关键项）。`,
                `${prefix}为便于验收，交付前应准备____（填写关键内容）。`
            ]);
            q.blankAnswers = [pick(['验收标准', '边界条件', '测试用例', '关键决策记录', '示例/反例'])];
            q.analysis = `解析：${levelText}题说明该填空项在流程中的作用即可。`;
        } else if (type === 'essay') {
            q.stem = pick([
                `${prefix}请说明如何在执行任务前对齐目标、边界与验收标准，并给出你的具体步骤。`,
                `${prefix}请结合一个实际场景，说明如何进行需求澄清并减少返工。`,
                `${prefix}请说明如何组织一次有效的评审，并列出关键输出。`
            ]);
            q.refAnswer = '参考答案示例：围绕目标/边界/验收/风险四个方面展开，给出可执行步骤，并说明每一步的目的与产出。';
            q.rubric = '采分点1，要点覆盖（目标/边界/验收/风险） 2分；采分点2，步骤可执行（有顺序、有产出） 2分；采分点3，逻辑清晰与表述准确 2分';
            q.analysis = '';
        }
        return q;
    };

    const buildAiPlan = () => {
        const enabled = getAiEnabledSources();
        if (!enabled.length) return { ok: false, message: '请至少选择一种出题依据' };

        state.aiConfig.advanced = Boolean(document.getElementById('paper-ai-advanced-toggle')?.checked);
        const qty = readQtyInputs('paper-ai');
        const ratio = readRatioInputs('paper-ai');
        const ratioSum = Object.values(ratio).reduce((s, n) => s + (Number(n) || 0), 0);
        if (ratioSum !== 100) return { ok: false, message: '难度比例请按百分比填写，且总和需为 100' };

        const totalQty = state.aiConfig.advanced ? getAiAdvancedTotalQty() : Object.values(qty).reduce((s, n) => s + (Number(n) || 0), 0);
        if (totalQty <= 0) return { ok: false, message: state.aiConfig.advanced ? '请在高级表格中至少填写 1 个题目数量' : '请至少设置一种题型的数量' };

        if (enabled.includes('ability')) {
            const modelId = String(state.aiConfig?.modelId || '').trim();
            if (!modelId) return { ok: false, message: '请先选择岗位模型（含版本）' };
            if (!state.aiConfig.abilityIds || state.aiConfig.abilityIds.length < 1) return { ok: false, message: '请至少选择 1 个能力点' };
        }
        if (enabled.includes('material')) {
            if (!state.aiConfig.materialIds || state.aiConfig.materialIds.length === 0) return { ok: false, message: '请至少选择一个素材' };
        }
        if (enabled.includes('upload')) {
            const ok = (state.aiConfig.uploads || []).filter(f => f && f.ok !== false);
            if (!ok.length) return { ok: false, message: '请上传材料（至少 1 份）' };
        }

        const orderedEnabled = (state.aiConfig.order || []).filter(k => enabled.includes(k));
        const ratioKeys = ['easy', 'medium', 'hard', 'veryhard'];
        const ratioTotal = ratioKeys.reduce((s, k) => s + (Number(ratio[k]) || 0), 0) || 1;
        const buildDifficultyList = (n) => {
            const raw = ratioKeys.map(k => (n * (Number(ratio[k]) || 0)) / ratioTotal);
            const floors = raw.map(Math.floor);
            let left = n - floors.reduce((s, x) => s + x, 0);
            const remainders = raw.map((v, i) => ({ i, rem: v - floors[i] })).sort((a, b) => b.rem - a.rem);
            for (let i = 0; i < left; i += 1) floors[remainders[i]?.i ?? 0] += 1;
            const out = [];
            ratioKeys.forEach((k, i) => { for (let c = 0; c < floors[i]; c += 1) out.push(k); });
            for (let i = out.length - 1; i > 0; i -= 1) {
                const j = Math.floor(Math.random() * (i + 1));
                const t = out[i];
                out[i] = out[j];
                out[j] = t;
            }
            return out;
        };

        const typesOrder = ['single', 'judge', 'multi', 'blank', 'essay'];
        const buildSlotsDefault = () => {
            const slots = [];
            typesOrder.forEach(t => {
                const c = Number(qty[t] || 0) || 0;
                for (let i = 0; i < c; i += 1) slots.push({ type: t });
            });
            const diffs = buildDifficultyList(slots.length);
            slots.forEach((s, i) => { s.difficulty = diffs[i] || 'medium'; });
            return slots;
        };
        const buildSlotsAdvanced = () => {
            const c = readAiAdvancedCounts();
            const slots = [];
            Object.entries(c.material || {}).forEach(([mid, row]) => {
                typesOrder.forEach(t => {
                    const n = Number(row?.[t] || 0) || 0;
                    for (let i = 0; i < n; i += 1) slots.push({ source: 'material', type: t, materialId: String(mid) });
                });
            });
            Object.entries(c.upload || {}).forEach(([uid, row]) => {
                typesOrder.forEach(t => {
                    const n = Number(row?.[t] || 0) || 0;
                    for (let i = 0; i < n; i += 1) slots.push({ source: 'upload', type: t, uploadId: String(uid) });
                });
            });
            Object.entries(c.ability || {}).forEach(([aid, row]) => {
                typesOrder.forEach(t => {
                    const n = Number(row?.[t] || 0) || 0;
                    for (let i = 0; i < n; i += 1) slots.push({ source: 'ability', type: t, mustAbilityId: String(aid) });
                });
            });
            const diffs = buildDifficultyList(slots.length);
            slots.forEach((s, i) => { s.difficulty = diffs[i] || 'medium'; });
            return slots;
        };

        const rawSlots = state.aiConfig.advanced ? buildSlotsAdvanced() : buildSlotsDefault();
        const requestedTotal = rawSlots.length;

        const resolveDefaultSourceAssignments = () => {
            const picked = new Array(rawSlots.length).fill(null);
            if (orderedEnabled.length <= 1) {
                picked.fill(orderedEnabled[0] || enabled[0] || 'ability');
                return picked;
            }
            const preferredTypeIdx = new Map(typesOrder.map((t, i) => [t, i]));
            const indices = rawSlots.map((s, i) => ({ i, p: preferredTypeIdx.get(String(s.type)) ?? 99 }));
            indices.sort((a, b) => a.p - b.p);
            const used = new Set();
            orderedEnabled.forEach(src => {
                const found = indices.find(x => !used.has(x.i));
                if (found) {
                    picked[found.i] = src;
                    used.add(found.i);
                }
            });
            const primary = orderedEnabled[0];
            rawSlots.forEach((_, i) => { if (!picked[i]) picked[i] = primary; });
            return picked;
        };

        const assignedSources = state.aiConfig.advanced
            ? rawSlots.map(s => s.source || 'ability')
            : resolveDefaultSourceAssignments();

        const abilityTree = getAbilityTree(String(state.aiConfig?.modelId || '').trim());
        const abilityInfo = new Map();
        abilityTree.forEach(d => (d.abilities || []).forEach(a => abilityInfo.set(String(a.id), { id: String(a.id), dim: d.dim, name: a.name })));
        const abilityPool = enabled.includes('ability')
            ? (state.aiConfig.abilityIds || []).map(String).map(id => abilityInfo.get(String(id))).filter(Boolean)
            : [];
        const materialsPool = enabled.includes('material')
            ? getMaterialItems().filter(m => (state.aiConfig.materialIds || []).includes(String(m.refId || '')))
            : [];
        const uploadsPool = enabled.includes('upload')
            ? (Array.isArray(state.aiConfig.uploads) ? state.aiConfig.uploads : []).filter(f => f && f.ok !== false)
            : [];

        const caps = {
            material: {
                single: materialsPool.length * 6,
                judge: materialsPool.length * 6,
                multi: materialsPool.length * 4,
                blank: materialsPool.length * 4,
                essay: materialsPool.length * 2
            },
            upload: {
                single: uploadsPool.length * 6,
                judge: uploadsPool.length * 6,
                multi: uploadsPool.length * 4,
                blank: uploadsPool.length * 4,
                essay: uploadsPool.length * 2
            }
        };
        const usedST = {
            material: { single: 0, judge: 0, multi: 0, blank: 0, essay: 0 },
            upload: { single: 0, judge: 0, multi: 0, blank: 0, essay: 0 }
        };
        const canUse = (src, type) => {
            const s = String(src || '');
            const t = String(type || '');
            if (!(s in caps)) return true;
            const cap = Number(caps[s]?.[t] || 0) || 0;
            if (cap <= 0) return false;
            return Number(usedST[s]?.[t] || 0) < cap;
        };

        let abilityPtr = 0;
        let materialPtr = 0;
        let uploadPtr = 0;
        const essayK = Number(document.getElementById('paper-ai-essay-k')?.value || 2);
        state.aiConfig.essayAbilityCount = [1, 2, 3].includes(essayK) ? essayK : 2;

        const pickAbilities = ({ type, mustId }) => {
            const maxK = type === 'essay' ? Number(state.aiConfig.essayAbilityCount || 2) : 1;
            const uniq = [];
            if (mustId) {
                const base = abilityPool.find(a => String(a.id) === String(mustId)) || null;
                if (base) uniq.push(base);
            }
            const pool = abilityPool.filter(a => !uniq.some(x => x.id === a.id));
            const need = Math.max(1, Math.min(maxK, abilityPool.length));
            while (uniq.length < need && pool.length) {
                const a = pool[abilityPtr % pool.length];
                abilityPtr += 1;
                if (!uniq.some(x => x.id === a.id)) uniq.push(a);
            }
            return uniq.map(a => String(a.id));
        };
        const pickMaterial = () => {
            if (!materialsPool.length) return null;
            const m = materialsPool[materialPtr % materialsPool.length];
            materialPtr += 1;
            return { id: String(m.refId || ''), course: getMaterialDisplayPath(m), name: String(m.name || ''), type: String(m.mime || '') };
        };
        const pickMaterialById = (mid) => {
            const id = String(mid || '').trim();
            if (!id) return pickMaterial();
            const m = materialsPool.find(x => String(x?.refId || '') === id);
            if (!m) return pickMaterial();
            return { id: String(m.refId || ''), course: getMaterialDisplayPath(m), name: String(m.name || ''), type: String(m.mime || '') };
        };
        const pickUploadMaterial = () => {
            if (!uploadsPool.length) return null;
            const f = uploadsPool[uploadPtr % uploadsPool.length];
            uploadPtr += 1;
            return { id: String(f.id || ''), course: '上传材料', name: String(f.name || ''), type: String(f.type || '') };
        };
        const pickUploadMaterialById = (uid) => {
            const id = String(uid || '').trim();
            if (!id) return pickUploadMaterial();
            const f = uploadsPool.find(x => String(x?.id || '') === id);
            if (!f) return pickUploadMaterial();
            return { id: String(f.id || ''), course: '上传材料', name: String(f.name || ''), type: String(f.type || '') };
        };

        const countsByBasis = { ability: 0, material: 0, upload: 0 };
        const slots = [];
        rawSlots.forEach((slot, idx) => {
            const desired = assignedSources[idx];
            const base = orderedEnabled.length ? orderedEnabled : [desired].filter(Boolean);
            const chain = state.aiConfig.advanced
                ? [desired].concat(base.filter(x => x !== desired))
                : base.concat(base.filter(x => x !== desired));
            let made = null;
            for (let i = 0; i < chain.length; i += 1) {
                const src = chain[i];
                if (state.aiConfig.advanced && src === desired && (src === 'material' || src === 'upload')) {
                    const typeChain = getAiSameSourceTypeChain(src, slot.type);
                    for (let j = 0; j < typeChain.length; j += 1) {
                        const t = String(typeChain[j] || '');
                        if (!t) continue;
                        if (!canUse(src, t)) continue;
                        if (src === 'material') {
                            const mat = pickMaterialById(slot.materialId);
                            if (!mat) continue;
                            made = { source: 'material', type: t, difficulty: slot.difficulty, material: mat };
                            if (t !== String(slot.type)) {
                                made.replacedFrom = String(slot.type);
                                made.replacedTo = String(t);
                            }
                            usedST.material[String(t)] += 1;
                            break;
                        }
                        if (src === 'upload') {
                            const mat = pickUploadMaterialById(slot.uploadId);
                            if (!mat) continue;
                            made = { source: 'upload', type: t, difficulty: slot.difficulty, material: mat };
                            if (t !== String(slot.type)) {
                                made.replacedFrom = String(slot.type);
                                made.replacedTo = String(t);
                            }
                            usedST.upload[String(t)] += 1;
                            break;
                        }
                    }
                    if (made) break;
                    continue;
                }

                if (src === 'ability') {
                    if (!abilityPool.length) continue;
                    const abilityIds = pickAbilities({ type: slot.type, mustId: slot.mustAbilityId });
                    if (!abilityIds.length) continue;
                    made = { source: 'ability', type: slot.type, difficulty: slot.difficulty, abilityIds };
                    break;
                }
                if (src === 'material') {
                    if (!canUse('material', slot.type)) continue;
                    const mat = pickMaterialById(slot.materialId);
                    if (!mat) continue;
                    usedST.material[String(slot.type)] += 1;
                    made = { source: 'material', type: slot.type, difficulty: slot.difficulty, material: mat };
                    break;
                }
                if (src === 'upload') {
                    if (!canUse('upload', slot.type)) continue;
                    const mat = pickUploadMaterialById(slot.uploadId);
                    if (!mat) continue;
                    usedST.upload[String(slot.type)] += 1;
                    made = { source: 'upload', type: slot.type, difficulty: slot.difficulty, material: mat };
                    break;
                }
            }
            if (!made) return;
            slots.push(made);
            if (made.source in countsByBasis) countsByBasis[made.source] += 1;
        });

        const summary = {
            sources: enabled.slice(),
            order: (state.aiConfig.order || []).slice(),
            advanced: !!state.aiConfig.advanced,
            modelId: String(state.aiConfig?.modelId || '').trim(),
            abilityIds: (state.aiConfig.abilityIds || []).map(String),
            materialIds: (state.aiConfig.materialIds || []).map(String),
            uploads: (state.aiConfig.uploads || []).map(f => ({ id: String(f?.id || ''), name: String(f?.name || ''), ok: f?.ok !== false })),
            qty: { ...qty },
            ratio: { ...ratio },
            essayAbilityCount: Number(state.aiConfig.essayAbilityCount || 2),
            countsByBasis
        };
        if (slots.length < requestedTotal) summary.message = `本次生成 ${slots.length}/${requestedTotal} 题（其余未生成：来源题量不足或材料不足）。`;
        return { ok: true, qty, ratio, totalQty, slots, summary };
    };

    const confirmAiGenerate = () => {
        const { aiMsg } = els();
        const p = state.paper;
        if (!p) return;
        const plan = buildAiPlan();
        if (!plan.ok) {
            if (aiMsg) aiMsg.textContent = plan.message || '参数错误';
            return;
        }
        if (aiMsg) aiMsg.textContent = '';
        closeAiModal();
        const pending = state._aiPendingDraft || null;
        state._aiPendingDraft = null;
        startNormalAiPreviewGeneration({ slots: plan.slots, summary: plan.summary, backendDraft: pending });
    };

    let aiGenFloatTimer = null;

    const ensureAiGenFloat = () => {
        let el = document.querySelector('.paper-ai-gen-float');
        if (el) return el;
        el = document.createElement('div');
        el.className = 'paper-ai-gen-float';
        el.innerHTML = `
            <div class="paper-ai-gen-title">
                <span>AI 出题任务</span>
                <button class="btn-icon" type="button" data-ai-gen-close title="关闭"><i class="ri-close-line"></i></button>
            </div>
            <div class="paper-ai-gen-bar"><div data-ai-gen-bar></div></div>
            <div class="paper-ai-gen-meta" data-ai-gen-meta>生成中…</div>
        `;
        el.querySelector('[data-ai-gen-close]')?.addEventListener('click', () => {
            el.remove();
            if (aiGenFloatTimer) {
                clearInterval(aiGenFloatTimer);
                aiGenFloatTimer = null;
            }
        });
        document.body.appendChild(el);
        return el;
    };

    const startAiBackgroundGenerate = () => {
        const { aiMsg } = els();
        const p = state.paper;
        if (!p || isPublished()) return;
        const plan = buildAiPlan();
        if (!plan.ok) {
            if (aiMsg) aiMsg.textContent = plan.message || '参数错误';
            return;
        }
        if (aiMsg) aiMsg.textContent = '';
        closeAiModal();

        const floatEl = ensureAiGenFloat();
        const bar = floatEl.querySelector('[data-ai-gen-bar]');
        const meta = floatEl.querySelector('[data-ai-gen-meta]');
        if (bar) bar.style.width = '0%';
        if (meta) meta.textContent = '生成中…';

        // 阶段 B：后台生成任务（/api/ai/questions/tasks），轮询进度。
        const payload = buildAiBackendPayload({ summary: plan.summary, slots: plan.slots });

        apiRequest('/api/ai/questions/tasks', { method: 'POST', body: JSON.stringify(payload) })
            .then((res) => {
                const taskId = String(res?.taskId || '').trim();
                if (!taskId) throw new Error('任务创建失败');
                if (aiGenFloatTimer) clearInterval(aiGenFloatTimer);
                aiGenFloatTimer = setInterval(() => {
                    apiRequest(`/api/ai/questions/tasks/${encodeURIComponent(taskId)}`)
                        .then((t) => {
                            const prog = Math.max(0, Math.min(100, Number(t?.progress || 0) || 0));
                            const st = String(t?.status || '');
                            if (bar) bar.style.width = `${prog}%`;
                            if (meta) meta.textContent = st === 'failed' ? `生成失败：${String(t?.error || '')}` : `生成进度：${prog}%`;
                            if (st === 'succeeded') {
                                clearInterval(aiGenFloatTimer);
                                aiGenFloatTimer = null;
                                floatEl.remove();
                                startNormalAiPreviewGeneration({ slots: plan.slots, summary: plan.summary, backendDraft: t?.result || null });
                            }
                            if (st === 'failed') {
                                clearInterval(aiGenFloatTimer);
                                aiGenFloatTimer = null;
                                floatEl.remove();
                                toast(`后台生成失败，已尝试使用同步生成：${String(t?.error || '')}`, 'warning');
                                startNormalAiPreviewGeneration({ slots: plan.slots, summary: plan.summary });
                            }
                        })
                        .catch(() => { });
                }, 600);
            })
            .catch((e) => {
                if (aiGenFloatTimer) {
                    clearInterval(aiGenFloatTimer);
                    aiGenFloatTimer = null;
                }
                floatEl.remove();
                toast(`AI 未启用或任务创建失败，已尝试使用同步生成：${e?.message || e}`, 'warning');
                startNormalAiPreviewGeneration({ slots: plan.slots, summary: plan.summary });
            });
    };

    const importSelectedManual = () => {
        const { importManualMsg } = els();
        const p = state.paper;
        if (!p) return;
        const ids = Array.from(state.importSelectedIds || []);
        if (!ids.length) {
            if (importManualMsg) importManualMsg.textContent = '请先选择要导入的题目';
            return;
        }
        const bank = getBankQuestions();
        const byId = new Map(bank.map(q => [String(q.id), q]));
        ids.forEach(id => {
            const src = byId.get(String(id));
            if (!src) return;
            const mapped = window.QuestionSchemaAdapter?.qbToPaper?.(src) || null;
            const snap = makeNewQuestion(src.type);
            snap.source = 'bank';
            snap.bankId = src.id;
            snap.difficulty = mapped?.difficulty || src.difficulty || 'medium';
            snap.stem = mapped?.stem ?? (src.fullContent || src.content || '');
            snap.analysis = mapped?.analysis ?? (src.analysis || '');
            if (src.type === 'single' || src.type === 'multi') {
                const opts = Array.isArray(mapped?.options) ? mapped.options : (Array.isArray(src.options) ? src.options.map(o => ({ label: o.label, text: o.text })) : null);
                if (opts && opts.length) snap.options = opts.map(o => ({ label: o.label, text: o.text }));
                ensureMinOptions(snap, 4);
                if (src.type === 'single') {
                    if (mapped) snap.answer = String(mapped.answer || 'A');
                    else if (Array.isArray(src.answer)) snap.answer = src.answer[0] || 'A';
                }
                if (src.type === 'multi') {
                    if (mapped) snap.answer = Array.isArray(mapped.answer) ? mapped.answer : [];
                    else if (Array.isArray(src.answer)) snap.answer = src.answer;
                }
                const ms = mapped?.multiScoring || src.multiScoring;
                if (src.type === 'multi' && ms) {
                    const mode = String(ms.missMode || 'strict') === 'partial' ? 'partial' : 'strict';
                    const pct = Number(ms.missPercent || 0);
                    snap.multiScoring = { missMode: mode, missPercent: mode === 'partial' && Number.isFinite(pct) ? Math.max(0, Math.min(100, pct)) : 0 };
                }
            }
            if (src.type === 'judge') {
                snap.answer = mapped ? (mapped.answer === true) : (src.answer === true);
            }
            if (src.type === 'blank') {
                if (mapped) snap.blankAnswers = Array.isArray(mapped.blankAnswers) ? mapped.blankAnswers : [];
                else {
                    const items = Array.isArray(src.blankItems) ? src.blankItems : [];
                    snap.blankAnswers = items[0]?.answers || [];
                }
            }
            if (src.type === 'essay') {
                if (mapped) {
                    snap.refAnswer = mapped.refAnswer || '';
                    snap.rubric = mapped.rubric || '';
                } else {
                    snap.refAnswer = src.essayRefAnswer || '';
                    snap.rubric = src.rubric || '';
                }
            }
            if (src.type === 'material' && mapped && Array.isArray(mapped.subQuestions)) {
                snap.subQuestions = mapped.subQuestions.map(sq => {
                    const sqSnap = makeNewQuestion(sq.type);
                    sqSnap.type = sq.type;
                    sqSnap.difficulty = sq.difficulty || 'medium';
                    sqSnap.stem = sq.stem || '';
                    sqSnap.analysis = sq.analysis || '';
                    if (sq.type === 'single' || sq.type === 'multi') {
                        sqSnap.options = Array.isArray(sq.options) ? sq.options : [];
                        ensureMinOptions(sqSnap, 4);
                        if (sq.type === 'single') sqSnap.answer = String(sq.answer || 'A');
                        if (sq.type === 'multi') sqSnap.answer = Array.isArray(sq.answer) ? sq.answer : [];
                        if (sq.type === 'multi' && sq.multiScoring) sqSnap.multiScoring = { ...sq.multiScoring };
                    }
                    if (sq.type === 'judge') sqSnap.answer = sq.answer === true;
                    if (sq.type === 'blank') sqSnap.blankAnswers = Array.isArray(sq.blankAnswers) ? sq.blankAnswers : [];
                    if (sq.type === 'essay') {
                        sqSnap.refAnswer = sq.refAnswer || '';
                        sqSnap.rubric = sq.rubric || '';
                    }
                    return sqSnap;
                });
            }
            if (mapped && Array.isArray(mapped.materials) && mapped.materials.length) {
                snap.materials = mapped.materials;
            }
            const defaultScore = p.scoring.byType[src.type];
            snap.score = Number.isFinite(Number(defaultScore)) ? Number(defaultScore) : 0;

            if (p.type === 'evaluation') {
                const tag = Array.isArray(src.tags) ? src.tags[0] : null;
                if (!tag) return;
                snap.tagId = String(tag.id);
                snap.tagName = tag.name || '';
                const tree = getAbilityTree(p.modelId);
                const foundDim = tree.find(d => (d.abilities || []).some(a => String(a.id) === String(snap.tagId)));
                snap.tagDim = foundDim?.dim || '';
            }
            p.questions.push(snap);
        });
        renumber();
        renderEditor();
        closeImportModal();
    };

    const runSystemDraw = () => {
        const { importSystemMsg, importRelaxLog } = els();
        const p = state.paper;
        if (!p) return;
        const qty = readQtyInputs('paper-draw');
        const ratio = readRatioInputs('paper-draw');
        const total = Object.values(qty).reduce((s, n) => s + (Number(n) || 0), 0);
        const weightSum = Object.values(ratio).reduce((s, n) => s + (Number(n) || 0), 0);
        if (total <= 0) {
            if (importSystemMsg) importSystemMsg.textContent = '请至少设置一个题型的数量';
            return;
        }
        if (weightSum !== 100) {
            if (importSystemMsg) importSystemMsg.textContent = '难度比例请按百分比填写，且总和需为 100';
            return;
        }
        if (!state.drawGroupIds || state.drawGroupIds.length === 0) {
            if (importSystemMsg) importSystemMsg.textContent = '请选择题库范围';
            return;
        }
        if (importSystemMsg) importSystemMsg.textContent = '';
        if (importRelaxLog) importRelaxLog.textContent = '';

        const groupSet = new Set();
        (state.drawGroupIds || []).forEach(id => {
            collectGroupIdsInclusive(id).forEach(v => groupSet.add(v));
        });
        const existing = new Set(p.questions.map(q => String(q.bankId || q.id)));

        const toPreview = (chosen, relaxLog, message) => {
            const preview = chosen.map(src => {
                const mapped = window.QuestionSchemaAdapter?.qbToPaper?.(src) || null;
                const snap = makeNewQuestion(src.type);
                snap.source = 'bank';
                snap.bankId = src.id;
                snap.difficulty = mapped?.difficulty || src.difficulty || 'medium';
                snap.stem = mapped?.stem ?? (src.fullContent || src.content || '');
                snap.analysis = mapped?.analysis ?? (src.analysis || '');
                if (src.type === 'single' || src.type === 'multi') {
                    const opts = Array.isArray(mapped?.options) ? mapped.options : (Array.isArray(src.options) ? src.options.map(o => ({ label: o.label, text: o.text })) : null);
                    if (opts && opts.length) snap.options = opts.map(o => ({ label: o.label, text: o.text }));
                    ensureMinOptions(snap, 4);
                    if (src.type === 'single') {
                        if (mapped) snap.answer = String(mapped.answer || 'A');
                        else if (Array.isArray(src.answer)) snap.answer = src.answer[0] || 'A';
                    } else {
                        if (mapped) snap.answer = Array.isArray(mapped.answer) ? mapped.answer : [];
                        else if (Array.isArray(src.answer)) snap.answer = src.answer;
                    }
                    const ms = mapped?.multiScoring || src.multiScoring;
                    if (src.type === 'multi' && ms) {
                        const mode = String(ms.missMode || 'strict') === 'partial' ? 'partial' : 'strict';
                        const pct = Number(ms.missPercent || 0);
                        snap.multiScoring = { missMode: mode, missPercent: mode === 'partial' && Number.isFinite(pct) ? Math.max(0, Math.min(100, pct)) : 0 };
                    }
                }
                if (src.type === 'judge') snap.answer = mapped ? (mapped.answer === true) : (src.answer === true);
                if (src.type === 'blank') {
                    if (mapped) snap.blankAnswers = Array.isArray(mapped.blankAnswers) ? mapped.blankAnswers : [];
                    else {
                        const items = Array.isArray(src.blankItems) ? src.blankItems : [];
                        snap.blankAnswers = items[0]?.answers || [];
                    }
                }
                if (src.type === 'essay') {
                    if (mapped) {
                        snap.refAnswer = mapped.refAnswer || '';
                        snap.rubric = mapped.rubric || '';
                    } else {
                        snap.refAnswer = src.essayRefAnswer || '';
                        snap.rubric = src.rubric || '';
                    }
                }
                if (mapped && Array.isArray(mapped.materials) && mapped.materials.length) snap.materials = mapped.materials;
                const defaultScore = p.scoring.byType[src.type];
                snap.score = Number.isFinite(Number(defaultScore)) ? Number(defaultScore) : 0;
                if (p.type === 'evaluation') {
                    const tag = Array.isArray(src.tags) ? src.tags[0] : null;
                    if (tag) {
                        snap.tagId = String(tag.id);
                        snap.tagName = tag.name || '';
                        const tree = getAbilityTree(p.modelId);
                        const foundDim = tree.find(d => (d.abilities || []).some(a => String(a.id) === String(snap.tagId)));
                        snap.tagDim = foundDim?.dim || '';
                    }
                }
                return snap;
            });
            closeImportModal();
            state.drawPreview = {
                preview,
                relaxLog: String(relaxLog || ''),
                message: String(message || '')
            };
            openDrawPreviewModal();
            renderDrawPreview();
        };

        // 优先走后端“系统抽题”接口，保证口径一致；失败则降级用前端旧逻辑（便于离线演示）。
        const payload = {
            groupIds: Array.from(groupSet),
            qty,
            ratio,
            excludeIds: Array.from(existing)
        };
        apiRequest('/api/questions/draw', { method: 'POST', body: JSON.stringify(payload) })
            .then((res) => {
                const chosen = Array.isArray(res?.questions) ? res.questions : [];
                const relaxLog = Array.isArray(res?.relaxLogs) ? Array.from(new Set(res.relaxLogs)).join('；') : '';
                const msg = String(res?.message || '');
                if (relaxLog && importRelaxLog) importRelaxLog.textContent = relaxLog;
                toPreview(chosen, relaxLog, msg);
            })
            .catch(() => {
                const plan = expandPlan(qty, ratio);
                const bank = getBankQuestions();
                const logs = [];
                const pick = (filters) => {
                    return bank.filter(q => {
                        if (existing.has(String(q.id))) return false;
                        if (filters.type && String(q.type) !== String(filters.type)) return false;
                        if (filters.difficulty && String(q.difficulty) !== String(filters.difficulty)) return false;
                        if (filters.groupSet && !filters.groupSet.has(Number(q.group))) return false;
                        return true;
                    });
                };

                const chosen = [];
                plan.forEach(slot => {
                    const candidates = [
                        { groupSet, type: slot.type, difficulty: slot.difficulty },
                        { groupSet, type: slot.type, difficulty: '' },
                        { groupSet: null, type: slot.type, difficulty: '', log: '放宽条件：忽略题库分组' }
                    ];
                    let found = null;
                    for (const c of candidates) {
                        const pool = pick(c);
                        if (pool.length) {
                            found = { q: pool[0], log: c.log || '' };
                            break;
                        }
                    }
                    if (found) {
                        if (found.log) logs.push(found.log);
                        chosen.push(found.q);
                        existing.add(String(found.q.id));
                    }
                });
                const relaxLog = Array.from(new Set(logs)).join('；');
                if (relaxLog && importRelaxLog) importRelaxLog.textContent = relaxLog;
                toPreview(chosen, relaxLog, chosen.length ? '' : '未抽到符合条件的题目，请调整范围或题量');
            });
    };


    const renderEditor = () => {
        renderTypeTree();
        renderScorePanel();
        if (state.paper?.type === 'evaluation') renderCoveragePanel();
        renderScoreConfigPanel();
        renderQuestionListEditor();
        renderSideSummary();
        bindTreeEvents();
        bindTopActions();
    };

    const bindTopActions = () => {
        const { btnAdd, btnAi, btnImport, btnSave, btnPublish, btnCopy } = els();
        if (btnAdd && !btnAdd.dataset.bound) {
            btnAdd.dataset.bound = '1';
            btnAdd.onclick = () => openAddTypeModal();
        }
        if (btnAi && !btnAi.dataset.bound) {
            btnAi.dataset.bound = '1';
            btnAi.onclick = () => openAiModal();
        }
        if (btnImport && !btnImport.dataset.bound) {
            btnImport.dataset.bound = '1';
            btnImport.onclick = () => openImportModal();
        }
        if (btnSave && !btnSave.dataset.bound) {
            btnSave.dataset.bound = '1';
            btnSave.onclick = async () => {
                const p = state.paper;
                if (!p) return;
                p.status = p.status || 'draft';
                upsertPaperToStore(p);
                try {
                    await upsertPaperToBackend(p);
                } catch (e) {
                    window.UiDialog?.toast?.(`保存到后端失败：${e?.message || e}`, { type: 'error' });
                }
                try {
                    window.dispatchEvent(new CustomEvent('paper-library:changed', { detail: { paper: p } }));
                } catch {
                }
                const eligible = p.questions.filter(q => q.source === 'new' || q.source === 'ai' || (q.source === 'bank' && q.modified));
                if (eligible.length) {
                    openSaveBankModal(() => {
                        closeEditor();
                    });
                } else {
                    closeEditor();
                }
            };
        }
        if (btnPublish && !btnPublish.dataset.bound) {
            btnPublish.dataset.bound = '1';
            btnPublish.onclick = async () => {
                if (!canPublish()) {
                    window.UiDialog?.toast?.('请先补全必填字段后再发布', { type: 'error' });
                    return;
                }
                const doPublish = async () => {
                    state.paper.status = 'published';
                    setEditorPublishedUi();
                    renderEditor();
                    upsertPaperToStore(state.paper);
                    try {
                        await apiRequest('/api/papers/publish', {
                            method: 'POST',
                            body: JSON.stringify({
                                id: String(state.paper.id),
                                name: String(state.paper.name || ''),
                                type: String(state.paper.type || ''),
                                status: 'published',
                                groupId: state.paper.groupId == null ? undefined : Number(state.paper.groupId),
                                folderId: state.paper.folderId == null ? null : String(state.paper.folderId || ''),
                                paper: state.paper,
                                markingPaper: window.QuestionSchemaAdapter?.paperToMarkingPaper?.(state.paper) || null
                            })
                        });
                    } catch (e) {
                        window.UiDialog?.toast?.(`发布到后端失败：${e?.message || e}`, { type: 'error' });
                    }
                    try {
                        window.dispatchEvent(new CustomEvent('paper-library:changed', { detail: { paper: state.paper } }));
                    } catch {
                    }
                    try {
                        await upsertAssessmentFromPaper(state.paper);
                    } catch {
                    }
                    closeEditor();
                };
                const eligible = state.paper.questions.filter(q => q.source === 'new' || q.source === 'ai' || (q.source === 'bank' && q.modified));
                if (eligible.length) openSaveBankModal(doPublish);
                else await doPublish();
            };
        }
        if (btnCopy && !btnCopy.dataset.bound) {
            btnCopy.dataset.bound = '1';
            btnCopy.onclick = () => {
                const p = state.paper;
                if (!p) return;
                const copied = cloneDeep(p);
                copied.id = `paper-${Date.now()}`;
                copied.status = 'draft';
                copied.name = `${p.name}（副本）`;
                state.paper = copied;
                state.typeOrder = copied.typeOrder?.slice?.() || typeDefs.map(t => t.key);
                renumber();
                setEditorPublishedUi();
                renderEditor();
                window.UiDialog?.toast?.('已复制为未发布，可继续编辑', { type: 'success' });
            };
        }
        setEditorPublishedUi();
    };

    const bindScoreConfigPanel = () => {
        const { scoreConfigPanel } = els();
        if (!scoreConfigPanel || scoreConfigPanel.dataset.bound) return;
        scoreConfigPanel.dataset.bound = '1';
        scoreConfigPanel.addEventListener('click', (e) => {
            const p = state.paper;
            if (!p) return;
            const tab = e.target.closest?.('[data-score-tab]');
            if (tab) {
                const mode = tab.getAttribute('data-score-tab') || 'by_type';
                p.scoring.mode = mode === 'by_total' ? 'by_total' : 'by_type';
                renderScoreConfigPanel();
                return;
            }
            const action = e.target.closest?.('[data-score-action]');
            if (!action) return;
            const kind = action.getAttribute('data-score-action') || '';
            if (kind === 'apply-type') {
                Array.from(scoreConfigPanel.querySelectorAll('input[data-score-type]')).forEach(inp => {
                    const k = inp.getAttribute('data-score-type');
                    if (!k) return;
                    p.scoring.byType[k] = inp.value === '' ? 0 : Number(inp.value);
                });
                const forEachScorable = (cb) => {
                    p.questions.forEach(q => {
                        if (q.type === 'material') {
                            (Array.isArray(q.subQuestions) ? q.subQuestions : []).forEach(sq => cb(sq));
                            return;
                        }
                        cb(q);
                    });
                };
                forEachScorable(q => {
                    const s = p.scoring.byType[q.type];
                    q.score = Number.isFinite(Number(s)) ? Number(s) : 0;
                });
                renderQuestionListEditor();
                renderScorePanel();
                return;
            }
            if (kind === 'allocate') {
                if (!p.scoring.targetByType) p.scoring.targetByType = {};
                const scorable = [];
                p.questions.forEach(q => {
                    if (q.type === 'material') {
                        (Array.isArray(q.subQuestions) ? q.subQuestions : []).forEach(sq => scorable.push(sq));
                        return;
                    }
                    scorable.push(q);
                });
                Array.from(scoreConfigPanel.querySelectorAll('input[data-target-type]')).forEach(inp => {
                    const typeKey = inp.getAttribute('data-target-type') || '';
                    if (!typeKey) return;
                    const raw = String(inp.value || '');
                    p.scoring.targetByType[typeKey] = raw;
                    const target = raw === '' ? 0 : Number(raw);
                    if (!Number.isFinite(target) || target < 0) return;
                    const list = scorable.filter(q => q.type === typeKey);
                    const n = list.length;
                    if (!n) return;
                    if (n === 1) {
                        list[0].score = Math.round(target * 10) / 10;
                        return;
                    }
                    const avg = Math.floor((target / n) * 10) / 10;
                    let sum = 0;
                    list.forEach((q, idx) => {
                        if (idx === n - 1) return;
                        q.score = avg;
                        sum += avg;
                    });
                    const last = Math.round((target - sum) * 10) / 10;
                    list[n - 1].score = last;
                });
                renderQuestionListEditor();
                renderScoreConfigPanel();
                renderScorePanel();
            }
        });
    };

    const bindTreeEvents = () => {
        const { typeTree } = els();
        if (!typeTree || typeTree.dataset.bound) return;
        typeTree.dataset.bound = '1';

        typeTree.addEventListener('click', (e) => {
            const item = e.target.closest('.paper-tree-item');
            if (!item) return;
            const id = item.getAttribute('data-id');
            if (!id) return;
            state.selected = id;
            state.expandedId = id;
            state.locateId = id;
            renderQuestionListEditor();
            renderTypeTree();
        });

        typeTree.addEventListener('dragstart', (e) => {
            if (isPublished()) return;
            const target = e.target;
            if (!(target instanceof HTMLElement)) return;
            const kind = target.getAttribute('data-drag-kind');
            if (kind === 'question') {
                state.drag = {
                    kind: 'question',
                    typeKey: target.getAttribute('data-type') || '',
                    qid: target.getAttribute('data-id') || ''
                };
                e.dataTransfer?.setData('text/plain', state.drag.qid);
            } else if (kind === 'type') {
                state.drag = {
                    kind: 'type',
                    typeKey: target.getAttribute('data-type') || '',
                    qid: ''
                };
                e.dataTransfer?.setData('text/plain', state.drag.typeKey);
            }
        });

        typeTree.addEventListener('dragover', (e) => {
            e.preventDefault();
        });

        typeTree.addEventListener('drop', (e) => {
            e.preventDefault();
            if (isPublished()) return;
            const p = state.paper;
            if (!p) return;
            const drag = state.drag;
            if (!drag.kind) return;

            const group = e.target.closest('.paper-tree-group');
            const item = e.target.closest('.paper-tree-item');
            const dropType = group?.getAttribute('data-type') || item?.getAttribute('data-type') || '';

            if (drag.kind === 'type') {
                const toType = dropType || '';
                if (!toType || toType === drag.typeKey) return;
                const order = state.typeOrder.slice();
                const fromIdx = order.indexOf(drag.typeKey);
                const toIdx = order.indexOf(toType);
                if (fromIdx === -1 || toIdx === -1) return;
                order.splice(fromIdx, 1);
                order.splice(toIdx, 0, drag.typeKey);
                state.typeOrder = order;
                renderTypeTree();
                renderQuestionListEditor();
                return;
            }

            if (drag.kind === 'question') {
                if (!dropType || dropType !== drag.typeKey) return;
                const fromId = drag.qid;
                const toId = item?.getAttribute('data-id') || '';
                if (!fromId || !toId || fromId === toId) return;

                const list = p.questions.filter(q => q.type === dropType);
                const fromIdx = list.findIndex(q => q.id === fromId);
                const toIdx = list.findIndex(q => q.id === toId);
                if (fromIdx === -1 || toIdx === -1) return;

                const ordered = list.slice();
                const [moved] = ordered.splice(fromIdx, 1);
                ordered.splice(toIdx, 0, moved);

                const others = p.questions.filter(q => q.type !== dropType);
                p.questions = others.concat(ordered);
                renumber();
                renderTypeTree();
                renderQuestionListEditor();
            }
        });
    };

    const bindCreateModal = () => {
        const { openBtn, createModal, createClose, createTypeWrap, createNext, createName } = els();
        if (openBtn) openBtn.addEventListener('click', openCreate);
        createClose.forEach(btn => btn.addEventListener('click', closeCreate));
        if (createModal) {
            createModal.addEventListener('click', (e) => {
                if (e.target === createModal) closeCreate();
            });
        }
        if (createTypeWrap) {
            createTypeWrap.addEventListener('change', () => {
                syncCreateTypeVisibility();
            });
        }
        if (createNext) {
            createNext.addEventListener('click', () => {
                const r = createPaperDraft(String(createName?.value || ''));
                if (!r.ok) {
                    setCreateMsg(r.msg);
                    return;
                }
                setCreateMsg('');
                state.paper = r.paper;
                upsertPaperToStore(state.paper);
                state.typeOrder = state.paper.typeOrder.slice();
                state.selected = null;
                closeCreate();
                openEditor();
            });
        }
    };

    const bindEditorModal = () => {
        const { editorClose, editorModal, btnCoverage } = els();
        editorClose.forEach(btn => btn.addEventListener('click', closeEditor));
        if (btnCoverage && !btnCoverage.dataset.bound) {
            btnCoverage.dataset.bound = '1';
            btnCoverage.addEventListener('click', () => {
                const p = state.paper;
                if (!p) return;
                upsertPaperToStore(p);
                window.location.href = `paper-coverage-analysis.html?paperId=${encodeURIComponent(String(p.id || ''))}`;
            });
        }
        if (editorModal && !editorModal.dataset.sideBound) {
            editorModal.dataset.sideBound = '1';
            editorModal.addEventListener('click', (e) => {
                const scoreBtn = e.target.closest?.('[data-paper-score-open]');
                if (scoreBtn) openScoreConfig();
            });
        }
    };

    const bindAiModal = () => {
        const { aiModal, aiClose, aiConfirm, aiBackground, aiMsg, aiModeWrap, aiModelSelect, aiAbilityInput, aiAbilityDropdown, aiAbilitySelected, aiMaterialDropdown, aiMaterialSelected, aiUploadInput, aiUploadSelected, aiAdvancedToggle, aiAdvancedTable, aiReviewModal, aiReviewClose, aiReviewConfirm, aiReviewRegenerate, aiReviewList } = els();
        if (aiClose) aiClose.forEach(btn => btn.addEventListener('click', closeAiModal));
        if (aiModal) {
            aiModal.addEventListener('click', (e) => {
                if (e.target === aiModal) closeAiModal();
            });
        }
        if (aiConfirm) {
            aiConfirm.addEventListener('click', () => confirmAiGenerate());
        }
        if (aiBackground) {
            aiBackground.addEventListener('click', () => startAiBackgroundGenerate());
        }
        if (aiMsg) aiMsg.textContent = '';

        if (aiModeWrap && !aiModeWrap.dataset.bound) {
            aiModeWrap.dataset.bound = '1';
            aiModeWrap.addEventListener('change', () => renderAiModeUI());
        }
        if (aiAdvancedToggle && !aiAdvancedToggle.dataset.bound) {
            aiAdvancedToggle.dataset.bound = '1';
            aiAdvancedToggle.addEventListener('change', () => renderAiModeUI());
        }
        if (aiModelSelect && !aiModelSelect.dataset.bound) {
            aiModelSelect.dataset.bound = '1';
            aiModelSelect.addEventListener('change', () => {
                const next = String(aiModelSelect.value || '').trim();
                state.aiConfig.modelId = next;
                state.aiConfig.abilityIds = [];
                state.aiAbilityDim = '';
                updateAiAbilityInput();
                renderAiAdvancedTable();
                renderAiAbilityPicker();
            });
        }
        const essayQtyEl = document.getElementById('paper-ai-qty-essay');
        if (essayQtyEl && !essayQtyEl.dataset.boundEssay) {
            essayQtyEl.dataset.boundEssay = '1';
            essayQtyEl.addEventListener('input', () => renderAiEssayKUI());
            essayQtyEl.addEventListener('change', () => renderAiEssayKUI());
        }
        if (aiAbilityInput && !aiAbilityInput.dataset.bound) {
            aiAbilityInput.dataset.bound = '1';
            aiAbilityInput.addEventListener('click', (e) => {
                e.preventDefault();
                e.stopPropagation();
                toggleAiAbilityDropdown();
            });
        }
        if (aiAbilitySelected && !aiAbilitySelected.dataset.bound) {
            aiAbilitySelected.dataset.bound = '1';
            aiAbilitySelected.addEventListener('click', (e) => {
                const icon = e.target.closest?.('[data-paper-ai-ability-remove]');
                if (!icon) return;
                e.preventDefault();
                const id = icon.getAttribute('data-paper-ai-ability-remove') || '';
                state.aiConfig.abilityIds = (state.aiConfig.abilityIds || []).filter(v => String(v) !== String(id));
                updateAiAbilityInput();
                renderAiAdvancedTable();
            });
        }
        if (aiMaterialSelected && !aiMaterialSelected.dataset.bound) {
            aiMaterialSelected.dataset.bound = '1';
            aiMaterialSelected.addEventListener('click', (e) => {
                const icon = e.target.closest?.('[data-paper-ai-material-remove]');
                if (!icon) return;
                e.preventDefault();
                const id = icon.getAttribute('data-paper-ai-material-remove') || '';
                state.aiConfig.materialIds = (state.aiConfig.materialIds || []).filter(v => String(v) !== String(id));
                state.aiMaterialSelectedIds = state.aiConfig.materialIds.slice();
                renderAiMaterialPicker();
                renderAiAdvancedTable();
            });
        }
        if (aiUploadInput && !aiUploadInput.dataset.bound) {
            aiUploadInput.dataset.bound = '1';
            aiUploadInput.addEventListener('change', () => {
                readAiUploadFiles();
                renderAiUploadList();
                renderAiAdvancedTable();
            });
        }
        if (aiUploadSelected && !aiUploadSelected.dataset.bound) {
            aiUploadSelected.dataset.bound = '1';
            aiUploadSelected.addEventListener('click', (e) => {
                const icon = e.target.closest?.('[data-paper-ai-upload-remove]');
                if (!icon) return;
                e.preventDefault();
                const id = icon.getAttribute('data-paper-ai-upload-remove') || '';
                state.aiConfig.uploads = (Array.isArray(state.aiConfig.uploads) ? state.aiConfig.uploads : []).filter(f => String(f?.id || '') !== String(id));
                renderAiUploadList();
                renderAiAdvancedTable();
            });
        }
        if (aiAdvancedTable && !aiAdvancedTable.dataset.bound) {
            aiAdvancedTable.dataset.bound = '1';
            aiAdvancedTable.addEventListener('click', (e) => {
                const btn = e.target.closest?.('[data-paper-ai-adv-copy]');
                if (!btn) return;
                e.preventDefault();
                aiAdvCopyFirstRow();
            });
        }
        if (aiModal && !aiModal.dataset.dropdownBound) {
            aiModal.dataset.dropdownBound = '1';
            aiModal.addEventListener('click', (e) => {
                const t = e.target;
                const inAbility = t instanceof HTMLElement ? t.closest?.('.paper-ai-ability-selector') : null;
                const inAbilityDrop = t instanceof HTMLElement ? t.closest?.('#paper-ai-ability-dropdown') : null;
                if (!inAbility && !inAbilityDrop && aiAbilityDropdown) aiAbilityDropdown.classList.add('hidden');
                const inMat = t instanceof HTMLElement ? t.closest?.('.paper-ai-material-selector') : null;
                const inMatDrop = t instanceof HTMLElement ? t.closest?.('#paper-ai-material-dropdown') : null;
                if (!inMat && !inMatDrop && aiMaterialDropdown) aiMaterialDropdown.classList.add('hidden');
            });
        }

        if (aiReviewClose) aiReviewClose.forEach(btn => btn.addEventListener('click', closeAiReviewModal));
        if (aiReviewModal && !aiReviewModal.dataset.bound) {
            aiReviewModal.dataset.bound = '1';
            aiReviewModal.addEventListener('click', (e) => {
                if (e.target === aiReviewModal) closeAiReviewModal();
            });
        }
        if (aiReviewConfirm && !aiReviewConfirm.dataset.bound) {
            aiReviewConfirm.dataset.bound = '1';
            aiReviewConfirm.addEventListener('click', () => {
                if (state.aiBatch) confirmAiReviewWrite();
                else if (state.aiNormalReview) confirmNormalAiWrite();
            });
        }
        if (aiReviewRegenerate && !aiReviewRegenerate.dataset.bound) {
            aiReviewRegenerate.dataset.bound = '1';
            aiReviewRegenerate.addEventListener('click', () => {
                if (state.aiBatch) regenerateAiReview();
                else if (state.aiNormalReview) regenerateNormalAiAll();
            });
        }

        if (aiReviewList && !aiReviewList.dataset.boundActions) {
            aiReviewList.dataset.boundActions = '1';
            aiReviewList.addEventListener('click', (e) => {
                if (state.aiNormalReview) {
                    const remove = e.target.closest?.('[data-ai-review-ability-remove]');
                    if (remove) {
                        e.preventDefault();
                        const idx = Number(remove.getAttribute('data-ai-review-idx'));
                        const encoded = remove.getAttribute('data-ai-review-ability-remove') || '';
                        const id = decodeURIComponent(String(encoded || ''));
                        const n = state.aiNormalReview;
                        if (!n || !Number.isFinite(idx) || idx < 0 || idx >= (n.preview || []).length) return;
                        const q = n.preview[idx];
                        const ids = Array.isArray(q.aiAbilityIds) ? q.aiAbilityIds.map(String).filter(Boolean) : (q.tagId ? [String(q.tagId)] : []);
                        const next = ids.filter(x => x !== String(id));
                        const modelId = String(n.summary?.modelId || state.aiConfig?.modelId || '').trim();
                        const tree = getAbilityTree(modelId);
                        const map = new Map();
                        tree.forEach(d => (d.abilities || []).forEach(a => map.set(String(a.id), { dim: d.dim, name: a.name })));
                        q.aiAbilityIds = next;
                        q.aiAbilityNames = next.map(x => map.get(String(x))?.name || String(x));
                        if (next.length) {
                            const first = map.get(String(next[0])) || { dim: '', name: '' };
                            q.tagId = String(next[0]);
                            q.tagDim = String(first.dim || '');
                            q.tagName = String(first.name || '');
                        } else {
                            q.tagId = '';
                            q.tagDim = '';
                            q.tagName = '';
                        }
                        const slot = n.slots?.[idx];
                        if (slot && String(slot.source || '') === 'ability') slot.abilityIds = next.slice();
                        renderAiReview();
                        return;
                    }
                    const add = e.target.closest?.('[data-ai-review-ability-add],[data-ai-review-ability-pick]');
                    if (add) {
                        e.preventDefault();
                        const idx = Number(add.getAttribute('data-ai-review-idx'));
                        const n = state.aiNormalReview;
                        if (!n || !Number.isFinite(idx) || idx < 0 || idx >= (n.preview || []).length) return;
                        const q = n.preview[idx];
                        const poolIds = Array.isArray(n.summary?.abilityIds) ? n.summary.abilityIds.map(String).filter(Boolean) : (state.aiConfig.abilityIds || []).map(String);
                        const curIds = Array.isArray(q.aiAbilityIds) ? q.aiAbilityIds.map(String).filter(Boolean) : (q.tagId ? [String(q.tagId)] : []);
                        const nextId = poolIds.find(id => !curIds.includes(id)) || '';
                        if (!nextId) return;
                        const next = String(q.type) === 'essay' ? curIds.concat([nextId]).slice(0, 3) : [nextId];
                        const modelId = String(n.summary?.modelId || state.aiConfig?.modelId || '').trim();
                        const tree = getAbilityTree(modelId);
                        const map = new Map();
                        tree.forEach(d => (d.abilities || []).forEach(a => map.set(String(a.id), { dim: d.dim, name: a.name })));
                        q.aiAbilityIds = next;
                        q.aiAbilityNames = next.map(x => map.get(String(x))?.name || String(x));
                        const first = map.get(String(next[0])) || { dim: '', name: '' };
                        q.tagId = String(next[0]);
                        q.tagDim = String(first.dim || '');
                        q.tagName = String(first.name || '');
                        const slot = n.slots?.[idx];
                        if (slot && String(slot.source || '') === 'ability') slot.abilityIds = next.slice();
                        renderAiReview();
                        return;
                    }
                    const btn = e.target.closest?.('button[data-ai-normal-action]');
                    if (!btn) return;
                    e.preventDefault();
                    const action = btn.getAttribute('data-ai-normal-action') || '';
                    const idx = btn.getAttribute('data-ai-normal-idx');
                    if (action === 'regen') regenerateNormalAiOne(idx);
                    if (action === 'del') deleteNormalAiOne(idx);
                    return;
                }
                if (state.aiBatch) {
                    const btn = e.target.closest?.('button[data-ai-batch-action]');
                    if (!btn) return;
                    e.preventDefault();
                    const action = btn.getAttribute('data-ai-batch-action') || '';
                    const idx = btn.getAttribute('data-ai-batch-idx');
                    if (action === 'regen') regenerateAiBatchOne(idx);
                    if (action === 'del') deleteAiBatchOne(idx);
                }
            });
        }
    };

    const bindDrawPreviewModal = () => {
        const { drawPreviewModal, drawPreviewClose, drawPreviewConfirm, drawPreviewList } = els();
        if (drawPreviewClose) drawPreviewClose.forEach(btn => btn.addEventListener('click', closeDrawPreviewModal));
        if (drawPreviewModal && !drawPreviewModal.dataset.bound) {
            drawPreviewModal.dataset.bound = '1';
            drawPreviewModal.addEventListener('click', (e) => {
                if (e.target === drawPreviewModal) closeDrawPreviewModal();
            });
        }
        if (drawPreviewConfirm && !drawPreviewConfirm.dataset.bound) {
            drawPreviewConfirm.dataset.bound = '1';
            drawPreviewConfirm.addEventListener('click', () => {
                const p = state.paper;
                const dp = state.drawPreview;
                if (!p || !dp) return;
                const list = dp.preview || [];
                if (!list.length) {
                    dp.message = '暂无题目可写入';
                    renderDrawPreview();
                    return;
                }
                list.forEach(q => p.questions.push(q));
                renumber();
                renderEditor();
                closeDrawPreviewModal();
            });
        }
        if (drawPreviewList && !drawPreviewList.dataset.bound) {
            drawPreviewList.dataset.bound = '1';
            drawPreviewList.addEventListener('click', (e) => {
                const btn = e.target.closest?.('button[data-draw-action]');
                if (!btn) return;
                e.preventDefault();
                const action = btn.getAttribute('data-draw-action') || '';
                const idx = btn.getAttribute('data-draw-idx');
                if (action !== 'del') return;
                const dp = state.drawPreview;
                if (!dp) return;
                const i = Number(idx);
                if (!Number.isFinite(i) || i < 0 || i >= (dp.preview || []).length) return;
                dp.preview.splice(i, 1);
                renderDrawPreview();
            });
        }
    };

    const bindImportModal = () => {
        const { importModal, importClose, importTabBtns, importConfirm, importTypeFilter, importDiffFilter, importKeyword } = els();
        if (importClose) importClose.forEach(btn => btn.addEventListener('click', closeImportModal));
        if (importModal) {
            importModal.addEventListener('click', (e) => {
                if (e.target === importModal) closeImportModal();
            });
        }
        importTabBtns.forEach(btn => {
            btn.addEventListener('click', () => {
                const tab = btn.getAttribute('data-paper-import-tab') || 'manual';
                switchImportTab(tab);
            });
        });
        if (importTypeFilter) importTypeFilter.addEventListener('change', renderImportList);
        if (importDiffFilter) importDiffFilter.addEventListener('change', renderImportList);
        if (importKeyword) importKeyword.addEventListener('input', renderImportList);
        if (importConfirm) {
            importConfirm.addEventListener('click', () => {
                if (state.importTab === 'manual') importSelectedManual();
                else runSystemDraw();
            });
        }
    };

    const bindSaveBankModal = () => {
        const { saveBankModal, saveBankClose, saveBankConfirm } = els();
        if (saveBankClose) saveBankClose.forEach(btn => btn.addEventListener('click', closeSaveBankModal));
        if (saveBankModal) {
            saveBankModal.addEventListener('click', (e) => {
                if (e.target === saveBankModal) closeSaveBankModal();
            });
        }
        if (saveBankConfirm) saveBankConfirm.addEventListener('click', () => confirmSaveBank());
    };

    const bindScoreConfigModal = () => {
        const { scoreConfigModal, scoreConfigClose } = els();
        if (scoreConfigClose) scoreConfigClose.forEach(btn => btn.addEventListener('click', closeScoreConfigModal));
        if (scoreConfigModal && !scoreConfigModal.dataset.bound) {
            scoreConfigModal.dataset.bound = '1';
            scoreConfigModal.addEventListener('click', (e) => {
                if (e.target === scoreConfigModal) closeScoreConfigModal();
            });
        }
    };

    const bindAddTypeModal = () => {
        const { addTypeModal, addTypeClose, addTypeBtns } = els();
        if (addTypeClose) addTypeClose.forEach(btn => btn.addEventListener('click', closeAddTypeModal));
        if (addTypeModal) {
            addTypeModal.addEventListener('click', (e) => {
                if (e.target === addTypeModal) closeAddTypeModal();
            });
        }
        addTypeBtns.forEach(btn => {
            btn.addEventListener('click', () => {
                if (isPublished()) return;
                const typeKey = btn.getAttribute('data-paper-addtype') || 'single';
                addQuestion(typeKey);
                closeAddTypeModal();
            });
        });
    };

    const init = () => {
        bindCreateModal();
        bindEditorModal();
        bindAiModal();
        bindScoreConfigPanel();
        bindScoreConfigModal();
        bindImportModal();
        bindDrawPreviewModal();
        bindSaveBankModal();
        bindAddTypeModal();
        try {
            const params = new URLSearchParams(window.location.search || '');
            const openId = String(params.get('openPaperId') || '').trim();
            if (openId) {
                const map = loadPaperLibraryPaperMap();
                const paper = map && map[openId];
                if (paper) {
                    state.paper = cloneDeep(paper);
                    state.typeOrder = state.paper?.typeOrder?.slice?.() || typeDefs.map(t => t.key);
                    state.selected = null;
                    state.expandedId = null;
                    setEditorPublishedUi();
                    openEditor();
                }
            }
        } catch {
        }
    };

    window.PaperLibrary = window.PaperLibrary || {};
    window.PaperLibrary.openEditorById = async (paperId) => {
        const id = String(paperId || '');
        if (!id) return;
        const map = loadPaperLibraryPaperMap();
        let paper = map && map[id];
        if (!paper) {
            try {
                paper = await apiRequest(`/api/papers/${encodeURIComponent(id)}`);
                if (paper) {
                    map[String(id)] = paper;
                    persistPaperLibraryPaperMap(map);
                }
            } catch {
                paper = null;
            }
        }
        if (!paper) return;
        state.paper = cloneDeep(paper);
        state.typeOrder = state.paper?.typeOrder?.slice?.() || typeDefs.map(t => t.key);
        state.selected = null;
        state.expandedId = null;
        setEditorPublishedUi();
        openEditor();
    };

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', init);
    } else {
        init();
    }
})();
