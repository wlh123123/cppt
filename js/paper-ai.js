document.addEventListener('DOMContentLoaded', () => {
    const typeLabels = {
        single: '单选题',
        multi: '多选题',
        judge: '判断题',
        blank: '填空题',
        essay: '问答题',
        material: '材料题'
    };

    const params = new URLSearchParams(window.location.search || '');
    let paperId = params.get('paperId') || '';
    const isCopy = params.get('copy') === '1';

    // 前后端对接说明：
    // - 试卷读取：GET /api/papers/{paperId}
    // - 试卷保存：POST /api/papers/upsert（PaperUpsertReq）
    // - 写入题库（可选）：POST /api/questions/upsert（逐题写入；后端暂无 batch-upsert 接口）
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

    const savePayload = () => { };

    const payload = { paper: { id: paperId }, questions: [] };

    const hydratePayloadFromBackend = async () => {
        if (!paperId) {
            paperId = `paper-${Date.now()}`;
            payload.paper = payload.paper || {};
            payload.paper.id = paperId;
            try {
                const u = new URL(location.href);
                u.searchParams.set('paperId', paperId);
                history.replaceState(null, '', u.toString());
            } catch {
            }
        }
        try {
            const paper = await apiRequest(`/api/papers/${encodeURIComponent(paperId)}`);
            if (paper && typeof paper === 'object') {
                payload.paper = { ...(payload.paper || {}), ...(paper || {}) };
                if (Array.isArray(paper.questions)) payload.questions = paper.questions;
                if (isCopy) payload.paper.id = '';
                return;
            }
        } catch {
        }
        try {
            payload.paper = payload.paper || {};
            payload.paper.id = paperId;
            payload.paper.name = payload.paper.name || 'AI 生成试卷';
            payload.paper.type = payload.paper.type || 'evaluation';
            const paperDoc = { ...(payload.paper || {}), id: paperId, name: payload.paper.name, type: payload.paper.type, questions: payload.questions || [] };
            const markingPaper = window.QuestionSchemaAdapter?.paperToMarkingPaper?.(paperDoc) || null;
            await apiRequest('/api/papers/upsert', {
                method: 'POST',
                body: JSON.stringify({
                    id: paperId,
                    name: payload.paper.name,
                    type: String(payload.paper.type || 'evaluation'),
                    status: 'draft',
                    paper: paperDoc,
                    markingPaper,
                    groupId: 999999,
                    folderId: null
                })
            });
        } catch {
        }
    };

    const titleEl = document.getElementById('paper-ai-title');
    const subEl = document.getElementById('paper-ai-sub');
    const sectionsEl = document.getElementById('paper-ai-nav-sections');
    const stemListEl = document.getElementById('paper-ai-stem-list');

    const backEl = document.getElementById('paper-ai-back');
    const returnEl = document.getElementById('paper-ai-return');
    const saveEl = document.getElementById('paper-ai-save');
    const moveUpEl = document.getElementById('paper-ai-move-up');
    const moveDownEl = document.getElementById('paper-ai-move-down');
    const deleteEl = document.getElementById('paper-ai-delete');

    const saveModalEl = document.getElementById('paper-ai-save-confirm-modal');
    const saveCloseEl = document.getElementById('paper-ai-save-close');
    const saveDraftOnlyEl = document.getElementById('paper-ai-save-draft-only');
    const saveWithBankEl = document.getElementById('paper-ai-save-with-bank');

    const tabs = document.querySelectorAll('[data-paper-ai-tab]');
    const detailPanelEl = document.getElementById('paper-ai-detail-panel');
    const settingsPanelEl = document.getElementById('paper-ai-settings-panel');
    const settingNameEl = document.getElementById('paper-ai-setting-name');
    const settingModelEl = document.getElementById('paper-ai-setting-model');
    const settingTotalScoreEl = document.getElementById('paper-ai-setting-total-score');
    const settingDurationEl = document.getElementById('paper-ai-setting-duration');
    const settingExamStartEl = document.getElementById('paper-ai-setting-exam-start');
    const settingExamEndEl = document.getElementById('paper-ai-setting-exam-end');
    const visibilitySummaryEl = document.getElementById('paper-ai-visibility-summary');

    let currentIndex = -1;
    const originalById = {};
    let expandedId = null;

    const parseDateTime = (s) => {
        if (!s) return null;
        const d = new Date(String(s));
        if (isNaN(d.getTime())) return null;
        return d;
    };

    const computeStatus = () => {
        const raw = String(payload.paper?.status || '').trim();
        if (raw === 'published' || raw === '已发布') return '已发布';
        return '未发布';
    };

    const persistExamTime = () => { };

    const loadExamTime = () => { };

    const renderMeta = () => {
        if (titleEl) titleEl.textContent = payload.paper?.name || 'AI 生成试卷';
        payload.paper = payload.paper || {};
        payload.paper.status = computeStatus();
        if (subEl) subEl.textContent = `AI 智能组卷 · ${payload.paper.status || '未发布'}`;
    };

    const renderSettings = () => {
        if (settingNameEl) settingNameEl.value = payload.paper?.name || '';
        if (settingModelEl) settingModelEl.value = payload.paper?.model || payload.paper?.modelName || '';
        if (settingTotalScoreEl) settingTotalScoreEl.value = payload.paper?.totalScore != null ? String(payload.paper.totalScore) : '';
        if (settingDurationEl) settingDurationEl.value = payload.paper?.duration != null ? String(payload.paper.duration) : '';
        if (settingExamStartEl) settingExamStartEl.value = payload.paper?.examStart || '';
        if (settingExamEndEl) settingExamEndEl.value = payload.paper?.examEnd || '';
        const visibility = payload.paper?.visibility === 'private' ? 'private' : 'public';
        document.querySelectorAll('input[name="paper-ai-visibility"]').forEach(el => {
            el.checked = el.value === visibility;
        });
        const selected = Array.isArray(payload.paper?.privateTargets) ? payload.paper.privateTargets : [];
        if (visibilitySummaryEl) {
            visibilitySummaryEl.textContent = visibility === 'private' ? (selected.length ? `已选择 ${selected.length} 人` : '已设置为私有，请选择可见对象') : '';
        }
        if (isCopy) {
            try {
                settingNameEl?.removeAttribute('readonly');
                settingTotalScoreEl?.removeAttribute('readonly');
            } catch {
            }
        }
    };

    const setActiveTab = (key) => {
        tabs.forEach(btn => {
            const isActive = btn.dataset.paperAiTab === key;
            btn.classList.toggle('active', isActive);
        });
        if (detailPanelEl) detailPanelEl.classList.toggle('hidden', key !== 'detail');
        if (settingsPanelEl) settingsPanelEl.classList.toggle('hidden', key !== 'settings');
        if (key === 'settings') {
            renderSettings();
        }
    };

    const groupByType = () => {
        const grouped = {};
        (payload.questions || []).forEach((q, idx) => {
            const t = q.type || 'single';
            (grouped[t] = grouped[t] || []).push({ idx });
        });
        return grouped;
    };

    const renderNav = () => {
        if (!sectionsEl) return;
        sectionsEl.innerHTML = '';
        const grouped = groupByType();
        const order = ['single', 'multi', 'judge', 'blank', 'essay', 'material'];
        order.forEach(type => {
            const items = grouped[type];
            if (!items || !items.length) return;
            const section = document.createElement('div');
            section.className = 'paper-ai-nav-section';
            const title = document.createElement('div');
            title.className = 'paper-ai-nav-section-title';
            title.textContent = `${typeLabels[type]}（${items.length}）`;
            const grid = document.createElement('div');
            grid.className = 'paper-ai-nav-grid';
            items.forEach(({ idx }) => {
                const btn = document.createElement('button');
                btn.type = 'button';
                btn.className = 'paper-ai-num' + (idx === currentIndex ? ' active' : '');
                btn.textContent = String(idx + 1);
                btn.addEventListener('click', () => {
                    setCurrentIndex(idx);
                });
                grid.appendChild(btn);
            });
            section.appendChild(title);
            section.appendChild(grid);
            sectionsEl.appendChild(section);
        });
    };

    const getTypeLabel = (t) => typeLabels[t] || '题目';

    const setCurrentIndex = (index) => {
        if (!payload.questions || index < 0 || index >= payload.questions.length) return;
        currentIndex = index;
        expandedId = payload.questions[index]?.id || null;
        renderMeta();
        renderNav();
        renderStemList();
        scrollToStemItem(index);
    };

    const renderStemList = () => {
        if (!stemListEl) return;
        stemListEl.innerHTML = '';
        const list = payload.questions || [];
        if (!list.length) {
            const empty = document.createElement('div');
            empty.style.color = 'var(--text-secondary)';
            empty.style.fontSize = '13px';
            empty.textContent = '暂无题目，请先生成题目。';
            stemListEl.appendChild(empty);
            return;
        }
        list.forEach((q, idx) => {
            const item = document.createElement('div');
            const isExpanded = expandedId && q.id === expandedId;
            item.className = 'paper-ai-stem-item' + (idx === currentIndex ? ' active' : '');
            item.id = `paper-ai-stem-item-${idx}`;
            const title = (q.stem || '').split('\n').find(Boolean) || `第 ${idx + 1} 题`;
            item.innerHTML = `
                <div class="paper-ai-stem-item-top">
                    <div class="paper-ai-stem-item-left">
                        <span class="paper-ai-stem-item-no">${idx + 1}</span>
                        <span class="paper-ai-stem-item-type">${getTypeLabel(q.type)}</span>
                        <span class="paper-ai-stem-item-title" id="paper-ai-stem-title-${idx}">${title}</span>
                    </div>
                    <span class="paper-ai-stem-item-score" id="paper-ai-stem-score-${idx}">${Number(q.score) || 0} 分</span>
                </div>
                <div class="paper-ai-stem-item-stem" id="paper-ai-stem-preview-${idx}">${q.stem || ''}</div>
                <div class="paper-ai-stem-item-detail ${isExpanded ? '' : 'hidden'}" id="paper-ai-stem-detail-${idx}"></div>
            `;
            const top = item.querySelector('.paper-ai-stem-item-top');
            top?.addEventListener('click', () => {
                if (expandedId && q.id === expandedId) {
                    expandedId = null;
                    renderStemList();
                    renderNav();
                    renderMeta();
                    return;
                }
                currentIndex = idx;
                expandedId = q.id;
                renderStemList();
                renderNav();
                renderMeta();
                scrollToStemItem(idx);
            });
            stemListEl.appendChild(item);

            if (isExpanded) {
                const detail = document.getElementById(`paper-ai-stem-detail-${idx}`);
                if (detail) {
                    renderInlineEditor(q, idx, detail);
                }
            }
        });
    };

    const scrollToStemItem = (index) => {
        const el = document.getElementById(`paper-ai-stem-item-${index}`);
        if (!el) return;
        el.scrollIntoView({ block: 'nearest' });
    };

    const snapshotQuestion = (q) => {
        const options = Array.isArray(q.options) ? q.options.map(o => ({
            label: o.label,
            text: o.text,
            correct: o.correct === true
        })) : [];
        const abilities = Array.isArray(q.abilities) ? [...q.abilities] : [];
        return JSON.stringify({
            type: q.type,
            stem: q.stem || '',
            answer: q.answer || '',
            explain: q.explain || '',
            score: Number(q.score) || 0,
            options,
            abilities
        });
    };

    const initOriginalSnapshots = () => {
        (payload.questions || []).forEach(q => {
            if (!q || !q.id) return;
            if (originalById[q.id]) return;
            originalById[q.id] = snapshotQuestion(q);
        });
    };

    const renderAbilities = (list) => {
        if (!abilitiesEl) return;
        abilitiesEl.innerHTML = '';
        (list || []).forEach(name => {
            const span = document.createElement('span');
            span.className = 'qb-tag';
            span.textContent = name;
            abilitiesEl.appendChild(span);
        });
        if (!list || !list.length) {
            const empty = document.createElement('span');
            empty.style.color = 'var(--text-secondary)';
            empty.style.fontSize = '13px';
            empty.textContent = '未绑定能力点';
            abilitiesEl.appendChild(empty);
        }
    };

    const renderOptions = (q) => {
        if (!optionsEl || !optionsBlockEl) return;
        const isObjective = q && (q.type === 'single' || q.type === 'multi' || q.type === 'judge');
        if (!isObjective) {
            optionsBlockEl.style.display = 'none';
            optionsEl.innerHTML = '';
            return;
        }
        optionsBlockEl.style.display = 'block';
        optionsEl.innerHTML = '';
        const isMulti = q.type === 'multi';
        (q.options || []).forEach((opt, idx) => {
            const row = document.createElement('div');
            row.className = 'paper-ai-option';
            const label = document.createElement('div');
            label.className = 'paper-ai-option-label';
            label.textContent = opt.label || String.fromCharCode(65 + idx);

            const input = document.createElement('input');
            input.type = 'text';
            input.className = 'form-input';
            input.value = opt.text || '';
            input.addEventListener('input', () => {
                opt.text = input.value;
                savePayload(payload);
            });

            const correctWrap = document.createElement('label');
            correctWrap.className = 'paper-ai-option-correct';
            const correct = document.createElement('input');
            correct.type = isMulti ? 'checkbox' : 'radio';
            correct.name = 'paper-ai-correct';
            correct.checked = opt.correct === true;
            correct.addEventListener('change', () => {
                if (!isMulti) {
                    (q.options || []).forEach(o => { o.correct = false; });
                }
                opt.correct = correct.checked;
                savePayload(payload);
                renderOptions(q);
            });
            const text = document.createElement('span');
            text.textContent = '正确答案';
            correctWrap.appendChild(correct);
            correctWrap.appendChild(text);

            row.appendChild(label);
            row.appendChild(input);
            row.appendChild(correctWrap);
            optionsEl.appendChild(row);
        });
    };

    const clearEditor = () => {
        currentIndex = -1;
        expandedId = null;
        renderNav();
        renderMeta();
        renderStemList();
    };

    const moveWithinSameType = (direction) => {
        if (!payload.questions || currentIndex < 0) return;
        const current = payload.questions[currentIndex];
        if (!current) return;
        const step = direction === 'up' ? -1 : 1;
        for (let i = currentIndex + step; i >= 0 && i < payload.questions.length; i += step) {
            if (payload.questions[i]?.type === current.type) {
                const tmp = payload.questions[i];
                payload.questions[i] = current;
                payload.questions[currentIndex] = tmp;
                currentIndex = i;
                savePayload(payload);
                renderNav();
                renderMeta();
                renderStemList();
                return;
            }
        }
    };

    const deleteCurrent = () => {
        if (!payload.questions || currentIndex < 0) return;
        const deletingId = payload.questions[currentIndex]?.id;
        payload.questions.splice(currentIndex, 1);
        if (!payload.questions.length) {
            savePayload(payload);
            clearEditor();
            return;
        }
        if (currentIndex >= payload.questions.length) {
            currentIndex = payload.questions.length - 1;
        }
        if (expandedId && deletingId === expandedId) {
            expandedId = null;
        }
        savePayload(payload);
        renderNav();
        renderMeta();
        renderStemList();
    };

    const renderInlineEditor = (q, index, container) => {
        container.innerHTML = '';

        const abilities = Array.isArray(q.abilities) ? q.abilities : [];
        const options = Array.isArray(q.options) ? q.options : [];
        const isObjective = q.type === 'single' || q.type === 'multi' || q.type === 'judge';

        const body = document.createElement('div');
        body.className = 'paper-ai-question-body';

        const blockStem = document.createElement('div');
        blockStem.className = 'paper-ai-block';
        blockStem.innerHTML = `
            <div class="paper-ai-block-title">题干</div>
            <textarea class="form-textarea paper-ai-stem" placeholder="请输入题干"></textarea>
        `;
        const stemTa = blockStem.querySelector('textarea');
        if (stemTa) {
            stemTa.value = q.stem || '';
            stemTa.addEventListener('input', () => {
                q.stem = stemTa.value;
                savePayload(payload);
                const title = (q.stem || '').split('\n').find(Boolean) || `第 ${index + 1} 题`;
                const titleEl = document.getElementById(`paper-ai-stem-title-${index}`);
                if (titleEl) titleEl.textContent = title;
                const previewEl = document.getElementById(`paper-ai-stem-preview-${index}`);
                if (previewEl) previewEl.textContent = q.stem || '';
            });
        }
        body.appendChild(blockStem);

        const blockOptions = document.createElement('div');
        blockOptions.className = 'paper-ai-block';
        blockOptions.innerHTML = `
            <div class="paper-ai-block-title">选项（客观题）</div>
            <div class="paper-ai-options"></div>
        `;
        const optsWrap = blockOptions.querySelector('.paper-ai-options');
        if (!isObjective) {
            blockOptions.style.display = 'none';
        } else if (optsWrap) {
            const isMulti = q.type === 'multi';
            optsWrap.innerHTML = '';
            options.forEach((opt, idx) => {
                const row = document.createElement('div');
                row.className = 'paper-ai-option';
                const label = document.createElement('div');
                label.className = 'paper-ai-option-label';
                label.textContent = opt.label || String.fromCharCode(65 + idx);

                const input = document.createElement('input');
                input.type = 'text';
                input.className = 'form-input';
                input.value = opt.text || '';
                input.addEventListener('input', () => {
                    opt.text = input.value;
                    savePayload(payload);
                });

                const correctWrap = document.createElement('label');
                correctWrap.className = 'paper-ai-option-correct';
                const correct = document.createElement('input');
                correct.type = isMulti ? 'checkbox' : 'radio';
                correct.name = `paper-ai-correct-${q.id}`;
                correct.checked = opt.correct === true;
                correct.addEventListener('change', () => {
                    if (!isMulti) {
                        options.forEach(o => { o.correct = false; });
                    }
                    opt.correct = correct.checked;
                    savePayload(payload);
                    renderStemList();
                });
                const text = document.createElement('span');
                text.textContent = '正确答案';
                correctWrap.appendChild(correct);
                correctWrap.appendChild(text);

                row.appendChild(label);
                row.appendChild(input);
                row.appendChild(correctWrap);
                optsWrap.appendChild(row);
            });
        }
        body.appendChild(blockOptions);

        const blockAnswer = document.createElement('div');
        blockAnswer.className = 'paper-ai-block';
        blockAnswer.innerHTML = `
            <div class="paper-ai-block-title">答案与解析</div>
            <div class="form-row">
                <div class="form-group col-half">
                    <label>标准答案</label>
                    <textarea class="form-textarea" placeholder="请输入标准答案"></textarea>
                </div>
                <div class="form-group col-half">
                    <label>解析</label>
                    <textarea class="form-textarea" placeholder="请输入解析"></textarea>
                </div>
            </div>
        `;
        const ansTa = blockAnswer.querySelectorAll('textarea')[0];
        const expTa = blockAnswer.querySelectorAll('textarea')[1];
        if (ansTa) {
            ansTa.value = q.answer || '';
            ansTa.addEventListener('input', () => {
                q.answer = ansTa.value;
                savePayload(payload);
            });
        }
        if (expTa) {
            expTa.value = q.explain || '';
            expTa.addEventListener('input', () => {
                q.explain = expTa.value;
                savePayload(payload);
            });
        }
        body.appendChild(blockAnswer);

        const blockMeta = document.createElement('div');
        blockMeta.className = 'paper-ai-block';
        blockMeta.innerHTML = `
            <div class="paper-ai-block-title">关联能力点与分值</div>
            <div class="form-row">
                <div class="form-group col-half">
                    <label>关联能力点</label>
                    <div class="tag-selector"></div>
                </div>
                <div class="form-group col-half">
                    <label>分值</label>
                    <input type="number" class="form-input" placeholder="分值">
                </div>
            </div>
        `;
        const tagBox = blockMeta.querySelector('.tag-selector');
        if (tagBox) {
            tagBox.innerHTML = '';
            if (abilities.length) {
                abilities.forEach(name => {
                    const span = document.createElement('span');
                    span.className = 'qb-tag';
                    span.textContent = name;
                    tagBox.appendChild(span);
                });
            } else {
                const empty = document.createElement('span');
                empty.style.color = 'var(--text-secondary)';
                empty.style.fontSize = '13px';
                empty.textContent = '未绑定能力点';
                tagBox.appendChild(empty);
            }
        }
        const scoreInput = blockMeta.querySelector('input');
        if (scoreInput) {
            scoreInput.value = q.score != null ? String(q.score) : '';
            scoreInput.addEventListener('input', () => {
                q.score = Number(scoreInput.value || 0);
                savePayload(payload);
                renderMeta();
                const scoreEl = document.getElementById(`paper-ai-stem-score-${index}`);
                if (scoreEl) scoreEl.textContent = `${Number(q.score) || 0} 分`;
            });
        }
        body.appendChild(blockMeta);

        container.appendChild(body);
    };

    const bindSettings = () => {
        if (isCopy && settingNameEl) {
            settingNameEl.addEventListener('input', () => {
                payload.paper = payload.paper || {};
                payload.paper.name = settingNameEl.value || '';
                if (payload.config) payload.config.name = payload.paper.name;
                savePayload(payload);
                renderMeta();
            });
        }
        if (isCopy && settingTotalScoreEl) {
            settingTotalScoreEl.addEventListener('input', () => {
                payload.paper = payload.paper || {};
                payload.paper.totalScore = Number(settingTotalScoreEl.value || 0) || 0;
                savePayload(payload);
                renderSettings();
            });
        }
        if (settingDurationEl) {
            settingDurationEl.addEventListener('input', () => {
                payload.paper = payload.paper || {};
                payload.paper.duration = Number(settingDurationEl.value || 0);
                savePayload(payload);
            });
        }
        if (settingExamStartEl) {
            settingExamStartEl.addEventListener('input', () => {
                payload.paper = payload.paper || {};
                payload.paper.examStart = settingExamStartEl.value || '';
                persistExamTime();
                savePayload(payload);
                renderMeta();
            });
        }
        if (settingExamEndEl) {
            settingExamEndEl.addEventListener('input', () => {
                payload.paper = payload.paper || {};
                payload.paper.examEnd = settingExamEndEl.value || '';
                persistExamTime();
                savePayload(payload);
                renderMeta();
            });
        }

        const applyVisibility = async (next) => {
            const prevVisibility = payload.paper?.visibility === 'private' ? 'private' : 'public';
            const prevTargets = Array.isArray(payload.paper?.privateTargets) ? payload.paper.privateTargets.slice() : [];
            payload.paper = payload.paper || {};

            if (next === 'public') {
                payload.paper.visibility = 'public';
                payload.paper.privateTargets = [];
                savePayload(payload);
                renderSettings();
                return;
            }

            const picker = window.PaperOrgPicker?.open;
            if (typeof picker !== 'function') {
                payload.paper.visibility = prevVisibility;
                payload.paper.privateTargets = prevTargets;
                savePayload(payload);
                renderSettings();
                return;
            }

            const selected = await picker({ title: '选择私有可见对象', initialSelectedIds: prevTargets });
            if (!selected) {
                payload.paper.visibility = prevVisibility;
                payload.paper.privateTargets = prevTargets;
                savePayload(payload);
                renderSettings();
                return;
            }

            payload.paper.visibility = 'private';
            payload.paper.privateTargets = selected;
            savePayload(payload);
            renderSettings();
        };

        document.querySelectorAll('input[name="paper-ai-visibility"]').forEach(el => {
            el.addEventListener('change', () => {
                if (!el.checked) return;
                applyVisibility(el.value === 'private' ? 'private' : 'public');
            });
        });
    };

    const goBack = () => {
        history.back();
    };

    backEl?.addEventListener('click', goBack);
    returnEl?.addEventListener('click', goBack);

    moveUpEl?.addEventListener('click', () => moveWithinSameType('up'));
    moveDownEl?.addEventListener('click', () => moveWithinSameType('down'));
    deleteEl?.addEventListener('click', () => deleteCurrent());

    const openSaveModal = () => {
        if (isCopy) {
            saveAndReturn(false).catch(() => {});
            return;
        }
        if (saveModalEl) saveModalEl.classList.remove('hidden');
    };
    const closeSaveModal = () => {
        if (saveModalEl) saveModalEl.classList.add('hidden');
    };

    saveEl?.addEventListener('click', openSaveModal);
    saveCloseEl?.addEventListener('click', closeSaveModal);

    const applySourceMarks = () => {
        (payload.questions || []).forEach(q => {
            if (!q || !q.id) return;
            if (!q.source) q.source = 'AI_GENERATED';
        });
    };

    const saveAndReturn = async (writeToBank) => {
        applySourceMarks();
        payload.paper = payload.paper || {};
        closeSaveModal();

        const id0 = String(payload.paper?.id || paperId || '').trim();
        const finalId = (isCopy || !id0) ? `paper-${Date.now()}` : id0;
        payload.paper.id = finalId;
        payload.paper.name = String(payload.paper?.name || '').trim() || 'AI 生成试卷';

        const type = String(payload.paper?.type || '').trim() || 'evaluation';
        const statusRaw = String(payload.paper?.status || '').trim();
        const status = (statusRaw === 'published' || statusRaw === '已发布') ? 'published' : 'draft';
        const paperDoc = { ...(payload.paper || {}), id: finalId, name: payload.paper.name, type, questions: payload.questions || [] };
        const markingPaper = window.QuestionSchemaAdapter?.paperToMarkingPaper?.(paperDoc) || null;
        const groupId = payload.paper?.groupId != null ? Number(payload.paper.groupId) : 999999;
        const folderId = payload.paper?.folderId != null ? String(payload.paper.folderId) : null;

        // 1) 保存试卷到后端（试卷库）
        await apiRequest('/api/papers/upsert', {
            method: 'POST',
            body: JSON.stringify({
                id: finalId,
                name: payload.paper.name,
                type,
                status,
                paper: paperDoc,
                markingPaper,
                groupId,
                folderId
            })
        });

        // 2) 可选：把试卷题目写入题库（逐题 upsert）
        if (writeToBank) {
            for (const q of (payload.questions || [])) {
                if (!q || !q.id) continue;
                const body = { ...q, source: q.source || 'AI_GENERATED', groupId, folderId };
                await apiRequest('/api/questions/upsert', { method: 'POST', body: JSON.stringify(body) });
            }
        }

        savePayload(payload);
        window.location.href = `paper-ai-save-result.html?${new URLSearchParams({ paperId: finalId }).toString()}`;
    };

    saveDraftOnlyEl?.addEventListener('click', () => saveAndReturn(false).catch(() => {}));
    saveWithBankEl?.addEventListener('click', () => saveAndReturn(true).catch(() => {}));

    tabs.forEach(btn => {
        btn.addEventListener('click', () => {
            setActiveTab(btn.dataset.paperAiTab);
        });
    });

    hydratePayloadFromBackend().finally(() => {
        renderMeta();
        renderNav();
        initOriginalSnapshots();
        bindSettings();
        setActiveTab('detail');
        if (payload.questions && payload.questions.length) {
            currentIndex = 0;
            renderStemList();
        } else {
            clearEditor();
        }
        loadExamTime();
        renderMeta();
    });
    setInterval(() => {
        const next = computeStatus();
        if (payload.paper && payload.paper.status !== next) {
            payload.paper.status = next;
            savePayload(payload);
            renderMeta();
        }
    }, 30000);
});
