(() => {
    const STORAGE_REPORTS = 'reportInstances:v1';
    const STORAGE_TEMPLATES = 'reportTemplates:v1';

    const $ = (sel) => document.querySelector(sel);

    // 需求文档 5.1.3.2-A1：生成页不依赖 sessionStorage 作为“数据源”（清空 sessionStorage 不影响生成）。
    const memStore = new Map();
    const loadJson = (key, fallback) => {
        try {
            const raw = memStore.get(String(key || ''));
            if (!raw) return fallback;
            return JSON.parse(String(raw));
        } catch {
            return fallback;
        }
    };

    const saveJson = (key, value) => {
        try {
            memStore.set(String(key || ''), JSON.stringify(value));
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

    const getQuery = () => {
        try {
            return new URLSearchParams(location.search || '');
        } catch {
            return new URLSearchParams();
        }
    };

    const getReports = () => {
        const list = loadJson(STORAGE_REPORTS, []);
        return Array.isArray(list) ? list : [];
    };

    const setReports = (list) => saveJson(STORAGE_REPORTS, Array.isArray(list) ? list : []);

    const getTemplates = () => {
        const list = loadJson(STORAGE_TEMPLATES, []);
        return Array.isArray(list) ? list : [];
    };

    const setTemplates = (list) => {
        saveJson(STORAGE_TEMPLATES, Array.isArray(list) ? list : []);
    };

    const updateReport = (id, patch) => {
        const list = getReports();
        const idx = list.findIndex(x => String(x.id) === String(id));
        if (idx === -1) return null;
        list[idx] = { ...list[idx], ...(patch || {}) };
        setReports(list);
        apiRequest('/api/report-instances/upsert', { method: 'POST', body: JSON.stringify(list[idx]) }).catch(() => {});
        return list[idx];
    };

    const setProgress = (pct, msg, type) => {
        const bar = $('#rg-bar');
        const text = $('#rg-pct');
        const box = $('#rg-msg');
        if (bar) bar.style.width = `${Math.max(0, Math.min(100, pct))}%`;
        if (text) text.textContent = `${pct}%`;
        if (box) {
            box.textContent = msg || '';
            box.className = `paper-library-msg ${type ? `msg-${type}` : ''}`;
        }
    };

    const pickAssessmentTime = (a) => String(a?.endAt || a?.startAt || a?.createdAt || '');

    // 个人排名计算：
    // - 后端 /api/assessments/{id}/attempts 返回的是 attempt 列表（可能存在多次作答）。
    // - 这里按测评的 attemptStrategy（last/best）做每人一次的“代表成绩”，再按 totalScore 降序排名。
    const computePersonalRank = (attemptList, attemptStrategy, userId) => {
        const uid = String(userId || '').trim();
        const list = Array.isArray(attemptList) ? attemptList : [];
        const strategy = String(attemptStrategy || 'last').toLowerCase() === 'best' ? 'best' : 'last';
        const byUser = new Map();
        list.forEach(it => {
            const u = String(it?.userId || '').trim();
            if (!u) return;
            const s = Number(it?.totalScore || 0) || 0;
            const cur = byUser.get(u);
            if (!cur) {
                byUser.set(u, { userId: u, score: s, attemptId: it?.attemptId || null });
                return;
            }
            if (strategy === 'best') {
                if (s > cur.score) byUser.set(u, { userId: u, score: s, attemptId: it?.attemptId || null });
            }
        });
        const rows = Array.from(byUser.values()).sort((a, b) => b.score - a.score);
        const idx = rows.findIndex(r => String(r.userId) === uid);
        return { rank: idx >= 0 ? idx + 1 : null, total: rows.length };
    };

    const computeComputedTexts = (report) => {
        const r = report || {};
        const dim = String(r.dimension || '');
        const type = String(r.type || '');
        const jobFit = r.jobFit || {};
        const fitOverall = Number(jobFit.overallPct ?? jobFit.fitOverall);
        const fit = Number.isFinite(fitOverall) ? Math.round(fitOverall) : null;
        const score = Number.isFinite(Number(r.personalScore)) ? Number(r.personalScore) : null;
        const rank = Number.isFinite(Number(r.personalRank)) ? Number(r.personalRank) : null;
        const total = Number.isFinite(Number(r.personalTotal)) ? Number(r.personalTotal) : null;
        const byDim = Array.isArray(jobFit.byDim) ? jobFit.byDim.slice() : [];
        byDim.sort((a, b) => Number(a.fit || 0) - Number(b.fit || 0));
        const weak = byDim.slice(0, 2).map(x => String(x?.dim || '').trim()).filter(Boolean);
        const weakText = weak.length ? `薄弱维度为「${weak.join('、')}」。` : '';
        if (type === 'job' && dim === 'personal') {
            const p1 = fit == null ? '本次岗位胜任度暂无可计算结果。' : `本次岗位胜任度为 ${fit}% 。`;
            const p2 = (score != null && rank != null && total != null) ? `本次测评得分 ${score} 分，排名 ${rank}/${total}。` : '';
            const aiComment = `${p1}${p2 ? ` ${p2}` : ''}${weakText ? ` ${weakText}` : ''}`.trim();
            const improvePlan = [
                weak.length ? `优先提升：${weak.join('、')}（每周 3 次针对性练习 + 1 次复盘）。` : '优先提升：梳理错因并按知识点做专项训练（每周 3 次练习 + 1 次复盘）。',
                '形成闭环：训练→小测→复盘→再训练，2–4 周后复测对比提升。',
                '过程指标：记录用时、正确率、返工次数，关注薄弱维度变化。'
            ].join('\n');
            return { aiComment, improvePlan };
        }
        if (dim === 'group') {
            const s = r.stats || {};
            const submitted = Number(s.submittedCount || 0) || 0;
            const avg = s.avgScore == null ? null : Number(s.avgScore);
            const msg = (submitted && avg != null) ? `本次群体共提交 ${submitted} 人，平均分 ${avg} 分。` : '本次群体统计已汇总完成。';
            return { teachAdviceIntro: msg };
        }
        return {};
    };

    const buildPassExcellent = (stats) => {
        const dist = Array.isArray(stats?.scoreDist) ? stats.scoreDist : [];
        const get = (label) => Number((dist.find(x => String(x?.label || '') === label) || {}).count || 0) || 0;
        const lt60 = get('<60');
        const g90 = get('90+');
        const submitted = Number(stats?.submittedCount || 0) || dist.reduce((s, x) => s + (Number(x?.count || 0) || 0), 0) || 0;
        const passRate = submitted ? Math.round(((submitted - lt60) / submitted) * 1000) / 10 : null;
        const excellentRate = submitted ? Math.round((g90 / submitted) * 1000) / 10 : null;
        return { passRate, excellentRate };
    };

    const loadTemplateDetail = async (templateId) => {
        const tid = String(templateId ?? '').trim();
        if (!tid) return null;
        try {
            const tpl = await apiRequest(`/api/report-templates/${encodeURIComponent(tid)}`);
            if (tpl) return tpl;
        } catch {
        }
        const cached = getTemplates().find(t => String(t?.id || '') === tid) || null;
        return cached;
    };

    const loadReport = async (id) => {
        try {
            const r = await apiRequest(`/api/report-instances/${encodeURIComponent(String(id))}`);
            if (r) return { report: r, backend: true };
        } catch {
        }
        const local = getReports().find(x => String(x.id) === String(id)) || null;
        return { report: local, backend: false };
    };

    const updateReportAny = async (id, next, backend) => {
        try {
            if (backend) {
                await apiRequest('/api/report-instances/upsert', { method: 'POST', body: JSON.stringify(next) });
            } else {
                updateReport(id, next);
            }
        } catch {
        }
    };

    const buildEvalSeries = async (evalIds) => {
        const ids = Array.isArray(evalIds) ? evalIds.map(x => String(x || '').trim()).filter(Boolean) : [];
        const rows = [];
        for (let i = 0; i < ids.length; i += 1) {
            const eid = ids[i];
            try {
                const a = await apiRequest(`/api/assessments/${encodeURIComponent(eid)}`);
                const s = await apiRequest(`/api/assessments/${encodeURIComponent(eid)}/stats`);
                const time = pickAssessmentTime(a) || String(s?.updatedAt || '');
                const { passRate, excellentRate } = buildPassExcellent(s || {});
                const jobFitByDim = Array.isArray(s?.fitByDim)
                    ? s.fitByDim.map(d => ({ dim: String(d?.dim || ''), pct: Number(d?.avgFit ?? d?.pct ?? d?.fit) }))
                        .filter(d => d.dim && Number.isFinite(d.pct))
                    : [];
                rows.push({
                    evalId: eid,
                    time,
                    name: String(a?.name || '测评'),
                    scope: String(a?.scope || ''),
                    participants: Number(s?.participantCount || s?.submittedCount || 0) || 0,
                    avgScore: s?.avgScore == null ? null : Number(s.avgScore),
                    maxScore: s?.maxScore == null ? null : Number(s.maxScore),
                    minScore: s?.minScore == null ? null : Number(s.minScore),
                    passRate,
                    excellentRate,
                    personalScore: null,
                    personalRank: null,
                    personalTotal: null,
                    jobFitOverall: s?.avgFitOverall == null ? null : Number(s.avgFitOverall),
                    jobFitByDim
                });
            } catch {
            }
        }
        return rows;
    };

    const getQueue = () => {
        try {
            const raw = memStore.get('reportGenerateQueue:v1');
            const arr = raw ? JSON.parse(raw) : [];
            return Array.isArray(arr) ? arr.map(String).filter(Boolean) : [];
        } catch {
            return [];
        }
    };

    const setQueue = (ids) => {
        try {
            memStore.set('reportGenerateQueue:v1', JSON.stringify(Array.isArray(ids) ? ids : []));
        } catch {
        }
    };

    const init = async () => {
        const q = getQuery();
        const id = String(q.get('id') || '').trim();
        const returnUrl = String(q.get('returnUrl') || '').trim();
        if (!(window.FrontAuthz?.isTeacher?.() ?? false)) {
            toast('权限不足，无法生成报告', 'warning');
            window.location.href = returnUrl || 'report-reports.html';
            return;
        }
        const meta = $('#rg-meta');
        if (!id) {
            if (meta) meta.textContent = '缺少报告ID';
            setProgress(0, '缺少报告ID，无法生成', 'error');
            return;
        }
        const loaded = await loadReport(id);
        const report = loaded.report;
        const backend = loaded.backend;
        if (!report) {
            if (meta) meta.textContent = '报告不存在';
            setProgress(0, '报告不存在或已删除', 'error');
            return;
        }
        if (meta) meta.textContent = `当前报告：${report.name}`;

        setProgress(10, '生成中...', 'info');
        try {
            const evalIds = Array.isArray(report.evalIds) ? report.evalIds : (report.assessmentId ? [report.assessmentId] : []);
            setProgress(20, '读取模板配置...', 'info');
            const tpl = report?.templateId != null ? await loadTemplateDetail(report.templateId) : null;

            setProgress(30, '汇总测评数据...', 'info');
            const series = await buildEvalSeries(evalIds);
            const primaryEvalId = String(report.assessmentId || (Array.isArray(evalIds) ? evalIds[0] : '') || '').trim();
            const next = { ...report };
            next.evalSeries = series;
            if (!Array.isArray(next.components) || next.components.length === 0) {
                const comps = Array.isArray(tpl?.components) ? tpl.components : [];
                if (comps.length) next.components = comps.map(c => ({ ...c }));
            }
            const latest = series[series.length - 1] || null;
            next.evalName = latest?.name || next.evalName || '';
            next.evalTime = latest?.time || next.evalTime || '';
            next.groupName = latest?.scope || next.groupName || '';
            next.generatedAt = next.generatedAt || next.createdAt || '';
            if (primaryEvalId && !String(next.jobName || '').trim()) {
                try {
                    const a0 = await apiRequest(`/api/assessments/${encodeURIComponent(primaryEvalId)}`);
                    const jn = String(a0?.testName || '').trim();
                    if (jn) next.jobName = jn;
                } catch {
                }
            }

            const isPersonalParent = String(next.dimension) === 'personal'
                && Array.isArray(next.personReportIds)
                && next.personReportIds.length > 0
                && !String(next.studentId || '').trim();

            if (isPersonalParent) {
                const childIds = next.personReportIds.map(String).filter(Boolean);
                setProgress(40, `生成个人报告（${childIds.length}人）...`, 'info');
                for (let i = 0; i < childIds.length; i += 1) {
                    const cid = childIds[i];
                    const pct = 40 + Math.round(((i + 1) / childIds.length) * 45);
                    setProgress(pct, `生成个人报告：${i + 1}/${childIds.length}`, 'info');
                    const loadedChild = await loadReport(cid);
                    const child = loadedChild.report;
                    const childBackend = loadedChild.backend;
                    if (!child) continue;

                    const childNext = { ...child };
                    childNext.evalSeries = series.map(x => ({ ...x }));
                    if (!Array.isArray(childNext.components) || childNext.components.length === 0) {
                        const base = Array.isArray(next.components) ? next.components : [];
                        if (base.length) childNext.components = base.map(c => ({ ...c }));
                    }
                    childNext.evalName = next.evalName || childNext.evalName || '';
                    childNext.evalTime = next.evalTime || childNext.evalTime || '';
                    childNext.groupName = next.groupName || childNext.groupName || '';
                    childNext.generatedAt = childNext.generatedAt || childNext.createdAt || '';
                    if (primaryEvalId && !String(childNext.jobName || '').trim() && String(next.jobName || '').trim()) {
                        childNext.jobName = next.jobName;
                    }

                    const sid = String(childNext.studentId || '').trim();
                    if (primaryEvalId && sid) {
                        try {
                            const attempts = await apiRequest(`/api/assessments/${encodeURIComponent(primaryEvalId)}/attempts?userId=${encodeURIComponent(sid)}`);
                            const arr = Array.isArray(attempts) ? attempts : [];
                            const first = arr[0] || null;
                            if (first?.attemptId) {
                                const detail = await apiRequest(`/api/assessments/${encodeURIComponent(primaryEvalId)}/attempts/${encodeURIComponent(String(first.attemptId))}`);
                                childNext.personalScore = Number(detail?.totalScore || 0) || 0;
                                childNext.jobFit = detail?.jobFit || null;
                                childNext.attemptId = first.attemptId;
                                childNext.reportData = { responses: detail?.responses, markingScores: detail?.markingScores };
                        try {
                            const allAttempts = await apiRequest(`/api/assessments/${encodeURIComponent(primaryEvalId)}/attempts`);
                            const info = computePersonalRank(allAttempts, report?.attemptStrategy || 'last', sid);
                            childNext.personalRank = info.rank;
                            childNext.personalTotal = info.total;
                        } catch {
                        }
                                const row = Array.isArray(childNext.evalSeries) ? childNext.evalSeries.find(x => String(x?.evalId || '') === primaryEvalId) : null;
                                if (row) row.personalScore = childNext.personalScore;
                        if (row) row.personalRank = childNext.personalRank;
                        if (row) row.personalTotal = childNext.personalTotal;
                                if (row && childNext.jobFit && childNext.jobFit.fitOverall != null) row.jobFitOverall = Number(childNext.jobFit.fitOverall);
                            }
                            childNext.status = 'unissued';
                            // 需求文档 5.1.3.2-A4：AI 文案组件需有稳定数据源并缓存到 reportJson（避免每次预览随机变化）。
                            childNext.computedTexts = computeComputedTexts(childNext);
                            childNext.errorReason = '';
                        } catch (err) {
                            childNext.status = 'failed';
                            childNext.errorReason = String(err?.message || err);
                        }
                    } else {
                        childNext.status = 'failed';
                        childNext.errorReason = sid ? '缺少测评ID' : '缺少学生ID';
                    }
                    await updateReportAny(cid, childNext, childBackend);
                }
                setProgress(90, '写入父报告...', 'info');
                next.status = 'unissued';
                next.computedTexts = computeComputedTexts(next);
                await updateReportAny(id, next, backend);
                setProgress(100, '生成成功', 'success');
            } else {
                if (String(next.dimension) === 'personal' && primaryEvalId && String(next.studentId || '').trim()) {
                    setProgress(55, '生成个人测评数据...', 'info');
                    const sid = String(next.studentId || '').trim();
                    const attempts = await apiRequest(`/api/assessments/${encodeURIComponent(primaryEvalId)}/attempts?userId=${encodeURIComponent(sid)}`);
                    const arr = Array.isArray(attempts) ? attempts : [];
                    const first = arr[0] || null;
                    if (first?.attemptId) {
                        const detail = await apiRequest(`/api/assessments/${encodeURIComponent(primaryEvalId)}/attempts/${encodeURIComponent(String(first.attemptId))}`);
                        next.personalScore = Number(detail?.totalScore || 0) || 0;
                        next.jobFit = detail?.jobFit || null;
                        next.attemptId = first.attemptId;
                        next.reportData = { responses: detail?.responses, markingScores: detail?.markingScores };
                        try {
                            const allAttempts = await apiRequest(`/api/assessments/${encodeURIComponent(primaryEvalId)}/attempts`);
                            const info = computePersonalRank(allAttempts, report?.attemptStrategy || 'last', sid);
                            next.personalRank = info.rank;
                            next.personalTotal = info.total;
                        } catch {
                        }
                        const row = Array.isArray(next.evalSeries) ? next.evalSeries.find(x => String(x?.evalId || '') === primaryEvalId) : null;
                        if (row) row.personalScore = next.personalScore;
                        if (row) row.personalRank = next.personalRank;
                        if (row) row.personalTotal = next.personalTotal;
                        if (row && next.jobFit && next.jobFit.fitOverall != null) row.jobFitOverall = Number(next.jobFit.fitOverall);
                    }
                    next.computedTexts = computeComputedTexts(next);
                }

                if (String(next.dimension) === 'group' && primaryEvalId) {
                    setProgress(75, '生成群体统计数据...', 'info');
                    try {
                        next.stats = await apiRequest(`/api/assessments/${encodeURIComponent(primaryEvalId)}/stats`);
                    } catch {
                    }
                    try {
                        next.questionStats = await apiRequest(`/api/assessments/${encodeURIComponent(primaryEvalId)}/question-stats`);
                    } catch {
                    }
                    next.computedTexts = computeComputedTexts(next);
                }

                setProgress(90, '写入报告...', 'info');
                next.status = 'unissued';
                await updateReportAny(id, next, backend);
                setProgress(100, '生成成功', 'success');
            }
        } catch (e) {
            await updateReportAny(id, { ...report, status: 'failed', errorReason: String(e?.message || e) }, backend);
            setProgress(100, `生成失败：${e?.message || e}`, 'error');
        }

        $('#rg-retry')?.addEventListener('click', () => {
            updateReportAny(id, { ...report, status: 'generating', errorReason: '' }, backend).catch(() => {});
            location.reload();
        });

        const goBack = () => {
            if (returnUrl) window.location.href = returnUrl;
            else history.back();
        };
        const goList = () => {
            if (returnUrl) window.location.href = returnUrl;
            else window.location.href = 'report-reports.html';
        };
        $('#rg-back')?.addEventListener('click', goBack);
        $('#rg-to-list')?.addEventListener('click', goList);
        $('#rg-open-detail')?.addEventListener('click', () => {
            window.location.href = `report-detail.html?${new URLSearchParams({ id }).toString()}`;
        });

        const queue = getQueue();
        if (queue.length) {
            const nextId = queue[0];
            setQueue(queue.slice(1));
            if (meta) meta.textContent = `已完成：${report.name}，将继续生成下一份（剩余 ${queue.length} 份）`;
            window.setTimeout(() => {
                window.location.href = `report-generate.html?${new URLSearchParams({ id: nextId, returnUrl }).toString()}`;
            }, 650);
            return;
        }
    };

    if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', init);
    else init();
})();
