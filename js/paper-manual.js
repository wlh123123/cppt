document.addEventListener('DOMContentLoaded', () => {
    const params = new URLSearchParams(window.location.search || '');
    let paperName = params.get('name') || '手动组卷试卷';
    let plannedTotalScore = Number(params.get('totalScore') || 0);
    let paperId = params.get('paperId') || '';

    // 前后端对接说明：
    // - 题库拉取：GET /api/questions（用于“从题库选择/系统抽题”）
    // - 分组拉取：GET /api/library/groups?type=question（用于题库分组筛选）
    // - 试卷读取：GET /api/papers/{paperId}（直接打开编辑页也能加载试卷题目）
    // - 试卷保存：POST /api/papers/upsert（PaperUpsertReq）
    const API_BASE = (location.protocol === 'file:' || location.origin === 'null') ? 'http://localhost:8080' : '';
    const API_CREDENTIALS = API_BASE ? 'omit' : 'include';
    const apiRequest = async (url, options) => {
        const tokenName = String(sessionStorage.getItem('tokenName') || 'satoken').trim() || 'satoken';
        const tokenValue = String(sessionStorage.getItem('tokenValue') || '').trim();
        const headers = { 'Content-Type': 'application/json' };
        if (tokenValue) headers[tokenName] = tokenValue;
        const res = await fetch(`${API_BASE}${url}`, { method: 'GET', credentials: API_CREDENTIALS, headers, ...(options || {}) });
        const text = await res.text();
        let json;
        try { json = JSON.parse(text); } catch { json = null; }
        if (!res.ok) throw new Error(`HTTP ${res.status}`);
        if (json && typeof json === 'object' && Object.prototype.hasOwnProperty.call(json, 'code')) {
            if (json.code === 40100) throw new Error('未登录');
            if (json.code !== 0) throw new Error(String(json.message || '请求失败'));
            return json.data;
        }
        return json;
    };

    const nameEl = document.getElementById('manual-paper-name');
    if (nameEl) nameEl.textContent = '试卷详情';

    const summaryEl = document.getElementById('manual-summary');
    const settingNameEl = document.getElementById('manual-setting-name');
    const settingModelEl = document.getElementById('manual-setting-model');
    const settingTotalScoreEl = document.getElementById('manual-setting-total-score');
    const settingDurationEl = document.getElementById('manual-setting-duration');
    const settingExamStartEl = document.getElementById('manual-setting-exam-start');
    const settingExamEndEl = document.getElementById('manual-setting-exam-end');
    const visibilitySummaryEl = document.getElementById('paper-manual-visibility-summary');
    if (settingNameEl) settingNameEl.value = paperName;
    if (settingModelEl) settingModelEl.value = params.get('modelName') || '';
    if (settingTotalScoreEl) settingTotalScoreEl.value = plannedTotalScore ? String(plannedTotalScore) : '';

    // 离线兜底分组（后端对接后会被 /api/library/groups?type=question 覆盖）
    let groups = [
        { id: 'all', name: '全部习题' },
        { id: 'python', name: 'Python基础' },
        { id: 'web', name: 'Web开发' },
        { id: 'math', name: '数学' }
    ];

    // 离线兜底题目（后端对接后会被 /api/questions 覆盖）
    let questions = [
        { id: 1001, group: 'python', name: 'Python中用于定义函数的关键字是？', level: '中等', type: '单选题', score: 2 },
        { id: 1002, group: 'python', name: '以下属于Python数据类型的是？', level: '中等', type: '多选题', score: 2 },
        { id: 1003, group: 'web', name: 'HTML是编程语言。', level: '简单', type: '判断题', score: 1 },
        { id: 1004, group: 'math', name: '请简述微积分的基本定理。', level: '困难', type: '问答题', score: 5 }
    ];

    let systemPool = (() => {
        const seed = [
            ...questions,
            { id: 2001, group: 'python', name: 'Python列表推导式的基本形式是？', level: '简单', type: '单选题', score: 2 },
            { id: 2002, group: 'python', name: '解释装饰器的作用与使用场景。', level: '困难', type: '问答题', score: 5 },
            { id: 2003, group: 'python', name: '以下哪些是可变类型？', level: '中等', type: '多选题', score: 2 },
            { id: 2004, group: 'web', name: 'CSS 中用于设置弹性布局的属性是？', level: '简单', type: '单选题', score: 2 },
            { id: 2005, group: 'web', name: 'HTTP 状态码 404 表示资源不存在。', level: '简单', type: '判断题', score: 1 },
            { id: 2006, group: 'web', name: '简述同源策略与 CORS。', level: '中等', type: '问答题', score: 5 },
            { id: 2007, group: 'math', name: '求导：f(x)=x^2 的导数是？', level: '简单', type: '单选题', score: 2 },
            { id: 2008, group: 'math', name: '判断：若 a>b 且 b>c，则 a>c。', level: '简单', type: '判断题', score: 1 },
            { id: 2009, group: 'math', name: '填空：圆的面积公式为 ____ 。', level: '简单', type: '填空题', score: 2 },
            { id: 2010, group: 'web', name: '填空：HTML 的超链接标签为 ____ 。', level: '简单', type: '填空题', score: 2 },
            { id: 2011, group: 'python', name: '判断：Python 是强类型语言。', level: '中等', type: '判断题', score: 1 }
        ];
        return seed;
    })();

    let activeGroup = 'all';
    let keyword = '';
    let paperQuestions = [];
    let expandedId = null;
    let paperVisibility = 'public';
    let privateTargets = [];

    const isCopy = params.get('copy') === '1';
    if (isCopy) {
        try {
            settingNameEl?.removeAttribute('readonly');
            settingTotalScoreEl?.removeAttribute('readonly');
        } catch {
        }
    }

    // 纯线上模式：不使用 sessionStorage 草稿/时间配置兜底，试卷数据统一以后端为准。

    const typeLabels = {
        single: '单选题',
        multi: '多选题',
        judge: '判断题',
        blank: '填空题',
        essay: '问答题',
        material: '材料题'
    };
    const diffLabels = { easy: '简单', medium: '中等', hard: '困难' };

    const hydrateFromBackend = async () => {
        // 1) 分组：用于“按分组筛选题目”
        try {
            const g = await apiRequest('/api/library/groups?type=question');
            const out = [{ id: 'all', name: '全部习题' }];
            const stack = Array.isArray(g) ? g.slice() : [];
            while (stack.length) {
                const cur = stack.shift();
                if (!cur || typeof cur !== 'object') continue;
                const id = cur.id != null ? String(cur.id) : '';
                const name = String(cur.name || '');
                if (id && name && id !== 'all') out.push({ id, name });
                const children = Array.isArray(cur.children) ? cur.children : [];
                children.forEach(ch => stack.push(ch));
            }
            if (out.length > 1) groups = out;
        } catch {
        }

        // 2) 题库：用于“从题库选择/系统抽题”
        try {
            const list = await apiRequest('/api/questions');
            const arr = Array.isArray(list) ? list : [];
            const mapped = arr.map(q => {
                const id = String(q?.id || '');
                const groupId = q?.groupId != null ? String(q.groupId) : '0';
                const stem = String(q?.stem || q?.title || '');
                const type = String(q?.type || '');
                const difficulty = String(q?.difficulty || '');
                const score = Number(q?.score || 0) || 0;
                return {
                    id,
                    group: groupId,
                    name: stem || id,
                    level: diffLabels[difficulty] || (difficulty || '中等'),
                    type: typeLabels[type] || type || '单选题',
                    score,
                    _raw: q
                };
            }).filter(x => x.id);
            if (mapped.length) {
                questions = mapped;
                systemPool = mapped;
            }
        } catch {
        }

        // 3) 试卷：允许通过 paperId 直接打开并加载后端试卷
        try {
            if (paperId) {
                const p = await apiRequest(`/api/papers/${encodeURIComponent(paperId)}`);
                if (p && typeof p === 'object') {
                    if (p.name) paperName = String(p.name);
                    if (settingNameEl) settingNameEl.value = paperName;
                    if (Array.isArray(p.questions)) paperQuestions = p.questions.map(x => ({ ...(x || {}) }));
                }
            }
        } catch {
        }
    };

    const groupListEl = document.getElementById('manual-group-list');
    const groupSearchEl = document.getElementById('manual-group-search');
    const questionSearchEl = document.getElementById('manual-question-search');
    const tableBodyEl = document.getElementById('manual-question-table-body');
    const selectAllEl = document.getElementById('manual-select-all');
    const navSectionsEl = document.getElementById('manual-nav-sections');
    const detailPanelEl = document.getElementById('paper-manual-detail-panel');
    const settingsPanelEl = document.getElementById('paper-manual-settings-panel');

    const updateSummary = () => {
        if (!summaryEl) return;
        const count = paperQuestions.length;
        const total = paperQuestions.reduce((sum, q) => sum + (q.score || 0), 0);
        summaryEl.textContent = `共 ${count} 道，总计 ${total} 分`;
    };

    const parseDateTime = (s) => {
        if (!s) return null;
        const d = new Date(String(s));
        if (isNaN(d.getTime())) return null;
        return d;
    };

    const computeStatusFromExamTime = (examStart, examEnd) => {
        return '未发布';
    };

    const loadExamTimeConfig = () => ({ examStart: '', examEnd: '' });
    const persistExamTimeConfig = () => { };

    document.getElementById('manual-save')?.addEventListener('click', async () => {
        if (!paperId) {
            const id = `paper-${Date.now()}`;
            try {
                const u = new URL(location.href);
                u.searchParams.set('paperId', id);
                history.replaceState(null, '', u.toString());
            } catch {
            }
            paperId = id;
        }
        const examStart = settingExamStartEl ? settingExamStartEl.value : '';
        const examEnd = settingExamEndEl ? settingExamEndEl.value : '';
        const status = computeStatusFromExamTime(examStart, examEnd);
        const payload = {
            paper: {
                id: paperId,
                name: paperName,
                totalScore: plannedTotalScore,
                duration: Number(settingDurationEl ? settingDurationEl.value : 0) || 0,
                mode: '手动组卷',
                status,
                examStart,
                examEnd,
                visibility: paperVisibility,
                privateTargets
            },
            questions: paperQuestions
        };
        persistExamTimeConfig(examStart, examEnd);
        try {
            // 保存到后端试卷库（对接 /api/papers/upsert）
            const id0 = String(payload.paper?.id || paperId || '').trim();
            const finalId = (isCopy || !id0) ? `paper-${Date.now()}` : id0;
            const name = String(payload.paper?.name || '').trim() || '手动组卷试卷';
            const type = String(params.get('paperType') || (params.get('modelName') ? 'evaluation' : 'regular'));
            const backendStatus = (String(payload.paper?.status || '') === '已发布' || String(payload.paper?.status || '') === 'published') ? 'published' : 'draft';
            const paperDoc = {
                id: finalId,
                name,
                type,
                questions: Array.isArray(paperQuestions) ? paperQuestions : [],
                totalScore: payload.paper?.totalScore ?? null,
                duration: payload.paper?.duration ?? null,
                mode: '手动组卷'
            };
            const markingPaper = window.QuestionSchemaAdapter?.paperToMarkingPaper?.(paperDoc) || null;
            await apiRequest('/api/papers/upsert', {
                method: 'POST',
                body: JSON.stringify({
                    id: finalId,
                    name,
                    type,
                    status: backendStatus,
                    paper: paperDoc,
                    markingPaper,
                    groupId: 999999,
                    folderId: null
                })
            });
        } catch {
        }
        history.back();
    });

    const setActiveTab = (key) => {
        document.querySelectorAll('[data-paper-manual-tab]').forEach(btn => {
            btn.classList.toggle('active', btn.dataset.paperManualTab === key);
        });
        if (detailPanelEl) detailPanelEl.classList.toggle('hidden', key !== 'detail');
        if (settingsPanelEl) settingsPanelEl.classList.toggle('hidden', key !== 'settings');
        if (key === 'settings') {
            if (settingNameEl) settingNameEl.value = paperName;
            if (settingTotalScoreEl) settingTotalScoreEl.value = plannedTotalScore ? String(plannedTotalScore) : '';
            document.querySelectorAll('input[name="paper-manual-visibility"]').forEach(el => {
                el.checked = el.value === paperVisibility;
            });
            if (visibilitySummaryEl) {
                visibilitySummaryEl.textContent = paperVisibility === 'private' ? (privateTargets.length ? `已选择 ${privateTargets.length} 人` : '已设置为私有，请选择可见对象') : '';
            }
        }
    };

    document.querySelectorAll('[data-paper-manual-tab]').forEach(btn => {
        btn.addEventListener('click', () => setActiveTab(btn.dataset.paperManualTab));
    });

    if (settingDurationEl) {
        settingDurationEl.addEventListener('input', () => {
        });
    }

    const persistDraft = () => { };

    if (isCopy && settingNameEl) {
        settingNameEl.addEventListener('input', () => {
            paperName = settingNameEl.value || '';
            persistDraft();
        });
    }

    if (isCopy && settingTotalScoreEl) {
        settingTotalScoreEl.addEventListener('input', () => {
            plannedTotalScore = Number(settingTotalScoreEl.value || 0) || 0;
            persistDraft();
        });
    }

    const initialExam = loadExamTimeConfig();
    if (settingExamStartEl && !settingExamStartEl.value) settingExamStartEl.value = initialExam.examStart;
    if (settingExamEndEl && !settingExamEndEl.value) settingExamEndEl.value = initialExam.examEnd;
    if (settingExamStartEl) {
        settingExamStartEl.addEventListener('input', () => {
            persistExamTimeConfig(settingExamStartEl.value, settingExamEndEl ? settingExamEndEl.value : '');
        });
    }
    if (settingExamEndEl) {
        settingExamEndEl.addEventListener('input', () => {
            persistExamTimeConfig(settingExamStartEl ? settingExamStartEl.value : '', settingExamEndEl.value);
        });
    }

    const applyVisibility = async (next) => {
        const prevVisibility = paperVisibility;
        const prevTargets = Array.isArray(privateTargets) ? privateTargets.slice() : [];

        if (next === 'public') {
            paperVisibility = 'public';
            privateTargets = [];
            if (visibilitySummaryEl) visibilitySummaryEl.textContent = '';
            persistDraft();
            return;
        }

        const picker = window.PaperOrgPicker?.open;
        if (typeof picker !== 'function') {
            paperVisibility = prevVisibility;
            privateTargets = prevTargets;
            persistDraft();
            return;
        }

        const selected = await picker({ title: '选择私有可见对象', initialSelectedIds: prevTargets });
        if (!selected) {
            paperVisibility = prevVisibility;
            privateTargets = prevTargets;
            document.querySelectorAll('input[name="paper-manual-visibility"]').forEach(el => {
                el.checked = el.value === paperVisibility;
            });
            if (visibilitySummaryEl) {
                visibilitySummaryEl.textContent = paperVisibility === 'private' ? (privateTargets.length ? `已选择 ${privateTargets.length} 人` : '已设置为私有，请选择可见对象') : '';
            }
            persistDraft();
            return;
        }

        paperVisibility = 'private';
        privateTargets = selected;
        if (visibilitySummaryEl) visibilitySummaryEl.textContent = `已选择 ${privateTargets.length} 人`;
        persistDraft();
    };

    document.querySelectorAll('input[name="paper-manual-visibility"]').forEach(el => {
        el.addEventListener('change', () => {
            if (!el.checked) return;
            applyVisibility(el.value === 'private' ? 'private' : 'public');
        });
    });

    const getTypeLabel = (type) => typeLabels[String(type || '')] || (type || '题目');

    const scrollToItem = (index) => {
        const el = document.getElementById(`manual-stem-item-${index}`);
        if (!el) return;
        el.scrollIntoView({ block: 'nearest' });
    };

    const renderNav = () => {
        if (!navSectionsEl) return;
        navSectionsEl.innerHTML = '';
        const byType = {};
        paperQuestions.forEach((q, idx) => {
            const t = String(q?.type || '题目');
            (byType[t] = byType[t] || []).push(idx);
        });
        Object.keys(byType).forEach(type => {
            const indices = byType[type];
            const section = document.createElement('div');
            section.className = 'paper-ai-nav-section';
            const title = document.createElement('div');
            title.className = 'paper-ai-nav-section-title';
            title.textContent = `${getTypeLabel(type)}（${indices.length}）`;
            const grid = document.createElement('div');
            grid.className = 'paper-ai-nav-grid';
            indices.forEach(idx => {
                const btn = document.createElement('button');
                btn.type = 'button';
                btn.className = 'paper-ai-num';
                btn.textContent = String(idx + 1);
                btn.addEventListener('click', () => {
                    scrollToItem(idx);
                });
                grid.appendChild(btn);
            });
            section.appendChild(title);
            section.appendChild(grid);
            navSectionsEl.appendChild(section);
        });
    };

    const renderPaperQuestions = () => {
        const listEl = document.getElementById('manual-question-list');
        if (!listEl) return;
        listEl.innerHTML = '';
        if (!paperQuestions.length) {
            return;
        }
        paperQuestions.forEach((q, index) => {
            const item = document.createElement('div');
            const isExpanded = expandedId === q.id;
            item.className = 'paper-ai-stem-item' + (isExpanded ? ' active' : '');
            item.id = `manual-stem-item-${index}`;
            const stem0 = String(q?.stem || q?.name || '');
            const title = stem0.split('\n').find(Boolean) || `第 ${index + 1} 题`;
            item.innerHTML = `
                <div class="paper-ai-stem-item-top">
                    <div class="paper-ai-stem-item-left">
                        <span class="paper-ai-stem-item-no">${index + 1}</span>
                        <span class="paper-ai-stem-item-type">${getTypeLabel(q.type)}</span>
                        <span class="paper-ai-stem-item-title">${title}</span>
                    </div>
                    <span class="paper-ai-stem-item-score">${q.score || 0} 分</span>
                </div>
                <div class="paper-ai-stem-item-stem">${stem0}</div>
                <div class="paper-ai-stem-item-detail ${isExpanded ? '' : 'hidden'}">
                    <div class="paper-ai-question-body">
                        <div class="paper-ai-block">
                            <div class="paper-ai-block-title">题干</div>
                            <textarea class="form-textarea paper-ai-stem" data-field="stem"></textarea>
                        </div>
                        <div class="paper-ai-block">
                            <div class="paper-ai-block-title">题目信息</div>
                            <div class="form-row">
                                <div class="form-group col-half">
                                    <label>题型</label>
                                    <input type="text" class="form-input" data-field="type" readonly>
                                </div>
                                <div class="form-group col-half">
                                    <label>难度</label>
                                    <input type="text" class="form-input" data-field="level" readonly>
                                </div>
                            </div>
                        </div>
                        <div class="paper-ai-block">
                            <div class="paper-ai-block-title">分值</div>
                            <input type="number" class="form-input" data-field="score" min="0" step="1">
                        </div>
                    </div>
                </div>
            `;
            const top = item.querySelector('.paper-ai-stem-item-top');
            top?.addEventListener('click', () => {
                expandedId = expandedId === q.id ? null : q.id;
                renderPaperQuestions();
            });

            const stemTa = item.querySelector('textarea[data-field="stem"]');
            if (stemTa) {
                stemTa.value = stem0;
                stemTa.addEventListener('input', () => {
                    q.stem = stemTa.value;
                    const titleEl = item.querySelector('.paper-ai-stem-item-title');
                    if (titleEl) titleEl.textContent = String(q.stem || '').split('\n').find(Boolean) || `第 ${index + 1} 题`;
                    const preview = item.querySelector('.paper-ai-stem-item-stem');
                    if (preview) preview.textContent = String(q.stem || '');
                });
            }
            const typeInput = item.querySelector('input[data-field="type"]');
            if (typeInput) typeInput.value = getTypeLabel(q.type);
            const levelInput = item.querySelector('input[data-field="level"]');
            if (levelInput) levelInput.value = diffLabels[String(q?.difficulty || '')] || q.level || '';
            const scoreInput = item.querySelector('input[data-field="score"]');
            if (scoreInput) {
                scoreInput.value = String(q.score || 0);
                scoreInput.addEventListener('input', () => {
                    q.score = Number(scoreInput.value || 0);
                    const scoreEl = item.querySelector('.paper-ai-stem-item-score');
                    if (scoreEl) scoreEl.textContent = `${q.score || 0} 分`;
                    updateSummary();
                });
            }
            listEl.appendChild(item);
        });
    };

    const renderGroups = () => {
        if (!groupListEl) return;
        groupListEl.innerHTML = '';
        groups.forEach(g => {
            if (groupSearchEl && groupSearchEl.value && !g.name.includes(groupSearchEl.value.trim())) {
                if (g.id !== 'all') return;
            }
            const div = document.createElement('div');
            div.className = 'manual-group-item' + (g.id === activeGroup ? ' active' : '');
            div.textContent = g.name;
            div.onclick = () => {
                activeGroup = g.id;
                renderGroups();
                renderQuestions();
            };
            groupListEl.appendChild(div);
        });
    };

    const renderQuestions = () => {
        if (!tableBodyEl) return;
        tableBodyEl.innerHTML = '';
        const filtered = questions.filter(q => {
            if (activeGroup !== 'all' && q.group !== activeGroup) return false;
            if (keyword && !q.name.includes(keyword)) return false;
            return true;
        });

        if (!filtered.length) {
            const tr = document.createElement('tr');
            tr.innerHTML = `<td colspan="4" style="text-align:center;color:var(--text-secondary);">暂无题目</td>`;
            tableBodyEl.appendChild(tr);
            return;
        }

        filtered.forEach(q => {
            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td><input type="checkbox" data-question-id="${q.id}"></td>
                <td title="${q.name}">${q.name}</td>
                <td>${q.level}</td>
                <td>${q.type}</td>
            `;
            tableBodyEl.appendChild(tr);
        });
    };

    if (groupSearchEl) {
        groupSearchEl.addEventListener('input', () => {
            renderGroups();
        });
    }

    if (questionSearchEl) {
        questionSearchEl.addEventListener('input', () => {
            keyword = questionSearchEl.value.trim();
            renderQuestions();
        });
    }

    if (selectAllEl) {
        selectAllEl.addEventListener('change', () => {
            const checkboxes = tableBodyEl ? tableBodyEl.querySelectorAll('input[type="checkbox"][data-question-id]') : [];
            checkboxes.forEach(cb => {
                cb.checked = selectAllEl.checked;
            });
        });
    }

    const openBtn = document.getElementById('btn-manual-select');
    const modal = document.getElementById('manual-select-modal');

    if (openBtn && modal) {
        openBtn.addEventListener('click', () => {
            modal.classList.remove('hidden');
            renderGroups();
            renderQuestions();
        });
    }

    document.querySelectorAll('[data-close-manual-select]').forEach(btn => {
        btn.addEventListener('click', () => {
            if (modal) modal.classList.add('hidden');
        });
    });

    const confirmBtn = document.getElementById('manual-select-confirm');
    if (confirmBtn && modal) {
        confirmBtn.addEventListener('click', () => {
            const selected = [];
            const checkboxes = tableBodyEl ? tableBodyEl.querySelectorAll('input[type="checkbox"][data-question-id]:checked') : [];
            checkboxes.forEach(cb => {
                const id = String(cb.getAttribute('data-question-id') || '');
                const q = questions.find(item => String(item.id) === id);
                if (q) selected.push(q);
            });
            selected.forEach(q => {
                const raw = q?._raw && typeof q._raw === 'object' ? q._raw : q;
                const pid = String(raw?.id || q?.id || '');
                if (!pid) return;
                if (!paperQuestions.find(p => String(p?.id || '') === pid)) {
                    paperQuestions.push({ ...raw });
                }
            });
            renderPaperQuestions();
            renderNav();
            updateSummary();
            modal.classList.add('hidden');
        });
    }

    const systemModal = document.getElementById('manual-system-modal');
    const systemGroupListEl = document.getElementById('manual-system-group-list');
    const systemGroupSearchEl = document.getElementById('manual-system-group-search');
    const systemCountsEl = document.getElementById('manual-system-counts');
    const systemScopeGroupEl = document.getElementById('manual-system-scope-group');
    const systemScopeCountEl = document.getElementById('manual-system-scope-count');
    const systemDifficultyEl = document.getElementById('manual-system-difficulty');
    const systemConfirmBtn = document.getElementById('manual-system-confirm');

    let systemActiveGroup = 'all';
    let systemBusy = false;
    let systemDifficulty = new Set(['简单', '中等', '困难']);

    const typeOrder = ['单选题', '多选题', '判断题', '填空题', '问答题', '材料题'];

    const getScopePool = () => {
        const filteredByGroup = systemActiveGroup === 'all' ? systemPool : systemPool.filter(q => q.group === systemActiveGroup);
        return filteredByGroup.filter(q => systemDifficulty.has(q.level));
    };

    const countByType = (pool) => {
        const map = {};
        pool.forEach(q => {
            map[q.type] = (map[q.type] || 0) + 1;
        });
        return map;
    };

    const renderSystemGroups = () => {
        if (!systemGroupListEl) return;
        systemGroupListEl.innerHTML = '';
        const keyword = systemGroupSearchEl ? systemGroupSearchEl.value.trim() : '';
        groups.forEach(g => {
            if (keyword && g.id !== 'all' && !g.name.includes(keyword)) return;
            const div = document.createElement('div');
            div.className = 'manual-group-item' + (g.id === systemActiveGroup ? ' active' : '');
            div.textContent = g.name;
            div.onclick = () => {
                systemActiveGroup = g.id;
                renderSystemGroups();
                renderSystemCounts();
            };
            systemGroupListEl.appendChild(div);
        });
    };

    const renderSystemCounts = () => {
        if (!systemCountsEl) return;
        const pool = getScopePool();
        const byType = countByType(pool);
        if (systemScopeGroupEl) systemScopeGroupEl.textContent = groups.find(g => g.id === systemActiveGroup)?.name || '全部习题';
        if (systemScopeCountEl) systemScopeCountEl.textContent = `共 ${pool.length} 道`;
        systemCountsEl.innerHTML = '';
        typeOrder.forEach(t => {
            const avail = byType[t] || 0;
            if (avail === 0) return;
            const row = document.createElement('div');
            row.className = 'manual-system-count-row';
            row.innerHTML = `
                <div class="left">
                    <div class="type">${t}</div>
                    <div class="avail">可抽 ${avail} 道</div>
                </div>
                <div class="right">
                    <span class="text-secondary">抽</span>
                    <input type="number" min="0" step="1" value="0" data-draw-type="${t}" data-avail="${avail}">
                    <span class="text-secondary">道</span>
                </div>
            `;
            systemCountsEl.appendChild(row);
        });
        if (!systemCountsEl.children.length) {
            const empty = document.createElement('div');
            empty.style.color = 'var(--text-secondary)';
            empty.style.fontSize = '13px';
            empty.textContent = '当前范围暂无可抽题目';
            systemCountsEl.appendChild(empty);
        }
    };

    const openSystemModal = () => {
        if (!systemModal) return;
        systemBusy = false;
        systemActiveGroup = 'all';
        systemDifficulty = new Set(['简单', '中等', '困难']);
        if (systemGroupSearchEl) systemGroupSearchEl.value = '';
        renderSystemGroups();
        if (systemDifficultyEl) {
            systemDifficultyEl.querySelectorAll('input[type="checkbox"]').forEach(cb => {
                cb.checked = true;
            });
        }
        renderSystemCounts();
        systemModal.classList.remove('hidden');
    };

    const closeSystemModal = () => {
        if (!systemModal) return;
        if (systemBusy) return;
        systemModal.classList.add('hidden');
    };

    document.querySelectorAll('[data-close-manual-system]').forEach(btn => {
        btn.addEventListener('click', closeSystemModal);
    });

    if (systemGroupSearchEl) {
        systemGroupSearchEl.addEventListener('input', renderSystemGroups);
    }

    if (systemDifficultyEl) {
        systemDifficultyEl.addEventListener('change', () => {
            const next = new Set();
            systemDifficultyEl.querySelectorAll('input[type="checkbox"]').forEach(cb => {
                if (cb.checked) next.add(cb.value);
            });
            if (!next.size) {
                systemDifficultyEl.querySelector('input[type="checkbox"]')?.click();
                return;
            }
            systemDifficulty = next;
            renderSystemCounts();
        });
    }

    document.getElementById('btn-manual-system')?.addEventListener('click', openSystemModal);

    const shuffle = (arr) => {
        const a = [...arr];
        for (let i = a.length - 1; i > 0; i--) {
            const j = Math.floor(Math.random() * (i + 1));
            [a[i], a[j]] = [a[j], a[i]];
        }
        return a;
    };

    const startSystemDraw = () => {
        if (systemBusy) return;
        const pool = getScopePool();
        const byType = countByType(pool);
        const inputs = systemCountsEl ? systemCountsEl.querySelectorAll('input[data-draw-type]') : [];
        const request = {};
        let totalReq = 0;
        inputs.forEach(inp => {
            const t = inp.getAttribute('data-draw-type');
            const v = Math.max(0, parseInt(inp.value || '0', 10) || 0);
            if (t) request[t] = v;
            totalReq += v;
        });
        if (totalReq === 0) {
            window.UiDialog?.toast?.('请先设置抽题数量', { type: 'warning' });
            return;
        }
        for (const t of Object.keys(request)) {
            if ((byType[t] || 0) < request[t]) {
                window.UiDialog?.toast?.(`${t} 可抽数量不足`, { type: 'warning' });
                return;
            }
        }

        systemBusy = true;
        if (systemConfirmBtn) systemConfirmBtn.disabled = true;

        const existing = new Set(paperQuestions.map(q => String(q?.id || '')));
        const selected = [];

        typeOrder.forEach(t => {
            const n = request[t] || 0;
            if (!n) return;
            const candidates = shuffle(pool.filter(q => q.type === t && !existing.has(String(q?.id || ''))));
            for (let k = 0; k < n; k++) {
                const q = candidates[k];
                if (!q) break;
                const raw = q?._raw && typeof q._raw === 'object' ? q._raw : q;
                const id = String(raw?.id || q?.id || '');
                if (!id) continue;
                existing.add(id);
                selected.push({ ...raw });
            }
        });

        selected.forEach(q => {
            const id = String(q?.id || '');
            if (!id) return;
            if (!paperQuestions.find(p => String(p?.id || '') === id)) {
                paperQuestions.push({ ...q });
            }
        });

        renderPaperQuestions();
        renderNav();
        updateSummary();

        systemBusy = false;
        if (systemConfirmBtn) systemConfirmBtn.disabled = false;
        if (systemModal) systemModal.classList.add('hidden');
    };

    if (systemConfirmBtn) {
        systemConfirmBtn.addEventListener('click', startSystemDraw);
    }

    hydrateFromBackend().finally(() => {
        setActiveTab('detail');
        renderPaperQuestions();
        updateSummary();
        renderNav();
    });
});
