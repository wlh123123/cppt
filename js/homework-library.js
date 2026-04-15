class HomeworkLibraryManager {
    constructor() {
        this.inited = false;
        this.view = document.getElementById('view-homework-library');
        this.treeContainer = document.getElementById('homework-group-tree');
        this.listBody = document.getElementById('homework-list-body');
        this.searchInput = document.getElementById('hw-search-input');
        this.statusFilterEl = document.getElementById('hw-status-filter');
        this.selectAllCheckbox = document.getElementById('hw-select-all');
        this.createBtn = document.getElementById('hw-open-editor-icon');

        this.groupAddBtn = document.getElementById('hw-group-add');
        this.groupSearchToggleBtn = document.getElementById('hw-group-search-toggle');
        this.groupSearchWrap = document.getElementById('hw-group-search-wrap');
        this.groupSearchInput = document.getElementById('hw-group-search-input');

        this.editModal = document.getElementById('hw-edit-modal');
        this.editTitleEl = document.getElementById('hw-edit-title');
        this.editNameInput = document.getElementById('hw-edit-name');
        this.editQuestionCountInput = document.getElementById('hw-edit-question-count');
        this.editTotalScoreInput = document.getElementById('hw-edit-total-score');
        this.editConfirmBtn = document.getElementById('hw-edit-confirm');

        this.moveModal = document.getElementById('hw-move-modal');
        this.moveTree = document.getElementById('hw-move-tree');
        this.moveHint = document.getElementById('hw-move-hint');
        this.movePath = document.getElementById('hw-move-path');
        this.moveSearchInput = document.getElementById('hw-move-search');
        this.moveResults = document.getElementById('hw-move-results');
        this.moveConfirmBtn = document.getElementById('hw-move-confirm');
        // 目标文件夹选择（用于移动/复制时落到具体文件夹，满足需求文档 3.4 目录规则）
        this.moveFolderPath = document.getElementById('hw-move-folder-path');
        this.moveFolderTree = document.getElementById('hw-move-folder-tree');

        this.STORAGE_GROUPS = 'homeworkLibraryGroups:v1';
        this.STORAGE_ITEMS = 'homeworkLibraryItems:v1';
        this.STORAGE_STATE = 'homeworkLibraryState:v1';
        this.STORAGE_FOLDERS = 'homeworkLibraryFolders:v1';
        this.STORAGE_FOLDER_STATE = 'homeworkLibraryFolderState:v1';
        this.STORAGE_ALL_SAMPLES = 'homeworkLibraryAllSamples:v1';

        this.UNGROUPED_GROUP_ID = 0;
        this.ALL_GROUP_NAME = '全部';
        this.ALL_GROUP_ID = 999999;

        this.groups = [];
        this.items = [];
        this.folders = [];
        this.expandedNodes = new Set();
        this.currentGroup = this.ALL_GROUP_ID;
        this.currentFolderId = null;
        this.keyword = '';
        this.publishFilter = 'all';
        this.sortKey = 'updatedAt';
        this.sortDir = 'desc';
        this.selectedIds = new Set();
        this.openMenuId = '';

        this.pendingEditMode = 'create';
        this.pendingEditId = '';
        this.pendingMoveId = '';
        this.pendingMoveTargetGroupId = 0;
        this.pendingMoveTargetFolderId = null;
        this.pendingMoveQuery = '';
        this.pendingMoveAction = 'move';
        this.pendingFolderMoveId = '';
        this.pendingFolderMoveTargetId = null;
        this.groupMenuEl = null;
        this._searchTimer = 0;

        this.explorerBar = null;
        this.folderMoveModal = null;

        // 后端对接：
        // - /api/homeworks：作业库列表/详情/保存/发布/删除
        // - /api/library：分组树/文件夹（type=homework）
        // 后端不可用时仍保持 sessionStorage 原型可用，便于离线演示与渐进迁移。
        // 支持配置 API_BASE：
        // 1) URL 参数 apiBase（优先），例如：homework-library.html?apiBase=http://localhost:8081
        // 2) localStorage: cpptApiBase
        // 3) 默认 http://localhost:8080（file:// 打开页面时）
        const resolveApiBase = () => {
            try {
                const sp = new URLSearchParams(window.location.search || '');
                const byQuery = String(sp.get('apiBase') || '').trim();
                if (byQuery) {
                    try { localStorage.setItem('cpptApiBase', byQuery); } catch { }
                    return byQuery;
                }
            } catch {
            }
            try {
                const byStore = String(localStorage.getItem('cpptApiBase') || '').trim();
                if (byStore) return byStore;
            } catch {
            }
            return 'http://localhost:8080';
        };
        this.API_BASE = (location.protocol === 'file:' || location.origin === 'null') ? resolveApiBase() : '';
        this.API_CREDENTIALS = this.API_BASE ? 'omit' : 'include';
        this.backendReady = false;
        this.libraryBackendReady = false;

        // 表头漏斗筛选：列内多选 OR，跨列 AND（符合需求文档 3.5）
        // - status: 发布状态（published/unpublished）
        this.COLUMN_FILTER_STORE = 'hwColumnFilters:v1';
        const cf = this.loadJson(this.COLUMN_FILTER_STORE, { status: [] }) || { status: [] };
        this.columnFilterSets = {
            status: new Set(Array.isArray(cf?.status) ? cf.status.map(String) : [])
        };
        this._thFilterPopover = null;
    }

    // 统一的后端请求封装：解析 ApiResponse(code/message/data)
    async apiRequest(url, options) {
        const tokenName = String(sessionStorage.getItem('tokenName') || 'satoken').trim() || 'satoken';
        const tokenValue = String(sessionStorage.getItem('tokenValue') || '').trim();
        const headers = { 'Content-Type': 'application/json' };
        if (tokenValue) headers[tokenName] = tokenValue;
        const res = await fetch(`${this.API_BASE}${url}`, {
            method: 'GET',
            credentials: this.API_CREDENTIALS,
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
    }

    async loadHomeworksFromBackend() {
        const list = await this.apiRequest('/api/homeworks');
        if (Array.isArray(list)) {
            this.items = list.map(x => ({ ...x }));
            this.backendReady = true;
            // 兼容旧编辑页（依赖 sessionStorage）：后端加载成功后同步一份到本地缓存。
            this.saveJson(this.STORAGE_ITEMS, this.items);
        }
    }

    async refreshLibraryFromBackend() {
        const [groups, folders] = await Promise.all([
            this.apiRequest('/api/library/groups?type=homework'),
            this.apiRequest('/api/library/folders?type=homework')
        ]);
        if (Array.isArray(groups) && groups.length) {
            this.groups = groups;
            this.libraryBackendReady = true;
            this.saveJson(this.STORAGE_GROUPS, this.groups);
        }
        if (Array.isArray(folders)) {
            this.folders = folders;
            this.libraryBackendReady = true;
            this.saveJson(this.STORAGE_FOLDERS, this.folders);
        }
    }

    async upsertGroupToBackend(payload) {
        await this.apiRequest('/api/library/groups/upsert?type=homework', {
            method: 'POST',
            body: JSON.stringify(payload || {})
        });
        this.libraryBackendReady = true;
    }

    async deleteGroupFromBackend(id) {
        await this.apiRequest(`/api/library/groups/${encodeURIComponent(String(id))}?type=homework`, { method: 'DELETE' });
        this.libraryBackendReady = true;
    }

    async upsertFolderToBackend(payload) {
        await this.apiRequest('/api/library/folders/upsert?type=homework', {
            method: 'POST',
            body: JSON.stringify(payload || {})
        });
        this.libraryBackendReady = true;
    }

    async deleteFolderFromBackend(id) {
        await this.apiRequest(`/api/library/folders/${encodeURIComponent(String(id))}?type=homework`, { method: 'DELETE' });
        this.libraryBackendReady = true;
    }

    escapeHtml(s) {
        return String(s ?? '')
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#39;');
    }

    escapeJsSingleQuote(s) {
        return String(s ?? '')
            .replace(/\\/g, '\\\\')
            .replace(/'/g, "\\'")
            .replace(/\r?\n/g, ' ');
    }

    toast(message, type = 'info') {
        window.UiDialog?.toast?.(String(message ?? ''), { type });
    }

    ensureRefDetailModal() {
        let overlay = document.getElementById('cppt-ref-detail-modal');
        if (overlay) return overlay;
        overlay = document.createElement('div');
        overlay.className = 'modal-overlay hidden';
        overlay.id = 'cppt-ref-detail-modal';
        overlay.innerHTML = `
            <div class="modal-container large-modal">
                <div class="modal-header">
                    <h3 id="cppt-ref-detail-title">引用详情</h3>
                    <button class="btn-icon" type="button" data-close-ref-detail><i class="ri-close-line"></i></button>
                </div>
                <div class="modal-body" style="max-height:72vh;overflow:auto;">
                    <div id="cppt-ref-detail-body"></div>
                </div>
            </div>
        `;
        document.body.appendChild(overlay);
        overlay.addEventListener('click', (e) => {
            const close = e.target?.closest?.('[data-close-ref-detail]');
            if (close || e.target === overlay) overlay.classList.add('hidden');
        });
        return overlay;
    }

    openRefDetailModal(payload) {
        const overlay = this.ensureRefDetailModal();
        const titleEl = overlay.querySelector('#cppt-ref-detail-title');
        const bodyEl = overlay.querySelector('#cppt-ref-detail-body');
        if (titleEl) titleEl.textContent = String(payload?.title || '引用详情');
        if (!bodyEl) return;
        const cols = Array.isArray(payload?.columns) ? payload.columns : [];
        const rows = Array.isArray(payload?.rows) ? payload.rows : [];
        if (!cols.length) {
            bodyEl.innerHTML = `<div style="padding:18px;color:rgba(17,17,17,.55);">暂无引用</div>`;
            overlay.classList.remove('hidden');
            return;
        }
        const escapeHtml = (s) => String(s ?? '')
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#39;');
        const thead = `<tr>${cols.map(c => `<th>${escapeHtml(c.label || '')}</th>`).join('')}</tr>`;
        const tbody = rows.length
            ? rows.map(r => `<tr>${cols.map(c => `<td>${escapeHtml(r?.[String(c.key || '')] ?? '-')}</td>`).join('')}</tr>`).join('')
            : `<tr><td colspan="${cols.length}" style="padding:18px;color:rgba(17,17,17,.55);">暂无引用</td></tr>`;
        bodyEl.innerHTML = `
            <div class="table-container" style="box-shadow:none;padding:0;">
                <table class="data-table">
                    <thead>${thead}</thead>
                    <tbody>${tbody}</tbody>
                </table>
            </div>
        `;
        overlay.classList.remove('hidden');
    }

    openHomeworkRefDetail(homeworkId) {
        const id = String(homeworkId || '').trim();
        if (!id) return;
        const it = (this.items || []).find(x => String(x?.id || '') === id) || null;
        const refCount = Number(it?.refCount) || 0;
        const rows = [];
        for (let i = 0; i < refCount; i += 1) {
            rows.push({
                name: String(it?.name || ''),
                questionCount: Number(it?.questionCount) || 0,
                updatedAt: String(this.normalizeYmdText(it?.updatedAt) || ''),
                creator: String(it?.creator || '')
            });
        }
        this.openRefDetailModal({
            title: '引用详情',
            columns: [
                { key: 'name', label: '作业名称' },
                { key: 'questionCount', label: '题目数量' },
                { key: 'updatedAt', label: '最近修改' },
                { key: 'creator', label: '创建者' }
            ],
            rows
        });
    }

    getToday() {
        const now = new Date();
        return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`;
    }

    normalizeYmdText(s) {
        const v = String(s || '').trim();
        if (!v) return '';
        if (/^\d{4}\/\d{2}\/\d{2}$/.test(v)) return v.replaceAll('/', '-');
        return v;
    }

    loadJson(key, fallback) {
        try {
            const raw = sessionStorage.getItem(key);
            if (!raw) return fallback;
            return JSON.parse(raw);
        } catch {
            return fallback;
        }
    }

    saveJson(key, value) {
        try {
            sessionStorage.setItem(key, JSON.stringify(value));
        } catch {
        }
    }

    async uiPrompt(message, defaultValue = '') {
        if (window.UiDialog?.prompt) return await window.UiDialog.prompt(String(message ?? ''), { defaultValue: String(defaultValue ?? '') });
        return prompt(String(message ?? ''), String(defaultValue ?? ''));
    }

    async uiConfirm(message) {
        if (window.UiDialog?.confirm) return await window.UiDialog.confirm(String(message ?? ''));
        return confirm(String(message ?? ''));
    }

    getFolderById(id) {
        const fid = id == null ? '' : String(id);
        return (this.folders || []).find(f => String(f?.id || '') === fid) || null;
    }

    getFolders(groupId, parentId) {
        const gid = Number(groupId);
        const pid = parentId == null ? '' : String(parentId);
        return (this.folders || [])
            .filter(f => Number(f?.groupId) === gid && String(f?.parentId || '') === pid)
            .sort((a, b) => String(a?.name || '').localeCompare(String(b?.name || ''), 'zh-CN'));
    }

    getFolderPath(folderId) {
        const out = [];
        let cur = folderId == null ? '' : String(folderId);
        const guard = new Set();
        while (cur) {
            if (guard.has(cur)) break;
            guard.add(cur);
            const f = this.getFolderById(cur);
            if (!f) break;
            out.unshift(f);
            cur = f.parentId == null ? '' : String(f.parentId);
        }
        return out;
    }

    folderHasChildren(folderId) {
        const fid = String(folderId || '');
        return (this.folders || []).some(f => String(f?.parentId || '') === fid);
    }

    folderHasItems(folderId) {
        const fid = String(folderId || '');
        const gid = Number(this.currentGroup);
        return (this.items || []).some(it => Number(it?.groupId) === gid && String(it?.folderId || '') === fid);
    }

    async createFolder() {
        const gid = Number(this.currentGroup);
        if (!Number.isFinite(gid) || gid < 0) return;
        if (this.libraryBackendReady && (gid === this.ALL_GROUP_ID || gid === this.UNGROUPED_GROUP_ID)) {
            this.toast('“全部/未分组”下不支持创建文件夹，请先选择具体分组', 'warning');
            return;
        }
        const name = await this.uiPrompt('新建文件夹', '');
        const v = String(name || '').trim();
        if (!v) return;
        const siblings = this.getFolders(gid, this.currentFolderId);
        if (siblings.some(x => String(x?.name || '') === v)) {
            this.toast('同级目录下已存在同名文件夹', 'warning');
            return;
        }
        if (this.libraryBackendReady) {
            await this.upsertFolderToBackend({ id: '', name: v, groupId: gid, parentId: this.currentFolderId });
            await this.refreshLibraryFromBackend();
            this.persistAll();
            this.renderList();
            return;
        }
        const id = `hwfd-${Date.now()}-${Math.floor(Math.random() * 9000 + 1000)}`;
        this.folders.push({ id, name: v, parentId: this.currentFolderId, groupId: gid, createdAt: Date.now(), updatedAt: Date.now() });
        this.persistAll();
        this.renderList();
    }

    async renameFolder(folderId) {
        const f = this.getFolderById(folderId);
        if (!f) return;
        const name = await this.uiPrompt('重命名文件夹', String(f.name || ''));
        const v = String(name || '').trim();
        if (!v) return;
        const siblings = this.getFolders(Number(f.groupId), f.parentId);
        if (siblings.some(x => String(x?.id || '') !== String(f.id || '') && String(x?.name || '') === v)) {
            this.toast('同级目录下已存在同名文件夹', 'warning');
            return;
        }
        if (this.libraryBackendReady) {
            await this.upsertFolderToBackend({ id: String(f.id || ''), name: v, groupId: Number(f.groupId), parentId: f.parentId == null ? null : String(f.parentId) });
            await this.refreshLibraryFromBackend();
            this.persistAll();
            this.renderList();
            return;
        }
        f.name = v;
        f.updatedAt = Date.now();
        this.persistAll();
        this.renderList();
    }

    async deleteFolder(folderId) {
        const f = this.getFolderById(folderId);
        if (!f) return;
        const ok = await this.uiConfirm(`确认删除文件夹「${String(f.name || '')}」？`);
        if (!ok) return;
        if (this.libraryBackendReady) {
            await this.deleteFolderFromBackend(String(f.id || ''));
            if (this.currentFolderId && String(this.currentFolderId) === String(f.id || '')) this.currentFolderId = null;
            await Promise.allSettled([this.refreshLibraryFromBackend(), this.loadHomeworksFromBackend()]);
            this.persistAll();
            this.renderList();
            return;
        }
        const rootId = String(f.id || '');
        const gid = Number(f.groupId);
        const toDelete = new Set();
        const queue = [rootId];
        while (queue.length) {
            const cur = String(queue.shift() || '');
            if (!cur || toDelete.has(cur)) continue;
            toDelete.add(cur);
            (this.folders || []).forEach(x => {
                if (Number(x?.groupId) !== gid) return;
                if (String(x?.parentId || '') !== cur) return;
                queue.push(String(x?.id || ''));
            });
        }

        (this.items || []).forEach(it => {
            const fid = String(it?.folderId || '');
            if (!fid) return;
            if (!toDelete.has(fid)) return;
            it.groupId = this.UNGROUPED_GROUP_ID;
            it.folderId = null;
        });

        this.folders = (this.folders || []).filter(x => !(Number(x?.groupId) === gid && toDelete.has(String(x?.id || ''))));
        if (this.currentFolderId && toDelete.has(String(this.currentFolderId || ''))) this.currentFolderId = null;
        this.persistAll();
        this.renderList();
    }

    openGroupFromList(id) {
        const gid = Number(id);
        if (!Number.isFinite(gid)) return;
        this.currentGroup = gid;
        this.currentFolderId = null;
        this.persistAll();
        this.renderGroupTree(this.groupSearchInput?.value || '');
        this.renderList();
    }

    openFolder(folderId) {
        const fid = String(folderId || '').trim();
        if (!fid) return;
        this.currentFolderId = fid;
        this.persistAll();
        this.renderList();
    }

    ensureExplorerBar() {
        if (this.explorerBar) return this.explorerBar;
        if (!this.view) return null;
        const toolbar = this.view.querySelector('.hw-toolbar');
        if (!toolbar) return null;
        const bar = document.createElement('div');
        bar.id = 'hw-explorer-bar';
        bar.className = 'hw-explorer-bar';
        bar.innerHTML = `
            <div class="hw-explorer-bc" id="hw-explorer-bc"></div>
            <div class="hw-explorer-actions">
                <button class="btn btn-outline btn-sm" type="button" id="hw-folder-new">新建文件夹</button>
            </div>
        `;
        toolbar.insertAdjacentElement('afterend', bar);
        const newBtn = bar.querySelector('#hw-folder-new');
        if (newBtn) newBtn.addEventListener('click', () => this.createFolder());
        bar.addEventListener('click', (e) => {
            const a = e.target.closest?.('[data-hw-nav]');
            if (!a) return;
            const nav = a.getAttribute('data-hw-nav');
            if (!nav) return;
            if (nav.startsWith('g:')) {
                this.currentGroup = Number(nav.slice(2));
                this.currentFolderId = null;
                this.persistAll();
                this.renderGroupTree(this.groupSearchInput?.value || '');
                this.renderList();
                return;
            }
            if (nav === 'root') {
                this.currentFolderId = null;
                this.persistAll();
                this.renderList();
                return;
            }
            if (nav.startsWith('f:')) {
                const fid = nav.slice(2);
                this.currentFolderId = fid || null;
                this.persistAll();
                this.renderList();
            }
        });
        this.explorerBar = bar;
        return bar;
    }

    ensureFolderMoveModal() {
        if (this.folderMoveModal) return this.folderMoveModal;
        const el = document.createElement('div');
        el.className = 'modal-overlay hidden';
        el.id = 'hw-folder-move-modal';
        el.innerHTML = `
            <div class="modal-container">
                <div class="modal-header">
                    <h3>移动到文件夹</h3>
                    <button class="btn-icon" type="button" data-hw-fm-close><i class="ri-close-line"></i></button>
                </div>
                <div class="modal-body">
                    <div class="form-group">
                        <label>当前作业</label>
                        <div id="hw-fm-title" style="color:rgba(17,17,17,.75);font-weight:800;"></div>
                        <div id="hw-fm-path" style="margin-top:6px;color:rgba(17,17,17,.55);font-size:12px;line-height:1.8;"></div>
                    </div>
                    <div id="hw-fm-tree" style="margin-top:10px;border:1px solid rgba(0,0,0,.08);border-radius:16px;padding:10px;max-height:46vh;overflow:auto;background:#fff;"></div>
                </div>
                <div class="modal-footer">
                    <button class="btn btn-outline" type="button" data-hw-fm-close>取消</button>
                    <button class="btn btn-primary" type="button" id="hw-fm-confirm">确定</button>
                </div>
            </div>
        `;
        document.body.appendChild(el);
        el.addEventListener('click', (e) => {
            if (e.target === el) this.closeFolderMoveModal();
            const close = e.target.closest?.('[data-hw-fm-close]');
            if (close) this.closeFolderMoveModal();
            const pick = e.target.closest?.('[data-hw-fm-pick]');
            if (pick) {
                const fid = pick.getAttribute('data-hw-fm-pick');
                this.pendingFolderMoveTargetId = fid === '__root__' ? null : String(fid || '');
                this.renderFolderMoveModal();
            }
        });
        const okBtn = el.querySelector('#hw-fm-confirm');
        if (okBtn) okBtn.addEventListener('click', () => this.confirmFolderMove());
        this.folderMoveModal = el;
        return el;
    }

    openFolderMoveModal(homeworkId) {
        this.pendingFolderMoveId = String(homeworkId || '');
        const it = (this.items || []).find(x => String(x.id) === String(homeworkId));
        this.pendingFolderMoveTargetId = it?.folderId == null ? null : String(it.folderId);
        this.renderFolderMoveModal();
        this.ensureFolderMoveModal().classList.remove('hidden');
    }

    closeFolderMoveModal() {
        if (!this.folderMoveModal) return;
        this.folderMoveModal.classList.add('hidden');
        this.pendingFolderMoveId = '';
        this.pendingFolderMoveTargetId = null;
    }

    renderFolderMoveModal() {
        const modal = this.ensureFolderMoveModal();
        const titleEl = modal.querySelector('#hw-fm-title');
        const pathEl = modal.querySelector('#hw-fm-path');
        const treeEl = modal.querySelector('#hw-fm-tree');
        const it = (this.items || []).find(x => String(x.id) === String(this.pendingFolderMoveId));
        if (titleEl) titleEl.textContent = String(it?.name || '');
        if (pathEl) pathEl.textContent = this.pendingFolderMoveTargetId ? `目标：${this.getFolderPath(this.pendingFolderMoveTargetId).map(f => f.name).join(' / ')}` : '目标：根目录';
        if (!treeEl) return;
        const gid = Number(it?.groupId);
        const renderNode = (parentId, level) => {
            const folders = this.getFolders(gid, parentId);
            return folders.map(f => {
                const active = String(this.pendingFolderMoveTargetId || '') === String(f.id || '') ? 'active' : '';
                const pad = 8 + level * 16;
                return `
                    <div class="hw-folder-pick ${active}" data-hw-fm-pick="${String(f.id || '')}" style="padding-left:${pad}px;">
                        <i class="ri-folder-3-line" style="opacity:.7"></i>
                        <span>${this.escapeHtml(f.name || '')}</span>
                    </div>
                    ${renderNode(String(f.id || ''), level + 1)}
                `;
            }).join('');
        };
        const rootActive = this.pendingFolderMoveTargetId == null ? 'active' : '';
        treeEl.innerHTML = `
            <div class="hw-folder-pick ${rootActive}" data-hw-fm-pick="__root__" style="padding-left:8px;">
                <i class="ri-folder-line" style="opacity:.7"></i>
                <span>根目录</span>
            </div>
            ${renderNode(null, 1)}
        `;
    }

    confirmFolderMove() {
        const it = (this.items || []).find(x => String(x.id) === String(this.pendingFolderMoveId));
        if (!it) {
            this.closeFolderMoveModal();
            return;
        }
        it.folderId = this.pendingFolderMoveTargetId == null ? null : String(this.pendingFolderMoveTargetId);
        it.updatedAt = this.getToday();
        this.persistAll();
        this.renderList();
        this.toast('已移动', 'success');
        this.closeFolderMoveModal();
    }

    ensureSeedData() {
        const groups = this.loadJson(this.STORAGE_GROUPS, null);
        const items = this.loadJson(this.STORAGE_ITEMS, null);
        const folders = this.loadJson(this.STORAGE_FOLDERS, null);
        if (Array.isArray(groups) && Array.isArray(items) && Array.isArray(folders)) {
            this.groups = groups;
            this.items = items;
            this.folders = folders;
            return;
        }
        this.groups = [
            { id: 0, name: '未分组', children: [] },
            { id: 100, name: 'photoshop', children: [] },
            { id: 200, name: '测试', children: [{ id: 210, name: '子目录', children: [] }] }
        ];
        const fmt = (d) => `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
        const base = new Date();
        const today = fmt(base);
        const d1 = fmt(new Date(base.getTime() - 1 * 86400000));
        const d5 = fmt(new Date(base.getTime() - 5 * 86400000));
        const d9 = fmt(new Date(base.getTime() - 9 * 86400000));
        const d13 = fmt(new Date(base.getTime() - 13 * 86400000));
        const d15 = fmt(new Date(base.getTime() - 15 * 86400000));
        const mk = (name, updatedAt, refCount = 0, questionCount = 0, groupId = 200) => ({
            id: `hw-${Date.now()}-${Math.floor(Math.random() * 9000 + 1000)}`,
            groupId,
            folderId: null,
            name,
            questionCount,
            totalScore: 100,
            refCount,
            updatedAt,
            creator: 'admin'
        });
        this.items = [
            mk('1', today),
            mk('11', d1),
            mk('11', d5),
            mk('测试', d5),
            mk('ces1', d9, 1),
            mk('qq', d13, 1),
            mk('厕所', d15, 1),
            mk('photoshop', d15, 1, 10, 100)
        ];
        this.folders = [];
        this.saveJson(this.STORAGE_GROUPS, this.groups);
        this.saveJson(this.STORAGE_ITEMS, this.items);
        this.saveJson(this.STORAGE_FOLDERS, this.folders);
    }

    loadState() {
        const st = this.loadJson(this.STORAGE_STATE, {});
        if (st && typeof st === 'object') {
            if (st.currentGroup != null) this.currentGroup = st.currentGroup;
            if (st.keyword != null) this.keyword = String(st.keyword || '');
            if (st.publishFilter != null) this.publishFilter = String(st.publishFilter || 'all');
            if (st.sortKey) this.sortKey = String(st.sortKey);
            if (st.sortDir) this.sortDir = String(st.sortDir) === 'asc' ? 'asc' : 'desc';
        }
        const fst = this.loadJson(this.STORAGE_FOLDER_STATE, {});
        if (fst && typeof fst === 'object') {
            this.currentFolderId = fst.folderId == null ? null : String(fst.folderId || '');
        }
        if (this.searchInput) this.searchInput.value = this.keyword;
        if (this.statusFilterEl) this.statusFilterEl.value = this.publishFilter;

        // 若存在表头漏斗的已选状态，则优先使用漏斗状态（更符合需求文档“表头漏斗即时筛选”）。
        if (this.columnFilterSets?.status instanceof Set && this.columnFilterSets.status.size > 0) {
            this.syncPublishFilterFromColumnSet();
        }
    }

    persistColumnFilters() {
        const next = {
            status: Array.from(this.columnFilterSets.status || []).map(String)
        };
        this.saveJson(this.COLUMN_FILTER_STORE, next);
    }

    syncPublishFilterFromColumnSet() {
        const set = this.columnFilterSets?.status instanceof Set ? this.columnFilterSets.status : new Set();
        if (set.size === 1) {
            this.publishFilter = set.has('published') ? 'published' : 'unpublished';
        } else {
            this.publishFilter = 'all';
        }
        if (this.statusFilterEl) this.statusFilterEl.value = this.publishFilter;
    }

    syncColumnSetFromPublishFilter() {
        const set = this.columnFilterSets?.status instanceof Set ? this.columnFilterSets.status : new Set();
        set.clear();
        const st = String(this.publishFilter || 'all');
        if (st === 'published') set.add('published');
        if (st === 'unpublished') set.add('unpublished');
        this.columnFilterSets.status = set;
        this.persistColumnFilters();
    }

    persistAll() {
        // 数据源优先以后端为准：当 /api/homeworks 或 /api/library 可用时，不再写入本地 groups/items/folders，
        // 仅保留 UI 状态（当前分组、关键词、筛选、排序、当前文件夹）以提升体验。
        if (!this.libraryBackendReady) this.saveJson(this.STORAGE_GROUPS, this.groups);
        if (!this.backendReady) this.saveJson(this.STORAGE_ITEMS, this.items);
        this.saveJson(this.STORAGE_STATE, {
            currentGroup: this.currentGroup,
            keyword: this.keyword,
            publishFilter: this.publishFilter,
            sortKey: this.sortKey,
            sortDir: this.sortDir
        });
        if (!this.libraryBackendReady) this.saveJson(this.STORAGE_FOLDERS, this.folders);
        this.saveJson(this.STORAGE_FOLDER_STATE, { folderId: this.currentFolderId });
    }

    init() {
        if (!this.view) return;
        if (!this.inited) {
            this.inited = true;
            this.ensureSeedData();
            this.loadState();
            this.bindEvents();
        } else {
            this.groups = this.loadJson(this.STORAGE_GROUPS, this.groups);
            this.items = this.loadJson(this.STORAGE_ITEMS, this.items);
            this.folders = this.loadJson(this.STORAGE_FOLDERS, this.folders);
            this.loadState();
        }
        this.ensureUngroupedGroup();
        this.ensureAllRootSamples();
        this.ensureTableHeadFilters();
        this.renderGroupTree();
        this.renderList();

        // 初始化/返回页面时：尝试从后端刷新（作业列表 + 分组/文件夹）。
        // 成功后覆盖本地原型数据，并重新渲染，做到“刷新后数据不丢失”。
        Promise.allSettled([
            this.loadHomeworksFromBackend(),
            this.refreshLibraryFromBackend()
        ]).finally(() => {
            this.ensureUngroupedGroup();
            this.renderGroupTree();
            this.renderList();
        });
    }

    ensureAllRootSamples() {
        if (!Array.isArray(this.items)) this.items = [];
        if (!Array.isArray(this.folders)) this.folders = [];
        const hasDemo = this.items.some(it => String(it?.id || '') === 'hw-demo-001') || this.items.some(it => String(it?.name || '').startsWith('演示作业：'));
        if (hasDemo) return;
        const fmt = (d) => `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
        const base = new Date();
        const today = fmt(base);
        const d2 = fmt(new Date(base.getTime() - 2 * 86400000));
        const d4 = fmt(new Date(base.getTime() - 4 * 86400000));
        const folderId = 'hwfd-demo-a';
        const hasFolder = this.folders.some(f => String(f?.id || '') === folderId);
        if (!hasFolder) {
            this.folders.push({ id: folderId, name: '演示文件夹', parentId: null, groupId: Number(this.ALL_GROUP_ID), createdAt: Date.now(), updatedAt: Date.now() });
        }
        this.items.unshift(
            { id: 'hw-demo-001', groupId: Number(this.ALL_GROUP_ID), folderId: null, name: '演示作业：Python 基础练习（第 1 周）', questionCount: 10, totalScore: 100, refCount: 2, updatedAt: today, creator: 'admin' },
            { id: 'hw-demo-002', groupId: Number(this.ALL_GROUP_ID), folderId: folderId, name: '演示作业：Web 安全综合测验', questionCount: 15, totalScore: 100, refCount: 0, updatedAt: d2, creator: 'admin' },
            { id: 'hw-demo-003', groupId: Number(this.ALL_GROUP_ID), folderId: null, name: '演示作业：数学微积分训练', questionCount: 8, totalScore: 100, refCount: 1, updatedAt: d4, creator: 'admin' }
        );
        this.persistAll();
    }

    ensureUngroupedGroup() {
        if (!Array.isArray(this.groups)) this.groups = [];
        const hasGroupId = (nodes, targetId) => {
            const tid = Number(targetId);
            const stack = Array.isArray(nodes) ? nodes.slice() : [];
            while (stack.length) {
                const cur = stack.shift();
                if (Number(cur?.id) === tid) return true;
                (cur?.children || []).forEach(ch => stack.push(ch));
            }
            return false;
        };
        const hasUngroupedAny = hasGroupId(this.groups, this.UNGROUPED_GROUP_ID);
        const hasAllRootTop = (Array.isArray(this.groups) ? this.groups : []).some(g => Number(g?.id) === Number(this.ALL_GROUP_ID) && String(g?.name || '') === this.ALL_GROUP_NAME);
        if (!hasUngroupedAny && !hasAllRootTop) this.groups.unshift({ id: this.UNGROUPED_GROUP_ID, name: '未分组', children: [] });

        const getAllGroupIds = (nodes) => {
            const ids = new Set();
            const walk = (arr) => {
                (arr || []).forEach(n => {
                    const id = Number(n?.id);
                    if (Number.isFinite(id)) ids.add(id);
                    if (Array.isArray(n?.children) && n.children.length) walk(n.children);
                });
            };
            walk(nodes);
            return ids;
        };
        const pickReservedAllId = (ids) => {
            const preferred = Number(this.ALL_GROUP_ID);
            if (!ids.has(preferred)) return preferred;
            for (let i = 999998; i >= 999900; i--) {
                if (!ids.has(i)) return i;
            }
            let next = Date.now();
            while (ids.has(next)) next += 1;
            return next;
        };
        const idsBefore = getAllGroupIds(this.groups);
        const existingAll = (() => {
            const stack = Array.isArray(this.groups) ? this.groups.slice() : [];
            while (stack.length) {
                const cur = stack.shift();
                if (String(cur?.name || '') === this.ALL_GROUP_NAME) return cur;
                (cur?.children || []).forEach(ch => stack.push(ch));
            }
            return null;
        })();
        if (existingAll && Number.isFinite(Number(existingAll.id))) {
            this.ALL_GROUP_ID = Number(existingAll.id);
        } else {
            this.ALL_GROUP_ID = pickReservedAllId(idsBefore);
        }
        const hasAllRoot = (Array.isArray(this.groups) ? this.groups : []).some(g => Number(g?.id) === Number(this.ALL_GROUP_ID) && String(g?.name || '') === this.ALL_GROUP_NAME);
        if (!hasAllRoot) {
            const wrapped = Array.isArray(this.groups) ? this.groups.slice() : [];
            this.groups = [{ id: this.ALL_GROUP_ID, name: this.ALL_GROUP_NAME, children: wrapped }];
        } else if (this.groups.length > 1) {
            const roots = Array.isArray(this.groups) ? this.groups.slice() : [];
            const allRoot = roots.find(g => Number(g?.id) === Number(this.ALL_GROUP_ID)) || null;
            const others = roots.filter(g => Number(g?.id) !== Number(this.ALL_GROUP_ID));
            if (allRoot) {
                if (!Array.isArray(allRoot.children)) allRoot.children = [];
                allRoot.children = allRoot.children.concat(others);
                this.groups = [allRoot];
            }
        }
        const allRootNow = (Array.isArray(this.groups) ? this.groups : []).find(g => Number(g?.id) === Number(this.ALL_GROUP_ID)) || null;
        if (allRootNow) {
            if (!Array.isArray(allRootNow.children)) allRootNow.children = [];
            let kept = null;
            const prune = (nodes) => {
                if (!Array.isArray(nodes)) return;
                for (let i = nodes.length - 1; i >= 0; i -= 1) {
                    const n = nodes[i];
                    if (!n || typeof n !== 'object') continue;
                    const isUng = Number(n?.id) === this.UNGROUPED_GROUP_ID || String(n?.name || '') === '未分组';
                    if (isUng) {
                        if (!kept && Number(n?.id) === this.UNGROUPED_GROUP_ID) {
                            kept = n;
                        } else if (!kept && String(n?.name || '') === '未分组') {
                            kept = { ...n, id: this.UNGROUPED_GROUP_ID, name: '未分组' };
                            nodes[i] = kept;
                        } else {
                            nodes.splice(i, 1);
                            continue;
                        }
                    }
                    if (Array.isArray(n.children) && n.children.length) prune(n.children);
                }
            };
            prune(allRootNow.children);
            if (!kept) kept = { id: this.UNGROUPED_GROUP_ID, name: '未分组', children: [] };
            allRootNow.children = allRootNow.children.filter(n => Number(n?.id) !== this.UNGROUPED_GROUP_ID && String(n?.name || '') !== '未分组');
            allRootNow.children.unshift(kept);
        }
        const validIds = new Set();
        const walk = (nodes) => {
            (nodes || []).forEach(n => {
                validIds.add(Number(n.id));
                if (n.children && n.children.length) walk(n.children);
            });
        };
        walk(this.groups);
        if (!Array.isArray(this.items)) this.items = [];
        this.items = this.items.map(it => {
            const gid = Number(it?.groupId);
            const folderId = it?.folderId == null ? null : String(it.folderId || '');
            if (!Number.isFinite(gid) || !validIds.has(gid)) return { ...it, groupId: this.UNGROUPED_GROUP_ID, folderId };
            return { ...it, folderId };
        });
        const cur = this.currentGroup;
        if (String(cur) === '__all__') this.currentGroup = this.ALL_GROUP_ID;
        const cg = Number(this.currentGroup);
        if (!Number.isFinite(cg) || !validIds.has(cg)) this.currentGroup = this.ALL_GROUP_ID;
        this.persistAll();
    }

    bindEvents() {
        this.view.addEventListener('click', (e) => {
            const editClose = e.target.closest?.('[data-hw-close-edit]');
            if (editClose) {
                this.closeEditModal();
                return;
            }
            const moveClose = e.target.closest?.('[data-hw-close-move]');
            if (moveClose) {
                this.closeMoveModal();
                return;
            }

            const refBtn = e.target.closest?.('[data-hw-refcount]');
            if (refBtn) {
                e.preventDefault();
                e.stopPropagation();
                const id = refBtn.getAttribute('data-hw-refcount') || '';
                if (id) this.openHomeworkRefDetail(id);
                return;
            }

            const addGroupBtn = e.target.closest?.('#hw-group-add');
            if (addGroupBtn) {
                this.addGroup();
                return;
            }
            const toggleGroupSearch = e.target.closest?.('#hw-group-search-toggle');
            if (toggleGroupSearch && this.groupSearchWrap) {
                const nextHidden = !this.groupSearchWrap.classList.contains('hidden');
                this.groupSearchWrap.classList.toggle('hidden', nextHidden);
                if (!nextHidden) setTimeout(() => this.groupSearchInput?.focus?.(), 0);
                return;
            }

            const th = e.target.closest?.('th[data-hw-sort-key]');
            if (th) {
                const key = th.getAttribute('data-hw-sort-key') || '';
                if (!key) return;
                if (this.sortKey !== key) {
                    this.sortKey = key;
                    this.sortDir = th.getAttribute('data-hw-sort-dir') === 'asc' ? 'asc' : 'desc';
                } else {
                    this.sortDir = this.sortDir === 'asc' ? 'desc' : 'asc';
                }
                this.persistAll();
                this.renderList();
                return;
            }
        });

        this.view.addEventListener('change', (e) => {
            const t = e.target;
            if (!(t instanceof HTMLInputElement)) return;
            if (t.id === 'hw-select-all') return;
            if (t.getAttribute('data-hw-select') !== '1') return;
            const id = t.getAttribute('data-hw-id') || '';
            if (!id) return;
            if (t.checked) this.selectedIds.add(id);
            else this.selectedIds.delete(id);
            const ids = this.getVisibleRowIds();
            if (this.selectAllCheckbox) this.selectAllCheckbox.checked = ids.length > 0 && ids.every(x => this.selectedIds.has(x));
        });

        this.searchInput?.addEventListener('keydown', (e) => {
            if (e.key === 'Enter') this.applyFilters();
        });
        this.searchInput?.addEventListener('input', () => {
            if (this._searchTimer) window.clearTimeout(this._searchTimer);
            this._searchTimer = window.setTimeout(() => this.applyFilters(), 180);
        });

        this.statusFilterEl?.addEventListener('change', () => {
            this.publishFilter = String(this.statusFilterEl?.value || 'all');
            this.syncColumnSetFromPublishFilter();
            this.persistAll();
            this.renderList();
        });

        this.groupSearchInput?.addEventListener('input', () => {
            this.filterGroups(this.groupSearchInput?.value || '');
        });

        this.createBtn?.addEventListener('click', (e) => {
            e.stopPropagation();
            this.openHomeworkEditor('create', '');
        }, true);
        this.groupAddBtn?.addEventListener('click', (e) => {
            e.stopPropagation();
            this.addGroup();
        });

        this.selectAllCheckbox?.addEventListener('change', () => {
            const checked = Boolean(this.selectAllCheckbox.checked);
            const ids = this.getVisibleRowIds();
            ids.forEach(id => {
                if (checked) this.selectedIds.add(id);
                else this.selectedIds.delete(id);
            });
            this.renderList();
        });

        this.editConfirmBtn?.addEventListener('click', () => this.confirmEditModal());
        this.moveConfirmBtn?.addEventListener('click', () => this.confirmMoveModal());

        this.moveSearchInput?.addEventListener('input', () => {
            this.pendingMoveQuery = String(this.moveSearchInput?.value || '').trim();
            this.renderMoveSearchResults();
        });
        this.moveSearchInput?.addEventListener('keydown', (e) => {
            if (e.key === 'Escape') {
                this.moveSearchInput.value = '';
                this.pendingMoveQuery = '';
                this.renderMoveSearchResults();
            }
        });
    }

    applyFilters() {
        this.keyword = String(this.searchInput?.value || '').trim();
        this.publishFilter = String(this.statusFilterEl?.value || this.publishFilter || 'all');
        this.syncColumnSetFromPublishFilter();
        this.persistAll();
        this.renderList();
    }

    ensureTableHeadFilters() {
        const view = document.getElementById('view-homework-library');
        if (!view) return;
        const th = view.querySelector('th[data-th-filter="hw:status"]');
        if (!th) return;

        const ensurePopover = () => {
            if (this._thFilterPopover) return this._thFilterPopover;
            const pop = document.createElement('div');
            pop.className = 'th-filter-popover';
            pop.style.display = 'none';
            pop.innerHTML = `
                <div class="th-filter-title" data-th-filter-title>筛选状态</div>
                <div class="th-filter-list" data-th-filter-list></div>
                <div class="th-filter-actions">
                    <button class="btn btn-outline btn-sm" type="button" data-th-filter-clear>清空</button>
                    <button class="btn btn-primary btn-sm" type="button" data-th-filter-close>关闭</button>
                </div>
            `;
            document.body.appendChild(pop);
            const close = () => { pop.style.display = 'none'; };
            pop.querySelector('[data-th-filter-close]')?.addEventListener('click', close);
            pop.addEventListener('click', (e) => e.stopPropagation());
            window.addEventListener('click', () => close());
            this._thFilterPopover = pop;
            return pop;
        };

        const updateBtnState = () => {
            const btn = th.querySelector('[data-th-filter-btn]');
            const size = this.columnFilterSets?.status instanceof Set ? this.columnFilterSets.status.size : 0;
            if (btn) btn.classList.toggle('active', size > 0);
        };

        const open = () => {
            const pop = ensurePopover();
            const rect = th.getBoundingClientRect();
            const listEl = pop.querySelector('[data-th-filter-list]');
            if (!listEl) return;
            const set = this.columnFilterSets?.status instanceof Set ? this.columnFilterSets.status : new Set();
            const opts = [
                { v: 'published', t: '已发布' },
                { v: 'unpublished', t: '未发布' }
            ];
            listEl.innerHTML = opts.map(o => {
                const checked = set.has(o.v) ? 'checked' : '';
                return `<label class="th-filter-item"><input type="checkbox" data-th-filter-opt="${this.escapeHtml(o.v)}" ${checked}>${this.escapeHtml(o.t)}</label>`;
            }).join('');
            Array.from(listEl.querySelectorAll('input[data-th-filter-opt]')).forEach(inp => {
                inp.addEventListener('change', () => {
                    const v = String(inp.getAttribute('data-th-filter-opt') || '');
                    if (!v) return;
                    if (inp.checked) set.add(v);
                    else set.delete(v);
                    this.columnFilterSets.status = set;
                    this.persistColumnFilters();
                    this.syncPublishFilterFromColumnSet();
                    this.persistAll();
                    updateBtnState();
                    this.renderList();
                });
            });
            pop.querySelector('[data-th-filter-clear]')?.addEventListener('click', () => {
                set.clear();
                this.columnFilterSets.status = set;
                this.persistColumnFilters();
                this.syncPublishFilterFromColumnSet();
                this.persistAll();
                updateBtnState();
                this.renderList();
                open();
            }, { once: true });

            const left = Math.min(Math.max(8, rect.left), window.innerWidth - 340);
            const top = Math.min(rect.bottom + 6, window.innerHeight - 320);
            pop.style.left = `${left}px`;
            pop.style.top = `${top}px`;
            pop.style.display = 'block';
        };

        if (!th.querySelector('[data-th-filter-btn]')) {
            const wrap = document.createElement('span');
            wrap.className = 'th-filter-wrap';
            wrap.innerHTML = `<button class="th-filter-btn" type="button" data-th-filter-btn title="筛选"><i class="ri-filter-3-line"></i></button>`;
            th.appendChild(wrap);
            wrap.querySelector('[data-th-filter-btn]')?.addEventListener('click', (e) => {
                e.preventDefault();
                e.stopPropagation();
                open();
            });
        }
        updateBtnState();
    }

    publishItem(id) {
        const hid = String(id || '').trim();
        if (!hid) return;
        const idx = this.items.findIndex(x => String(x?.id || '') === hid);
        if (idx === -1) return;
        const cur = this.items[idx] || {};
        if (cur.published === true) return;
        this.items[idx] = { ...cur, published: true, publishedAt: this.getToday(), updatedAt: this.getToday() };
        this.persistAll();
        this.renderList();
        this.toast('已发布', 'success');
    }

    filterGroups(val) {
        this.groupFilterQuery = String(val || '').trim();
        this.renderGroupTree(this.groupFilterQuery);
        this.renderList();
    }

    getDescendantGroupIds(node) {
        const ids = [];
        const dfs = (n) => {
            if (!n) return;
            ids.push(Number(n.id));
            (n.children || []).forEach(ch => dfs(ch));
        };
        dfs(node);
        return ids;
    }

    findGroupById(id, nodes = this.groups) {
        const gid = Number(id);
        const stack = Array.isArray(nodes) ? nodes.slice() : [];
        while (stack.length) {
            const cur = stack.shift();
            if (Number(cur.id) === gid) return cur;
            (cur.children || []).forEach(ch => stack.push(ch));
        }
        return null;
    }

    findGroupWithContainer(id, nodes = this.groups) {
        const gid = Number(id);
        if (!Number.isFinite(gid)) return null;
        const dfs = (arr) => {
            for (const n of (arr || [])) {
                if (Number(n?.id) === gid) return { node: n, container: arr };
                const hit = dfs(n?.children || []);
                if (hit) return hit;
            }
            return null;
        };
        return dfs(nodes);
    }

    findGroupPathById(id) {
        const gid = Number(id);
        if (!Number.isFinite(gid) || gid < 0) return null;
        const path = [];
        const dfs = (nodes) => {
            for (const n of (nodes || [])) {
                path.push(n);
                if (Number(n.id) === gid) return true;
                if (dfs(n.children || [])) return true;
                path.pop();
            }
            return false;
        };
        if (!dfs(this.groups)) return null;
        return path.slice();
    }

    getGroupPathText(id) {
        const path = this.findGroupPathById(id);
        if (!path || !path.length) return '';
        return path.map(n => String(n.name || '')).filter(Boolean).join(' / ');
    }

    computeGroupCounts() {
        const counts = new Map();
        const base = new Map();
        this.items.forEach(it => {
            const gid = Number(it.groupId);
            if (!Number.isFinite(gid)) return;
            base.set(gid, (base.get(gid) || 0) + 1);
        });
        const dfs = (node) => {
            let total = base.get(Number(node.id)) || 0;
            (node.children || []).forEach(ch => {
                total += dfs(ch);
            });
            counts.set(Number(node.id), total);
            return total;
        };
        this.groups.forEach(g => dfs(g));
        return counts;
    }

    renderGroupTree(filter = '') {
        if (!this.treeContainer) return;
        const counts = this.computeGroupCounts();
        const rootNode = (() => {
            const roots = Array.isArray(this.groups) ? this.groups : [];
            const allRoot = roots.find(n => Number(n?.id) === Number(this.ALL_GROUP_ID)) || roots[0] || null;
            if (!allRoot) return { id: this.ALL_GROUP_ID, name: this.ALL_GROUP_NAME, children: [] };
            const itemNodes = (this.items || [])
                .filter(it => Number(it?.groupId) === Number(this.ALL_GROUP_ID))
                .slice(0, 50)
                .map(it => ({ id: `__item__:${String(it.id)}`, name: String(it.name || ''), _kind: 'item', _itemId: String(it.id) }));
            const children = Array.isArray(allRoot.children) ? allRoot.children.slice() : [];
            return { ...allRoot, children: children.concat(itemNodes) };
        })();
        const q = String(filter || '').toLowerCase();

        this.treeContainer.innerHTML = '';

        const renderNode = (nodes, level = 0) => {
            const ul = document.createElement('div');
            ul.className = level > 0 ? 'tree-group' : '';
            nodes.forEach(node => {
                const name = String(node.name || '');
                if (q) {
                    const selfHit = name.toLowerCase().includes(q);
                    const childHit = (node.children || []).some(c => String(c.name || '').toLowerCase().includes(q));
                    if (!selfHit && !childHit) return;
                }

                const itemContainer = document.createElement('div');
                const item = document.createElement('div');
                item.className = `tree-item ${String(this.currentGroup) === String(node.id) ? 'active' : ''}`;
                item.style.paddingLeft = `${12 + level * 16}px`;
                const hasChildren = Array.isArray(node.children) && node.children.length > 0;
                const isExpanded = level === 0 || this.expandedNodes.has(node.id) || (q && q.length > 0);
                const rotateStyle = isExpanded ? 'transform: rotate(90deg)' : '';
                const expandIcon = hasChildren
                    ? `<i class="ri-arrow-right-s-line expand-icon" style="${rotateStyle}"></i>`
                    : '<i class="ri-record-circle-line" style="font-size:12px;opacity:0.5"></i>';
                const isItem = node && node._kind === 'item';
                const nid = Number(node.id);
                const isProtected = Number.isFinite(nid) && (nid === this.UNGROUPED_GROUP_ID || nid === this.ALL_GROUP_ID);
                const countValue = isItem ? '' : (counts.get(nid) || 0);
                const actionsHtml = (isProtected || isItem) ? '' : '<button class="tree-actions-btn" type="button" title="操作"><i class="ri-more-2-fill"></i></button>';
                item.innerHTML = `
                    ${expandIcon}
                    <span class="tree-text">${this.escapeHtml(name)}</span>
                    <span class="count">${countValue}</span>
                    ${actionsHtml}
                `;

                const actionBtn = item.querySelector('.tree-actions-btn');
                if (actionBtn) {
                    actionBtn.onclick = (e) => {
                        e.stopPropagation();
                        this.openGroupActionMenu(node.id, actionBtn);
                    };
                }

                item.onclick = (e) => {
                    e.stopPropagation();
                    if (isItem) {
                        const hid = String(node._itemId || '');
                        if (hid) window.location.href = `homework-editor.html?${new URLSearchParams({ mode: 'edit', homeworkId: hid }).toString()}`;
                        return;
                    }
                    if (hasChildren) {
                        if (this.expandedNodes.has(node.id)) this.expandedNodes.delete(node.id);
                        else this.expandedNodes.add(node.id);
                        this.renderGroupTree(filter);
                    }
                    this.currentGroup = Number.isFinite(Number(node.id)) ? Number(node.id) : this.ALL_GROUP_ID;
                    this.currentFolderId = null;
                    this.persistAll();
                    this.renderGroupTree(filter);
                    this.renderList();
                };

                itemContainer.appendChild(item);
                if (hasChildren) {
                    const childrenContainer = renderNode(node.children, level + 1);
                    childrenContainer.style.display = isExpanded ? 'block' : 'none';
                    itemContainer.appendChild(childrenContainer);
                }
                ul.appendChild(itemContainer);
            });
            return ul;
        };

        this.treeContainer.appendChild(renderNode([rootNode]));
    }

    ensureGroupMenu() {
        if (this.groupMenuEl) return this.groupMenuEl;
        const el = document.createElement('div');
        el.className = 'qb-group-menu hidden';
        el.id = 'hw-group-menu';
        document.body.appendChild(el);
        document.addEventListener('click', (e) => {
            if (!this.groupMenuEl || this.groupMenuEl.classList.contains('hidden')) return;
            const inside = e.target.closest?.('#hw-group-menu');
            const actionBtn = e.target.closest?.('#view-homework-library .tree-actions-btn');
            if (inside || actionBtn) return;
            this.closeGroupActionMenu();
        });
        this.groupMenuEl = el;
        return el;
    }

    closeGroupActionMenu() {
        if (!this.groupMenuEl) return;
        this.groupMenuEl.classList.add('hidden');
        this.groupMenuEl.innerHTML = '';
    }

    openGroupActionMenu(groupId, anchorEl) {
        const gid = Number(groupId);
        if (!Number.isFinite(gid) || gid < 0) return;
        const menu = this.ensureGroupMenu();
        menu.innerHTML = `
            <button class="qb-group-menu-item" type="button" data-action="add"><i class="ri-folder-add-line"></i><span>新建子分组</span></button>
            <button class="qb-group-menu-item" type="button" data-action="rename"><i class="ri-edit-line"></i><span>重命名</span></button>
            <button class="qb-group-menu-item danger" type="button" data-action="delete"><i class="ri-delete-bin-6-line"></i><span>删除</span></button>
        `;

        const isProtected = gid === this.UNGROUPED_GROUP_ID || gid === this.ALL_GROUP_ID;
        const renameBtn = menu.querySelector('[data-action="rename"]');
        const delBtn = menu.querySelector('[data-action="delete"]');
        if (renameBtn) renameBtn.style.display = isProtected ? 'none' : '';
        if (delBtn) delBtn.style.display = isProtected ? 'none' : '';

        const rect = anchorEl?.getBoundingClientRect?.() || { left: 0, top: 0, bottom: 0, right: 0, width: 0, height: 0 };
        const w = 220;
        const x = Math.min(Math.max(10, rect.left), window.innerWidth - w - 10);
        const y = Math.min(Math.max(10, rect.bottom + 8), window.innerHeight - 160);
        menu.style.left = `${x}px`;
        menu.style.top = `${y}px`;
        menu.classList.remove('hidden');

        Array.from(menu.querySelectorAll('[data-action]')).forEach(btn => {
            btn.addEventListener('click', async (e) => {
                e.preventDefault();
                e.stopPropagation();
                const action = btn.getAttribute('data-action');
                this.closeGroupActionMenu();
                if (action === 'add') await this.addGroup(gid);
                if (action === 'rename') await this.renameGroup(gid);
                if (action === 'delete') await this.deleteGroupNode(gid);
            });
        });
    }

    getCurrentGroupIdForParent() {
        const gid = Number(this.currentGroup);
        if (!Number.isFinite(gid) || gid < 0) return Number(this.ALL_GROUP_ID);
        return gid;
    }

    async addGroup(parentId = null) {
        const name = await (window.UiDialog?.prompt ? window.UiDialog.prompt('请输入目录名称', { defaultValue: '' }) : Promise.resolve(''));
        const v = String(name || '').trim();
        if (!v) return;
        const norm = (s) => String(s || '').trim().toLowerCase();
        const collectIds = (nodes, set) => {
            (nodes || []).forEach(n => {
                const id = Number(n?.id);
                if (Number.isFinite(id)) set.add(id);
                if (Array.isArray(n?.children) && n.children.length) collectIds(n.children, set);
            });
        };
        const idSet = new Set();
        collectIds(this.groups, idSet);
        let id = Date.now();
        while (idSet.has(id)) id += 1;
        const node = { id, name: v, children: [] };

        const pid = parentId == null ? this.getCurrentGroupIdForParent() : Number(parentId);
        const parent = this.findGroupById(pid) || this.findGroupById(this.ALL_GROUP_ID);
        if (!parent) return;
        if (!Array.isArray(parent.children)) parent.children = [];
        if (parent.children.some(ch => norm(ch?.name) === norm(v))) {
            this.toast('同级分组下已存在同名分组', 'warning');
            return;
        }
        if (this.libraryBackendReady) {
            await this.upsertGroupToBackend({ id: null, name: v, parentId: Number(pid) });
            await this.refreshLibraryFromBackend();
            this.expandedNodes.add(Number(pid));
            this.persistAll();
            this.renderGroupTree(this.groupSearchInput?.value || '');
            return;
        }
        parent.children.push(node);
        this.expandedNodes.add(Number(parent.id));
        this.persistAll();
        this.renderGroupTree(this.groupSearchInput?.value || '');
    }

    async renameGroup(id) {
        const gid = Number(id);
        if (!Number.isFinite(gid) || gid === this.UNGROUPED_GROUP_ID || gid === this.ALL_GROUP_ID) return;
        const found = this.findGroupWithContainer(gid);
        if (!found) return;
        const node = found.node;
        const name = await (window.UiDialog?.prompt ? window.UiDialog.prompt('重命名目录', { defaultValue: String(node.name || '') }) : Promise.resolve(''));
        const v = String(name || '').trim();
        if (!v) return;
        const norm = (s) => String(s || '').trim().toLowerCase();
        if ((found.container || []).some(n => Number(n?.id) !== gid && norm(n?.name) === norm(v))) {
            this.toast('同级分组下已存在同名分组', 'warning');
            return;
        }
        if (this.libraryBackendReady) {
            await this.upsertGroupToBackend({ id: gid, name: v, parentId: found.node.parentId == null ? this.ALL_GROUP_ID : Number(found.node.parentId) });
            await this.refreshLibraryFromBackend();
            this.persistAll();
            this.renderGroupTree(this.groupSearchInput?.value || '');
            return;
        }
        node.name = v;
        this.persistAll();
        this.renderGroupTree(this.groupSearchInput?.value || '');
    }

    async deleteGroupNode(id) {
        const gid = Number(id);
        if (!Number.isFinite(gid) || gid === this.UNGROUPED_GROUP_ID || gid === this.ALL_GROUP_ID) return;
        const node = this.findGroupById(gid);
        if (!node) return;
        const ok = await (window.UiDialog?.confirm ? window.UiDialog.confirm(`确认删除目录「${String(node.name || '')}」？删除后作业将移动到「未分组」。`) : Promise.resolve(false));
        if (!ok) return;
        if (this.libraryBackendReady) {
            await this.deleteGroupFromBackend(gid);
            if (Number(this.currentGroup) === gid) this.currentGroup = this.UNGROUPED_GROUP_ID;
            this.currentFolderId = null;
            await Promise.allSettled([this.refreshLibraryFromBackend(), this.loadHomeworksFromBackend()]);
            this.persistAll();
            this.renderGroupTree(this.groupSearchInput?.value || '');
            this.renderList();
            this.toast('已删除，作业已移动到未分组', 'success');
            return;
        }
        const idSet = new Set(this.getDescendantGroupIds(node).map(Number));
        const remove = (nodes) => {
            const idx = (nodes || []).findIndex(n => Number(n.id) === gid);
            if (idx !== -1) {
                nodes.splice(idx, 1);
                return true;
            }
            return (nodes || []).some(n => remove(n.children || []));
        };
        remove(this.groups);
        this.items = this.items.map(it => {
            const g = Number(it.groupId);
            if (idSet.has(g)) return { ...it, groupId: 0, folderId: null, updatedAt: this.getToday() };
            return it;
        });
        this.folders = (this.folders || []).filter(f => !idSet.has(Number(f?.groupId)));
        if (idSet.has(Number(this.currentGroup))) this.currentGroup = this.UNGROUPED_GROUP_ID;
        this.currentFolderId = null;
        this.persistAll();
        this.renderGroupTree(this.groupSearchInput?.value || '');
        this.renderList();
        this.toast('已删除，作业已移动到未分组', 'success');
    }

    getFilterGroupIdSet() {
        const gid = Number(this.currentGroup);
        if (!Number.isFinite(gid) || gid < 0) return new Set([Number(this.ALL_GROUP_ID)]);
        return new Set([gid]);
    }

    compareValues(a, b) {
        if (a == null && b == null) return 0;
        if (a == null) return -1;
        if (b == null) return 1;
        if (typeof a === 'number' && typeof b === 'number') return a - b;
        return String(a).localeCompare(String(b), 'zh-CN');
    }

    renderList() {
        if (!this.listBody) return;
        this.ensureExplorerBar();
        const q = String(this.keyword || '').trim();
        // 需求文档对齐（5.1.1.7 字段说明-筛选）：关键词搜索仅匹配“作业名称/说明”，且仅对当前视图生效
        const kw = q.toLowerCase();

        const bar = this.ensureExplorerBar();
        const bcEl = bar?.querySelector?.('#hw-explorer-bc');
        const newBtn = bar?.querySelector?.('#hw-folder-new');
        if (newBtn) newBtn.style.display = '';

        const renderBreadcrumb = () => {
            if (!bcEl) return;
            const segs = [];
            segs.push(`<span class="hw-bc-link" data-hw-nav="g:${Number(this.ALL_GROUP_ID)}">${this.escapeHtml(this.ALL_GROUP_NAME)}</span>`);
            const gid = Number.isFinite(Number(this.currentGroup)) ? Number(this.currentGroup) : Number(this.ALL_GROUP_ID);
            const path = this.findGroupPathById(gid) || [];
            path.filter(n => Number(n?.id) !== Number(this.ALL_GROUP_ID)).forEach(n => {
                segs.push(`<span class="hw-bc-sep">/</span><span class="hw-bc-link" data-hw-nav="g:${Number(n.id)}">${this.escapeHtml(n.name || '')}</span>`);
            });
            if (this.currentFolderId) {
                segs.push(`<span class="hw-bc-sep">/</span><span class="hw-bc-link" data-hw-nav="root">根目录</span>`);
                const fpath = this.getFolderPath(this.currentFolderId);
                fpath.forEach(f => {
                    segs.push(`<span class="hw-bc-sep">/</span><span class="hw-bc-link" data-hw-nav="f:${String(f.id || '')}">${this.escapeHtml(f.name || '')}</span>`);
                });
            }
            bcEl.innerHTML = segs.join('');
        };
        renderBreadcrumb();

        const renderFolderRow = (name, opts) => {
            const isGroup = Boolean(opts?.isGroup);
            const openAttr = isGroup
                ? `onclick="window.HomeworkLibraryManager?.openGroupFromList?.(${Number(opts?.groupId)})"`
                : `onclick="window.HomeworkLibraryManager?.openFolder?.('${this.escapeJsSingleQuote(String(opts?.folderId || ''))}')"`
            const act = isGroup ? '' : `
                <button class="btn-icon" type="button" title="重命名" onclick="window.HomeworkLibraryManager?.renameFolder?.('${this.escapeJsSingleQuote(String(opts?.folderId || ''))}')"><i class="ri-edit-line"></i></button>
                <button class="btn-icon" type="button" title="删除" onclick="window.HomeworkLibraryManager?.deleteFolder?.('${this.escapeJsSingleQuote(String(opts?.folderId || ''))}')"><i class="ri-delete-bin-6-line"></i></button>
            `;
            return `
                <tr class="hw-folder-row">
                    <td></td>
                    <td>
                        <div class="hw-folder-item" ${openAttr}>
                            <i class="ri-folder-3-line" style="opacity:.7"></i>
                            <div class="hw-name-text" title="${this.escapeHtml(name || '')}">${this.escapeHtml(name || '')}</div>
                        </div>
                    </td>
                    <td>${isGroup ? '全部' : ''}</td>
                    <td></td>
                    <td></td>
                    <td></td>
                    <td></td>
                    <td></td>
                    <td></td>
                    <td>${act}</td>
                </tr>
            `;
        };

        const renderItemRow = (it) => {
            const id = String(it.id);
            const jsId = this.escapeJsSingleQuote(id);
            const checked = this.selectedIds.has(id) ? 'checked' : '';
            const avatar = (String(it.creator || '').trim() ? String(it.creator || '').trim().slice(0, 2) : '');
            const groupText = this.getGroupPathText(it.groupId) || '未分组';
            const published = it.published === true;
            const statusText = published ? '已发布' : '未发布';
            const publishDisabled = published ? 'disabled' : '';
            const publishStyle = published ? 'style="opacity:.35;cursor:not-allowed;"' : '';
            return `
                <tr data-hw-row-id="${this.escapeHtml(id)}">
                    <td><input type="checkbox" data-hw-select="1" data-hw-id="${this.escapeHtml(id)}" ${checked}></td>
                    <td><div class="hw-name-text" title="${this.escapeHtml(it.name || '')}">${this.escapeHtml(it.name || '')}</div></td>
                    <td>${this.escapeHtml(groupText)}</td>
                    <td>${Number(it.questionCount) || 0}</td>
                    <td>${Number(it.totalScore) || 0}</td>
                    <td><button class="btn-icon" type="button" data-hw-refcount="${this.escapeHtml(id)}" title="查看引用详情" style="width:auto;padding:0 6px;min-width:0;color:var(--color-primary);font-weight:800;">${Number(it.refCount) || 0}</button></td>
                    <td>${this.escapeHtml(this.normalizeYmdText(it.updatedAt))}</td>
                    <td>${statusText}</td>
                    <td><span class="hw-avatar">${this.escapeHtml(avatar)}</span></td>
                    <td>
                        <div class="hw-name-actions">
                            <button class="btn-icon" type="button" title="查看详情" onclick="window.location.href='homework-editor.html?'+new URLSearchParams({mode:'detail',homeworkId:'${jsId}'}).toString()"><i class="ri-eye-line"></i></button>
                            <button class="btn-icon" type="button" title="编辑" onclick="window.location.href='homework-editor.html?'+new URLSearchParams({mode:'edit',homeworkId:'${jsId}'}).toString()"><i class="ri-edit-line"></i></button>
                            <button class="btn-icon" type="button" title="发布" onclick="window.HomeworkLibraryManager?.publishItem?.('${jsId}')" ${publishDisabled} ${publishStyle}><i class="ri-send-plane-2-line"></i></button>
                            <button class="btn-icon" type="button" title="移动到文件夹" onclick="window.HomeworkLibraryManager?.openFolderMoveModal?.('${jsId}')"><i class="ri-folder-transfer-line"></i></button>
                            <button class="btn-icon" type="button" title="删除" onclick="window.HomeworkLibraryManager?.deleteItem?.('${jsId}')"><i class="ri-delete-bin-6-line"></i></button>
                        </div>
                    </td>
                </tr>
            `;
        };

        let html = '';
        let visibleRows = [];

        const gid = Number.isFinite(Number(this.currentGroup)) ? Number(this.currentGroup) : Number(this.ALL_GROUP_ID);
        const node = this.findGroupById(gid) || this.findGroupById(this.ALL_GROUP_ID);
        if (!this.currentFolderId && node && Array.isArray(node.children) && node.children.length) {
            node.children.forEach(ch => { html += renderFolderRow(String(ch.name || ''), { isGroup: true, groupId: Number(ch.id) }); });
        }
        const folderRows = this.getFolders(gid, this.currentFolderId);
        folderRows.forEach(f => { html += renderFolderRow(String(f.name || ''), { isGroup: false, folderId: String(f.id || '') }); });
        // 筛选范围对齐（5.1.1.1 限制说明-筛选范围）：仅对当前分组/当前文件夹视图生效
        const curFid = this.currentFolderId == null ? null : String(this.currentFolderId);
        visibleRows = (this.items || [])
            .filter(it => Number(it.groupId) === gid)
            .filter(it => (it.folderId == null ? null : String(it.folderId)) === curFid)
            .filter(it => {
                const st = String(this.publishFilter || 'all');
                if (st === 'published') return it.published === true;
                if (st === 'unpublished') return it.published !== true;
                return true;
            })
            .filter(it => {
                if (!kw) return true;
                const name = String(it?.name || '').toLowerCase();
                const desc = String(it?.description || '').toLowerCase();
                return name.includes(kw) || desc.includes(kw);
            });

        if (this.sortKey) {
            const key = this.sortKey;
            const dir = this.sortDir === 'asc' ? 1 : -1;
            visibleRows.sort((x, y) => {
                const xv = key === 'updatedAt' ? String(x.updatedAt || '') : x[key];
                const yv = key === 'updatedAt' ? String(y.updatedAt || '') : y[key];
                return this.compareValues(xv, yv) * dir;
            });
        }

        const visibleIds = visibleRows.map(r => String(r.id));
        const allSelected = visibleIds.length > 0 && visibleIds.every(id => this.selectedIds.has(id));
        if (this.selectAllCheckbox) this.selectAllCheckbox.checked = allSelected;

        const toAvatarText = (s) => {
            const v = String(s || '').trim();
            if (!v) return '';
            const lower = v.toLowerCase();
            if (/^[a-z0-9]{1,6}$/i.test(v)) return lower;
            return v.slice(0, 2);
        };

        this.updateSortIcons();

        if (!html && !visibleRows.length) {
            this.listBody.innerHTML = `<tr><td colspan="10" style="padding:18px;color:rgba(17,17,17,0.55);">暂无内容</td></tr>`;
            return;
        }

        html += visibleRows.map(renderItemRow).join('');
        this.listBody.innerHTML = html;
    }

    updateSortIcons() {
        if (!this.view) return;
        const ths = Array.from(this.view.querySelectorAll('th[data-hw-sort-key]'));
        ths.forEach(th => {
            const key = th.getAttribute('data-hw-sort-key') || '';
            const icons = Array.from(th.querySelectorAll('[data-hw-sort-icon]'));
            icons.forEach(i => i.classList.remove('active'));
            if (key !== this.sortKey) return;
            const active = th.querySelector(`[data-hw-sort-icon="${this.sortDir}"]`);
            if (active) active.classList.add('active');
        });
    }

    getVisibleRowIds() {
        const q = String(this.keyword || '').trim();
        // 需求文档对齐：关键词仅匹配“作业名称/说明”，且仅对当前视图（分组/文件夹）生效
        const kw = q.toLowerCase();
        const matchStatus = (it) => {
            const st = String(this.publishFilter || 'all');
            if (st === 'published') return it.published === true;
            if (st === 'unpublished') return it.published !== true;
            return true;
        };
        const gid = Number.isFinite(Number(this.currentGroup)) ? Number(this.currentGroup) : Number(this.ALL_GROUP_ID);
        // 筛选范围对齐：先限定当前分组/当前文件夹，再做列筛选与关键词过滤
        const curFid = this.currentFolderId == null ? null : String(this.currentFolderId);
        return (this.items || [])
            .filter(it => Number(it.groupId) === gid)
            .filter(it => (it.folderId == null ? null : String(it.folderId)) === curFid)
            .filter(matchStatus)
            .filter(it => {
                if (!kw) return true;
                const name = String(it?.name || '').toLowerCase();
                const desc = String(it?.description || '').toLowerCase();
                return name.includes(kw) || desc.includes(kw);
            })
            .map(r => String(r.id));
    }

    loadPaperMap() {
        try {
            const raw = sessionStorage.getItem('paperLibraryPaperMap');
            if (!raw) return {};
            const parsed = JSON.parse(raw);
            return parsed && typeof parsed === 'object' ? parsed : {};
        } catch {
            return {};
        }
    }

    savePaperMap(map) {
        try {
            sessionStorage.setItem('paperLibraryPaperMap', JSON.stringify(map || {}));
        } catch {
        }
    }

    createNormalPaperDraft(name) {
        const typeOrder = ['single', 'multi', 'judge', 'blank', 'essay', 'material'];
        return {
            id: `paper-${Date.now()}-${Math.floor(Math.random() * 9000 + 1000)}`,
            type: 'normal',
            name: String(name || '').trim() || '新建作业',
            modelId: '',
            modelLabel: '',
            status: 'draft',
            typeOrder,
            questions: [],
            scoring: {
                mode: 'by_type',
                byType: { single: 2, multi: 2, judge: 1, blank: 2, essay: 5 },
                targetTotal: ''
            }
        };
    }

    ensurePaperForItem(item) {
        if (!item) return null;
        const map = this.loadPaperMap();
        const pid = String(item.paperId || '').trim();
        if (pid && map[pid]) return pid;
        const paper = this.createNormalPaperDraft(item.name || '新建作业');
        map[paper.id] = paper;
        this.savePaperMap(map);
        return paper.id;
    }

    computePaperStats(paper) {
        const getQScore = (q) => {
            if (!q) return 0;
            if (q.type === 'material') {
                const subs = Array.isArray(q.subQuestions) ? q.subQuestions : [];
                return subs.reduce((s, it) => s + (Number(it?.score) || 0), 0);
            }
            return Number(q.score) || 0;
        };
        const getQCount = (q) => {
            if (!q) return 0;
            if (q.type === 'material') {
                const subs = Array.isArray(q.subQuestions) ? q.subQuestions : [];
                return subs.length || 0;
            }
            return 1;
        };
        const qs = Array.isArray(paper?.questions) ? paper.questions : [];
        const questionCount = qs.reduce((s, q) => s + getQCount(q), 0);
        const totalScore = qs.reduce((s, q) => s + getQScore(q), 0);
        return {
            questionCount,
            totalScore: Math.round(totalScore * 10) / 10
        };
    }

    syncItemFromPaper(itemId) {
        const idx = this.items.findIndex(x => String(x.id) === String(itemId));
        if (idx === -1) return;
        const item = this.items[idx];
        const pid = String(item.paperId || '').trim();
        if (!pid) return;
        const map = this.loadPaperMap();
        const paper = map[pid];
        if (!paper) return;
        const stats = this.computePaperStats(paper);
        this.items[idx] = {
            ...item,
            questionCount: stats.questionCount,
            totalScore: stats.totalScore,
            updatedAt: this.getToday()
        };
        this.persistAll();
        this.renderGroupTree();
        this.renderList();
    }

    applyHomeworkModeToPaperEditor(arg) {
        const modal = document.getElementById('paper-library-editor-modal');
        const titleEl = document.getElementById('paper-library-editor-title');
        const saveBtn = document.getElementById('paper-library-save');
        const publishBtn = document.getElementById('paper-library-publish');
        const grid = modal?.querySelector?.('.paper-library-editor-grid');
        if (!modal || !titleEl || !grid) return;

        const isDraft = arg && typeof arg === 'object' && String(arg.draftPaperId || '').trim();
        if (isDraft) {
            const draftPaperId = String(arg.draftPaperId || '').trim();
            const draftGroupId = Number.isFinite(Number(arg.draftGroupId)) ? Number(arg.draftGroupId) : 0;
            modal.dataset.hwDraftPaperId = draftPaperId;
            modal.dataset.hwDraftGroupId = String(draftGroupId);
            modal.dataset.hwDraftName = String(arg.draftName || '新建作业');
            modal.dataset.hwDraftDesc = String(arg.draftDesc || '');
            modal.dataset.hwActiveItemId = '';
        } else {
            modal.dataset.hwActiveItemId = String(arg || '');
            delete modal.dataset.hwDraftPaperId;
            delete modal.dataset.hwDraftGroupId;
            delete modal.dataset.hwDraftName;
            delete modal.dataset.hwDraftDesc;
        }

        modal.classList.add('hw-mode');

        if (!modal.dataset.hwRestoreTitle) modal.dataset.hwRestoreTitle = titleEl.textContent || '';
        if (!modal.dataset.hwRestorePublish) modal.dataset.hwRestorePublish = publishBtn?.textContent || '';

        const getActive = () => {
            const activeId = String(modal.dataset.hwActiveItemId || '').trim();
            if (activeId) {
                const idx = this.items.findIndex(x => String(x.id) === activeId);
                if (idx !== -1) return { kind: 'item', activeId, idx, item: this.items[idx] };
            }
            const draftPaperId = String(modal.dataset.hwDraftPaperId || '').trim();
            if (draftPaperId) {
                return {
                    kind: 'draft',
                    activeId: '',
                    idx: -1,
                    item: null,
                    draft: {
                        paperId: draftPaperId,
                        groupId: Number(modal.dataset.hwDraftGroupId || 0) || 0,
                        name: String(modal.dataset.hwDraftName || '新建作业'),
                        description: String(modal.dataset.hwDraftDesc || '')
                    }
                };
            }
            return { kind: 'none', activeId: '', idx: -1, item: null, draft: null };
        };

        const a0 = getActive();
        if (a0.kind === 'none') return;

        const displayName = a0.kind === 'item' ? String(a0.item?.name || '新建作业') : String(a0.draft?.name || '新建作业');
        titleEl.textContent = `${displayName}（常规作业）`;
        if (publishBtn) publishBtn.textContent = '发布作业';

        let side = document.getElementById('hw-paper-settings');
        if (!side) {
            side = document.createElement('div');
            side.id = 'hw-paper-settings';
            side.className = 'paper-library-side hw-settings-card';
            side.innerHTML = `
                <div class="hw-settings-tabs" style="margin-bottom:12px;">
                    <div class="hw-settings-tab">作业设置</div>
                </div>
                <div class="form-group">
                    <label>作业名称 <span class="required">*</span></label>
                    <input type="text" class="form-input" id="hw-paper-name">
                </div>
                <div class="form-group">
                    <label>作业说明</label>
                    <textarea class="form-input" id="hw-paper-desc" style="min-height:220px;resize:vertical;"></textarea>
                </div>
            `;
            grid.appendChild(side);
        }

        const nameInput = side.querySelector('#hw-paper-name');
        const descInput = side.querySelector('#hw-paper-desc');
        if (nameInput) nameInput.value = a0.kind === 'item' ? String(a0.item?.name || '') : String(a0.draft?.name || '');
        if (descInput) descInput.value = a0.kind === 'item' ? String(a0.item?.description || '') : String(a0.draft?.description || '');

        const ensurePaperName = (name, paperId) => {
            const pid = String(paperId || '').trim();
            if (!pid) return;
            const map = this.loadPaperMap();
            if (!map[pid]) return;
            map[pid] = { ...map[pid], name: String(name || '').trim() || '新建作业' };
            this.savePaperMap(map);
        };

        const materializeDraftIfNeeded = () => {
            const a = getActive();
            if (a.kind !== 'draft') return a;
            const pid = String(a.draft?.paperId || '').trim();
            if (!pid) return a;
            const name = String(nameInput?.value || '').trim() || '新建作业';
            const description = String(descInput?.value || '');
            const groupId = Number.isFinite(Number(a.draft?.groupId)) ? Number(a.draft.groupId) : 0;
            const map = this.loadPaperMap();
            const paper = map[pid];
            const stats = paper ? this.computePaperStats(paper) : { questionCount: 0, totalScore: 100 };
            const hwId = `hw-${Date.now()}`;
            this.items.unshift({
                id: hwId,
                groupId,
                name,
                description,
                questionCount: stats.questionCount,
                totalScore: stats.totalScore || 100,
                refCount: 0,
                updatedAt: this.getToday(),
                creator: 'admin',
                paperId: pid
            });
            modal.dataset.hwActiveItemId = hwId;
            delete modal.dataset.hwDraftPaperId;
            delete modal.dataset.hwDraftGroupId;
            delete modal.dataset.hwDraftName;
            delete modal.dataset.hwDraftDesc;
            this.persistAll();
            this.renderGroupTree(this.groupSearchInput?.value || '');
            this.renderList();
            return { kind: 'item', activeId: hwId, idx: 0, item: this.items[0] };
        };

        if (nameInput && !nameInput.dataset.bound) {
            nameInput.dataset.bound = '1';
            nameInput.addEventListener('input', () => {
                const a = getActive();
                const v = String(nameInput.value || '').trim();
                const nextName = v || '新建作业';
                titleEl.textContent = `${nextName}（常规作业）`;
                if (a.kind === 'item' && a.item) {
                    this.items[a.idx] = { ...this.items[a.idx], name: nextName };
                    this.persistAll();
                    ensurePaperName(nextName, this.items[a.idx].paperId);
                    if (this._searchTimer) window.clearTimeout(this._searchTimer);
                    this._searchTimer = window.setTimeout(() => this.renderList(), 120);
                    return;
                }
                if (a.kind === 'draft') {
                    modal.dataset.hwDraftName = nextName;
                    ensurePaperName(nextName, a.draft?.paperId);
                }
            });
        }

        if (descInput && !descInput.dataset.bound) {
            descInput.dataset.bound = '1';
            descInput.addEventListener('input', () => {
                const a = getActive();
                const v = String(descInput.value || '');
                if (a.kind === 'item' && a.item) {
                    this.items[a.idx] = { ...this.items[a.idx], description: v };
                    this.persistAll();
                    return;
                }
                if (a.kind === 'draft') modal.dataset.hwDraftDesc = v;
            });
        }

        const afterPersist = () => {
            window.setTimeout(() => {
                const a = materializeDraftIfNeeded();
                if (a.kind !== 'item' || !a.item) return;
                ensurePaperName(a.item.name, a.item.paperId);
                this.syncItemFromPaper(a.activeId);
            }, 80);
        };

        if (saveBtn && !saveBtn.dataset.hwBound) {
            saveBtn.dataset.hwBound = '1';
            saveBtn.addEventListener('click', afterPersist);
        }
        if (publishBtn && !publishBtn.dataset.hwBound) {
            publishBtn.dataset.hwBound = '1';
            publishBtn.addEventListener('click', afterPersist);
        }

        if (!modal.dataset.hwCloseBound) {
            modal.dataset.hwCloseBound = '1';
            modal.addEventListener('click', (e) => {
                const closeBtn = e.target.closest?.('[data-close-paper-library-editor]');
                if (!closeBtn) return;
                window.setTimeout(() => {
                    const draftPid = String(modal.dataset.hwDraftPaperId || '').trim();
                    const activeId = String(modal.dataset.hwActiveItemId || '').trim();
                    if (draftPid && !activeId) {
                        const map = this.loadPaperMap();
                        if (map && map[draftPid]) {
                            delete map[draftPid];
                            this.savePaperMap(map);
                        }
                    }
                    delete modal.dataset.hwDraftPaperId;
                    delete modal.dataset.hwDraftGroupId;
                    delete modal.dataset.hwDraftName;
                    delete modal.dataset.hwDraftDesc;
                    modal.dataset.hwActiveItemId = '';

                    modal.classList.remove('hw-mode');
                    const restoreTitle = modal.dataset.hwRestoreTitle || '';
                    const restorePublish = modal.dataset.hwRestorePublish || '';
                    if (titleEl) titleEl.textContent = restoreTitle;
                    if (publishBtn) publishBtn.textContent = restorePublish;
                    if (activeId) this.syncItemFromPaper(activeId);
                }, 0);
            });
        }
    }

    openHomeworkEditor(mode, id) {
        const m = mode === 'edit' ? 'edit' : 'create';
        if (m === 'create') {
            const gid = Number.isFinite(Number(this.currentGroup)) ? Number(this.currentGroup) : Number(this.ALL_GROUP_ID);
            const groupId = Number.isFinite(Number(gid)) ? Number(gid) : Number(this.ALL_GROUP_ID);
            // 传递 folderId，保证“在某个文件夹内新建作业”能落到后端并在刷新后保持位置。
            const folderId = this.currentFolderId ? String(this.currentFolderId) : '';
            window.location.href = `homework-editor.html?${new URLSearchParams({ mode: 'create', groupId: String(groupId), folderId }).toString()}`;
            return;
        }
        const hid = String(id || '').trim();
        if (!hid) return;
        window.location.href = `homework-editor.html?${new URLSearchParams({ mode: 'edit', homeworkId: hid }).toString()}`;
    }

    openCreateModal() {
        this.openEditModal('create', '');
    }

    openEditModal(mode, id) {
        if (!this.editModal || !this.editNameInput || !this.editTitleEl) return;
        this.pendingEditMode = mode === 'edit' ? 'edit' : (mode === 'copy' ? 'copy' : 'create');
        this.pendingEditId = String(id || '');
        const item = this.items.find(x => String(x.id) === this.pendingEditId) || null;
        this.editTitleEl.textContent = this.pendingEditMode === 'edit'
            ? '编辑作业'
            : (this.pendingEditMode === 'copy' ? '复制作业' : '新增作业');
        this.editNameInput.value = item ? String(item.name || '') : '';
        if (this.editQuestionCountInput) this.editQuestionCountInput.value = item ? String(Number(item.questionCount) || 0) : '';
        if (this.editTotalScoreInput) this.editTotalScoreInput.value = item ? String(Number(item.totalScore) || 0) : '';
        this.editModal.classList.remove('hidden');
        setTimeout(() => this.editNameInput.focus(), 0);
    }

    closeEditModal() {
        this.editModal?.classList.add('hidden');
        this.pendingEditId = '';
    }

    confirmEditModal() {
        const name = String(this.editNameInput?.value || '').trim();
        if (!name) {
            this.toast('请填写作业名称', 'warning');
            return;
        }
        const questionCount = Number(this.editQuestionCountInput?.value || 0) || 0;
        const totalScore = Number(this.editTotalScoreInput?.value || 0) || 0;
        const today = this.getToday();
        const gid = Number.isFinite(Number(this.currentGroup)) ? Number(this.currentGroup) : Number(this.ALL_GROUP_ID);

        if (this.pendingEditMode === 'edit') {
            const idx = this.items.findIndex(x => String(x.id) === String(this.pendingEditId));
            if (idx !== -1) {
                this.items[idx] = { ...this.items[idx], name, questionCount, totalScore, updatedAt: today };
            }
        } else {
            const from = this.pendingEditMode === 'copy'
                ? (this.items.find(x => String(x.id) === String(this.pendingEditId)) || null)
                : null;
            const id = `hw-${Date.now()}`;
            this.items.unshift({
                id,
                groupId: from ? Number(from.groupId) : gid,
                name,
                questionCount: from ? (Number(from.questionCount) || questionCount) : questionCount,
                totalScore: from ? (Number(from.totalScore) || totalScore) : totalScore,
                refCount: from ? (Number(from.refCount) || 0) : 0,
                updatedAt: today,
                creator: from ? (from.creator || 'Admin') : 'Admin'
            });
        }
        this.persistAll();
        this.closeEditModal();
        this.renderGroupTree();
        this.renderList();
        this.toast('已保存', 'success');
    }

    copyItem(id) {
        const item = this.items.find(x => String(x.id) === String(id));
        if (!item) return;
        this.openEditModal('copy', id);
        if (this.editNameInput) this.editNameInput.value = `${String(item.name || '').trim()}（副本）`;
    }

    async deleteItem(id) {
        const item = this.items.find(x => String(x.id) === String(id));
        if (!item) return;
        const ok = await (window.UiDialog?.confirm ? window.UiDialog.confirm(`确认删除「${String(item.name || '')}」？`) : Promise.resolve(false));
        if (!ok) return;
        // 后端可用时优先删除后端数据，保证刷新验收不回滚
        if (this.backendReady) {
            try {
                await this.apiRequest(`/api/homeworks/${encodeURIComponent(String(id))}`, { method: 'DELETE' });
                await this.loadHomeworksFromBackend();
                this.persistAll();
                this.renderGroupTree();
                this.renderList();
                this.toast('已删除', 'success');
                return;
            } catch {
            }
        }
        this.items = this.items.filter(x => String(x.id) !== String(id));
        this.persistAll();
        this.renderGroupTree();
        this.renderList();
        this.toast('已删除', 'success');
    }

    openMoveModal(id, action = 'move') {
        const item = this.items.find(x => String(x.id) === String(id));
        if (!item || !this.moveModal || !this.moveTree) return;
        this.pendingMoveAction = action === 'copy' ? 'copy' : 'move';
        this.pendingMoveId = String(id);
        this.pendingMoveTargetGroupId = Number(item.groupId) || 0;
        this.pendingMoveTargetFolderId = item.folderId == null ? null : String(item.folderId || '');
        this.pendingMoveQuery = '';
        if (this.moveSearchInput) this.moveSearchInput.value = '';
        if (this.moveResults) this.moveResults.classList.add('hidden');
        const titleEl = document.getElementById('hw-move-modal-title');
        const moveTitle = document.getElementById('hw-move-title');
        if (moveTitle) moveTitle.textContent = String(item.name || '');
        if (titleEl) titleEl.textContent = this.pendingMoveAction === 'copy' ? '复制作业' : '移动作业';
        if (this.moveConfirmBtn) this.moveConfirmBtn.textContent = this.pendingMoveAction === 'copy' ? '复制' : '移动';
        if (this.moveHint) this.moveHint.textContent = this.pendingMoveAction === 'copy'
            ? `将「${String(item.name || '')}」复制到：`
            : `将「${String(item.name || '')}」移动到：`;
        this.expandMovePathTo(this.pendingMoveTargetGroupId);
        this.renderMoveTree();
        this.renderMovePath();
        this.renderMoveFolderTree();
        this.renderMoveFolderPath();
        this.renderMoveSearchResults();
        this.moveModal.classList.remove('hidden');
    }

    closeMoveModal() {
        this.moveModal?.classList.add('hidden');
        this.pendingMoveId = '';
        this.pendingMoveQuery = '';
    }

    expandMovePathTo(groupId) {
        const path = this.findGroupPathById(groupId);
        if (!path || !path.length) return;
        path.forEach(n => {
            if (!n || n.id == null) return;
            this.expandedNodes.add(`move:${n.id}`);
        });
    }

    renderMovePath() {
        if (!this.movePath) return;
        const text = this.getGroupPathText(this.pendingMoveTargetGroupId);
        this.movePath.textContent = text ? `目录路径：${text}` : '';
    }

    renderMoveFolderPath() {
        if (!this.moveFolderPath) return;
        const fid = this.pendingMoveTargetFolderId == null ? null : String(this.pendingMoveTargetFolderId || '');
        if (!fid) {
            this.moveFolderPath.textContent = '文件夹路径：根目录';
            return;
        }
        const path = this.getFolderPath(fid);
        const text = path.map(f => String(f.name || '')).filter(Boolean).join(' / ');
        this.moveFolderPath.textContent = `文件夹路径：${text || '根目录'}`;
    }

    getAllGroupsWithPath() {
        const out = [];
        const walk = (nodes, path) => {
            (nodes || []).forEach(n => {
                const next = path.concat([n]);
                out.push({ id: Number(n.id), name: String(n.name || ''), path: next });
                if (n.children && n.children.length) walk(n.children, next);
            });
        };
        walk(this.groups, []);
        return out.filter(x => Number.isFinite(x.id) && x.id >= 0);
    }

    renderMoveSearchResults() {
        if (!this.moveResults || !this.moveSearchInput) return;
        const q = String(this.pendingMoveQuery || '').trim().toLowerCase();
        if (!q) {
            this.moveResults.classList.add('hidden');
            this.moveResults.innerHTML = '';
            return;
        }
        const list = this.getAllGroupsWithPath()
            .filter(x => x.name.toLowerCase().includes(q) || x.path.some(p => String(p.name || '').toLowerCase().includes(q)))
            .slice(0, 50);
        if (!list.length) {
            this.moveResults.classList.remove('hidden');
            this.moveResults.innerHTML = '<div class="cascading-empty" style="padding:10px 12px">无匹配目录</div>';
            return;
        }
        this.moveResults.classList.remove('hidden');
        this.moveResults.innerHTML = `
            <div style="padding:6px 10px;color:rgba(17,17,17,.58);font-size:12px;">搜索结果（点击定位）</div>
            ${list.map(x => {
                const pathText = x.path.map(p => String(p.name || '')).filter(Boolean).join(' / ');
                const active = Number(this.pendingMoveTargetGroupId) === Number(x.id) ? ' style="background:rgba(108,93,211,.10);"' : '';
                return `<div class="cascading-item" data-hw-move-pick="${x.id}"${active}>${this.escapeHtml(pathText)}</div>`;
            }).join('')}
        `;
        Array.from(this.moveResults.querySelectorAll('[data-hw-move-pick]')).forEach(el => {
            el.addEventListener('click', (e) => {
                e.stopPropagation();
                const id = Number(el.getAttribute('data-hw-move-pick'));
                if (!Number.isFinite(id) || id < 0) return;
                this.pendingMoveTargetGroupId = id;
                this.expandMovePathTo(id);
                this.renderMoveTree();
                this.renderMovePath();
            });
        });
    }

    renderMoveTree() {
        if (!this.moveTree) return;
        const selected = Number(this.pendingMoveTargetGroupId);
        const renderNode = (nodes, level = 0) => {
            const wrap = document.createElement('div');
            wrap.className = level > 0 ? 'tree-group' : '';
            (nodes || []).forEach(node => {
                const row = document.createElement('div');
                row.className = `tree-item ${Number(node.id) === selected ? 'active' : ''}`;
                row.style.paddingLeft = `${12 + level * 16}px`;
                const hasChildren = Array.isArray(node.children) && node.children.length > 0;
                const isExpanded = this.expandedNodes.has(`move:${node.id}`);
                const rotateStyle = isExpanded ? 'transform: rotate(90deg)' : '';
                const expandIcon = hasChildren
                    ? `<i class="ri-arrow-right-s-line expand-icon" style="${rotateStyle}"></i>`
                    : '<i class="ri-record-circle-line" style="font-size:12px;opacity:0.5"></i>';
                row.innerHTML = `${expandIcon}<span class="tree-text">${this.escapeHtml(node.name || '')}</span>`;
                row.onclick = (e) => {
                    e.stopPropagation();
                    if (hasChildren) {
                        const k = `move:${node.id}`;
                        if (this.expandedNodes.has(k)) this.expandedNodes.delete(k);
                        else this.expandedNodes.add(k);
                        this.renderMoveTree();
                    }
                    this.pendingMoveTargetGroupId = Number(node.id);
                    // 切换目标分组后，默认落在根目录，避免跨分组时残留无效 folderId
                    this.pendingMoveTargetFolderId = null;
                    this.renderMoveTree();
                    this.renderMovePath();
                    this.renderMoveFolderTree();
                    this.renderMoveFolderPath();
                };
                wrap.appendChild(row);
                if (hasChildren) {
                    const children = renderNode(node.children, level + 1);
                    children.style.display = isExpanded ? 'block' : 'none';
                    wrap.appendChild(children);
                }
            });
            return wrap;
        };
        this.moveTree.innerHTML = '';
        this.moveTree.appendChild(renderNode(this.groups));
    }

    renderMoveFolderTree() {
        if (!this.moveFolderTree) return;
        const gid = Number(this.pendingMoveTargetGroupId);
        const selected = this.pendingMoveTargetFolderId == null ? null : String(this.pendingMoveTargetFolderId || '');
        const renderNode = (parentId, level) => {
            const folders = this.getFolders(gid, parentId);
            return folders.map(f => {
                const active = selected && String(f.id || '') === selected ? 'active' : '';
                const pad = 8 + level * 16;
                return `
                    <div class="qb-folder-pick ${active}" data-hw-move-folder-pick="${this.escapeJsSingleQuote(String(f.id || ''))}" style="padding-left:${pad}px;">
                        <i class="ri-folder-3-line" style="opacity:.7"></i>
                        <span>${this.escapeHtml(String(f.name || ''))}</span>
                    </div>
                    ${renderNode(String(f.id || ''), level + 1)}
                `;
            }).join('');
        };
        const rootActive = this.pendingMoveTargetFolderId == null ? 'active' : '';
        this.moveFolderTree.innerHTML = `
            <div class="qb-folder-pick ${rootActive}" data-hw-move-folder-pick="__root__" style="padding-left:8px;">
                <i class="ri-folder-line" style="opacity:.7"></i>
                <span>根目录</span>
            </div>
            ${renderNode(null, 1)}
        `;
        Array.from(this.moveFolderTree.querySelectorAll('[data-hw-move-folder-pick]')).forEach(el => {
            el.addEventListener('click', (e) => {
                e.preventDefault();
                e.stopPropagation();
                const fid = String(el.getAttribute('data-hw-move-folder-pick') || '');
                this.pendingMoveTargetFolderId = fid === '__root__' ? null : fid;
                this.renderMoveFolderTree();
                this.renderMoveFolderPath();
            });
        });
    }

    confirmMoveModal() {
        const id = this.pendingMoveId;
        const idx = this.items.findIndex(x => String(x.id) === String(id));
        if (idx === -1) return;
        const target = Number(this.pendingMoveTargetGroupId);
        if (!Number.isFinite(target) || target < 0) {
            this.toast('请选择目标目录', 'warning');
            return;
        }
        const folderId = this.pendingMoveTargetFolderId == null ? null : String(this.pendingMoveTargetFolderId || '');
        const today = this.getToday();
        const cur = this.items[idx];
        if (this.pendingMoveAction === 'copy') {
            const newId = `hw-${Date.now()}`;
            const name = `${String(cur.name || '').trim() || '新建作业'}（副本）`;
            const map = this.loadPaperMap();
            let newPaperId = '';
            const fromPaperId = String(cur.paperId || '').trim();
            if (fromPaperId && map[fromPaperId]) {
                const cloned = JSON.parse(JSON.stringify(map[fromPaperId]));
                newPaperId = `paper-${Date.now()}-${Math.floor(Math.random() * 9000 + 1000)}`;
                cloned.id = newPaperId;
                cloned.name = name;
                cloned.status = 'draft';
                map[newPaperId] = cloned;
                this.savePaperMap(map);
            }
            const stats = newPaperId && map[newPaperId] ? this.computePaperStats(map[newPaperId]) : { questionCount: Number(cur.questionCount) || 0, totalScore: Number(cur.totalScore) || 0 };
            this.items.unshift({
                ...cur,
                id: newId,
                name,
                groupId: target,
                folderId: folderId,
                refCount: 0,
                updatedAt: today,
                paperId: newPaperId || ''
            });
            this.items[0] = { ...this.items[0], questionCount: stats.questionCount, totalScore: stats.totalScore };
            this.persistAll();
            this.closeMoveModal();
            this.renderGroupTree(this.groupSearchInput?.value || '');
            this.renderList();
            this.toast('已复制', 'success');
            // 后端可用时同步创建一份副本，保证刷新后仍存在
            if (this.backendReady) {
                try {
                    const paper = newPaperId && map[newPaperId] ? map[newPaperId] : null;
                    await this.apiRequest('/api/homeworks/upsert', {
                        method: 'POST',
                        body: JSON.stringify({
                            id: newId,
                            name,
                            description: cur.description || '',
                            status: 'draft',
                            groupId: target,
                            folderId: folderId,
                            createdBy: cur.creator || 'admin',
                            graderIds: Array.isArray(cur.graderIds) ? cur.graderIds : [],
                            paper: paper
                        })
                    });
                    await this.loadHomeworksFromBackend();
                    this.persistAll();
                    this.renderGroupTree(this.groupSearchInput?.value || '');
                    this.renderList();
                } catch {
                }
            }
            return;
        }
        this.items[idx] = { ...cur, groupId: target, folderId: folderId, updatedAt: today };
        this.persistAll();
        this.closeMoveModal();
        this.renderGroupTree(this.groupSearchInput?.value || '');
        this.renderList();
        this.toast('已移动', 'success');
        // 后端可用时同步移动，保证刷新验收不回滚
        if (this.backendReady) {
            this.apiRequest('/api/homeworks/move', {
                method: 'POST',
                body: JSON.stringify({ ids: [String(id)], groupId: target, folderId: folderId })
            }).then(() => this.loadHomeworksFromBackend())
                .then(() => {
                    this.persistAll();
                    this.renderGroupTree(this.groupSearchInput?.value || '');
                    this.renderList();
                })
                .catch(() => {});
        }
    }
}

document.addEventListener('DOMContentLoaded', () => {
    window.HomeworkLibraryManager = new HomeworkLibraryManager();
    window.HomeworkLibraryManager?.init?.();
});
