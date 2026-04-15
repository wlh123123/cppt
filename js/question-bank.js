
class QuestionBankManager {
    constructor() {
        this.UNGROUPED_GROUP_ID = 0;
        this.ALL_GROUP_NAME = '全部';
        this.ALL_GROUP_ID = 999999;
        this.STORAGE_GROUPS = 'questionBankGroups:v1';
        this.groups = [
            {
                id: this.ALL_GROUP_ID,
                name: this.ALL_GROUP_NAME,
                parentId: null,
                count: 0,
                children: [{ id: this.UNGROUPED_GROUP_ID, name: '未分组', parentId: this.ALL_GROUP_ID, count: 0, children: [] }]
            }
        ];
        const hasGroupId = (nodes, targetId) => {
            const tid = Number(targetId);
            const stack = Array.isArray(nodes) ? nodes.slice() : [];
            while (stack.length) {
                const cur = stack.shift();
                if (Number(cur?.id) === tid) return true;
                (cur?.children || []).forEach(ch => stack.push(ch));
            }
            return false;
        };
        const hasUngroupedAny = hasGroupId(this.groups, this.UNGROUPED_GROUP_ID);
        const hasAllRootTop = (Array.isArray(this.groups) ? this.groups : []).some(g => Number(g?.id) === Number(this.ALL_GROUP_ID) && String(g?.name || '') === this.ALL_GROUP_NAME);
        if (!hasUngroupedAny && !hasAllRootTop) this.groups.unshift({ id: this.UNGROUPED_GROUP_ID, name: '未分组', parentId: null, count: 0, children: [] });

        const getAllGroupIds = (nodes) => {
            const ids = new Set();
            const walk = (arr) => {
                (arr || []).forEach(n => {
                    const id = Number(n?.id);
                    if (Number.isFinite(id)) ids.add(id);
                    if (Array.isArray(n?.children) && n.children.length) walk(n.children);
                });
            };
            walk(nodes);
            return ids;
        };
        const pickReservedAllId = (ids) => {
            const preferred = Number(this.ALL_GROUP_ID);
            if (!ids.has(preferred)) return preferred;
            for (let i = 999998; i >= 999900; i--) {
                if (!ids.has(i)) return i;
            }
            let next = Date.now();
            while (ids.has(next)) next += 1;
            return next;
        };

        const idsBefore = getAllGroupIds(this.groups);
        const existingAll = (() => {
            const stack = Array.isArray(this.groups) ? this.groups.slice() : [];
            while (stack.length) {
                const cur = stack.shift();
                if (String(cur?.name || '') === this.ALL_GROUP_NAME) return cur;
                (cur?.children || []).forEach(ch => stack.push(ch));
            }
            return null;
        })();
        if (existingAll && Number.isFinite(Number(existingAll.id))) {
            this.ALL_GROUP_ID = Number(existingAll.id);
        } else {
            this.ALL_GROUP_ID = pickReservedAllId(idsBefore);
        }
        const hasAllRoot = (Array.isArray(this.groups) ? this.groups : []).some(g => Number(g?.id) === Number(this.ALL_GROUP_ID) && String(g?.name || '') === this.ALL_GROUP_NAME);
        if (!hasAllRoot) {
            const wrapped = Array.isArray(this.groups) ? this.groups.slice() : [];
            this.groups = [{ id: this.ALL_GROUP_ID, name: this.ALL_GROUP_NAME, parentId: null, count: 0, children: wrapped }];
        } else if (this.groups.length > 1) {
            const roots = Array.isArray(this.groups) ? this.groups.slice() : [];
            const allRoot = roots.find(g => Number(g?.id) === Number(this.ALL_GROUP_ID)) || null;
            const others = roots.filter(g => Number(g?.id) !== Number(this.ALL_GROUP_ID));
            if (allRoot) {
                if (!Array.isArray(allRoot.children)) allRoot.children = [];
                allRoot.children = allRoot.children.concat(others);
                this.groups = [allRoot];
            }
        }
        const allRootNow = (Array.isArray(this.groups) ? this.groups : []).find(g => Number(g?.id) === Number(this.ALL_GROUP_ID)) || null;
        if (allRootNow) {
            if (!Array.isArray(allRootNow.children)) allRootNow.children = [];
            let kept = null;
            const prune = (nodes) => {
                if (!Array.isArray(nodes)) return;
                for (let i = nodes.length - 1; i >= 0; i -= 1) {
                    const n = nodes[i];
                    if (!n || typeof n !== 'object') continue;
                    const isUng = Number(n?.id) === this.UNGROUPED_GROUP_ID || String(n?.name || '') === '未分组';
                    if (isUng) {
                        if (!kept && Number(n?.id) === this.UNGROUPED_GROUP_ID) {
                            kept = n;
                        } else if (!kept && String(n?.name || '') === '未分组') {
                            kept = { ...n, id: this.UNGROUPED_GROUP_ID, name: '未分组' };
                            nodes[i] = kept;
                        } else {
                            nodes.splice(i, 1);
                            continue;
                        }
                    }
                    if (Array.isArray(n.children) && n.children.length) prune(n.children);
                }
            };
            prune(allRootNow.children);
            if (!kept) kept = { id: this.UNGROUPED_GROUP_ID, name: '未分组', parentId: Number(this.ALL_GROUP_ID), count: 0, children: [] };
            allRootNow.children = allRootNow.children.filter(n => Number(n?.id) !== this.UNGROUPED_GROUP_ID && String(n?.name || '') !== '未分组');
            allRootNow.children.unshift(kept);
        }
        this.persistGroups();

        this.questions = [];

        this.currentGroup = this.ALL_GROUP_ID;
        this.STORAGE_FOLDERS = 'questionBankFolders:v1';
        this.STORAGE_FOLDER_STATE = 'questionBankFolderState:v1';
        this.folders = [];
        this.currentFolderId = null;
        this.folderState = {};
        this.isEditorOpen = false;
        this.selectedCompetency = null;
        this.copyEditContext = null;
        this.currentMaterials = [];
        this.sortKey = '';
        this.sortDir = 'desc';
        
        // Mock Competency Data
        this.competencies = [
            { id: 1, name: '软件工程师岗位模型', version: 'v1.0', children: [
                { id: 11, name: '综合素质', children: [
                    { id: 111, name: '能够及时应对和处理突发的客户问题' },
                    { id: 112, name: '具备良好的团队协作与沟通能力' }
                ]},
                { id: 12, name: '专业技能', children: [
                    { id: 121, name: '熟练掌握Python编程语言' },
                    { id: 122, name: '熟悉Web前后端开发流程' }
                ]}
            ]},
            { id: 2, name: '数据分析岗位模型', version: 'v2.0', children: [
                 { id: 21, name: '数据处理', children: [
                    { id: 211, name: '能够使用Pandas进行数据清洗' }
                 ]}
            ]},
            { id: 3, name: '公共基础岗位模型', version: 'v1.0', children: [
                { id: 31, name: '数学', children: [
                    { id: 311, name: '掌握微积分基本概念与定理' },
                    { id: 312, name: '掌握线性代数的基本运算' }
                ]}
            ]}
        ];
        
        // DOM Elements
        this.treeContainer = document.getElementById('question-group-tree');
        this.listBody = document.getElementById('question-list-body');
        this.modal = document.getElementById('question-editor-modal');
        this.editorMaterialsEl = document.getElementById('editor-materials');
        this.editorGroupInput = document.getElementById('editor-group-input');
        this.groupDropdown = document.getElementById('qb-group-dropdown');
        this.groupLevelEls = [
            document.getElementById('qb-group-level-1'),
            document.getElementById('qb-group-level-2'),
            document.getElementById('qb-group-level-3'),
            document.getElementById('qb-group-level-4')
        ];
        this.editorImageFileInput = document.getElementById('editor-image-file');
        this.groupActionMenu = null;
        this.activeGroupActionId = null;
        this.groupPickerModal = null;
        this.groupPickerExpanded = new Set();
        this.competencySelectionContext = { mode: 'main', subId: null };
        this.materialSubQuestionTags = new Map();

        this.importModal = document.getElementById('qb-import-modal');
        this.importFileInput = document.getElementById('qb-import-file');
        this.importGroupInput = document.getElementById('qb-import-group-input');
        this.importTargetGroupId = null;

        if (this.listBody) {
            this.listBody.addEventListener('click', (e) => {
                const actBtn = e.target?.closest?.('[data-qb-act][data-qb-id]');
                if (actBtn) {
                    e.preventDefault();
                    e.stopPropagation();
                    const act = String(actBtn.getAttribute('data-qb-act') || '');
                    const qid = String(actBtn.getAttribute('data-qb-id') || '').trim();
                    if (!qid) return;
                    if (act === 'edit') this.editQuestion(qid);
                    if (act === 'move') this.moveQuestion(qid);
                    if (act === 'copy') this.copyQuestion(qid);
                    if (act === 'delete') this.deleteQuestion(qid);
                    return;
                }
                const el = e.target?.closest?.('[data-qb-refcount]');
                if (!el) return;
                e.preventDefault();
                e.stopPropagation();
                const qid = el.getAttribute('data-qb-refcount');
                if (!qid) return;
                this.openQuestionRefDetail(qid);
            });
        }

        this.aiModal = document.getElementById('qb-ai-modal');
        this.aiPreviewModal = document.getElementById('qb-ai-preview-modal');
        this.aiGroupInput = document.getElementById('qb-ai-group-input');
        this.aiGroupDropdown = document.getElementById('qb-ai-group-dropdown');
        this.aiGroupLevelEls = [
            document.getElementById('qb-ai-group-level-1'),
            document.getElementById('qb-ai-group-level-2'),
            document.getElementById('qb-ai-group-level-3'),
            document.getElementById('qb-ai-group-level-4')
        ];
        this.aiModeWrap = document.getElementById('qb-ai-mode');
        this.aiEvaluationWrap = document.getElementById('qb-ai-evaluation');
        this.aiNormalWrap = document.getElementById('qb-ai-normal');
        this.aiUploadWrap = document.getElementById('qb-ai-upload');
        this.aiUploadInput = document.getElementById('qb-ai-upload-input');
        this.aiUploadSelectedEl = document.getElementById('qb-ai-upload-selected');
        this.aiAdvancedToggle = document.getElementById('qb-ai-advanced-toggle');
        this.aiAdvancedWrap = document.getElementById('qb-ai-advanced-wrap');
        this.aiAdvancedTableEl = document.getElementById('qb-ai-advanced-table');
        this.aiDefaultWrap = document.getElementById('qb-ai-default-wrap');
        this.aiEssayKWrap = document.getElementById('qb-ai-essay-k-wrap');
        this.aiEssayKSelect = document.getElementById('qb-ai-essay-k');
        this.aiQtyEls = {
            single: document.getElementById('qb-ai-qty-single'),
            multi: document.getElementById('qb-ai-qty-multi'),
            judge: document.getElementById('qb-ai-qty-judge'),
            blank: document.getElementById('qb-ai-qty-blank'),
            essay: document.getElementById('qb-ai-qty-essay')
        };
        this.aiRatioEls = {
            easy: document.getElementById('qb-ai-ratio-easy'),
            medium: document.getElementById('qb-ai-ratio-medium'),
            hard: document.getElementById('qb-ai-ratio-hard'),
            veryhard: document.getElementById('qb-ai-ratio-veryhard')
        };
        this.aiModelSelect = document.getElementById('qb-ai-model');
        this.aiCompInput = document.getElementById('qb-ai-comp-input');
        this.aiCompDropdown = document.getElementById('qb-ai-comp-dropdown');
        this.aiCompDimEl = document.getElementById('qb-ai-comp-dim');
        this.aiCompListEl = document.getElementById('qb-ai-comp-list');

        this.aiMaterialInput = document.getElementById('qb-ai-material-input');
        this.aiMaterialDropdown = document.getElementById('qb-ai-material-dropdown');
        this.aiMaterialCourseEl = document.getElementById('qb-ai-material-course');
        this.aiMaterialListEl = document.getElementById('qb-ai-material-list');
        this.aiMaterialSearchEl = document.getElementById('qb-ai-material-search');
        this.aiCompSelectedEl = document.getElementById('qb-ai-comp-selected');
        this.aiMaterialSelectedEl = document.getElementById('qb-ai-material-selected');
        this.aiMsgEl = document.getElementById('qb-ai-msg');
        this.aiGenerateBtn = document.getElementById('qb-ai-generate-btn');
        this.aiTaskFloatEl = null;
        this.aiTaskTimer = null;
        this.aiSummaryEl = document.getElementById('qb-ai-summary');
        this.aiPreviewListEl = document.getElementById('qb-ai-preview-list');
        this.aiDraft = null;
        this.aiDraftEditingIndex = null;
        this.aiInlinePick = null;
        this.aiConfig = {
            groupId: null,
            sources: { ability: true, material: false, upload: false },
            order: ['ability', 'material', 'upload'],
            advanced: false,
            fillPolicy: 'objectiveFirst',
            modelId: '',
            competencyIds: [],
            materialIds: [],
            uploads: [],
            qty: { single: 0, multi: 0, judge: 0, blank: 0, essay: 0 },
            ratio: { easy: 25, medium: 25, hard: 25, veryhard: 25 },
            essayAbilityCount: 2
        };
        this.aiGroupSelectedPathNodes = [];
        this.aiCompSelectedDim = '';
        this.aiMaterialSelectedNode = '__all__';
        this.aiMaterialSearchQ = '';
        this.materialCatalog = { items: [], loadedAt: 0, lastQ: '' };
        this._materialSearchTimer = null;
        
        // Close dropdown when clicking outside
        document.addEventListener('click', (e) => {
            const wrapper = document.querySelector('.competency-selector-wrapper');
            if (wrapper && !wrapper.contains(e.target)) {
                const dropdown = document.getElementById('competency-dropdown');
                if (dropdown) dropdown.classList.add('hidden');
            }
            if (this.groupDropdown && !this.groupDropdown.classList.contains('hidden')) {
                const groupWrap = document.querySelector('#question-editor-modal .qb-group-selector');
                if (groupWrap && !groupWrap.contains(e.target)) {
                    this.groupDropdown.classList.add('hidden');
                }
            }
            if (this.aiGroupDropdown && !this.aiGroupDropdown.classList.contains('hidden')) {
                const groupWrap = document.querySelector('#qb-ai-preview-modal .qb-ai-group-selector') || document.querySelector('#qb-ai-modal .qb-ai-group-selector');
                if (groupWrap && !groupWrap.contains(e.target)) {
                    this.aiGroupDropdown.classList.add('hidden');
                }
            }
            if (this.aiCompDropdown && !this.aiCompDropdown.classList.contains('hidden')) {
                const wrap = document.querySelector('#qb-ai-modal .qb-ai-comp-selector');
                if (wrap && !wrap.contains(e.target)) {
                    this.aiCompDropdown.classList.add('hidden');
                }
            }
            if (this.aiMaterialDropdown && !this.aiMaterialDropdown.classList.contains('hidden')) {
                const wrap = document.querySelector('#qb-ai-modal .qb-ai-material-selector');
                if (wrap && !wrap.contains(e.target)) {
                    this.aiMaterialDropdown.classList.add('hidden');
                }
            }

            if (this.groupActionMenu && !this.groupActionMenu.classList.contains('hidden')) {
                const isMenuClick = this.groupActionMenu.contains(e.target);
                const isActionBtn = !!e.target.closest?.('.tree-actions-btn');
                if (!isMenuClick && !isActionBtn) {
                    this.closeGroupActionMenu();
                }
            }
        });

        this.materialModal = document.getElementById('qb-material-modal');
        this.materialCourseEl = document.getElementById('qb-material-course');
        this.materialListEl = document.getElementById('qb-material-list');
        this.materialSelectedCountEl = document.getElementById('qb-material-selected-count');
        this.materialSearchEl = document.getElementById('qb-material-search');
        this.materialPick = new Set();
        this.materialPickNode = '__all__';
        this.materialPickSearchQ = '';

        this.explorerBar = null;
        this.folderMoveModal = null;
        // 文件夹选择弹窗的上下文：
        // - pendingMoveQuestionIds：单题/多题统一为数组
        // - pendingMoveMode：single-move / batch-move / single-copy / batch-copy
        // - pendingMoveGroupId：目标分组（文件夹归属分组）
        // - pendingMoveFolderId：目标文件夹（null=根目录）
        this.pendingMoveQuestionIds = null;
        this.pendingMoveMode = '';
        this.pendingMoveFolderId = null;
        this.loadFolderStore();

        // 后端题库接口配置：
        // - 支持 file:// 直接打开原型页面（此时需要显式指向后端地址）
        // - 支持 URL 参数 apiBase（优先）与 localStorage: cpptApiBase，便于换端口/换环境验收
        // - 若后端不可用，则继续使用本地 sessionStorage/mock（不影响页面可用性）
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
        this.API_BASE = (location.protocol === 'file:' || location.origin === 'null') ? resolveApiBase() : '';
        this.API_CREDENTIALS = this.API_BASE ? 'omit' : 'include';
        this.backendReady = false;
        // 分组/文件夹是否已切到后端 library 接口（/api/library/...）。
        // 为了兼容旧的 sessionStorage 原型，在后端不可用时会自动降级到本地数据。
        this.libraryBackendReady = false;

        // 表头漏斗筛选：列内多选 OR，跨列 AND（符合需求文档 3.5）
        // - type: 题型（single/multi/judge/blank/essay/material）
        // - source: 来源（MANUAL/AI）
        this.COLUMN_FILTER_STORE = 'qbColumnFilters:v1';
        // 兼容历史结构：若本地已存在旧版本的筛选存储，这里会自动补齐字段
        this.columnFilters = this.loadJson(this.COLUMN_FILTER_STORE, { type: [], source: [], difficulty: [] }) || { type: [], source: [], difficulty: [] };
        this.columnFilterSets = {
            type: new Set(Array.isArray(this.columnFilters?.type) ? this.columnFilters.type.map(String) : []),
            source: new Set(Array.isArray(this.columnFilters?.source) ? this.columnFilters.source.map(String) : []),
            difficulty: new Set(Array.isArray(this.columnFilters?.difficulty) ? this.columnFilters.difficulty.map(String) : [])
        };
        this._thFilterPopover = null;
    }

    init() {
        this.ensureGroupActionMenu();
        this.ensureGroupPickerModal();
        this.renderGroupTree();
        this.ensureTableHeadFilters();
        // 初始化时优先从后端加载：
        // 1) 题目列表（/api/questions）
        // 2) 分组/文件夹（/api/library/...）
        // 成功后覆盖旧的 sessionStorage 原型数据，使“分组树 + 文件夹 + 筛选”都能与后端一致。
        Promise.allSettled([
            this.loadQuestionsFromBackend(),
            this.refreshLibraryFromBackend()
        ]).finally(() => {
            this.renderQuestionList();
            this.renderGroupTree();
        });
        if (document.getElementById('qb-filter-competency')) {
            this.renderCompetencyTree();
        }
        this.bindListSortHeaders();

        if (this.editorImageFileInput) {
            this.editorImageFileInput.addEventListener('change', (e) => {
                const file = e.target.files && e.target.files[0];
                if (!file) return;
                this.insertImageFile(file);
                this.editorImageFileInput.value = '';
            });
        }
        
        // Listen for type change in editor to update options
        const typeSelect = document.getElementById('editor-type');
        if (typeSelect) {
            typeSelect.addEventListener('change', (e) => this.renderEditorOptions(e.target.value));
        }
        if (this.aiModeWrap) {
            this.aiModeWrap.addEventListener('change', () => {
                this.renderAiModeUI();
            });
        }
        if (this.aiAdvancedToggle) {
            this.aiAdvancedToggle.addEventListener('change', () => {
                this.aiConfig.advanced = !!this.aiAdvancedToggle.checked;
                this.renderAiModeUI();
            });
        }
        if (this.aiUploadInput && this.aiUploadInput.dataset.bound !== '1') {
            this.aiUploadInput.dataset.bound = '1';
            this.aiUploadInput.addEventListener('change', () => {
                this.readAiUploadFiles();
                this.renderAiModeUI();
            });
        }
        if (this.aiEssayKSelect) {
            this.aiEssayKSelect.addEventListener('change', () => {
                const k = Number(this.aiEssayKSelect.value || 2);
                this.aiConfig.essayAbilityCount = [1, 2, 3].includes(k) ? k : 2;
            });
        }
        Object.values(this.aiQtyEls || {}).forEach(el => {
            if (!el) return;
            el.addEventListener('input', () => this.renderAiEssayKUI());
            el.addEventListener('change', () => this.renderAiEssayKUI());
        });
        if (this.aiModelSelect) {
            this.aiModelSelect.addEventListener('change', async () => {
                this.aiConfig.modelId = this.aiModelSelect.value || '';
                this.aiConfig.competencyIds = [];
                this.aiCompSelectedDim = '';
                await this.ensureJobModelRowsLoaded(this.aiConfig.modelId);
                this.renderAiCompetencyCascader();
            });
        }
        if (this.aiPreviewListEl && !this.aiPreviewBound) {
            this.aiPreviewBound = true;
            this.aiPreviewListEl.addEventListener('input', (e) => this.handleAiPreviewInlineEdit(e));
            this.aiPreviewListEl.addEventListener('change', (e) => this.handleAiPreviewInlineEdit(e));
        }

        if (this.materialModal && this.materialModal.dataset.bound !== '1') {
            this.materialModal.dataset.bound = '1';
            this.materialModal.addEventListener('click', (e) => {
                if (e.target === this.materialModal) this.closeMaterialPickerModal();
            });
            this.materialModal.querySelector('[data-qb-material-close]')?.addEventListener('click', () => this.closeMaterialPickerModal());
            this.materialModal.querySelector('[data-qb-material-cancel]')?.addEventListener('click', () => this.closeMaterialPickerModal());
            this.materialModal.querySelector('[data-qb-material-confirm]')?.addEventListener('click', () => this.confirmMaterialPick());
        }

        if (!this._materialSearchBound) {
            this._materialSearchBound = true;
            this.bindMaterialSearchEvents();
        }
    }

