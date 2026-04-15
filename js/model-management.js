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

class ModelManager {
    constructor() {
        this.data = [];
        this.models = [];
        this.sortKey = 'updatedAt';
        this.sortDir = 'desc';
        this.pendingDeleteId = '';
        this.deleteStep = 1;
        this.totalWeight = 0;
        this.warningCount = 0;
        
        // UI Elements
        this.views = {
            list: document.getElementById('view-model-management'),
            editor: document.getElementById('view-skill-model-editor'),
            personality: document.getElementById('view-personality-model')
        };
        
        this.tableBody = document.getElementById('editor-table-body');
        this.totalWeightEl = document.getElementById('total-weight');
        this.weightMsgEl = document.getElementById('weight-msg');
        this.globalWarningEl = document.getElementById('global-warning');
        
        // Coefficients from logic document
        this.alpha = 0.4; // P weight
        this.beta = 0.6;  // R weight
        this.gamma = 0.2; // Interaction
        
        // Modal
        this.jobSelectionModal = document.getElementById('job-selection-modal');
        this.jobCreateMethodWrap = document.getElementById('job-create-method');
        this.jobTargetWrap = document.getElementById('job-target-wrap');
        this.jobTargetSelect = document.getElementById('job-target-select');
        this.copyModal = document.getElementById('model-copy-modal');
        this.copyNameInput = document.getElementById('model-copy-name');
        this.copyVersionInput = document.getElementById('model-copy-version');
        this.pendingCopyFromId = '';
        this.deleteModal = document.getElementById('model-delete-modal');
        this.deleteModalTitle = document.getElementById('model-delete-title');
        this.deleteModalMsg = document.getElementById('model-delete-msg');
        this.deleteModalConfirm = document.getElementById('model-delete-confirm');
    }

    async init() {
        await this.refreshModelsFromApi();
        this.data = [];

        // Render the model list（后端数据）
        this.ensureModelDefaults();
        this.bindSortHeaders();
        this.filterModels();
    }

    loadModelsFromStorage() { return []; }
    persistModels() { }
    loadModelRowsMap() { return {}; }
    persistModelRowsMap(map) { }
    applySavedModelFromEditor() { return; }

    // --- Model List Management ---

    getJobNameFromModelName(name) {
        const v = String(name || '').trim();
        if (!v) return '';
        return v.replace(/岗位模型/g, '').replace(/\s+/g, ' ').trim();
    }

    getSourceKey(model) {
        const source = (model?.source || 'standard').toLowerCase();
        if (source === 'custom') return 'custom';
        return 'standard';
    }

    getSourceLabel(model) {
        const key = this.getSourceKey(model);
        if (key === 'custom') return '自定义岗位模型';
        return '从能力图谱导入';
    }

    getSourceBadgeClass(model) {
        const key = this.getSourceKey(model);
        if (key === 'custom') return 'custom';
        return 'standard-edit';
    }

