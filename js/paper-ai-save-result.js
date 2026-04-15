document.addEventListener('DOMContentLoaded', () => {
    const params = new URLSearchParams(window.location.search || '');
    const paperId = params.get('paperId') || '';

    const titleEl = document.getElementById('paper-save-result-title');
    const subEl = document.getElementById('paper-save-result-sub');
    const infoEl = document.getElementById('paper-save-result-info');
    const iconEl = document.getElementById('paper-save-result-icon');
    const backEditBtn = document.getElementById('paper-save-result-back-edit');

    const safe = (v) => (v == null ? '' : String(v));

    // 前后端对接说明：
    // - 优先从后端读取试卷（/api/papers/{paperId}），避免依赖 sessionStorage 才能展示“保存结果”
    // - “是否写入题库”属于前端操作结果（后端未落此字段），仍以 sessionStorage 兜底展示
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

    const rows = [];
    const paper = {};

    const hydratePaperFromBackend = async () => {
        if (!paperId) return;
        try {
            const p = await apiRequest(`/api/papers/${encodeURIComponent(paperId)}`);
            if (p && typeof p === 'object') {
                paper.name = paper.name || p.name;
                paper.id = paper.id || p.id || paperId;
                paper.questionCount = Array.isArray(p.questions) ? p.questions.length : paper.questionCount;
            }
        } catch {
        }
    };

    const render = () => {
        rows.length = 0;
        rows.push({ k: '试卷名称', v: safe(paper.name || 'AI 生成试卷') });
        rows.push({ k: '试卷编号', v: safe(paper.id || paperId || '-') });
        rows.push({ k: '状态', v: safe(paper.status || '未发布') });
        rows.push({ k: '组卷方式', v: safe(paper.mode || 'AI 智能组卷') });
        rows.push({ k: '题目数量', v: safe(paper.questionCount ?? '-') });
        rows.push({ k: '总分（配置）', v: safe(paper.totalScore ?? '-') });
        rows.push({ k: '测评时长（分钟）', v: safe(paper.duration ?? '-') });
        rows.push({ k: '写入题库', v: '--' });

        if (titleEl) titleEl.textContent = '保存成功';
        if (subEl) subEl.textContent = '已保存试卷（未发布）。';

        if (infoEl) {
            infoEl.innerHTML = '';
            rows.forEach(r => {
                const row = document.createElement('div');
                row.className = 'paper-save-result-row';
                row.innerHTML = `<span class="k">${r.k}</span><span class="v">${r.v}</span>`;
                infoEl.appendChild(row);
            });
        }
    };

    hydratePaperFromBackend().finally(() => render());

    if (backEditBtn) {
        backEditBtn.addEventListener('click', () => {
            const id = paper.id || paperId;
            if (id) {
                window.location.href = `paper-ai.html?${new URLSearchParams({ paperId: id }).toString()}`;
            } else {
                window.location.href = 'paper-ai.html';
            }
        });
    }
});
