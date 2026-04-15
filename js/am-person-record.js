(() => {
    const qs = (sel) => document.querySelector(sel);
    const esc = (s) => String(s ?? '')
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
    const toPre = (s) => `<div class="tm-pre">${esc(String(s || '--'))}</div>`;
    const isObj = (t) => ['single', 'multi', 'judge', 'blank'].includes(String(t || ''));

    const prTitle = qs('#pr-title');
    const prMeta = qs('#pr-meta');
    const prBack = qs('#pr-back');
    const prCandidateTitle = qs('#pr-candidate-title');
    const prCandidateMeta = qs('#pr-candidate-meta');
    const prQuestionList = qs('#pr-question-list');
    const prObjectiveCard = qs('#pr-objective-card');
    const prSubjectiveCard = qs('#pr-subjective-card');

    // 真实后端数据模式：
    // - 打开方式：am-person-record.html?assessmentId=...&attemptId=...（或带 taskId）
    // - 数据源：
    //   - /api/assessments/{id}
    //   - /api/assessments/{id}/attempts/{attemptId}
    //   - /api/assessments/{id}/paper
    //   - /api/marking-tasks/{taskId}（若需要阅卷保存/提交）
    const params = new URLSearchParams(location.search || '');
    const qAssessmentId = String(params.get('assessmentId') || '').trim();
    const qAttemptId = String(params.get('attemptId') || '').trim();
    const qTaskId = String(params.get('taskId') || '').trim();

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
            if (json.code === 40100) {
                window.location.replace(`login.html?returnUrl=${encodeURIComponent(location.href)}`);
                throw new Error('未登录');
            }
            if (json.code !== 0) throw new Error(String(json.message || '请求失败'));
            return json.data;
        }
        return json;
    };

    const toast = (msg, type = 'info') => window.UiDialog?.toast?.(String(msg || ''), { type }) || alert(String(msg || ''));

    const initBackend = async () => {
        if (!qAssessmentId || (!qAttemptId && !qTaskId)) return false;
        if (!(window.FrontAuthz?.isTeacher?.() ?? false)) {
            toast('权限不足，无法查看作答记录', 'warning');
            return true;
        }

        prBack?.addEventListener('click', () => history.back());
        if (prTitle) prTitle.textContent = '作答记录（后端）';
        if (prMeta) prMeta.textContent = '加载中...';

        let task = null;
        if (qTaskId) {
            task = await apiRequest(`/api/marking-tasks/${encodeURIComponent(qTaskId)}`);
        }
        const assessmentId = String(task?.assessmentId || qAssessmentId);
        const attemptId = String(task?.attemptId || qAttemptId);
        const a = await apiRequest(`/api/assessments/${encodeURIComponent(assessmentId)}`);
        const detail = await apiRequest(`/api/assessments/${encodeURIComponent(assessmentId)}/attempts/${encodeURIComponent(attemptId)}`);
        const mp = task?.markingPaper || await apiRequest(`/api/assessments/${encodeURIComponent(assessmentId)}/paper`);

        const userId = String(task?.userId || detail?.userId || '');
        const submittedAt = String(task?.submittedAt || detail?.submittedAt || '');
        const status = String(task?.taskStatus || task?.status || '');
        if (prMeta) prMeta.textContent = `${typeLabel(a?.type)} · ${esc(String(a?.name || ''))} · ${submittedAt || '--'} · ${status || ''}`;

        if (prCandidateTitle) prCandidateTitle.textContent = `考生：${esc(userId || '--')}`;
        if (prCandidateMeta) {
            const scoreText = `客观=${Number(task?.objectiveScore ?? detail?.objectiveScore ?? 0)}，主观=${Number(task?.subjectiveScore ?? detail?.subjectiveScore ?? 0)}，总分=${Number(task?.totalScore ?? detail?.totalScore ?? 0)}`;
            const btns = qTaskId ? `
                <div style="display:flex;gap:8px;flex-wrap:wrap;margin-top:8px;">
                    <button class="btn btn-outline btn-sm" type="button" id="pr-save-draft">保存草稿</button>
                    <button class="btn btn-primary btn-sm" type="button" id="pr-submit-marking">提交批阅</button>
                </div>
            ` : '';
            prCandidateMeta.innerHTML = `<div>提交：${esc(submittedAt || '--')}</div><div>${esc(scoreText)}</div>${btns}`;
        }

        const questions = Array.isArray(mp?.questions) ? mp.questions : [];
        const respArr = Array.isArray(detail?.responses) ? detail.responses : [];
        const respMap = new Map(respArr.map(r => [String(r?.questionId || ''), r?.value]));
        const scoring = detail?.markingScores && typeof detail.markingScores === 'object' ? detail.markingScores : {};

        const buildOption = (o) => `${esc(String(o?.k || o?.label || ''))}. ${esc(String(o?.t || o?.text || ''))}`;
        const answerText = (qid) => {
            const v = respMap.get(String(qid)) ?? '';
            if (Array.isArray(v)) return v.map(x => String(x)).join(',');
            if (typeof v === 'boolean') return v ? '正确' : '错误';
            return String(v == null ? '' : v);
        };

        const objective = [];
        const subjective = [];
        questions.forEach((q, idx) => {
            const qid = String(q?.id || '');
            const type = String(q?.type || '');
            const max = Number(q?.score || 0) || 0;
            const body = `
                <div style="font-weight:900;margin-bottom:6px;">${idx + 1}. ${esc(String(q?.stem || q?.content || q?.title || ''))}</div>
                ${(Array.isArray(q?.options) ? `<div style="display:grid;gap:4px;margin-bottom:8px;">${q.options.map(buildOption).map(x => `<div>${x}</div>`).join('')}</div>` : '')}
                <div style="display:flex;gap:10px;flex-wrap:wrap;">
                    <div><b>作答</b>：${esc(answerText(qid) || '--')}</div>
                    <div><b>分值</b>：${esc(String(max))}</div>
                </div>
            `;
            const card = `<div class="tm-q-card" style="border:1px solid rgba(0,0,0,.08);border-radius:14px;background:#fff;padding:12px;margin-bottom:10px;">${body}</div>`;
            if (isObj(type)) objective.push(card);
            else subjective.push({ q, idx, qid, max, card });
        });

        if (prObjectiveCard) prObjectiveCard.innerHTML = objective.length ? objective.join('') : '<div style="color:rgba(17,17,17,.55);">无客观题</div>';
        if (prSubjectiveCard) {
            const rows = subjective.map(it => {
                const cur = scoring?.[it.qid];
                const val = cur == null ? '' : String(cur);
                return `
                    <div style="margin-bottom:12px;border:1px solid rgba(0,0,0,.08);border-radius:14px;background:#fff;padding:12px;">
                        <div style="font-weight:900;margin-bottom:6px;">${it.idx + 1}. ${esc(String(it.q?.stem || it.q?.content || ''))}</div>
                        <div style="display:flex;gap:10px;align-items:center;flex-wrap:wrap;">
                            <div style="min-width:80px;"><b>分数</b></div>
                            <input type="number" step="0.5" min="0" max="${esc(String(it.max))}" data-qid="${esc(it.qid)}" value="${esc(val)}" style="width:120px;">
                            <div style="color:rgba(17,17,17,.6);">/ ${esc(String(it.max))}</div>
                        </div>
                        <div style="margin-top:8px;"><b>作答</b>：${toPre(answerText(it.qid) || '--')}</div>
                    </div>
                `;
            }).join('');
            prSubjectiveCard.innerHTML = rows || '<div style="color:rgba(17,17,17,.55);">无主观题</div>';
        }

        if (prQuestionList) {
            prQuestionList.innerHTML = questions.map((q, idx) => `
                <div class="tm-q-card" style="border:1px solid rgba(0,0,0,.08);border-radius:14px;background:#fff;padding:12px;margin-bottom:10px;">
                    <div style="font-weight:900;margin-bottom:6px;">${idx + 1}. ${esc(String(q?.stem || q?.content || q?.title || ''))}</div>
                    <div style="color:rgba(17,17,17,.60);">题型：${esc(String(q?.type || ''))} · 分值：${esc(String(q?.score || 0))}</div>
                </div>
            `).join('');
        }

        const collectScores = () => {
            const out = {};
            Array.from(prSubjectiveCard?.querySelectorAll?.('input[data-qid]') || []).forEach(inp => {
                const qid = inp.getAttribute('data-qid') || '';
                const v = inp.value;
                if (!qid) return;
                if (String(v).trim() === '') return;
                out[qid] = Number(v);
            });
            return out;
        };

        const saveDraftBtn = qs('#pr-save-draft');
        const submitBtn = qs('#pr-submit-marking');
        if (qTaskId && saveDraftBtn) {
            saveDraftBtn.onclick = async () => {
                try {
                    await apiRequest(`/api/marking-tasks/${encodeURIComponent(qTaskId)}/draft`, { method: 'POST', body: JSON.stringify({ graderId: null, scores: collectScores(), comment: '' }) });
                    toast('草稿已保存', 'success');
                } catch (e) {
                    toast(e?.message || e, 'error');
                }
            };
        }
        if (qTaskId && submitBtn) {
            submitBtn.onclick = async () => {
                try {
                    await apiRequest(`/api/marking-tasks/${encodeURIComponent(qTaskId)}/submit`, { method: 'POST', body: JSON.stringify({ graderId: null, scores: collectScores(), comment: '' }) });
                    toast('已提交批阅', 'success');
                } catch (e) {
                    toast(e?.message || e, 'error');
                }
            };
        }
        return true;
    };

    const backendMode = !!(qAssessmentId && (qAttemptId || qTaskId));
    if (backendMode) {
        initBackend().catch((e) => toast(e?.message || e, 'error'));
        return;
    }

    const pad2 = (n) => String(n).padStart(2, '0');
    const fmtNow = () => {
        const d = new Date();
        return `${d.getFullYear()}-${pad2(d.getMonth() + 1)}-${pad2(d.getDate())} ${pad2(d.getHours())}:${pad2(d.getMinutes())}`;
    };

    const hashNum = (s) => {
        const str = String(s || '');
        let h = 0;
        for (let i = 0; i < str.length; i += 1) h = (h * 31 + str.charCodeAt(i)) >>> 0;
        return h || 1;
    };

    const getPeopleUiStatus = (it, p) => {
        const needMarking = it?.needMarking === true;
        const s = String(p?.status || '');
        const reviewed = p?.reviewed === true || p?.marked === true || it?.markingCompleted === true;
        if (needMarking) {
            if (s === 'submitted' || s === 'to_mark') return reviewed ? 'done' : 'to_review';
            return 'unfinished';
        }
        if (s === 'submitted' || s === 'to_mark') return 'done';
        return 'unfinished';
    };

    const peopleStatusLabel = (uiStatus) => {
        const map = { unfinished: '未完成', to_review: '待批阅', done: '已完成' };
        return map[String(uiStatus || '')] || '未完成';
    };

    const typeLabel = (t) => {
        const map = { job: '岗位技能测评', regular: '常规测评', personality: '性格测评' };
        return map[String(t || '')] || '岗位技能测评';
    };

    const fmtDuration = (min) => {
        const n = Number(min);
        if (!Number.isFinite(n) || n <= 0) return '--';
        return `${Math.round(n)} 分钟`;
    };

    const loadAssessments = () => {
        try {
            const raw = sessionStorage.getItem('amDemoAssessments');
            if (!raw) return [];
            const parsed = JSON.parse(raw);
            return Array.isArray(parsed) ? parsed : [];
        } catch {
            return [];
        }
    };

    const getAssessmentPaper = (it) => {
        if (it?.tmPaper && Array.isArray(it.tmPaper.questions) && it.tmPaper.questions.length) return it.tmPaper;
        try {
            const testId = String(it?.content?.testId || '').trim();
            if (!testId) return null;
            const raw = sessionStorage.getItem('paperLibraryPaperMap');
            if (!raw) return null;
            const map = JSON.parse(raw);
            const paper = map && map[testId];
            if (!paper) return null;
            const tm = window.QuestionSchemaAdapter?.paperToMarkingPaper?.(paper);
            return tm && Array.isArray(tm.questions) ? tm : null;
        } catch {
            return null;
        }
    };

    const buildDemoRecord = () => {
        const now = Date.now();
        const demoPaper = {
            id: 'tm-demo-paper',
            name: '岗位技能测评-网络安全（样例试卷）',
            type: 'evaluation',
            questions: [
                {
                    id: 'q-demo-1',
                    type: 'single',
                    score: 5,
                    stem: '关于「数据分析基础」的描述，以下哪项是正确的？',
                    options: [
                        { k: 'A', t: '强化输入校验与边界检查（数据分析基础）' },
                        { k: 'B', t: '忽略异常并继续执行以提升吞吐（数据分析基础）' },
                        { k: 'C', t: '建立监控告警与指标看板（数据分析基础）' },
                        { k: 'D', t: '仅在出现事故后再补齐流程（数据分析基础）' }
                    ],
                    answer: 'A',
                    explain: '选择符合规范与最佳实践的选项。'
                },
                {
                    id: 'q-demo-2',
                    type: 'multi',
                    score: 10,
                    stem: '【多选】下列哪些做法有助于提升系统质量？',
                    options: [
                        { k: 'A', t: '输入校验与边界检查' },
                        { k: 'B', t: '完善监控与告警' },
                        { k: 'C', t: '加入回归测试与自动化' },
                        { k: 'D', t: '忽略错误以提升吞吐' }
                    ],
                    answer: 'A,B,C',
                    multiScoring: { missMode: 'partial', missPercent: 60 },
                    explain: '错选 0 分；漏选按规则给部分分（示例：60%）。'
                },
                {
                    id: 'q-demo-3',
                    type: 'judge',
                    score: 5,
                    stem: '【判断】在实际项目中，所有输入都可以默认可信。',
                    answer: '错误',
                    explain: '外部输入都应视为不可信，需校验与防护。'
                },
                {
                    id: 'q-demo-4',
                    type: 'blank',
                    score: 5,
                    stem: '【填空】写出一个你熟悉的系统指标/概念（1 个即可）。',
                    answer: '可用性|延迟|吞吐|错误率',
                    explain: '示例：可用性/延迟/吞吐/错误率等。'
                },
                {
                    id: 'q-demo-5',
                    type: 'essay',
                    score: 20,
                    stem: '【问答】请说明你会如何定位一次线上故障，并给出关键步骤。',
                    answer: '参考要点：现象确认、范围界定、假设与验证、回滚/止血、复盘改进。',
                    explain: '评分关注：步骤完整性、验证可执行性、风险控制。',
                    rubric: '结构与条理、关键点覆盖、可执行性、表达质量'
                },
                {
                    id: 'q-demo-6',
                    type: 'essay',
                    score: 20,
                    stem: '【问答】请说明如何设计一套监控体系，并举例说明关键指标。',
                    answer: '参考要点：指标体系、告警阈值、日志链路、追踪、看板。',
                    explain: '评分关注：指标完整、告警合理、可落地。',
                    rubric: '指标体系、告警合理性、可执行性'
                },
                {
                    id: 'q-demo-7',
                    type: 'material',
                    score: 30,
                    materialText: '材料：系统在高峰期响应变慢，错误率上升，数据库连接池耗尽。',
                    stem: '【材料题】根据材料给出定位步骤与改进方案（不少于 80 字）。',
                    answer: '参考要点：关键现象、可能原因、验证路径、优化措施、风险控制。',
                    explain: '评分关注：信息提取、逻辑链条、方案合理性。',
                    rubric: '信息提取、逻辑链条、方案合理性'
                }
            ]
        };

        const demoAssessment = {
            id: 'am-demo-record',
            name: '岗位技能测评-网络安全',
            type: 'job',
            required: true,
            runStatus: 'marking',
            scoreStatus: 'unpublished',
            status: 'marking',
            startAt: '2026-03-19 08:00',
            endAt: '2026-03-22 23:59',
            maxAttempts: 1,
            attemptStrategy: 'last',
            needMarking: true,
            markingCompleted: false,
            createdAt: fmtNow(),
            content: { testType: 'job', testId: 'tm-demo-paper', testName: demoPaper.name }
        };
        const demoPerson = {
            id: 'stu-demo-001',
            name: '陈一',
            code: '20260101',
            className: '计应2303',
            majorName: '软件工程',
            status: 'to_mark',
            durationMin: 18
        };

        return {
            assessment: demoAssessment,
            person: demoPerson,
            paper: demoPaper,
            meta: { generatedAt: now }
        };
    };

    const ensureAnswers = (it, p, paper) => {
        if (!p) return { answers: {}, marks: {} };
        const uiStatus = getPeopleUiStatus(it, p);
        if (uiStatus === 'unfinished') return { answers: {}, marks: {} };
        const answers = (p.tmAnswers && typeof p.tmAnswers === 'object') ? { ...p.tmAnswers } : {};
        const marks = (p.tmMarks && typeof p.tmMarks === 'object') ? { ...p.tmMarks } : {};
        const questions = Array.isArray(paper?.questions) ? paper.questions : [];
        questions.forEach((q, idx) => {
            const qid = String(q?.id || '');
            if (!qid) return;
            if (!answers[qid]) {
                const s = hashNum(`${it?.id || ''}|${qid}|${p?.id || ''}`);
                const type = String(q?.type || '');
                if (type === 'single') {
                    const keys = (q.options || []).map(o => String(o.k || o.label || '')).filter(Boolean);
                    answers[qid] = { value: keys[s % (keys.length || 1)] || 'A' };
                } else if (type === 'multi') {
                    const keys = (q.options || []).map(o => String(o.k || o.label || '')).filter(Boolean);
                    const a = keys[s % (keys.length || 1)] || 'A';
                    const b = keys[(s >>> 3) % (keys.length || 1)] || 'C';
                    answers[qid] = { value: Array.from(new Set([a, b])).sort().join(',') };
                } else if (type === 'judge') {
                    answers[qid] = { value: s % 2 === 0 ? '正确' : '错误' };
                } else if (type === 'blank') {
                    const pool = ['可用性', '延迟', '吞吐', '错误率', '覆盖率', '响应时间', '并发数'];
                    answers[qid] = { value: pool[s % pool.length] || '可用性' };
                } else {
                    const txt = [
                        '我会先明确目标与约束，然后拆解步骤并制定验证方案。',
                        '结合数据与日志逐步定位问题原因，并提出可落地的优化措施。',
                        '最后形成复盘结论与后续改进计划。'
                    ].join('');
                    answers[qid] = { value: `第 ${idx + 1} 题作答：${txt}` };
                }
            }
            const type = String(q?.type || '');
            if (!isObj(type) && uiStatus === 'done' && !marks[qid]) {
                const max = Number(q?.score || 0);
                const s = hashNum(`${it?.id || ''}|${qid}|mark|${p?.id || ''}`) % 1000;
                const pct = 0.55 + (s / 1000) * 0.4;
                const score = Math.max(0, Math.min(max, Math.round(max * pct * 10) / 10));
                marks[qid] = { score };
            }
        });
        return { answers, marks };
    };

    const renderAnswerCards = (paper, answers, marks, activeQid) => {
        const questions = Array.isArray(paper?.questions) ? paper.questions : [];
        const objective = questions.filter(q => isObj(q.type));
        const subjective = questions.filter(q => !isObj(q.type));

        const legendHtml = `
            <div class="tm-answer-legend">
                <div class="tm-legend-item"><span class="tm-legend-dot todo"></span><span>未得分</span></div>
                <div class="tm-legend-item"><span class="tm-legend-dot partial"></span><span>部分得分</span></div>
                <div class="tm-legend-item"><span class="tm-legend-dot done"></span><span>满分</span></div>
                <div class="tm-legend-item"><span class="tm-legend-dot pending"></span><span>待批阅</span></div>
            </div>
        `;

        const getObjState = (q) => {
            const qid = String(q?.id || '');
            const a = answers[qid];
            if (!a) return 'pending';
            const got = window.ScoringEngine?.scoreObjectiveQuestion?.(q, a.value) || 0;
            const max = Number(q?.score || 0);
            if (max > 0 && got >= max) return 'done';
            return 'todo';
        };

        const getSubState = (q) => {
            const qid = String(q?.id || '');
            const m = marks[qid];
            const max = Number(q?.score || 0);
            const v = Number(m?.score);
            if (!Number.isFinite(v)) return 'pending';
            if (max > 0 && v >= max) return 'done';
            if (v <= 0) return 'todo';
            return 'partial';
        };

        const typeText = (t) => {
            const map = { single: '单选题', multi: '多选题', judge: '判断题', blank: '填空题', essay: '问答题', material: '材料题' };
            return map[String(t || '')] || '题目';
        };

        const renderSections = (qs, kind, order) => {
            const byType = new Map();
            qs.forEach(q => {
                const t = String(q?.type || '');
                if (!byType.has(t)) byType.set(t, []);
                byType.get(t).push(q);
            });
            const keys = (order || []).filter(k => (byType.get(k) || []).length);
            return keys.map((tk) => {
                const list = byType.get(tk) || [];
                return `
                    <div class="tm-answer-section">
                        <div class="tm-answer-section-title">${typeText(tk)}</div>
                        <div class="tm-answer-grid">
                            ${list.map((q, idx) => {
                                const qid = String(q?.id || '');
                                const isCurrent = qid && qid === String(activeQid || '');
                                const state = kind === 'obj' ? getObjState(q) : getSubState(q);
                                const cls = ['tm-answer-item', state, isCurrent ? 'current' : ''].filter(Boolean).join(' ');
                                const max = Number(q?.score || 0);
                                const tip = (() => {
                                    if (kind === 'obj') {
                                        const a = answers[qid];
                                        const got = a ? (window.ScoringEngine?.scoreObjectiveQuestion?.(q, a.value) || 0) : 0;
                                        return `${typeText(q.type)} · 得分 ${got}/${max}`;
                                    }
                                    const m = marks[qid];
                                    const v = Number(m?.score);
                                    if (!Number.isFinite(v)) return `${typeText(q.type)} · 待批阅 · 满分 ${max}`;
                                    return `${typeText(q.type)} · 得分 ${v}/${max}`;
                                })();
                                return `<div class="${cls}" data-pr-q="${qid}" title="${esc(tip)}">${idx + 1}</div>`;
                            }).join('')}
                        </div>
                    </div>
                `;
            }).join('');
        };

        prObjectiveCard.innerHTML = `${legendHtml}${renderSections(objective, 'obj', ['single', 'multi', 'judge', 'blank'])}`;
        prSubjectiveCard.innerHTML = `${renderSections(subjective, 'sub', ['essay', 'material'])}`;
    };

    const renderQuestions = (paper, answers, marks, activeQid, uiStatus, attemptKey) => {
        const questions = Array.isArray(paper?.questions) ? paper.questions : [];
        if (!questions.length) {
            prQuestionList.innerHTML = '<div style="color:rgba(17,17,17,.55);">暂无试卷题目</div>';
            return;
        }
        const typeText = (t) => {
            const map = { single: '单选题', multi: '多选题', judge: '判断题', blank: '填空题', essay: '问答题', material: '材料题' };
            return map[String(t || '')] || '题目';
        };
        prQuestionList.innerHTML = questions.map((q, idx) => {
            const qid = String(q?.id || '');
            const a = answers[qid];
            const ansText = a ? String(a.value ?? '') : '';
            const correct = window.ScoringEngine?.getQuestionAnswerDisplay?.(q) || String(q?.answer ?? '--');
            const max = Number(q?.score || 0);
            const sysScore = isObj(q.type) ? (a ? (window.ScoringEngine?.scoreObjectiveQuestion?.(q, a.value) || 0) : 0) : null;
            const m = marks[qid];
            const marked = !isObj(q.type) ? (Number.isFinite(Number(m?.score)) ? Number(m.score) : null) : null;
            const markingText = (() => {
                if (isObj(q.type)) return '';
                if (marked != null) return esc(String(marked));
                if (String(uiStatus || '') === 'to_review') return '待批阅';
                return '--';
            })();
            const optText = Array.isArray(q.options) && q.options.length ? q.options.map(o => `${String(o.k || o.label || '')}. ${String(o.t || o.text || '')}`).join('\n') : '';
            const materialText = String(q.materialText || '').trim();
            const active = qid && qid === String(activeQid || '');
            const attachments = (String(q.type) === 'essay' && q.allowAttachmentUpload === true && window.AttachmentUtils)
                ? (Array.isArray(a?.attachments) && a.attachments.length ? a.attachments : window.AttachmentUtils.getAttachments({ attemptKey, questionId: qid }))
                : [];
            const attachmentHtml = (String(q.type) === 'essay' && q.allowAttachmentUpload === true)
                ? `
                    <div style="margin-top:10px;padding:10px 12px;border:1px solid rgba(0,0,0,.08);border-radius:12px;background:rgba(0,0,0,.015);">
                        <div style="display:flex;align-items:center;justify-content:space-between;gap:10px;">
                            <div style="font-weight:900;color:rgba(17,17,17,.82);">附件</div>
                            <div style="font-size:12px;color:rgba(17,17,17,.55);">最多 3 个 · 单个 ≤ 20MB</div>
                        </div>
                        <div style="margin-top:8px;display:flex;flex-direction:column;gap:8px;">
                            ${
                                attachments.length
                                    ? attachments.map(f => `
                                        <div style="display:flex;align-items:center;justify-content:space-between;gap:10px;">
                                            <div style="min-width:0;">
                                                <div style="font-weight:900;color:rgba(17,17,17,.78);white-space:nowrap;overflow:hidden;text-overflow:ellipsis;max-width:520px;">${esc(String(f?.name || ''))}</div>
                                                <div style="font-size:12px;color:rgba(17,17,17,.55);">${esc(String(f?.ext || '').toUpperCase())} · ${esc(window.AttachmentUtils?.formatSize?.(f?.size || 0) || '')}</div>
                                            </div>
                                            <button class="btn btn-outline btn-sm" type="button" data-pr-att-open="${esc(String(f?.id || ''))}" data-pr-att-q="${esc(qid)}">查看</button>
                                        </div>
                                    `).join('')
                                    : `<div style="font-size:12px;color:rgba(17,17,17,.55);">未上传附件</div>`
                            }
                        </div>
                    </div>
                `
                : '';
            return `
                <section class="tm-q-card" id="pr-q-${esc(qid)}" style="${active ? 'border-color:rgba(108,93,211,.55);' : ''}">
                    <div class="tm-q-head">
                        <div class="tm-q-no">${idx + 1}</div>
                        <div class="tm-q-title">${esc(typeText(q.type))}（${esc(String(max))}分）</div>
                    </div>
                    <div class="tm-q-fields">
                        ${materialText ? `<div class="tm-q-field full"><div class="k">材料内容</div><div class="v tm-pre">${esc(materialText)}</div></div>` : ''}
                        <div class="tm-q-field full"><div class="k">题干</div><div class="v tm-pre">${esc(String(q.stem || '--'))}</div></div>
                        ${optText ? `<div class="tm-q-field full"><div class="k">选项</div><div class="v tm-pre">${esc(optText)}</div></div>` : ''}
                        <div class="tm-q-field full"><div class="k">${isObj(q.type) ? '正确答案' : '参考答案'}</div><div class="v tm-pre">${esc(correct || '--')}</div></div>
                        <div class="tm-q-field full"><div class="k">解析</div><div class="v tm-pre">${esc(String(q.explain || '--'))}</div></div>
                    </div>
                    <div class="tm-q-answer">
                        <div class="k">考生作答</div>
                        <div class="tm-pre">${esc(ansText || '--')}</div>
                        ${attachmentHtml}
                        ${isObj(q.type) ? `<div style="margin-top:8px;color:rgba(17,17,17,.55);font-size:12px;">系统评分：${esc(String(sysScore))}/${esc(String(max))} 分</div>` : ''}
                        ${!isObj(q.type) ? `<div style="margin-top:8px;color:rgba(17,17,17,.55);font-size:12px;">人工评分：${markingText}/${esc(String(max))} 分</div>` : ''}
                    </div>
                </section>
            `;
        }).join('');
    };

    const init = () => {
        const params = new URLSearchParams(window.location.search);
        const assessmentId = String(params.get('assessmentId') || '').trim();
        const personId = String(params.get('personId') || '').trim();
        const items = loadAssessments();
        const itFound = items.find(x => String(x?.id || '') === assessmentId) || null;
        const peopleFound = Array.isArray(itFound?.people) ? itFound.people : [];
        const pFound = peopleFound.find(x => String(x?.id || '') === personId) || null;
        const paperFound = itFound ? getAssessmentPaper(itFound) : null;
        const demo = buildDemoRecord();
        const useDemo = !itFound || !pFound || !paperFound || !assessmentId || !personId;
        const it = useDemo ? { ...demo.assessment, people: [demo.person], tmPaper: demo.paper } : itFound;
        const p = useDemo ? demo.person : pFound;
        const paper = useDemo ? demo.paper : paperFound;

        if (prTitle) prTitle.textContent = `作答记录 · ${String(it.name || '')}`;
        if (prMeta) prMeta.textContent = `${typeLabel(it.type)} · ${String(it.startAt || '--')} ~ ${String(it.endAt || '--')}`;

        const uiStatus = getPeopleUiStatus(it, p);
        if (prCandidateTitle) prCandidateTitle.textContent = `${String(p.name || '')} · ${peopleStatusLabel(uiStatus)}`;
        if (prCandidateMeta) prCandidateMeta.textContent = `学号 ${String(p.code || '--')} · 班级 ${String(p.className || '--')} · 专业 ${String(p.majorName || '--')} · 用时 ${fmtDuration(p.durationMin)}`;

        if (uiStatus === 'unfinished') {
            prObjectiveCard.innerHTML = '';
            prSubjectiveCard.innerHTML = '';
            prQuestionList.innerHTML = '<div style="border:1px dashed rgba(0,0,0,.18);border-radius:12px;padding:14px;color:rgba(17,17,17,.62);font-weight:800;background:rgba(0,0,0,.02);">该学生未完成作答，暂无作答记录可查看。</div>';
            return;
        }

        if (!paper || !Array.isArray(paper.questions) || !paper.questions.length) {
            prObjectiveCard.innerHTML = '';
            prSubjectiveCard.innerHTML = '';
            prQuestionList.innerHTML = '<div style="color:rgba(17,17,17,.55);">暂无试卷内容，无法展示作答记录。</div>';
            return;
        }

        const { answers, marks } = ensureAnswers(it, p, paper);
        let activeQid = String(paper.questions.find(q => !isObj(q.type))?.id || paper.questions[0]?.id || '');
        const attemptKey = `tmAttempt:${String(it?.id || assessmentId || 'demo')}`;
        renderQuestions(paper, answers, marks, activeQid, uiStatus, attemptKey);
        renderAnswerCards(paper, answers, marks, activeQid);

        document.addEventListener('click', (e) => {
            const attBtn = e.target.closest?.('[data-pr-att-open]');
            if (attBtn && window.AttachmentUtils) {
                const fid = String(attBtn.getAttribute('data-pr-att-open') || '');
                const qid = String(attBtn.getAttribute('data-pr-att-q') || '');
                if (fid && qid) {
                    const res = window.AttachmentUtils.openFile({ attemptKey, questionId: qid, fileId: fid });
                    if (!res.ok) window.UiDialog?.toast?.('附件内容仅在本次会话中可预览', { type: 'warning' });
                }
                return;
            }
            const qBtn = e.target.closest?.('.tm-answer-item[data-pr-q]');
            if (!qBtn) return;
            const qid = String(qBtn.getAttribute('data-pr-q') || '');
            if (!qid) return;
            activeQid = qid;
            renderQuestions(paper, answers, marks, activeQid, uiStatus, attemptKey);
            renderAnswerCards(paper, answers, marks, activeQid);
            const el = document.getElementById(`pr-q-${qid}`);
            el?.scrollIntoView?.({ behavior: 'smooth', block: 'start' });
        });
    };

    prBack?.addEventListener('click', () => {
        if (window.history.length > 1) window.history.back();
        else window.location.href = 'index.html';
    });

    init();
})();
