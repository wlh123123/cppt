document.addEventListener('DOMContentLoaded', () => {
    const params = new URLSearchParams(window.location.search || '');
    const tab = params.get('tab') || 'home';
    const items = Array.from(document.querySelectorAll('[data-mc-tab]'));
    const mainEl = document.getElementById('mc-main');

    const safe = (v) => (v == null ? '' : String(v));

    const API_BASE = (location.protocol === 'file:' || location.origin === 'null') ? 'http://localhost:8080' : '';
    const API_CREDENTIALS = API_BASE ? 'omit' : 'include';

    const tokenName = String(sessionStorage.getItem('tokenName') || 'satoken').trim() || 'satoken';
    const tokenValue = String(sessionStorage.getItem('tokenValue') || '').trim();
    const sessionRole = String(sessionStorage.getItem('userRole') || '').trim();
    const userId = String(sessionStorage.getItem('userId') || '').trim();

    const setActive = (key) => {
        items.forEach(a => a.classList.toggle('active', a.dataset.mcTab === key));
    };

    const toast = (msg, type = 'info') => {
        try {
            window.UiDialog?.toast?.(String(msg || ''), { type });
        } catch {
        }
    };

    const apiRequest = async (url, options) => {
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
            if (json.code !== 0) throw new Error(String(json.message || '请求失败'));
            return json.data;
        }
        return json;
    };

    const downloadByFetch = async ({ url, filename }) => {
        const headers = {};
        if (tokenValue) headers[tokenName] = tokenValue;
        const res = await fetch(`${API_BASE}${url}`, { method: 'GET', credentials: API_CREDENTIALS, headers });
        if (!res.ok) throw new Error(`HTTP ${res.status}`);
        const blob = await res.blob();
        const objectUrl = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = objectUrl;
        a.download = String(filename || 'download');
        document.body.appendChild(a);
        a.click();
        a.remove();
        URL.revokeObjectURL(objectUrl);
    };

    if (!tokenValue || sessionRole !== 'student') {
        const url = `login.html?returnUrl=${encodeURIComponent(location.href)}`;
        window.location.replace(url);
        return;
    }

    const typeText = (t) => ({ job: '岗位技能测评', regular: '常规测评', personality: '性格测评' }[String(t || '')] || '测评');
    const scoreStatusText = (s) => (String(s || '') === 'published' ? '成绩已发布' : '成绩未发布');
    const runStatusLabel = (s) => {
        const k = String(s || '');
        if (k === 'not_started') return '未开始';
        if (k === 'in_progress') return '进行中';
        if (k === 'marking') return '阅卷中';
        if (k === 'ended') return '已结束';
        return '未知';
    };
    const fmtRange = (a) => {
        const s = String(a?.startAt || '').trim();
        const e = String(a?.endAt || '').trim();
        if (s && e) return `${s} ~ ${e}`;
        return s || e || '--';
    };

    const renderPlaceholder = (title) => {
        if (!mainEl) return;
        mainEl.innerHTML = `
            <div class="mc-page-wrap">
                <div class="mc-section">
                    <div class="mc-section-title">${safe(title)}</div>
                    <div class="mc-empty">建设中。</div>
                </div>
            </div>
        `;
    };

    const renderDiagnosis = async () => {
        if (!mainEl) return;
        mainEl.innerHTML = `
            <div class="mc-shell">
                <div class="mc-assess-tabs" role="tablist" aria-label="测评中心">
                    <button class="mc-assess-tab active" type="button" data-mc-tab2="my">我的测评</button>
                    <button class="mc-assess-tab" type="button" data-mc-tab2="results">我的测评结果</button>
                    <button class="mc-assess-tab" type="button" data-mc-tab2="reports">我的报告</button>
                </div>
                <section class="mc-section" data-mc-panel2="my" style="margin-top:12px;">
                    <div id="mc-my-assess" class="mc-test-grid"><div style="padding:10px;color:rgba(17,17,17,.55);">加载中...</div></div>
                </section>
                <section class="mc-section mc-hidden" data-mc-panel2="results" style="margin-top:12px;">
                    <div id="mc-my-results" class="mc-test-grid"><div style="padding:10px;color:rgba(17,17,17,.55);">加载中...</div></div>
                </section>
                <section class="mc-section mc-hidden" data-mc-panel2="reports" style="margin-top:12px;">
                    <div id="mc-my-reports" class="mc-test-grid"><div style="padding:10px;color:rgba(17,17,17,.55);">加载中...</div></div>
                </section>
            </div>
        `;

        const switchTab = (k) => {
            Array.from(mainEl.querySelectorAll('[data-mc-tab2]')).forEach(btn => btn.classList.toggle('active', btn.getAttribute('data-mc-tab2') === k));
            Array.from(mainEl.querySelectorAll('[data-mc-panel2]')).forEach(p => p.classList.toggle('mc-hidden', p.getAttribute('data-mc-panel2') !== k));
        };
        mainEl.addEventListener('click', (e) => {
            const btn = e.target?.closest?.('[data-mc-tab2]');
            if (!btn) return;
            switchTab(String(btn.getAttribute('data-mc-tab2') || 'my'));
        });

        let assess = [];
        try {
            const myAssess = await apiRequest('/api/me/assessments');
            assess = Array.isArray(myAssess) ? myAssess : [];
        } catch (e) {
            toast(e?.message || '加载测评失败', 'error');
        }

        const buildAssessCard = (a) => {
            const id = String(a?.id || '');
            const name = String(a?.name || a?.testName || '测评');
            const runStatus = String(a?.runStatus || '');
            const attempt = a?.pickedAttempt || null;
            const hasAttempt = !!attempt?.attemptId;
            const score = hasAttempt ? (attempt.totalScore == null ? '-' : String(attempt.totalScore)) : '-';
            const submittedAt = hasAttempt ? String(attempt.submittedAt || '') : '';
            const canStart = Boolean(a?.canStart);
            const btnLabel = hasAttempt ? '查看作答' : '开始测评';
            const href = hasAttempt
                ? `paper-assessment-detail.html?${new URLSearchParams({ assessmentId: id, attemptId: String(attempt.attemptId), userId: userId }).toString()}`
                : `mc-assessment-run.html?${new URLSearchParams({ assessmentId: id, testName: name }).toString()}`;
            return `
                <div class="mc-test-card" data-mc-assess-id="${safe(id)}">
                    <div class="mc-test-top">
                        <div class="mc-test-title">${safe(name)}</div>
                        <div style="display:flex;gap:8px;flex-wrap:wrap;justify-content:flex-end;">
                            <span class="mc-test-badge">${safe(typeText(a?.type))}</span>
                            <span class="mc-test-badge">${safe(runStatusLabel(runStatus))}</span>
                            <span class="mc-test-badge">${safe(scoreStatusText(a?.scoreStatus))}</span>
                        </div>
                    </div>
                    <div class="mc-test-meta">
                        <div>时间：${safe(fmtRange(a))}</div>
                        <div>提交：${safe(submittedAt || '--')}</div>
                        <div>得分：${safe(String(a?.scoreStatus || '') === 'published' ? score : '--')}</div>
                    </div>
                    <div class="mc-test-actions">
                        <a class="btn btn-primary ${canStart || hasAttempt ? '' : 'disabled'}" href="${href}" ${canStart || hasAttempt ? '' : 'aria-disabled=\"true\" onclick=\"return false;\"'}>${btnLabel}</a>
                    </div>
                </div>
            `;
        };

        const myWrap = mainEl.querySelector('#mc-my-assess');
        if (myWrap) myWrap.innerHTML = assess.length ? assess.map(buildAssessCard).join('') : `<div class="mc-empty">暂无测评。</div>`;

        const resultsWrap = mainEl.querySelector('#mc-my-results');
        if (resultsWrap) {
            const cards = assess
                .filter(a => String(a?.scoreStatus || '') === 'published' && String(a?.type || '') !== 'personality')
                .map(a => {
                    const id = String(a?.id || '');
                    const name = String(a?.name || a?.testName || '测评');
                    const attempt = a?.pickedAttempt || null;
                    if (!attempt?.attemptId) return '';
                    const href = `paper-assessment-detail.html?${new URLSearchParams({ assessmentId: id, attemptId: String(attempt.attemptId), userId: userId }).toString()}`;
                    return `
                        <div class="mc-test-card done">
                            <div class="top">
                                <div>
                                    <div class="mc-test-name">${safe(name)}</div>
                                    <div class="mc-test-meta">完成时间：${safe(attempt.submittedAt || '--')} · 得分：${safe(attempt.totalScore ?? '--')}</div>
                                </div>
                                <span class="mc-test-badge done">已发布成绩</span>
                            </div>
                            <div class="mc-test-actions">
                                <a class="mc-btn primary" href="${href}">查看成绩</a>
                            </div>
                        </div>
                    `;
                })
                .filter(Boolean);
            resultsWrap.innerHTML = cards.length ? cards.join('') : `<div class="mc-empty">暂无已发布成绩。</div>`;
        }

        const reportsWrap = mainEl.querySelector('#mc-my-reports');
        if (reportsWrap) {
            try {
                const myReports = await apiRequest('/api/report-instances');
                const reports = Array.isArray(myReports) ? myReports : [];
                reportsWrap.innerHTML = reports.length ? reports.map(r => {
                    const id = String(r?.id || '');
                    const name = String(r?.name || r?.title || '报告');
                    return `
                        <div class="mc-test-card done">
                            <div class="top">
                                <div>
                                    <div class="mc-test-name">${safe(name)}</div>
                                    <div class="mc-test-meta">发放时间：${safe(r?.issuedAt || '--')}</div>
                                </div>
                                <span class="mc-test-badge done">已发放报告</span>
                            </div>
                            <div class="mc-test-actions">
                                <a class="mc-btn primary" href="report-detail.html?${new URLSearchParams({ id }).toString()}">查看报告</a>
                                <button class="mc-btn" type="button" data-mc-act="dl-report" data-id="${safe(id)}">下载报告</button>
                            </div>
                        </div>
                    `;
                }).join('') : `<div class="mc-empty">暂无报告。</div>`;
            } catch (e) {
                reportsWrap.innerHTML = `<div class="mc-empty">加载报告失败：${safe(e?.message || e)}</div>`;
            }
        }

        mainEl.addEventListener('click', (e) => {
            const btn = e.target?.closest?.('[data-mc-act="dl-report"]');
            if (!btn) return;
            const id = String(btn.getAttribute('data-id') || '').trim();
            if (!id) return;
            btn.disabled = true;
            downloadByFetch({ url: `/api/report-instances/${encodeURIComponent(id)}/pdf`, filename: `report-${id}.pdf` })
                .catch((err) => toast(`下载失败：${err?.message || err}`, 'error'))
                .finally(() => { btn.disabled = false; });
        }, { passive: true });
    };

    const renderWrongbook = async () => {
        if (!mainEl) return;
        mainEl.innerHTML = `
            <div class="mc-page-wrap">
                <div class="mc-section">
                    <div class="mc-section-title">错题中心</div>
                    <div id="mc-wrong-list" class="mc-test-grid"><div style="padding:10px;color:rgba(17,17,17,.55);">加载中...</div></div>
                </div>
            </div>
        `;
        const listEl = document.getElementById('mc-wrong-list');
        try {
            const data = await apiRequest(`/api/wrong-items?${new URLSearchParams({ userId, type: 'all' }).toString()}`);
            const items = Array.isArray(data) ? data : [];
            listEl.innerHTML = items.length ? items.slice(0, 50).map(x => `
                <div class="mc-test-card">
                    <div class="mc-test-top">
                        <div class="mc-test-title">${safe(x?.questionStem || x?.stem || x?.questionTitle || '错题')}</div>
                        <div style="display:flex;gap:8px;flex-wrap:wrap;justify-content:flex-end;">
                            <span class="mc-test-badge">${safe(x?.status || '')}</span>
                        </div>
                    </div>
                    <div class="mc-test-meta">
                        <div>测评：${safe(x?.assessmentName || '--')}</div>
                        <div>更新时间：${safe(x?.updatedAt || x?.createdAt || '--')}</div>
                    </div>
                </div>
            `).join('') : `<div class="mc-empty">暂无错题。</div>`;
        } catch (e) {
            listEl.innerHTML = `<div class="mc-empty">加载错题失败：${safe(e?.message || e)}</div>`;
        }
    };

    setActive(tab);
    if (tab === 'diagnosis') renderDiagnosis();
    else if (tab === 'wrongbook') renderWrongbook();
    else if (tab === 'home') renderPlaceholder('专业群首页');
    else if (tab === 'group') renderPlaceholder('专业群园地');
    else if (tab === 'course') renderPlaceholder('课程中心');
    else if (tab === 'micro') renderPlaceholder('微课中心');
    else if (tab === 'material') renderPlaceholder('素材中心');
    else if (tab === 'note') renderPlaceholder('笔记中心');
    else renderPlaceholder('页面');
});

