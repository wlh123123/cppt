document.addEventListener('DOMContentLoaded', async () => {
    const params = new URLSearchParams(window.location.search || '');
    const paperId = params.get('paperId') || '';
    const name = params.get('name') || '';
    const assessmentId = params.get('assessmentId') || '';
    const attemptId = params.get('attemptId') || '';
    const userIdParam = params.get('userId') || params.get('personId') || '';

    const titleEl = document.getElementById('paper-assessment-detail-title');
    const metaEl = document.getElementById('paper-assessment-detail-meta');
    const backBtn = document.getElementById('paper-assessment-detail-back');
    const backPaperLink = document.getElementById('paper-assessment-detail-back-paper');
    const mainEl = document.getElementById('paper-assessment-detail-main');

    const reportTitleEl = document.getElementById('paper-report-title');
    const reportSubEl = document.getElementById('paper-report-sub');
    const reportAiEl = document.getElementById('paper-report-ai');
    const reportRadarEl = document.getElementById('paper-report-radar');
    const reportDimTitleEl = document.getElementById('paper-report-dim-title');
    const reportBarsEl = document.getElementById('paper-report-bars');
    const reportTagsEl = document.getElementById('paper-report-tags');
    const reportErrorFilterEl = document.getElementById('paper-report-error-filter');
    const reportErrorListEl = document.getElementById('paper-report-error-list');
    const reportTimelineEl = document.getElementById('paper-report-timeline');
    const reportResourcesEl = document.getElementById('paper-report-resources');
    const reportDownloadEl = document.getElementById('paper-report-download');

    backBtn?.addEventListener('click', () => history.back());
    if (backPaperLink) {
        if (paperId) {
            backPaperLink.href = `paper-detail.html?${new URLSearchParams({ paperId, tab: 'assessment' }).toString()}`;
        } else {
            backPaperLink.href = 'paper-detail.html?tab=assessment';
        }
    }

    const safe = (v) => (v == null ? '-' : String(v));
    const clamp = (n, min, max) => Math.max(min, Math.min(max, n));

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

    const normalizeText = (s) => String(s == null ? '' : s).trim().toLowerCase();
    const parseChoiceSet = (raw) => {
        const s = String(raw == null ? '' : raw).trim();
        if (!s) return new Set();
        if (Array.isArray(raw)) return new Set(raw.map(x => String(x).trim()).filter(Boolean));
        return new Set(s.split(/[,，\s]+/).map(x => String(x).trim()).filter(Boolean));
    };
    const toBool = (raw) => {
        const s = String(raw == null ? '' : raw).trim().toLowerCase();
        if (!s) return null;
        if (['1', 'true', 't', 'y', 'yes', '对', '正确', '是'].includes(s)) return true;
        if (['0', 'false', 'f', 'n', 'no', '错', '错误', '否'].includes(s)) return false;
        return null;
    };
    const parseBlankAnswers = (expected) => {
        const s = String(expected == null ? '' : expected);
        const parts = s.split(/[\n\r|；;]+/).map(x => x.trim()).filter(Boolean);
        return parts;
    };
    const scoreObjective = (q, gotRaw, max) => {
        const type = String(q?.type || '');
        if (!max || max <= 0) return 0;
        if (type === 'judge') {
            const exp = toBool(q?.answer);
            const got = toBool(gotRaw);
            if (exp == null || got == null) return 0;
            return exp === got ? max : 0;
        }
        if (type === 'blank') {
            const expected = String(q?.answer || '').trim();
            if (!expected) return 0;
            const got = normalizeText(gotRaw);
            if (!got) return 0;
            for (const e of parseBlankAnswers(expected)) {
                if (normalizeText(e) === got) return max;
            }
            return 0;
        }
        if (type === 'multi') {
            const expected = String(q?.answer || '').trim();
            if (!expected) return 0;
            const expectedSet = parseChoiceSet(expected);
            const gotSet = parseChoiceSet(gotRaw);
            if (!expectedSet.size || !gotSet.size) return 0;
            for (const x of gotSet) if (!expectedSet.has(x)) return 0;
            let missed = false;
            for (const x of expectedSet) {
                if (!gotSet.has(x)) { missed = true; break; }
            }
            if (!missed) return max;
            const missMode = q?.multiScoring?.missMode === 'partial' ? 'partial' : 'strict';
            if (missMode !== 'partial') return 0;
            const pct = Number(q?.multiScoring?.missPercent || 0) || 0;
            const p = Math.max(0, Math.min(100, pct));
            return Math.round((max * p) / 100 * 10) / 10;
        }
        if (type === 'single') {
            const exp = normalizeText(q?.answer);
            const got = normalizeText(gotRaw);
            if (!exp || !got) return 0;
            return exp === got ? max : 0;
        }
        return 0;
    };

    const renderBackend = async () => {
        const role = window.FrontAuthz?.getRole?.() || '';
        if (role && role !== 'teacher' && role !== 'admin' && role !== 'student') {
            toast('当前角色无法查看测评详情', 'warning');
            return;
        }
        const uid = userIdParam || (window.FrontAuthz?.getUserId?.() || '');
        const a = await apiRequest(`/api/assessments/${encodeURIComponent(assessmentId)}`);
        const attempt = await apiRequest(`/api/assessments/${encodeURIComponent(assessmentId)}/attempts/${encodeURIComponent(String(attemptId))}`);
        const markingPaper = await apiRequest(`/api/assessments/${encodeURIComponent(assessmentId)}/paper`);
        const wrongItems = uid ? await apiRequest(`/api/wrong-items?${new URLSearchParams({ userId: uid, assessmentId, attemptId: String(attemptId) }).toString()}`) : [];

        const paperName = String(a?.testName || a?.name || '');
        const userName = String(attempt?.userName || name || '');
        const submittedAt = String(attempt?.submittedAt || '');
        const totalScore = Number(attempt?.totalScore || 0) || 0;

        if (titleEl) titleEl.textContent = `${safe(userName)} · 测评详情`;
        if (metaEl) metaEl.textContent = `${safe(paperName)} · ${safe(a?.type || '')} · ${submittedAt ? safe(submittedAt) : safe(attempt?.status || '')}`;

        const qList = Array.isArray(markingPaper?.questions) ? markingPaper.questions : [];
        const respList = Array.isArray(attempt?.responses) ? attempt.responses : [];
        const scoreList = Array.isArray(attempt?.markingScores) ? attempt.markingScores : [];
        const scoreByQid = new Map(scoreList.map(x => [String(x?.questionId || ''), Number(x?.score || 0) || 0]));
        const respByQid = new Map(respList.map(x => [String(x?.questionId || ''), x?.value]));

        const dimAgg = new Map();
        let maxSum = 0;
        let earnedSum = 0;
        for (const q of qList) {
            const qid = String(q?.id || '');
            const max = Number(q?.score || 0) || 0;
            maxSum += max;
            let earned = 0;
            const type = String(q?.type || '');
            if (type === 'essay' || type === 'subjective') {
                earned = scoreByQid.get(qid) || 0;
            } else {
                earned = scoreObjective(q, respByQid.get(qid), max);
            }
            earnedSum += earned;
            const dim = String(q?.dim || q?.dimension || '综合').trim() || '综合';
            const cur = dimAgg.get(dim) || { dim, max: 0, earned: 0 };
            cur.max += max;
            cur.earned += earned;
            dimAgg.set(dim, cur);
        }

        const derivedTotal = maxSum > 0 ? Math.round(earnedSum * 10) / 10 : totalScore;
        const pass = maxSum > 0 ? (earnedSum >= maxSum * 0.6) : (derivedTotal >= 60);
        const accuracy = maxSum > 0 ? Math.round((earnedSum / maxSum) * 100) : 0;

        if (mainEl) {
            const rows = [
                { k: '考生', v: safe(userName) },
                { k: '测评', v: safe(paperName) },
                { k: '提交时间', v: safe(submittedAt || '-') },
                { k: '题目数', v: safe(qList.length) },
                { k: '得分', v: maxSum > 0 ? `${safe(Math.round(earnedSum * 10) / 10)}/${safe(maxSum)}` : safe(derivedTotal) },
                { k: '是否达标', v: pass ? '达标' : '待提升' },
                { k: '达标率', v: maxSum > 0 ? `${accuracy}%` : '-' }
            ];
            mainEl.innerHTML = rows.map(r => `
                <div class="paper-table-row">
                    <div>${r.k}</div>
                    <div>${r.v}</div>
                    <div></div>
                </div>
            `).join('');
        }

        const dims = Array.from(dimAgg.values())
            .filter(x => x.max > 0)
            .map(x => ({ name: x.dim, pct: Math.round((x.earned / x.max) * 100) }))
            .sort((x, y) => y.pct - x.pct);

        if (reportTitleEl) reportTitleEl.textContent = `${safe(paperName)} · 测评报告`;
        if (reportSubEl) reportSubEl.textContent = `题目数：${qList.length} · ${submittedAt ? `提交：${submittedAt}` : '未提交'}`;
        if (reportAiEl) {
            const top = dims[0]?.name || '综合';
            const low = dims[dims.length - 1]?.name || '综合';
            reportAiEl.textContent = [
                `综合表现：${maxSum > 0 ? `${accuracy}%` : safe(attempt?.status || '-')}`,
                `优势维度：${top}`,
                `优先提升：${low}`,
                `错题数：${Array.isArray(wrongItems) ? wrongItems.length : 0}`
            ].join('\n');
        }
        if (reportRadarEl) {
            reportRadarEl.innerHTML = dims.length ? '' : '<div style="color:rgba(17,17,17,.55);">暂无维度数据</div>';
        }
        if (reportDimTitleEl) reportDimTitleEl.textContent = dims.length ? '维度表现' : '维度表现（暂无数据）';
        if (reportBarsEl) {
            reportBarsEl.innerHTML = dims.slice(0, 8).map(d => `
                <div class="paper-dim-bar">
                    <div class="paper-dim-bar__label">${safe(d.name)}</div>
                    <div class="paper-dim-bar__track"><div class="paper-dim-bar__fill" style="width:${clamp(d.pct, 0, 100)}%;"></div></div>
                    <div class="paper-dim-bar__val">${clamp(d.pct, 0, 100)}%</div>
                </div>
            `).join('') || '<div style="color:rgba(17,17,17,.55);">暂无维度数据</div>';
        }
        if (reportErrorListEl) {
            const list = Array.isArray(wrongItems) ? wrongItems : [];
            reportErrorListEl.innerHTML = list.map((it, idx) => `
                <div class="paper-error-item">
                    <div class="paper-error-item__title">${idx + 1}. ${safe(it.title || it.stem || '题目')}</div>
                    <div class="paper-error-item__meta">类型：${safe(it.questionType)} · 维度：${safe(it.dim)} · 得分：${safe(it.earnedScore)}/${safe(it.maxScore)}</div>
                </div>
            `).join('') || '<div style="color:rgba(17,17,17,.55);">暂无错题。</div>';
        }
        if (reportTimelineEl) {
            const steps = [
                { t: submittedAt || '-', d: submittedAt ? '已提交' : '未提交' },
                { t: '-', d: '数据归档' }
            ];
            reportTimelineEl.innerHTML = steps.map(s => `
                <div class="paper-timeline-item">
                    <div class="paper-timeline-item__time">${safe(s.t)}</div>
                    <div class="paper-timeline-item__desc">${safe(s.d)}</div>
                </div>
            `).join('');
        }
        if (reportResourcesEl) {
            reportResourcesEl.innerHTML = '<div style="color:rgba(17,17,17,.55);">暂无推荐资源。</div>';
        }
        reportDownloadEl?.addEventListener('click', () => {
            const blob = new Blob([JSON.stringify({ assessment: a, attempt, markingPaper, wrongItems }, null, 2)], { type: 'application/json;charset=utf-8' });
            const url = URL.createObjectURL(blob);
            const a0 = document.createElement('a');
            a0.href = url;
            a0.download = `attempt-${assessmentId}-${attemptId}.json`;
            a0.click();
            URL.revokeObjectURL(url);
        });
    };

    if (assessmentId && attemptId) {
        try {
            if (backPaperLink) backPaperLink.href = `index.html#assessment-management`;
            await renderBackend();
        } catch (e) {
            if (titleEl) titleEl.textContent = '测评详情';
            if (metaEl) metaEl.textContent = `加载失败：${e?.message || e}`;
            toast(e?.message || e, 'error');
        }
        return;
    }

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

    const loadIndividualPayload = () => {
        if (!paperId || !name) return null;
        const key = `paperAssessmentIndividual:${paperId}:${name}`;
        try {
            const raw = sessionStorage.getItem(key);
            if (!raw) return null;
            return JSON.parse(raw);
        } catch {
            return null;
        }
    };

    const loadPaperMeta = () => {
        let aiPayload = null;
        let manualPayload = null;
        try {
            const raw = paperId ? sessionStorage.getItem(`paperAiEditorPayload:${paperId}`) : null;
            if (raw) aiPayload = JSON.parse(raw);
        } catch {
            aiPayload = null;
        }
        try {
            const raw = paperId ? sessionStorage.getItem(`paperManualDraft:${paperId}`) : null;
            if (raw) manualPayload = JSON.parse(raw);
        } catch {
            manualPayload = null;
        }
        if (aiPayload?.paper) return aiPayload.paper;
        if (manualPayload?.paper) return manualPayload.paper;
        return null;
    };

    const seedBase = hashString(`${paperId}|${name}`);
    const rand = mulberry32(seedBase || 1);

    const payload = loadIndividualPayload();
    const paper = payload?.paper || loadPaperMeta() || { id: paperId, name: '', mode: '', status: '', model: '', totalScore: '' };
    const individual = payload?.individual || { name, status: '已完成', score: Math.round(40 + rand() * 60), remark: '-' };

    const questionCount = 12 + Math.floor(rand() * 9);
    const durationMinutes = 18 + Math.floor(rand() * 42);
    const totalScore = Number(paper?.totalScore) || 100;
    const earnedScore = individual?.score !== '-' ? Number(individual.score) : Math.round(40 + rand() * 60);
    const pass = totalScore ? earnedScore >= totalScore * 0.6 : earnedScore >= 60;
    const accuracy = 55 + Math.floor(rand() * 41);
    const submitAt = (() => {
        const base = new Date();
        base.setMinutes(base.getMinutes() - Math.floor(rand() * 240));
        return base.toISOString().slice(0, 16).replace('T', ' ');
    })();

    if (titleEl) titleEl.textContent = `${safe(individual.name)} · 测评详情`;
    if (metaEl) metaEl.textContent = `${safe(paper.name)} · ${safe(paper.model)} · ${safe(paper.mode)} · ${safe(individual.status)}`;

    if (mainEl) {
        const rows = [
            { k: '考生', v: safe(individual.name) },
            { k: '状态', v: safe(individual.status) },
            { k: '判定', v: safe(individual.remark) },
            { k: '参考总分', v: safe(paper.totalScore) },
            { k: '测评提交时间', v: safe(submitAt) },
            { k: '用时', v: `${safe(durationMinutes)} 分钟` },
            { k: '答题数', v: safe(questionCount) },
            { k: '得分', v: `${safe(earnedScore)}/${safe(totalScore)}` },
            { k: '是否达标', v: pass ? '达标' : '待提升' },
            { k: '达标率', v: `${accuracy}%` }
        ];
        mainEl.innerHTML = rows.map(r => `
            <div class="paper-table-row">
                <div>${r.k}</div>
                <div>${r.v}</div>
                <div></div>
            </div>
        `).join('');
    }

    const pct = totalScore ? Math.round((earnedScore / totalScore) * 100) : 0;
    const levelLabel = (() => {
        if (pct >= 85) return '优秀';
        if (pct >= 70) return '良好';
        if (pct >= 60) return '合格';
        return '待提升';
    })();

    const dimensionDefs = [
        {
            key: 'tools',
            name: '工具要求',
            points: ['环境配置', '版本管理', 'IDE/调试', '构建与发布', '日志与监控', '效率工具']
        },
        {
            key: 'quality',
            name: '综合素质',
            points: ['沟通协作', '需求理解', '问题定位', '学习能力', '时间管理', '规范意识']
        },
        {
            key: 'skills',
            name: '技术技能',
            points: ['语言基础', '数据结构', '数据库', '网络基础', '工程实践', '系统设计']
        }
    ];

    const buildDimensionData = () => {
        return dimensionDefs.map((def, dimIdx) => {
            const points = def.points.map((p, i) => {
                const drift = (rand() - 0.5) * 26;
                const bias = dimIdx === 2 ? 4 : (dimIdx === 0 ? 1 : 0);
                const value = clamp(pct + drift + bias + (i % 2 === 0 ? 2 : -2), 20, 98);
                return { name: p, value: Math.round(value) };
            });
            const avg = points.length ? points.reduce((s, p) => s + p.value, 0) / points.length : pct;
            return { ...def, value: Math.round(clamp(avg, 20, 98)), points };
        });
    };

    const dimData = buildDimensionData();
    const dims = dimData.map(d => ({ key: d.key, name: d.name, value: d.value }));
    const sortedDims = [...dims].sort((a, b) => b.value - a.value);
    const strongDims = sortedDims.slice(0, 2);
    const weakDims = [...sortedDims].reverse().slice(0, 2);

    const aiComment = (() => {
        const goal = pct >= 80 ? '进入岗位实战与协作交付阶段' : (pct >= 60 ? '稳定胜任岗位核心任务' : '先补齐基础能力并建立学习闭环');

        const oneStrong = strongDims[0]?.name || '技术技能';
        const oneWeak = weakDims[0]?.name || '综合素质';

        const plans = [
            `职业规划建议：以“${goal}”为目标，先把 ${oneWeak} 拉到稳定可用，再用 ${oneStrong} 做亮点输出。`,
            `补短板路径（建议 4 周）：`,
            `第 1 周：围绕 ${oneWeak} 做“概念清单 + 典型场景 + 自测题”，每天 30-45 分钟复盘错因。`,
            `第 2 周：把 ${oneWeak} 的关键点放入 1 个小项目（或真实任务）中验证，输出 1 份总结（流程/模板/清单）。`,
            `第 3 周：针对薄弱点做专项练习（错题→同类题→变式题），每类至少 10 题，形成错题本。`,
            `第 4 周：对照岗位要求做一次“模拟交付”检查：工具链、沟通协作、质量规范、问题定位各走一遍，最后复测对比提升。`,
            `当前优势：${strongDims.map(s => s.name).join('、')}；优先补齐：${weakDims.map(w => w.name).join('、')}。`,
            `综合判断：${levelLabel}（${earnedScore}/${totalScore}），建议把“补短板”任务拆成可执行的每周目标与验收标准。`
        ];
        return plans.join('\n');
    })();

    const makeRadarSvg = (items, activeKey) => {
        const size = 260;
        const center = size / 2;
        const maxR = 92;
        const level = [0.25, 0.5, 0.75, 1];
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
                const r01 = isValues ? (Math.max(0, Math.min(100, Number(r01OrValues[i] || 0))) / 100) : r01OrValues;
                const p = polar(i, r01);
                return `${p.x.toFixed(1)},${p.y.toFixed(1)}`;
            }).join(' ');
            return pts;
        };

        const grid = level.map(l => `<polygon points="${poly(l, false)}" fill="none" stroke="rgba(0,0,0,0.08)"/>`).join('');
        const axes = items.map((_, i) => {
            const p = polar(i, 1);
            return `<line x1="${center}" y1="${center}" x2="${p.x.toFixed(1)}" y2="${p.y.toFixed(1)}" stroke="rgba(0,0,0,0.10)"/>`;
        }).join('');
        const std = poly(items.map(() => 85), true);
        const actual = poly(items.map(it => it.value), true);

        const labels = items.map((it, i) => {
            const p = polar(i, 1.15);
            const anchor = p.x < center - 6 ? 'end' : (p.x > center + 6 ? 'start' : 'middle');
            const isActive = activeKey && it.key === activeKey;
            const fill = isActive ? 'rgba(108,93,211,0.95)' : 'rgba(0,0,0,0.65)';
            return `<text data-dim="${it.key}" x="${p.x.toFixed(1)}" y="${p.y.toFixed(1)}" text-anchor="${anchor}" font-size="11" fill="${fill}" style="cursor:pointer;">${it.name}</text>`;
        }).join('');

        const points = items.map((it, i) => {
            const p = polar(i, 1);
            const isActive = activeKey && it.key === activeKey;
            const dotFill = isActive ? 'rgba(108,93,211,0.95)' : 'rgba(0,0,0,0.25)';
            return `
                <circle cx="${p.x.toFixed(1)}" cy="${p.y.toFixed(1)}" r="4" fill="${dotFill}"/>
                <circle data-dim="${it.key}" cx="${p.x.toFixed(1)}" cy="${p.y.toFixed(1)}" r="14" fill="transparent" style="cursor:pointer;"/>
            `;
        }).join('');

        return `
            <svg width="${size}" height="${size}" viewBox="0 0 ${size} ${size}">
                ${grid}
                ${axes}
                <polygon points="${std}" fill="rgba(0,0,0,0.03)" stroke="rgba(0,0,0,0.20)" stroke-dasharray="4,4"/>
                <polygon points="${actual}" fill="rgba(108,93,211,0.18)" stroke="rgba(108,93,211,0.65)" stroke-width="2"/>
                ${points}
                ${labels}
            </svg>
        `;
    };

    if (reportTitleEl) {
        const modelName = String(paper?.model || '').trim();
        reportTitleEl.textContent = modelName ? `${modelName} 测评报告` : '测评报告';
    }
    if (reportSubEl) {
        reportSubEl.textContent = `${safe(individual.name)} · ${safe(submitAt)} · 得分 ${safe(earnedScore)}/${safe(totalScore)}`;
    }
    if (reportAiEl) reportAiEl.textContent = aiComment;
    let activeDimKey = dimData[0]?.key || 'tools';
    const getDim = (key) => dimData.find(d => d.key === key) || dimData[0];

    const renderDimDetail = () => {
        const dim = getDim(activeDimKey);
        if (!dim) return;
        if (reportDimTitleEl) reportDimTitleEl.textContent = `当前维度：${safe(dim.name)}（点击雷达图切换）`;
        if (reportRadarEl) reportRadarEl.innerHTML = makeRadarSvg(dims, activeDimKey);
        if (reportBarsEl) {
            reportBarsEl.innerHTML = (dim.points || []).map(it => `
                <div class="paper-report-bar">
                    <div class="name" title="${safe(it.name)}">${safe(it.name)}</div>
                    <div class="track"><div class="fill" style="width:${it.value}%"></div></div>
                    <div class="val">${it.value}%</div>
                </div>
            `).join('');
        }
        if (reportTagsEl) {
            const points = Array.isArray(dim.points) ? [...dim.points] : [];
            points.sort((a, b) => b.value - a.value);
            const top = points.slice(0, 2);
            const bottom = points.slice(-2).reverse();
            reportTagsEl.innerHTML = [
                ...top.map(s => `<span class="paper-report-tag strong">优势：${safe(s.name)}</span>`),
                ...bottom.map(w => `<span class="paper-report-tag weak">需加强：${safe(w.name)}</span>`)
            ].join('');
        }
    };

    if (reportRadarEl) {
        reportRadarEl.addEventListener('click', (e) => {
            let el = e.target;
            let key = '';
            while (el && el !== reportRadarEl) {
                if (el.getAttribute) {
                    key = el.getAttribute('data-dim') || '';
                    if (key) break;
                }
                el = el.parentNode;
            }
            if (!key) return;
            activeDimKey = key;
            renderDimDetail();
        });
    }
    renderDimDetail();

    const errors = (() => {
        const qTypes = ['single', 'multi', 'judge', 'blank', 'essay'];
        const pickType = () => qTypes[Math.floor(rand() * qTypes.length)];
        const abilityPool = dimData.flatMap(d => (d.points || []).map(p => p.name));
        const make = (i) => {
            const type = pickType();
            const stem = [
                '请解释并发与并行的区别，并举例说明。',
                '以下关于数据库索引的描述，哪些是正确的？',
                '判断：在 HTTPS 中，数据传输全程都经过加密。',
                '填空：在浏览器端持久化存储的一种方式是 ____ 。',
                '给出一个可扩展的系统设计思路，并说明权衡点。'
            ][i % 5];
            const tags = [
                abilityPool[Math.floor(rand() * abilityPool.length)] || '工具要求',
                abilityPool[Math.floor(rand() * abilityPool.length)] || '技术技能'
            ].filter(Boolean).slice(0, 2);
            const userAnswer = ['A', 'B', 'C', 'D', '略'][Math.floor(rand() * 5)];
            const correctAnswer = ['A', 'B', 'C', 'D', '参考要点'][Math.floor(rand() * 5)];
            const explain = '建议先回到概念定义与边界条件，再用具体场景验证你的结论。';
            const hint = 'AI 点拨：把“结论”拆成 2-3 个可验证的子观点，会更不容易漏项。';
            const ok = rand() > 0.55;
            return {
                id: `e-${i}-${Math.floor(rand() * 10000)}`,
                type,
                weak: !ok,
                stem,
                tags,
                userAnswer,
                correctAnswer,
                explain,
                hint
            };
        };
        return Array.from({ length: 6 }).map((_, i) => make(i));
    })();

    const renderErrors = () => {
        if (!reportErrorListEl) return;
        const key = reportErrorFilterEl ? reportErrorFilterEl.value : 'all';
        const filtered = errors.filter(e => {
            if (key === 'all') return true;
            if (key === 'weak') return e.weak;
            return e.type === key;
        });
        reportErrorListEl.innerHTML = filtered.map((e, idx) => `
            <div class="paper-report-error" data-id="${safe(e.id)}">
                <div class="paper-report-error-head">
                    <div class="left">
                        <span class="flag">错</span>
                        <span class="title" title="${safe(e.stem)}">${safe(e.stem)}</span>
                    </div>
                    <div class="meta">${safe(e.type)} · #${idx + 1}</div>
                </div>
                <div class="paper-report-error-tags">
                    ${e.tags.map(t => `<span class="paper-report-tag ${e.weak ? 'weak' : 'strong'}">${safe(t)}</span>`).join('')}
                </div>
                <div class="paper-report-error-body">
用户答案：${safe(e.userAnswer)}
正确答案：${safe(e.correctAnswer)}

解析：${safe(e.explain)}

${safe(e.hint)}
                </div>
            </div>
        `).join('');

        Array.from(reportErrorListEl.querySelectorAll('.paper-report-error')).forEach(card => {
            const head = card.querySelector('.paper-report-error-head');
            head?.addEventListener('click', () => {
                card.classList.toggle('expanded');
            });
        });
    };

    reportErrorFilterEl?.addEventListener('change', renderErrors);
    renderErrors();

    if (reportTimelineEl) {
        const weakForPlan = weakDims.map(w => w.name).join('、');
        reportTimelineEl.innerHTML = [
            {
                t: '第一步：复习薄弱知识点',
                d: `优先复习：${weakForPlan}，建议按“概念→例题→总结”进行。`
            },
            {
                t: '第二步：完成专项练习',
                d: '针对错题关联能力点做 5-10 道变式题，强化边界条件与常见陷阱。'
            },
            {
                t: '第三步：预约重测',
                d: '建议 7 天后复测，观察短板是否收敛，并与本次结果对比。'
            }
        ].map(s => `
            <div class="paper-report-step">
                <div class="t">${safe(s.t)}</div>
                <div class="d">${safe(s.d)}</div>
            </div>
        `).join('');
    }

    if (reportResourcesEl) {
        reportResourcesEl.innerHTML = [
            { t: '推荐课程：核心知识梳理', d: '覆盖基础概念与常见题型陷阱，适合快速补齐短板。' },
            { t: '推荐文章：高频错题复盘方法', d: '从“错因→知识点→再练”建立可复用的复盘流程。' },
            { t: '推荐题库：专项练习合集', d: '按能力点拆分训练，支持重复练习与错题归档。' }
        ].map(r => `
            <div class="paper-report-resource">
                <div class="t">${safe(r.t)}</div>
                <div class="d">${safe(r.d)}</div>
            </div>
        `).join('');
    }

    reportDownloadEl?.addEventListener('click', () => window.UiDialog?.toast?.('原型：下载报告（PDF）', { type: 'info' }));
});
