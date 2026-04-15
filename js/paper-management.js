(() => {
    class PaperManagementManager {
        constructor() {
            this.view = document.getElementById('view-paper-management');
            this.treeContainer = document.getElementById('paper-group-tree');
            this.groupAddBtn = document.getElementById('paper-group-add');
            this.groupSearchInput = document.getElementById('paper-group-search-input');
            this.explorerBar = document.getElementById('paper-explorer-bar');
            this.listBody = document.getElementById('paper-list-body');
            this.searchInput = document.getElementById('paper-search-input');
            this.searchBtn = document.getElementById('paper-search-btn');
            this.detailPanel = document.getElementById('paper-detail-panel');
            this.detailTitleEl = document.getElementById('paper-detail-title');
            this.detailMetaEl = document.getElementById('paper-detail-meta');
            this.detailKpiParticipantsEl = document.getElementById('paper-detail-kpi-participants');
            this.detailKpiAvgScoreEl = document.getElementById('paper-detail-kpi-avgscore');
            this.detailDistEl = document.getElementById('paper-detail-dist');
            this.detailExtraEl = document.getElementById('paper-detail-extra');

            this.moveModal = document.getElementById('paper-move-modal');
            this.moveModalTitleEl = document.getElementById('paper-move-modal-title');
            this.movePathEl = document.getElementById('paper-move-path');
            this.moveTreeEl = document.getElementById('paper-move-tree');
            this.moveFolderPathEl = document.getElementById('paper-move-folder-path');
            this.moveFolderTreeEl = document.getElementById('paper-move-folder-tree');
            this.moveConfirmBtn = document.getElementById('paper-move-confirm');

            this.ALL_GROUP_ID = 999999;
            this.UNGROUPED_GROUP_ID = 0;
            this.ALL_GROUP_NAME = '全部';
            this.UNGROUPED_GROUP_NAME = '未分组';

            this.STORAGE_STATE = 'paperMgmtState:v1';
            this.STORAGE_GROUPS = 'paperMgmtGroups:v1';
            this.STORAGE_FOLDERS = 'paperMgmtFolders:v1';

            // 表头漏斗筛选：列内多选 OR，跨列 AND（符合需求文档 3.5）
            this.COLUMN_FILTER_STORE = 'paperColumnFilters:v1';
            const cf = this.loadJson(this.COLUMN_FILTER_STORE, { status: [], type: [] }) || { status: [], type: [] };
            this.columnFilterSets = {
                status: new Set(Array.isArray(cf?.status) ? cf.status.map(String) : []),
                type: new Set(Array.isArray(cf?.type) ? cf.type.map(String) : [])
            };
            this._thFilterPopover = null;

            // 后端对接：
            // - /api/papers：试卷库列表/详情/保存/删除
            // - /api/library：分组树/文件夹（type=paper）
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

            this.groups = this.loadJson(this.STORAGE_GROUPS, null) || [];
            this.folders = this.loadJson(this.STORAGE_FOLDERS, null) || [];
            this.items = [];

            this.currentGroup = this.ALL_GROUP_ID;
            this.currentFolderId = null;
            this.keyword = '';
            this.expandedNodes = new Set();
            this.groupMenuEl = null;
            this.inited = false;

            this.pendingMoveAction = '';
            this.pendingMoveIds = [];
            this.pendingMoveGroupId = this.UNGROUPED_GROUP_ID;
            this.pendingMoveFolderId = null;

            this.currentDetailId = '';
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
            try { sessionStorage.setItem(key, JSON.stringify(value)); } catch { }
        }

        escapeHtml(s) {
            return String(s == null ? '' : s)
                .replace(/&/g, '&amp;')
                .replace(/</g, '&lt;')
                .replace(/>/g, '&gt;')
                .replace(/"/g, '&quot;')
                .replace(/'/g, '&#039;');
        }

        // 兼容将字符串写入 data-* 属性（单引号包裹）
        escapeJsSingleQuote(s) {
            return String(s == null ? '' : s).replace(/\\/g, '\\\\').replace(/'/g, "\\'");
        }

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

        persistState() {
            // 数据源优先以后端为准：后端可用时仅保存 UI 状态
            if (!this.libraryBackendReady) {
                this.saveJson(this.STORAGE_GROUPS, this.groups || []);
                this.saveJson(this.STORAGE_FOLDERS, this.folders || []);
            }
            this.saveJson(this.STORAGE_STATE, {
                currentGroup: this.currentGroup,
                currentFolderId: this.currentFolderId,
                keyword: this.keyword
            });
        }

        loadState() {
            const st = this.loadJson(this.STORAGE_STATE, {});
            if (st && typeof st === 'object') {
                if (st.currentGroup != null) this.currentGroup = Number(st.currentGroup) || this.ALL_GROUP_ID;
                if (Object.prototype.hasOwnProperty.call(st, 'currentFolderId')) {
                    this.currentFolderId = st.currentFolderId == null ? null : String(st.currentFolderId || '');
                }
                if (st.keyword != null) this.keyword = String(st.keyword || '');
            }
            if (this.searchInput) this.searchInput.value = this.keyword;
        }

        async refreshLibraryFromBackend() {
            const [groups, folders] = await Promise.all([
                this.apiRequest('/api/library/groups?type=paper'),
                this.apiRequest('/api/library/folders?type=paper')
            ]);
            if (Array.isArray(groups) && groups.length) {
                this.groups = groups;
                this.libraryBackendReady = true;
                // 兼容旧逻辑：同步一份到 sessionStorage，避免刷新前后 UI 不一致
                this.saveJson(this.STORAGE_GROUPS, this.groups);
            }
            if (Array.isArray(folders)) {
                this.folders = folders;
                this.libraryBackendReady = true;
                this.saveJson(this.STORAGE_FOLDERS, this.folders);
            }
        }

        async loadPapersFromBackend() {
            const gid = Number.isFinite(Number(this.currentGroup)) ? Number(this.currentGroup) : this.ALL_GROUP_ID;
            const fid = this.currentFolderId == null ? null : String(this.currentFolderId || '');
            const params = new URLSearchParams();
            // 筛选范围对齐（需求文档 3.4/3.5）：列表筛选仅对“当前分组/当前文件夹视图”生效
            params.set('groupId', String(gid));
            if (fid) params.set('folderId', fid);
            const list = await this.apiRequest(`/api/papers?${params.toString()}`);
            if (Array.isArray(list)) {
                this.items = list.map(x => ({ ...x }));
                this.backendReady = true;
            }
        }

        ensureAllRoot() {
            const roots = Array.isArray(this.groups) ? this.groups : [];
            const hasAll = roots.some(n => Number(n?.id) === this.ALL_GROUP_ID);
            if (hasAll) return;
            this.groups = [{ id: this.ALL_GROUP_ID, name: this.ALL_GROUP_NAME, children: [] }];
        }

        findGroupById(id, nodes = this.groups) {
            const nid = Number(id);
            const stack = Array.isArray(nodes) ? nodes.slice() : [];
            while (stack.length) {
                const n = stack.shift();
                if (!n) continue;
                if (Number(n.id) === nid) return n;
                const children = Array.isArray(n.children) ? n.children : [];
                children.forEach(c => stack.push(c));
            }
            return null;
        }

        findGroupWithContainer(id) {
            const nid = Number(id);
            const walk = (nodes) => {
                if (!Array.isArray(nodes)) return null;
                for (const n of nodes) {
                    if (!n) continue;
                    if (Number(n.id) === nid) return { node: n, container: nodes };
                    const hit = walk(Array.isArray(n.children) ? n.children : []);
                    if (hit) return hit;
                }
                return null;
            };
            return walk(Array.isArray(this.groups) ? this.groups : []);
        }

        getDescendantGroupIds(node) {
            const out = [];
            const stack = [node];
            while (stack.length) {
                const n = stack.pop();
                if (!n) continue;
                const id = Number(n.id);
                if (Number.isFinite(id)) out.push(id);
                const kids = Array.isArray(n.children) ? n.children : [];
                kids.forEach(k => stack.push(k));
            }
            return out;
        }

        getCurrentGroupIdForParent() {
            const cur = Number(this.currentGroup);
            if (!Number.isFinite(cur)) return this.ALL_GROUP_ID;
            if (cur === this.ALL_GROUP_ID || cur === this.UNGROUPED_GROUP_ID) return this.ALL_GROUP_ID;
            return cur;
        }

        async uiPrompt(title, defaultValue) {
            if (window.UiDialog?.prompt) {
                const v = await window.UiDialog.prompt(title, { defaultValue: String(defaultValue || '') });
                return v;
            }
            return window.prompt(title, String(defaultValue || ''));
        }

        async uiConfirm(message) {
            if (window.UiDialog?.confirm) return window.UiDialog.confirm(message);
            return Promise.resolve(window.confirm(message));
        }

        toast(msg, type) {
            if (window.UiDialog?.toast) {
                window.UiDialog.toast(String(msg || ''), { type: type || 'info' });
                return;
            }
            alert(String(msg || ''));
        }

        openMoveModal(action, ids) {
            const act = String(action || '').trim();
            const list = Array.isArray(ids) ? ids.map(String).filter(Boolean) : [];
            if (!this.moveModal || !list.length) return;
            this.pendingMoveAction = act === 'copy' ? 'copy' : 'move';
            this.pendingMoveIds = list;

            const curGid = Number(this.currentGroup);
            const defaultGid = Number.isFinite(curGid) && curGid !== this.ALL_GROUP_ID ? curGid : this.UNGROUPED_GROUP_ID;
            this.pendingMoveGroupId = defaultGid;
            this.pendingMoveFolderId = (defaultGid === this.UNGROUPED_GROUP_ID) ? null : (this.currentFolderId == null ? null : String(this.currentFolderId || ''));

            if (this.moveModalTitleEl) this.moveModalTitleEl.textContent = this.pendingMoveAction === 'copy' ? '复制试卷' : '移动试卷';
            this.renderMoveTrees();
            this.moveModal.classList.remove('hidden');
        }

        closeMoveModal() {
            if (!this.moveModal) return;
            this.moveModal.classList.add('hidden');
            this.pendingMoveAction = '';
            this.pendingMoveIds = [];
        }

        getGroupNameById(gid) {
            const id = Number(gid);
            if (id === this.UNGROUPED_GROUP_ID) return this.UNGROUPED_GROUP_NAME;
            if (id === this.ALL_GROUP_ID) return this.ALL_GROUP_NAME;
            return String(this.findGroupById(id)?.name || '');
        }

        getFolderById(id) {
            const fid = String(id || '');
            if (!fid) return null;
            return (this.folders || []).find(x => String(x?.id || '') === fid) || null;
        }

        getFolderPathText(folderId) {
            const fid = folderId == null ? '' : String(folderId || '');
            if (!fid) return '根目录';
            const map = new Map((this.folders || []).map(f => [String(f?.id || ''), f]));
            const parts = [];
            let cur = map.get(fid) || null;
            let guard = 0;
            while (cur && guard < 30) {
                parts.unshift(String(cur.name || ''));
                const pid = cur.parentId == null ? '' : String(cur.parentId || '');
                if (!pid) break;
                cur = map.get(pid) || null;
                guard += 1;
            }
            return parts.length ? parts.join(' / ') : '根目录';
        }

        updateMovePath() {
            const g = this.getGroupNameById(this.pendingMoveGroupId);
            if (this.movePathEl) this.movePathEl.textContent = g ? `分组：${g}` : '分组：';
            if (this.moveFolderPathEl) this.moveFolderPathEl.textContent = `文件夹：${this.getFolderPathText(this.pendingMoveFolderId)}`;
        }

        renderMoveTrees() {
            this.updateMovePath();
            this.renderMoveGroupTree();
            this.renderMoveFolderTree();
        }

        renderMoveGroupTree() {
            if (!this.moveTreeEl) return;
            this.ensureAllRoot();
            const rootNode = (() => {
                const roots = Array.isArray(this.groups) ? this.groups : [];
                const allRoot = roots.find(n => Number(n?.id) === Number(this.ALL_GROUP_ID)) || roots[0] || null;
                if (!allRoot) return { id: this.ALL_GROUP_ID, name: this.ALL_GROUP_NAME, children: [] };
                return allRoot;
            })();
            const rows = [];
            rows.push({ id: this.UNGROUPED_GROUP_ID, name: this.UNGROUPED_GROUP_NAME, level: 0 });
            const walk = (nodes, level) => {
                (nodes || []).forEach(n => {
                    const gid = Number(n?.id);
                    if (!Number.isFinite(gid)) return;
                    if (gid === this.ALL_GROUP_ID) return;
                    if (gid === this.UNGROUPED_GROUP_ID) return;
                    rows.push({ id: gid, name: String(n?.name || ''), level });
                    walk(Array.isArray(n.children) ? n.children : [], level + 1);
                });
            };
            walk(Array.isArray(rootNode.children) ? rootNode.children : [], 0);
            this.moveTreeEl.innerHTML = rows.map(r => {
                const active = Number(this.pendingMoveGroupId) === Number(r.id) ? 'background:rgba(99,102,241,.10);border-color:rgba(99,102,241,.25);' : '';
                const pad = 10 + r.level * 16;
                return `<button type="button" data-paper-move-gid="${this.escapeJsSingleQuote(String(r.id))}" style="display:block;width:100%;text-align:left;padding:10px ${pad}px;margin:6px 0;border:1px solid rgba(0,0,0,.08);border-radius:12px;background:#fff;${active}">${this.escapeHtml(r.name)}</button>`;
            }).join('');
            Array.from(this.moveTreeEl.querySelectorAll('[data-paper-move-gid]')).forEach(btn => {
                btn.addEventListener('click', () => {
                    const gid = Number(btn.getAttribute('data-paper-move-gid'));
                    if (!Number.isFinite(gid)) return;
                    this.pendingMoveGroupId = gid;
                    this.pendingMoveFolderId = null;
                    this.renderMoveTrees();
                });
            });
        }

        renderMoveFolderTree() {
            if (!this.moveFolderTreeEl) return;
            const gid = Number(this.pendingMoveGroupId);
            if (!Number.isFinite(gid) || gid === this.UNGROUPED_GROUP_ID) {
                this.moveFolderTreeEl.innerHTML = `<div style="padding:10px;color:rgba(17,17,17,.55);">未分组不支持文件夹。</div>`;
                return;
            }
            const all = (this.folders || []).filter(f => Number(f.groupId) === gid);
            const child = new Map();
            all.forEach(f => {
                const pid = f.parentId == null ? '' : String(f.parentId || '');
                const arr = child.get(pid) || [];
                arr.push(f);
                child.set(pid, arr);
            });
            const renderNode = (parentId, level) => {
                const kids = child.get(parentId) || [];
                kids.sort((a, b) => String(a?.name || '').localeCompare(String(b?.name || ''), 'zh-CN'));
                return kids.map(f => {
                    const fid = String(f?.id || '');
                    const active = (this.pendingMoveFolderId == null ? '' : String(this.pendingMoveFolderId || '')) === fid ? 'background:rgba(99,102,241,.10);border-color:rgba(99,102,241,.25);' : '';
                    const pad = 10 + level * 16;
                    const self = `<button type="button" data-paper-move-fid="${this.escapeJsSingleQuote(fid)}" style="display:block;width:100%;text-align:left;padding:10px ${pad}px;margin:6px 0;border:1px solid rgba(0,0,0,.08);border-radius:12px;background:#fff;${active}"><i class="ri-folder-3-line" style="opacity:.6;margin-right:6px;"></i>${this.escapeHtml(String(f?.name || ''))}</button>`;
                    const childrenHtml = renderNode(fid, level + 1);
                    return `${self}${childrenHtml}`;
                }).join('');
            };
            const rootActive = this.pendingMoveFolderId == null ? 'background:rgba(99,102,241,.10);border-color:rgba(99,102,241,.25);' : '';
            this.moveFolderTreeEl.innerHTML = `
                <button type="button" data-paper-move-fid="" style="display:block;width:100%;text-align:left;padding:10px 10px;margin:6px 0;border:1px solid rgba(0,0,0,.08);border-radius:12px;background:#fff;${rootActive}">根目录</button>
                ${renderNode('', 0)}
            `;
            Array.from(this.moveFolderTreeEl.querySelectorAll('[data-paper-move-fid]')).forEach(btn => {
                btn.addEventListener('click', () => {
                    const fid = String(btn.getAttribute('data-paper-move-fid') || '');
                    this.pendingMoveFolderId = fid ? fid : null;
                    this.updateMovePath();
                    this.renderMoveFolderTree();
                });
            });
        }

        ensureGroupMenu() {
            if (this.groupMenuEl) return this.groupMenuEl;
            const el = document.createElement('div');
            el.className = 'qb-group-menu hidden';
            el.id = 'paper-group-menu';
            document.body.appendChild(el);
            document.addEventListener('click', (e) => {
                if (!this.groupMenuEl || this.groupMenuEl.classList.contains('hidden')) return;
                const inside = e.target.closest?.('#paper-group-menu');
                const actionBtn = e.target.closest?.('#view-paper-management .tree-actions-btn');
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

        async upsertGroupToBackend(payload) {
            await this.apiRequest('/api/library/groups/upsert?type=paper', { method: 'POST', body: JSON.stringify(payload || {}) });
            this.libraryBackendReady = true;
        }

        async deleteGroupFromBackend(id) {
            await this.apiRequest(`/api/library/groups/${encodeURIComponent(String(id))}?type=paper`, { method: 'DELETE' });
            this.libraryBackendReady = true;
        }

        async upsertFolderToBackend(payload) {
            await this.apiRequest('/api/library/folders/upsert?type=paper', { method: 'POST', body: JSON.stringify(payload || {}) });
            this.libraryBackendReady = true;
        }

        async deleteFolderFromBackend(id) {
            await this.apiRequest(`/api/library/folders/${encodeURIComponent(String(id))}?type=paper`, { method: 'DELETE' });
            this.libraryBackendReady = true;
        }

        openGroupActionMenu(groupId, anchorEl) {
            const gid = Number(groupId);
            if (!Number.isFinite(gid) || gid < 0) return;
            const menu = this.ensureGroupMenu();
            menu.innerHTML = `
                <button class="qb-menu-item" type="button" data-act="add">新建子分组</button>
                <button class="qb-menu-item" type="button" data-act="rename">重命名</button>
                <button class="qb-menu-item danger" type="button" data-act="delete">删除</button>
            `;
            const rect = anchorEl.getBoundingClientRect();
            menu.style.left = `${Math.min(rect.left, window.innerWidth - 220)}px`;
            menu.style.top = `${rect.bottom + 6}px`;
            menu.classList.remove('hidden');
            Array.from(menu.querySelectorAll('[data-act]')).forEach(btn => {
                btn.addEventListener('click', async (e) => {
                    e.preventDefault();
                    e.stopPropagation();
                    const act = String(btn.getAttribute('data-act') || '');
                    this.closeGroupActionMenu();
                    if (act === 'add') await this.addChildGroup(gid);
                    if (act === 'rename') await this.renameGroup(gid);
                    if (act === 'delete') await this.deleteGroupNode(gid);
                });
            });
        }

        async addChildGroup(parentId) {
            const found = this.findGroupById(parentId);
            if (!found) return;
            const name = await this.uiPrompt('请输入子分组名称', '');
            const next = String(name || '').trim();
            if (!next) return;
            const norm = (s) => String(s || '').trim().toLowerCase();
            const siblings = Array.isArray(found.children) ? found.children : [];
            if (siblings.some(n => norm(n?.name) === norm(next))) {
                this.toast('同级分组下已存在同名分组', 'warning');
                return;
            }
            if (this.libraryBackendReady) {
                await this.upsertGroupToBackend({ id: null, name: next, parentId: Number(parentId) });
                await this.refreshLibraryFromBackend();
                this.expandedNodes.add(Number(parentId));
                this.renderGroupTree(this.groupSearchInput?.value || '');
                return;
            }
        }

        async renameGroup(id) {
            const gid = Number(id);
            if (!Number.isFinite(gid) || gid === this.UNGROUPED_GROUP_ID || gid === this.ALL_GROUP_ID) return;
            const found = this.findGroupWithContainer(gid);
            if (!found) return;
            const node = found.node;
            const name = await this.uiPrompt('请输入新的分组名称', node.name || '');
            const v = String(name || '').trim();
            if (!v) return;
            const norm = (s) => String(s || '').trim().toLowerCase();
            if ((found.container || []).some(n => Number(n?.id) !== gid && norm(n?.name) === norm(v))) {
                this.toast('同级分组下已存在同名分组', 'warning');
                return;
            }
            if (this.libraryBackendReady) {
                await this.upsertGroupToBackend({ id: gid, name: v, parentId: node.parentId == null ? this.ALL_GROUP_ID : Number(node.parentId) });
                await this.refreshLibraryFromBackend();
                this.renderGroupTree(this.groupSearchInput?.value || '');
                return;
            }
        }

        async deleteGroupNode(id) {
            const gid = Number(id);
            if (!Number.isFinite(gid) || gid === this.UNGROUPED_GROUP_ID || gid === this.ALL_GROUP_ID) return;
            const node = this.findGroupById(gid);
            if (!node) return;
            const ok = await this.uiConfirm(`确认删除分组「${String(node.name || '')}」？删除后试卷将移动到「未分组」。`);
            if (!ok) return;
            if (this.libraryBackendReady) {
                await this.deleteGroupFromBackend(gid);
                if (Number(this.currentGroup) === gid) this.currentGroup = this.UNGROUPED_GROUP_ID;
                this.currentFolderId = null;
                await Promise.allSettled([this.refreshLibraryFromBackend(), this.loadPapersFromBackend()]);
                this.persistState();
                this.renderGroupTree(this.groupSearchInput?.value || '');
                this.renderList();
                this.toast('已删除，试卷已移动到未分组', 'success');
                return;
            }
        }

        async addGroup() {
            const name = await this.uiPrompt('请输入分组名称', '');
            const next = String(name || '').trim();
            if (!next) return;
            const parentId = this.getCurrentGroupIdForParent();
            if (this.libraryBackendReady) {
                await this.upsertGroupToBackend({ id: null, name: next, parentId: Number(parentId) });
                await this.refreshLibraryFromBackend();
                this.expandedNodes.add(Number(parentId));
                this.renderGroupTree(this.groupSearchInput?.value || '');
                return;
            }
        }

        renderGroupTree(filter = '') {
            if (!this.treeContainer) return;
            this.ensureAllRoot();
            const rootNode = (() => {
                const roots = Array.isArray(this.groups) ? this.groups : [];
                const allRoot = roots.find(n => Number(n?.id) === Number(this.ALL_GROUP_ID)) || roots[0] || null;
                if (!allRoot) return { id: this.ALL_GROUP_ID, name: this.ALL_GROUP_NAME, children: [] };
                return allRoot;
            })();
            const q = String(filter || '').toLowerCase();
            this.treeContainer.innerHTML = '';
            const renderNode = (nodes, level = 0) => {
                const ul = document.createElement('div');
                ul.className = level > 0 ? 'tree-group' : '';
                (nodes || []).forEach(node => {
                    const name = String(node?.name || '');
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
                    const nid = Number(node.id);
                    const isProtected = Number.isFinite(nid) && (nid === this.UNGROUPED_GROUP_ID || nid === this.ALL_GROUP_ID);
                    const actionsHtml = isProtected ? '' : '<button class="tree-actions-btn" type="button" title="操作"><i class="ri-more-2-fill"></i></button>';
                    item.innerHTML = `
                        ${expandIcon}
                        <span class="tree-text">${this.escapeHtml(name)}</span>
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
                        if (hasChildren) {
                            if (this.expandedNodes.has(node.id)) this.expandedNodes.delete(node.id);
                            else this.expandedNodes.add(node.id);
                            this.renderGroupTree(filter);
                        }
                        this.currentGroup = Number.isFinite(Number(node.id)) ? Number(node.id) : this.ALL_GROUP_ID;
                        this.currentFolderId = null;
                        this.persistState();
                        this.loadPapersFromBackend().finally(() => this.renderList());
                        this.renderGroupTree(filter);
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

        getFolders(groupId, parentId) {
            const gid = Number(groupId);
            const pid = parentId == null ? null : String(parentId);
            return (this.folders || []).filter(f => Number(f.groupId) === gid && (f.parentId == null ? null : String(f.parentId)) === pid);
        }

        getFolderById(id) {
            const fid = String(id || '');
            return (this.folders || []).find(f => String(f.id || '') === fid) || null;
        }

        getFolderPath(folderId) {
            const out = [];
            let cur = folderId == null ? null : String(folderId);
            const seen = new Set();
            while (cur) {
                if (seen.has(cur)) break;
                seen.add(cur);
                const f = this.getFolderById(cur);
                if (!f) break;
                out.unshift(f);
                cur = f.parentId == null ? null : String(f.parentId);
            }
            return out;
        }

        renderExplorerBar() {
            if (!this.explorerBar) return;
            const gid = Number.isFinite(Number(this.currentGroup)) ? Number(this.currentGroup) : this.ALL_GROUP_ID;
            const groupName = gid === this.ALL_GROUP_ID ? this.ALL_GROUP_NAME : (gid === this.UNGROUPED_GROUP_ID ? this.UNGROUPED_GROUP_NAME : (this.findGroupById(gid)?.name || ''));
            const parts = [{ label: groupName, folderId: null }];
            const path = this.currentFolderId ? this.getFolderPath(this.currentFolderId) : [];
            path.forEach(f => parts.push({ label: String(f.name || ''), folderId: String(f.id || '') }));

            const canCreateFolder = this.libraryBackendReady && gid !== this.ALL_GROUP_ID && gid !== this.UNGROUPED_GROUP_ID;
            const bcHtml = parts.map((p, idx) => {
                const isLast = idx === parts.length - 1;
                if (isLast) return `<span>${this.escapeHtml(p.label)}</span>`;
                return `<span class="paper-bc-link" data-paper-bc="${this.escapeJsSingleQuote(p.folderId == null ? '__root__' : p.folderId)}">${this.escapeHtml(p.label)}</span><span class="paper-bc-sep">/</span>`;
            }).join('');

            this.explorerBar.innerHTML = `
                <div class="paper-explorer-bc">${bcHtml}</div>
                <div style="display:flex;gap:10px;align-items:center;">
                    <button class="btn btn-outline btn-sm" type="button" id="paper-folder-new" ${canCreateFolder ? '' : 'disabled'}>新建文件夹</button>
                </div>
            `;

            Array.from(this.explorerBar.querySelectorAll('[data-paper-bc]')).forEach(el => {
                el.addEventListener('click', (e) => {
                    e.preventDefault();
                    const fid = String(el.getAttribute('data-paper-bc') || '');
                    this.currentFolderId = fid === '__root__' ? null : fid;
                    this.persistState();
                    this.loadPapersFromBackend().finally(() => this.renderList());
                });
            });

            const btn = this.explorerBar.querySelector('#paper-folder-new');
            if (btn) btn.addEventListener('click', () => this.createFolder());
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
                this.persistState();
                this.renderList();
            }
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
                this.persistState();
                this.renderList();
            }
        }

        async deleteFolder(folderId) {
            const f = this.getFolderById(folderId);
            if (!f) return;
            const ok = await this.uiConfirm(`确认删除文件夹「${String(f.name || '')}」？删除后试卷将移动到「未分组」。`);
            if (!ok) return;
            if (this.libraryBackendReady) {
                await this.deleteFolderFromBackend(String(f.id || ''));
                if (this.currentFolderId && String(this.currentFolderId) === String(f.id || '')) this.currentFolderId = null;
                await Promise.allSettled([this.refreshLibraryFromBackend(), this.loadPapersFromBackend()]);
                this.persistState();
                this.renderList();
            }
        }

        ensureTableHeadFilters() {
            const view = document.getElementById('view-paper-management');
            if (!view) return;
            const ths = Array.from(view.querySelectorAll('th[data-th-filter^="paper:"]'));
            if (!ths.length) return;

            const ensurePopover = () => {
                if (this._thFilterPopover) return this._thFilterPopover;
                const pop = document.createElement('div');
                pop.className = 'th-filter-popover';
                pop.style.display = 'none';
                pop.innerHTML = `
                    <div class="th-filter-title" data-th-filter-title></div>
                    <div class="th-filter-list" data-th-filter-list></div>
                    <div class="th-filter-actions">
                        <button class="btn btn-outline btn-sm" type="button" data-th-filter-clear>清空</button>
                        <button class="btn btn-primary btn-sm" type="button" data-th-filter-close>关闭</button>
                    </div>
                `;
                document.body.appendChild(pop);
                const close = () => { pop.style.display = 'none'; pop.dataset.activeKey = ''; };
                pop.querySelector('[data-th-filter-close]')?.addEventListener('click', close);
                pop.addEventListener('click', (e) => e.stopPropagation());
                window.addEventListener('click', () => close());
                this._thFilterPopover = pop;
                return pop;
            };

            const persist = () => {
                const next = {
                    status: Array.from(this.columnFilterSets.status || []).map(String),
                    type: Array.from(this.columnFilterSets.type || []).map(String)
                };
                this.saveJson(this.COLUMN_FILTER_STORE, next);
            };

            const updateBtnState = () => {
                ths.forEach(th => {
                    const key = String(th.getAttribute('data-th-filter') || '').split(':')[1] || '';
                    const btn = th.querySelector('[data-th-filter-btn]');
                    const size = key && this.columnFilterSets[key] ? this.columnFilterSets[key].size : 0;
                    if (btn) btn.classList.toggle('active', size > 0);
                });
            };

            const openFor = (th, key) => {
                const pop = ensurePopover();
                const rect = th.getBoundingClientRect();
                const titleEl = pop.querySelector('[data-th-filter-title]');
                const listEl = pop.querySelector('[data-th-filter-list]');
                if (!titleEl || !listEl) return;
                pop.dataset.activeKey = key;
                titleEl.textContent = key === 'status' ? '筛选状态' : '筛选类型';
                const opts = key === 'status'
                    ? [
                        { v: 'draft', t: '草稿' },
                        { v: 'published', t: '已发布' }
                    ]
                    : [
                        { v: 'evaluation', t: '测评试卷' },
                        { v: 'normal', t: '常规试卷' }
                    ];
                const set = this.columnFilterSets[key] || new Set();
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
                        this.columnFilterSets[key] = set;
                        persist();
                        updateBtnState();
                        this.renderList();
                    });
                });
                pop.querySelector('[data-th-filter-clear]')?.addEventListener('click', () => {
                    set.clear();
                    this.columnFilterSets[key] = set;
                    persist();
                    updateBtnState();
                    this.renderList();
                    openFor(th, key);
                }, { once: true });

                const left = Math.min(Math.max(8, rect.left), window.innerWidth - 340);
                const top = Math.min(rect.bottom + 6, window.innerHeight - 320);
                pop.style.left = `${left}px`;
                pop.style.top = `${top}px`;
                pop.style.display = 'block';
            };

            ths.forEach(th => {
                if (th.querySelector('[data-th-filter-btn]')) return;
                const raw = String(th.getAttribute('data-th-filter') || '');
                const key = raw.split(':')[1] || '';
                const wrap = document.createElement('span');
                wrap.className = 'th-filter-wrap';
                wrap.innerHTML = `<button class="th-filter-btn" type="button" data-th-filter-btn title="筛选"><i class="ri-filter-3-line"></i></button>`;
                th.appendChild(wrap);
                wrap.querySelector('[data-th-filter-btn]')?.addEventListener('click', (e) => {
                    e.preventDefault();
                    e.stopPropagation();
                    openFor(th, key);
                });
            });
            updateBtnState();
        }

        renderList() {
            if (!this.listBody) return;
            this.renderExplorerBar();
            this.ensureTableHeadFilters();

            const gid = Number.isFinite(Number(this.currentGroup)) ? Number(this.currentGroup) : this.ALL_GROUP_ID;
            const fid = this.currentFolderId == null ? null : String(this.currentFolderId || '');
            const kw = String(this.searchInput?.value || this.keyword || '').trim().toLowerCase();
            this.keyword = String(this.searchInput?.value || this.keyword || '').trim();

            const typeSet = this.columnFilterSets?.type instanceof Set ? this.columnFilterSets.type : new Set();
            const statusSet = this.columnFilterSets?.status instanceof Set ? this.columnFilterSets.status : new Set();

            // 目录优先：先列当前目录下的文件夹，再列试卷（需求文档 3.4/3.5）
            const folderRows = this.getFolders(gid, fid);

            const rows = (this.items || [])
                .filter(it => Number(it.groupId) === gid)
                .filter(it => (it.folderId == null ? null : String(it.folderId)) === fid)
                .filter(it => {
                    const t = String(it?.type || '');
                    const s = String(it?.status || '');
                    if (typeSet.size > 0 && !typeSet.has(t)) return false;
                    if (statusSet.size > 0 && !statusSet.has(s)) return false;
                    if (kw) return String(it?.name || '').toLowerCase().includes(kw);
                    return true;
                });

            this.listBody.innerHTML = '';
            folderRows.forEach(f => {
                const tr = document.createElement('tr');
                tr.innerHTML = `
                    <td colspan="7" style="cursor:pointer;">
                        <i class="ri-folder-3-line" style="opacity:.7;margin-right:6px;"></i>
                        ${this.escapeHtml(String(f.name || ''))}
                        <span style="margin-left:10px;color:rgba(17,17,17,.45);font-size:12px;">文件夹</span>
                        <span style="float:right;display:flex;gap:10px;align-items:center;">
                            <button class="btn btn-outline btn-sm" type="button" data-paper-folder-rename="${this.escapeJsSingleQuote(String(f.id || ''))}">重命名</button>
                            <button class="btn btn-outline btn-sm" type="button" data-paper-folder-delete="${this.escapeJsSingleQuote(String(f.id || ''))}">删除</button>
                        </span>
                    </td>
                `;
                tr.addEventListener('click', (e) => {
                    const isBtn = e.target.closest?.('button');
                    if (isBtn) return;
                    this.currentFolderId = String(f.id || '');
                    this.persistState();
                    this.loadPapersFromBackend().finally(() => this.renderList());
                });
                const rid = String(f.id || '');
                tr.querySelector(`[data-paper-folder-rename="${this.escapeJsSingleQuote(rid)}"]`)?.addEventListener('click', (e) => {
                    e.preventDefault();
                    e.stopPropagation();
                    this.renameFolder(rid);
                });
                tr.querySelector(`[data-paper-folder-delete="${this.escapeJsSingleQuote(rid)}"]`)?.addEventListener('click', (e) => {
                    e.preventDefault();
                    e.stopPropagation();
                    this.deleteFolder(rid);
                });
                this.listBody.appendChild(tr);
            });

            rows.forEach(it => {
                const tr = document.createElement('tr');
                const typeLabel = String(it.type || '') === 'evaluation' ? '测评试卷' : (String(it.type || '') === 'normal' ? '常规试卷' : '');
                const statusLabel = String(it.status || '') === 'published' ? '已发布' : '草稿';
                const totalScore = Number(it.totalScore) || 0;
                const refCount = Number(it.refCount) || 0;
                tr.innerHTML = `
                    <td>${this.escapeHtml(String(it.name || ''))}</td>
                    <td>${this.escapeHtml(typeLabel)}</td>
                    <td>${this.escapeHtml(statusLabel)}</td>
                    <td>${totalScore}</td>
                    <td>${refCount}</td>
                    <td>${this.escapeHtml(String(it.updatedAt || it.createdAt || ''))}</td>
                    <td style="display:flex;gap:8px;flex-wrap:wrap;">
                        <button class="btn btn-outline btn-sm" type="button" data-paper-open="${this.escapeJsSingleQuote(String(it.id || ''))}">打开</button>
                        <button class="btn btn-outline btn-sm" type="button" data-paper-stats="${this.escapeJsSingleQuote(String(it.id || ''))}">详情</button>
                        <button class="btn btn-outline btn-sm" type="button" data-paper-move="${this.escapeJsSingleQuote(String(it.id || ''))}">移动</button>
                        <button class="btn btn-outline btn-sm" type="button" data-paper-copy="${this.escapeJsSingleQuote(String(it.id || ''))}">复制</button>
                        <button class="btn btn-outline btn-sm" type="button" data-paper-delete="${this.escapeJsSingleQuote(String(it.id || ''))}" ${String(it.status || '') === 'published' ? 'disabled' : ''}>删除</button>
                    </td>
                `;
                const id = String(it.id || '');
                tr.querySelector(`[data-paper-open="${this.escapeJsSingleQuote(id)}"]`)?.addEventListener('click', (e) => {
                    e.preventDefault();
                    e.stopPropagation();
                    window.PaperLibrary?.openEditorById?.(id);
                });
                tr.querySelector(`[data-paper-move="${this.escapeJsSingleQuote(id)}"]`)?.addEventListener('click', (e) => {
                    e.preventDefault();
                    e.stopPropagation();
                    this.openMoveModal('move', [id]);
                });
                tr.querySelector(`[data-paper-copy="${this.escapeJsSingleQuote(id)}"]`)?.addEventListener('click', (e) => {
                    e.preventDefault();
                    e.stopPropagation();
                    this.openMoveModal('copy', [id]);
                });
                tr.querySelector(`[data-paper-stats="${this.escapeJsSingleQuote(id)}"]`)?.addEventListener('click', (e) => {
                    e.preventDefault();
                    e.stopPropagation();
                    this.openDetail(id);
                });
                tr.querySelector(`[data-paper-delete="${this.escapeJsSingleQuote(id)}"]`)?.addEventListener('click', (e) => {
                    e.preventDefault();
                    e.stopPropagation();
                    this.deletePaper(id, String(it.status || ''));
                });
                this.listBody.appendChild(tr);
            });
        }

        async openDetail(id) {
            const pid = String(id || '').trim();
            if (!pid) return;
            if (!this.detailPanel) return;
            this.currentDetailId = pid;
            this.detailPanel.classList.remove('hidden');
            const stats = await this.apiRequest(`/api/papers/${encodeURIComponent(pid)}/stats`).catch(() => null);
            if (!stats) {
                if (this.detailTitleEl) this.detailTitleEl.textContent = '组卷详情';
                if (this.detailMetaEl) this.detailMetaEl.textContent = '';
                if (this.detailKpiParticipantsEl) this.detailKpiParticipantsEl.textContent = '--';
                if (this.detailKpiAvgScoreEl) this.detailKpiAvgScoreEl.textContent = '--';
                if (this.detailDistEl) this.detailDistEl.textContent = '加载失败';
                if (this.detailExtraEl) this.detailExtraEl.textContent = '';
                return;
            }
            const name = String(stats.paperName || '');
            const total = Number(stats.paperTotalScore ?? 0);
            const participants = Number(stats.participantCount ?? 0);
            const avg = stats.avgScore == null ? null : Number(stats.avgScore);
            const avgText = avg == null ? '--' : (total > 0 ? `${avg} / ${total}` : String(avg));
            if (this.detailTitleEl) this.detailTitleEl.textContent = name ? `组卷详情：${name}` : '组卷详情';
            if (this.detailMetaEl) {
                const aCount = Number(stats.assessmentCount ?? 0);
                const sub = Number(stats.submittedCount ?? 0);
                const at = Number(stats.attemptCount ?? 0);
                this.detailMetaEl.textContent = `关联测评 ${aCount} · 作答 ${sub}/${at}`;
            }
            if (this.detailKpiParticipantsEl) this.detailKpiParticipantsEl.textContent = String(participants);
            if (this.detailKpiAvgScoreEl) this.detailKpiAvgScoreEl.textContent = avgText;
            if (this.detailDistEl) {
                const dist = Array.isArray(stats.scoreDist) ? stats.scoreDist : [];
                this.detailDistEl.textContent = dist.length
                    ? dist.map(x => `${String(x?.label || '')}:${Number(x?.count ?? 0)}`).join('  ')
                    : '暂无成绩分布';
            }
            if (this.detailExtraEl) {
                const tp = String(stats.paperType || '');
                const st = String(stats.paperStatus || '');
                this.detailExtraEl.textContent = `类型：${tp || '--'} · 状态：${st || '--'}`;
            }
        }

        async deletePaper(id, status) {
            const pid = String(id || '').trim();
            if (!pid) return;
            if (String(status || '') === 'published') {
                this.toast('已发布试卷不可删除', 'warning');
                return;
            }
            const ok = await this.uiConfirm('确认删除该试卷？');
            if (!ok) return;
            if (this.backendReady) {
                try {
                    await this.apiRequest(`/api/papers/${encodeURIComponent(pid)}`, { method: 'DELETE' });
                    await this.loadPapersFromBackend();
                    this.renderList();
                    this.toast('已删除', 'success');
                    return;
                } catch {
                }
            }
        }

        bindEvents() {
            this.groupAddBtn?.addEventListener('click', () => this.addGroup());
            this.groupSearchInput?.addEventListener('input', () => this.renderGroupTree(this.groupSearchInput?.value || ''));
            this.searchBtn?.addEventListener('click', () => {
                this.keyword = String(this.searchInput?.value || '').trim();
                this.persistState();
                this.renderList();
            });
            this.searchInput?.addEventListener('keydown', (e) => {
                if (e.key !== 'Enter') return;
                e.preventDefault();
                this.keyword = String(this.searchInput?.value || '').trim();
                this.persistState();
                this.renderList();
            });

            Array.from(document.querySelectorAll('[data-close-paper-detail]')).forEach(btn => {
                btn.addEventListener('click', (e) => {
                    e.preventDefault();
                    e.stopPropagation();
                    this.detailPanel?.classList.add('hidden');
                    this.currentDetailId = '';
                });
            });

            Array.from(document.querySelectorAll('[data-paper-close-move]')).forEach(btn => {
                btn.addEventListener('click', (e) => {
                    e.preventDefault();
                    e.stopPropagation();
                    this.closeMoveModal();
                });
            });
            this.moveConfirmBtn?.addEventListener('click', async (e) => {
                e.preventDefault();
                e.stopPropagation();
                if (!this.backendReady) return;
                const ids = Array.isArray(this.pendingMoveIds) ? this.pendingMoveIds.map(String).filter(Boolean) : [];
                if (!ids.length) return;
                const gid = Number(this.pendingMoveGroupId);
                const fid = this.pendingMoveFolderId == null ? null : String(this.pendingMoveFolderId || '');
                try {
                    if (this.pendingMoveAction === 'copy') {
                        await this.apiRequest('/api/papers/copy', { method: 'POST', body: JSON.stringify({ ids, groupId: gid, folderId: fid }) });
                        this.toast('已复制', 'success');
                    } else {
                        await this.apiRequest('/api/papers/move', { method: 'POST', body: JSON.stringify({ ids, groupId: gid, folderId: fid }) });
                        this.toast('已移动', 'success');
                    }
                    await this.loadPapersFromBackend();
                    this.persistState();
                    this.renderList();
                    this.closeMoveModal();
                } catch (err) {
                    this.toast(`操作失败：${err?.message || err}`, 'error');
                }
            });
        }

        init() {
            if (!this.view) return;
            if (this.inited) {
                this.loadState();
                this.renderGroupTree(this.groupSearchInput?.value || '');
                this.renderList();
                return;
            }
            this.inited = true;
            this.loadState();
            this.bindEvents();
            this.ensureAllRoot();
            this.renderGroupTree(this.groupSearchInput?.value || '');
            this.renderList();
            Promise.allSettled([
                this.refreshLibraryFromBackend(),
                this.loadPapersFromBackend()
            ]).finally(() => {
                this.ensureAllRoot();
                this.renderGroupTree(this.groupSearchInput?.value || '');
                this.renderList();
            });
        }
    }

    window.PaperManagement = window.PaperManagement || new PaperManagementManager();
})();
