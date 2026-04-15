(() => {
    const qs = () => {
        try {
            return new URLSearchParams(window.location.search || '');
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

    // 后端对接：
    // - /api/homeworks/{id}：打开编辑页时读取作业内容
    // - /api/homeworks/upsert：保存草稿/更新内容
    // - /api/homeworks/{id}/publish：发布（发布后不可编辑/删除）
    // 支持配置 API_BASE：
    // 1) URL 参数 apiBase（优先），例如：homework-editor.html?apiBase=http://localhost:8081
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

    const STORAGE_ITEMS = 'homeworkLibraryItems:v1';
    const STORAGE_STATE = 'homeworkLibraryState:v1';
    const STORAGE_PAPER_MAP = 'hwEditorPaperDrafts:v1';

    const createNormalPaperDraft = (name) => {
        return {
            id: `paper-${Date.now()}-${Math.floor(Math.random() * 9000 + 1000)}`,
            type: 'normal',
            name: String(name || '').trim() || '新建作业',
            modelId: '',
            modelLabel: '',
            status: 'draft',
            typeOrder: ['single', 'multi', 'judge', 'blank', 'essay', 'material'],
            questions: [],
            scoring: {
                mode: 'by_type',
                byType: { single: 2, multi: 2, judge: 1, blank: 2, essay: 5 },
                targetTotal: ''
            }
        };
    };

    const computePaperStats = (paper) => {
        const qs = Array.isArray(paper?.questions) ? paper.questions : [];
        const getQScore = (q) => {
            if (!q) return 0;
            if (q.type === 'material') {
                const subs = Array.isArray(q.subQuestions) ? q.subQuestions : [];
                return subs.reduce((s, it) => s + (Number(it?.score) || 0), 0);
            }
            return Number(q.score) || 0;
        };
        const getQCount = (q) => {
            if (!q) return 0;
            if (q.type === 'material') {
                const subs = Array.isArray(q.subQuestions) ? q.subQuestions : [];
                return subs.length || 0;
            }
            return 1;
        };
        const questionCount = qs.reduce((s, q) => s + getQCount(q), 0);
        const totalScore = qs.reduce((s, q) => s + getQScore(q), 0);
        return { questionCount, totalScore: Math.round(totalScore * 10) / 10 };
    };

    const ensureStubQuestionBank = () => {
        if (window.QuestionBankManager && Array.isArray(window.QuestionBankManager.questions) && Array.isArray(window.QuestionBankManager.groups)) return;
        const savedGroups = loadJson('questionBankGroups:v1', null);
        const groups = Array.isArray(savedGroups) && savedGroups.length ? savedGroups : [
            { id: 0, name: '未分组', children: [] },
            { id: 1, name: '公共课', children: [{ id: 11, name: '数学', children: [{ id: 111, name: '微积分', children: [] }, { id: 112, name: '线性代数', children: [] }] }, { id: 12, name: '英语', children: [] }] },
            { id: 2, name: '专业课', children: [{ id: 21, name: 'Python基础', children: [] }, { id: 22, name: '数据分析', children: [] }, { id: 23, name: 'Web开发', children: [] }] }
        ];
        window.QuestionBankManager = {
            currentGroup: 0,
            groups,
            questions: [],
            getToday,
            renderGroupTree: () => {},
            renderQuestionList: () => {}
        };
    };

    const setTitle = (name) => {
        const el = document.getElementById('paper-library-editor-title');
        if (!el) return;
        el.textContent = String(name || '新建作业');
    };

    const upsertPaperToStore = (paperId, partial) => {
        const pid = String(paperId || '').trim();
        if (!pid) return;
        const map = loadJson(STORAGE_PAPER_MAP, {});
        const base = map && typeof map === 'object' ? map : {};
        const cur = base[pid] && typeof base[pid] === 'object' ? base[pid] : { id: pid };
        base[pid] = { ...cur, ...(partial && typeof partial === 'object' ? partial : {}) };
        saveJson(STORAGE_PAPER_MAP, base);
    };

    const readPaperFromStore = (paperId) => {
        const pid = String(paperId || '').trim();
        if (!pid) return null;
        const map = loadJson(STORAGE_PAPER_MAP, {});
        if (!map || typeof map !== 'object') return null;
        return map[pid] || null;
    };

    const init = () => {
        ensureStubQuestionBank();

        const backBtn = document.getElementById('hw-editor-back');
        if (backBtn) {
            backBtn.addEventListener('click', (e) => {
                e.preventDefault();
                e.stopPropagation();
                history.back();
            }, true);
        }

        const sidebarTitle = document.querySelector('#paper-library-editor-modal .paper-library-tree-title');
        if (sidebarTitle) sidebarTitle.textContent = '作业目录';

        const mode = qs().get('mode') || 'create';
        const groupId = Number(qs().get('groupId') || 0) || 0;
        const homeworkId = String(qs().get('homeworkId') || '').trim();
        const folderId = String(qs().get('folderId') || '').trim();

        const nameInput = document.getElementById('hw-paper-name');
        const descInput = document.getElementById('hw-paper-desc');
        const graderInput = document.getElementById('hw-paper-grader');
        const graderTip = document.getElementById('hw-paper-grader-tip');
        const graderPickBtn = document.getElementById('hw-paper-grader-pick');
        const btnSave = document.getElementById('paper-library-save');
        const btnPublish = document.getElementById('paper-library-publish');

        let draft = {
            mode: mode === 'edit' ? 'edit' : (mode === 'detail' ? 'detail' : 'create'),
            groupId,
            folderId: folderId || null,
            homeworkId,
            paperId: '',
            creator: 'admin'
        };

        let items = Array.isArray(loadJson(STORAGE_ITEMS, [])) ? loadJson(STORAGE_ITEMS, []) : [];
        let paperMap = loadJson(STORAGE_PAPER_MAP, {});
        if (!paperMap || typeof paperMap !== 'object') paperMap = {};
        let graderIds = [];

        const syncGraderUi = () => {
            const ids = Array.isArray(graderIds) ? graderIds.map(String).filter(Boolean) : [];
            const people = window.PaperOrgPicker?.resolvePeople?.(ids) || [];
            const names = people.map(p => String(p.name || '')).filter(Boolean);
            const text = names.join('、');
            if (graderInput) {
                graderInput.value = text;
                graderInput.title = text;
            }
            if (graderTip) graderTip.textContent = names.length ? `已选择：${text}` : '未选择';
        };

        if (draft.mode === 'edit' || draft.mode === 'detail') {
            const it = items.find(x => String(x.id) === homeworkId) || null;
            if (!it) {
                window.UiDialog?.toast?.('作业不存在或已删除', { type: 'warning' });
                history.back();
                return;
            }
            draft.groupId = Number(it.groupId) || 0;
            draft.paperId = String(it.paperId || '').trim();
            if (nameInput) nameInput.value = String(it.name || '');
            if (descInput) descInput.value = String(it.description || '');
            graderIds = Array.isArray(it.graderIds) ? it.graderIds.map(String).filter(Boolean) : [];
            syncGraderUi();
            setTitle(draft.mode === 'detail' ? '作业详情' : String(it.name || '作业编辑'));
            if (!draft.paperId || !paperMap[draft.paperId]) {
                const paper = createNormalPaperDraft(String(it.name || '新建作业'));
                paperMap[paper.id] = paper;
                draft.paperId = paper.id;
                items = items.map(x => String(x.id) === homeworkId ? { ...x, paperId: paper.id } : x);
                saveJson(STORAGE_ITEMS, items);
            }
        } else {
            if (nameInput) nameInput.value = '新建作业';
            if (descInput) descInput.value = '';
            graderIds = [];
            syncGraderUi();
            setTitle('新建作业');
            const paper = createNormalPaperDraft('新建作业');
            paperMap[paper.id] = paper;
            draft.paperId = paper.id;
        }

        saveJson(STORAGE_PAPER_MAP, paperMap);

        if (nameInput) {
            if (draft.mode === 'detail') {
                nameInput.disabled = true;
            } else {
                nameInput.addEventListener('input', () => {
                    const name = String(nameInput.value || '').trim() || '新建作业';
                    setTitle(name);
                    upsertPaperToStore(draft.paperId, { name });
                });
            }
        }
        if (descInput) {
            if (draft.mode === 'detail') {
                descInput.disabled = true;
            } else {
                descInput.addEventListener('input', () => {
                    const description = String(descInput.value || '');
                    saveJson('homeworkEditorDraftDesc', description);
                });
            }
        }

        const syncPublishDisabled = () => {
            const nameEmpty = !String(nameInput?.value || '').trim();
            if (btnPublish && nameEmpty) btnPublish.disabled = true;
        };

        const persistHomeworkToBackend = (action) => {
            try {
                const paper = readPaperFromStore(draft.paperId);
                if (!paper) return;
                ensureItemMaterialized(paper);
                const name = String(nameInput?.value || '').trim() || '新建作业';
                const description = String(descInput?.value || '');
                const body = {
                    id: String(draft.homeworkId || ''),
                    name,
                    description,
                    status: action === 'publish' ? 'published' : 'draft',
                    groupId: Number(draft.groupId) || 0,
                    folderId: draft.folderId,
                    paperId: String(draft.paperId || ''),
                    graderIds: Array.isArray(graderIds) ? graderIds.slice() : [],
                    createdBy: String(draft.creator || 'admin'),
                    paper
                };
                apiRequest('/api/homeworks/upsert', { method: 'POST', body: JSON.stringify(body) })
                    .then(() => {
                        if (action !== 'publish') return null;
                        return apiRequest(`/api/homeworks/${encodeURIComponent(String(draft.homeworkId || ''))}/publish`, { method: 'POST' });
                    })
                    .catch(() => {});
            } catch {
            }
        };

        const interceptSaveOrPublish = (btn, action) => {
            if (!btn) return;
            btn.addEventListener('click', (e) => {
                const name = String(nameInput?.value || '').trim();
                if (!name) {
                    e.preventDefault();
                    e.stopPropagation();
                    if (typeof e.stopImmediatePropagation === 'function') e.stopImmediatePropagation();
                    window.UiDialog?.toast?.('请先补全必填字段后再发布', { type: 'error' });
                    return;
                }
                upsertPaperToStore(draft.paperId, { name });
                persistHomeworkToBackend(action);
            }, true);
        };

        if (draft.mode !== 'detail') {
            interceptSaveOrPublish(btnSave, 'save');
            interceptSaveOrPublish(btnPublish, 'publish');
        } else {
            if (btnSave) btnSave.style.display = 'none';
            if (btnPublish) btnPublish.style.display = 'none';
            if (graderPickBtn) graderPickBtn.style.display = 'none';
            if (graderInput) graderInput.disabled = true;
        }

        const ensureItemMaterialized = (paper) => {
            const name = String(nameInput?.value || '').trim() || '新建作业';
            const description = String(descInput?.value || '');
            const stats = computePaperStats(paper);
            const today = getToday();

            if (draft.mode === 'edit') {
                const idx = items.findIndex(x => String(x.id) === String(draft.homeworkId));
                if (idx !== -1) {
                    items[idx] = {
                        ...items[idx],
                        name,
                        description,
                        groupId: Number.isFinite(Number(items[idx].groupId)) ? Number(items[idx].groupId) : draft.groupId,
                        folderId: items[idx].folderId == null ? draft.folderId : items[idx].folderId,
                        paperId: draft.paperId,
                        questionCount: stats.questionCount,
                        totalScore: stats.totalScore,
                        graderIds: Array.isArray(graderIds) ? graderIds.slice() : [],
                        updatedAt: today
                    };
                }
                saveJson(STORAGE_ITEMS, items);
                return;
            }

            const hwId = `hw-${Date.now()}`;
            items.unshift({
                id: hwId,
                groupId: draft.groupId,
                folderId: draft.folderId,
                name,
                description,
                questionCount: stats.questionCount,
                totalScore: stats.totalScore || 100,
                refCount: 0,
                updatedAt: today,
                creator: draft.creator,
                paperId: draft.paperId,
                graderIds: Array.isArray(graderIds) ? graderIds.slice() : []
            });
            draft.mode = 'edit';
            draft.homeworkId = hwId;
            saveJson(STORAGE_ITEMS, items);
            const st = loadJson(STORAGE_STATE, {});
            saveJson(STORAGE_STATE, { ...(st && typeof st === 'object' ? st : {}), currentGroup: draft.groupId });
        };

        if (draft.mode !== 'detail') {
            window.addEventListener('paper-library:changed', (e) => {
                const paper = e?.detail?.paper;
                if (!paper || String(paper.id || '') !== String(draft.paperId)) return;
                const name = String(nameInput?.value || '').trim() || '新建作业';
                upsertPaperToStore(draft.paperId, { ...paper, name });
                ensureItemMaterialized(paper);
            });
        }

        const materializeByCurrentPaper = () => {
            const paper = readPaperFromStore(draft.paperId);
            if (!paper) return;
            ensureItemMaterialized(paper);
        };

        if (graderPickBtn && draft.mode !== 'detail') {
            graderPickBtn.addEventListener('click', async (e) => {
                e.preventDefault();
                e.stopPropagation();
                const picker = window.PaperOrgPicker?.open;
                if (!picker) {
                    window.UiDialog?.toast?.('组织框架组件未加载', { type: 'warning' });
                    return;
                }
                // 需求文档 5.1.1.13：阅卷人必须从后端真实组织（role=teacher）选择，避免前端拿到学生列表或演示数据。
                const picked = await picker({ title: '选择阅卷人', initialSelectedIds: graderIds, role: 'teacher' });
                if (!picked) return;
                graderIds = Array.isArray(picked) ? picked.map(String).filter(Boolean) : [];
                syncGraderUi();
                materializeByCurrentPaper();
            });
        }
        if (graderInput && draft.mode !== 'detail') {
            graderInput.addEventListener('click', () => graderPickBtn?.click());
        }

        const editorModal = document.getElementById('paper-library-editor-modal');
        if (editorModal) {
            const mo = new MutationObserver(() => {
                if (editorModal.classList.contains('hidden')) history.back();
            });
            mo.observe(editorModal, { attributes: true, attributeFilter: ['class'] });
        }

        if (!window.PaperLibrary?.openEditorById) {
            window.UiDialog?.toast?.('试卷编辑模块未加载', { type: 'warning' });
            return;
        }
        window.PaperLibrary.openEditorById(draft.paperId);
        if (draft.mode === 'detail') {
            window.setTimeout(() => {
                const addBtn = document.getElementById('paper-library-add-question');
                const aiBtn = document.getElementById('paper-library-ai-generate');
                const importBtn = document.getElementById('paper-library-import-bank');
                if (addBtn) addBtn.style.display = 'none';
                if (aiBtn) aiBtn.style.display = 'none';
                if (importBtn) importBtn.style.display = 'none';
                const scorePanel = document.getElementById('paper-library-score-panel');
                if (scorePanel) scorePanel.style.pointerEvents = 'none';
                const questionEditor = document.getElementById('paper-library-question-editor');
                if (questionEditor) questionEditor.style.pointerEvents = 'none';
            }, 80);
        }

        if (btnPublish) btnPublish.textContent = '发布作业';
        if (btnSave) btnSave.textContent = '保存草稿';

        const initName = String(nameInput?.value || '').trim() || '新建作业';
        setTitle(initName);
        syncGraderUi();

        if (draft.mode !== 'detail') {
            upsertPaperToStore(draft.paperId, { name: initName });
            syncPublishDisabled();
            const tick = window.setInterval(() => {
                const name = String(nameInput?.value || '').trim() || '新建作业';
                setTitle(name);
                syncPublishDisabled();
            }, 200);
            window.addEventListener('beforeunload', () => {
                window.clearInterval(tick);
            });
        }
    };

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', init);
    } else {
        init();
    }
})();