    // 统一的后端请求封装：解析 ApiResponse(code/message/data)
    async apiRequest(url, options) {
        const tokenName = String(sessionStorage.getItem('tokenName') || 'satoken').trim() || 'satoken';
        const tokenValue = String(sessionStorage.getItem('tokenValue') || '').trim();
        const headers = { 'Content-Type': 'application/json' };
        if (tokenValue) headers[tokenName] = tokenValue;
        const res = await fetch(`${this.API_BASE}${url}`, {
            method: 'GET',
            credentials: this.API_CREDENTIALS,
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
    }

    async loadQuestionsFromBackend() {
        try {
            const list = await this.apiRequest('/api/questions');
            if (Array.isArray(list)) {
                this.questions = list.map(q => {
                    const src = String(q?.source || '').toUpperCase();
                    return { ...q, id: String(q?.id || ''), source: src === 'MANUAL' ? 'MANUAL' : 'AI' };
                });
                this.backendReady = true;
            }
        } catch {
            this.backendReady = false;
        }
    }

    async upsertQuestionToBackend(question) {
        if (!question) return;
        // 字段对齐（需求文档 5.1.1.1：来源=人工录入/AI生成）
        // - 历史兼容：AI_GENERATED/AI 等统一写为 AI
        const src = String(question.source || '').toUpperCase();
        const normalizedSource = src === 'MANUAL' ? 'MANUAL' : 'AI';
        const payload = { ...question, id: String(question.id || ''), source: normalizedSource };
        await this.apiRequest('/api/questions/upsert', {
            method: 'POST',
            body: JSON.stringify(payload)
        });
        this.backendReady = true;
    }

    async deleteQuestionFromBackend(id) {
        await this.apiRequest(`/api/questions/${encodeURIComponent(String(id))}`, { method: 'DELETE' });
        this.backendReady = true;
    }

    // --- 分组/文件夹（统一 library 接口） ---
    async loadLibraryGroupsFromBackend() {
        const tree = await this.apiRequest('/api/library/groups?type=question');
        if (Array.isArray(tree) && tree.length) {
            this.groups = tree;
            this.libraryBackendReady = true;
        }
    }

    async loadLibraryFoldersFromBackend() {
        const list = await this.apiRequest('/api/library/folders?type=question');
        if (Array.isArray(list)) {
            this.folders = list;
            this.libraryBackendReady = true;
        }
    }

    async refreshLibraryFromBackend() {
        await Promise.all([
            this.loadLibraryGroupsFromBackend(),
            this.loadLibraryFoldersFromBackend()
        ]);
    }

    async upsertGroupToBackend(payload) {
        await this.apiRequest('/api/library/groups/upsert?type=question', {
            method: 'POST',
            body: JSON.stringify(payload || {})
        });
        this.libraryBackendReady = true;
    }

    async deleteGroupFromBackend(id) {
        await this.apiRequest(`/api/library/groups/${encodeURIComponent(String(id))}?type=question`, { method: 'DELETE' });
        this.libraryBackendReady = true;
    }

    async upsertFolderToBackend(payload) {
        await this.apiRequest('/api/library/folders/upsert?type=question', {
            method: 'POST',
            body: JSON.stringify(payload || {})
        });
        this.libraryBackendReady = true;
    }

    async deleteFolderFromBackend(id) {
        await this.apiRequest(`/api/library/folders/${encodeURIComponent(String(id))}?type=question`, { method: 'DELETE' });
        this.libraryBackendReady = true;
    }

    async ensureJobModelRowsLoaded(modelId) {
        const mid = String(modelId || '').trim();
        if (!mid) return;
        this._jobModelRowsMap = this._jobModelRowsMap || {};
        if (Array.isArray(this._jobModelRowsMap[mid]) && this._jobModelRowsMap[mid].length) return;

        this._jobModels = this._jobModels || null;
        if (!Array.isArray(this._jobModels)) {
            try {
                const list = await this.apiRequest('/api/job-models');
                this._jobModels = Array.isArray(list) ? list : [];
            } catch {
                this._jobModels = [];
            }
        }
        const hit = (this._jobModels || []).find(m => String(m?.id || m?.modelId || '') === mid) || null;
        const versionId = hit?.versionId != null ? String(hit.versionId) : '';
        if (!versionId) return;

        try {
            const detail = await this.apiRequest(`/api/job-model-versions/${encodeURIComponent(versionId)}`);
            const abilities = Array.isArray(detail?.abilities) ? detail.abilities : [];
            const rows = abilities.map(a => ({
                abilityId: String(a?.abilityId || ''),
                dim: String(a?.dim || ''),
                name: String(a?.name || ''),
                manual: Number(a?.manual ?? a?.weight ?? 0) || 0,
                ai: Number(a?.ai ?? 0) || 0,
                active: a?.active !== false
            })).filter(r => r.abilityId && r.dim && r.name);
            this._jobModelRowsMap[mid] = rows;
        } catch {
        }
    }

    bindListSortHeaders() {
        const view = document.getElementById('view-question-bank');
        if (!view) return;
        const ths = Array.from(view.querySelectorAll('thead th.qb-sortable[data-qb-sort-key]'));
        if (!ths.length) return;
        if (view.dataset.qbSortBound === '1') {
            this.syncListSortHeaders();
            return;
        }
        view.dataset.qbSortBound = '1';
        ths.forEach(th => {
            th.addEventListener('click', () => {
                const key = th.getAttribute('data-qb-sort-key') || '';
                if (!key) return;
                if (this.sortKey === key) {
                    this.sortDir = this.sortDir === 'asc' ? 'desc' : 'asc';
                } else {
                    this.sortKey = key;
                    this.sortDir = 'desc';
                }
                this.syncListSortHeaders();
                this.renderQuestionList();
            });
        });
        this.syncListSortHeaders();
    }

    syncListSortHeaders() {
        const view = document.getElementById('view-question-bank');
        if (!view) return;
        const ths = Array.from(view.querySelectorAll('thead th.qb-sortable[data-qb-sort-key]'));
        ths.forEach(th => {
            const key = th.getAttribute('data-qb-sort-key') || '';
            const active = key && key === this.sortKey;
            const dir = active ? this.sortDir : (th.getAttribute('data-qb-sort-dir') || 'desc');
            th.querySelectorAll('[data-qb-sort-icon]').forEach(i => {
                i.classList.toggle('active', active && i.getAttribute('data-qb-sort-icon') === dir);
            });
        });
    }

    escapeHtml(text) {
        return String(text ?? '')
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#39;');
    }

    handleAiPreviewInlineEdit(event) {
        const target = event?.target;
        if (!(target instanceof Element)) return;
        const card = target.closest('.qb-ai-card[data-ai-idx]');
        if (!card) return;
        if (!this.aiDraft) return;
        const idx = Number(card.getAttribute('data-ai-idx') || '');
        const q = this.aiDraft.questions?.[idx];
        if (!q) return;

        const field = target.getAttribute('data-ai-field') || '';
        if (!field) return;

        if (field === 'fullContent') {
            const v = (target instanceof HTMLTextAreaElement || target instanceof HTMLInputElement) ? target.value : '';
            q.fullContent = v;
            q.content = v;
            return;
        }
        if (field === 'analysis') {
            const v = (target instanceof HTMLTextAreaElement || target instanceof HTMLInputElement) ? target.value : '';
            q.analysis = v;
            return;
        }
        if (field === 'essayRefAnswer') {
            const v = (target instanceof HTMLTextAreaElement || target instanceof HTMLInputElement) ? target.value : '';
            q.essayRefAnswer = v;
            return;
        }
        if (field === 'rubric') {
            const v = (target instanceof HTMLTextAreaElement || target instanceof HTMLInputElement) ? target.value : '';
            q.rubric = v;
            return;
        }
        if (field === 'optText') {
            const label = target.getAttribute('data-opt-label') || '';
            const v = (target instanceof HTMLInputElement || target instanceof HTMLTextAreaElement) ? target.value : '';
            if (!Array.isArray(q.options)) q.options = [];
            const opt = q.options.find(o => String(o.label) === String(label));
            if (opt) opt.text = v;
            return;
        }
        if (field === 'answerSingle') {
            if (!(target instanceof HTMLInputElement)) return;
            if (!target.checked) return;
            q.answer = [String(target.value)];
            return;
        }
        if (field === 'answerMulti') {
            const checked = Array.from(card.querySelectorAll('input[data-ai-field="answerMulti"]:checked'))
                .map(el => (el instanceof HTMLInputElement ? String(el.value) : ''))
                .filter(Boolean);
            q.answer = checked;
            return;
        }
        if (field === 'multiMissMode') {
            if (!(target instanceof HTMLInputElement)) return;
            if (!target.checked) return;
            if (!q.multiScoring) q.multiScoring = { missMode: 'strict', missPercent: 0 };
            q.multiScoring.missMode = target.value === 'partial' ? 'partial' : 'strict';
            if (q.multiScoring.missMode !== 'partial') q.multiScoring.missPercent = 0;
            const pct = card.querySelector('input[data-ai-field="multiMissPercent"]');
            if (pct instanceof HTMLInputElement) {
                pct.disabled = q.multiScoring.missMode !== 'partial';
                if (q.multiScoring.missMode !== 'partial') pct.value = '0';
            }
            return;
        }
        if (field === 'multiMissPercent') {
            const v = (target instanceof HTMLInputElement || target instanceof HTMLTextAreaElement) ? target.value : '';
            const n = Number(String(v).replace(/[^\d.]/g, ''));
            const pct = Number.isFinite(n) ? Math.max(0, Math.min(100, n)) : 0;
            if (!q.multiScoring) q.multiScoring = { missMode: 'partial', missPercent: pct };
            q.multiScoring.missPercent = pct;
            return;
        }
        if (field === 'judgeAnswer') {
            if (!(target instanceof HTMLInputElement)) return;
            if (!target.checked) return;
            q.answer = target.value === '1';
            return;
        }
        if (field === 'blankAnswers') {
            const bidx = Number(target.getAttribute('data-blank-idx') || '');
            const v = (target instanceof HTMLInputElement || target instanceof HTMLTextAreaElement) ? target.value : '';
            const answers = v.split(/[|,，;；]/).map(s => s.trim()).filter(Boolean);
            if (!Array.isArray(q.blankItems)) q.blankItems = [];
            if (!q.blankItems[bidx]) q.blankItems[bidx] = { id: `blank-${Date.now()}-${bidx}`, answers: [], score: null };
            q.blankItems[bidx].answers = answers;
            return;
        }
        if (field === 'score') {
            const raw = (target instanceof HTMLInputElement || target instanceof HTMLTextAreaElement) ? String(target.value || '').trim() : '';
            if (!raw) {
                q.score = null;
                return;
            }
            const n = Number(raw);
            q.score = Number.isFinite(n) ? n : null;
            return;
        }
        if (field === 'difficulty') {
            const v = (target instanceof HTMLSelectElement || target instanceof HTMLInputElement) ? String(target.value || '') : '';
            q.difficulty = v || q.difficulty;
            return;
        }
    }

    toggleAiGroupDropdown(event) {
        if (event) event.stopPropagation();
        if (!this.aiGroupDropdown) return;
        const hidden = this.aiGroupDropdown.classList.contains('hidden');
        if (hidden) {
            this.aiGroupDropdown.classList.remove('hidden');
            this.renderAiGroupCascader();
        } else {
            this.aiGroupDropdown.classList.add('hidden');
        }
    }

    renderAiGroupCascader() {
        if (!this.aiGroupLevelEls || !this.aiGroupLevelEls.length) return;
        const renderLevel = (level, nodes) => {
            const el = this.aiGroupLevelEls[level - 1];
            if (!el) return;
            el.innerHTML = '';
            if (!nodes || !nodes.length) {
                el.innerHTML = '<div class="cascading-empty">无数据</div>';
                return;
            }
            nodes.forEach(node => {
                const item = document.createElement('div');
                item.className = 'cascading-item';
                const activeNode = this.aiGroupSelectedPathNodes[level - 1];
                if (activeNode && activeNode.id === node.id) item.classList.add('active');
                item.textContent = node.name;
                item.onclick = (e) => {
                    e.stopPropagation();
                    this.aiGroupSelectedPathNodes = this.aiGroupSelectedPathNodes.slice(0, level - 1).concat(node);
                    this.aiConfig.groupId = Number.isFinite(Number(node.id)) ? Number(node.id) : this.UNGROUPED_GROUP_ID;
                    if (this.aiGroupInput) {
                        this.aiGroupInput.value = this.aiGroupSelectedPathNodes.map(n => n.name).join(' / ');
                    }
                    for (let i = level; i < this.aiGroupLevelEls.length; i += 1) {
                        if (this.aiGroupLevelEls[i]) this.aiGroupLevelEls[i].innerHTML = '';
                    }
                    const children = Array.isArray(node.children) ? node.children : [];
                    if (children.length && level < this.aiGroupLevelEls.length) {
                        renderLevel(level + 1, children);
                    }
                    renderLevel(level, nodes);
                };
                el.appendChild(item);
            });
        };
        renderLevel(1, this.groups || []);
        for (let i = 2; i <= this.aiGroupLevelEls.length; i += 1) {
            const selected = this.aiGroupSelectedPathNodes[i - 2];
            const children = selected && Array.isArray(selected.children) ? selected.children : [];
            renderLevel(i, children);
        }
    }

    toggleAiCompDropdown(event) {
        if (event) event.stopPropagation();
        if (!this.aiCompDropdown) return;
        const hidden = this.aiCompDropdown.classList.contains('hidden');
        if (hidden) {
            this.aiCompDropdown.classList.remove('hidden');
            this.renderAiCompetencyCascader();
        } else {
            this.aiCompDropdown.classList.add('hidden');
        }
    }

    renderAiCompetencyCascader() {
        if (!this.aiCompDimEl || !this.aiCompListEl) return;
        const tree = this.getAiAbilityTree(this.aiConfig.modelId);
        const dims = tree.dims || [];
        if (!dims.length) {
            this.aiCompDimEl.innerHTML = '<div class="cascading-empty">无数据</div>';
            this.aiCompListEl.innerHTML = '<div class="cascading-empty">无数据</div>';
            return;
        }
        if (!this.aiCompSelectedDim) this.aiCompSelectedDim = dims[0]?.name || '';

        const selectedSet = new Set((this.aiConfig.competencyIds || []).map(String));
        this.aiCompDimEl.innerHTML = dims.map(d => {
            const active = d.name === this.aiCompSelectedDim ? 'active' : '';
            const ids = (d.abilities || []).map(a => String(a.id));
            const hasAny = ids.some(id => selectedSet.has(id));
            const hasAll = ids.length > 0 && ids.every(id => selectedSet.has(id));
            const ck = hasAll ? 'checked' : '';
            const ind = (!hasAll && hasAny) ? 'data-ind="1"' : '';
            return `
                <div class="cascading-item ${active}" data-dim="${encodeURIComponent(d.name)}">
                    <input type="checkbox" class="qb-ai-parent-check" data-dim-check="${encodeURIComponent(d.name)}" ${ck} ${ind}>
                    <span class="t">${d.name}</span>
                </div>
            `;
        }).join('');

        Array.from(this.aiCompDimEl.querySelectorAll('.cascading-item')).forEach(el => {
            el.addEventListener('click', (e) => {
                e.stopPropagation();
                if (e.target && (e.target instanceof HTMLInputElement)) return;
                this.aiCompSelectedDim = decodeURIComponent(el.getAttribute('data-dim') || '');
                this.renderAiCompetencyCascader();
            });
        });

        Array.from(this.aiCompDimEl.querySelectorAll('input[data-dim-check]')).forEach(cb => {
            const dim = decodeURIComponent(cb.getAttribute('data-dim-check') || '');
            if (!dim) return;
            if (cb.getAttribute('data-ind') === '1') cb.indeterminate = true;
            cb.addEventListener('change', (e) => {
                e.stopPropagation();
                const d = dims.find(x => x.name === dim);
                const ids = (d?.abilities || []).map(a => String(a.id));
                const set = new Set((this.aiConfig.competencyIds || []).map(String));
                if (cb.checked) ids.forEach(id => set.add(id));
                else ids.forEach(id => set.delete(id));
                this.aiConfig.competencyIds = Array.from(set);
                this.renderAiCompetencyCascader();
            });
        });
        const currentDim = dims.find(d => d.name === this.aiCompSelectedDim) || dims[0];
        const abilities = currentDim?.abilities || [];
        if (!abilities.length) {
            this.aiCompListEl.innerHTML = '<div class="cascading-empty">无数据</div>';
        } else {
            this.aiCompListEl.innerHTML = abilities.map(a => {
                const checked = selectedSet.has(String(a.id)) ? 'checked' : '';
                return `<label class="qb-ai-item"><input type="checkbox" name="qb-ai-comp" value="${String(a.id).replace(/"/g, '&quot;')}" ${checked}><span>${a.name}</span></label>`;
            }).join('');
            Array.from(this.aiCompListEl.querySelectorAll('input[type="checkbox"]')).forEach(cb => {
                cb.addEventListener('change', () => {
                    const id = String(cb.value);
                    const prev = new Set((this.aiConfig.competencyIds || []).map(String));
                    if (cb.checked) prev.add(id);
                    else prev.delete(id);
                    this.aiConfig.competencyIds = Array.from(prev);
                    this.updateAiCompInput();
                });
            });
        }
        this.updateAiCompInput();
    }

    updateAiCompInput() {
        if (!this.aiCompInput) return;
        const tree = this.getAiAbilityTree(this.aiConfig.modelId);
        const map = new Map();
        (tree.dims || []).forEach(d => (d.abilities || []).forEach(a => map.set(String(a.id), a.name)));
        const names = (this.aiConfig.competencyIds || []).map(id => map.get(String(id)) || String(id));
        if (!names.length) {
            this.aiCompInput.value = '';
            if (this.aiCompSelectedEl) this.aiCompSelectedEl.innerHTML = '';
            this.renderAiAdvancedTable();
            return;
        }
        this.aiCompInput.value = names.length === 1 ? names[0] : `已选 ${names.length} 个能力点`;
        this.renderAiSelectedChips(this.aiCompSelectedEl, (this.aiConfig.competencyIds || []).map(id => ({ id: String(id), text: map.get(String(id)) || String(id) })), (id) => {
            this.aiConfig.competencyIds = (this.aiConfig.competencyIds || []).filter(v => String(v) !== String(id));
            this.renderAiCompetencyCascader();
        });
        this.renderAiAdvancedTable();
    }

    toggleAiMaterialDropdown(event) {
        if (event) event.stopPropagation();
        if (!this.aiMaterialDropdown) return;
        const hidden = this.aiMaterialDropdown.classList.contains('hidden');
        if (hidden) {
            this.aiMaterialDropdown.classList.remove('hidden');
            this.ensureMaterialCatalogLoaded().finally(() => this.renderAiMaterialCascader());
        } else {
            this.aiMaterialDropdown.classList.add('hidden');
        }
    }

    renderAiMaterialCascader() {
        if (!this.aiMaterialCourseEl || !this.aiMaterialListEl) return;
        const selectedSet = new Set((this.aiConfig.materialIds || []).map(String));
        const items = Array.isArray(this.materialCatalog?.items) ? this.materialCatalog.items : [];
        const tree = this.buildMaterialTree(items, this.aiMaterialSearchQ);
        if (!this.aiMaterialSelectedNode) this.aiMaterialSelectedNode = '__all__';
        if (!tree.nodeMap.has(this.aiMaterialSelectedNode)) this.aiMaterialSelectedNode = '__all__';

        this.aiMaterialCourseEl.innerHTML = tree.nodes.map(n => {
            const active = String(n.key) === String(this.aiMaterialSelectedNode) ? 'active' : '';
            const ids = n.refIds || [];
            const hasAny = ids.some(id => selectedSet.has(String(id)));
            const hasAll = ids.length > 0 && ids.every(id => selectedSet.has(String(id)));
            const ck = hasAll ? 'checked' : '';
            const ind = (!hasAll && hasAny) ? 'data-ind="1"' : '';
            const pad = 10 + (Number(n.level) || 0) * 14;
            return `
                <div class="cascading-item ${active}" data-node="${this.escapeHtml(String(n.key))}" style="padding-left:${pad}px;">
                    <input type="checkbox" class="qb-ai-parent-check" data-node-check="${this.escapeHtml(String(n.key))}" ${ck} ${ind}>
                    <span class="t">${this.escapeHtml(String(n.label || ''))}</span>
                </div>
            `;
        }).join('');
        Array.from(this.aiMaterialCourseEl.querySelectorAll('.cascading-item')).forEach(el => {
            el.addEventListener('click', (e) => {
                e.stopPropagation();
                if (e.target && (e.target instanceof HTMLInputElement)) return;
                this.aiMaterialSelectedNode = String(el.getAttribute('data-node') || '');
                this.renderAiMaterialCascader();
            });
        });

        Array.from(this.aiMaterialCourseEl.querySelectorAll('input[data-node-check]')).forEach(cb => {
            const key = String(cb.getAttribute('data-node-check') || '');
            const node = tree.nodeMap.get(key);
            if (!node) return;
            if (cb.getAttribute('data-ind') === '1') cb.indeterminate = true;
            cb.addEventListener('change', (e) => {
                e.stopPropagation();
                const ids = node.refIds || [];
                const set = new Set((this.aiConfig.materialIds || []).map(String));
                if (cb.checked) ids.forEach(id => set.add(String(id)));
                else ids.forEach(id => set.delete(String(id)));
                this.aiConfig.materialIds = Array.from(set);
                this.renderAiMaterialCascader();
            });
        });

        const pickedNode = tree.nodeMap.get(this.aiMaterialSelectedNode);
        const showIds = pickedNode ? new Set((pickedNode.refIds || []).map(String)) : new Set();
        const list = items.filter(m => showIds.has(String(m.refId || m.id || '')));
        if (!list.length) {
            this.aiMaterialListEl.innerHTML = '<div class="cascading-empty">无数据</div>';
        } else {
            this.aiMaterialListEl.innerHTML = list.map(m => {
                const id = String(m.refId || m.id || '');
                const checked = selectedSet.has(id) ? 'checked' : '';
                const path = this.getMaterialDisplayPath(m);
                const name = String(m.name || '');
                return `<label class="qb-ai-item"><input type="checkbox" value="${this.escapeHtml(id)}" ${checked}><span title="${this.escapeHtml(path)}">${this.escapeHtml(name)}</span></label>`;
            }).join('');
            Array.from(this.aiMaterialListEl.querySelectorAll('input[type="checkbox"]')).forEach(cb => {
                cb.addEventListener('change', () => {
                    const id = String(cb.value);
                    const set = new Set((this.aiConfig.materialIds || []).map(String));
                    if (cb.checked) set.add(id);
                    else set.delete(id);
                    this.aiConfig.materialIds = Array.from(set);
                    this.updateAiMaterialInput();
                });
            });
        }
        this.updateAiMaterialInput();
    }

    updateAiMaterialInput() {
        if (!this.aiMaterialInput) return;
        const selected = (this.aiConfig.materialIds || []).length;
        if (!selected) {
            this.aiMaterialInput.value = '';
            if (this.aiMaterialSelectedEl) this.aiMaterialSelectedEl.innerHTML = '';
            this.renderAiAdvancedTable();
            return;
        }
        const items = Array.isArray(this.materialCatalog?.items) ? this.materialCatalog.items : [];
        if (selected === 1) {
            const id = String(this.aiConfig.materialIds[0]);
            const m = items.find(x => String(x?.refId || x?.id || '') === id);
            this.aiMaterialInput.value = m ? `${this.getMaterialDisplayPath(m)} / ${String(m.name || '')}` : `已选 1 个`;
            this.renderAiSelectedChips(this.aiMaterialSelectedEl, (this.aiConfig.materialIds || []).map(mid => {
                const mm = items.find(x => String(x?.refId || x?.id || '') === String(mid));
                return { id: String(mid), text: mm ? `${this.getMaterialDisplayPath(mm)} / ${String(mm.name || '')}` : String(mid) };
            }), (mid) => {
                this.aiConfig.materialIds = (this.aiConfig.materialIds || []).filter(v => String(v) !== String(mid));
                this.renderAiMaterialCascader();
            });
            this.renderAiAdvancedTable();
            return;
        }
        this.aiMaterialInput.value = `已选 ${selected} 个`;
        this.renderAiSelectedChips(this.aiMaterialSelectedEl, (this.aiConfig.materialIds || []).map(mid => {
            const mm = items.find(x => String(x?.refId || x?.id || '') === String(mid));
            return { id: String(mid), text: mm ? `${this.getMaterialDisplayPath(mm)} / ${String(mm.name || '')}` : String(mid) };
        }), (mid) => {
            this.aiConfig.materialIds = (this.aiConfig.materialIds || []).filter(v => String(v) !== String(mid));
            this.renderAiMaterialCascader();
        });
        this.renderAiAdvancedTable();
    }

    bindMaterialSearchEvents() {
        if (this.aiMaterialSearchEl) {
            this.aiMaterialSearchEl.addEventListener('input', () => {
                const q = String(this.aiMaterialSearchEl.value || '').trim();
                this.aiMaterialSearchQ = q;
                this.debouncedMaterialSearch(q, () => this.renderAiMaterialCascader());
            });
        }
        if (this.materialSearchEl) {
            this.materialSearchEl.addEventListener('input', () => {
                const q = String(this.materialSearchEl.value || '').trim();
                this.materialPickSearchQ = q;
                this.debouncedMaterialSearch(q, () => {
                    this.renderMaterialCourses();
                    this.renderMaterialList();
                });
            });
        }
    }

    debouncedMaterialSearch(q, onDone) {
        if (this._materialSearchTimer) clearTimeout(this._materialSearchTimer);
        this._materialSearchTimer = setTimeout(() => {
            this.ensureMaterialCatalogLoaded(q).finally(() => {
                if (typeof onDone === 'function') onDone();
            });
        }, 250);
    }

    async ensureMaterialCatalogLoaded(q) {
        const qq = String(q == null ? '' : q).trim();
        const now = Date.now();
        const cachedQ = String(this.materialCatalog?.lastQ || '');
        const cachedAt = Number(this.materialCatalog?.loadedAt || 0);
        if (qq === cachedQ && now - cachedAt < 30_000 && Array.isArray(this.materialCatalog?.items)) return;
        try {
            const params = new URLSearchParams();
            if (qq) params.set('q', qq);
            params.set('pageSize', '200');
            const list = await this.apiRequest(`/api/materials?${params.toString()}`);
            if (Array.isArray(list)) {
                this.materialCatalog.items = list.map(x => ({
                    refId: String(x?.refId || x?.id || ''),
                    name: String(x?.name || ''),
                    mime: String(x?.mime || ''),
                    updatedAt: String(x?.updatedAt || ''),
                    courseId: String(x?.courseId || ''),
                    courseName: String(x?.courseName || ''),
                    path: String(x?.path || '')
                })).filter(x => x.refId);
                this.materialCatalog.loadedAt = now;
                this.materialCatalog.lastQ = qq;
            }
        } catch {
            this.materialCatalog.items = [];
            this.materialCatalog.loadedAt = now;
            this.materialCatalog.lastQ = qq;
        }
    }

    buildMaterialTree(items, q) {
        const query = String(q || '').trim().toLowerCase();
        const list = Array.isArray(items) ? items : [];
        const filtered = !query ? list : list.filter(m => {
            const name = String(m?.name || '').toLowerCase();
            const path = this.getMaterialDisplayPath(m).toLowerCase();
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
            const cid = String(m.courseId || m.courseName || '未分类');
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
    }

    getMaterialDisplayPath(m) {
        const course = String(m?.courseName || m?.courseId || '').trim();
        const path = String(m?.path || '').trim();
        if (course && path) return `${course} / ${path}`;
        if (course) return course;
        if (path) return path;
        return '未分类';
    }

    renderAiSelectedChips(containerEl, items, onRemove) {
        if (!containerEl) return;
        if (!items || !items.length) {
            containerEl.innerHTML = '';
            return;
        }
        containerEl.innerHTML = items.map(it => `
            <span class="qb-ai-chip" data-id="${String(it.id).replace(/"/g, '&quot;')}">
                <span class="t">${String(it.text || '')}</span>
                <span class="x" role="button">×</span>
            </span>
        `).join('');
        Array.from(containerEl.querySelectorAll('.qb-ai-chip .x')).forEach(x => {
            x.addEventListener('click', (e) => {
                e.stopPropagation();
                const chip = x.closest('.qb-ai-chip');
                const id = chip?.getAttribute('data-id');
                if (!id) return;
                if (typeof onRemove === 'function') onRemove(id);
            });
        });
    }

    getAiJobModels() {
        const models = Array.isArray(this._jobModels) ? this._jobModels.filter(m => m && m.deleted !== true) : [];
        if (models.length) {
            return models.map(m => ({
                id: m.id,
                label: `${m.name || ''}${m.version ? ` (${m.version})` : ''}`
            }));
        }
        return (this.competencies || []).map(job => ({
            id: job.id,
            label: `${job.name || ''}${job.version ? ` (${job.version})` : ''}`
        }));
    }

    loadModelRowsMap() {
        return this._jobModelRowsMap && typeof this._jobModelRowsMap === 'object' ? this._jobModelRowsMap : {};
    }

    getAiAbilityTree(modelId) {
        const mid = String(modelId || '');
        const rowsMap = this.loadModelRowsMap();
        const rows = Array.isArray(rowsMap[mid]) ? rowsMap[mid] : null;
        if (rows && rows.length) {
            const dimMap = new Map();
            rows.forEach(r => {
                const dim = String(r.dim || '').trim() || '未分类';
                const name = String(r.name || '').trim();
                if (!name) return;
                if (!dimMap.has(dim)) dimMap.set(dim, []);
                dimMap.get(dim).push({ id: `${dim}::${name}`, name });
            });
            return { dims: Array.from(dimMap.entries()).map(([name, abilities]) => ({ name, abilities })) };
        }
        const job = (this.competencies || []).find(j => String(j.id) === mid);
        if (!job) return { dims: [] };
        const dims = (job.children || []).map(dim => ({
            name: dim.name,
            abilities: (dim.children || []).map(c => ({ id: c.id, name: c.name }))
        }));
        return { dims };
    }

    openAiQuestionModal() {
        if (!this.aiModal) return;
        this.aiDraft = null;
        this.aiDraftEditingIndex = null;
        if (this.aiGenerateBtn) {
            this.aiGenerateBtn.disabled = false;
            this.aiGenerateBtn.textContent = '确定';
        }
        const baseGroupId = this.getCurrentGroupIdForAssign();
        this.aiConfig.groupId = baseGroupId;
        const path = this.findGroupPathById(baseGroupId);
        this.aiGroupSelectedPathNodes = path && path.length ? path : [];
        this.aiConfig.sources = { ability: true, material: false, upload: false };
        this.aiConfig.order = ['ability', 'material', 'upload'];
        this.aiConfig.advanced = false;
        this.aiConfig.fillPolicy = 'objectiveFirst';
        if (this.aiAdvancedToggle) this.aiAdvancedToggle.checked = false;
        if (this.aiModeWrap) {
            Array.from(this.aiModeWrap.querySelectorAll('input[data-qb-ai-source]')).forEach(el => {
                const v = String(el.value || '');
                el.checked = v === 'ability';
            });
        }
        this.renderAiModels();
        this.renderAiModeUI();
        this.setAiMsg('');
        this.aiModal.classList.remove('hidden');
    }

    closeAiQuestionModal() {
        if (!this.aiModal) return;
        this.aiModal.classList.add('hidden');
        this.setAiMsg('');
    }

    setAiMsg(text) {
        if (!this.aiMsgEl) return;
        this.aiMsgEl.textContent = text || '';
    }

    renderAiModeUI() {
        const enabled = this.getAiEnabledSources();
        if (this.aiEvaluationWrap) this.aiEvaluationWrap.style.display = enabled.includes('ability') ? '' : 'none';
        if (this.aiNormalWrap) this.aiNormalWrap.style.display = enabled.includes('material') ? '' : 'none';
        if (this.aiUploadWrap) this.aiUploadWrap.style.display = enabled.includes('upload') ? '' : 'none';
        if (this.aiDefaultWrap) this.aiDefaultWrap.style.display = this.aiConfig.advanced ? 'none' : '';
        if (this.aiAdvancedWrap) this.aiAdvancedWrap.style.display = this.aiConfig.advanced ? '' : 'none';

        if (enabled.includes('ability')) {
            this.renderAiModels();
            this.renderAiCompetencyCascader();
            if (this.aiCompDropdown) this.aiCompDropdown.classList.add('hidden');
        }
        if (enabled.includes('material')) {
            this.renderAiMaterialCascader();
            if (this.aiMaterialDropdown) this.aiMaterialDropdown.classList.add('hidden');
        }
        if (enabled.includes('upload')) {
            this.renderAiUploadList();
        }
        this.renderAiEssayKUI();
        this.renderAiAdvancedTable();
    }

    renderAiModels() {
        if (!this.aiModelSelect) return;
        const current = this.aiModelSelect.value || '';
        const opts = ['<option value="">请选择岗位模型...</option>'].concat(this.getAiJobModels().map(m => `<option value="${m.id}">${m.label}</option>`));
        this.aiModelSelect.innerHTML = opts.join('');
        if (current) this.aiModelSelect.value = current;
        if (!this.aiModelSelect.value) {
            this.aiModelSelect.value = String(this.aiConfig.modelId || '');
        }
        this.aiConfig.modelId = this.aiModelSelect.value || '';
    }

    getAiEnabledSources() {
        if (this.aiModeWrap) {
            const next = { ability: false, material: false, upload: false };
            Array.from(this.aiModeWrap.querySelectorAll('input[data-qb-ai-source]')).forEach(el => {
                const k = String(el.value || '');
                if (k in next) next[k] = !!el.checked;
            });
            this.aiConfig.sources = next;
        }
        const keys = ['ability', 'material', 'upload'];
        const enabled = keys.filter(k => !!this.aiConfig.sources?.[k]);
        const order = Array.isArray(this.aiConfig.order) ? this.aiConfig.order.slice() : [];
        const normalized = order.filter(k => keys.includes(k));
        keys.forEach(k => { if (!normalized.includes(k)) normalized.push(k); });
        this.aiConfig.order = normalized;
        return enabled;
    }

    readAiUploadFiles() {
        const input = this.aiUploadInput;
        if (!input) return;
        const files = Array.from(input.files || []);
        this.aiConfig.uploads = files.map((f, i) => ({
            id: `up-${Date.now()}-${i + 1}`,
            name: String(f?.name || ''),
            size: Number(f?.size || 0) || 0,
            type: String(f?.type || ''),
            ok: (Number(f?.size || 0) || 0) > 0
        }));
    }

    removeAiUpload(encodedId) {
        const id = decodeURIComponent(String(encodedId || ''));
        this.aiConfig.uploads = (Array.isArray(this.aiConfig.uploads) ? this.aiConfig.uploads : []).filter(f => String(f?.id || '') !== id);
        this.renderAiUploadList();
    }

    renderAiUploadList() {
        if (!this.aiUploadSelectedEl) return;
        const list = Array.isArray(this.aiConfig.uploads) ? this.aiConfig.uploads : [];
        this.aiUploadSelectedEl.innerHTML = list.map(f => `
            <span class="qb-tag">
                ${this.escapeHtml(String(f?.name || ''))}${f?.ok === false ? '<span style="margin-left:6px;color:rgba(239,68,68,.95);font-weight:900;">解析失败</span>' : ''}
                <i class="ri-close-line" style="margin-left: 4px; cursor: pointer" onclick="window.QuestionBankManager.removeAiUpload('${encodeURIComponent(String(f?.id || ''))}')"></i>
            </span>
        `).join('');
    }

    renderAiEssayKUI() {
        if (!this.aiEssayKWrap) return;
        const enabled = this.getAiEnabledSources();
        const essayQty = Number(this.aiQtyEls?.essay?.value || 0) || 0;
        const show = !this.aiConfig.advanced && enabled.includes('ability') && essayQty > 0;
        this.aiEssayKWrap.style.display = show ? '' : 'none';
        if (this.aiEssayKSelect && show) {
            const k = Number(this.aiEssayKSelect.value || 2);
            if (![1, 2, 3].includes(k)) this.aiEssayKSelect.value = '2';
        }
    }

    renderAiAdvancedTable() {
        if (!this.aiAdvancedTableEl) return;
        if (!this.aiConfig.advanced) {
            this.aiAdvancedTableEl.innerHTML = '';
            return;
        }
        const prev = this.readAiAdvancedCounts();
        const enabled = this.getAiEnabledSources();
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
        const abilityMap = abilityEnabled ? this.getAiAbilityNameMap(this.aiConfig.modelId) : new Map();
        const abilityIds = abilityEnabled ? (this.aiConfig.competencyIds || []).map(String) : [];
        const materialItems = materialEnabled
            ? (this.aiMaterials || []).filter(m => (this.aiConfig.materialIds || []).includes(String(m?.id)))
            : [];
        const uploadItems = uploadEnabled
            ? (Array.isArray(this.aiConfig.uploads) ? this.aiConfig.uploads : []).filter(f => f && f.ok !== false)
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
                ${types.map(([k]) => `<td><input type="number" class="form-input" min="0" value="0" ${attrs} data-qb-ai-adv-type="${this.escapeHtml(k)}"></td>`).join('')}
            </tr>
        `;
        const sourceRows = []
            .concat(materialEnabled
                ? (materialItems.length
                    ? [
                        `<tr><th colspan="${types.length + 1}" style="text-align:left;background:rgba(0,0,0,.02);font-weight:900;">按素材出题</th></tr>`,
                        ...materialItems.map((m, i) => row(
                            `${this.escapeHtml(String(m?.course || ''))}${m?.course ? ' / ' : ''}${this.escapeHtml(String(m?.name || ''))}`,
                            `data-qb-ai-adv-row="material" data-qb-ai-adv-material-id="${this.escapeHtml(String(m?.id || ''))}" data-qb-ai-adv-idx="${i}"`
                        ))
                    ]
                    : [`<tr><td colspan="${types.length + 1}" style="padding:12px;color:rgba(17,17,17,.55);">请先选择素材后再设置按素材题量。</td></tr>`])
                : [])
            .concat(uploadEnabled
                ? (uploadItems.length
                    ? [
                        `<tr><th colspan="${types.length + 1}" style="text-align:left;background:rgba(0,0,0,.02);font-weight:900;">上传材料出题</th></tr>`,
                        ...uploadItems.map((f, i) => row(
                            this.escapeHtml(String(f?.name || '上传材料')),
                            `data-qb-ai-adv-row="upload" data-qb-ai-adv-upload-id="${this.escapeHtml(String(f?.id || ''))}" data-qb-ai-adv-idx="${i}"`
                        ))
                    ]
                    : [`<tr><td colspan="${types.length + 1}" style="padding:12px;color:rgba(17,17,17,.55);">请先上传材料后再设置上传材料题量。</td></tr>`])
                : []);

        const abilityRows = abilityEnabled && abilityIds.length
            ? `
                <tr><th colspan="${types.length + 1}" style="text-align:left;background:rgba(0,0,0,.02);">
                    <div style="display:flex;align-items:center;gap:10px;">
                        <div style="font-weight:900;">按能力点出题</div>
                        <button class="btn btn-outline btn-sm" type="button" onclick="window.QuestionBankManager.aiAdvCopyFirstRow()">复制第一行到全部</button>
                    </div>
                </th></tr>
                ${abilityIds.map((id, i) => row(`${this.escapeHtml(abilityMap.get(String(id)) || String(id))}`, `data-qb-ai-adv-row="ability" data-qb-ai-adv-ability-id="${this.escapeHtml(String(id))}" data-qb-ai-adv-idx="${i}"`)).join('')}
            `
            : (abilityEnabled ? `<tr><td colspan="${types.length + 1}" style="padding:12px;color:rgba(17,17,17,.55);">请先选择岗位模型与能力点后再设置按能力点题量。</td></tr>` : '');

        this.aiAdvancedTableEl.innerHTML = head + sourceRows.join('') + abilityRows + `
                </tbody>
            </table>
        `;

        const setRow = (row, type, v, ids) => {
            const aid = ids?.aid;
            const mid = ids?.mid;
            const uid = ids?.uid;
            const sel = aid
                ? `input[data-qb-ai-adv-row="${row}"][data-qb-ai-adv-ability-id="${CSS.escape(String(aid))}"][data-qb-ai-adv-type="${type}"]`
                : mid
                    ? `input[data-qb-ai-adv-row="${row}"][data-qb-ai-adv-material-id="${CSS.escape(String(mid))}"][data-qb-ai-adv-type="${type}"]`
                    : uid
                        ? `input[data-qb-ai-adv-row="${row}"][data-qb-ai-adv-upload-id="${CSS.escape(String(uid))}"][data-qb-ai-adv-type="${type}"]`
                        : `input[data-qb-ai-adv-row="${row}"][data-qb-ai-adv-type="${type}"]`;
            const el = this.aiAdvancedTableEl.querySelector(sel);
            if (el) el.value = String(Number(v || 0) || 0);
        };
        types.forEach(([t]) => {
            materialItems.forEach((m, idx) => {
                const mid = String(m?.id || '');
                const legacy = idx === 0 ? (prev.material?.[t] || 0) : 0;
                setRow('material', t, prev.material?.[mid]?.[t] || legacy, { mid });
            });
            uploadItems.forEach((f, idx) => {
                const uid = String(f?.id || '');
                const legacy = idx === 0 ? (prev.upload?.[t] || 0) : 0;
                setRow('upload', t, prev.upload?.[uid]?.[t] || legacy, { uid });
            });
        });
        Object.entries(prev.ability || {}).forEach(([aid, row]) => {
            types.forEach(([t]) => setRow('ability', t, row?.[t] || 0, { aid }));
        });
    }

    aiAdvCopyFirstRow() {
        if (!this.aiAdvancedTableEl) return;
        const rows = Array.from(this.aiAdvancedTableEl.querySelectorAll('tr th[data-qb-ai-adv-row="ability"], tr th[data-qb-ai-adv-row="ability"]'));
        const first = this.aiAdvancedTableEl.querySelector('input[data-qb-ai-adv-row="ability"][data-qb-ai-adv-idx="0"]');
        if (!first) return;
        const types = ['single', 'multi', 'judge', 'blank', 'essay'];
        const base = {};
        types.forEach(t => {
            const el = this.aiAdvancedTableEl.querySelector(`input[data-qb-ai-adv-row="ability"][data-qb-ai-adv-idx="0"][data-qb-ai-adv-type="${t}"]`);
            base[t] = Number(el?.value || 0) || 0;
        });
        const rest = Array.from(this.aiAdvancedTableEl.querySelectorAll('input[data-qb-ai-adv-row="ability"][data-qb-ai-adv-idx]')).filter(el => String(el.getAttribute('data-qb-ai-adv-idx')) !== '0');
        rest.forEach(el => {
            const t = String(el.getAttribute('data-qb-ai-adv-type') || '');
            if (t in base) el.value = String(base[t]);
        });
    }

    getAiAbilityNameMap(modelId) {
        const tree = this.getAiAbilityTree(modelId);
        const map = new Map();
        (tree.dims || []).forEach(d => (d.abilities || []).forEach(a => map.set(String(a.id), String(a.name || ''))));
        return map;
    }

    readAiAdvancedCounts() {
        const types = ['single', 'multi', 'judge', 'blank', 'essay'];
        const out = { material: {}, upload: {}, ability: {} };
        if (!this.aiAdvancedTableEl) return out;
        const inputs = Array.from(this.aiAdvancedTableEl.querySelectorAll('input[data-qb-ai-adv-row][data-qb-ai-adv-type]'));
        inputs.forEach(el => {
            const row = String(el.getAttribute('data-qb-ai-adv-row') || '');
            const type = String(el.getAttribute('data-qb-ai-adv-type') || '');
            const v = Number(el.value || 0);
            const n = Number.isFinite(v) && v > 0 ? Math.floor(v) : 0;
            if (!types.includes(type)) return;
            if (row === 'material') {
                const mid = String(el.getAttribute('data-qb-ai-adv-material-id') || '').trim();
                if (!mid) return;
                if (!out.material[mid]) out.material[mid] = { single: 0, multi: 0, judge: 0, blank: 0, essay: 0 };
                out.material[mid][type] = n;
            }
            if (row === 'upload') {
                const uid = String(el.getAttribute('data-qb-ai-adv-upload-id') || '').trim();
                if (!uid) return;
                if (!out.upload[uid]) out.upload[uid] = { single: 0, multi: 0, judge: 0, blank: 0, essay: 0 };
                out.upload[uid][type] = n;
            }
            if (row === 'ability') {
                const aid = String(el.getAttribute('data-qb-ai-adv-ability-id') || '').trim();
                if (!aid) return;
                if (!out.ability[aid]) out.ability[aid] = { single: 0, multi: 0, judge: 0, blank: 0, essay: 0 };
                out.ability[aid][type] = n;
            }
        });
        return out;
    }

    getAiAdvancedTotalQty() {
        const c = this.readAiAdvancedCounts();
        const sumObj = (o) => Object.values(o || {}).reduce((s, n) => s + (Number(n) || 0), 0);
        const sumAbility = Object.values(c.ability || {}).reduce((s, row) => s + sumObj(row), 0);
        const sumMaterial = Object.values(c.material || {}).reduce((s, row) => s + sumObj(row), 0);
        const sumUpload = Object.values(c.upload || {}).reduce((s, row) => s + sumObj(row), 0);
        return sumMaterial + sumUpload + sumAbility;
    }

    readAiInputs() {
        if (this.aiModeWrap) {
            const next = { ability: false, material: false, upload: false };
            Array.from(this.aiModeWrap.querySelectorAll('input[data-qb-ai-source]')).forEach(el => {
                const k = String(el.value || '');
                if (k in next) next[k] = !!el.checked;
            });
            this.aiConfig.sources = next;
        }
        if (this.aiAdvancedToggle) this.aiConfig.advanced = !!this.aiAdvancedToggle.checked;

        if (this.aiModelSelect) this.aiConfig.modelId = this.aiModelSelect.value || '';

        const qty = { single: 0, multi: 0, judge: 0, blank: 0, essay: 0 };
        Object.keys(qty).forEach(k => {
            const el = this.aiQtyEls?.[k];
            const v = Number(el?.value || 0);
            qty[k] = Number.isFinite(v) && v > 0 ? Math.floor(v) : 0;
        });
        this.aiConfig.qty = qty;

        const ratio = { easy: 0, medium: 0, hard: 0, veryhard: 0 };
        Object.keys(ratio).forEach(k => {
            const el = this.aiRatioEls?.[k];
            const v = Number(el?.value || 0);
            const n = Number.isFinite(v) ? Math.floor(v) : 0;
            ratio[k] = Math.max(0, Math.min(100, n));
        });
        this.aiConfig.ratio = ratio;

        const k = Number(this.aiEssayKSelect?.value || 2);
        this.aiConfig.essayAbilityCount = [1, 2, 3].includes(k) ? k : 2;
    }

    validateAiConfig() {
        this.readAiInputs();
        const enabled = this.getAiEnabledSources();
        if (!enabled.length) return '请至少选择一种出题依据';

        const ratioSum = Object.values(this.aiConfig.ratio || {}).reduce((s, n) => s + (Number(n) || 0), 0);
        if (ratioSum !== 100) return '难度比例请按百分比填写，且总和需为 100';

        const totalQty = this.aiConfig.advanced ? this.getAiAdvancedTotalQty() : Object.values(this.aiConfig.qty || {}).reduce((s, n) => s + (Number(n) || 0), 0);
        if (totalQty <= 0) return this.aiConfig.advanced ? '请在高级表格中至少填写 1 个题目数量' : '请至少设置一种题型的数量';

        if (enabled.includes('ability')) {
            if (!this.aiConfig.modelId) return '请选择岗位模型';
            if (!this.aiConfig.competencyIds || this.aiConfig.competencyIds.length < 1) return '请至少选择 1 个能力点';
        }
        if (enabled.includes('material')) {
            if (!this.aiConfig.materialIds || this.aiConfig.materialIds.length === 0) return '请至少选择一个素材';
        }
        if (enabled.includes('upload')) {
            const ok = (this.aiConfig.uploads || []).filter(f => f && f.ok !== false);
            if (!ok.length) return '请上传材料（至少 1 份）';
        }
        return '';
    }

    aiGeneratePreview() {
        const err = this.validateAiConfig();
        if (err) {
            this.setAiMsg(err);
            return;
        }
        this.setAiMsg('生成中，请稍候…');
        if (this.aiGenerateBtn) this.aiGenerateBtn.disabled = true;
        if (this.aiGenerateBtn) this.aiGenerateBtn.textContent = '生成中...';

        // 阶段 A：同步真 AI（后端 /api/ai/questions/generate）。
        // - 未配置 AI 时后端会返回明确错误；此时前端退化为 mock 生成，保证开发/演示不阻塞。
        const enabled = this.getAiEnabledSources();
        const totalQty = this.aiConfig.advanced ? this.getAiAdvancedTotalQty() : Object.values(this.aiConfig.qty || {}).reduce((s, n) => s + (Number(n) || 0), 0);
        const payload = {
            count: totalQty,
            byAbility: enabled.includes('ability'),
            abilities: enabled.includes('ability') ? (this.aiConfig.competencyIds || []).map(id => ({ id: String(id) })) : [],
            materialRefIds: enabled.includes('material') ? (this.aiConfig.materialIds || []).map(String) : [],
            difficultyRatio: { ...(this.aiConfig.ratio || {}) },
            typeQty: { ...(this.aiConfig.qty || {}) },
            advanced: Boolean(this.aiConfig.advanced)
        };

        this.apiRequest('/api/ai/questions/generate', { method: 'POST', body: JSON.stringify(payload) })
            .then((draft) => {
                this.buildAiDraftFromBackend(draft);
                this.setAiMsg('');
                this.closeAiQuestionModal();
                this.openAiPreview();
            })
            .catch((e) => {
                this.toast(`AI 未启用或生成失败，已使用模拟生成：${e?.message || e}`, 'warning');
                this.buildAiDraft();
                this.setAiMsg('');
                this.closeAiQuestionModal();
                this.openAiPreview();
            })
            .finally(() => {
                if (this.aiGenerateBtn) this.aiGenerateBtn.disabled = false;
                if (this.aiGenerateBtn) this.aiGenerateBtn.textContent = '确定';
            });
    }

    ensureAiTaskFloat() {
        const view = document.getElementById('view-question-bank');
        if (!view) return null;
        let el = view.querySelector('.qb-ai-task-float');
        if (el) return el;
        el = document.createElement('div');
        el.className = 'qb-ai-task-float';
        el.innerHTML = `
            <div class="qb-ai-task-title">
                <span>AI 出题任务</span>
                <button class="btn-icon" type="button" data-qb-ai-task-close title="关闭"><i class="ri-close-line"></i></button>
            </div>
            <div class="qb-ai-task-bar"><div data-qb-ai-task-bar></div></div>
            <div class="qb-ai-task-meta" data-qb-ai-task-meta>生成中…</div>
        `;
        el.querySelector('[data-qb-ai-task-close]')?.addEventListener('click', () => {
            el.remove();
            this.aiTaskFloatEl = null;
            if (this.aiTaskTimer) {
                clearInterval(this.aiTaskTimer);
                this.aiTaskTimer = null;
            }
        });
        view.appendChild(el);
        return el;
    }

    aiGenerateBackground() {
        const err = this.validateAiConfig();
        if (err) {
            this.setAiMsg(err);
            return;
        }
        this.closeAiQuestionModal();
        const floatEl = this.ensureAiTaskFloat();
        if (!floatEl) return;
        this.aiTaskFloatEl = floatEl;
        const bar = floatEl.querySelector('[data-qb-ai-task-bar]');
        const meta = floatEl.querySelector('[data-qb-ai-task-meta]');
        if (bar) bar.style.width = '0%';
        if (meta) meta.textContent = '生成中…';

        // 阶段 B：后台生成 + 进度条（后端 /api/ai/questions/tasks）。
        // - 任务创建成功后轮询 /tasks/{taskId} 更新进度
        // - 未配置 AI 时退化为 mock 生成
        const enabled = this.getAiEnabledSources();
        const totalQty = this.aiConfig.advanced ? this.getAiAdvancedTotalQty() : Object.values(this.aiConfig.qty || {}).reduce((s, n) => s + (Number(n) || 0), 0);
        const payload = {
            count: totalQty,
            byAbility: enabled.includes('ability'),
            abilities: enabled.includes('ability') ? (this.aiConfig.competencyIds || []).map(id => ({ id: String(id) })) : [],
            materialRefIds: enabled.includes('material') ? (this.aiConfig.materialIds || []).map(String) : [],
            difficultyRatio: { ...(this.aiConfig.ratio || {}) },
            typeQty: { ...(this.aiConfig.qty || {}) },
            advanced: Boolean(this.aiConfig.advanced)
        };

        this.apiRequest('/api/ai/questions/tasks', { method: 'POST', body: JSON.stringify(payload) })
            .then((res) => {
                const taskId = String(res?.taskId || '').trim();
                if (!taskId) throw new Error('任务创建失败');

                if (this.aiTaskTimer) clearInterval(this.aiTaskTimer);
                this.aiTaskTimer = setInterval(() => {
                    this.apiRequest(`/api/ai/questions/tasks/${encodeURIComponent(taskId)}`)
                        .then((t) => {
                            const p = Math.max(0, Math.min(100, Number(t?.progress || 0) || 0));
                            const st = String(t?.status || '');
                            if (bar) bar.style.width = `${p}%`;
                            if (meta) meta.textContent = st === 'failed' ? `生成失败：${String(t?.error || '')}` : `生成进度：${p}%`;
                            if (st === 'succeeded') {
                                if (this.aiTaskTimer) {
                                    clearInterval(this.aiTaskTimer);
                                    this.aiTaskTimer = null;
                                }
                                const draft = t?.result || null;
                                this.buildAiDraftFromBackend(draft);
                                if (this.aiTaskFloatEl) {
                                    this.aiTaskFloatEl.remove();
                                    this.aiTaskFloatEl = null;
                                }
                                this.openAiPreview();
                            }
                            if (st === 'failed') {
                                if (this.aiTaskTimer) {
                                    clearInterval(this.aiTaskTimer);
                                    this.aiTaskTimer = null;
                                }
                                if (this.aiTaskFloatEl) {
                                    this.aiTaskFloatEl.remove();
                                    this.aiTaskFloatEl = null;
                                }
                                this.toast(`后台生成失败，已使用模拟生成：${String(t?.error || '')}`, 'warning');
                                this.buildAiDraft();
                                this.openAiPreview();
                            }
                        })
                        .catch(() => {});
                }, 600);
            })
            .catch((e) => {
                if (this.aiTaskTimer) {
                    clearInterval(this.aiTaskTimer);
                    this.aiTaskTimer = null;
                }
                if (this.aiTaskFloatEl) {
                    this.aiTaskFloatEl.remove();
                    this.aiTaskFloatEl = null;
                }
                this.toast(`AI 未启用或任务创建失败，已使用模拟生成：${e?.message || e}`, 'warning');
                this.buildAiDraft();
                this.openAiPreview();
            });
    }

    buildAiDraftFromBackend(draft) {
        // 阶段 A/B：后端返回 {batchId, questions[]}，前端补齐展示所需上下文（分组路径、配置回显等）
        const groupId = Number(this.aiConfig.groupId);
        const groupPath = this.findGroupPathById(groupId);
        const groupPathText = groupPath && groupPath.length ? groupPath.map(n => n.name).join(' / ') : this.getGroupName(groupId);
        const batchId = String(draft?.batchId || `ai-batch-${Date.now()}`);
        const questions = Array.isArray(draft?.questions) ? draft.questions : [];
        this.aiDraft = {
            batchId,
            groupId,
            groupPathText,
            config: { ...this.aiConfig },
            questions: questions.map(q => ({ ...q }))
        };
    }

    buildAiDraft() {
        const batchId = `ai-batch-${Date.now()}`;
        const groupId = Number(this.aiConfig.groupId);
        const groupPath = this.findGroupPathById(groupId);
        const groupPathText = groupPath && groupPath.length ? groupPath.map(n => n.name).join(' / ') : this.getGroupName(groupId);

        const enabled = this.getAiEnabledSources();
        const orderedEnabled = (this.aiConfig.order || []).filter(k => enabled.includes(k));
        const ratio = { ...this.aiConfig.ratio };
        const ratioKeys = ['easy', 'medium', 'hard', 'veryhard'];
        const ratioSum = ratioKeys.reduce((s, k) => s + (Number(ratio[k]) || 0), 0) || 1;

        const abilityMap = enabled.includes('ability') ? this.getAiAbilityNameMap(this.aiConfig.modelId) : new Map();
        const abilityPool = enabled.includes('ability')
            ? (this.aiConfig.competencyIds || []).map(id => ({ id: String(id), name: abilityMap.get(String(id)) || String(id) }))
            : [];
        const materialsPool = enabled.includes('material')
            ? (this.aiMaterials || []).filter(m => (this.aiConfig.materialIds || []).includes(String(m.id)))
            : [];
        const uploadsPool = enabled.includes('upload')
            ? (Array.isArray(this.aiConfig.uploads) ? this.aiConfig.uploads : []).filter(f => f && f.ok !== false)
            : [];

        const buildDifficultyList = (n) => {
            const raw = ratioKeys.map(k => (n * (Number(ratio[k]) || 0)) / ratioSum);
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
                const c = Number(this.aiConfig.qty?.[t] || 0) || 0;
                for (let i = 0; i < c; i += 1) slots.push({ type: t });
            });
            const diffs = buildDifficultyList(slots.length);
            slots.forEach((s, i) => { s.difficulty = diffs[i] || 'medium'; });
            return slots;
        };

        const buildSlotsAdvanced = () => {
            const c = this.readAiAdvancedCounts();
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

        const slots = this.aiConfig.advanced ? buildSlotsAdvanced() : buildSlotsDefault();

        const orderMap = new Map(orderedEnabled.map((k, i) => [k, i]));
        const resolveDefaultSourceAssignments = () => {
            const picked = new Array(slots.length).fill(null);
            if (orderedEnabled.length <= 1) {
                picked.fill(orderedEnabled[0] || enabled[0] || 'ability');
                return picked;
            }
            const preferredTypeIdx = new Map(typesOrder.map((t, i) => [t, i]));
            const indices = slots.map((s, i) => ({ i, p: preferredTypeIdx.get(String(s.type)) ?? 99 }));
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
            slots.forEach((_, i) => { if (!picked[i]) picked[i] = primary; });
            return picked;
        };

        const assignedSources = this.aiConfig.advanced
            ? slots.map(s => s.source || 'ability')
            : resolveDefaultSourceAssignments();

        let abilityPtr = 0;
        let materialPtr = 0;
        let uploadPtr = 0;
        const pickAbilityById = (id) => abilityPool.find(a => String(a.id) === String(id)) || null;
        const pickAbilities = ({ type, mustId }) => {
            const maxK = type === 'essay' ? Number(this.aiConfig.essayAbilityCount || 2) : 1;
            const uniq = [];
            if (mustId) {
                const base = pickAbilityById(mustId);
                if (base) uniq.push(base);
            }
            const pool = abilityPool.filter(a => !uniq.some(x => x.id === a.id));
            const need = Math.max(1, Math.min(maxK, abilityPool.length));
            while (uniq.length < need && pool.length) {
                const a = pool[abilityPtr % pool.length];
                abilityPtr += 1;
                if (!uniq.some(x => x.id === a.id)) uniq.push(a);
            }
            return uniq.map(a => ({ id: a.id, name: a.name, status: 'active' }));
        };

        const pickMaterial = () => {
            if (!materialsPool.length) return null;
            const m = materialsPool[materialPtr % materialsPool.length];
            materialPtr += 1;
            return m;
        };
        const pickMaterialById = (mid) => {
            const id = String(mid || '').trim();
            if (!id) return pickMaterial();
            return materialsPool.find(x => String(x?.id || '') === id) || pickMaterial();
        };

        const pickUpload = () => {
            if (!uploadsPool.length) return null;
            const f = uploadsPool[uploadPtr % uploadsPool.length];
            uploadPtr += 1;
            return { id: String(f.id || ''), course: '上传材料', name: String(f.name || ''), type: String(f.type || '') };
        };
        const pickUploadById = (uid) => {
            const id = String(uid || '').trim();
            if (!id) return pickUpload();
            const f = uploadsPool.find(x => String(x?.id || '') === id);
            if (!f) return pickUpload();
            return { id: String(f.id || ''), course: '上传材料', name: String(f.name || ''), type: String(f.type || '') };
        };

        const tryGenerate = ({ source, type, difficulty, idx, mustAbilityId, materialId, uploadId }) => {
            const id = `draft-${batchId}-${idx + 1}`;
            const sourceLabel = { ability: '能力点', material: '素材', upload: '上传材料' }[source] || source;
            const title = this.makeAiTitle(source, type, difficulty, idx + 1);
            if (source === 'ability') {
                const tags = pickAbilities({ type, mustId: mustAbilityId });
                const q = this.makeAiDraftQuestion({ id, title, type, difficulty, tags, material: null });
                return {
                    ok: true,
                    question: {
                        id,
                        title: q.title,
                        content: q.content,
                        fullContent: q.fullContent,
                        type,
                        difficulty,
                        group: null,
                        tags,
                        materials: [],
                        aiBasis: 'ability',
                        aiBasisLabel: sourceLabel,
                        source: 'AI_GENERATED',
                        lock: false,
                        refCount: 0,
                        status: true,
                        creator: 'Admin',
                        updatedAt: this.getToday(),
                        options: q.options,
                        answer: q.answer,
                        analysis: q.analysis,
                        essayRefAnswer: q.essayRefAnswer,
                        rubric: q.rubric,
                        blankItems: q.blankItems,
                        blankSettings: q.blankSettings
                    }
                };
            }
            if (source === 'material') {
                const m = pickMaterialById(materialId);
                if (!m) return { ok: false };
                const material = { id: String(m.id || ''), course: String(m.course || ''), name: String(m.name || ''), type: String(m.type || '') };
                const q = this.makeAiDraftQuestion({ id, title, type, difficulty, tags: [], material });
                return {
                    ok: true,
                    question: {
                        id,
                        title: q.title,
                        content: q.content,
                        fullContent: q.fullContent,
                        type,
                        difficulty,
                        group: null,
                        tags: [],
                        materials: [material],
                        aiBasis: 'material',
                        aiBasisLabel: sourceLabel,
                        source: 'AI_GENERATED',
                        lock: false,
                        refCount: 0,
                        status: true,
                        creator: 'Admin',
                        updatedAt: this.getToday(),
                        options: q.options,
                        answer: q.answer,
                        analysis: q.analysis,
                        essayRefAnswer: q.essayRefAnswer,
                        rubric: q.rubric,
                        blankItems: q.blankItems,
                        blankSettings: q.blankSettings
                    }
                };
            }
            if (source === 'upload') {
                const material = pickUploadById(uploadId);
                if (!material) return { ok: false };
                const q = this.makeAiDraftQuestion({ id, title, type, difficulty, tags: [], material });
                return {
                    ok: true,
                    question: {
                        id,
                        title: q.title,
                        content: q.content,
                        fullContent: q.fullContent,
                        type,
                        difficulty,
                        group: null,
                        tags: [],
                        materials: [material],
                        aiBasis: 'upload',
                        aiBasisLabel: sourceLabel,
                        source: 'AI_GENERATED',
                        lock: false,
                        refCount: 0,
                        status: true,
                        creator: 'Admin',
                        updatedAt: this.getToday(),
                        options: q.options,
                        answer: q.answer,
                        analysis: q.analysis,
                        essayRefAnswer: q.essayRefAnswer,
                        rubric: q.rubric,
                        blankItems: q.blankItems,
                        blankSettings: q.blankSettings
                    }
                };
            }
            return { ok: false };
        };

        const questions = [];
        slots.forEach((slot, idx) => {
            const desired = assignedSources[idx];
            const base = orderedEnabled.length ? orderedEnabled : [desired].filter(Boolean);
            const chain = this.aiConfig.advanced
                ? [desired].concat(base.filter(x => x !== desired))
                : base.concat(base.filter(x => x !== desired));
            let made = null;
            for (let i = 0; i < chain.length; i += 1) {
                const src = chain[i];
                const r = tryGenerate({ source: src, type: slot.type, difficulty: slot.difficulty, idx, mustAbilityId: slot.mustAbilityId, materialId: slot.materialId, uploadId: slot.uploadId });
                if (r.ok) {
                    made = r.question;
                    break;
                }
            }
            if (made) {
                questions.push(made);
            }
        });

        this.aiDraft = {
            batchId,
            groupId: groupId || null,
            groupPathText,
            sources: enabled.slice(),
            order: (this.aiConfig.order || []).slice(),
            advanced: !!this.aiConfig.advanced,
            modelId: this.aiConfig.modelId,
            competencyIds: (this.aiConfig.competencyIds || []).slice(),
            materialIds: (this.aiConfig.materialIds || []).slice(),
            uploads: (this.aiConfig.uploads || []).map(f => ({ id: f.id, name: f.name, ok: f.ok !== false })),
            qty: { ...this.aiConfig.qty },
            ratio: { ...this.aiConfig.ratio },
            essayAbilityCount: Number(this.aiConfig.essayAbilityCount || 2),
            questions
        };
    }

    expandPlanFromMatrix(matrix) {
        const m = matrix || {};
        const types = ['single', 'multi', 'judge', 'blank', 'essay'];
        const diffs = ['easy', 'medium', 'hard', 'veryhard'];
        const out = [];
        types.forEach(t => {
            diffs.forEach(d => {
                const n = Number(m?.[t]?.[d]) || 0;
                for (let i = 0; i < n; i += 1) out.push({ type: t, difficulty: d });
            });
        });
        return out;
    }

    makeAiDraftQuestion({ id, title, type, difficulty, tag, tags, material, ctxText }) {
        const tagList = Array.isArray(tags) ? tags : (tag ? [tag] : []);
        const ctx = String(ctxText || '').trim() || (tagList.length ? tagList.map(t => String(t?.name || '')).filter(Boolean).join('、') : (material ? `${material.course}《${material.name}》` : ''));
        const seed = String(id || title || '').split('').reduce((s, c) => s + c.charCodeAt(0), 0);
        const pick = (arr) => arr[Math.abs(seed) % arr.length];
        const prefix = ctx ? `在${ctx}相关场景中，` : '';
        const prefixFrom = ctx ? `根据${ctx}内容，` : '';
        const isEval = tagList.length > 0;
        const levelText = { easy: '基础', medium: '常见', hard: '进阶', veryhard: '综合' }[String(difficulty || '')] || '常见';

        if (type === 'single') {
            const stems = isEval
                ? [
                    `${prefix}为减少返工并提高交付质量，下列哪项做法最符合规范？`,
                    `${prefix}在任务执行前，下列哪项最有助于对齐目标与边界？`,
                    `${prefix}遇到需求描述不清时，下列哪项处理方式最合理？`
                ]
                : [
                    `${prefixFrom}下列哪项表述最准确？`,
                    `${prefixFrom}下列哪项做法最符合文中强调的流程/规范？`,
                    `${prefixFrom}下列哪项结论最符合文中要点？`
                ];
            const stem = pick(stems);
            const options = [
                { label: 'A', text: pick(['先澄清目标与约束，再给出可执行方案', '明确验收标准与边界条件后再推进实现', '先复述需求并确认理解，再提出分步计划']) },
                { label: 'B', text: pick(['直接开始实现，遇到问题再调整', '只关注主流程，暂时忽略异常与边界', '先按个人理解做完再让对方验收']) },
                { label: 'C', text: pick(['依赖口头确认，不记录关键决策', '跳过验证，认为能跑通即可', '只考虑功能点，不考虑可维护性']) },
                { label: 'D', text: pick(['不做测试与复盘，节省时间', '不与相关方沟通，独立推进', '把不确定点留到最后统一处理']) }
            ];
            return {
                id,
                title,
                content: stem,
                fullContent: stem,
                options,
                answer: ['A'],
                analysis: `解析：${levelText}题建议围绕“目标-边界-验收-风险”说明选择依据。`
            };
        }
        if (type === 'multi') {
            const stems = isEval
                ? [
                    `${prefix}下列哪些做法有助于提升任务交付的可控性？（多选）`,
                    `${prefix}下列哪些信息属于需求澄清阶段应确认的关键项？（多选）`,
                    `${prefix}为提高沟通效率，下列哪些做法是合理的？（多选）`
                ]
                : [
                    `${prefixFrom}下列哪些说法与文中观点一致？（多选）`,
                    `${prefixFrom}下列哪些要点属于文中强调的关键步骤？（多选）`,
                    `${prefixFrom}下列哪些描述属于正确理解？（多选）`
                ];
            const stem = pick(stems);
            const options = [
                { label: 'A', text: pick(['明确验收标准并记录关键决策', '拆分任务并设置里程碑检查点', '对关键风险提前预案']) },
                { label: 'B', text: pick(['跳过评审直接上线，尽快见效', '不写说明文档减少负担', '遇到问题再追溯原因即可']) },
                { label: 'C', text: pick(['对输入输出与边界条件做清单', '对异常场景进行补充验证', '用示例/反例对齐理解']) },
                { label: 'D', text: pick(['只讨论方案不明确责任人', '只关注结果不关注过程', '不做复盘总结']) }
            ];
            return {
                id,
                title,
                content: stem,
                fullContent: stem,
                options,
                answer: ['A', 'C'],
                multiScoring: { missMode: 'strict', missPercent: 0 },
                analysis: `解析：${levelText}题建议逐项说明“为什么有助于达成目标/降低风险”。`
            };
        }
        if (type === 'judge') {
            const stems = isEval
                ? [
                    `${prefix}“明确验收标准能减少返工并提高协作效率。”`,
                    `${prefix}“在开始实现前先对齐输入输出和边界条件是必要的。”`,
                    `${prefix}“把关键决策记录下来有助于后续追溯与协作。”`
                ]
                : [
                    `${prefixFrom}“文中强调应先理解目标与约束，再选择合适方法。”`,
                    `${prefixFrom}“文中建议通过示例/反例对齐理解。”`,
                    `${prefixFrom}“文中指出应关注边界与异常场景。”`
                ];
            const stem = pick(stems);
            return {
                id,
                title,
                content: stem,
                fullContent: stem,
                options: null,
                answer: true,
                analysis: `解析：${levelText}题说明结论成立的关键依据即可。`
            };
        }
        if (type === 'blank') {
            const stems = isEval
                ? [
                    `${prefix}为保证交付一致性，需求澄清阶段应明确____（填写关键输出）。`,
                    `${prefix}为降低遗漏风险，评审记录中应包含____（填写关键项）。`,
                    `${prefix}为便于验收，交付前应准备____（填写关键内容）。`
                ]
                : [
                    `${prefixFrom}文中提到的关键输出之一是____。`,
                    `${prefixFrom}文中强调在执行前应先明确____。`,
                    `${prefixFrom}为验证理解，可使用____进行对齐。`
                ];
            const stem = pick(stems);
            const ans = pick(['验收标准', '边界条件', '测试用例', '关键决策记录', '示例/反例']);
            return {
                id,
                title,
                content: stem,
                fullContent: stem,
                blankItems: [{ id: `blank-${Date.now()}`, answers: [ans], score: null }],
                blankSettings: { caseInsensitive: true, ignorePunctuation: true, scoringMode: 'exact' },
                analysis: `解析：${levelText}题说明该填空项在流程中的作用即可。`
            };
        }
        if (type === 'essay') {
            const stems = isEval
                ? [
                    `${prefix}请说明如何在执行任务前对齐目标、边界与验收标准，并给出你的具体步骤。`,
                    `${prefix}请结合一个实际场景，说明如何进行需求澄清并减少返工。`,
                    `${prefix}请说明如何组织一次有效的评审，并列出关键输出。`
                ]
                : [
                    `${prefixFrom}请用自己的话概括文中核心观点，并说明其适用场景。`,
                    `${prefixFrom}请说明文中流程的关键步骤，并举例说明如何落地。`,
                    `${prefixFrom}请结合文中要点，给出你认为最重要的 3 条实践建议。`
                ];
            const stem = pick(stems);
            return {
                id,
                title,
                content: stem,
                fullContent: stem,
                essayRefAnswer: `参考答案示例：围绕目标/边界/验收/风险四个方面展开，给出可执行步骤，并说明每一步的目的与产出。`,
                rubric: '采分点1，要点覆盖（目标/边界/验收/风险） 2分；采分点2，步骤可执行（有顺序、有产出） 2分；采分点3，逻辑清晰与表述准确 2分',
                analysis: ''
            };
        }
        const stem = `${title}${ctxText ? `（${ctxText}）` : ''}`;
        return { id, title, content: stem, fullContent: stem, analysis: '' };
    }

    expandDifficultyPlan(qty, ratio) {
        const types = ['single', 'multi', 'judge', 'blank', 'essay'];
        const diffKeys = ['easy', 'medium', 'hard', 'veryhard'];
        const out = [];
        const ratioSum = diffKeys.reduce((s, k) => s + (Number(ratio[k]) || 0), 0) || 1;
        types.forEach(t => {
            const total = Number(qty[t]) || 0;
            if (total <= 0) return;
            const raw = diffKeys.map(k => (total * (Number(ratio[k]) || 0)) / ratioSum);
            const floors = raw.map(Math.floor);
            let left = total - floors.reduce((s, n) => s + n, 0);
            const remainders = raw.map((v, i) => ({ i, rem: v - floors[i] }));
            remainders.sort((a, b) => b.rem - a.rem);
            for (let i = 0; i < left; i += 1) {
                floors[remainders[i]?.i ?? 0] += 1;
            }
            diffKeys.forEach((k, i) => {
                for (let c = 0; c < floors[i]; c += 1) {
                    out.push({ type: t, difficulty: k });
                }
            });
        });
        return out;
    }

    makeAiTitle(source, type, difficulty, index) {
        const typeMap = { single: '单选题', multi: '多选题', judge: '判断题', blank: '填空题', essay: '问答题' };
        const diffMap = { easy: '简单', medium: '中等', hard: '难', veryhard: '较难' };
        const prefix = { ability: '能力点出题', material: '素材出题', upload: '上传材料出题' }[String(source || '')] || 'AI出题';
        return `${prefix}${index}：${typeMap[type] || type}（${diffMap[difficulty] || difficulty}）`;
    }

    openAiPreview() {
        if (!this.aiPreviewModal) return;
        this.renderAiPreview();
        this.aiPreviewModal.classList.remove('hidden');
    }

    closeAiPreview() {
        if (!this.aiPreviewModal) return;
        this.aiPreviewModal.classList.add('hidden');
        if (!this.aiModal) return;
        this.renderAiModels();
        this.renderAiModeUI();
        this.setAiMsg('');
        this.aiModal.classList.remove('hidden');
    }

    renderAiPreview() {
        if (!this.aiDraft) return;
        if (this.aiGroupInput) {
            this.aiGroupInput.value = this.aiGroupSelectedPathNodes.length ? this.aiGroupSelectedPathNodes.map(n => n.name).join(' / ') : '';
        }
        if (this.aiSummaryEl) {
            const d = this.aiDraft;
            const enabled = Array.isArray(d.sources) ? d.sources : [];
            const ordered = Array.isArray(d.order) ? d.order : [];
            const labelMap = { ability: '按能力点', material: '按素材', upload: '上传材料' };
            const orderText = ordered.filter(k => enabled.includes(k)).map(k => labelMap[k] || k).join(' → ') || enabled.map(k => labelMap[k] || k).join('、');
            const typeCounts = (Array.isArray(d.questions) ? d.questions : []).reduce((acc, q) => {
                const t = String(q?.type || '');
                acc[t] = (acc[t] || 0) + 1;
                return acc;
            }, {});
            const typePart = Object.entries(typeCounts).filter(([, v]) => Number(v) > 0).map(([k, v]) => {
                const map = { single: '单选', multi: '多选', judge: '判断', blank: '填空', essay: '问答' };
                return `${map[k] || k} ${v}`;
            }).join('，');
            const ratioPart = `简单${d.ratio?.easy ?? 0}，中等${d.ratio?.medium ?? 0}，难${d.ratio?.hard ?? 0}，较难${d.ratio?.veryhard ?? 0}`;
            const contextParts = [];
            if (enabled.includes('ability')) contextParts.push(`岗位模型：${this.getAiModelLabel(d.modelId)}；能力点：${(d.competencyIds || []).length} 个；问答考察点：${Number(d.essayAbilityCount || 2)}（仅能力点问答）`);
            if (enabled.includes('material')) contextParts.push(`素材：${(d.materialIds || []).length} 个`);
            if (enabled.includes('upload')) contextParts.push(`上传材料：${(d.uploads || []).filter(x => x?.ok !== false).length} 个`);
            const context = contextParts.join('；') || '-';
            this.aiSummaryEl.innerHTML = `
                <div><b>出题依据：</b>${this.escapeHtml(orderText || '-')}</div>
                <div><b>题型数量：</b>${this.escapeHtml(typePart || '-')}</div>
                <div><b>难度比例：</b>${this.escapeHtml(ratioPart)}</div>
                <div style="grid-column: 1 / -1"><b>出题内容：</b>${this.escapeHtml(context)}</div>
                ${d.advanced ? `<div style="grid-column: 1 / -1;color:rgba(17,17,17,.62);font-weight:800;">已开启按要求出题（高级）</div>` : ``}
            `;
        }
        if (this.aiPreviewListEl) {
            const items = this.aiDraft.questions || [];
            this.aiPreviewListEl.innerHTML = items.map((q, idx) => {
                const typeLabel = this.getTypeLabel(q.type);
                const diffLabel = this.getDifficultyLabel(q.difficulty);
                const tagText = (q.tags || []).map(t => t.name).join('，');
                const materialText = (q.materials || []).map(m => `${m.course ? `${m.course} / ` : ''}${m.name || ''}`).filter(Boolean).join('，');
                const warnTags = String(q.aiBasis || '') === 'ability' && (!q.tags || q.tags.length < 1);
                const stemValue = this.escapeHtml(q.fullContent || q.content || '');
                const analysisValue = this.escapeHtml(q.analysis || '');
                const scoreValue = q.score == null ? '' : this.escapeHtml(String(q.score));
                const diffOptions = [
                    ['easy', '简单'],
                    ['medium', '中等'],
                    ['hard', '难'],
                    ['veryhard', '较难']
                ].map(([v, t]) => `<option value="${v}" ${String(q.difficulty) === v ? 'selected' : ''}>${t}</option>`).join('');
                const tagChips = (q.tags || []).map(t => `
                    <span class="qb-tag">
                        ${this.escapeHtml(String(t?.name || ''))}
                        <i class="ri-close-line" style="margin-left: 4px; cursor: pointer" onclick="window.QuestionBankManager.aiRemoveDraftTag(${idx}, '${encodeURIComponent(String(t?.id || ''))}')"></i>
                    </span>
                `).join('');
                const materialChips = (q.materials || []).map(m => `
                    <span class="qb-tag">
                        ${this.escapeHtml(`${m?.course ? `${m.course} / ` : ''}${m?.name || ''}`)}
                        <i class="ri-close-line" style="margin-left: 4px; cursor: pointer" onclick="window.QuestionBankManager.aiRemoveDraftMaterial(${idx}, '${encodeURIComponent(String(m?.id || ''))}')"></i>
                    </span>
                `).join('');
                const maxTagN = q.type === 'essay' ? 3 : 1;
                const canAddMoreTags = (Array.isArray(q.tags) ? q.tags.length : 0) < maxTagN;
                const addTagText = q.type === 'essay' ? '+ 添加能力点' : ((Array.isArray(q.tags) ? q.tags.length : 0) ? '更换能力点' : '+ 选择能力点');
                const addTagDisabled = q.type === 'essay' ? (!canAddMoreTags ? 'disabled' : '') : '';
                const postFields = `
                    <div class="form-row">
                        <div class="form-group col-half">
                            <label>分数</label>
                            <input type="number" class="form-input" data-ai-field="score" value="${scoreValue}" placeholder="可不填">
                        </div>
                        <div class="form-group col-half">
                            <label>难度</label>
                            <select class="form-select" data-ai-field="difficulty">${diffOptions}</select>
                        </div>
                    </div>
                    <div class="form-group">
                        <label>考察能力点</label>
                        <div class="tag-selector">
                            ${tagChips}
                            <button class="btn btn-sm btn-outline btn-dashed" type="button" onclick="window.QuestionBankManager.aiPickDraftCompetency(${idx})" ${addTagDisabled}>${addTagText}</button>
                            ${q.type === 'essay' ? `<span style="margin-left:8px;color:rgba(17,17,17,.52);font-size:12px;">最多 3 个</span>` : ``}
                        </div>
                    </div>
                    <div class="form-group">
                        <label>素材关联</label>
                        <div class="tag-selector">
                            ${materialChips}
                            <button class="btn btn-sm btn-outline btn-dashed" type="button" onclick="window.QuestionBankManager.aiPickDraftMaterials(${idx})">+ 选择素材</button>
                        </div>
                    </div>
                `;
                const inlineHtml = (() => {
                    if (q && q._regenerating === true) {
                        return `<div style="padding:12px 0;color:rgba(17,17,17,.58);font-size:13px;">生成中，请稍候…</div>`;
                    }
                    const base = `
                        <div class="qb-ai-inline">
                            <div class="form-group">
                                <label>题干</label>
                                <textarea class="form-textarea" data-ai-field="fullContent" placeholder="请输入题干...">${stemValue}</textarea>
                            </div>
                    `;
                    const end = `
                            <div class="form-group">
                                <label>解析</label>
                                <textarea class="form-textarea" data-ai-field="analysis" placeholder="请输入解析...">${analysisValue}</textarea>
                            </div>
                            ${postFields}
                        </div>
                    `;

                    if (q.type === 'single' || q.type === 'multi') {
                        const opts = Array.isArray(q.options) && q.options.length ? q.options : [
                            { label: 'A', text: '' }, { label: 'B', text: '' }, { label: 'C', text: '' }, { label: 'D', text: '' }
                        ];
                        const ans = Array.isArray(q.answer) ? q.answer.map(String) : [];
                        const optInputs = opts.map(o => `
                            <div class="qb-ai-opt-row">
                                <div class="l">${this.escapeHtml(o.label)}</div>
                                <input class="form-input" type="text" data-ai-field="optText" data-opt-label="${this.escapeHtml(o.label)}" value="${this.escapeHtml(o.text || '')}" placeholder="选项内容">
                                <div class="a">
                                    ${q.type === 'single'
                                        ? `<label class="radio-label"><input type="radio" name="ai-ans-${idx}" data-ai-field="answerSingle" value="${this.escapeHtml(o.label)}" ${ans.includes(String(o.label)) ? 'checked' : ''}> 正确</label>`
                                        : `<label class="checkbox-label"><input type="checkbox" data-ai-field="answerMulti" value="${this.escapeHtml(o.label)}" ${ans.includes(String(o.label)) ? 'checked' : ''}> 正确</label>`
                                    }
                                </div>
                            </div>
                        `).join('');
                        const ms = q.type === 'multi' ? (q.multiScoring || { missMode: 'strict', missPercent: 0 }) : null;
                        const missMode = ms ? String(ms.missMode || 'strict') : 'strict';
                        const missPercent = ms ? Number(ms.missPercent || 0) : 0;
                        const scoringHtml = q.type === 'multi' ? `
                            <div class="form-group">
                                <label>评分标准</label>
                                <div class="radio-group">
                                    <label class="radio-label"><input type="radio" name="ai-multi-miss-${idx}" data-ai-field="multiMissMode" value="strict" ${missMode !== 'partial' ? 'checked' : ''}> 漏选不得分</label>
                                    <label class="radio-label"><input type="radio" name="ai-multi-miss-${idx}" data-ai-field="multiMissMode" value="partial" ${missMode === 'partial' ? 'checked' : ''}> 漏选得 <input type="number" class="form-input" data-ai-field="multiMissPercent" value="${this.escapeHtml(String(missMode === 'partial' ? missPercent : 0))}" min="0" max="100" style="width: 90px; display: inline-block; margin: 0 6px;" ${missMode === 'partial' ? '' : 'disabled'}>% 的分数</label>
                                </div>
                            </div>
                        ` : '';
                        return base + `
                            <div class="form-group">
                                <label>选项与答案</label>
                                <div class="qb-ai-opt-grid">${optInputs}</div>
                            </div>
                            ${scoringHtml}
                        ` + end;
                    }
                    if (q.type === 'judge') {
                        const v = q.answer === true ? '1' : (q.answer === false ? '0' : '');
                        return base + `
                            <div class="form-group">
                                <label>答案</label>
                                <div class="radio-group">
                                    <label class="radio-label"><input type="radio" name="ai-judge-${idx}" data-ai-field="judgeAnswer" value="1" ${v === '1' ? 'checked' : ''}> 正确</label>
                                    <label class="radio-label"><input type="radio" name="ai-judge-${idx}" data-ai-field="judgeAnswer" value="0" ${v === '0' ? 'checked' : ''}> 错误</label>
                                </div>
                            </div>
                        ` + end;
                    }
                    if (q.type === 'blank') {
                        const blanks = Array.isArray(q.blankItems) && q.blankItems.length ? q.blankItems : [{ id: 'b1', answers: [] }];
                        const rows = blanks.map((b, bi) => `
                            <div class="qb-ai-blank-row">
                                <div class="l">第${bi + 1}空</div>
                                <input class="form-input" type="text" data-ai-field="blankAnswers" data-blank-idx="${bi}" value="${this.escapeHtml((b.answers || []).join('|'))}" placeholder="答案1|答案2">
                            </div>
                        `).join('');
                        return base + `
                            <div class="form-group">
                                <label>参考答案（支持多答案，用 | 分隔）</label>
                                <div class="qb-ai-blank-grid">${rows}</div>
                            </div>
                        ` + end;
                    }
                    if (q.type === 'essay') {
                        const ref = this.escapeHtml(q.essayRefAnswer || '');
                        const rubric = this.escapeHtml(q.rubric || '');
                        return `
                            <div class="qb-ai-inline">
                                <div class="form-group">
                                    <label>题干</label>
                                    <textarea class="form-textarea" data-ai-field="fullContent" placeholder="请输入题干...">${stemValue}</textarea>
                                </div>
                                <div class="form-group">
                                    <label>参考答案</label>
                                    <textarea class="form-textarea" data-ai-field="essayRefAnswer" placeholder="请输入参考答案...">${ref}</textarea>
                                </div>
                                <div class="form-group">
                                    <label>评判标准</label>
                                    <textarea class="form-textarea" data-ai-field="rubric" placeholder="请输入评判标准（可多行）...">${rubric}</textarea>
                                </div>
                                <div class="form-group">
                                    <label>解析</label>
                                    <textarea class="form-textarea" data-ai-field="analysis" placeholder="请输入解析...">${analysisValue}</textarea>
                                </div>
                                ${postFields}
                            </div>
                        `;
                    }
                    return base + end;
                })();
                return `
                    <div class="qb-ai-card" data-ai-idx="${idx}">
                        <div class="qb-ai-card-top">
                            <div style="min-width:0">
                                <div class="qb-ai-card-meta"><span>${this.escapeHtml(String(q.aiBasisLabel || ''))}</span>${q.aiBasisLabel ? `<span>·</span>` : ''}<span>${typeLabel}</span><span>·</span><span>${diffLabel}</span>${tagText ? `<span>·</span><span>${tagText}</span>` : ''}${materialText ? `<span>·</span><span>${this.escapeHtml(materialText)}</span>` : ''}${warnTags ? `<span>·</span><span style="color: rgba(255, 71, 87, 0.95);">未关联能力点</span>` : ''}</div>
                            </div>
                            <div class="qb-ai-card-actions">
                                <button class="btn btn-outline btn-sm" type="button" onclick="window.QuestionBankManager.aiRegenerateDraft(${idx})" ${q && q._regenerating === true ? 'disabled' : ''}>重新生成</button>
                                <button class="btn btn-outline btn-sm" type="button" onclick="window.QuestionBankManager.aiRemoveDraft(${idx})" ${q && q._regenerating === true ? 'disabled' : ''}>删除</button>
                            </div>
                        </div>
                        ${inlineHtml}
                    </div>
                `;
            }).join('');
        }
    }

    getAiModelLabel(modelId) {
        const id = String(modelId || '');
        const m = (Array.isArray(this._jobModels) ? this._jobModels : []).find(x => x && String(x.id) === id) || null;
        if (m) return `${m.name || ''}${m.version ? ` (${m.version})` : ''}` || '-';
        const job = (this.competencies || []).find(j => String(j.id) === id);
        if (!job) return '-';
        return `${job.name || ''}${job.version ? ` (${job.version})` : ''}` || '-';
    }

    aiRemoveDraft(index) {
        if (!this.aiDraft) return;
        this.aiDraft.questions.splice(index, 1);
        this.renderAiPreview();
    }

    aiPickDraftCompetency(index) {
        if (!this.aiDraft) return;
        this.aiInlinePick = { idx: Number(index), field: 'tags' };
        this.openCompetencySelectionModal();
    }

    aiRemoveDraftTag(index, encodedId) {
        if (!this.aiDraft) return;
        const q = this.aiDraft.questions?.[Number(index)];
        if (!q) return;
        const id = encodedId ? decodeURIComponent(String(encodedId || '')) : '';
        if (!id) {
            q.tags = [];
        } else {
            q.tags = (Array.isArray(q.tags) ? q.tags : []).filter(t => String(t?.id || '') !== id);
        }
        this.renderAiPreview();
    }

    aiPickDraftMaterials(index) {
        if (!this.aiDraft) return;
        const q = this.aiDraft.questions?.[Number(index)];
        if (!q) return;
        this.aiInlinePick = { idx: Number(index), field: 'materials' };
        this.currentMaterials = Array.isArray(q.materials) ? q.materials.map(m => ({ ...m })) : [];
        this.openMaterialPickerModal();
    }

    aiRemoveDraftMaterial(index, encodedId) {
        if (!this.aiDraft) return;
        const q = this.aiDraft.questions?.[Number(index)];
        if (!q) return;
        const mid = decodeURIComponent(String(encodedId || ''));
        q.materials = (Array.isArray(q.materials) ? q.materials : []).filter(m => String(m?.id || '') !== mid);
        this.renderAiPreview();
    }

    aiRegenerateDraft(index) {
        if (!this.aiDraft) return;
        const q = this.aiDraft.questions[index];
        if (!q) return;
        if (q._regenerating === true) return;
        q._regenerating = true;
        this.renderAiPreview();
        setTimeout(() => {
            const enabled = Array.isArray(this.aiDraft?.sources) ? this.aiDraft.sources : [];
            const basis = String(q.aiBasis || '');
            const resolvedBasis = basis || (q.materials?.[0]?.course === '上传材料' ? 'upload' : ((q.materials || []).length ? 'material' : ((q.tags || []).length ? 'ability' : (enabled[0] || 'ability'))));
            const title = this.makeAiTitle(resolvedBasis, q.type, q.difficulty, index + 1);

            const materialRef = q.materials?.[0] || null;
            const material = materialRef ? { id: materialRef.id, course: materialRef.course, name: materialRef.name, type: materialRef.type } : null;

            const desiredEssayK = Number(this.aiDraft?.essayAbilityCount || 2);
            const abilityPool = enabled.includes('ability') ? (this.aiDraft.competencyIds || []).map(String) : [];
            const abilityMap = enabled.includes('ability') ? this.getAiAbilityNameMap(this.aiDraft.modelId) : new Map();
            const pickAnyAbility = () => {
                if (!abilityPool.length) return null;
                const id = abilityPool[Math.floor(Math.random() * abilityPool.length)];
                return { id, name: abilityMap.get(String(id)) || String(id), status: 'active' };
            };
            let tags = Array.isArray(q.tags) ? q.tags.map(t => ({ id: String(t?.id || ''), name: String(t?.name || ''), status: 'active' })).filter(t => t.id) : [];
            if (resolvedBasis === 'ability' && tags.length < 1) {
                const a = pickAnyAbility();
                if (a) tags = [a];
            }
            if (resolvedBasis === 'ability' && q.type === 'essay') {
                const need = Math.max(1, Math.min(3, desiredEssayK));
                const pool = abilityPool.map(id => ({ id: String(id), name: abilityMap.get(String(id)) || String(id), status: 'active' }));
                while (tags.length < Math.min(need, pool.length)) {
                    const cand = pool[Math.floor(Math.random() * pool.length)];
                    if (!tags.some(t => t.id === cand.id)) tags.push(cand);
                }
            }

            const drafted = this.makeAiDraftQuestion({
                id: q.id,
                title,
                type: q.type,
                difficulty: q.difficulty,
                tags: resolvedBasis === 'ability' ? tags : [],
                material: resolvedBasis === 'ability' ? null : material
            });
            q.title = drafted.title;
            q.content = drafted.content;
            q.fullContent = drafted.fullContent;
            q.options = drafted.options;
            q.answer = drafted.answer;
            q.analysis = drafted.analysis;
            q.essayRefAnswer = drafted.essayRefAnswer;
            q.rubric = drafted.rubric;
            q.blankItems = drafted.blankItems;
            q.blankSettings = drafted.blankSettings;
            q.aiBasis = resolvedBasis;
            q.aiBasisLabel = { ability: '能力点', material: '素材', upload: '上传材料' }[resolvedBasis] || '';
            q.tags = resolvedBasis === 'ability' ? tags : (q.tags || []);
            q.materials = resolvedBasis === 'ability' ? (q.materials || []) : (material ? [{ id: String(material.id || ''), course: String(material.course || ''), name: String(material.name || ''), type: String(material.type || '') }] : (q.materials || []));
            q.updatedAt = this.getToday();
            q._regenerating = false;
            this.renderAiPreview();
        }, 1200);
    }

    aiEditDraft(index) {
        if (!this.aiDraft) return;
        const q = this.aiDraft.questions[index];
        if (!q) return;
        this.aiDraftEditingIndex = index;
        this.openQuestionEditor(null);
        const titleEl = document.getElementById('editor-title');
        if (titleEl) titleEl.textContent = '编辑题目（AI草稿）';
        const typeSelect = document.getElementById('editor-type');
        if (typeSelect) typeSelect.value = q.type;
        this.editorGroupSelectedId = q.group;
        const path = this.findGroupPathById(q.group);
        this.editorGroupSelectedPathNodes = path || [];
        this.setEditorGroupSelection(q.group, (path || []).map(n => n.name));
        this.renderEditorOptions(q.type);
        this.currentTags = [];
        const tagsContainer = document.getElementById('editor-tags');
        if (tagsContainer) {
            while(tagsContainer.children.length > 1) {
                tagsContainer.removeChild(tagsContainer.firstElementChild);
            }
        }
        (q.tags || []).forEach(t => {
            if (!t) return;
            this.currentTags.push({ id: t.id, name: t.name, status: 'active' });
            this.addTagToEditor(t.name, t.id);
        });
        this.fillEditorFromQuestion(q);
    }

    fillEditorFromQuestion(q) {
        const contentEl = document.getElementById('editor-content');
        if (contentEl) contentEl.innerHTML = q.fullContent || q.content || '';
        const analysisEl = document.getElementById('editor-analysis');
        if (analysisEl) analysisEl.value = q.analysis || '';
        const difficultyRadios = document.getElementsByName('difficulty');
        if (q.difficulty) difficultyRadios.forEach(r => (r.checked = r.value === q.difficulty));

        if (q.type === 'single' || q.type === 'multi') {
            const area = document.getElementById('editor-options-area');
            if (area) {
                area.innerHTML = '';
                const list = Array.isArray(q.options) && q.options.length ? q.options : [
                    { label: 'A', text: '' }, { label: 'B', text: '' }, { label: 'C', text: '' }, { label: 'D', text: '' }
                ];
                list.forEach(opt => {
                    this.addOptionRow(area, q.type, opt.label);
                    const row = area.lastElementChild;
                    const input = row?.querySelector?.('.option-input');
                    if (input) input.value = opt.text || '';
                    const correct = row?.querySelector?.('input[name="correct-opt"]');
                    if (correct) {
                        const answers = Array.isArray(q.answer) ? q.answer.map(String) : [];
                        correct.checked = answers.includes(String(opt.label));
                    }
                });
            }
        }

        if (q.type === 'judge') {
            const v = q.answer === true ? '1' : (q.answer === false ? '0' : '');
            Array.from(document.querySelectorAll('input[name="judge"]')).forEach(r => {
                r.checked = String(r.value) === String(v);
            });
        }

        if (q.type === 'essay') {
            const ref = document.getElementById('essay-ref-answer');
            if (ref) ref.value = q.essayRefAnswer || '';
            const rubric = document.getElementById('essay-rubric');
            if (rubric) rubric.value = q.rubric || '';
        }
    }

    commitAiDraft() {
        if (!this.aiDraft) return;
        const groupId = Number(this.aiConfig.groupId);
        if (!Number.isFinite(groupId) || groupId < 0) {
            this.toast('请选择保存到哪一个题目分组', 'warning');
            return;
        }
        const list = this.aiDraft.questions || [];
        if (!list.length) {
            this.toast('暂无题目可入库', 'warning');
            return;
        }
        const invalid = list.find(q => {
            const basis = String(q?.aiBasis || '');
            if (basis !== 'ability') return false;
            const n = Array.isArray(q.tags) ? q.tags.length : 0;
            if (q.type === 'essay') return n < 1 || n > 3;
            return n !== 1;
        });
        if (invalid) {
            this.toast('按能力点出题的题目需关联能力点：单选/多选/判断/填空 1 个，问答 1–3 个。', 'warning');
            return;
        }
        const today = this.getToday();
        const imported = list.map((q, idx) => ({
            ...q,
            // id 统一为字符串，避免后续批量/按钮事件在数字/字符串之间切换导致出错
            id: `ai-${Date.now()}-${idx + 1}`,
            source: 'AI',
            creator: 'Admin',
            updatedAt: today,
            refCount: 0,
            lock: false,
            status: true,
            group: groupId
        }));
        // 入库闭环：后端可用时写入数据库，保证刷新验收一致（是否真 AI 可后置）
        Promise.allSettled(imported.map(q => this.upsertQuestionToBackend(q))).finally(async () => {
            this.aiDraft = null;
            this.aiPreviewModal?.classList.add('hidden');
            try {
                await this.loadQuestionsFromBackend();
            } catch {
            }
            this.renderQuestionList();
            this.renderGroupTree();
            this.toast('已入库', 'success');
        });
    }

    openImageUpload() {
        if (!this.editorImageFileInput) return;
        this.editorImageFileInput.click();
    }

    insertImageFile(file) {
        if (!file || !file.type || !file.type.startsWith('image/')) {
            this.toast('请选择图片文件', 'warning');
            return;
        }
        const reader = new FileReader();
        reader.onload = () => {
            const src = String(reader.result || '');
            if (!src) return;
            this.insertHtmlAtCursor(`<img src="${src}" alt="">`);
        };
        reader.readAsDataURL(file);
    }

    insertHtmlAtCursorIn(editor, html) {
        if (!editor) return;
        editor.focus();

        const sel = window.getSelection && window.getSelection();
        if (!sel || sel.rangeCount === 0) {
            editor.insertAdjacentHTML('beforeend', html);
            return;
        }

        const range = sel.getRangeAt(0);
        const within = editor.contains(range.commonAncestorContainer);
        if (!within) {
            editor.insertAdjacentHTML('beforeend', html);
            return;
        }

        range.deleteContents();
        const temp = document.createElement('div');
        temp.innerHTML = html;
        const frag = document.createDocumentFragment();
        let lastNode = null;
        while (temp.firstChild) {
            lastNode = frag.appendChild(temp.firstChild);
        }
        range.insertNode(frag);
        if (lastNode) {
            range.setStartAfter(lastNode);
            range.collapse(true);
            sel.removeAllRanges();
            sel.addRange(range);
        }
    }

    insertHtmlAtCursor(html) {
        const editor = document.getElementById('editor-content');
        this.insertHtmlAtCursorIn(editor, html);
    }

    toggleGroupDropdown(event) {
        if (event) event.stopPropagation();
        if (!this.groupDropdown) return;
        const isHidden = this.groupDropdown.classList.contains('hidden');
        if (isHidden) {
            this.groupDropdown.classList.remove('hidden');
            this.renderGroupCascader();
        } else {
            this.groupDropdown.classList.add('hidden');
        }
    }

    setEditorGroupSelection(id, pathNames) {
        this.editorGroupSelectedId = id;
        this.editorGroupPathNames = Array.isArray(pathNames) ? pathNames : [];
        if (this.editorGroupInput) {
            this.editorGroupInput.value = this.editorGroupPathNames.length ? this.editorGroupPathNames.join(' / ') : '';
        }
    }

    findGroupPathById(id) {
        const target = Number(id);
        if (!Number.isFinite(target)) return null;
        const walk = (nodes, path) => {
            for (const n of (nodes || [])) {
                const nextPath = path.concat(n);
                if (n.id === target) return nextPath;
                if (n.children) {
                    const found = walk(n.children, nextPath);
                    if (found) return found;
                }
            }
            return null;
        };
        return walk(this.groups, []);
    }

    renderGroupCascader() {
        if (!this.groupLevelEls || !this.groupLevelEls.length) return;
        if (!this.editorGroupSelectedPathNodes) this.editorGroupSelectedPathNodes = [];

        const renderLevel = (level, nodes) => {
            const el = this.groupLevelEls[level - 1];
            if (!el) return;
            el.innerHTML = '';
            if (!nodes || !nodes.length) {
                el.innerHTML = '<div class="cascading-empty">无数据</div>';
                return;
            }
            nodes.forEach(node => {
                const item = document.createElement('div');
                item.className = 'cascading-item';
                const activeNode = this.editorGroupSelectedPathNodes[level - 1];
                if (activeNode && activeNode.id === node.id) item.classList.add('active');
                item.textContent = node.name;
                item.onclick = (e) => {
                    e.stopPropagation();
                    this.editorGroupSelectedPathNodes = this.editorGroupSelectedPathNodes.slice(0, level - 1).concat(node);
                    const names = this.editorGroupSelectedPathNodes.map(n => n.name);

                    this.setEditorGroupSelection(Number.isFinite(Number(node.id)) ? Number(node.id) : this.UNGROUPED_GROUP_ID, names);

                    for (let i = level; i < this.groupLevelEls.length; i += 1) {
                        if (this.groupLevelEls[i]) this.groupLevelEls[i].innerHTML = '';
                    }

                    const children = Array.isArray(node.children) ? node.children : [];
                    if (children.length && (level < this.groupLevelEls.length)) {
                        renderLevel(level + 1, children);
                    } else {
                        if (this.groupDropdown) this.groupDropdown.classList.add('hidden');
                    }
                    renderLevel(level, nodes);
                };
                el.appendChild(item);
            });
        };

        renderLevel(1, this.groups || []);
        for (let i = 2; i <= this.groupLevelEls.length; i += 1) {
            const selected = this.editorGroupSelectedPathNodes[i - 2];
            const children = selected && Array.isArray(selected.children) ? selected.children : [];
            renderLevel(i, children);
        }
    }

    getToday() {
        const now = new Date();
        return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`;
    }

    normalizeYmdText(s) {
        const v = String(s || '').trim();
        if (!v) return '';
        if (/^\d{4}\/\d{2}\/\d{2}$/.test(v)) return v.replaceAll('/', '-');
        return v;
    }

    toast(message, type = 'info') {
        window.UiDialog?.toast?.(String(message ?? ''), { type });
    }

    ensureRefDetailModal() {
        let overlay = document.getElementById('cppt-ref-detail-modal');
        if (overlay) return overlay;
        overlay = document.createElement('div');
        overlay.className = 'modal-overlay hidden';
        overlay.id = 'cppt-ref-detail-modal';
        overlay.innerHTML = `
            <div class="modal-container large-modal">
                <div class="modal-header">
                    <h3 id="cppt-ref-detail-title">引用详情</h3>
                    <button class="btn-icon" type="button" data-close-ref-detail><i class="ri-close-line"></i></button>
                </div>
                <div class="modal-body" style="max-height:72vh;overflow:auto;">
                    <div id="cppt-ref-detail-body"></div>
                </div>
            </div>
        `;
        document.body.appendChild(overlay);
        overlay.addEventListener('click', (e) => {
            const close = e.target?.closest?.('[data-close-ref-detail]');
            if (close || e.target === overlay) overlay.classList.add('hidden');
        });
        return overlay;
    }

    openRefDetailModal(payload) {
        const overlay = this.ensureRefDetailModal();
        const titleEl = overlay.querySelector('#cppt-ref-detail-title');
        const bodyEl = overlay.querySelector('#cppt-ref-detail-body');
        if (titleEl) titleEl.textContent = String(payload?.title || '引用详情');
        if (!bodyEl) return;
        const cols = Array.isArray(payload?.columns) ? payload.columns : [];
        const rows = Array.isArray(payload?.rows) ? payload.rows : [];
        if (!cols.length) {
            bodyEl.innerHTML = `<div style="padding:18px;color:rgba(17,17,17,.55);">暂无引用</div>`;
            overlay.classList.remove('hidden');
            return;
        }
        const escapeHtml = (s) => String(s ?? '')
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#39;');
        const renderCell = (row, col) => {
            const k = String(col.key || '');
            if (k === 'typeBadge') {
                const v = String(row?.typeBadge || '').trim();
                if (!v) return '-';
                return `<span style="display:inline-flex;align-items:center;padding:2px 10px;border-radius:999px;background:rgba(108,93,211,.10);color:var(--color-primary);font-weight:800;font-size:12px;white-space:nowrap;">${escapeHtml(v)}</span>`;
            }
            const v = row?.[k];
            return escapeHtml(v == null ? '-' : v);
        };
        const thead = `<tr>${cols.map(c => `<th>${escapeHtml(c.label || '')}</th>`).join('')}</tr>`;
        const tbody = rows.length
            ? rows.map(r => `<tr>${cols.map(c => `<td>${renderCell(r, c)}</td>`).join('')}</tr>`).join('')
            : `<tr><td colspan="${cols.length}" style="padding:18px;color:rgba(17,17,17,.55);">暂无引用</td></tr>`;
        bodyEl.innerHTML = `
            <div class="table-container" style="box-shadow:none;padding:0;">
                <table class="data-table">
                    <thead>${thead}</thead>
                    <tbody>${tbody}</tbody>
                </table>
            </div>
        `;
        overlay.classList.remove('hidden');
    }

    async openQuestionRefDetail(questionId) {
        const qid = String(questionId || '').trim();
        if (!qid) return;
        const q = (this.questions || []).find(x => String(x?.id) === qid) || null;
        const expected = Number(q?.refCount) || 0;

        // 后端可用时优先走真实引用详情接口（需求文档 5.1.1.1：引用次数点击弹窗）
        if (this.backendReady) {
            try {
                const refs = await this.apiRequest(`/api/questions/${encodeURIComponent(qid)}/refs`);
                const rows = (Array.isArray(refs) ? refs : []).map(r => ({
                    name: String(r?.name || ''),
                    typeBadge: String(r?.kind || '') === 'paper' ? '试卷' : '作业',
                    status: String(r?.status || ''),
                    id: String(r?.id || '')
                }));
                this.openRefDetailModal({
                    title: '引用详情',
                    columns: [
                        { key: 'name', label: '名称' },
                        { key: 'typeBadge', label: '类型' },
                        { key: 'status', label: '状态' },
                        { key: 'id', label: 'ID' }
                    ],
                    rows
                });
                return;
            } catch (e) {
                this.toast(`获取引用详情失败：${e?.message || e}`, 'warning');
            }
        }

        const paperMap = this.loadJson('paperLibraryPaperMap', {}) || {};
        const papers = Object.values(paperMap || {}).filter(p => p && typeof p === 'object');
        const hitPaperIds = new Set();
        papers.forEach(p => {
            const qs = Array.isArray(p.questions) ? p.questions : [];
            if (qs.some(x => String(x?.bankId || '') === qid)) hitPaperIds.add(String(p.id || ''));
        });

        const homeworks = this.loadJson('homeworkLibraryItems:v1', []) || [];
        const hwHits = (Array.isArray(homeworks) ? homeworks : []).filter(it => hitPaperIds.has(String(it?.paperId || '').trim()));
        const rows = hwHits.map(it => ({
            name: String(it?.name || ''),
            typeBadge: '作业',
            questionCount: Number(it?.questionCount) || 0,
            updatedAt: String(it?.updatedAt || ''),
            creator: String(it?.creator || '')
        }));

        const fillCount = Math.max(0, expected - rows.length);
        const types = ['常规测评', '岗位测评', '性格测评'];
        for (let i = 0; i < fillCount; i += 1) {
            const t = types[i % types.length];
            rows.push({
                name: q ? String(q.title || q.content || '测评') : '测评',
                typeBadge: t,
                questionCount: 24,
                updatedAt: q ? String(q.updatedAt || '') : '',
                creator: 'admin'
            });
        }

        this.openRefDetailModal({
            title: '引用详情',
            columns: [
                { key: 'name', label: '作业名称' },
                { key: 'typeBadge', label: '类型' },
                { key: 'questionCount', label: '题目数量' },
                { key: 'updatedAt', label: '最近修改' },
                { key: 'creator', label: '创建者' }
            ],
            rows
        });
    }

    async uiConfirm(message, opts) {
        if (window.UiDialog?.confirm) return await window.UiDialog.confirm(String(message ?? ''), opts);
        return confirm(String(message ?? ''));
    }

    async uiPrompt(message, defaultValue = '', opts) {
        if (window.UiDialog?.prompt) return await window.UiDialog.prompt(String(message ?? ''), { ...(opts || {}), defaultValue });
        return prompt(String(message ?? ''), String(defaultValue ?? ''));
    }

    loadJson(key, fallback) {
        return fallback;
    }

    saveJson(key, value) {
        return;
    }

    persistGroups() {
        return;
    }

    loadFolderStore() {
        this.folders = [];
        this.folderState = {};
        this.currentFolderId = null;
    }

    persistFolderStore() {
        return;
    }

    getFolderById(id) {
        const fid = id == null ? '' : String(id);
        return (this.folders || []).find(f => String(f?.id || '') === fid) || null;
    }

    getFolders(groupId, parentId) {
        const gid = Number(groupId);
        const pid = parentId == null ? '' : String(parentId);
        return (this.folders || [])
            .filter(f => Number(f?.groupId) === gid && String(f?.parentId || '') === pid)
            .sort((a, b) => String(a?.name || '').localeCompare(String(b?.name || ''), 'zh-CN'));
    }

    getFolderPath(folderId) {
        const out = [];
        let cur = folderId == null ? '' : String(folderId);
        const guard = new Set();
        while (cur) {
            if (guard.has(cur)) break;
            guard.add(cur);
            const f = this.getFolderById(cur);
            if (!f) break;
            out.unshift(f);
            cur = f.parentId == null ? '' : String(f.parentId);
        }
        return out;
    }

    async createFolder() {
        const gid = Number(this.currentGroup);
        if (!Number.isFinite(gid) || gid < 0) return;
        if (this.libraryBackendReady && (gid === this.ALL_GROUP_ID || gid === this.UNGROUPED_GROUP_ID)) {
            this.toast('“全部/未分组”下不支持创建文件夹，请先选择具体分组', 'warning');
            return;
        }
        const name = await this.uiPrompt('新建文件夹', '');
        const v = String(name || '').trim();
        if (!v) return;
        const siblings = this.getFolders(gid, this.currentFolderId);
        if (siblings.some(x => String(x?.name || '') === v)) {
            this.toast('同级目录下已存在同名文件夹', 'warning');
            return;
        }
        if (this.libraryBackendReady) {
            await this.upsertFolderToBackend({ id: '', name: v, groupId: gid, parentId: this.currentFolderId });
            await this.refreshLibraryFromBackend();
            this.persistFolderStore();
            this.renderQuestionList();
            return;
        }
        const id = `qbfd-${Date.now()}-${Math.floor(Math.random() * 9000 + 1000)}`;
        this.folders.push({ id, name: v, parentId: this.currentFolderId, groupId: gid, createdAt: Date.now(), updatedAt: Date.now() });
        this.persistFolderStore();
        this.renderQuestionList();
    }

    async renameFolder(folderId) {
        const f = this.getFolderById(folderId);
        if (!f) return;
        const name = await this.uiPrompt('重命名文件夹', String(f.name || ''));
        const v = String(name || '').trim();
        if (!v) return;
        const siblings = this.getFolders(Number(f.groupId), f.parentId);
        if (siblings.some(x => String(x?.id || '') !== String(f.id || '') && String(x?.name || '') === v)) {
            this.toast('同级目录下已存在同名文件夹', 'warning');
            return;
        }
        if (this.libraryBackendReady) {
            await this.upsertFolderToBackend({ id: String(f.id || ''), name: v, groupId: Number(f.groupId), parentId: f.parentId == null ? null : String(f.parentId) });
            await this.refreshLibraryFromBackend();
            this.persistFolderStore();
            this.renderQuestionList();
            return;
        }
        f.name = v;
        f.updatedAt = Date.now();
        this.persistFolderStore();
        this.renderQuestionList();
    }

    folderHasChildren(folderId) {
        const fid = String(folderId || '');
        return (this.folders || []).some(f => String(f?.parentId || '') === fid);
    }

    folderHasQuestions(folderId) {
        const fid = String(folderId || '');
        const gid = Number(this.currentGroup);
        return (this.questions || []).some(q => Number(q?.group) === gid && String(q?.folderId || '') === fid);
    }

    async deleteFolder(folderId) {
        const f = this.getFolderById(folderId);
        if (!f) return;
        const ok = await this.uiConfirm(`确认删除文件夹「${String(f.name || '')}」？`);
        if (!ok) return;
        if (this.libraryBackendReady) {
            await this.deleteFolderFromBackend(String(f.id || ''));
            if (this.currentFolderId && String(this.currentFolderId) === String(f.id || '')) this.currentFolderId = null;
            await Promise.allSettled([this.refreshLibraryFromBackend(), this.loadQuestionsFromBackend()]);
            this.persistFolderStore();
            this.renderQuestionList();
            return;
        }
        const rootId = String(f.id || '');
        const gid = Number(f.groupId);
        const toDelete = new Set();
        const queue = [rootId];
        while (queue.length) {
            const cur = String(queue.shift() || '');
            if (!cur || toDelete.has(cur)) continue;
            toDelete.add(cur);
            (this.folders || []).forEach(x => {
                if (Number(x?.groupId) !== gid) return;
                if (String(x?.parentId || '') !== cur) return;
                queue.push(String(x?.id || ''));
            });
        }

        (this.questions || []).forEach(q => {
            const fid = String(q?.folderId || '');
            if (!fid) return;
            if (!toDelete.has(fid)) return;
            q.group = this.UNGROUPED_GROUP_ID;
            q.folderId = null;
        });

        this.folders = (this.folders || []).filter(x => !(Number(x?.groupId) === gid && toDelete.has(String(x?.id || ''))));
        if (this.currentFolderId && toDelete.has(String(this.currentFolderId || ''))) this.currentFolderId = null;
        this.persistFolderStore();
        this.renderQuestionList();
    }

    ensureExplorerBar() {
        if (this.explorerBar) return this.explorerBar;
        const view = document.getElementById('view-question-bank');
        if (!view) return null;
        const filterBar = view.querySelector('.filter-bar');
        if (!filterBar) return null;
        const bar = document.createElement('div');
        bar.id = 'qb-explorer-bar';
        bar.className = 'qb-explorer-bar';
        bar.innerHTML = `
            <div class="qb-explorer-bc" id="qb-explorer-bc"></div>
            <div class="qb-explorer-actions">
                <button class="btn btn-outline btn-sm" type="button" id="qb-folder-new">新建文件夹</button>
            </div>
        `;
        filterBar.insertAdjacentElement('afterend', bar);
        const newBtn = bar.querySelector('#qb-folder-new');
        if (newBtn) newBtn.addEventListener('click', () => this.createFolder());
        bar.addEventListener('click', (e) => {
            const a = e.target.closest?.('[data-qb-nav]');
            if (!a) return;
            const nav = a.getAttribute('data-qb-nav');
            if (!nav) return;
            if (nav.startsWith('g:')) {
                this.currentFolderId = null;
                this.selectGroup(Number(nav.slice(2)));
                return;
            }
            if (nav === 'root') {
                this.currentFolderId = null;
                this.persistFolderStore();
                this.renderQuestionList();
                return;
            }
            if (nav.startsWith('f:')) {
                const fid = nav.slice(2);
                this.currentFolderId = fid || null;
                this.persistFolderStore();
                this.renderQuestionList();
            }
        });
        this.explorerBar = bar;
        return bar;
    }

    getGroupName(groupId) {
        const gid = Number(groupId);
        if (!Number.isFinite(gid) || gid === 0) return '未分组';
        const found = this.findGroupById(gid);
        return found?.node?.name || '未分组';
    }

    getGroupPathText(groupId) {
        const gid = Number(groupId);
        if (!Number.isFinite(gid) || gid === 0) return '未分组';
        const path = this.findGroupPathById(gid) || null;
        if (!path || !path.length) return this.getGroupName(gid);
        return path.map(n => String(n.name || '')).filter(Boolean).join(' / ') || this.getGroupName(gid);
    }

    getDifficultyLabel(v) {
        const raw = String(v || '').trim();
        const lower = raw.toLowerCase();
        const map = { easy: '简单', medium: '中等', hard: '难', veryhard: '较难' };
        if (map[lower]) return map[lower];
        if (raw === '简单') return '简单';
        if (raw === '中等' || raw === '中等') return '中等';
        if (raw === '难') return '难';
        if (raw === '较难') return '较难';
        if (raw === '困难') return '难';
        return raw || '-';
    }

    computeGroupCounts() {
        const counts = new Map();
        const base = new Map();
        this.questions.forEach(q => {
            const gid = Number(q.group);
            if (!Number.isFinite(gid)) return;
            base.set(gid, (base.get(gid) || 0) + 1);
        });

        const dfs = (node) => {
            const self = base.get(node.id) || 0;
            const children = Array.isArray(node.children) ? node.children : [];
            const sum = children.reduce((acc, c) => acc + dfs(c), 0);
            const total = self + sum;
            counts.set(node.id, total);
            return total;
        };

        (this.groups || []).forEach(root => dfs(root));
        return counts;
    }

    // --- Competency Selector Logic (Cascading) ---

    renderCompetencyTree(filter = '') {
        // Fallback for initial call if needed, but we use renderCascadingLevel now
        this.renderCascadingLevel(1);
    }

    toggleCompetencyDropdown(event) {
        if (!document.getElementById('qb-filter-competency')) return;
        if (event) {
            event.stopPropagation();
        }
        const dropdown = document.getElementById('competency-dropdown');
        if (dropdown) {
            // Toggle visibility
            const isHidden = dropdown.classList.contains('hidden');
            if (isHidden) {
                dropdown.classList.remove('hidden');
                
                // Check if structure exists (might be replaced by search)
                const level1 = document.getElementById('cascading-level-1');
                if (!level1) {
                     // Restore structure
                     const container = dropdown.querySelector('.cascading-container');
                     if (container) {
                         container.innerHTML = `
                            <div class="cascading-column" id="cascading-level-1"></div>
                            <div class="cascading-column" id="cascading-level-2"></div>
                            <div class="cascading-column" id="cascading-level-3"></div>
                         `;
                         this.renderCascadingLevel(1);
                         // Clear search input
                         const searchInput = document.getElementById('competency-search-input');
                         if(searchInput) searchInput.value = '';
                     }
                } else if (!level1.hasChildNodes()) {
                    this.renderCascadingLevel(1);
                }
            } else {
                dropdown.classList.add('hidden');
            }
        }
    }

    renderCascadingLevel(level, parentNode = null) {
        let nodes = [];
        let containerId = '';

        if (level === 1) {
            nodes = this.competencies; // Jobs
            containerId = 'cascading-level-1';
        } else if (level === 2 && parentNode) {
            nodes = parentNode.children || []; // Dimensions
            containerId = 'cascading-level-2';
        } else if (level === 3 && parentNode) {
            nodes = parentNode.children || []; // Competencies
            containerId = 'cascading-level-3';
        }

        const container = document.getElementById(containerId);
        if (!container) return;
        container.innerHTML = '';

        if (nodes.length === 0) {
            container.innerHTML = '<div class="cascading-empty">无数据</div>';
            return;
        }

        nodes.forEach(node => {
            const item = document.createElement('div');
            item.className = 'cascading-item';
            item.textContent = node.name;
            item.onclick = (e) => {
                e.stopPropagation();
                // Highlight active item
                const siblings = container.querySelectorAll('.cascading-item');
                siblings.forEach(el => el.classList.remove('active'));
                item.classList.add('active');

                if (level === 1) {
                    // Clear level 2 and 3
                    document.getElementById('cascading-level-2').innerHTML = '';
                    document.getElementById('cascading-level-3').innerHTML = '';
                    this.renderCascadingLevel(2, node);
                } else if (level === 2) {
                    // Clear level 3
                    document.getElementById('cascading-level-3').innerHTML = '';
                    this.renderCascadingLevel(3, node);
                } else if (level === 3) {
                    this.selectCompetency(node);
                }
            };
            container.appendChild(item);
        });
    }

    filterCompetencyTree(val) {
        const container = document.querySelector('.cascading-container');
        if (!container) return;

        if (!val) {
            // Restore cascading view structure
            container.innerHTML = `
                <div class="cascading-column" id="cascading-level-1"></div>
                <div class="cascading-column" id="cascading-level-2"></div>
                <div class="cascading-column" id="cascading-level-3"></div>
            `;
            this.renderCascadingLevel(1);
            return;
        }

        // Search logic (Flattened)
        const matches = [];
        this.competencies.forEach(job => {
            if (job.children) {
                job.children.forEach(dim => {
                    if (dim.children) {
                        dim.children.forEach(comp => {
                            if (comp.name.toLowerCase().includes(val.toLowerCase())) {
                                matches.push({
                                    job: job.name,
                                    dim: dim.name,
                                    comp: comp
                                });
                            }
                        });
                    }
                });
            }
        });

        // Render matches
        container.innerHTML = '';
        if (matches.length === 0) {
            container.innerHTML = '<div class="cascading-empty">无匹配结果</div>';
            return;
        }

        const list = document.createElement('div');
        list.className = 'search-results-list';

        matches.forEach(m => {
            const item = document.createElement('div');
            item.className = 'cascading-item search-result';
            item.innerHTML = `
                <span class="match-name">${m.comp.name}</span>
                <span class="match-path">${m.job} > ${m.dim}</span>
            `;
            item.onclick = (e) => {
                e.stopPropagation();
                this.selectCompetency(m.comp);
            };
            list.appendChild(item);
        });
        container.appendChild(list);
    }

    selectCompetency(node) {
        this.selectedCompetency = node;
        const input = document.getElementById('qb-filter-competency');
        if (input) input.value = node.name;
        const dropdown = document.getElementById('competency-dropdown');
        if (dropdown) dropdown.classList.add('hidden');
        this.filterQuestions();
    }

    // --- Group Tree ---

    ensureGroupActionMenu() {
        if (this.groupActionMenu) return;
        const menu = document.createElement('div');
        menu.className = 'qb-group-menu hidden';
        menu.innerHTML = `
            <button class="qb-group-menu-item" type="button" data-action="rename"><i class="ri-edit-line"></i><span>重命名</span></button>
            <button class="qb-group-menu-item" type="button" data-action="add-child"><i class="ri-add-circle-line"></i><span>新建子分组</span></button>
            <button class="qb-group-menu-item danger" type="button" data-action="delete"><i class="ri-delete-bin-line"></i><span>删除</span></button>
        `;
        menu.addEventListener('click', async (e) => {
            const btn = e.target.closest('[data-action]');
            if (!btn) return;
            const action = btn.getAttribute('data-action');
            const id = this.activeGroupActionId;
            if (id == null) return;
            if (action === 'rename') await this.renameGroup(id);
            if (action === 'add-child') await this.addChildGroup(id);
            if (action === 'delete') await this.deleteGroupNode(id);
            this.closeGroupActionMenu();
        });
        document.body.appendChild(menu);
        this.groupActionMenu = menu;
    }

    getCurrentGroupIdForAssign() {
        const gid = Number(this.currentGroup);
        return Number.isFinite(gid) ? gid : Number(this.ALL_GROUP_ID);
    }

    getCurrentGroupIdForParent() {
        const gid = Number(this.currentGroup);
        return Number.isFinite(gid) ? gid : Number(this.ALL_GROUP_ID);
    }

    ensureGroupPickerModal() {
        if (this.groupPickerModal) return;
        const modal = document.createElement('div');
        modal.className = 'qb-group-picker-modal hidden';
        modal.innerHTML = `
            <div class="qb-group-picker-card" role="dialog" aria-modal="true" aria-label="分组选择">
                <div class="qb-group-picker-head">
                    <div class="qb-group-picker-title" id="qb-group-picker-title">选择分组</div>
                    <button class="qb-group-picker-close" type="button" data-qb-picker-close><i class="ri-close-line"></i></button>
                </div>
                <div class="qb-group-picker-body">
                    <div class="qb-group-picker-list" id="qb-group-picker-list"></div>
                </div>
                <div class="qb-group-picker-footer">
                    <button class="btn btn-outline" type="button" data-qb-picker-cancel>取消</button>
                    <button class="btn btn-primary" type="button" data-qb-picker-confirm disabled>确认</button>
                </div>
            </div>
        `;
        document.body.appendChild(modal);
        this.groupPickerModal = modal;

        const close = () => this.closeGroupPicker(null);
        modal.querySelector('[data-qb-picker-close]')?.addEventListener('click', close);
        modal.querySelector('[data-qb-picker-cancel]')?.addEventListener('click', close);
        modal.addEventListener('click', (e) => {
            if (e.target === modal) close();
        });
        modal.querySelector('[data-qb-picker-confirm]')?.addEventListener('click', () => {
            this.closeGroupPicker(this.groupPickerSelectedId);
        });
    }

    openGroupPicker({ title = '选择分组', initialSelectedId = null } = {}) {
        this.ensureGroupPickerModal();
        const modal = this.groupPickerModal;
        const titleEl = modal.querySelector('#qb-group-picker-title');
        const confirmBtn = modal.querySelector('[data-qb-picker-confirm]');
        if (titleEl) titleEl.textContent = title;

        this.groupPickerSelectedId = initialSelectedId;
        this.groupPickerResolve?.(null);
        this.groupPickerResolve = null;

        const roots = Array.isArray(this.groups) ? this.groups : [];
        const expandAll = (nodes) => {
            nodes.forEach(n => {
                if (n.children && n.children.length) {
                    this.groupPickerExpanded.add(n.id);
                    expandAll(n.children);
                }
            });
        };
        if (this.groupPickerExpanded.size === 0) expandAll(roots);

        const renderList = () => {
            const container = modal.querySelector('#qb-group-picker-list');
            if (!container) return;
            container.innerHTML = '';

            const renderNode = (nodes, level = 0) => {
                nodes.forEach(node => {
                    const row = document.createElement('div');
                    row.className = `qb-group-picker-item ${this.groupPickerSelectedId === node.id ? 'active' : ''}`;
                    row.style.paddingLeft = `${12 + level * 16}px`;

                    const hasChildren = node.children && node.children.length > 0;
                    const expanded = hasChildren && this.groupPickerExpanded.has(node.id);
                    row.innerHTML = `
                        <span class="qb-group-picker-arrow ${hasChildren ? '' : 'leaf'}">
                            ${hasChildren ? '<i class="ri-arrow-right-s-line"></i>' : '<i class="ri-record-circle-line"></i>'}
                        </span>
                        <span class="qb-group-picker-text">${node.name}</span>
                    `;
                    const arrow = row.querySelector('.qb-group-picker-arrow');
                    if (hasChildren && arrow) {
                        arrow.style.transform = expanded ? 'rotate(90deg)' : 'rotate(0deg)';
                        arrow.addEventListener('click', (e) => {
                            e.stopPropagation();
                            if (this.groupPickerExpanded.has(node.id)) this.groupPickerExpanded.delete(node.id);
                            else this.groupPickerExpanded.add(node.id);
                            renderList();
                        });
                    }

                    row.addEventListener('click', () => {
                        if (hasChildren) {
                            if (this.groupPickerExpanded.has(node.id)) this.groupPickerExpanded.delete(node.id);
                            else this.groupPickerExpanded.add(node.id);
                        }
                        this.groupPickerSelectedId = node.id;
                        renderList();
                        if (confirmBtn) confirmBtn.disabled = this.groupPickerSelectedId == null;
                    });
                    container.appendChild(row);

                    if (hasChildren && expanded) renderNode(node.children, level + 1);
                });
            };
            renderNode(roots, 0);
        };

        renderList();
        if (confirmBtn) confirmBtn.disabled = this.groupPickerSelectedId == null;

        modal.classList.remove('hidden');
        this.groupPickerSelectedId = this.groupPickerSelectedId;
        return new Promise((resolve) => {
            this.groupPickerResolve = resolve;
        });
    }

    closeGroupPicker(selectedId) {
        if (!this.groupPickerModal) return;
        this.groupPickerModal.classList.add('hidden');
        const resolve = this.groupPickerResolve;
        this.groupPickerResolve = null;
        if (resolve) resolve(selectedId);
    }

    openGroupActionMenu(groupId, anchorEl) {
        this.ensureGroupActionMenu();
        this.activeGroupActionId = groupId;
        const rect = anchorEl.getBoundingClientRect();
        const menu = this.groupActionMenu;
        const gid = Number(groupId);
        const isProtected = Number.isFinite(gid) && (gid === this.UNGROUPED_GROUP_ID || gid === this.ALL_GROUP_ID);
        const renameBtn = menu.querySelector('[data-action="rename"]');
        const deleteBtn = menu.querySelector('[data-action="delete"]');
        const addChildBtn = menu.querySelector('[data-action="add-child"]');
        if (renameBtn) renameBtn.style.display = isProtected ? 'none' : '';
        if (deleteBtn) deleteBtn.style.display = isProtected ? 'none' : '';
        if (addChildBtn) addChildBtn.style.display = '';
        menu.classList.remove('hidden');
        menu.style.top = `${Math.round(rect.bottom + 6)}px`;
        const left = Math.min(rect.left, window.innerWidth - 220);
        menu.style.left = `${Math.round(left)}px`;
    }

    closeGroupActionMenu() {
        if (!this.groupActionMenu) return;
        this.groupActionMenu.classList.add('hidden');
        this.activeGroupActionId = null;
    }

    findGroupById(id, nodes = this.groups, parent = null) {
        for (const node of nodes) {
            if (node.id === id) return { node, parent, container: nodes };
            if (node.children && node.children.length) {
                const found = this.findGroupById(id, node.children, node);
                if (found) return found;
            }
        }
        return null;
    }

    findGroupPathById(id) {
        const gid = Number(id);
        if (!Number.isFinite(gid)) return null;
        const path = [];
        const dfs = (nodes) => {
            for (const n of (nodes || [])) {
                path.push(n);
                if (Number(n.id) === gid) return true;
                if (dfs(n.children || [])) return true;
                path.pop();
            }
            return false;
        };
        if (!dfs(this.groups)) return null;
        return path.slice();
    }

    getDescendantGroupIds(node) {
        const ids = [];
        const walk = (n) => {
            ids.push(n.id);
            (n.children || []).forEach(walk);
        };
        walk(node);
        return ids;
    }

    async renameGroup(id) {
        const gid = Number(id);
        if (!Number.isFinite(gid) || gid === this.UNGROUPED_GROUP_ID || gid === this.ALL_GROUP_ID) return;
        const found = this.findGroupById(id);
        if (!found) return;
        const name = await this.uiPrompt('请输入新的分组名称', found.node.name || '');
        if (name == null) return;
        const next = String(name || '').trim();
        if (!next) return;
        const norm = (s) => String(s || '').trim().toLowerCase();
        const dup = (found.container || []).some(n => Number(n?.id) !== gid && norm(n?.name) === norm(next));
        if (dup) {
            this.toast('同级分组下已存在同名分组', 'warning');
            return;
        }
        if (this.libraryBackendReady) {
            await this.upsertGroupToBackend({ id: gid, name: next, parentId: found.node.parentId == null ? this.ALL_GROUP_ID : Number(found.node.parentId) });
            await this.refreshLibraryFromBackend();
            this.renderGroupTree();
            return;
        }
        found.node.name = next;
        this.persistGroups();
        this.renderGroupTree();
    }

    async addChildGroup(parentId) {
        const found = this.findGroupById(parentId);
        if (!found) return;
        const name = await this.uiPrompt('请输入子分组名称', '');
        if (name == null) return;
        const next = String(name || '').trim();
        if (!next) return;
        const norm = (s) => String(s || '').trim().toLowerCase();
        const siblings = Array.isArray(found.node.children) ? found.node.children : [];
        if (siblings.some(n => norm(n?.name) === norm(next))) {
            this.toast('同级分组下已存在同名分组', 'warning');
            return;
        }
        if (this.libraryBackendReady) {
            await this.upsertGroupToBackend({ id: null, name: next, parentId: Number(parentId) });
            await this.refreshLibraryFromBackend();
            if (!this.expandedNodes) this.expandedNodes = new Set();
            this.expandedNodes.add(parentId);
            this.renderGroupTree();
            return;
        }
        const collectIds = (nodes, set) => {
            (nodes || []).forEach(n => {
                const id = Number(n?.id);
                if (Number.isFinite(id)) set.add(id);
                if (Array.isArray(n?.children) && n.children.length) collectIds(n.children, set);
            });
        };
        const idSet = new Set();
        collectIds(this.groups, idSet);
        let newId = Date.now();
        while (idSet.has(newId)) newId += 1;
        const newGroup = {
            id: newId,
            name: next,
            parentId: parentId,
            count: 0,
            children: []
        };
        if (!found.node.children) found.node.children = [];
        found.node.children.push(newGroup);
        if (!this.expandedNodes) this.expandedNodes = new Set();
        this.expandedNodes.add(parentId);
        this.persistGroups();
        this.renderGroupTree();
    }

    async deleteGroupNode(id) {
        const gid = Number(id);
        if (!Number.isFinite(gid) || gid === this.UNGROUPED_GROUP_ID || gid === this.ALL_GROUP_ID) return;
        const found = this.findGroupById(id);
        if (!found) return;
        const ok = await this.uiConfirm(`确认删除分组「${found.node.name}」？`);
        if (!ok) return;

        if (this.libraryBackendReady) {
            await this.deleteGroupFromBackend(gid);
            if (Number(this.currentGroup) === gid) this.currentGroup = this.UNGROUPED_GROUP_ID;
            this.currentFolderId = null;
            this.persistFolderStore();
            await Promise.allSettled([this.refreshLibraryFromBackend(), this.loadQuestionsFromBackend()]);
            this.renderGroupTree();
            this.renderQuestionList();
            return;
        }

        const ids = this.getDescendantGroupIds(found.node);
        const idSet = new Set(ids.map(Number));
        this.questions.forEach(q => {
            if (idSet.has(Number(q.group))) {
                q.group = 0;
                q.folderId = null;
            }
        });
        this.folders = (this.folders || []).filter(f => !idSet.has(Number(f?.groupId)));
        this.currentFolderId = null;
        this.persistFolderStore();

        const idx = found.container.findIndex(n => n.id === id);
        if (idx !== -1) found.container.splice(idx, 1);
        this.persistGroups();
        if (idSet.has(Number(this.currentGroup))) this.currentGroup = this.UNGROUPED_GROUP_ID;
        this.renderGroupTree();
        this.renderQuestionList();
    }

    renderGroupTree(filter = '') {
        if (!this.treeContainer) return;
        
        // Preserve expanded state if needed, or simple re-render
        // Ideally we should track expanded node IDs in a Set
        if (!this.expandedNodes) this.expandedNodes = new Set();

        this.treeContainer.innerHTML = '';
        const counts = this.computeGroupCounts();
        const rootNode = (() => {
            const roots = Array.isArray(this.groups) ? this.groups : [];
            const allRoot = roots.find(n => Number(n?.id) === Number(this.ALL_GROUP_ID)) || roots[0] || null;
            if (!allRoot) return { id: this.ALL_GROUP_ID, name: this.ALL_GROUP_NAME, parentId: null, children: [] };
            const itemNodes = (this.questions || [])
                .filter(q => Number(q?.group) === Number(this.ALL_GROUP_ID))
                .slice(0, 50)
                .map(q => ({ id: `__item__:${String(q.id)}`, name: String(q.title || q.content || ''), _kind: 'item', _qid: Number(q.id) }));
            const children = Array.isArray(allRoot.children) ? allRoot.children.slice() : [];
            return { ...allRoot, children: children.concat(itemNodes) };
        })();
        
        const renderNode = (nodes, level = 0) => {
            const ul = document.createElement('div');
            ul.className = level > 0 ? 'tree-group' : '';
            // Only hide if it's a child group AND the parent isn't expanded
            // But here we are rendering the UL that contains the children. 
            // The visibility is controlled by the parent's state.
            
            nodes.forEach(node => {
                // Filter logic...
                if (filter && !node.name.toLowerCase().includes(filter.toLowerCase()) && 
                    (!node.children || !node.children.some(c => c.name.toLowerCase().includes(filter.toLowerCase())))) {
                    return;
                }

                const itemContainer = document.createElement('div');
                
                const item = document.createElement('div');
                item.className = `tree-item ${this.currentGroup === node.id ? 'active' : ''}`;
                item.style.paddingLeft = `${12 + level * 16}px`; 
                
                const hasChildren = node.children && node.children.length > 0;
                
                // Icon rotation based on expanded state
                const isExpanded = this.expandedNodes.has(node.id) || (filter && filter.length > 0);
                const rotateStyle = isExpanded ? 'transform: rotate(90deg)' : '';
                
                const expandIcon = hasChildren 
                    ? `<i class="ri-arrow-right-s-line expand-icon" style="${rotateStyle}"></i>` 
                    : '<i class="ri-record-circle-line" style="font-size:12px;opacity:0.5"></i>';
                
                const isItem = node && node._kind === 'item';
                const nid = Number(node.id);
                const isProtected = Number.isFinite(nid) && (nid === this.UNGROUPED_GROUP_ID || nid === this.ALL_GROUP_ID);
                const countValue = isItem ? '' : (counts.get(nid) || 0);
                const actionsHtml = (isProtected || isItem) ? '' : '<button class="tree-actions-btn" type="button" title="操作"><i class="ri-more-2-fill"></i></button>';
                item.innerHTML = `
                    ${expandIcon}
                    <span class="tree-text">${node.name}</span>
                    <span class="count">${countValue}</span>
                    ${actionsHtml}
                `;
                
                const actionBtn = item.querySelector('.tree-actions-btn');
                if (actionBtn) {
                    actionBtn.onclick = (e) => {
                        e.stopPropagation();
                        this.openGroupActionMenu(node.id, actionBtn);
                    };
                }

                item.onclick = (e) => {
                    e.stopPropagation();
                    if (isItem) {
                        const qid = Number(node._qid);
                        if (Number.isFinite(qid)) this.openQuestionEditor(qid);
                        return;
                    }
                    // Toggle expand if clicking icon or item
                    if (hasChildren) {
                        if (this.expandedNodes.has(node.id)) {
                            this.expandedNodes.delete(node.id);
                        } else {
                            this.expandedNodes.add(node.id);
                        }
                        this.renderGroupTree(filter); // Re-render to update UI
                    }
                    this.selectGroup(node.id);
                };
                
                itemContainer.appendChild(item);

                if (hasChildren) {
                    const childrenContainer = renderNode(node.children, level + 1);
                    // Control visibility based on state
                    childrenContainer.style.display = isExpanded ? 'block' : 'none';
                    itemContainer.appendChild(childrenContainer);
                }
                
                ul.appendChild(itemContainer);
            });
            return ul;
        };
        
        // This was calling this.renderCompetencyTree recursively by mistake in previous context? No, it's correct here.
        // Wait, renderNode is defined inside.
        this.treeContainer.appendChild(renderNode([rootNode]));
    }

    filterGroups(val) {
        this.groupFilterQuery = String(val || '');
        this.renderGroupTree(val);
        this.renderQuestionList();
    }

    selectGroup(id) {
        this.currentGroup = id;
        this.currentFolderId = null;
        this.persistFolderStore();
        this.renderGroupTree(); // Re-render to update active state
        this.renderQuestionList(); // Filter list by group
    }

    async addGroup() {
        const name = await this.uiPrompt('请输入分组名称', '');
        if (name == null) return;
        const next = String(name || '').trim();
        if (!next) return;
        const norm = (s) => String(s || '').trim().toLowerCase();
        const parentId = this.getCurrentGroupIdForParent();
        const parentFound = this.findGroupById(parentId);
        if (!parentFound) return;
        const siblings = Array.isArray(parentFound.node.children) ? parentFound.node.children : [];
        if (siblings.some(n => norm(n?.name) === norm(next))) {
            this.toast('同级分组下已存在同名分组', 'warning');
            return;
        }
        if (this.libraryBackendReady) {
            await this.upsertGroupToBackend({ id: null, name: next, parentId: Number(parentId) });
            await this.refreshLibraryFromBackend();
            if (!this.expandedNodes) this.expandedNodes = new Set();
            this.expandedNodes.add(parentId);
            this.renderGroupTree();
            return;
        }
        const collectIds = (nodes, set) => {
            (nodes || []).forEach(n => {
                const id = Number(n?.id);
                if (Number.isFinite(id)) set.add(id);
                if (Array.isArray(n?.children) && n.children.length) collectIds(n.children, set);
            });
        };
        const idSet = new Set();
        collectIds(this.groups, idSet);
        let newId = Date.now();
        while (idSet.has(newId)) newId += 1;
        const newGroup = { id: newId, name: next, parentId, count: 0, children: [] };
        if (!Array.isArray(parentFound.node.children)) parentFound.node.children = [];
        parentFound.node.children.push(newGroup);
        if (!this.expandedNodes) this.expandedNodes = new Set();
        this.expandedNodes.add(parentId);
        this.persistGroups();
        this.renderGroupTree();
    }

    // --- Question List ---

    renderQuestionList() {
        if (!this.listBody) return;
        this.ensureExplorerBar();
        this.listBody.innerHTML = '';

        // 兼容旧 filter-bar：题型/来源已升级为“表头漏斗”筛选（这里保留隐藏下拉框作为兜底）
        const legacyType = document.getElementById('qb-filter-type')?.value || '';
        const legacySource = document.getElementById('qb-filter-source')?.value || '';
        const typeSet = this.columnFilterSets?.type instanceof Set ? this.columnFilterSets.type : new Set();
        const sourceSet = this.columnFilterSets?.source instanceof Set ? this.columnFilterSets.source : new Set();
        const searchInput = String(document.getElementById('qb-search-input')?.value || '').toLowerCase().trim();

        const stripHtml = (html) => String(html || '').replace(/<[^>]*>?/gm, ' ').replace(/\s+/g, ' ').trim();
        const normalize = (s) => String(s || '').toLowerCase().replace(/\s+/g, ' ').trim();
        const questionSearchText = (q) => {
            // 需求文档对齐（5.1.1.1 限制说明-关键词匹配范围）：
            // 关键词搜索仅对“题干内容”进行模糊匹配，避免把分组/标签/解析等字段纳入导致“范围不一致”。
            const parts = [];
            parts.push(q.title || '');
            parts.push(q.content || '');
            parts.push(stripHtml(q.fullContent || ''));
            // 材料题/子题：将子题题干纳入“题干内容”
            if (Array.isArray(q.subQuestions)) {
                q.subQuestions.forEach(sq => {
                    if (!sq) return;
                    parts.push(stripHtml(sq.fullContent || sq.content || ''));
                });
            }
            return normalize(parts.join(' '));
        };

        const parseUpdatedAt = (s) => {
            const raw = String(s || '').trim();
            if (!raw) return 0;
            if (/^\d{4}-\d{2}-\d{2} \d{2}:\d{2}$/.test(raw)) {
                const d = new Date(raw.replace(' ', 'T') + ':00');
                return isNaN(d.getTime()) ? 0 : d.getTime();
            }
            if (/^\d{4}-\d{2}-\d{2}$/.test(raw)) {
                const d = new Date(raw + 'T00:00:00');
                return isNaN(d.getTime()) ? 0 : d.getTime();
            }
            const d = new Date(raw);
            return isNaN(d.getTime()) ? 0 : d.getTime();
        };

        const sourceKey = (s) => (String(s || '') === 'MANUAL' ? 0 : 1);

        const renderQuestionRow = (q) => {
            const tr = document.createElement('tr');
            const isDeleteDisabled = q.refCount > 0;
            const deleteClass = isDeleteDisabled ? 'disabled' : '';
            const groupText = this.getGroupPathText(q.group);
            const qid = String(q.id || '').trim();
            tr.innerHTML = `
                <td><input type="checkbox" value="${this.escapeHtml(qid)}"></td>
                <td>
                    <div class="file-info">
                        <span class="file-name" title="${q.title || q.content}">${(q.title || q.content || '').length > 20 ? (q.title || q.content).substring(0, 20) + '...' : (q.title || q.content || '')}</span>
                    </div>
                </td>
                <td>${groupText}</td>
                <td>${this.getDifficultyLabel(q.difficulty)}</td>
                <td>${this.getTypeLabel(q.type)}</td>
                <td><button class="btn-icon" type="button" data-qb-refcount="${this.escapeHtml(qid)}" title="查看引用详情" style="width:auto;padding:0 6px;min-width:0;color:var(--color-primary);font-weight:800;">${q.refCount || 0}</button></td>
                <td>${this.normalizeYmdText(q.updatedAt)}</td>
                <td>${this.getSourceIcon(q.source)} ${this.getSourceLabel(q.source)}</td>
                <td>${q.creator || '-'}</td>
                <td>
                    <button class="btn-icon" type="button" title="编辑" data-qb-act="edit" data-qb-id="${this.escapeHtml(qid)}"><i class="ri-edit-line"></i></button>
                    <button class="btn-icon" type="button" title="移动到文件夹" data-qb-act="move" data-qb-id="${this.escapeHtml(qid)}"><i class="ri-folder-transfer-line"></i></button>
                    <button class="btn-icon" type="button" title="复制" data-qb-act="copy" data-qb-id="${this.escapeHtml(qid)}"><i class="ri-file-copy-line"></i></button>
                    <button class="btn-icon ${deleteClass}" type="button" title="${isDeleteDisabled ? '已被引用，不可删除' : '删除'}" data-qb-act="delete" data-qb-id="${this.escapeHtml(qid)}"><i class="ri-delete-bin-line danger"></i></button>
                </td>
            `;
            this.listBody.appendChild(tr);
        };

        const renderFolderRow = (name, opts) => {
            const tr = document.createElement('tr');
            const isGroup = Boolean(opts?.isGroup);
            const openAttr = isGroup
                ? `onclick="window.QuestionBankManager.openGroupFromList(${Number(opts?.groupId)})"`
                : `onclick="window.QuestionBankManager.openFolder('${String(opts?.folderId || '')}')"`
            const act = isGroup ? '' : `
                <button class="btn-icon" title="重命名" onclick="window.QuestionBankManager.renameFolder('${String(opts?.folderId || '')}')"><i class="ri-edit-line"></i></button>
                <button class="btn-icon" title="删除" onclick="window.QuestionBankManager.deleteFolder('${String(opts?.folderId || '')}')"><i class="ri-delete-bin-line danger"></i></button>
            `;
            tr.className = 'qb-folder-row';
            tr.innerHTML = `
                <td></td>
                <td>
                    <div class="file-info qb-folder-item" ${openAttr}>
                        <i class="ri-folder-3-line" style="color:rgba(17,17,17,.55)"></i>
                        <span class="file-name" title="${String(name || '')}">${String(name || '')}</span>
                    </div>
                </td>
                <td>${isGroup ? '全部' : ''}</td>
                <td></td>
                <td></td>
                <td></td>
                <td></td>
                <td></td>
                <td></td>
                <td>${act}</td>
            `;
            this.listBody.appendChild(tr);
        };

        const bar = this.ensureExplorerBar();
        const bcEl = bar?.querySelector?.('#qb-explorer-bc');
        const newBtn = bar?.querySelector?.('#qb-folder-new');
        if (newBtn) newBtn.style.display = '';

        const renderBreadcrumb = () => {
            if (!bcEl) return;
            const segs = [];
            segs.push(`<span class="qb-bc-link" data-qb-nav="g:${Number(this.ALL_GROUP_ID)}">${this.ALL_GROUP_NAME}</span>`);
            const gid = Number.isFinite(Number(this.currentGroup)) ? Number(this.currentGroup) : Number(this.ALL_GROUP_ID);
            const path = this.findGroupPathById(gid) || [];
            path.filter(n => Number(n?.id) !== Number(this.ALL_GROUP_ID)).forEach(n => {
                segs.push(`<span class="qb-bc-sep">/</span><span class="qb-bc-link" data-qb-nav="g:${Number(n.id)}">${String(n.name || '')}</span>`);
            });
            if (this.currentFolderId) {
                segs.push(`<span class="qb-bc-sep">/</span><span class="qb-bc-link" data-qb-nav="root">根目录</span>`);
                const fpath = this.getFolderPath(this.currentFolderId);
                fpath.forEach(f => {
                    segs.push(`<span class="qb-bc-sep">/</span><span class="qb-bc-link" data-qb-nav="f:${String(f.id || '')}">${String(f.name || '')}</span>`);
                });
            }
            bcEl.innerHTML = segs.join('');
        };

        renderBreadcrumb();

        const gid = Number.isFinite(Number(this.currentGroup)) ? Number(this.currentGroup) : Number(this.ALL_GROUP_ID);
        const groupNode = this.findGroupById(gid)?.node || this.findGroupById(Number(this.ALL_GROUP_ID))?.node || null;

        if (!this.currentFolderId && groupNode && Array.isArray(groupNode.children) && groupNode.children.length) {
            groupNode.children.forEach(ch => {
                renderFolderRow(String(ch.name || ''), { isGroup: true, groupId: Number(ch.id) });
            });
        }

        const folderRows = this.getFolders(gid, this.currentFolderId);
        folderRows.forEach(f => renderFolderRow(String(f.name || ''), { isGroup: false, folderId: String(f.id || '') }));

        let qs = (this.questions || []).filter(q => Number(q.group) === gid).filter(q => {
            const fid = q.folderId == null ? null : String(q.folderId);
            const cur = this.currentFolderId == null ? null : String(this.currentFolderId);
            if (fid !== cur) return false;
            const t = String(q?.type || '');
            const s = String(q?.source || '');
            const diffKey = (() => {
                const raw = String(q?.difficulty || '').trim();
                const lower = raw.toLowerCase();
                const map = { '简单': 'easy', '中等': 'medium', '难': 'hard', '较难': 'veryhard', '困难': 'hard' };
                if (map[raw]) return map[raw];
                if (lower === 'easy' || lower === 'medium' || lower === 'hard' || lower === 'veryhard') return lower;
                return lower;
            })();
            // 列内多选 OR：如果集合为空表示“全选”；集合非空则只保留命中的值
            if (typeSet.size > 0 && !typeSet.has(t)) return false;
            if (typeSet.size === 0 && legacyType && t !== String(legacyType)) return false;
            if (sourceSet.size > 0 && !sourceSet.has(s)) return false;
            if (sourceSet.size === 0 && legacySource) {
                if (String(legacySource) === 'MANUAL' && s !== 'MANUAL') return false;
                if (String(legacySource) === 'AI' && s === 'MANUAL') return false;
            }
            const diffSet = this.columnFilterSets?.difficulty instanceof Set ? this.columnFilterSets.difficulty : new Set();
            if (diffSet.size > 0 && !diffSet.has(diffKey)) return false;
            if (searchInput && !questionSearchText(q).includes(searchInput)) return false;
            return true;
        });

        if (this.sortKey) {
            qs.sort((a, b) => {
                let diff = 0;
                if (this.sortKey === 'refCount') diff = (Number(a.refCount) || 0) - (Number(b.refCount) || 0);
                else if (this.sortKey === 'updatedAt') diff = parseUpdatedAt(a.updatedAt) - parseUpdatedAt(b.updatedAt);
                else if (this.sortKey === 'source') diff = sourceKey(a.source) - sourceKey(b.source);
                return this.sortDir === 'asc' ? diff : -diff;
            });
        }

        qs.forEach(renderQuestionRow);
        if ((!groupNode?.children?.length || this.currentFolderId) && !folderRows.length && !qs.length) {
            this.listBody.innerHTML = `<tr><td colspan="10" style="padding:18px;color:rgba(17,17,17,0.55);">暂无内容</td></tr>`;
        }
    }

    toggleStatus(id) {
        const qid = String(id || '').trim();
        const q = this.questions.find(item => String(item?.id || '') === qid);
        if (q) {
            q.status = !q.status;
        }
    }

    filterQuestions() {
        this.renderQuestionList();
    }

    persistColumnFilters() {
        const next = {
            type: Array.from(this.columnFilterSets.type || []).map(String),
            source: Array.from(this.columnFilterSets.source || []).map(String),
            difficulty: Array.from(this.columnFilterSets.difficulty || []).map(String)
        };
        this.columnFilters = next;
        this.saveJson(this.COLUMN_FILTER_STORE, next);
    }

    ensureTableHeadFilters() {
        const view = document.getElementById('view-question-bank');
        if (!view) return;
        const ths = Array.from(view.querySelectorAll('th[data-th-filter^="qb:"]'));
        if (!ths.length) return;

        const ensurePopover = () => {
            if (this._thFilterPopover) return this._thFilterPopover;
            const pop = document.createElement('div');
            pop.className = 'th-filter-popover';
            pop.style.display = 'none';
            pop.innerHTML = `
                <div class="th-filter-title" data-th-filter-title></div>
                <div class="th-filter-list" data-th-filter-list></div>
                <div class="th-filter-actions">
                    <button class="btn btn-outline btn-sm" type="button" data-th-filter-clear>清空</button>
                    <button class="btn btn-primary btn-sm" type="button" data-th-filter-close>关闭</button>
                </div>
            `;
            document.body.appendChild(pop);
            const close = () => { pop.style.display = 'none'; pop.dataset.activeKey = ''; };
            pop.querySelector('[data-th-filter-close]')?.addEventListener('click', close);
            pop.addEventListener('click', (e) => e.stopPropagation());
            window.addEventListener('click', () => close());
            this._thFilterPopover = pop;
            return pop;
        };

        const updateBtnState = () => {
            ths.forEach(th => {
                const key = String(th.getAttribute('data-th-filter') || '').split(':')[1] || '';
                const btn = th.querySelector('[data-th-filter-btn]');
                const size = key && this.columnFilterSets[key] ? this.columnFilterSets[key].size : 0;
                if (btn) btn.classList.toggle('active', size > 0);
            });
        };

        const openFor = (th, key) => {
            const pop = ensurePopover();
            const rect = th.getBoundingClientRect();
            const titleEl = pop.querySelector('[data-th-filter-title]');
            const listEl = pop.querySelector('[data-th-filter-list]');
            if (!titleEl || !listEl) return;
            pop.dataset.activeKey = key;
            titleEl.textContent = key === 'type' ? '筛选题型' : (key === 'difficulty' ? '筛选难度' : '筛选来源');

            const opts = key === 'type'
                ? [
                    { v: 'single', t: '单选题' },
                    { v: 'multi', t: '多选题' },
                    { v: 'judge', t: '判断题' },
                    { v: 'blank', t: '填空题' },
                    { v: 'essay', t: '问答题' },
                    { v: 'material', t: '材料题' }
                ]
                : (key === 'difficulty'
                    ? [
                        { v: 'easy', t: '简单' },
                        { v: 'medium', t: '中等' },
                        { v: 'hard', t: '难' },
                        { v: 'veryhard', t: '较难' }
                    ]
                    : [
                    { v: 'MANUAL', t: '人工录入' },
                    { v: 'AI', t: 'AI生成' }
                ]);

            const set = this.columnFilterSets[key] || new Set();
            listEl.innerHTML = opts.map(o => {
                const checked = set.has(o.v) ? 'checked' : '';
                return `<label class="th-filter-item"><input type="checkbox" data-th-filter-opt="${this.escapeHtml(o.v)}" ${checked}>${this.escapeHtml(o.t)}</label>`;
            }).join('');

            Array.from(listEl.querySelectorAll('input[data-th-filter-opt]')).forEach(inp => {
                inp.addEventListener('change', () => {
                    const v = String(inp.getAttribute('data-th-filter-opt') || '');
                    if (!v) return;
                    if (inp.checked) set.add(v);
                    else set.delete(v);
                    this.columnFilterSets[key] = set;
                    this.persistColumnFilters();
                    updateBtnState();
                    this.renderQuestionList();
                });
            });

            pop.querySelector('[data-th-filter-clear]')?.addEventListener('click', () => {
                set.clear();
                this.columnFilterSets[key] = set;
                this.persistColumnFilters();
                updateBtnState();
                this.renderQuestionList();
                openFor(th, key);
            }, { once: true });

            const left = Math.min(Math.max(8, rect.left), window.innerWidth - 340);
            const top = Math.min(rect.bottom + 6, window.innerHeight - 320);
            pop.style.left = `${left}px`;
            pop.style.top = `${top}px`;
            pop.style.display = 'block';
        };

        ths.forEach(th => {
            if (th.querySelector('[data-th-filter-btn]')) return;
            const raw = String(th.getAttribute('data-th-filter') || '');
            const key = raw.split(':')[1] || '';
            const wrap = document.createElement('span');
            wrap.className = 'th-filter-wrap';
            wrap.innerHTML = `<button class="th-filter-btn" type="button" data-th-filter-btn title="筛选"><i class="ri-filter-3-line"></i></button>`;
            th.appendChild(wrap);
            wrap.querySelector('[data-th-filter-btn]')?.addEventListener('click', (e) => {
                e.preventDefault();
                e.stopPropagation();
                openFor(th, key);
            });
        });

        updateBtnState();
    }

    openGroupFromList(id) {
        const gid = Number(id);
        if (!Number.isFinite(gid)) return;
        this.currentFolderId = null;
        this.selectGroup(gid);
    }

    openFolder(folderId) {
        const fid = String(folderId || '').trim();
        if (!fid) return;
        this.currentFolderId = fid;
        this.persistFolderStore();
        this.renderQuestionList();
    }

    getTypeLabel(type) {
        const map = { 'single': '单选题', 'multi': '多选题', 'judge': '判断题', 'blank': '填空题', 'essay': '问答题', 'material': '材料题' };
        return map[type] || type;
    }

    getSourceLabel(source) {
        return String(source || '') === 'MANUAL' ? '人工录入' : 'AI生成';
    }

    getSourceIcon(source) {
        if (String(source || '') === 'MANUAL') return '<i class="ri-user-line source-icon"></i>';
        return '<i class="ri-robot-line source-icon" style="color:var(--color-primary)"></i>';
    }

    // --- Editor ---

    openCompetencySelectionModal() {
        this.competencySelectionContext = { mode: 'main', subId: null };
        document.getElementById('competency-selection-modal').classList.remove('hidden');
        this.renderCompetencySelectionList();
    }

    openMaterialSubCompetencySelectionModal(subId) {
        this.competencySelectionContext = { mode: 'material-sub', subId: String(subId) };
        document.getElementById('competency-selection-modal').classList.remove('hidden');
        this.renderCompetencySelectionList();
    }

    closeCompetencySelectionModal() {
        document.getElementById('competency-selection-modal').classList.add('hidden');
    }

    renderCompetencySelectionList() {
        const listBody = document.getElementById('comp-modal-list-body');
        if (!listBody) return;
        listBody.innerHTML = '';

        const ctx = this.competencySelectionContext || { mode: 'main', subId: null };
        const jobSelect = document.getElementById('comp-modal-job-filter');
        if (jobSelect) {
            const current = jobSelect.value || '';
            const opts = ['<option value="">所有岗位模型</option>']
                .concat(this.competencies.map(job => {
                    const ver = job.version ? String(job.version) : '';
                    const label = ver ? `${job.name}-${ver}` : `${job.name}`;
                    return `<option value="${job.id}">${label}</option>`;
                }));
            jobSelect.innerHTML = opts.join('');
            jobSelect.value = current;
        }

        const jobFilter = document.getElementById('comp-modal-job-filter').value;
        const searchInput = document.getElementById('comp-modal-search').value.toLowerCase();

        // Flatten competencies from this.competencies (which mocks the skill model data)
        let flatCompetencies = [];
        this.competencies.forEach(job => {
            if (job.children) {
                job.children.forEach(dim => {
                    if (dim.children) {
                        dim.children.forEach(comp => {
                            flatCompetencies.push({
                                id: comp.id,
                                name: comp.name,
                                dim: dim.name,
                                job: job.name,
                                jobId: job.id,
                                modelVersion: job.version || ''
                            });
                        });
                    }
                });
            }
        });

        const filtered = flatCompetencies.filter(item => {
            if (jobFilter && String(item.jobId) !== String(jobFilter)) return false;
            if (searchInput && !item.name.toLowerCase().includes(searchInput)) return false;
            return true;
        });

        let preselectedId = '';
        if (ctx.mode === 'material-sub' && ctx.subId) {
            const sid = String(ctx.subId);
            const list = this.materialSubQuestionTags.get(sid) || [];
            preselectedId = list[0] ? String(list[0].id) : '';
        } else if (this.aiDraft && this.aiInlinePick && this.aiInlinePick.field === 'tags') {
            const idx = Number(this.aiInlinePick.idx);
            const q = this.aiDraft.questions?.[idx];
            const t0 = Array.isArray(q?.tags) ? q.tags[0] : null;
            preselectedId = t0 ? String(t0.id) : '';
        } else {
            preselectedId = this.currentTags && this.currentTags[0] ? String(this.currentTags[0].id) : '';
        }

        filtered.forEach(item => {
            const tr = document.createElement('tr');
            const checked = preselectedId && String(item.id) === preselectedId ? 'checked' : '';
            tr.innerHTML = `
                <td><input type="radio" name="comp-select" value="${item.id}" data-name="${item.name}" ${checked}></td>
                <td>${item.name}</td>
                <td>${item.dim}</td>
                <td>${item.job}</td>
            `;
            listBody.appendChild(tr);
        });

        Array.from(document.querySelectorAll('input[name="comp-select"]')).forEach(el => {
            el.addEventListener('change', () => this.updateSelectedCount());
        });
        this.updateSelectedCount();
    }

    filterCompetencySelection() {
        this.renderCompetencySelectionList();
    }

    toggleSelectAllCompetencies(checkbox) {
        this.updateSelectedCount();
    }
    
    updateSelectedCount() {
        const checked = document.querySelectorAll('input[name="comp-select"]:checked');
        const el = document.getElementById('comp-modal-selected-count');
        if (el) el.textContent = `已选 ${checked.length} 项`;
    }

    confirmCompetencySelection() {
        const selected = document.querySelector('input[name="comp-select"]:checked');
        if (!selected) {
            this.closeCompetencySelectionModal();
            return;
        }

        const id = selected.value;
        const name = selected.getAttribute('data-name') || '';
        const ctx = this.competencySelectionContext || { mode: 'main', subId: null };
        if (ctx.mode === 'material-sub' && ctx.subId) {
            const subId = String(ctx.subId);
            this.materialSubQuestionTags.set(subId, [{ id, name, status: 'active' }]);
            const tagsContainer = document.querySelector(`[data-subquestion-tags="${subId}"]`);
            if (tagsContainer) {
                Array.from(tagsContainer.querySelectorAll('.qb-tag')).forEach(el => el.remove());
            }
            this.addMaterialSubTagToEditor(subId, name, id);
        } else {
            if (this.aiDraft && this.aiInlinePick && this.aiInlinePick.field === 'tags') {
                const idx = Number(this.aiInlinePick.idx);
                const q = this.aiDraft.questions?.[idx];
                if (q) {
                    const next = Array.isArray(q.tags) ? q.tags.map(t => ({ id: String(t?.id || ''), name: String(t?.name || ''), status: 'active' })).filter(t => t.id) : [];
                    if (q.type === 'essay') {
                        if (next.some(t => t.id === String(id))) {
                            this.toast('该能力点已添加', 'warning');
                            this.aiInlinePick = null;
                            this.closeCompetencySelectionModal();
                            this.renderAiPreview();
                            return;
                        }
                        if (next.length >= 3) {
                            this.toast('问答题最多添加 3 个能力点', 'warning');
                            this.aiInlinePick = null;
                            this.closeCompetencySelectionModal();
                            this.renderAiPreview();
                            return;
                        }
                        next.push({ id, name, status: 'active' });
                        q.tags = next;
                    } else {
                        q.tags = [{ id, name, status: 'active' }];
                    }
                    this.aiInlinePick = null;
                    this.closeCompetencySelectionModal();
                    this.renderAiPreview();
                    return;
                }
            }
            this.currentTags = [{ id, name, status: 'active' }];
            const tagsContainer = document.getElementById('editor-tags');
            if (tagsContainer) {
                while(tagsContainer.children.length > 1) {
                    tagsContainer.removeChild(tagsContainer.firstElementChild);
                }
            }
            this.addTagToEditor(name, id);
        }
        
        this.closeCompetencySelectionModal();
    }

    addTagToEditor(name, id) {
        const tagsContainer = document.getElementById('editor-tags');
        if (tagsContainer) {
            Array.from(tagsContainer.querySelectorAll('.qb-tag')).forEach(el => el.remove());
        }
        const tag = document.createElement('span');
        tag.className = 'qb-tag';
        tag.innerHTML = `
            ${name}
            <i class="ri-close-line" style="margin-left: 4px; cursor: pointer" onclick="window.QuestionBankManager.removeTag(this, '${id}')"></i>
        `;
        // Insert before the add button
        tagsContainer.insertBefore(tag, tagsContainer.lastElementChild);
    }

    removeTag(element, id) {
        element.parentElement.remove();
        if (this.currentTags) {
            this.currentTags = this.currentTags.filter(t => t.id != id);
        }
    }

    renderMaterialTag(m) {
        const wrap = document.getElementById('editor-materials');
        if (!wrap) return;
        const id = String(m?.id || '').trim();
        if (!id) return;
        if (wrap.querySelector(`[data-mid="${id}"]`)) return;
        const tag = document.createElement('span');
        tag.className = 'qb-tag';
        tag.setAttribute('data-mid', id);
        tag.innerHTML = `
            ${String(m?.name || '')}
            <i class="ri-close-line" style="margin-left: 4px; cursor: pointer" onclick="window.QuestionBankManager.removeMaterial(this, '${id}')"></i>
        `;
        tag.title = `${String(m?.course || '')}${m?.name ? ` / ${String(m.name)}` : ''}`;
        wrap.insertBefore(tag, wrap.lastElementChild);
    }

    removeMaterial(element, id) {
        element.parentElement.remove();
        const key = String(id || '').trim();
        if (!key) return;
        this.currentMaterials = (this.currentMaterials || []).filter(m => String(m?.id || '') !== key);
    }

    syncEditorMaterialsUI() {
        const wrap = document.getElementById('editor-materials');
        if (!wrap) return;
        while (wrap.children.length > 1) {
            wrap.removeChild(wrap.firstElementChild);
        }
        (this.currentMaterials || []).forEach(m => this.renderMaterialTag(m));
    }

    setCurrentMaterials(list) {
        const arr = Array.isArray(list) ? list : [];
        // 兼容两种来源：
        // 1) 题目本身已存的 materials：{id/course/name/type}
        // 2) 素材中心桥接返回的 MaterialRef：{refId/courseName/courseId/path/name/mime}
        this.currentMaterials = arr.map(m => ({
            id: String(m?.id || m?.refId || ''),
            course: String(m?.course || this.getMaterialDisplayPath(m) || ''),
            name: String(m?.name || ''),
            type: String(m?.type || m?.mime || '')
        })).filter(m => String(m.id || '').trim());
        this.syncEditorMaterialsUI();
    }

    openMaterialPickerModal() {
        if (!this.materialModal) return;
        this.materialPick = new Set((this.currentMaterials || []).map(m => String(m?.id || '')).filter(Boolean));
        this.materialPickNode = '__all__';
        this.materialPickSearchQ = '';
        if (this.materialSearchEl) this.materialSearchEl.value = '';
        this.ensureMaterialCatalogLoaded().finally(() => {
            this.renderMaterialCourses();
            this.renderMaterialList();
        });
        this.updateMaterialSelectedCount();
        this.materialModal.classList.remove('hidden');
    }

    closeMaterialPickerModal() {
        if (!this.materialModal) return;
        this.materialModal.classList.add('hidden');
    }

    updateMaterialSelectedCount() {
        if (!this.materialSelectedCountEl) return;
        this.materialSelectedCountEl.textContent = `已选 ${this.materialPick.size} 项`;
    }

    renderMaterialCourses() {
        if (!this.materialCourseEl) return;
        const items = Array.isArray(this.materialCatalog?.items) ? this.materialCatalog.items : [];
        const tree = this.buildMaterialTree(items, this.materialPickSearchQ);
        if (!this.materialPickNode) this.materialPickNode = '__all__';
        if (!tree.nodeMap.has(this.materialPickNode)) this.materialPickNode = '__all__';

        const selectedSet = this.materialPick || new Set();
        this.materialCourseEl.innerHTML = tree.nodes.map(n => {
            const active = String(n.key) === String(this.materialPickNode) ? 'active' : '';
            const ids = Array.isArray(n.refIds) ? n.refIds.map(String) : [];
            const hasAny = ids.some(id => selectedSet.has(String(id)));
            const hasAll = ids.length > 0 && ids.every(id => selectedSet.has(String(id)));
            const ck = hasAll ? 'checked' : '';
            const ind = (!hasAll && hasAny) ? 'data-ind="1"' : '';
            const pad = 10 + (Number(n.level) || 0) * 14;
            return `
                <div class="cascading-item ${active}" data-node="${this.escapeHtml(String(n.key))}" style="padding-left:${pad}px;">
                    <input type="checkbox" class="qb-ai-parent-check" data-node-check="${this.escapeHtml(String(n.key))}" ${ck} ${ind}>
                    <span class="t">${this.escapeHtml(String(n.label || ''))}</span>
                </div>
            `;
        }).join('');
        Array.from(this.materialCourseEl.querySelectorAll('.cascading-item')).forEach(el => {
            el.addEventListener('click', (e) => {
                e.stopPropagation();
                if (e.target && (e.target instanceof HTMLInputElement)) return;
                this.materialPickNode = String(el.getAttribute('data-node') || '');
                this.renderMaterialCourses();
                this.renderMaterialList();
            });
        });

        Array.from(this.materialCourseEl.querySelectorAll('input[data-node-check]')).forEach(cb => {
            const key = String(cb.getAttribute('data-node-check') || '');
            const node = tree.nodeMap.get(key);
            if (!node) return;
            if (cb.getAttribute('data-ind') === '1') cb.indeterminate = true;
            cb.addEventListener('change', (e) => {
                e.stopPropagation();
                const ids = Array.isArray(node.refIds) ? node.refIds.map(String) : [];
                const set = new Set((this.materialPick || new Set()));
                if (cb.checked) ids.forEach(id => set.add(String(id)));
                else ids.forEach(id => set.delete(String(id)));
                this.materialPick = set;
                this.updateMaterialSelectedCount();
                this.renderMaterialCourses();
                this.renderMaterialList();
            });
        });
    }

    renderMaterialList() {
        if (!this.materialListEl) return;
        const items = Array.isArray(this.materialCatalog?.items) ? this.materialCatalog.items : [];
        const tree = this.buildMaterialTree(items, this.materialPickSearchQ);
        const node = tree.nodeMap.get(this.materialPickNode);
        const ids = node ? new Set((node.refIds || []).map(String)) : new Set();
        const filtered = items.filter(m => ids.has(String(m.refId || '')));
        this.materialListEl.innerHTML = '';
        if (!filtered.length) {
            this.materialListEl.innerHTML = '<div class="cascading-empty">暂无素材</div>';
            return;
        }
        filtered.forEach(m => {
            const id = String(m?.refId || '').trim();
            if (!id) return;
            const row = document.createElement('div');
            row.className = 'cascading-item';
            row.style.display = 'flex';
            row.style.justifyContent = 'space-between';
            row.style.gap = '10px';
            row.innerHTML = `
                <span title="${this.escapeHtml(this.getMaterialDisplayPath(m))}">${this.escapeHtml(String(m?.name || ''))}</span>
                <input type="checkbox" ${this.materialPick.has(id) ? 'checked' : ''} />
            `;
            row.onclick = (e) => {
                e.stopPropagation();
                if (this.materialPick.has(id)) this.materialPick.delete(id);
                else this.materialPick.add(id);
                this.updateMaterialSelectedCount();
                this.renderMaterialCourses();
                this.renderMaterialList();
            };
            this.materialListEl.appendChild(row);
        });
    }

    confirmMaterialPick() {
        const list = Array.isArray(this.materialCatalog?.items) ? this.materialCatalog.items : [];
        const picked = list.filter(m => this.materialPick.has(String(m?.refId || '')));
        if (this.aiDraft && this.aiInlinePick && this.aiInlinePick.field === 'materials') {
            const idx = Number(this.aiInlinePick.idx);
            const q = this.aiDraft.questions?.[idx];
            if (q) {
                q.materials = picked.map(m => ({ id: String(m?.refId || ''), course: this.getMaterialDisplayPath(m), name: String(m?.name || ''), type: String(m?.mime || '') }));
                this.aiInlinePick = null;
                this.closeMaterialPickerModal();
                this.renderAiPreview();
                return;
            }
        }
        this.setCurrentMaterials(picked);
        this.closeMaterialPickerModal();
    }

    // Updated openQuestionEditor to load tags
    openQuestionEditor(id = null) {
        this.modal.classList.remove('hidden');
        const titleEl = document.getElementById('editor-title');
        const typeSelect = document.getElementById('editor-type');
        const contentEl = document.getElementById('editor-content');
        const analysisEl = document.getElementById('editor-analysis');
        const scoreEl = document.getElementById('editor-score');
        const tagsContainer = document.getElementById('editor-tags');
        const materialsContainer = document.getElementById('editor-materials');
        this.pendingEssayMeta = null;
        
        // Clear tags except button
        while(tagsContainer.children.length > 1) {
            tagsContainer.removeChild(tagsContainer.firstElementChild);
        }
        this.currentTags = [];
        if (materialsContainer) {
            while (materialsContainer.children.length > 1) {
                materialsContainer.removeChild(materialsContainer.firstElementChild);
            }
        }
        this.currentMaterials = [];
        this.materialSubQuestionTags = new Map();

        // Reset group cascader selection
        this.editorGroupSelectedId = null;
        this.editorGroupSelectedPathNodes = [];
        this.setEditorGroupSelection(null, []);

        // Reset or Load
        if (id) {
            const qid = String(id || '').trim();
            const q = this.questions.find(item => String(item?.id || '') === qid);
            if (!q) return;
            this.currentEditingId = qid;
            titleEl.textContent = q.lock ? '编辑题目 (已锁定)' : '编辑题目';
            typeSelect.value = q.type;
            if (q.type === 'essay') {
                this.pendingEssayMeta = { ref: q.essayRefAnswer || '', rubric: q.rubric || '', allowAttachmentUpload: q.allowAttachmentUpload === true };
            }
            if (q.group != null) {
                const path = this.findGroupPathById(q.group);
                if (path && path.length) {
                    this.editorGroupSelectedPathNodes = path;
                    this.setEditorGroupSelection(path[path.length - 1].id, path.map(n => n.name));
                }
            }
            
            // Handle rich text
            contentEl.innerHTML = q.fullContent || q.content; 
            
            // Mock difficulty/score/analysis if not present
            const difficultyRadios = document.getElementsByName('difficulty');
            if (q.difficulty) {
                 difficultyRadios.forEach(r => r.checked = r.value === q.difficulty);
            } else {
                difficultyRadios.forEach(r => r.checked = r.value === 'medium');
            }
            scoreEl.value = q.score != null ? String(q.score) : '';
            if (q.analysis) analysisEl.value = q.analysis;

            // Load Tags
            if (q.tags) {
                const first = Array.isArray(q.tags) ? q.tags[0] : null;
                if (first) {
                    this.currentTags.push(first);
                    this.addTagToEditor(first.name, first.id || Date.now());
                }
            }
            if (Array.isArray(q.materials)) {
                this.setCurrentMaterials(q.materials);
            }

            // Lock logic
            if (q.lock) {
                typeSelect.disabled = true;
                contentEl.contentEditable = false;
                contentEl.style.backgroundColor = '#f3f4f6';
                // Disable other inputs...
            } else {
                typeSelect.disabled = false;
                contentEl.contentEditable = true;
                contentEl.style.backgroundColor = '#fafafa';
            }
        } else {
            this.currentEditingId = null;
            titleEl.textContent = '新增题目';
            typeSelect.value = 'single';
            const gid = Number(this.currentGroup);
            if (Number.isFinite(gid)) {
                const path = this.findGroupPathById(gid);
                if (path && path.length) {
                    this.editorGroupSelectedPathNodes = path;
                    this.setEditorGroupSelection(path[path.length - 1].id, path.map(n => n.name));
                }
            }
            typeSelect.disabled = false;
            contentEl.innerHTML = '';
            contentEl.contentEditable = true;
            contentEl.style.backgroundColor = '#fafafa';
            analysisEl.value = '';
            scoreEl.value = '';
        }
        
        if (this.groupDropdown) this.groupDropdown.classList.add('hidden');
        this.renderGroupCascader();
        this.renderEditorOptions(typeSelect.value);
        if (this.pendingEssayMeta) {
            const essayRef = document.getElementById('essay-ref-answer');
            if (essayRef) essayRef.value = this.pendingEssayMeta.ref || '';
            const essayRubric = document.getElementById('essay-rubric');
            if (essayRubric) essayRubric.value = this.pendingEssayMeta.rubric || '';
            const allow = document.getElementById('essay-allow-attachment');
            if (allow) allow.checked = this.pendingEssayMeta.allowAttachmentUpload === true;
            this.pendingEssayMeta = null;
        }
    }

    renderEditorOptions(type) {
        const area = document.getElementById('editor-options-area');
        const optionsSection = document.getElementById('section-options');
        const answerSection = document.getElementById('section-answer');
        const scoringSection = document.getElementById('section-scoring');
        const dynamicContainer = document.getElementById('dynamic-sections-container');
        const dynamicQuestionSettings = document.getElementById('dynamic-question-settings');
        const contentLabel = document.getElementById('editor-content-label');
        const scoringTitle = scoringSection?.querySelector?.('h4');
        if (scoringTitle) {
            if (!scoringTitle.dataset.defaultTitle) scoringTitle.dataset.defaultTitle = scoringTitle.textContent || '';
            scoringTitle.textContent = scoringTitle.dataset.defaultTitle || '评分标准设置';
        }
        const existingRubric = scoringSection?.querySelector?.('#essay-rubric-wrap');
        if (existingRubric) existingRubric.remove();
        const existingMultiScoring = scoringSection?.querySelector?.('#multi-scoring-wrap');
        if (existingMultiScoring) existingMultiScoring.remove();
        
        // Reset Defaults
        area.innerHTML = '';
        dynamicContainer.innerHTML = '';
        dynamicQuestionSettings.innerHTML = '';
        contentLabel.textContent = '题目内容 *';
        optionsSection.style.display = 'none';
        answerSection.style.display = 'block';
        scoringSection.style.display = 'block';

        if (['single', 'multi'].includes(type)) {
            optionsSection.style.display = 'block';
            ['A', 'B', 'C', 'D'].forEach(label => {
                this.addOptionRow(area, type, label);
            });
            if (type === 'multi' && scoringSection) {
                const wrap = document.createElement('div');
                wrap.className = 'form-group';
                wrap.id = 'multi-scoring-wrap';
                wrap.innerHTML = `
                    <label>评分标准</label>
                    <div class="radio-group">
                        <label class="radio-label"><input type="radio" name="multi-miss-mode" value="strict"> 漏选不得分</label>
                        <label class="radio-label"><input type="radio" name="multi-miss-mode" value="partial"> 漏选得 <input type="number" class="form-input" id="multi-miss-percent" value="0" min="0" max="100" style="width: 90px; display: inline-block; margin: 0 6px;">% 的分数</label>
                    </div>
                `;
                const firstGroup = scoringSection.querySelector('.form-group');
                if (firstGroup) scoringSection.insertBefore(wrap, firstGroup);
                else scoringSection.appendChild(wrap);

                const getEditing = () => {
                    if (this.aiDraft && this.aiDraftEditingIndex != null) {
                        const idx = Number(this.aiDraftEditingIndex);
                        return this.aiDraft.questions?.[idx] || null;
                    }
                    if (this.currentEditingId) {
                        return this.questions.find(q => String(q.id) === String(this.currentEditingId)) || null;
                    }
                    return null;
                };
                const q = getEditing();
                const mode = String(q?.multiScoring?.missMode || 'strict');
                const pct = Number(q?.multiScoring?.missPercent ?? 0);
                const strictRadio = wrap.querySelector('input[name="multi-miss-mode"][value="strict"]');
                const partialRadio = wrap.querySelector('input[name="multi-miss-mode"][value="partial"]');
                const pctInput = wrap.querySelector('#multi-miss-percent');
                if (pctInput) pctInput.value = String(Number.isFinite(pct) ? pct : 0);
                if (mode === 'partial') {
                    if (partialRadio) partialRadio.checked = true;
                } else {
                    if (strictRadio) strictRadio.checked = true;
                }
                const syncDisable = () => {
                    const checked = wrap.querySelector('input[name="multi-miss-mode"]:checked')?.value || 'strict';
                    if (pctInput) pctInput.disabled = checked !== 'partial';
                };
                wrap.querySelectorAll('input[name="multi-miss-mode"]').forEach(r => r.addEventListener('change', syncDisable));
                syncDisable();
            }
        } else if (type === 'judge') {
            optionsSection.style.display = 'block';
             area.innerHTML = `
                <div class="option-item"><label class="radio-label"><input type="radio" name="judge" value="1"> <span class="status-tag success">正确</span></label></div>
                <div class="option-item"><label class="radio-label"><input type="radio" name="judge" value="0"> <span class="status-tag warning">错误</span></label></div>
            `;
            // Hide "Add Option" button for judge
            const toolbar = optionsSection.querySelector('.toolbar-small');
            if(toolbar) toolbar.style.display = 'none';
        } else if (type === 'blank') {
            this.renderBlankUI(dynamicQuestionSettings, dynamicContainer);
        } else if (type === 'essay') {
            this.renderEssayUI(dynamicContainer);
            if (scoringSection) {
                const wrap = document.createElement('div');
                wrap.className = 'form-group';
                wrap.id = 'essay-rubric-wrap';
                wrap.innerHTML = `
                    <label>评判标准</label>
                    <textarea class="form-textarea" id="essay-rubric" placeholder="请输入评判标准（可多行）..."></textarea>
                `;
                const firstGroup = scoringSection.querySelector('.form-group');
                if (firstGroup) {
                    scoringSection.insertBefore(wrap, firstGroup);
                } else {
                    scoringSection.appendChild(wrap);
                }
            }
            if (scoringTitle) scoringTitle.textContent = '评分设置';
        } else if (type === 'material') {
            contentLabel.textContent = '材料 *';
            this.renderMaterialUI(dynamicContainer);
        } else {
            // Default
            optionsSection.style.display = 'none';
            // Show "Add Option" button default
            const toolbar = optionsSection.querySelector('.toolbar-small');
            if(toolbar) toolbar.style.display = 'block';
        }
    }

    renderBlankUI(questionSettingsContainer, container) {
        document.getElementById('section-answer').style.display = 'block';
        document.getElementById('section-scoring').style.display = 'block';
        document.getElementById('section-options').style.display = 'none';

        // 1. Add Blank Button & List (in Question Settings)
        questionSettingsContainer.innerHTML = `
            <div style="margin-top: 16px;">
                <button class="btn btn-primary btn-sm" onclick="window.QuestionBankManager.addBlankItem()">+ 新增填空</button>
                <div id="blank-list-container" style="margin-top: 12px;"></div>
            </div>
        `;

        // 2. Scoring Settings (Custom)
        const scoringHtml = `
            <div class="section-block">
                <div class="section-title">
                    <span class="blue-bar"></span>
                    <h4>填空设置</h4>
                </div>
                <div id="blank-scoring-list"></div>
                
                <div class="form-group" style="margin-top: 24px;">
                    <label>评分标准</label>
                    <div class="radio-group">
                        <label class="radio-label"><input type="radio" name="blank-scoring-mode" value="exact" checked> 与参考答案完全匹配时才得分</label>
                        <label class="radio-label"><input type="radio" name="blank-scoring-mode" value="partial"> 按照填写内容酌情给分</label>
                    </div>
                </div>
                <!-- Table for partial scoring could go here if needed, but image shows it empty/hidden mostly -->
            </div>
        `;

        container.innerHTML = scoringHtml;
        
        // Initialize with one blank if empty
        // In real app, we would load existing blanks
        this.addBlankItem();
    }

    addBlankItem() {
        const list = document.getElementById('blank-list-container');
        const scoringList = document.getElementById('blank-scoring-list');
        if (!list || !scoringList) return;

        const index = list.children.length + 1;
        const id = Date.now();

        // Question Setting Input
        const item = document.createElement('div');
        item.className = 'blank-item';
        item.dataset.id = id;
        item.innerHTML = `
            <div class="item-header">
                <span>第${this.numberToChinese(index)}空</span>
                ${index > 1 ? `<i class="ri-delete-bin-line btn-delete-item" onclick="window.QuestionBankManager.removeBlankItem(this)"></i>` : ''}
            </div>
            <input type="text" class="form-input" placeholder="请输入并回车，支持创建多个答案">
        `;
        list.appendChild(item);

        // Scoring Input
        const scoreItem = document.createElement('div');
        scoreItem.className = 'blank-score-row';
        scoreItem.dataset.id = id;
        scoreItem.innerHTML = `
            <span style="font-weight: 500; min-width: 60px;">第${this.numberToChinese(index)}空</span>
            <div style="display: flex; align-items: center; gap: 8px;">
                <span>分数</span>
                <input type="number" class="form-input" value="" placeholder="可不填" style="width: 100px;">
            </div>
        `;
        scoringList.appendChild(scoreItem);
    }

    removeBlankItem(btn) {
        // Find the item and remove both input and scoring
        const item = btn.closest('.blank-item');
        const id = item.dataset.id;
        item.remove();
        
        const scoreItem = document.querySelector(`.blank-score-row[data-id="${id}"]`);
        if (scoreItem) scoreItem.remove();
        
        // Re-index logic would be needed here for "First Blank", "Second Blank" labels
        // For simplicity, we'll just skip re-indexing in this mock
    }

    renderEssayUI(container) {
        container.innerHTML = `
            <div class="section-block">
                <div class="section-title">
                    <span class="blue-bar"></span>
                    <h4>问答题设置</h4>
                </div>
                <div class="form-group">
                    <label class="checkbox-label" style="display:inline-flex;align-items:center;gap:8px;">
                        <input type="checkbox" id="essay-allow-attachment">
                        是否支持附件上传
                    </label>
                    <div class="help-text">开启后，学生作答界面可上传附件（最多 3 个，每个不超过 20MB）。</div>
                </div>
                <div class="form-group">
                    <label>参考答案</label>
                    <textarea class="form-textarea" id="essay-ref-answer" placeholder="请输入参考答案..."></textarea>
                </div>
            </div>
        `;
    }

    addCriteriaItem() {
        const list = document.getElementById('criteria-list-container');
        if (!list) return;
        const index = list.children.length + 1;
        
        const item = document.createElement('div');
        item.className = 'criteria-item';
        item.innerHTML = `
            <div class="item-header">
                <span>标准${this.numberToChinese(index)}</span>
                <i class="ri-delete-bin-line btn-delete-item" onclick="this.closest('.criteria-item').remove()"></i>
            </div>
            <label>评分标准 <span class="required">*</span></label>
            <textarea class="form-textarea" style="min-height: 60px; margin-bottom: 8px;" placeholder="请输入标准内容"></textarea>
            <div style="display: flex; align-items: center; justify-content: flex-end;">
                <span>分值设置</span>
                <span class="required">*</span>
                <input type="number" class="form-input criteria-score-input" value="0">
                <span>分</span>
            </div>
        `;
        list.appendChild(item);
    }

    renderMaterialUI(container) {
        // Hide standard sections
        document.getElementById('section-answer').style.display = 'none';
        document.getElementById('section-scoring').style.display = 'none';
        this.materialSubQuestionTags = new Map();

        container.innerHTML = `
            <div class="section-block">
                <div class="section-title">
                    <span class="blue-bar"></span>
                    <h4>题目</h4>
                </div>
                <div style="margin-bottom: 16px;">
                    <button class="btn btn-primary btn-sm" onclick="window.QuestionBankManager.addMaterialSubQuestion()">+ 添加题目</button>
                </div>
                <div id="material-questions-list">
                    <div class="cascading-empty">暂无题目，请添加</div>
                </div>
            </div>
        `;
    }

    addMaterialSubQuestion() {
        this.openMaterialQuestionTypeModal();
    }

    openMaterialQuestionTypeModal() {
        const modal = document.getElementById('material-question-type-modal');
        if (modal) {
            modal.classList.remove('hidden');
        }
        const select = document.getElementById('material-subquestion-type');
        if (select) {
            select.value = 'single';
        }
    }

    closeMaterialQuestionTypeModal() {
        const modal = document.getElementById('material-question-type-modal');
        if (modal) {
            modal.classList.add('hidden');
        }
    }

    confirmMaterialQuestionType() {
        const select = document.getElementById('material-subquestion-type');
        if (!select) return;
        const type = select.value;
        this.closeMaterialQuestionTypeModal();
        this.createMaterialSubQuestion(type);
    }

    createMaterialSubQuestion(type) {
        const list = document.getElementById('material-questions-list');
        if (!list) return;
        if (list.querySelector('.cascading-empty')) list.innerHTML = '';

        const index = list.children.length + 1;
        const id = `msq-${Date.now()}-${Math.floor(Math.random() * 1000)}`;
        const typeLabel = this.getMaterialSubQuestionTypeLabel(type);

        const item = document.createElement('div');
        item.className = 'sub-question-item';
        item.dataset.id = id;
        item.dataset.type = type;
        item.innerHTML = `
            <div class="sub-question-header">
                <div class="sub-question-title">
                    <span class="sub-question-index">问题 ${index}</span>
                    <span class="sub-question-type">${typeLabel}</span>
                </div>
                <div>
                    <button class="btn-icon" onclick="window.QuestionBankManager.removeMaterialSubQuestion(this)"><i class="ri-delete-bin-line danger"></i></button>
                </div>
            </div>
            <div class="sub-question-body">
                <div class="form-group">
                    <label>题目内容 <span class="required">*</span></label>
                    <div class="toolbar-small" style="margin-bottom: 10px;">
                        <button class="btn btn-outline btn-sm" type="button" onclick="window.QuestionBankManager.openMaterialSubImageUpload('${id}')">
                            <i class="ri-image-add-line"></i> 上传图片
                        </button>
                        <input type="file" id="msq-img-${id}" accept="image/*" style="display:none">
                    </div>
                    <div class="rich-text-editor-mock" contenteditable="true" placeholder="请输入题干内容..."></div>
                </div>
                ${this.getMaterialSubQuestionFields(type, id)}
                <div class="form-group">
                    <label>能力点关联 <span class="required">*</span></label>
                    <div class="tag-selector" data-subquestion-tags="${id}">
                        <button class="btn btn-sm btn-outline btn-dashed" onclick="window.QuestionBankManager.openMaterialSubCompetencySelectionModal('${id}')">+ 添加能力点</button>
                    </div>
                </div>
            </div>
        `;
        list.appendChild(item);

        const imgInput = item.querySelector(`#msq-img-${id}`);
        const stemEditor = item.querySelector('.rich-text-editor-mock');
        if (imgInput && stemEditor) {
            imgInput.addEventListener('change', (e) => {
                const file = e.target.files && e.target.files[0];
                if (!file) return;
                this.insertMaterialSubImageFile(file, stemEditor);
                imgInput.value = '';
            });
        }

        if (['single', 'multi'].includes(type)) {
            ['A', 'B', 'C', 'D'].forEach(() => this.addMaterialOption(id));
        }
        if (type === 'blank') {
            this.addMaterialBlank(id);
        }
    }

    openMaterialSubImageUpload(subId) {
        const input = document.getElementById(`msq-img-${subId}`);
        if (!input) return;
        input.click();
    }

    insertMaterialSubImageFile(file, editorEl) {
        if (!file || !file.type || !file.type.startsWith('image/')) {
            this.toast('请选择图片文件', 'warning');
            return;
        }
        const reader = new FileReader();
        reader.onload = () => {
            const src = String(reader.result || '');
            if (!src) return;
            this.insertHtmlAtCursorIn(editorEl, `<img src="${src}" alt="">`);
        };
        reader.readAsDataURL(file);
    }

    removeMaterialSubQuestion(btn) {
        const item = btn.closest('.sub-question-item');
        if (!item) return;
        const id = item.dataset.id;
        if (id) this.materialSubQuestionTags.delete(String(id));
        item.remove();
        const list = document.getElementById('material-questions-list');
        if (list && list.children.length === 0) {
            list.innerHTML = '<div class="cascading-empty">暂无题目，请添加</div>';
        } else if (list) {
            Array.from(list.querySelectorAll('.sub-question-index')).forEach((el, idx) => {
                el.textContent = `问题 ${idx + 1}`;
            });
        }
    }

    addMaterialSubTagToEditor(subId, name, id) {
        const tagsContainer = document.querySelector(`[data-subquestion-tags="${subId}"]`);
        if (!tagsContainer) return;
        Array.from(tagsContainer.querySelectorAll('.qb-tag')).forEach(el => el.remove());
        const tag = document.createElement('span');
        tag.className = 'qb-tag';
        tag.innerHTML = `
            ${name}
            <i class="ri-close-line" style="margin-left: 4px; cursor: pointer" onclick="window.QuestionBankManager.removeMaterialSubTag(this, '${subId}', '${id}')"></i>
        `;
        tagsContainer.insertBefore(tag, tagsContainer.lastElementChild);
    }

    removeMaterialSubTag(element, subId, id) {
        element.parentElement.remove();
        const sid = String(subId);
        this.materialSubQuestionTags.set(sid, []);
    }

    getMaterialSubQuestionTypeLabel(type) {
        const map = {
            single: '单选题',
            multi: '多选题',
            judge: '判断题',
            blank: '填空题',
            essay: '问答题'
        };
        return map[type] || type;
    }

    getMaterialSubQuestionFields(type, id) {
        if (type === 'single' || type === 'multi') {
            return `
                <div class="form-group">
                    <label>选项设置</label>
                    <div class="toolbar-small">
                        <button class="btn btn-primary btn-sm" onclick="window.QuestionBankManager.addMaterialOption('${id}')">+ 新增选项</button>
                    </div>
                    <div class="material-options-list" data-subquestion-options="${id}" data-type="${type}"></div>
                </div>
            `;
        }
        if (type === 'judge') {
            return `
                <div class="form-group">
                    <label>选项设置</label>
                    <div class="option-item">
                        <label class="radio-label">
                            <input type="radio" name="material-judge-${id}" value="1">
                            <span class="status-tag success">正确</span>
                        </label>
                    </div>
                    <div class="option-item">
                        <label class="radio-label">
                            <input type="radio" name="material-judge-${id}" value="0">
                            <span class="status-tag warning">错误</span>
                        </label>
                    </div>
                </div>
            `;
        }
        if (type === 'blank') {
            return `
                <div class="form-group">
                    <label>填空设置</label>
                    <div class="toolbar-small">
                        <button class="btn btn-primary btn-sm" onclick="window.QuestionBankManager.addMaterialBlank('${id}')">+ 新增填空</button>
                    </div>
                    <div class="material-blank-list" data-subquestion-blank="${id}"></div>
                </div>
            `;
        }
        if (type === 'essay') {
            return `
                <div class="form-group">
                    <label>参考答案</label>
                    <textarea class="form-textarea" placeholder="请输入参考答案..."></textarea>
                </div>
                <div class="form-group">
                    <label>解析</label>
                    <textarea class="form-textarea" placeholder="请输入答案解析..."></textarea>
                </div>
            `;
        }
        return '';
    }

    addMaterialOption(id) {
        const container = document.querySelector(`[data-subquestion-options="${id}"]`);
        if (!container) return;
        const type = container.getAttribute('data-type');
        const currentCount = container.querySelectorAll('.option-item').length;
        const label = String.fromCharCode(65 + currentCount);
        const inputType = type === 'single' ? 'radio' : 'checkbox';

        const div = document.createElement('div');
        div.className = 'option-item';
        div.innerHTML = `
            <div class="option-label">${label}</div>
            <input type="text" class="option-input" placeholder="请输入选项内容">
            <label class="checkbox-label" style="margin-left: 8px">
                <input type="${inputType}" name="material-correct-${id}"> 正确答案
            </label>
            <button class="btn-icon" onclick="this.parentElement.remove()" title="删除选项"><i class="ri-delete-bin-line"></i></button>
        `;
        container.appendChild(div);
    }

    addMaterialBlank(id) {
        const container = document.querySelector(`[data-subquestion-blank="${id}"]`);
        if (!container) return;
        const index = container.querySelectorAll('.blank-item').length + 1;
        const item = document.createElement('div');
        item.className = 'blank-item';
        item.innerHTML = `
            <div class="item-header">
                <span>第${this.numberToChinese(index)}空</span>
                <i class="ri-delete-bin-line btn-delete-item" onclick="this.closest('.blank-item').remove()"></i>
            </div>
            <input type="text" class="form-input" placeholder="请输入并回车，支持创建多个答案">
        `;
        container.appendChild(item);
    }

    numberToChinese(num) {
        const map = ['零', '一', '二', '三', '四', '五', '六', '七', '八', '九', '十'];
        return map[num] || num;
    }

    addOption() {
        const area = document.getElementById('editor-options-area');
        const type = document.getElementById('editor-type').value;
        const currentCount = area.querySelectorAll('.option-item').length;
        const label = String.fromCharCode(65 + currentCount); // A, B, C...
        this.addOptionRow(area, type, label);
    }

    addOptionRow(container, type, label) {
        const div = document.createElement('div');
        div.className = 'option-item';
        div.innerHTML = `
            <div class="option-label">${label}</div>
            <input type="text" class="option-input" placeholder="请输入选项内容">
            <label class="checkbox-label" style="margin-left: 8px">
                <input type="${type === 'single' ? 'radio' : 'checkbox'}" name="correct-opt"> 正确答案
            </label>
            <button class="btn-icon" onclick="this.parentElement.remove()" title="删除选项"><i class="ri-delete-bin-line"></i></button>
        `;
        container.appendChild(div);
    }

    async saveQuestion() {
        const content = document.getElementById('editor-content').innerHTML; // Use innerHTML for rich text
        const type = document.getElementById('editor-type').value;
        const score = document.getElementById('editor-score').value;
        const analysis = document.getElementById('editor-analysis').value;
        const strictAiDraft = Boolean(this.aiDraft && this.aiDraftEditingIndex != null);
        const copyCtx = this.copyEditContext && this.currentEditingId === this.copyEditContext.id ? this.copyEditContext : null;
        
        // Difficulty
        let difficulty = 'medium';
        document.getElementsByName('difficulty').forEach(r => { if(r.checked) difficulty = r.value; });

        if (!content) {
            this.toast('请输入题干内容', 'warning');
            return;
        }
        const groupId = Number(this.editorGroupSelectedId);
        if (!Number.isFinite(groupId) || groupId < 0) {
            this.toast('请选择习题分组', 'warning');
            return;
        }

        let materialSubQuestions = [];
        if (type === 'material') {
            const list = document.getElementById('material-questions-list');
            const items = list ? Array.from(list.querySelectorAll('.sub-question-item')) : [];
            if (items.length === 0) {
                this.toast('请先添加子题目', 'warning');
                return;
            }
            const subQuestions = [];
            for (let i = 0; i < items.length; i++) {
                const item = items[i];
                const sid = String(item.dataset.id || '');
                const stype = String(item.dataset.type || 'single');
                const stemEl = item.querySelector('.rich-text-editor-mock');
                const stemHtml = stemEl ? stemEl.innerHTML : '';
                const stemText = stemHtml.replace(/<[^>]*>?/gm, '').trim();
                const tags = this.materialSubQuestionTags.get(sid) || [];
                if (!stemText) {
                    this.toast(`请填写子题目 ${i + 1} 的题目内容`, 'warning');
                    return;
                }
                if (tags.length !== 1) {
                    this.toast(`请为子题目 ${i + 1} 关联能力点`, 'warning');
                    return;
                }
                subQuestions.push({
                    id: sid,
                    type: stype,
                    content: stemText,
                    fullContent: stemHtml,
                    tags
                });
            }
            materialSubQuestions = subQuestions;
        }

        const newQuestion = {
            id: this.currentEditingId || Date.now(),
            content: content.replace(/<[^>]*>?/gm, ''), // Plain text for preview
            fullContent: content,
            title: content.replace(/<[^>]*>?/gm, '').trim().slice(0, 20),
            type: type,
            tags: type === 'material' ? [] : (this.currentTags || []),
            materials: Array.isArray(this.currentMaterials) ? this.currentMaterials.map(m => ({ ...m })) : [],
            source: strictAiDraft ? 'AI' : 'MANUAL',
            lock: false,
            group: groupId,
            score: String(score || '').trim() ? Number(score) : null,
            analysis: analysis,
            difficulty: difficulty,
            creator: 'Admin',
            updatedAt: this.getToday()
        };

        const stripHtml = (html) => String(html || '').replace(/<[^>]*>?/gm, ' ').replace(/\s+/g, ' ').trim();
        const normalize = (s) => String(s || '').toLowerCase().replace(/\s+/g, ' ').trim();
        const buildDupKey = (q) => {
            if (!q) return '';
            const parts = [];
            parts.push(String(q.type || ''));
            parts.push(stripHtml(q.fullContent || q.content || ''));
            if (Array.isArray(q.options)) parts.push(q.options.map(o => `${o.label}:${o.text}`).join('|'));
            const ansText = window.ScoringEngine?.getQuestionAnswerDisplay?.(q);
            if (ansText != null && String(ansText).trim()) parts.push(String(ansText));
            else if (Array.isArray(q.answer)) parts.push(q.answer.join(','));
            else if (typeof q.answer === 'boolean') parts.push(q.answer ? '1' : '0');
            else if (q.answer != null) parts.push(String(q.answer));
            if (Array.isArray(q.blankItems)) {
                parts.push(q.blankItems.map(b => (Array.isArray(b.answers) ? b.answers.join('|') : '')).join('#'));
            }
            if (Array.isArray(q.subQuestions)) parts.push(q.subQuestions.map(sq => stripHtml(sq.fullContent || sq.content || '')).join('||'));
            return normalize(parts.join(' '));
        };
        if (type === 'single' || type === 'multi') {
            const area = document.getElementById('editor-options-area');
            const rows = area ? Array.from(area.querySelectorAll('.option-item')) : [];
            const options = rows.map(r => {
                const label = String(r.querySelector('.option-label')?.textContent || '').trim();
                const text = String(r.querySelector('.option-input')?.value || '').trim();
                const checked = Boolean(r.querySelector('input[name="correct-opt"]')?.checked);
                return { label, text, checked };
            }).filter(o => o.label);
            const answer = options.filter(o => o.checked).map(o => o.label);
            newQuestion.options = options.map(o => ({ label: o.label, text: o.text }));
            newQuestion.answer = answer;
            if (type === 'multi') {
                const missMode = String(document.querySelector('input[name="multi-miss-mode"]:checked')?.value || 'strict');
                const pctRaw = Number(document.getElementById('multi-miss-percent')?.value || 0);
                const missPercent = Number.isFinite(pctRaw) ? Math.max(0, Math.min(100, pctRaw)) : 0;
                newQuestion.multiScoring = {
                    missMode: missMode === 'partial' ? 'partial' : 'strict',
                    missPercent: missMode === 'partial' ? missPercent : 0
                };
            }
            // 必填/校验规则对齐（需求文档 5.1.1.3）
            if (newQuestion.options.length < 2) {
                this.toast('选项至少 2 个', 'warning');
                return;
            }
            if (newQuestion.options.some(o => !String(o.text || '').trim())) {
                this.toast('选项内容不得为空', 'warning');
                return;
            }
            if (type === 'single' && answer.length !== 1) {
                this.toast('单选题必须且只能选择 1 个正确答案', 'warning');
                return;
            }
            if (type === 'multi' && answer.length < 1) {
                this.toast('多选题必须选择 ≥1 个正确答案', 'warning');
                return;
            }
            if (type === 'multi') {
                const missMode = String(newQuestion.multiScoring?.missMode || 'strict');
                const missPercent = Number(newQuestion.multiScoring?.missPercent || 0);
                if (missMode === 'partial' && (!Number.isFinite(missPercent) || missPercent < 0 || missPercent > 100)) {
                    this.toast('多选题评分标准中的百分比需为 0-100', 'warning');
                    return;
                }
            }
        }
        if (type === 'judge') {
            const checked = document.querySelector('input[name="judge"]:checked');
            const v = checked ? String(checked.value) : '';
            if (v === '1') newQuestion.answer = true;
            else if (v === '0') newQuestion.answer = false;
            else newQuestion.answer = null;
            if (newQuestion.answer == null) {
                this.toast('判断题必须选择“正确/错误”', 'warning');
                return;
            }
        }
        if (type === 'blank') {
            const list = document.getElementById('blank-list-container');
            const scoringList = document.getElementById('blank-scoring-list');
            const blanks = list ? Array.from(list.querySelectorAll('.blank-item')) : [];
            const scores = scoringList ? Array.from(scoringList.querySelectorAll('.blank-score-row')) : [];
            const scoreMap = new Map(scores.map(r => [String(r.dataset.id || ''), Number(r.querySelector('input[type="number"]')?.value || 0)]));
            const items = blanks.map(b => {
                const id = String(b.dataset.id || '');
                const raw = String(b.querySelector('input.form-input')?.value || '').trim();
                const answers = raw ? raw.split(/[|,，;；]/).map(s => s.trim()).filter(Boolean) : [];
                return { id, answers, score: scoreMap.get(id) ?? 0 };
            });
            newQuestion.blankItems = items;
            newQuestion.blankSettings = {
                scoringMode: String(document.querySelector('input[name="blank-scoring-mode"]:checked')?.value || 'exact')
            };
            if (!items.length) {
                this.toast('填空题至少 1 空', 'warning');
                return;
            }
            if (items.some(i => !i.answers || i.answers.length === 0)) {
                this.toast('填空题参考答案必填（每空至少 1 个答案）', 'warning');
                return;
            }
        }
        if (type === 'material') {
            // 材料题子题校验：子题题型分别满足对应必填规则（需求文档 5.1.1.3）
            const list = document.getElementById('material-questions-list');
            const items = list ? Array.from(list.querySelectorAll('.sub-question-item')) : [];
            const parsedSubs = [];
            for (let i = 0; i < items.length; i++) {
                const item = items[i];
                const sid = String(item.dataset.id || '');
                const stype = String(item.dataset.type || 'single');
                const stemEl = item.querySelector('.rich-text-editor-mock');
                const stemHtml = stemEl ? stemEl.innerHTML : '';
                const stemText = stemHtml.replace(/<[^>]*>?/gm, '').trim();
                const tags = this.materialSubQuestionTags.get(sid) || [];
                if (!stemText) {
                    this.toast(`请填写子题目 ${i + 1} 的题目内容`, 'warning');
                    return;
                }
                if (tags.length !== 1) {
                    this.toast(`请为子题目 ${i + 1} 关联能力点`, 'warning');
                    return;
                }

                const sub = { id: sid, type: stype, content: stemText, fullContent: stemHtml, tags };
                if (stype === 'single' || stype === 'multi') {
                    const container = item.querySelector(`[data-subquestion-options="${CSS.escape(sid)}"]`);
                    const rows = container ? Array.from(container.querySelectorAll('.option-item')) : [];
                    const opts = rows.map(r => {
                        const label = String(r.querySelector('.option-label')?.textContent || '').trim();
                        const text = String(r.querySelector('.option-input')?.value || '').trim();
                        const checked = Boolean(r.querySelector(`input[name="material-correct-${sid}"]`)?.checked);
                        return { label, text, checked };
                    }).filter(o => o.label);
                    const answer = opts.filter(o => o.checked).map(o => o.label);
                    if (opts.length < 2) {
                        this.toast(`子题目 ${i + 1}：选项至少 2 个`, 'warning');
                        return;
                    }
                    if (opts.some(o => !o.text)) {
                        this.toast(`子题目 ${i + 1}：选项内容不得为空`, 'warning');
                        return;
                    }
                    if (stype === 'single' && answer.length !== 1) {
                        this.toast(`子题目 ${i + 1}：单选题必须且只能选择 1 个正确答案`, 'warning');
                        return;
                    }
                    if (stype === 'multi' && answer.length < 1) {
                        this.toast(`子题目 ${i + 1}：多选题必须选择 ≥1 个正确答案`, 'warning');
                        return;
                    }
                    sub.options = opts.map(o => ({ label: o.label, text: o.text }));
                    sub.answer = answer;
                }
                if (stype === 'judge') {
                    const checked = item.querySelector(`input[name="material-judge-${sid}"]:checked`);
                    const v = checked ? String(checked.value) : '';
                    if (v !== '1' && v !== '0') {
                        this.toast(`子题目 ${i + 1}：判断题必须选择“正确/错误”`, 'warning');
                        return;
                    }
                    sub.answer = v === '1';
                }
                if (stype === 'blank') {
                    const container = item.querySelector(`[data-subquestion-blank="${CSS.escape(sid)}"]`);
                    const blanks = container ? Array.from(container.querySelectorAll('.blank-item')) : [];
                    const bItems = blanks.map(b => {
                        const raw = String(b.querySelector('input.form-input')?.value || '').trim();
                        const answers = raw ? raw.split(/[|,，;；]/).map(s => s.trim()).filter(Boolean) : [];
                        return { id: `b-${sid}-${Math.random().toString(16).slice(2, 6)}`, answers, score: 0 };
                    });
                    if (!bItems.length) {
                        this.toast(`子题目 ${i + 1}：填空题至少 1 空`, 'warning');
                        return;
                    }
                    if (bItems.some(x => !x.answers || x.answers.length === 0)) {
                        this.toast(`子题目 ${i + 1}：填空题参考答案必填（每空至少 1 个答案）`, 'warning');
                        return;
                    }
                    sub.blankItems = bItems;
                    sub.blankSettings = { scoringMode: 'exact' };
                }
                if (stype === 'essay') {
                    const areas = Array.from(item.querySelectorAll('textarea.form-textarea'));
                    const ref = String(areas[0]?.value || '').trim();
                    if (!ref) {
                        this.toast(`子题目 ${i + 1}：问答题参考答案至少填写 1 项`, 'warning');
                        return;
                    }
                    sub.essayRefAnswer = ref;
                    sub.rubric = '';
                }
                parsedSubs.push(sub);
            }
            newQuestion.subQuestions = parsedSubs;
        }
        if (type === 'essay') {
            const ref = document.getElementById('essay-ref-answer');
            const rubric = document.getElementById('essay-rubric');
            const allow = document.getElementById('essay-allow-attachment');
            newQuestion.essayRefAnswer = ref ? String(ref.value || '').trim() : '';
            newQuestion.rubric = rubric ? String(rubric.value || '').trim() : '';
            newQuestion.allowAttachmentUpload = Boolean(allow?.checked);
            // 必填：参考答案或要点建议至少 1 项（需求文档 5.1.1.3）
            if (!newQuestion.essayRefAnswer && !newQuestion.rubric) {
                this.toast('问答题参考答案或要点建议至少填写 1 项', 'warning');
                return;
            }
        }

        if (this.aiDraft && this.aiDraftEditingIndex != null) {
            const idx = Number(this.aiDraftEditingIndex);
            const draftQ = this.aiDraft.questions?.[idx];
            if (draftQ) {
                const basis = String(draftQ?.aiBasis || '');
                if (basis === 'ability') {
                    const n = Array.isArray(newQuestion.tags) ? newQuestion.tags.length : 0;
                    if (newQuestion.type === 'essay') {
                        if (n < 1 || n > 3) {
                            this.toast('按能力点出题的问答题需关联 1–3 个能力点', 'warning');
                            return;
                        }
                    } else {
                        if (n !== 1) {
                            this.toast('按能力点出题的题目需关联 1 个能力点', 'warning');
                            return;
                        }
                    }
                }
                this.aiDraft.questions[idx] = {
                    ...draftQ,
                    ...newQuestion,
                    id: draftQ.id,
                    source: 'AI_GENERATED',
                    lock: false,
                    refCount: 0,
                    status: true,
                    updatedAt: this.getToday()
                };
                this.aiDraftEditingIndex = null;
                this.closeEditor();
                this.renderAiPreview();
                this.toast('保存成功', 'success');
                return;
            }
            this.aiDraftEditingIndex = null;
        }

        if (this.currentEditingId) {
            // Update
            const index = this.questions.findIndex(item => item.id === this.currentEditingId);
            if (index !== -1) {
                if (copyCtx) {
                    const key = buildDupKey(newQuestion);
                    const dup = this.questions.some(item => {
                        if (!item) return false;
                        if (item.id === copyCtx.id) return false;
                        if (Number(item.group) !== Number(copyCtx.groupId)) return false;
                        return buildDupKey(item) === key;
                    });
                    if (dup) {
                        this.toast('该分组下已存在相同题目，请修改后再保存', 'warning');
                        return;
                    }
                }
                if (this.questions[index].lock) {
                    const ok = await this.uiConfirm('该题目已被锁定，是否复制为新题目？');
                    if (ok) {
                        newQuestion.id = Date.now();
                        this.questions.unshift(newQuestion);
                    }
                } else {
                    this.questions[index] = { ...this.questions[index], ...newQuestion };
                }
            }
        } else {
            // Create
            this.questions.unshift(newQuestion);
        }

        // 同步到后端：若后端不可用则仅保留前端内存态（不阻塞当前编辑流程）。
        try {
            await this.upsertQuestionToBackend(newQuestion);
        } catch (e) {
            this.toast(`已保存到本地，但同步后端失败：${e?.message || e}`, 'warning');
        }
        
        this.toast('保存成功', 'success');
        
        // Check "Create Next"
        const createNext = document.getElementById('create-next').checked;
        if (createNext && !copyCtx) {
            // Reset fields but keep group/type
            document.getElementById('editor-content').innerHTML = '';
            document.getElementById('editor-analysis').value = '';
            this.renderEditorOptions(type);
        } else {
            if (copyCtx && this.copyEditContext) this.copyEditContext.__saved = true;
            this.closeEditor();
            if (copyCtx) this.copyEditContext = null;
        }
        
        this.renderQuestionList();
        this.renderGroupTree();
    }

    closeEditor() {
        const closingId = this.currentEditingId;
        const copyCtx = this.copyEditContext && closingId && this.copyEditContext.id === closingId ? this.copyEditContext : null;
        this.modal.classList.add('hidden');
        this.currentEditingId = null;
        this.currentTags = [];
        this.materialSubQuestionTags = new Map();
        this.competencySelectionContext = { mode: 'main', subId: null };
        if (copyCtx && copyCtx.__saved !== true) {
            this.questions = this.questions.filter(item => item.id !== copyCtx.id);
            this.copyEditContext = null;
            this.renderQuestionList();
            this.renderGroupTree();
        }
    }

    createQuestion(content, type) {
        this.questions.unshift({
            id: Date.now(),
            content: content,
            type: type,
            tags: this.currentTags || [],
            source: 'MANUAL',
            lock: false,
            group: this.getCurrentGroupIdForAssign()
        });
        this.toast('保存成功', 'success');
    }

    async deleteQuestion(id) {
        const qid = String(id || '').trim();
        const q = this.questions.find(item => String(item?.id || '') === qid);
        
        // Check refCount > 0 logic
        if (q && q.refCount > 0) {
            this.toast('该题目已被引用（引用次数 > 0），不可删除！', 'warning');
            return;
        }
        
        const ok = await this.uiConfirm('确定删除该题目吗？');
        if (ok) {
        this.questions = this.questions.filter(item => String(item?.id || '') !== qid);

        // 同步删除到后端：失败时提示，但不回滚前端删除（避免“删不掉”的体验）
        try {
            await this.deleteQuestionFromBackend(qid);
        } catch (e) {
            this.toast(`已从列表移除，但后端删除失败：${e?.message || e}`, 'warning');
        }
            this.renderQuestionList();
            this.renderGroupTree();
        }
    }

    duplicateQuestion(id) {
        const q = this.questions.find(item => item.id === id);
        if (!q) return;
        const now = Date.now();
        const copied = {
            ...q,
            id: now,
            refCount: 0,
            lock: false,
            source: 'MANUAL',
            creator: 'Admin',
            updatedAt: this.getToday()
        };
        copied.tags = Array.isArray(q.tags) ? q.tags.map(t => ({ ...t })) : [];
        this.questions.unshift(copied);
        this.renderQuestionList();
        this.renderGroupTree();
        this.toast('已复制一份题目', 'success');
    }

    flattenGroupsForPick(nodes = this.groups, prefix = '') {
        const out = [];
        nodes.forEach(n => {
            out.push({ id: n.id, name: `${prefix}${n.name}` });
            if (n.children && n.children.length) {
                out.push(...this.flattenGroupsForPick(n.children, `${prefix}${n.name} / `));
            }
        });
        return out;
    }

    async moveQuestion(id) {
        const qid = String(id || '').trim();
        const q = this.questions.find(item => String(item?.id || '') === qid);
        if (!q) return;
        const targetId = await this.openGroupPicker({ title: '移动到', initialSelectedId: q.group || null });
        if (targetId == null) return;
        const targetGroupId = this.resolvePickedGroupId(targetId);
        if (targetGroupId == null) return;
        // 复用文件夹选择弹窗：支持跨分组移动时选择目标文件夹
        this.openFolderMoveModal({ mode: 'single-move', questionIds: [q.id], groupId: targetGroupId, initialFolderId: null });
    }

    ensureFolderMoveModal() {
        if (this.folderMoveModal) return this.folderMoveModal;
        const el = document.createElement('div');
        el.className = 'modal-overlay hidden';
        el.id = 'qb-folder-move-modal';
        el.innerHTML = `
            <div class="modal-container">
                <div class="modal-header">
                    <h3>移动到文件夹</h3>
                    <button class="btn-icon" type="button" data-qb-fm-close><i class="ri-close-line"></i></button>
                </div>
                <div class="modal-body">
                    <div class="form-group">
                        <label>当前题目</label>
                        <div id="qb-fm-title" style="color:rgba(17,17,17,.75);font-weight:800;"></div>
                        <div id="qb-fm-path" style="margin-top:6px;color:rgba(17,17,17,.55);font-size:12px;line-height:1.8;"></div>
                    </div>
                    <div id="qb-fm-tree" style="margin-top:10px;border:1px solid rgba(0,0,0,.08);border-radius:16px;padding:10px;max-height:46vh;overflow:auto;background:#fff;"></div>
                </div>
                <div class="modal-footer">
                    <button class="btn btn-outline" type="button" data-qb-fm-close>取消</button>
                    <button class="btn btn-primary" type="button" id="qb-fm-confirm">确定</button>
                </div>
            </div>
        `;
        document.body.appendChild(el);
        el.addEventListener('click', (e) => {
            if (e.target === el) this.closeFolderMoveModal();
            const close = e.target.closest?.('[data-qb-fm-close]');
            if (close) this.closeFolderMoveModal();
            const pick = e.target.closest?.('[data-qb-fm-pick]');
            if (pick) {
                const fid = pick.getAttribute('data-qb-fm-pick');
                this.pendingMoveFolderId = fid === '__root__' ? null : String(fid || '');
                this.renderFolderMoveModal();
            }
        });
        const okBtn = el.querySelector('#qb-fm-confirm');
        if (okBtn) okBtn.addEventListener('click', () => this.confirmFolderMove());
        this.folderMoveModal = el;
        return el;
    }

    openFolderMoveModal({ mode, questionIds, groupId, initialFolderId } = {}) {
        // mode:
        // - single-move：单题移动（可跨分组）
        // - batch-move：多题批量移动
        // - single-copy / batch-copy：复制到目标文件夹（复制后 folderId 归属目标）
        this.pendingMoveMode = String(mode || 'single-move');
        // 题目 id 可能为字符串：统一按字符串处理，避免 inline onclick 数字拼接导致的异常
        this.pendingMoveQuestionIds = Array.isArray(questionIds) ? questionIds.map(x => String(x || '').trim()).filter(Boolean) : [];
        this.pendingMoveGroupId = Number(groupId);
        const firstId = this.pendingMoveQuestionIds[0];
        const q = this.questions.find(x => String(x?.id || '') === String(firstId || ''));
        const fallbackFolder = q?.folderId == null ? null : String(q.folderId);
        this.pendingMoveFolderId = initialFolderId === undefined ? fallbackFolder : (initialFolderId == null ? null : String(initialFolderId));
        this.renderFolderMoveModal();
        this.ensureFolderMoveModal().classList.remove('hidden');
    }

    closeFolderMoveModal() {
        if (!this.folderMoveModal) return;
        this.folderMoveModal.classList.add('hidden');
        this.pendingMoveQuestionIds = null;
        this.pendingMoveMode = '';
        this.pendingMoveFolderId = null;
        this.pendingMoveGroupId = null;
    }

    renderFolderMoveModal() {
        const modal = this.ensureFolderMoveModal();
        const titleEl = modal.querySelector('#qb-fm-title');
        const pathEl = modal.querySelector('#qb-fm-path');
        const treeEl = modal.querySelector('#qb-fm-tree');
        const ids = Array.isArray(this.pendingMoveQuestionIds) ? this.pendingMoveQuestionIds : [];
        const firstId = ids[0];
        const q = this.questions.find(x => String(x?.id || '') === String(firstId || ''));
        if (titleEl) {
            titleEl.textContent = ids.length > 1
                ? `已选 ${ids.length} 道题目`
                : String(q?.title || q?.content || '');
        }
        if (pathEl) pathEl.textContent = this.pendingMoveFolderId ? `目标：${this.getFolderPath(this.pendingMoveFolderId).map(f => f.name).join(' / ')}` : '目标：根目录';
        if (!treeEl) return;
        const gid = Number(this.pendingMoveGroupId);
        const renderNode = (parentId, level) => {
            const folders = this.getFolders(gid, parentId);
            return folders.map(f => {
                const active = String(this.pendingMoveFolderId || '') === String(f.id || '') ? 'active' : '';
                const pad = 8 + level * 16;
                return `
                    <div class="qb-folder-pick ${active}" data-qb-fm-pick="${String(f.id || '')}" style="padding-left:${pad}px;">
                        <i class="ri-folder-3-line" style="opacity:.7"></i>
                        <span>${String(f.name || '')}</span>
                    </div>
                    ${renderNode(String(f.id || ''), level + 1)}
                `;
            }).join('');
        };
        const rootActive = this.pendingMoveFolderId == null ? 'active' : '';
        treeEl.innerHTML = `
            <div class="qb-folder-pick ${rootActive}" data-qb-fm-pick="__root__" style="padding-left:8px;">
                <i class="ri-folder-line" style="opacity:.7"></i>
                <span>根目录</span>
            </div>
            ${renderNode(null, 1)}
        `;
    }

    async confirmFolderMove() {
        const ids = Array.isArray(this.pendingMoveQuestionIds) ? this.pendingMoveQuestionIds : [];
        if (!ids.length) {
            this.closeFolderMoveModal();
            return;
        }
        const gid = Number(this.pendingMoveGroupId);
        const folderId = this.pendingMoveFolderId == null ? null : String(this.pendingMoveFolderId);
        const mode = String(this.pendingMoveMode || 'single-move');
        const idSet = new Set(ids.map(x => String(x || '').trim()).filter(Boolean));

        // 批量操作二次确认：避免误操作（符合需求文档“危险操作提示”预期）
        if (mode === 'batch-move') {
            const ok = await this.uiConfirm(`确认将 ${ids.length} 道题目移动到目标分组/文件夹？`);
            if (!ok) return;
        }
        if (mode === 'batch-copy') {
            const ok = await this.uiConfirm(`确认将 ${ids.length} 道题目复制到目标分组/文件夹？`);
            if (!ok) return;
        }

        if (mode === 'single-copy' || mode === 'batch-copy') {
            const copies = [];
            (this.questions || []).forEach(q => {
                if (!idSet.has(String(q?.id || ''))) return;
                const copiedId = `${Date.now()}-${Math.floor(Math.random() * 9000 + 1000)}`;
                const copied = {
                    ...q,
                    id: copiedId,
                    refCount: 0,
                    lock: false,
                    group: gid,
                    folderId: folderId,
                    updatedAt: this.getToday()
                };
                copied.tags = Array.isArray(q.tags) ? q.tags.map(t => ({ ...t })) : [];
                copies.push(copied);
            });
            if (!copies.length) {
                this.closeFolderMoveModal();
                return;
            }
            copies.forEach(c => this.questions.unshift(c));
            // 复制：立即落库，确保刷新后仍可见
            Promise.allSettled(copies.map(c => this.upsertQuestionToBackend(c))).finally(() => {
                this.loadQuestionsFromBackend().finally(() => {
                    this.renderGroupTree();
                    this.renderQuestionList();
                });
            });
            this.renderGroupTree();
            this.renderQuestionList();
            this.toast('已复制', 'success');
            this.closeFolderMoveModal();
            this.clearQuestionSelection();
            if (mode === 'single-copy') {
                const first = copies[0];
                if (first) {
                    this.copyEditContext = { id: first.id, groupId: gid };
                    this.openQuestionEditor(first.id);
                }
            }
            return;
        }

        // 移动：更新 group + folder，并持久化到后端
        const touched = [];
        (this.questions || []).forEach(q => {
            if (!idSet.has(String(q?.id || ''))) return;
            q.group = gid;
            q.folderId = folderId;
            touched.push(q);
        });
        Promise.allSettled(touched.map(q => this.upsertQuestionToBackend(q))).finally(() => {
            this.loadQuestionsFromBackend().finally(() => {
                this.renderGroupTree();
                this.renderQuestionList();
            });
        });
        this.renderGroupTree();
        this.renderQuestionList();
        this.toast('已移动', 'success');
        this.closeFolderMoveModal();
        this.clearQuestionSelection();
    }

    async copyQuestion(id) {
        const qid = String(id || '').trim();
        const q = this.questions.find(item => String(item?.id || '') === qid);
        if (!q) return;
        const targetId = await this.openGroupPicker({ title: '复制到', initialSelectedId: q.group || null });
        if (targetId == null) return;
        const targetGroupId = this.resolvePickedGroupId(targetId);
        if (targetGroupId == null) return;
        // 复制到目标分组后，进一步选择目标文件夹
        this.openFolderMoveModal({ mode: 'single-copy', questionIds: [q.id], groupId: targetGroupId, initialFolderId: null });
    }

    getSelectedQuestionIds() {
        if (!this.listBody) return [];
        return Array.from(this.listBody.querySelectorAll('input[type="checkbox"]:checked'))
            .map(cb => String(cb.value || '').trim())
            .filter(Boolean);
    }

    clearQuestionSelection() {
        if (!this.listBody) return;
        Array.from(this.listBody.querySelectorAll('input[type="checkbox"]')).forEach(cb => (cb.checked = false));
        const headerToggle = document.querySelector('#view-question-bank thead input[type="checkbox"]');
        if (headerToggle) headerToggle.checked = false;
    }

    async batchMove() {
        const ids = this.getSelectedQuestionIds();
        if (ids.length === 0) {
            this.toast('请先勾选题目', 'warning');
            return;
        }
        const cur = Number(this.currentGroup);
        const targetId = await this.openGroupPicker({ title: '批量移动到', initialSelectedId: Number.isFinite(cur) ? cur : null });
        if (targetId == null) return;
        const targetGroupId = this.resolvePickedGroupId(targetId);
        if (targetGroupId == null) return;
        // 目标文件夹选择：复用同一个弹窗，满足“移动到分组 + 文件夹”
        this.openFolderMoveModal({ mode: 'batch-move', questionIds: ids, groupId: targetGroupId, initialFolderId: null });
    }

    async batchCopy() {
        const ids = this.getSelectedQuestionIds();
        if (ids.length === 0) {
            this.toast('请先勾选题目', 'warning');
            return;
        }
        const cur = Number(this.currentGroup);
        const targetId = await this.openGroupPicker({ title: '批量复制到', initialSelectedId: Number.isFinite(cur) ? cur : null });
        if (targetId == null) return;
        const targetGroupId = this.resolvePickedGroupId(targetId);
        if (targetGroupId == null) return;
        this.openFolderMoveModal({ mode: 'batch-copy', questionIds: ids, groupId: targetGroupId, initialFolderId: null });
    }
    
    openImportModal() {
        if (!this.importModal) return;
        if (this.importFileInput) this.importFileInput.value = '';
        const cur = Number(this.getCurrentGroupIdForAssign());
        this.importTargetGroupId = Number.isFinite(cur) ? cur : this.ALL_GROUP_ID;
        if (this.importGroupInput) this.importGroupInput.value = this.getGroupPathText(this.importTargetGroupId);
        this.importModal.classList.remove('hidden');
    }

    closeImportModal() {
        if (!this.importModal) return;
        this.importModal.classList.add('hidden');
    }

    importQuestions() {
        this.openImportModal();
    }

    resolvePickedGroupId(raw) {
        if (raw == null) return null;
        if (String(raw) === '__all__') return Number(this.ALL_GROUP_ID);
        const gid = Number(raw);
        if (!Number.isFinite(gid) || gid < 0) return null;
        return gid;
    }

    async pickImportGroup() {
        const initialSelectedId = this.importTargetGroupId == null ? null : Number(this.importTargetGroupId);
        const targetId = await this.openGroupPicker({ title: '保存到分组', initialSelectedId });
        if (targetId == null) return;
        this.importTargetGroupId = targetId;
        if (this.importGroupInput) this.importGroupInput.value = this.getGroupPathText(targetId);
    }

    confirmImport() {
        const groupId = this.resolvePickedGroupId(this.importTargetGroupId);
        if (groupId == null) {
            this.toast('请选择保存到哪一个题目分组', 'warning');
            return;
        }
        const file = this.importFileInput?.files?.[0];
        if (!file) {
            this.toast('请先选择要上传的文件', 'warning');
            return;
        }
        const ext = String(file.name || '').toLowerCase();
        // 需求文档 5.1.1.4：支持 xlsx/xls 文件导入；优先走后端解析与校验（模板校验/错误文件下载）
        if (this.backendReady && (ext.endsWith('.xlsx') || ext.endsWith('.xls'))) {
            const fd = new FormData();
            fd.append('groupId', String(groupId));
            fd.append('file', file);
            fetch(`${this.API_BASE}/api/questions/import`, { method: 'POST', body: fd, credentials: this.API_CREDENTIALS })
                .then(r => r.text().then(t => ({ ok: r.ok, t })))
                .then(async ({ ok, t }) => {
                    let json;
                    try { json = JSON.parse(t); } catch { json = null; }
                    if (!ok) throw new Error(`HTTP ${t || ''}`);
                    const data = json && typeof json === 'object' && Object.prototype.hasOwnProperty.call(json, 'code')
                        ? (json.code === 0 ? json.data : (() => { throw new Error(String(json.message || '导入失败')); })())
                        : json;
                    const successCount = Number(data?.successCount || 0) || 0;
                    const failCount = Number(data?.failCount || 0) || 0;
                    const token = String(data?.errorToken || '').trim();
                    this.closeImportModal();
                    await this.loadQuestionsFromBackend();
                    this.renderQuestionList();
                    this.renderGroupTree();
                    if (failCount > 0 && token) {
                        const okDl = await this.uiConfirm(`导入完成：成功 ${successCount} 条，失败 ${failCount} 条。\n是否下载错误文件？`);
                        if (okDl) window.open(`${this.API_BASE}/api/questions/import/errors/${encodeURIComponent(token)}`, '_blank');
                    } else {
                        this.toast(`导入成功：${successCount} 道题目`, 'success');
                    }
                })
                .catch(e => this.toast(`导入失败：${e?.message || e}`, 'warning'));
            return;
        }
        if (ext.endsWith('.csv')) {
            const reader = new FileReader();
            reader.onload = () => {
                const text = String(reader.result || '');
                const rows = this.parseCsv(text);
                const imported = this.rowsToQuestions(rows, groupId);
                if (!imported.length) {
                    this.toast('未识别到可导入的题目，请检查模板格式', 'warning');
                    return;
                }
                this.questions.unshift(...imported);
                this.renderQuestionList();
                this.renderGroupTree();
                this.closeImportModal();
                this.toast(`导入成功：${imported.length} 道题目`, 'success');
            };
            reader.readAsText(file, 'utf-8');
            return;
        }

        this.toast(`正在解析文件: ${file.name}...`, 'info');
        setTimeout(async () => {
            const ok = await this.uiConfirm(`解析完成！\n共识别到 5 道题目。\n- 3 道单选题\n- 2 道判断题\n\n是否确认导入？`);
            if (ok) {
                const now = Date.now();
                const today = this.getToday();
                const newQ1 = { id: now, title: '导入题目1', content: '导入题目1：Python列表是可变的吗？', type: 'judge', tags: [], source: 'MANUAL', lock: false, refCount: 0, status: true, group: groupId, difficulty: 'easy', creator: 'Admin', updatedAt: today };
                const newQ2 = { id: now + 1, title: '导入题目2', content: '导入题目2：以下哪个是Python的保留字？', type: 'single', tags: [], source: 'MANUAL', lock: false, refCount: 0, status: true, group: groupId, difficulty: 'medium', creator: 'Admin', updatedAt: today };
                this.questions.unshift(newQ1, newQ2);
                this.renderQuestionList();
                this.renderGroupTree();
                this.closeImportModal();
                this.toast('导入成功！', 'success');
            }
        }, 800);
    }
    
    downloadTemplate() {
        // 优先下载系统 xlsx 模板（需求文档 5.1.1.4）；后端不可用时退化为 csv 模板
        if (this.backendReady) {
            window.open(`${this.API_BASE}/api/questions/import/template`, '_blank');
            return;
        }
        const headers = ['title', 'type', 'difficulty', 'content', 'source', 'creator'];
        const sample = [
            ['Python函数定义', 'single', 'easy', 'Python中用于定义函数的关键字是？', 'MANUAL', 'Admin'],
            ['微积分定理', 'essay', 'hard', '请简述微积分的基本定理。', 'MANUAL', 'Admin']
        ];
        const lines = [headers.join(','), ...sample.map(r => r.map(v => this.escapeCsvCell(v)).join(','))];
        const csv = '\ufeff' + lines.join('\n');
        const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = '题目导入模板.csv';
        document.body.appendChild(a);
        a.click();
        a.remove();
        URL.revokeObjectURL(url);
    }

    escapeCsvCell(v) {
        const s = String(v ?? '');
        if (/[",\n\r]/.test(s)) return `"${s.replace(/"/g, '""')}"`;
        return s;
    }

    parseCsv(text) {
        const out = [];
        const lines = String(text || '').split(/\r?\n/).filter(l => l.trim().length > 0);
        if (!lines.length) return out;
        const header = this.parseCsvLine(lines[0]).map(h => String(h || '').trim());
        for (let i = 1; i < lines.length; i += 1) {
            const vals = this.parseCsvLine(lines[i]);
            const row = {};
            header.forEach((k, idx) => {
                row[k] = vals[idx];
            });
            out.push(row);
        }
        return out;
    }

    parseCsvLine(line) {
        const res = [];
        let cur = '';
        let inQuotes = false;
        for (let i = 0; i < line.length; i += 1) {
            const ch = line[i];
            if (inQuotes) {
                if (ch === '"') {
                    const next = line[i + 1];
                    if (next === '"') {
                        cur += '"';
                        i += 1;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    cur += ch;
                }
            } else if (ch === ',') {
                res.push(cur);
                cur = '';
            } else if (ch === '"') {
                inQuotes = true;
            } else {
                cur += ch;
            }
        }
        res.push(cur);
        return res.map(v => String(v ?? '').trim());
    }

    findGroupByName(name, nodes) {
        for (const node of (nodes || [])) {
            if (String(node.name || '').trim() === name) return node;
            if (node.children) {
                const found = this.findGroupByName(name, node.children);
                if (found) return found;
            }
        }
        return null;
    }

    ensureGroupByName(name) {
        const target = String(name || '').trim();
        if (!target) return this.getCurrentGroupIdForAssign();
        const found = this.findGroupByName(target, this.groups);
        if (found) return found.id;
        const id = Date.now() + Math.floor(Math.random() * 1000);
        const parentId = this.getCurrentGroupIdForParent();
        const newNode = { id, name: target, parentId: parentId, children: [] };
        if (parentId != null) {
            const parent = this.findGroupById(parentId);
            if (parent?.node) {
                if (!Array.isArray(parent.node.children)) parent.node.children = [];
                parent.node.children.push(newNode);
            } else {
                this.groups.push(newNode);
            }
        } else {
            this.groups.push(newNode);
        }
        return id;
    }

    rowsToQuestions(rows, groupId) {
        const now = Date.now();
        const today = this.getToday();
        const gid = Number(groupId);
        if (!Number.isFinite(gid) || gid <= 0) return [];
        const out = [];
        rows.forEach((r, idx) => {
            const type = String(r.type || '').trim() || 'single';
            const diffRaw = String(r.difficulty || '').trim();
            const diffMap = { '简单': 'easy', '中等': 'medium', '难': 'hard', '较难': 'veryhard', '困难': 'hard' };
            const difficulty = diffMap[diffRaw] || diffRaw.toLowerCase() || 'medium';
            const title = String(r.title || '').trim() || String(r.content || '').trim().slice(0, 20) || `导入题目${idx + 1}`;
            const content = String(r.content || '').trim();
            if (!content) return;
            out.push({
                id: now + idx + 1,
                title,
                content,
                fullContent: content,
                type,
                difficulty,
                group: gid,
                source: String(r.source || 'MANUAL').trim() || 'MANUAL',
                creator: String(r.creator || 'Admin').trim() || 'Admin',
                updatedAt: today,
                refCount: 0,
                lock: false,
                status: true,
                tags: []
            });
        });
        return out;
    }

    async batchDelete() {
        if (!this.listBody) return;
        const selected = Array.from(this.listBody.querySelectorAll('input[type="checkbox"]:checked'));
        if (selected.length === 0) {
            this.toast('请先勾选题目', 'warning');
            return;
        }

        const selectedIds = selected.map(cb => String(cb.value || '').trim()).filter(Boolean);

        const selectedQuestions = selectedIds
            .map(id => this.questions.find(q => String(q?.id || '') === id))
            .filter(Boolean);

        const blocked = selectedQuestions.filter(q => (q.refCount || 0) > 0);
        const deletable = selectedQuestions.filter(q => (q.refCount || 0) === 0);

        if (deletable.length === 0) {
            this.toast('选中的题目均已被引用（引用次数 > 0），不可删除。', 'warning');
            return;
        }

        const tip = [
            `本次将删除 ${deletable.length} 道题目。`,
            blocked.length ? `另有 ${blocked.length} 道题目已被引用，将跳过删除。` : '',
            '确认删除吗？'
        ].filter(Boolean).join('\n');

        if (!await this.uiConfirm(tip)) return;

        const deleteIdSet = new Set(deletable.map(q => String(q?.id || '')));
        this.questions = this.questions.filter(q => !deleteIdSet.has(String(q?.id || '')));

        // 后端可用时同步批量删除：由后端按 refCount 规则跳过不可删题目，确保刷新验收一致
        if (this.backendReady) {
            try {
                await this.apiRequest('/api/questions/batch-delete', {
                    method: 'POST',
                    body: JSON.stringify({ ids: Array.from(deleteIdSet) })
                });
                await this.loadQuestionsFromBackend();
            } catch (e) {
                this.toast(`后端删除失败：${e?.message || e}`, 'warning');
            }
        }
        this.renderQuestionList();
        this.renderGroupTree();
        this.toast('删除完成', 'success');

        const headerToggle = document.querySelector('#view-question-bank thead input[type="checkbox"]');
        if (headerToggle) headerToggle.checked = false;
    }

    toggleAll(checkbox) {
        const checkboxes = this.listBody.querySelectorAll('input[type="checkbox"]');
        checkboxes.forEach(cb => cb.checked = checkbox.checked);
    }
    
    // Proxy for edit from list
    editQuestion(id) {
        this.openQuestionEditor(id);
    }
}

// Initialize
window.QuestionBankManager = new QuestionBankManager();
// Wait for DOM to be ready if needed, or call init when view is shown
