document.addEventListener('DOMContentLoaded', () => {
    const params = new URLSearchParams(window.location.search || '');
    const paperId = String(params.get('paperId') || '').trim();

    const titleEl = document.getElementById('paper-detail-title');
    const statusEl = document.getElementById('paper-detail-status');
    const typeEl = document.getElementById('paper-detail-type');
    const baseKvEl = document.getElementById('paper-detail-base-kv');
    const coverageSectionEl = document.getElementById('paper-detail-coverage');
    const coverageKpisEl = document.getElementById('paper-detail-coverage-kpis');
    const typeDistEl = document.getElementById('paper-detail-type-dist');
    const questionsBodyEl = document.getElementById('paper-detail-questions-body');
    const answerCardEl = document.getElementById('paper-detail-answer-card');
    const backBtn = document.getElementById('paper-detail-back');
    const editBtn = document.getElementById('paper-detail-edit');
    const copyBtn = document.getElementById('paper-detail-copy');
    const exportBtn = document.getElementById('paper-detail-export');

    backBtn?.addEventListener('click', () => {
        const url = new URL('index.html', window.location.href);
        url.searchParams.set('sub', 'paper-mgmt');
        window.location.href = url.toString();
    });

    const safe = (v) => (v == null || v === '' ? '-' : String(v));
    const escapeHtml = (s) => String(s ?? '').replace(/[&<>"']/g, (ch) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[ch]));

    // 后端优先：允许直接通过 /api/papers/{id} 打开试卷详情（不依赖 sessionStorage 缓存）。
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

    const parseDateTime = (s) => {
        if (!s) return null;
        const d = new Date(String(s));
        if (isNaN(d.getTime())) return null;
        return d;
    };

    const loadExamTimeConfig = (item) => {
        const id = String(item?.id || paperId || '');
        if (!id) return;
        try {
            const raw = sessionStorage.getItem(`paperTimeConfig:${id}`);
            if (!raw) return;
            const cfg = JSON.parse(raw);
            if (cfg && (cfg.examStart || cfg.examEnd)) {
                item.examStart = cfg.examStart || '';
                item.examEnd = cfg.examEnd || '';
            }
        } catch {
        }
    };

    const normalizeStatusText = (s) => {
        const raw = String(s || '').trim();
        if (!raw) return '未发布';
        if (raw === 'draft') return '未发布';
        if (raw === 'published') return '已发布';
        if (raw === '草稿') return '未发布';
        return raw;
    };

    const computeStatusFromExamTime = (item) => {
        const start = parseDateTime(item?.examStart);
        const end = parseDateTime(item?.examEnd);
        if (!start && !end) return normalizeStatusText(item?.status);
        return normalizeStatusText(item?.status);
    };

    const computeTotals = (paper) => {
        const p = paper || {};
        const questions = Array.isArray(p.questions) ? p.questions : [];
        const scorable = [];
        questions.forEach(q => {
            if (q && q.type === 'material') {
                (Array.isArray(q.subQuestions) ? q.subQuestions : []).forEach(sq => scorable.push(sq));
                return;
            }
            if (q) scorable.push(q);
        });
        const total = scorable.reduce((s, q) => {
            const v = Number(q?.score);
            return s + (Number.isFinite(v) ? v : 0);
        }, 0);
        return {
            total: Math.round(total * 10) / 10,
            scorableCount: scorable.length
        };
    };

    const computeTypeDistribution = (paper) => {
        const p = paper || {};
        const questions = Array.isArray(p.questions) ? p.questions : [];
        const counts = { single: 0, multi: 0, judge: 0, blank: 0, essay: 0, material: 0, sub: 0 };
        questions.forEach(q => {
            if (!q) return;
            if (q.type === 'material') {
                counts.material += 1;
                const subs = Array.isArray(q.subQuestions) ? q.subQuestions : [];
                counts.sub += subs.length;
                subs.forEach(sq => {
                    const t = String(sq?.type || '');
                    if (t in counts) counts[t] += 1;
                });
                return;
            }
            const t = String(q.type || '');
            if (t in counts) counts[t] += 1;
        });
        return counts;
    };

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

    const loadPaperLibraryStore = () => {
        try {
            const raw = sessionStorage.getItem('paperLibraryPapers');
            if (!raw) return [];
            const parsed = JSON.parse(raw);
            return Array.isArray(parsed) ? parsed : [];
        } catch {
            return [];
        }
    };

    const persistPaperLibraryStore = (items) => {
        try {
            sessionStorage.setItem('paperLibraryPapers', JSON.stringify(items || []));
        } catch {
        }
    };

    const loadLegacyPaperDetailPayload = () => {
        const key = paperId ? `paperDetailPayload:${paperId}` : 'paperDetailPayload';
        try {
            const raw = sessionStorage.getItem(key);
            if (!raw) return null;
            const payload = JSON.parse(raw);
            return payload?.paper || null;
        } catch {
            return null;
        }
    };

    const loadPaper = () => {
        if (paperId) {
            const map = loadPaperLibraryPaperMap();
            const paper = map && map[paperId];
            if (paper) return JSON.parse(JSON.stringify(paper));
        }
        const legacy = loadLegacyPaperDetailPayload();
        return legacy ? JSON.parse(JSON.stringify(legacy)) : null;
    };

    const getPaperTypeKey = (paper) => {
        const raw = String(paper?.paperType || paper?.type || '').trim();
        if (raw === 'evaluation' || raw === 'normal') return raw;
        return raw === '岗位测评试卷' ? 'evaluation' : 'normal';
    };

    const pad2 = (n) => String(n).padStart(2, '0');
    const fmtNow = () => {
        const d = new Date();
        const yyyy = d.getFullYear();
        const mm = pad2(d.getMonth() + 1);
        const dd = pad2(d.getDate());
        const hh = pad2(d.getHours());
        const mi = pad2(d.getMinutes());
        return `${yyyy}-${mm}-${dd} ${hh}:${mi}`;
    };

    const getTypeLabel = (t) => {
        const key = String(t || '');
        if (key === 'single') return '单选题';
        if (key === 'multi') return '多选题';
        if (key === 'judge') return '判断题';
        if (key === 'blank') return '填空题';
        if (key === 'essay') return '问答题';
        if (key === 'material') return '材料题';
        return key || '-';
    };

    const getDifficultyLabel = (d) => {
        const key = String(d || '').trim();
        const map = { easy: '简单', medium: '中等', hard: '难', veryhard: '较难' };
        return map[key] || (key || '-');
    };

    const formatAbility = (q) => {
        const dim = String(q?.tagDim || '').trim();
        const name = String(q?.tagName || '').trim();
        if (dim && name) return `${dim} / ${name}`;
        if (name) return name;
        const id = String(q?.tagId || '').trim();
        return id || '-';
    };

    const formatChoiceAnswer = (q) => {
        if (q?.type === 'single') return String(q?.answer || '').trim() || '-';
        if (q?.type === 'multi') {
            const arr = Array.isArray(q?.answer) ? q.answer : [];
            return arr.length ? arr.join('，') : '-';
        }
        return '-';
    };

    const formatJudgeAnswer = (q) => {
        if (q?.answer === true) return '正确';
        if (q?.answer === false) return '错误';
        return '-';
    };

    const buildOptionsText = (q) => {
        const options = Array.isArray(q?.options) ? q.options : [];
        if (!options.length) return '';
        return options.map((o, idx) => {
            const label = String(o?.label || '').trim() || String.fromCharCode(65 + idx);
            const text = String(o?.text || '').trim();
            return `${label}. ${text || '-'}`;
        }).join('\n');
    };

    const normalizeText = (v) => {
        const s = String(v ?? '').trim();
        return s ? s : '—';
    };

    const makeShortText = (text, maxChars = 140) => {
        const t = String(text ?? '');
        if (t.length <= maxChars) return t;
        return t.slice(0, maxChars) + '...';
    };

    const buildFieldHtml = (name, value, opts) => {
        const v = value == null ? '' : String(value);
        const trimmed = String(v).trim();
        const empty = !trimmed;
        const maxChars = Number(opts?.maxChars ?? 160);
        const long = !empty && trimmed.length > maxChars;
        const full = empty ? '—' : trimmed;
        const short = long ? makeShortText(trimmed, maxChars) : full;
        const key = String(opts?.key || '');
        return `
            <div class="pd-field" ${key ? `data-pd-field="${escapeHtml(key)}"` : ''}>
                <div class="pd-k">${escapeHtml(name)}</div>
                <div class="pd-v">
                    <div class="pd-text pd-text-short${long ? '' : ''}">${escapeHtml(short)}</div>
                    ${long ? `<div class="pd-text pd-text-full hidden">${escapeHtml(full)}</div>` : ''}
                    ${long ? `<button class="pd-toggle" type="button" data-pd-toggle>展开</button>` : ''}
                </div>
            </div>
        `;
    };

    const buildGroupHtml = (title, fieldsHtml) => {
        return `
            <div class="pd-group">
                <div class="pd-group-title">${escapeHtml(title)}</div>
                <div class="pd-fields">${fieldsHtml}</div>
            </div>
        `;
    };

    const buildQuestionDetailHtml = (q) => {
        const qq = q || {};
        const basicFields = [];
        basicFields.push(buildFieldHtml('题型', getTypeLabel(qq.type)));
        basicFields.push(buildFieldHtml('难度', getDifficultyLabel(qq.difficulty)));
        basicFields.push(buildFieldHtml('能力点', formatAbility(qq)));

        const contentFields = [];
        if (qq.type === 'material') {
            contentFields.push(buildFieldHtml('材料内容', normalizeText(qq.stem), { key: 'stem', maxChars: 220 }));
            const subs = Array.isArray(qq.subQuestions) ? qq.subQuestions : [];
            contentFields.push(buildFieldHtml('子题数', String(subs.length)));
        } else {
            contentFields.push(buildFieldHtml('题干', normalizeText(qq.stem), { key: 'stem', maxChars: 220 }));
        }

        if (qq.type === 'single' || qq.type === 'multi') {
            contentFields.push(buildFieldHtml('选项', normalizeText(buildOptionsText(qq)), { key: 'options', maxChars: 220 }));
            contentFields.push(buildFieldHtml('答案', normalizeText(formatChoiceAnswer(qq)), { key: 'answer', maxChars: 220 }));
        } else if (qq.type === 'judge') {
            contentFields.push(buildFieldHtml('答案', normalizeText(formatJudgeAnswer(qq)), { key: 'answer', maxChars: 220 }));
        } else if (qq.type === 'blank') {
            const blanks = Array.isArray(qq.blankAnswers) ? qq.blankAnswers : [];
            const blanksText = blanks.length
                ? blanks.map((a, i) => `第${i + 1}空：${String(a || '').trim() || '—'}`).join('\n')
                : '—';
            contentFields.push(buildFieldHtml('参考答案', blanksText, { key: 'blankAnswers', maxChars: 220 }));
        } else if (qq.type === 'essay') {
            contentFields.push(buildFieldHtml('参考答案', normalizeText(qq.refAnswer), { key: 'refAnswer', maxChars: 220 }));
            contentFields.push(buildFieldHtml('评判标准', normalizeText(qq.rubric), { key: 'rubric', maxChars: 220 }));
        }

        const analysisFields = [];
        analysisFields.push(buildFieldHtml('解析', normalizeText(qq.analysis), { key: 'analysis', maxChars: 220 }));

        let html = `<div class="pd-detail">`;
        html += buildGroupHtml('基本信息', basicFields.join(''));
        html += `<div class="pd-divider"></div>`;
        html += buildGroupHtml('题目内容', contentFields.join(''));
        html += `<div class="pd-divider"></div>`;
        html += buildGroupHtml('解析', analysisFields.join(''));

        if (qq.type === 'material') {
            const subs = Array.isArray(qq.subQuestions) ? qq.subQuestions : [];
            if (subs.length) {
                const subsHtml = subs.map((sq, i) => `
                    <div class="pd-sub-card">
                        <div class="pd-sub-title">子题 ${i + 1}</div>
                        ${buildQuestionDetailHtml(sq)}
                    </div>
                `).join('');
                html += `<div class="pd-divider"></div>`;
                html += `<div class="pd-group"><div class="pd-group-title">子题列表</div><div class="pd-sub-list">${subsHtml}</div></div>`;
            }
        }

        html += `</div>`;
        return html;
    };

    const renderTypeDist = (paper) => {
        if (!typeDistEl) return;
        const c = computeTypeDistribution(paper);
        const chips = [
            { k: '单选', v: c.single },
            { k: '多选', v: c.multi },
            { k: '判断', v: c.judge },
            { k: '填空', v: c.blank },
            { k: '问答', v: c.essay },
            { k: '材料', v: c.material, suffix: c.sub ? `/子题${c.sub}` : '' }
        ].filter(x => x.v > 0 || (x.k === '材料' && (c.material > 0 || c.sub > 0)));
        typeDistEl.innerHTML = chips.map(x => `
            <span class="paper-detail-type-chip">${escapeHtml(x.k)}<strong>${escapeHtml(String(x.v))}${escapeHtml(String(x.suffix || ''))}</strong></span>
        `).join('');
    };

    const getModelRowsMap = () => {
        try {
            const raw = sessionStorage.getItem('modelManagementModelRows');
            if (!raw) return {};
            const parsed = JSON.parse(raw);
            return parsed && typeof parsed === 'object' ? parsed : {};
        } catch {
            return {};
        }
    };

    const computeCoverage = (paper) => {
        const modelId = String(paper?.modelId || '');
        const rowsMap = getModelRowsMap();
        const rows = Array.isArray(rowsMap[modelId]) ? rowsMap[modelId] : [];
        const abilities = rows
            .filter(r => r && r.active !== false)
            .map(r => ({
                id: `${String(r.dim || '').trim()}::${String(r.name || '').trim()}`,
                dim: String(r.dim || '').trim(),
                name: String(r.name || '').trim(),
                weight: Number(r.manual) || 0
            }))
            .filter(a => a.dim && a.name);
        if (!abilities.length) return null;

        const idSet = new Set(abilities.map(a => a.id));
        const questions = Array.isArray(paper?.questions) ? paper.questions : [];
        const linked = [];
        questions.forEach(q => {
            if (!q) return;
            if (q.type === 'material') {
                (Array.isArray(q.subQuestions) ? q.subQuestions : []).forEach(sq => {
                    if (sq?.tagId) linked.push(String(sq.tagId));
                });
                return;
            }
            if (q.tagId) linked.push(String(q.tagId));
        });
        const linkedSet = new Set(linked.filter(Boolean));
        const covered = abilities.filter(a => linkedSet.has(a.id));
        const weightTotal = abilities.reduce((s, a) => s + (Number(a.weight) || 0), 0);
        const weightCovered = covered.reduce((s, a) => s + (Number(a.weight) || 0), 0);
        const weightCoveredPct = weightTotal > 0 ? Math.round((weightCovered / weightTotal) * 1000) / 10 : 0;
        return {
            coverText: `${covered.length}/${abilities.length}`,
            weightText: weightTotal > 0 ? `${weightCoveredPct}%` : '-'
        };
    };

    const renderBaseKv = (paper, statusText) => {
        if (!baseKvEl) return;
        const typeKey = getPaperTypeKey(paper);
        const totals = computeTotals(paper);
        const totalScore = Number.isFinite(Number(paper?.totalScore)) ? Number(paper.totalScore) : totals.total;
        const rows = [
            { k: '试卷编号', v: safe(paper?.id || paperId) },
            { k: '试卷名称', v: safe(paper?.name) },
            { k: '状态', v: safe(statusText) },
            { k: '总分', v: safe(totalScore) },
            { k: '题量', v: safe(totals.scorableCount) }
        ];
        if (paper?.examStart || paper?.examEnd) {
            const start = paper.examStart || '';
            const end = paper.examEnd || '';
            const fmt = (v) => String(v).replace('T', ' ');
            rows.push({ k: '考试时间', v: start && end ? `${fmt(start)} ~ ${fmt(end)}` : start ? `${fmt(start)} ~` : `~ ${fmt(end)}` });
        }
        if (paper?.createdAt) rows.push({ k: '创建时间', v: safe(paper.createdAt) });

        baseKvEl.innerHTML = rows.map(r => `
            <div class="paper-detail-kv-row">
                <div class="k">${escapeHtml(r.k)}</div>
                <div class="v">${escapeHtml(r.v)}</div>
            </div>
        `).join('');
    };

    const downloadJson = (obj, filename) => {
        try {
            const content = JSON.stringify(obj, null, 2);
            const blob = new Blob([content], { type: 'application/json;charset=utf-8' });
            const url = URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = url;
            a.download = filename;
            document.body.appendChild(a);
            a.click();
            a.remove();
            setTimeout(() => URL.revokeObjectURL(url), 1000);
        } catch {
            window.UiDialog?.toast?.('导出失败', { type: 'error' });
        }
    };

    const buildListItemFromPaper = (paper, override) => {
        const p = paper || {};
        const typeKey = getPaperTypeKey(p);
        const totals = computeTotals(p);
        const totalScore = Number.isFinite(Number(p?.totalScore)) ? Number(p.totalScore) : totals.total;
        const model = String(p.modelLabel || p.modelName || p.modelId || p.model || '').trim() || '—';
        return {
            id: String(override?.id || p.id || ''),
            name: String(override?.name || p.name || '').trim() || '未命名试卷',
            paperType: typeKey,
            status: '未发布',
            model: typeKey === 'evaluation' ? model : '—',
            totalScore,
            createdAt: String(override?.createdAt || p.createdAt || fmtNow())
        };
    };

    const renderCoverageBlock = (paper) => {
        if (!coverageSectionEl || !coverageKpisEl) return;
        const typeKey = getPaperTypeKey(paper);
        if (typeKey !== 'evaluation') {
            coverageSectionEl.classList.add('hidden');
            return;
        }
        const cov = computeCoverage(paper);
        if (!cov) {
            coverageSectionEl.classList.add('hidden');
            return;
        }
        coverageSectionEl.classList.remove('hidden');
        coverageKpisEl.innerHTML = [
            { k: '能力点覆盖', v: cov.coverText },
            { k: '权重覆盖', v: cov.weightText }
        ].map(x => `
            <div class="paper-detail-kpi">
                <div class="k">${escapeHtml(x.k)}</div>
                <div class="v">${escapeHtml(x.v)}</div>
            </div>
        `).join('');
    };

    const normalizeQuestionsForDisplay = (paper) => {
        const qs = Array.isArray(paper?.questions) ? paper.questions : [];
        if (!qs.length) return [];
        const rows = [];
        qs.forEach(q => {
            if (!q) return;
            if (q.type === 'material') {
                const subs = Array.isArray(q.subQuestions) ? q.subQuestions : [];
                const sum = subs.reduce((s, sq) => {
                    const v = Number(sq?.score);
                    return s + (Number.isFinite(v) ? v : 0);
                }, 0);
                rows.push({
                    id: String(q.id || ''),
                    kind: 'material',
                    typeKey: 'material',
                    typeLabel: subs.length ? `材料题（子题${subs.length}）` : '材料题',
                    stem: String(q.stem || ''),
                    score: Math.round(sum * 10) / 10,
                    ability: '',
                    detailHtml: buildQuestionDetailHtml(q)
                });
                return;
            }
            const score = Number.isFinite(Number(q.score)) ? Number(q.score) : 0;
            rows.push({
                id: String(q.id || ''),
                kind: 'q',
                typeKey: String(q.type || ''),
                typeLabel: getTypeLabel(q.type),
                stem: String(q.stem || ''),
                score,
                ability: String(q.tagName || '').trim(),
                detailHtml: buildQuestionDetailHtml(q)
            });
        });
        return rows;
    };

    const renderQuestionsTable = (paper) => {
        if (!questionsBodyEl) return;
        const list = normalizeQuestionsForDisplay(paper);
        let expandedId = '';

        const renderAnswerCard = () => {
            if (!answerCardEl) return;
            if (!list.length) {
                answerCardEl.innerHTML = `<div style="color:rgba(17,17,17,0.55);font-size:13px;">暂无题目</div>`;
                return;
            }
            const order = ['single', 'multi', 'judge', 'blank', 'essay', 'material'];
            const labelMap = {
                single: '单选题',
                multi: '多选题',
                judge: '判断题',
                blank: '填空题',
                essay: '问答题',
                material: '材料题'
            };
            const groups = new Map();
            list.forEach((q, idx) => {
                const key = q.typeKey || 'material';
                if (!groups.has(key)) groups.set(key, []);
                groups.get(key).push({ ...q, rowIndex: idx + 1 });
            });

            const groupKeys = order.filter(k => groups.has(k)).concat(Array.from(groups.keys()).filter(k => !order.includes(k)));
            answerCardEl.innerHTML = groupKeys.map(k => {
                const items = groups.get(k) || [];
                const title = `${labelMap[k] || k}（共${items.length}题）`;
                const grid = items.map((it, i) => {
                    const active = expandedId && expandedId === it.id;
                    return `<div class="paper-detail-answer-item${active ? ' active' : ''}" data-ac-id="${escapeHtml(it.id)}" data-ac-row="${it.rowIndex}">${i + 1}</div>`;
                }).join('');
                return `
                    <div class="paper-detail-answer-group">
                        <div class="paper-detail-answer-group-title">${escapeHtml(title)}</div>
                        <div class="paper-detail-answer-grid">${grid}</div>
                    </div>
                `;
            }).join('');

            Array.from(answerCardEl.querySelectorAll('[data-ac-id]')).forEach(el => {
                el.addEventListener('click', () => {
                    const id = el.getAttribute('data-ac-id') || '';
                    const row = el.getAttribute('data-ac-row') || '';
                    expandedId = expandedId === id ? '' : id;
                    render();
                    const target = document.getElementById(`paper-detail-row-${row}`);
                    target?.scrollIntoView?.({ behavior: 'smooth', block: 'center' });
                });
            });
        };

        const render = () => {
            if (!list.length) {
                questionsBodyEl.innerHTML = `<tr><td colspan="3" style="color:rgba(17,17,17,0.55);padding:14px;">暂无题目</td></tr>`;
                renderAnswerCard();
                return;
            }
            questionsBodyEl.innerHTML = list.map((q, idx) => {
                const isOpen = expandedId && expandedId === q.id;
                const stemLine = (String(q.stem || '').trim().split('\n').find(Boolean) || '').slice(0, 80);
                return `
                    <tr class="paper-detail-row" data-qid="${escapeHtml(q.id)}" id="paper-detail-row-${idx + 1}">
                        <td>${idx + 1}</td>
                        <td>${escapeHtml(q.typeLabel)}</td>
                        <td>${escapeHtml(stemLine || '-')}</td>
                    </tr>
                    ${isOpen ? `
                        <tr>
                            <td colspan="3">
                                <div class="paper-detail-q-detail">${q.detailHtml || ''}</div>
                            </td>
                        </tr>
                    ` : ''}
                `;
            }).join('');
            Array.from(questionsBodyEl.querySelectorAll('tr.paper-detail-row')).forEach(tr => {
                tr.addEventListener('click', () => {
                    const id = tr.getAttribute('data-qid') || '';
                    expandedId = expandedId === id ? '' : id;
                    render();
                });
            });
            renderAnswerCard();
        };

        if (!questionsBodyEl.dataset.boundToggle) {
            questionsBodyEl.dataset.boundToggle = '1';
            questionsBodyEl.addEventListener('click', (e) => {
                const btn = e.target.closest?.('[data-pd-toggle]');
                if (!btn) return;
                const field = btn.closest?.('.pd-field');
                if (!field) return;
                const shortEl = field.querySelector('.pd-text-short');
                const fullEl = field.querySelector('.pd-text-full');
                if (!shortEl || !fullEl) return;
                const isOpen = !fullEl.classList.contains('hidden');
                if (isOpen) {
                    fullEl.classList.add('hidden');
                    shortEl.classList.remove('hidden');
                    btn.textContent = '展开';
                } else {
                    shortEl.classList.add('hidden');
                    fullEl.classList.remove('hidden');
                    btn.textContent = '收起';
                }
            });
        }

        render();
    };

    let paper = loadPaper();
    let statusText = '';

    const renderAll = () => {
        if (!paper) {
            if (titleEl) titleEl.textContent = '试卷详情';
            if (statusEl) statusEl.textContent = '未找到试卷';
            if (typeEl) typeEl.textContent = '-';
            if (baseKvEl) baseKvEl.innerHTML = '';
            if (coverageSectionEl) coverageSectionEl.classList.add('hidden');
            if (typeDistEl) typeDistEl.innerHTML = '';
            if (questionsBodyEl) questionsBodyEl.innerHTML = `<tr><td colspan="6" style="color:rgba(17,17,17,0.55);padding:14px;">未找到试卷信息</td></tr>`;
            return;
        }
        loadExamTimeConfig(paper);
        statusText = computeStatusFromExamTime(paper);
        const typeKey = getPaperTypeKey(paper);
        const typeText = typeKey === 'evaluation' ? '岗位测评试卷' : '常规试卷';

        if (titleEl) titleEl.textContent = safe(paper.name || '试卷详情');
        if (statusEl) statusEl.textContent = safe(statusText);
        if (typeEl) typeEl.textContent = safe(typeText);

        renderBaseKv(paper, statusText);
        renderCoverageBlock(paper);
        renderQuestionsTable(paper);
        renderTypeDist(paper);

        if (statusText === '已发布' && editBtn) editBtn.style.display = 'none';
    };

    renderAll();
    if (!paper) return;

    const id = String(paper.id || paperId || '');
    editBtn?.addEventListener('click', () => {
        if (!id) return;
        try {
            const map = loadPaperLibraryPaperMap();
            if (!map[id]) {
                const next = JSON.parse(JSON.stringify(paper));
                if (!next.type) next.type = getPaperTypeKey(next) === 'evaluation' ? 'evaluation' : 'normal';
                if (!Array.isArray(next.typeOrder)) next.typeOrder = ['single', 'multi', 'judge', 'blank', 'essay', 'material'];
                if (!next.scoring) {
                    next.scoring = { mode: 'by_type', byType: { single: 2, multi: 2, judge: 1, blank: 2, essay: 5 }, targetByType: {} };
                }
                if (!Array.isArray(next.questions)) next.questions = [];
                map[id] = next;
                persistPaperLibraryPaperMap(map);
            }
        } catch {
        }
        try {
            sessionStorage.setItem('paperLibraryOpenEditorId', id);
        } catch {
        }
        window.location.href = 'index.html';
    });
    copyBtn?.addEventListener('click', async () => {
        if (!id) return;
        const map = loadPaperLibraryPaperMap();
        const base = map[id] ? JSON.parse(JSON.stringify(map[id])) : JSON.parse(JSON.stringify(paper));
        const defaultName = `${String(base.name || '未命名试卷')}（副本）`;
        const enteredName = await (window.UiDialog?.prompt?.('请设置试卷名称', {
            title: '复制为未发布',
            defaultValue: defaultName,
            placeholder: '请输入试卷名称',
            validator: (v) => {
                const name = String(v || '').trim();
                if (!name) return '试卷名称不能为空';
                if (name.length > 60) return '试卷名称过长（最多 60 字）';
                return true;
            }
        }) ?? Promise.resolve(prompt('请设置试卷名称', defaultName)));
        if (enteredName == null) return;
        const finalName = String(enteredName || '').trim();
        if (!finalName) return;

        const newId = `paper-${Date.now()}`;
        base.id = newId;
        base.status = 'draft';
        base.name = finalName;
        if (!base.type) base.type = getPaperTypeKey(base) === 'evaluation' ? 'evaluation' : 'normal';
        if (!Array.isArray(base.typeOrder)) base.typeOrder = ['single', 'multi', 'judge', 'blank', 'essay', 'material'];
        if (!base.scoring) base.scoring = { mode: 'by_type', byType: { single: 2, multi: 2, judge: 1, blank: 2, essay: 5 }, targetByType: {} };
        if (!Array.isArray(base.questions)) base.questions = [];
        base.createdAt = fmtNow();
        map[newId] = base;
        persistPaperLibraryPaperMap(map);

        const stored = loadPaperLibraryStore();
        const item = buildListItemFromPaper(base, { id: newId, name: base.name, createdAt: fmtNow() });
        persistPaperLibraryStore([item, ...stored.filter(x => String(x?.id || '') !== newId)]);
        window.location.href = 'index.html';
    });
    exportBtn?.addEventListener('click', () => {
        const fileNameSafe = String(paper?.name || '试卷').replace(/[\\\/:*?"<>|]/g, '_');
        const idSafe = String(id || 'paper').replace(/[\\\/:*?"<>|]/g, '_');
        downloadJson(paper, `${fileNameSafe}-${idSafe}.json`);
    });

    // 若当前页面是通过 paperId 直接打开，补一轮后端拉取以确保数据真实可用。
    if (paperId) {
        apiRequest(`/api/papers/${encodeURIComponent(paperId)}`)
            .then((p) => {
                if (!p) return;
                paper = p;
                try {
                    const map = loadPaperLibraryPaperMap();
                    map[String(paperId)] = JSON.parse(JSON.stringify(p));
                    persistPaperLibraryPaperMap(map);
                } catch {
                }
                renderAll();
            })
            .catch(() => {});
    }
});
