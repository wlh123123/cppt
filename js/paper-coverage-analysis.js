document.addEventListener('DOMContentLoaded', () => {
    const params = new URLSearchParams(window.location.search || '');
    const paperId = String(params.get('paperId') || '').trim();

    const backBtn = document.getElementById('paper-coverage-back');
    const modelSelect = document.getElementById('paper-coverage-model');
    const searchInput = document.getElementById('paper-coverage-search');
    const kpisEl = document.getElementById('paper-coverage-kpis');
    const legendEl = document.getElementById('paper-coverage-legend');
    const warnEl = document.getElementById('paper-coverage-warn');
    const treeEl = document.getElementById('paper-coverage-tree');

    const btnFilterAll = document.getElementById('paper-coverage-filter-all');
    const btnFilterCovered = document.getElementById('paper-coverage-filter-covered');
    const btnFilterUncovered = document.getElementById('paper-coverage-filter-uncovered');

    const escapeHtml = (s) => String(s ?? '').replace(/[&<>"']/g, (ch) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[ch]));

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

    const getPaperMap = () => {
        try {
            const raw = sessionStorage.getItem('paperLibraryPaperMap');
            if (!raw) return {};
            const parsed = JSON.parse(raw);
            return parsed && typeof parsed === 'object' ? parsed : {};
        } catch {
            return {};
        }
    };

    const getJobModels = () => {
        let models = [];
        try {
            const fromManager = window.ModelManager?.models;
            if (Array.isArray(fromManager) && fromManager.length) {
                models = fromManager;
            } else {
                const raw = sessionStorage.getItem('modelManagementModels');
                if (raw) {
                    const parsed = JSON.parse(raw);
                    if (Array.isArray(parsed)) models = parsed;
                }
            }
        } catch {
        }
        const normalized = (models || [])
            .filter(m => m && m.deleted !== true)
            .map(m => ({
                id: m.id,
                name: m.name || '',
                version: m.version || '',
                label: `${m.name || ''}${m.version ? ` (${m.version})` : ''}`.trim()
            }))
            .filter(m => m.id && m.label);
        if (normalized.length) return normalized;
        return [
            { id: 'demo-model-1', name: '演示岗位模型A', version: 'v1.0', label: '演示岗位模型A (v1.0)' },
            { id: 'demo-model-2', name: '演示岗位模型B', version: 'v2.1', label: '演示岗位模型B (v2.1)' },
            { id: 'demo-model-3', name: '演示岗位模型C', version: 'v1.3', label: '演示岗位模型C (v1.3)' }
        ];
    };

    const getAbilityTree = (modelId) => {
        const mid = String(modelId || '');
        try {
            const raw = sessionStorage.getItem('modelManagementModelRows');
            if (raw) {
                const map = JSON.parse(raw);
                const rows = map && map[mid];
                if (Array.isArray(rows) && rows.length) {
                    const dimMap = new Map();
                    rows.forEach(r => {
                        const dim = String(r.dim || '').trim() || '未分类';
                        const name = String(r.name || '').trim();
                        if (!name) return;
                        if (!dimMap.has(dim)) dimMap.set(dim, []);
                        const abilityId = String(r.abilityId || '').trim() || `${dim}::${name}`;
                        const w = Number(r.manual);
                        const weight = Number.isFinite(w) ? w : null;
                        dimMap.get(dim).push({ id: abilityId, name, weight });
                    });
                    return Array.from(dimMap.entries()).map(([dim, abilities]) => ({ dim, abilities }));
                }
            }
        } catch {
        }
        return [
            { dim: '基础能力', abilities: [{ id: '基础能力::沟通', name: '沟通能力', weight: 12.5 }, { id: '基础能力::协作', name: '协作能力', weight: 10 }] },
            { dim: '专业能力', abilities: [{ id: '专业能力::编码', name: '编码能力', weight: 18.8 }, { id: '专业能力::调试', name: '调试能力', weight: 16.2 }] }
        ];
    };

    const ensureModelRowsLoaded = async (modelId) => {
        const mid = String(modelId || '').trim();
        if (!mid) return;
        let map = {};
        try { map = JSON.parse(sessionStorage.getItem('modelManagementModelRows') || '{}') || {}; } catch { map = {}; }
        if (Array.isArray(map[mid]) && map[mid].length) return;

        let models = [];
        try { models = JSON.parse(sessionStorage.getItem('modelManagementModels') || '[]') || []; } catch { models = []; }
        let versionId = '';
        const hit = Array.isArray(models) ? models.find(m => String(m?.id || '') === mid) : null;
        if (hit?.versionId) versionId = String(hit.versionId);
        if (!versionId) {
            try {
                const list = await apiRequest('/api/job-models');
                if (Array.isArray(list)) {
                    try { sessionStorage.setItem('modelManagementModels', JSON.stringify(list)); } catch { }
                    const h2 = list.find(m => String(m?.id || '') === mid);
                    if (h2?.versionId) versionId = String(h2.versionId);
                }
            } catch {
            }
        }
        if (!versionId) return;

        try {
            const detail = await apiRequest(`/api/job-model-versions/${encodeURIComponent(versionId)}`);
            const abilities = Array.isArray(detail?.abilities) ? detail.abilities : [];
            const rows = abilities.map(a => ({
                abilityId: String(a?.abilityId || ''),
                dim: String(a?.dim || ''),
                name: String(a?.name || ''),
                manual: Number(a?.manual ?? a?.weight ?? 0) || 0,
                active: a?.active !== false
            })).filter(r => r.abilityId && r.dim && r.name);
            map[mid] = rows;
            try { sessionStorage.setItem('modelManagementModelRows', JSON.stringify(map)); } catch { }
        } catch {
        }
    };

    const getScorableQuestions = (paper) => {
        const p = paper || {};
        const questions = Array.isArray(p.questions) ? p.questions : [];
        const out = [];
        questions.forEach(q => {
            if (!q) return;
            if (q.type === 'material') {
                (Array.isArray(q.subQuestions) ? q.subQuestions : []).forEach(sq => {
                    if (sq) out.push({ q: sq, parent: q });
                });
                return;
            }
            out.push({ q, parent: null });
        });
        return out;
    };

    const getQuestionAbilities = (q) => {
        if (!q) return [];
        const ids = Array.isArray(q.aiAbilityIds) ? q.aiAbilityIds : [];
        const norm = ids.map(String).filter(Boolean);
        if (norm.length) return Array.from(new Set(norm));
        const tid = String(q.tagId || '').trim();
        if (tid) return [tid];
        return [];
    };

    const getTypeLabel = (type) => {
        const m = {
            single: '单选题',
            multi: '多选题',
            judge: '判断题',
            blank: '填空题',
            essay: '问答题',
            material: '材料题'
        };
        return m[String(type || '')] || String(type || '');
    };

    const formatScore = (v) => {
        const n = Number(v);
        if (!Number.isFinite(n)) return '-';
        const rounded = Math.round(n * 10) / 10;
        return String(rounded);
    };

    const state = {
        paperId,
        paper: null,
        models: [],
        modelId: '',
        tree: [],
        expandedDims: new Set(),
        filter: 'all',
        keyword: '',
        coverageMap: new Map(),
        paperAbilityNameMap: new Map(),
        mismatchAbilityIds: [],
        selectedDim: ''
    };

    const computeCoverage = (paper) => {
        const map = new Map();
        const items = getScorableQuestions(paper);
        let idx = 0;
        items.forEach(({ q }) => {
            idx += 1;
            const no = String(q.no || idx);
            const type = String(q.type || '');
            const score = formatScore(q.score);
            const abilityIds = getQuestionAbilities(q);
            abilityIds.forEach(aid => {
                const cur = map.get(aid) || [];
                cur.push({ no, type, score });
                map.set(aid, cur);
            });
        });
        return map;
    };

    const collectPaperAbilityNames = (paper) => {
        const map = new Map();
        const items = getScorableQuestions(paper);
        items.forEach(({ q }) => {
            const tagId = String(q?.tagId || '').trim();
            const tagName = String(q?.tagName || '').trim();
            if (tagId && tagName) map.set(tagId, tagName);
            const ids = Array.isArray(q?.aiAbilityIds) ? q.aiAbilityIds.map(String) : [];
            const names = Array.isArray(q?.aiAbilityNames) ? q.aiAbilityNames.map(String) : [];
            ids.forEach((id, i) => {
                const nm = String(names[i] || '').trim();
                if (id && nm) map.set(id, nm);
            });
        });
        return map;
    };

    const setActiveFilterBtn = () => {
        const all = [btnFilterAll, btnFilterCovered, btnFilterUncovered];
        all.forEach(b => b?.classList.remove('btn-primary'));
        all.forEach(b => b?.classList.add('btn-outline'));
        const target = state.filter === 'covered' ? btnFilterCovered : (state.filter === 'uncovered' ? btnFilterUncovered : btnFilterAll);
        target?.classList.remove('btn-outline');
        target?.classList.add('btn-primary');
    };

    const renderLegend = () => {
        if (!legendEl) return;
        legendEl.innerHTML = `
            <div class="paper-coverage-legend-item"><span class="dot covered"></span> 已覆盖</div>
            <div class="paper-coverage-legend-item"><span class="dot uncovered"></span> 未覆盖</div>
        `;
    };

    const renderKpis = (abilityIdsInModel) => {
        if (!kpisEl) return;
        const total = abilityIdsInModel.size;
        let covered = 0;
        abilityIdsInModel.forEach(id => {
            if ((state.coverageMap.get(id) || []).length > 0) covered += 1;
        });
        const uncovered = total - covered;
        const rate = total <= 0 ? 0 : Math.round((covered / total) * 1000) / 10;
        kpisEl.innerHTML = `
            <div class="paper-coverage-kpi"><span class="k">覆盖率</span><span class="v">${escapeHtml(String(rate))}%</span></div>
            <div class="paper-coverage-kpi"><span class="k">已覆盖</span><span class="v">${escapeHtml(String(covered))}</span></div>
            <div class="paper-coverage-kpi"><span class="k">未覆盖</span><span class="v">${escapeHtml(String(uncovered))}</span></div>
            <div class="paper-coverage-kpi"><span class="k">总数</span><span class="v">${escapeHtml(String(total))}</span></div>
        `;
    };

    const renderMismatch = (abilityIdsInModel) => {
        if (!warnEl) return;
        const mismatches = [];
        state.coverageMap.forEach((qs, aid) => {
            if (!abilityIdsInModel.has(String(aid))) mismatches.push(String(aid));
        });
        state.mismatchAbilityIds = mismatches;
        if (!mismatches.length) {
            warnEl.textContent = '';
            warnEl.style.display = 'none';
            return;
        }
        warnEl.style.display = '';
        const chips = mismatches.slice(0, 12).map(id => {
            const name = state.paperAbilityNameMap.get(id) || '';
            const text = name ? `${name}（${id}）` : id;
            return `<span class="qb-tag" style="border-color: rgba(227, 44, 44, 0.35); background: rgba(227, 44, 44, 0.08); color: rgba(140, 20, 20, 0.95);">${escapeHtml(text)}</span>`;
        }).join(' ');
        const more = mismatches.length > 12 ? `等 ${mismatches.length} 个` : '';
        warnEl.innerHTML = `
            <i class="ri-information-line"></i>
            发现 ${mismatches.length} 个能力点不在当前岗位模型中：已忽略/已标红
            <div style="margin-top:8px;display:flex;gap:8px;flex-wrap:wrap;">${chips}${more ? `<span style="color: rgba(140, 20, 20, 0.85);">${escapeHtml(more)}</span>` : ''}</div>
        `;
    };

    const applyFilters = (abilities, abilityIdsInModel) => {
        const keyword = String(state.keyword || '').trim();
        const kw = keyword ? keyword.toLowerCase() : '';
        return (abilities || []).filter(a => {
            const id = String(a.id || '');
            if (!abilityIdsInModel.has(id)) return false;
            const covered = (state.coverageMap.get(id) || []).length > 0;
            if (state.filter === 'covered' && !covered) return false;
            if (state.filter === 'uncovered' && covered) return false;
            if (!kw) return true;
            return String(a.name || '').toLowerCase().includes(kw);
        });
    };

    const formatWeight = (v) => {
        const n = Number(v);
        if (!Number.isFinite(n)) return '';
        const rounded = Math.round(n * 10) / 10;
        return `${rounded}%`;
    };

    const renderTree = () => {
        if (!treeEl) return;
        if (!state.modelId) {
            treeEl.innerHTML = '<div class="paper-empty">请先选择岗位模型</div>';
            return;
        }
        const tree = Array.isArray(state.tree) ? state.tree : [];
        const abilityIdsInModel = new Set();
        tree.forEach(d => (d.abilities || []).forEach(a => abilityIdsInModel.add(String(a.id))));

        renderKpis(abilityIdsInModel);
        renderLegend();
        renderMismatch(abilityIdsInModel);
        setActiveFilterBtn();

        const keyword = String(state.keyword || '').trim();
        const kw = keyword ? keyword.toLowerCase() : '';

        const dimHtml = tree.map(d => {
            const dim = String(d.dim || '').trim() || '未分类';
            const list = Array.isArray(d.abilities) ? d.abilities : [];
            const filtered = applyFilters(list, abilityIdsInModel);
            if (kw && filtered.length) state.expandedDims.add(dim);
            if (!filtered.length) return '';
            let coveredCount = 0;
            filtered.forEach(a => {
                if ((state.coverageMap.get(String(a.id)) || []).length > 0) coveredCount += 1;
            });
            const total = filtered.length;
            const status = coveredCount === 0 ? 'uncovered' : (coveredCount === total ? 'covered' : 'partial');
            const expanded = state.expandedDims.has(dim);
            const abilityRows = filtered.map(a => {
                const id = String(a.id || '');
                const covered = (state.coverageMap.get(id) || []).length > 0;
                const mismatch = state.mismatchAbilityIds.includes(id) ? 'mismatch' : '';
                const weightText = formatWeight(a.weight);
                return `
                    <div class="paper-coverage-node pc-ability ${covered ? 'covered' : 'uncovered'} ${mismatch}">
                        <span class="pc-name">${escapeHtml(a.name || id)}</span>
                        <span class="pc-meta">
                            ${weightText ? `<span class="pc-weight">${escapeHtml(weightText)}</span>` : ''}
                        </span>
                    </div>
                `;
            }).join('');
            return `
                <div class="paper-coverage-branch ${status}" data-dim="${escapeHtml(encodeURIComponent(dim))}">
                    <div class="paper-coverage-node pc-dim" data-dim-toggle="${escapeHtml(encodeURIComponent(dim))}">
                        <div class="pc-left">
                            <i class="ri-arrow-${expanded ? 'down' : 'right'}-s-line"></i>
                            <span class="pc-name">${escapeHtml(dim)}</span>
                        </div>
                        <div class="pc-right">${escapeHtml(String(coveredCount))}/${escapeHtml(String(total))}</div>
                    </div>
                    <div class="paper-coverage-children ${expanded ? '' : 'hidden'}">
                        ${abilityRows}
                    </div>
                </div>
            `;
        }).join('');

        treeEl.innerHTML = dimHtml || '<div class="paper-empty">暂无可展示的能力点</div>';
    };

    const loadPaper = async () => {
        const map = getPaperMap();
        const p = map && map[paperId];
        state.paper = p || null;
        if (!state.paper && paperId) {
            try {
                const p2 = await apiRequest(`/api/papers/${encodeURIComponent(paperId)}`);
                if (p2) {
                    state.paper = p2;
                    try {
                        map[String(paperId)] = JSON.parse(JSON.stringify(p2));
                        sessionStorage.setItem('paperLibraryPaperMap', JSON.stringify(map || {}));
                    } catch {
                    }
                }
            } catch {
            }
        }
        if (!state.paper) {
            if (treeEl) treeEl.innerHTML = '<div class="paper-empty">未找到试卷数据，请返回试卷编辑页重新进入</div>';
            return;
        }
        state.coverageMap = computeCoverage(state.paper);
        state.paperAbilityNameMap = collectPaperAbilityNames(state.paper);
    };

    const initModelSelect = () => {
        state.models = getJobModels();
        if (!modelSelect) return;
        modelSelect.innerHTML = ['<option value="">请选择岗位模型（含版本）...</option>']
            .concat(state.models.map(m => `<option value="${escapeHtml(m.id)}">${escapeHtml(m.label)}</option>`))
            .join('');
        modelSelect.value = '';
    };

    const onModelChange = async () => {
        state.modelId = String(modelSelect?.value || '').trim();
        state.selectedDim = '';
        if (!state.modelId) {
            state.tree = [];
            state.expandedDims = new Set();
            if (warnEl) warnEl.style.display = 'none';
            renderTree();
            return;
        }
        await ensureModelRowsLoaded(state.modelId);
        state.tree = getAbilityTree(state.modelId);
        state.expandedDims = new Set((state.tree || []).map(d => String(d.dim || '').trim() || '未分类'));
        renderTree();
    };

    backBtn?.addEventListener('click', () => {
        if (document.referrer) {
            try {
                const u = new URL(document.referrer);
                if (u.pathname.endsWith('/index.html') || u.pathname.endsWith('\\index.html') || u.href.includes('index.html')) {
                    window.history.back();
                    return;
                }
            } catch {
            }
        }
        const url = new URL('index.html', window.location.href);
        url.searchParams.set('sub', 'paper-mgmt');
        if (paperId) url.searchParams.set('openPaperId', paperId);
        window.location.href = url.toString();
    });

    modelSelect?.addEventListener('change', () => onModelChange());
    searchInput?.addEventListener('input', () => {
        state.keyword = String(searchInput.value || '');
        renderTree();
    });

    btnFilterAll?.addEventListener('click', () => { state.filter = 'all'; renderTree(); });
    btnFilterCovered?.addEventListener('click', () => { state.filter = 'covered'; renderTree(); });
    btnFilterUncovered?.addEventListener('click', () => { state.filter = 'uncovered'; renderTree(); });

    treeEl?.addEventListener('click', (e) => {
        const t = e.target;
        const toggle = t instanceof HTMLElement ? t.closest?.('[data-dim-toggle]') : null;
        if (toggle) {
            const dim = decodeURIComponent(String(toggle.getAttribute('data-dim-toggle') || ''));
            if (!dim) return;
            if (state.expandedDims.has(dim)) state.expandedDims.delete(dim);
            else state.expandedDims.add(dim);
            renderTree();
        }
    });

    initModelSelect();
    renderLegend();
    setActiveFilterBtn();
    renderTree();
    loadPaper().then(() => renderTree()).catch(() => {});
});