    ensureModelDefaults() {
        const today = (() => {
            const now = new Date();
            return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`;
        })();
        this.models = (this.models || []).map(m => {
            const model = { ...m };
            if (model.enabled == null) model.enabled = Boolean(model.status);
            if (model.status == null) model.status = Boolean(model.enabled);
            if (!model.source) model.source = 'standard';
            if (!model.dataMode) model.dataMode = model.source === 'custom' ? 'editable' : 'editable';
            if (!model.date) model.date = today;
            if (!model.updatedAt) model.updatedAt = model.date || today;
            return model;
        });
    }

    ensureDemoModelsAndRows() {
        return;
    }

    async refreshModelsFromApi() {
        try {
            const list = await apiRequest('/api/job-models');
            const arr = Array.isArray(list) ? list : [];
            this.models = arr.map(m => ({
                ...m,
                id: String(m.id),
                versionId: m.versionId == null ? '' : String(m.versionId)
            }));
        } catch (e) {
            window.UiDialog?.toast?.(`加载岗位模型失败：${e?.message || e}`, { type: 'error' });
            this.models = [];
        }
    }

    renderModelList(data = null) {
        const displayData = data || this.models;
        const tbody = this.views.list.querySelector('tbody');
        tbody.innerHTML = '';

        displayData.forEach(model => {
            const tr = document.createElement('tr');
            const sourceLabel = this.getSourceLabel(model);
            const badgeClass = this.getSourceBadgeClass(model);
            const sourceKey = this.getSourceKey(model);

            tr.innerHTML = `
                <td>
                    <div class="file-info">
                        <div class="model-name-wrap">
                            <span class="file-name">${model.name}</span>
                        </div>
                    </div>
                </td>
                <td><span class="model-source-badge ${badgeClass}">${sourceLabel}</span></td>
                <td>${model.version}</td>
                <td>${model.count}</td>
                <td>
                    <label class="switch">
                        <input type="checkbox" ${model.enabled ? 'checked' : ''} 
                               onchange="window.ModelManager.toggleEnabled('${model.id}')">
                        <span class="slider round"></span>
                    </label>
                </td>
                <td>${model.date}</td>
                <td>${model.updatedAt || model.date || ''}</td>
                <td>${model.creator}</td>
                <td>
                    <button class="btn-icon" title="编辑" onclick="window.ModelManager.editModel('${model.id}')">
                        <i class="ri-edit-line"></i>
                    </button>
                    <button class="btn-icon" title="创建副本" onclick="window.ModelManager.createCopy('${model.id}')">
                        <i class="ri-file-copy-line"></i>
                    </button>
                    <button class="btn-icon" title="删除" onclick="window.ModelManager.openDeleteModal('${model.id}')">
                        <i class="ri-delete-bin-line danger"></i>
                    </button>
                </td>
            `;
            tbody.appendChild(tr);
        });

        // Update pagination count
        const totalInfo = this.views.list.querySelector('.total-info');
        if (totalInfo) {
            totalInfo.textContent = `共 ${displayData.length} 条数据`;
        }
    }

    filterModels() {
        const keyword = document.getElementById('search-input')?.value?.toLowerCase?.() || '';
        const job = document.getElementById('filter-job')?.value || '';
        const sourceKey = document.getElementById('filter-source')?.value || '';
        const enabled = document.getElementById('filter-enabled')?.value || '';
        const creator = document.getElementById('filter-creator')?.value || '';
        const updated = document.getElementById('filter-updated')?.value || '';

        const filtered = this.models.filter(model => {
            if (model.deleted === true) return false;
            // Search
            if (keyword && !model.name.toLowerCase().includes(keyword)) return false;

            // Job
            if (job) {
                const jobName = this.getJobNameFromModelName(model.name);
                if (jobName !== job) return false;
            }

            // Source
            if (sourceKey) {
                if (this.getSourceKey(model) !== sourceKey) return false;
            }

            // Enabled
            if (enabled) {
                const isEnabled = enabled === 'enabled';
                if (Boolean(model.enabled) !== isEnabled) return false;
            }

            // Creator
            if (creator && model.creator !== creator) return false;

            // Updated
            if (updated && String(model.updatedAt || '').trim() !== updated) return false;

            return true;
        });

        const sorted = this.sortModels(filtered);
        this.renderModelList(sorted);
        this.refreshFilterOptions();
        this.updateSortHeaderUI();
    }

    resetFilters() {
        const search = document.getElementById('search-input');
        if (search) search.value = '';
        const job = document.getElementById('filter-job');
        if (job) job.value = '';
        const source = document.getElementById('filter-source');
        if (source) source.value = '';
        const enabled = document.getElementById('filter-enabled');
        if (enabled) enabled.value = '';
        const creator = document.getElementById('filter-creator');
        if (creator) creator.value = '';
        const updated = document.getElementById('filter-updated');
        if (updated) updated.value = '';
        this.filterModels();
    }

    toggleEnabled(id) {
        const model = this.models.find(m => m.id === id);
        if (model) {
            const next = !model.enabled;
            model.enabled = next;
            model.status = model.enabled;
            model.updatedAt = this.getToday();
            apiRequest(`/api/job-models/${encodeURIComponent(String(id))}`, {
                method: 'PUT',
                body: JSON.stringify({ enabled: next })
            })
                .then(() => this.refreshModelsFromApi())
                .then(() => this.filterModels())
                .catch((e) => {
                    window.UiDialog?.toast?.(`更新失败：${e?.message || e}`, { type: 'error' });
                    model.enabled = !next;
                    model.status = model.enabled;
                    this.filterModels();
                });
        }
    }

    toggleStatus(id) {
        this.toggleEnabled(id);
    }

    getToday() {
        const now = new Date();
        return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`;
    }

    openDeleteModal(id) {
        const model = this.models.find(m => m.id === id);
        if (!model || !this.deleteModal) return;
        this.pendingDeleteId = id;
        this.deleteStep = 2;
        if (this.deleteModalTitle) this.deleteModalTitle.textContent = '确认删除';
        if (this.deleteModalConfirm) this.deleteModalConfirm.textContent = '确认删除';
        if (this.deleteModalMsg) {
            this.deleteModalMsg.textContent = `删除后该模型将不在列表中展示，但历史测评结果仍保留。确定删除“${model.name}（${model.version}）”吗？`;
        }
        this.deleteModal.classList.remove('hidden');
    }

    closeDeleteModal() {
        if (!this.deleteModal) return;
        this.deleteModal.classList.add('hidden');
        this.pendingDeleteId = '';
        this.deleteStep = 1;
    }

    confirmDeleteModal() {
        const id = this.pendingDeleteId;
        const model = this.models.find(m => m.id === id);
        if (!model) {
            this.closeDeleteModal();
            return;
        }
        apiRequest(`/api/job-models/${encodeURIComponent(String(id))}`, { method: 'DELETE' })
            .then(() => this.refreshModelsFromApi())
            .then(() => {
                this.closeDeleteModal();
                this.filterModels();
                window.UiDialog?.toast?.('已删除', { type: 'success' });
            })
            .catch((e) => window.UiDialog?.toast?.(`删除失败：${e?.message || e}`, { type: 'error' }));
    }

    bindSortHeaders() {
        const table = this.views?.list?.querySelector?.('table');
        const thead = table?.querySelector?.('thead');
        if (!thead) return;
        thead.addEventListener('click', (e) => {
            const target = e.target;
            if (!(target instanceof Element)) return;
            if (target.classList.contains('resizer') || target.closest('.resizer')) return;
            const th = target.closest('th.th-sortable');
            if (!th) return;
            const key = th.getAttribute('data-sort-key') || '';
            if (!key) return;
            if (this.sortKey === key) {
                this.sortDir = this.sortDir === 'asc' ? 'desc' : 'asc';
            } else {
                this.sortKey = key;
                this.sortDir = 'asc';
            }
            this.filterModels();
        });
        this.updateSortHeaderUI();
    }

    updateSortHeaderUI() {
        const headers = this.views?.list?.querySelectorAll?.('th.th-sortable') || [];
        headers.forEach(th => {
            th.classList.remove('sort-asc', 'sort-desc');
            const key = th.getAttribute('data-sort-key');
            if (key === this.sortKey) {
                th.classList.add(this.sortDir === 'asc' ? 'sort-asc' : 'sort-desc');
            }
        });
    }

    sortModels(list) {
        const dir = this.sortDir === 'asc' ? 1 : -1;
        const key = this.sortKey;
        const collator = new Intl.Collator('zh-CN', { numeric: true, sensitivity: 'base' });
        const getVal = (m) => {
            if (key === 'sourceKey') return this.getSourceKey(m);
            if (key === 'enabled') return m.enabled ? 1 : 0;
            if (key === 'count') return Number(m.count) || 0;
            if (key === 'updatedAt') return String(m.updatedAt || m.date || '');
            if (key === 'date') return String(m.date || '');
            return m[key];
        };
        return list.slice().sort((a, b) => {
            const av = getVal(a);
            const bv = getVal(b);
            if (typeof av === 'number' && typeof bv === 'number') return (av - bv) * dir;
            return collator.compare(String(av ?? ''), String(bv ?? '')) * dir;
        });
    }

    refreshFilterOptions() {
        const jobSelect = document.getElementById('filter-job');
        const creatorSelect = document.getElementById('filter-creator');
        if (jobSelect) {
            const current = jobSelect.value;
            const base = Array.from(new Set(this.models.filter(m => m.deleted !== true).map(m => this.getJobNameFromModelName(m.name)).filter(Boolean))).sort();
            jobSelect.innerHTML = '<option value="">所有岗位</option>' + base.map(v => `<option value="${v}">${v}</option>`).join('');
            jobSelect.value = current;
        }
        if (creatorSelect) {
            const current = creatorSelect.value;
            const base = Array.from(new Set(this.models.filter(m => m.deleted !== true).map(m => String(m.creator || '').trim()).filter(Boolean))).sort();
            creatorSelect.innerHTML = '<option value="">所有创建者</option>' + base.map(v => `<option value="${v}">${v}</option>`).join('');
            creatorSelect.value = current;
        }
    }

    createCopy(id) {
        this.openCopyModal(id);
    }

    openCopyModal(id) {
        const model = this.models.find(m => m.id === id);
        if (!model || !this.copyModal || !this.copyNameInput || !this.copyVersionInput) return;
        this.pendingCopyFromId = id;
        const baseName = String(model.name || '').trim() || '岗位模型';
        this.copyNameInput.value = baseName;
        this.copyVersionInput.value = this.getSuggestedNextVersionForName(baseName, model.version || '版本一+20240812');
        this.copyModal.classList.remove('hidden');
    }

    closeCopyModal() {
        this.copyModal?.classList.add('hidden');
        this.pendingCopyFromId = '';
    }

    ensureModelNameSuffix(name) {
        const v = String(name || '').trim();
        if (!v) return '';
        return v.includes('岗位模型') ? v : `${v}岗位模型`;
    }

    normalizeVersionInput(v) {
        const s = String(v || '').trim();
        if (!s) return '';
        if (/^版本[一二三四五六七八九十百千万零]+\+\d{8}$/.test(s)) return s;
        if (s.startsWith('v') || s.startsWith('V')) return `v${s.slice(1).trim()}`;
        if (/^\d+(\.\d+)?$/.test(s)) return `v${s}`;
        return s;
    }

    getTodayCompact() {
        const d = new Date();
        const yyyy = d.getFullYear();
        const mm = String(d.getMonth() + 1).padStart(2, '0');
        const dd = String(d.getDate()).padStart(2, '0');
        return `${yyyy}${mm}${dd}`;
    }

    cnToInt(cn) {
        const s = String(cn || '').trim();
        const map = { 零: 0, 一: 1, 二: 2, 三: 3, 四: 4, 五: 5, 六: 6, 七: 7, 八: 8, 九: 9 };
        if (!s) return 0;
        if (s === '十') return 10;
        if (s.includes('十')) {
            const [a, b] = s.split('十');
            const ten = a ? (map[a] || 0) : 1;
            const one = b ? (map[b] || 0) : 0;
            return ten * 10 + one;
        }
        return map[s] || 0;
    }

    intToCn(n) {
        const num = Math.max(0, Math.floor(Number(n) || 0));
        const map = ['零', '一', '二', '三', '四', '五', '六', '七', '八', '九'];
        if (num <= 9) return map[num] || '零';
        if (num === 10) return '十';
        if (num < 20) return `十${map[num % 10]}`;
        const ten = Math.floor(num / 10);
        const one = num % 10;
        return `${map[ten]}十${one ? map[one] : ''}`;
    }

    parseHumanVersion(raw) {
        const v = String(raw || '').trim();
        const m = v.match(/^版本([一二三四五六七八九十]+)\+(\d{8})$/);
        if (!m) return null;
        const idx = this.cnToInt(m[1]);
        if (!idx) return null;
        return { idx, date: m[2] };
    }

    buildHumanVersion(idx, date) {
        return `版本${this.intToCn(idx)}+${String(date || '').trim()}`;
    }

    getNextHumanVersion(baseVersion) {
        const parsed = this.parseHumanVersion(baseVersion);
        const nextIdx = parsed ? (parsed.idx + 1) : 1;
        const date = this.getTodayCompact();
        return this.buildHumanVersion(nextIdx, date);
    }

    getSuggestedNextVersionForName(modelName, fallbackVersion) {
        const base = this.ensureModelNameSuffix(modelName);
        let maxHumanIdx = -Infinity;
        this.models.forEach(m => {
            if (!m || m.deleted === true) return;
            if (String(m.name || '') !== base) return;
            const parsed = this.parseHumanVersion(m.version);
            if (parsed && Number.isFinite(parsed.idx) && parsed.idx > maxHumanIdx) maxHumanIdx = parsed.idx;
        });
        const parsedFallback = this.parseHumanVersion(fallbackVersion);
        if (Number.isFinite(maxHumanIdx) && maxHumanIdx > 0) return this.buildHumanVersion(maxHumanIdx + 1, this.getTodayCompact());
        if (parsedFallback) return this.getNextHumanVersion(fallbackVersion);
        return '版本一+20240812';
    }

    getCopyRows(fromId) {
        return [];
    }

    confirmCopyModal() {
        const fromId = this.pendingCopyFromId;
        const from = this.models.find(m => m.id === fromId);
        if (!from || !this.copyNameInput || !this.copyVersionInput) return;
        const name = this.ensureModelNameSuffix(this.copyNameInput.value);
        const version = this.normalizeVersionInput(this.copyVersionInput.value);
        if (!name) {
            window.UiDialog?.toast?.('请填写岗位模型名称', { type: 'warning' });
            return;
        }
        if (!version) {
            window.UiDialog?.toast?.('请填写版本号', { type: 'warning' });
            return;
        }
        apiRequest(`/api/job-models/${encodeURIComponent(String(fromId))}/copy`, {
            method: 'POST',
            body: JSON.stringify({ name, versionNo: version })
        })
            .then(() => this.refreshModelsFromApi())
            .then(() => {
                this.filterModels();
                window.UiDialog?.toast?.('复制成功', { type: 'success' });
                this.closeCopyModal();
            })
            .catch((e) => window.UiDialog?.toast?.(`复制失败：${e?.message || e}`, { type: 'error' }));
    }

    // --- Job Model Selection Flow ---

    getStandardJobOptions() {
        const base = Array.isArray(window.StandardJobOptions) ? window.StandardJobOptions : [];
        return base
            .map(j => ({ id: String(j?.id || '').trim(), name: String(j?.name || '').trim() }))
            .filter(j => j.id && j.name);
    }

    renderJobTargetSelectOptions() {
        if (!this.jobTargetSelect) return;
        const options = this.getStandardJobOptions();
        const current = String(this.jobTargetSelect.value || '');
        this.jobTargetSelect.innerHTML = '<option value="">请选择目标岗位</option>' + options.map(j => `<option value="${j.id}">${j.name}</option>`).join('');
        if (current) this.jobTargetSelect.value = current;
    }

    openJobSelectionModal() {
        this.jobSelectionModal.classList.remove('hidden');
        const input = this.jobCreateMethodWrap?.querySelector?.('input[name="job-create-method"][value="standard"]');
        if (input) input.checked = true;
        this.renderJobTargetSelectOptions();
        if (this.jobTargetSelect) this.jobTargetSelect.value = '';
        if (this.jobTargetWrap) this.jobTargetWrap.style.display = '';
        if (!this.jobCreateMethodBound && this.jobCreateMethodWrap) {
            this.jobCreateMethodBound = true;
            this.jobCreateMethodWrap.addEventListener('change', () => {
                const selected = this.jobSelectionModal?.querySelector?.('input[name="job-create-method"]:checked')?.value || 'standard';
                if (this.jobTargetWrap) this.jobTargetWrap.style.display = selected === 'standard' ? '' : 'none';
            });
        }
    }

    closeJobSelectionModal() {
        this.jobSelectionModal.classList.add('hidden');
    }

    confirmJobSelection() {
        const selected = this.jobSelectionModal?.querySelector?.('input[name="job-create-method"]:checked')?.value || 'standard';
        if (selected === 'standard') {
            const jobId = this.jobTargetSelect?.value || '';
            if (!jobId) {
                window.UiDialog?.toast?.('请选择目标岗位', { type: 'warning' });
                return;
            }
        }
        this.closeJobSelectionModal();
        if (selected === 'custom') {
            this.createNewCustomModel();
            return;
        }
        this.createNewStandardModel(this.jobTargetSelect?.value || '');
    }

    createNewStandardModel(jobId) {
        const job = this.getStandardJobOptions().find(j => String(j.id) === String(jobId)) || null;
        const jobName = String(job?.name || '').trim() || '目标岗位';
        apiRequest('/api/job-models', {
            method: 'POST',
            body: JSON.stringify({
                name: `${jobName}岗位模型`,
                jobId: String(jobId || ''),
                jobName,
                modelType: 'standard',
                versionNo: 'v1.0',
                enabled: true
            })
        })
            .then((detail) => {
                if (!detail?.modelId || !detail?.versionId) throw new Error('创建失败');
                return this.refreshModelsFromApi().then(() => detail);
            })
            .then((detail) => {
                this.filterModels();
                const params = new URLSearchParams({
                    mode: 'edit',
                    modelId: String(detail.modelId),
                    source: 'standard',
                    dataMode: 'editable',
                    versionId: String(detail.versionId)
                });
                window.location.href = `skill-model-editor.html?${params.toString()}`;
            })
            .catch((e) => window.UiDialog?.toast?.(`新建失败：${e?.message || e}`, { type: 'error' }));
    }

    createNewCustomModel() {
        apiRequest('/api/job-models', {
            method: 'POST',
            body: JSON.stringify({
                name: '自定义岗位模型',
                jobName: '',
                modelType: 'custom',
                versionNo: 'v1.0',
                enabled: true
            })
        })
            .then((detail) => {
                if (!detail?.modelId || !detail?.versionId) throw new Error('创建失败');
                return this.refreshModelsFromApi().then(() => detail);
            })
            .then((detail) => {
                this.filterModels();
                const params = new URLSearchParams({
                    mode: 'edit',
                    modelId: String(detail.modelId),
                    source: 'custom',
                    dataMode: 'editable',
                    versionId: String(detail.versionId)
                });
                window.location.href = `skill-model-editor.html?${params.toString()}`;
            })
            .catch((e) => window.UiDialog?.toast?.(`新建失败：${e?.message || e}`, { type: 'error' }));
    }

    editModel(id) {
        const model = this.models.find(m => m.id === id);
        if (!model) return;

        const params = new URLSearchParams({
            mode: 'edit',
            modelId: id,
            source: model.source || 'standard',
            dataMode: model.dataMode || 'editable',
            versionId: String(model.versionId || '')
        });
        window.location.href = `skill-model-editor.html?${params.toString()}`;
    }

    // --- End Job Model Selection Flow ---

    initEditorData() {
        this.data = [];
    }

    normalizeAIWeights() {
        const totalRawScore = this.data.reduce((sum, item) => sum + item.rawScore, 0);
        this.data.forEach(item => {
            // W_i = (S_i / ΣS) * 100
            item.aiWeight = parseFloat(((item.rawScore / totalRawScore) * 100).toFixed(1));
        });

        // Ensure total AI weight is exactly 100% by adjusting the last item
        const currentSum = this.data.reduce((sum, item) => sum + item.aiWeight, 0);
        const diff = 100 - currentSum;
        if (diff !== 0 && this.data.length > 0) {
            // Add difference to the last item
            this.data[this.data.length - 1].aiWeight += diff;
            // Re-fix to 1 decimal place to avoid float precision issues like 13.600000001
            this.data[this.data.length - 1].aiWeight = parseFloat(this.data[this.data.length - 1].aiWeight.toFixed(1));
        }
    }

    openEditor(modelId) {
        // Switch View
        if (this.views.list) this.views.list.classList.add('hidden');
        if (this.views.editor) this.views.editor.classList.remove('hidden');
        if (this.views.personality) this.views.personality.classList.add('hidden');
    }

    closeEditor() {
        if (this.views.list) this.views.list.classList.remove('hidden');
        if (this.views.editor) this.views.editor.classList.add('hidden');
        if (this.views.personality) this.views.personality.classList.add('hidden');
    }

    openPersonalityView() {
        if (this.views.list) this.views.list.classList.add('hidden');
        if (this.views.editor) this.views.editor.classList.add('hidden');
        if (this.views.personality) this.views.personality.classList.remove('hidden');
    }

    renderTable() {
        this.tableBody.innerHTML = '';
        this.data.forEach((item, index) => {
            const tr = document.createElement('tr');
            
            // Generate Tags classes
            const pClass = this.getPClass(item.p_label);
            const rClass = this.getRClass(item.r_label);

            tr.innerHTML = `
                <td><span class="status-tag">${item.category}</span></td>
                <td>
                    ${item.name}
                    ${item.is_security ? '<i class="ri-shield-check-line" style="color:var(--color-success);margin-left:4px" title="安全/规范类"></i>' : ''}
                </td>
                <td>
                    ${item.p_value}
                    <span class="level-tag ${pClass}">${item.p_label}</span>
                </td>
                <td>
                    ${item.r_value}
                    <span class="level-tag ${rClass}">${item.r_label}</span>
                </td>
                <td><span class="ai-weight">${item.aiWeight}%</span></td>
                <td>
                    <div class="weight-input-group">
                        <input type="range" min="0" max="100" step="0.1" 
                               value="${item.manualWeight}" 
                               oninput="window.ModelManager.updateWeight(${index}, this.value)">
                        <input type="number" min="0" max="100" step="0.1" 
                               value="${item.manualWeight}"
                               onchange="window.ModelManager.updateWeight(${index}, this.value)">
                    </div>
                </td>
                <td class="row-status" id="status-${index}">
                    <i class="ri-checkbox-circle-fill"></i>
                </td>
            `;
            this.tableBody.appendChild(tr);
            
            // Run initial validation
            this.validateRow(index);
        });
    }

    updateWeight(index, value) {
        const val = parseFloat(value);
        if (isNaN(val)) return;
        
        this.data[index].manualWeight = val;
        
        // Sync inputs if needed (range and number)
        const inputs = this.tableBody.rows[index].querySelectorAll('input');
        inputs[0].value = val;
        inputs[1].value = val;

        this.validateRow(index);
        this.updateStats();
    }

    // Logic for R1, R2, R3
    validateRow(index) {
        const item = this.data[index];
        const statusCell = document.getElementById(`status-${index}`);
        let status = 'normal';
        let msg = '';
        let icon = '<i class="ri-checkbox-circle-fill"></i>';

        // R1: Security/Norm Risk
        if (item.is_security && item.p_value >= 0.55) {
            if (item.manualWeight < 5 || item.manualWeight < (item.aiWeight * 0.5)) {
                status = 'error';
                msg = '⚠️ 关键风险：安全类必备能力权重过低，建议保留AI建议值或至少5%';
                icon = '<i class="ri-close-circle-fill" title="' + msg + '"></i>';
            }
        }

        // R2: Structure Risk (Rare + Expert)
        if (status === 'normal' && item.p_value <= 0.4033 && item.r_value >= 0.7) {
            if (item.manualWeight > 15) {
                status = 'warning';
                msg = '💡 结构建议：罕见+专家型技能权重过高，建议作为附加题或控制在10%以内';
                icon = '<i class="ri-error-warning-fill" title="' + msg + '"></i>';
            }
        }

        item.status = status;
        item.msg = msg;
        statusCell.innerHTML = icon;
        
        this.updateGlobalWarning();
    }

    updateStats() {
        // Calculate Total
        const total = this.data.reduce((sum, item) => sum + item.manualWeight, 0);
        this.totalWeight = parseFloat(total.toFixed(1));
        
        this.totalWeightEl.textContent = this.totalWeight + '%';
        
        if (this.totalWeight !== 100) {
            this.weightMsgEl.textContent = '总分非100%，请调整或一键归一化';
            this.weightMsgEl.className = 'stat-msg error';
            document.getElementById('btn-normalize').disabled = false;
        } else {
            this.weightMsgEl.textContent = '总分正常';
            this.weightMsgEl.className = 'stat-msg success';
            document.getElementById('btn-normalize').disabled = true;
        }

        // R3: Dimension Balance Check
        const categories = {};
        this.data.forEach(item => {
            if (!categories[item.category]) categories[item.category] = 0;
            categories[item.category] += item.manualWeight;
        });

        let balanceMsg = '';
        for (const [cat, weight] of Object.entries(categories)) {
            if (weight < 10) {
                balanceMsg = `📊 维度失衡：${cat} 类总占比仅 ${weight.toFixed(1)}%，建议不低于 10%`;
                break;
            } else if (weight > 80) {
                balanceMsg = `📊 维度失衡：${cat} 类总占比高达 ${weight.toFixed(1)}%，建议不超过 80%`;
                break;
            }
        }

        if (balanceMsg) {
             this.globalWarningEl.classList.remove('hidden');
             this.globalWarningEl.querySelector('.msg').textContent = balanceMsg;
        } else if (this.data.every(i => i.status === 'normal')) {
             this.globalWarningEl.classList.add('hidden');
        }
    }

    updateGlobalWarning() {
        const errorItem = this.data.find(i => i.status !== 'normal');
        if (errorItem) {
            this.globalWarningEl.classList.remove('hidden');
            this.globalWarningEl.className = `alert-bar ${errorItem.status}`;
            this.globalWarningEl.querySelector('.msg').textContent = errorItem.msg;
        }
    }

    normalizeWeights() {
        if (this.totalWeight === 0) return;
        const factor = 100 / this.totalWeight;
        
        this.data.forEach(item => {
            item.manualWeight = parseFloat((item.manualWeight * factor).toFixed(1));
        });
        
        // Fix rounding error
        const currentSum = this.data.reduce((sum, item) => sum + item.manualWeight, 0);
        const diff = 100 - currentSum;
        if (diff !== 0) {
            this.data[this.data.length - 1].manualWeight += diff;
            this.data[this.data.length - 1].manualWeight = parseFloat(this.data[this.data.length - 1].manualWeight.toFixed(1));
        }

        this.renderTable();
        this.updateStats();
    }

    async saveModel() {
        if (this.totalWeight !== 100) {
            window.UiDialog?.toast?.('🚫 保存失败：当前总分不等于100%，请修正后再提交。', { type: 'error' });
            return;
        }
        
        const errors = this.data.filter(i => i.status === 'error');
        if (errors.length > 0) {
            const ok = await (window.UiDialog?.confirm?.('⚠️ 存在关键风险警告（如安全类权重过低），确定要强制保存吗？') ?? Promise.resolve(confirm('⚠️ 存在关键风险警告（如安全类权重过低），确定要强制保存吗？')));
            if (!ok) {
                return;
            }
        }

        // Logic for New Model or Editing Model
        if (this.isCreatingNew) {
            // New Model: v1.0
            const newModel = {
                id: 'model-' + Date.now(),
                name: `${this.currentJobName}岗位模型`,
                version: 'v1.0',
                count: this.data.length,
                refCount: 0,
                status: true,
                date: new Date().toISOString().split('T')[0],
                creator: 'Admin',
                profession: this.currentProfession || 'auto'
            };
            this.models.unshift(newModel);
            this.filterModels();
        } else if (this.currentEditingId) {
            // Edit Existing Model: Increment Version based on MAX version of same name
            
            const currentName = this.currentJobName + '岗位模型';
            // Find all models with this name
            const sameModels = this.models.filter(m => m.name === currentName);
            
            let maxVer = 0;
            sameModels.forEach(m => {
                const v = parseFloat(m.version.replace('v', ''));
                if (!isNaN(v) && v > maxVer) maxVer = v;
            });
            
            // If fallback needed
            if (maxVer === 0 && this.currentVersion) {
                const v = parseFloat(this.currentVersion.replace('v', ''));
                if (!isNaN(v)) maxVer = v;
            }

            const newVersion = `v${(maxVer + 1).toFixed(1)}`;

            const newModel = {
                id: 'model-' + Date.now(),
                name: currentName, 
                version: newVersion,
                count: this.data.length,
                refCount: 0, // New version has 0 references initially
                status: true,
                date: new Date().toISOString().split('T')[0],
                creator: 'Admin',
                profession: this.currentProfession || 'auto'
            };
            this.models.unshift(newModel);
            this.filterModels();
        }

        window.UiDialog?.toast?.('✅ 配置保存成功！', { type: 'success' });
        this.closeEditor();
    }

    // Helpers for CSS classes
    getPClass(label) {
        if (['核心', '必备'].includes(label)) return 'p-core';
        if (['常见'].includes(label)) return 'p-common';
        return '';
    }

    getRClass(label) {
        if (['专家'].includes(label)) return 'r-expert';
        if (['精通'].includes(label)) return 'r-master';
        return 'r-familiar';
    }
}

// Export instance
window.ModelManager = new ModelManager();
window.ModelManager.init();
