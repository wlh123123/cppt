(() => {
    const safe = (v) => (v == null ? '' : String(v));

    // 需求文档 5.1.1.13 / 5.1.1.25：
    // - 组织架构与人员列表必须来自后端，不允许前端写死演示树。
    // - role 用于限制可选人员（例如：阅卷人仅 teacher；参与人仅 student）。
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
            if (json.code !== 0) throw new Error(String(json.message || '请求失败'));
            return json.data;
        }
        return json;
    };

    let orgTree = [];
    let nodeMap = new Map();

    const buildNodeMap = (nodes) => {
        const map = new Map();
        const walk = (n) => {
            map.set(n.id, n);
            (n.children || []).forEach(walk);
        };
        nodes.forEach(walk);
        return map;
    };

    const refreshOrgTree = async ({ role, q } = {}) => {
        const params = new URLSearchParams();
        if (role) params.set('role', String(role));
        if (q) params.set('q', String(q));
        const data = await apiRequest(`/api/org/tree?${params.toString()}`);
        orgTree = Array.isArray(data) ? data : [];
        nodeMap = buildNodeMap(orgTree);
        return orgTree;
    };

    const collectPeopleIds = (node) => {
        const ids = [];
        const walk = (n) => {
            if (n.type === 'person') ids.push(n.id);
            (n.children || []).forEach(walk);
        };
        walk(node);
        return ids;
    };

    const filterTree = (nodes, query) => {
        const q = (query || '').trim().toLowerCase();
        if (!q) return nodes;
        const match = (n) => {
            const text = `${n.name || ''} ${(n.studentId || '')}`.toLowerCase();
            return text.includes(q);
        };
        const walk = (n) => {
            const children = (n.children || []).map(walk).filter(Boolean);
            if (match(n) || children.length) {
                return { ...n, children };
            }
            return null;
        };
        return nodes.map(walk).filter(Boolean);
    };

    const ensureModal = () => {
        let modal = document.getElementById('paper-org-picker-modal');
        if (modal) return modal;
        modal = document.createElement('div');
        modal.id = 'paper-org-picker-modal';
        modal.className = 'modal-overlay hidden';
        modal.innerHTML = `
            <div class="modal-container large-modal paper-org-picker-card" role="dialog" aria-modal="true" aria-label="组织架构选择">
                <div class="modal-header">
                    <div class="header-left">
                        <h3 id="paper-org-picker-title">选择可见对象</h3>
                    </div>
                    <button class="btn-icon" type="button" id="paper-org-picker-close"><i class="ri-close-line"></i></button>
                </div>
                <div class="modal-body paper-org-picker-body">
                    <div class="paper-org-picker-toolbar">
                        <div class="search-input-wrapper paper-org-picker-search">
                            <i class="ri-search-line"></i>
                            <input type="text" id="paper-org-picker-search" placeholder="搜索部门/姓名/学号...">
                        </div>
                        <button class="btn btn-outline btn-sm" type="button" id="paper-org-picker-select-all">全选</button>
                        <button class="btn btn-outline btn-sm" type="button" id="paper-org-picker-invert">反选</button>
                    </div>
                    <div class="paper-org-picker-main" style="display:grid;grid-template-columns:1fr 320px;gap:14px;min-height:380px;">
                        <div class="paper-org-picker-tree" id="paper-org-picker-tree"></div>
                        <div class="paper-org-picker-selected-panel">
                            <div style="font-weight:600;margin:6px 0 10px;">已选人员</div>
                            <div id="paper-org-picker-selected-list" style="max-height:340px;overflow:auto;border:1px solid rgba(0,0,0,.08);border-radius:10px;padding:10px;background:#fff;"></div>
                        </div>
                    </div>
                </div>
                <div class="modal-footer">
                    <div class="paper-org-picker-selected" id="paper-org-picker-selected">已选择 0 人</div>
                    <button class="btn btn-outline" type="button" id="paper-org-picker-cancel">取消</button>
                    <button class="btn btn-primary" type="button" id="paper-org-picker-confirm" disabled>确认</button>
                </div>
            </div>
        `;
        document.body.appendChild(modal);
        return modal;
    };

    const open = ({ title = '选择可见对象', initialSelectedIds = [], disabledIds = [], role = '' } = {}) => {
        const modal = ensureModal();
        const titleEl = modal.querySelector('#paper-org-picker-title');
        const treeEl = modal.querySelector('#paper-org-picker-tree');
        const searchEl = modal.querySelector('#paper-org-picker-search');
        const selectedEl = modal.querySelector('#paper-org-picker-selected');
        const selectedListEl = modal.querySelector('#paper-org-picker-selected-list');
        const confirmBtn = modal.querySelector('#paper-org-picker-confirm');
        const cancelBtn = modal.querySelector('#paper-org-picker-cancel');
        const closeBtn = modal.querySelector('#paper-org-picker-close');
        const selectAllBtn = modal.querySelector('#paper-org-picker-select-all');
        const invertBtn = modal.querySelector('#paper-org-picker-invert');

        if (titleEl) titleEl.textContent = title;

        const snapshot = new Set(Array.isArray(initialSelectedIds) ? initialSelectedIds : []);
        let selected = new Set(snapshot);
        const disabled = new Set(Array.isArray(disabledIds) ? disabledIds.map(String) : []);
        let expanded = new Set();
        let query = '';

        const countSelectedUnder = (node) => {
            const ids = collectPeopleIds(node);
            const selectedCount = ids.filter(id => selected.has(id)).length;
            return { selected: selectedCount, total: ids.length };
        };

        const updateFooter = () => {
            const peopleCount = Array.from(selected).map(id => nodeMap.get(id)).filter(p => p && p.type === 'person').length;
            if (selectedEl) selectedEl.textContent = `已选择 ${peopleCount} 人`;
            if (confirmBtn) confirmBtn.disabled = peopleCount === 0;
        };

        const renderSelectedList = () => {
            if (!selectedListEl) return;
            const people = Array.from(selected)
                .map(id => nodeMap.get(String(id)))
                .filter(p => p && p.type === 'person')
                .map(p => ({
                    id: String(p.id || ''),
                    name: String(p.name || ''),
                    studentId: String(p.studentId || p.code || ''),
                    className: String(p.className || ''),
                    major: String(p.major || p.majorName || '')
                }));
            selectedListEl.innerHTML = people.length
                ? people.map(p => `
                    <div style="display:flex;align-items:center;justify-content:space-between;gap:8px;padding:8px;border-bottom:1px solid rgba(0,0,0,.06);">
                        <div style="min-width:0;">
                            <div style="font-weight:600;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">${safe(p.name)} <span style="font-weight:400;color:rgba(0,0,0,.55);">${safe(p.studentId)}</span></div>
                            <div style="font-size:12px;color:rgba(0,0,0,.55);white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">${safe(p.className)} · ${safe(p.major)}</div>
                        </div>
                        <button class="btn btn-outline btn-sm" type="button" data-remove="${safe(p.id)}" ${disabled.has(p.id) ? 'disabled' : ''}>移除</button>
                    </div>
                `).join('')
                : `<div style="color:rgba(0,0,0,.55);padding:10px;">未选择任何人员</div>`;
            Array.from(selectedListEl.querySelectorAll('button[data-remove]')).forEach(btn => {
                btn.addEventListener('click', (e) => {
                    const id = String(e.currentTarget.getAttribute('data-remove') || '');
                    if (!id || disabled.has(id)) return;
                    selected.delete(id);
                    updateFooter();
                    render();
                });
            });
        };

        const render = () => {
            if (!treeEl) return;
            const shown = filterTree(orgTree, query);
            treeEl.innerHTML = '';

            const renderNodes = (nodes, level = 0) => {
                nodes.forEach(n => {
                    const row = document.createElement('div');
                    row.className = 'paper-org-row';
                    row.style.paddingLeft = `${10 + level * 18}px`;

                    const hasChildren = (n.children || []).length > 0;
                    const isPerson = n.type === 'person';
                    const isExpanded = hasChildren && expanded.has(n.id);

                    const checkbox = document.createElement('input');
                    checkbox.type = 'checkbox';
                    checkbox.dataset.id = n.id;
                    checkbox.dataset.type = n.type;
                    checkbox.checked = isPerson ? selected.has(n.id) : false;
                    if (isPerson && disabled.has(String(n.id))) checkbox.disabled = true;

                    const arrow = document.createElement('span');
                    arrow.className = `paper-org-arrow ${hasChildren ? '' : 'leaf'}`;
                    arrow.innerHTML = hasChildren ? '<i class="ri-arrow-right-s-line"></i>' : '<i class="ri-record-circle-line"></i>';
                    if (hasChildren) arrow.style.transform = isExpanded ? 'rotate(90deg)' : 'rotate(0deg)';

                    const name = document.createElement('span');
                    name.className = 'paper-org-name';
                    name.textContent = n.name;

                    const meta = document.createElement('span');
                    meta.className = 'paper-org-meta';
                    if (isPerson) meta.textContent = `${safe(n.studentId)} · ${safe(n.major)}`;
                    else {
                        const c = countSelectedUnder(nodeMap.get(n.id) || n);
                        meta.textContent = `${c.selected}/${c.total}`;
                    }

                    row.appendChild(checkbox);
                    row.appendChild(arrow);
                    row.appendChild(name);
                    row.appendChild(meta);

                    const toggleExpand = () => {
                        if (!hasChildren) return;
                        if (expanded.has(n.id)) expanded.delete(n.id);
                        else expanded.add(n.id);
                        render();
                    };

                    arrow.addEventListener('click', (e) => {
                        e.stopPropagation();
                        toggleExpand();
                    });

                    row.addEventListener('click', (e) => {
                        const t = e.target;
                        if (t && t.tagName === 'INPUT') return;
                        if (checkbox.disabled) return;
                        checkbox.checked = !checkbox.checked;
                        checkbox.dispatchEvent(new Event('change', { bubbles: true }));
                    });

                    checkbox.addEventListener('change', () => {
                        if (isPerson) {
                            if (checkbox.disabled) return;
                            if (checkbox.checked) selected.add(n.id);
                            else selected.delete(n.id);
                        } else {
                            const baseNode = nodeMap.get(n.id);
                            const ids = baseNode ? collectPeopleIds(baseNode) : [];
                            if (checkbox.checked) ids.forEach(id => { if (!disabled.has(String(id))) selected.add(id); });
                            else ids.forEach(id => { if (!disabled.has(String(id))) selected.delete(id); });
                        }
                        updateFooter();
                        render();
                    });

                    treeEl.appendChild(row);
                    if (hasChildren && isExpanded) renderNodes(n.children, level + 1);
                });
            };

            renderNodes(shown, 0);

            Array.from(treeEl.querySelectorAll('input[type="checkbox"][data-type="dept"]')).forEach(cb => {
                const id = cb.getAttribute('data-id');
                const baseNode = nodeMap.get(id);
                if (!baseNode) return;
                const c = countSelectedUnder(baseNode);
                cb.checked = c.total > 0 && c.selected === c.total;
                cb.indeterminate = c.selected > 0 && c.selected < c.total;
            });

            updateFooter();
            renderSelectedList();
        };

        if (searchEl) {
            searchEl.value = '';
            searchEl.oninput = (e) => {
                query = e.target.value || '';
                render();
            };
        }

        if (selectAllBtn) {
            selectAllBtn.onclick = () => {
                const shown = filterTree(orgTree, query);
                const visiblePeople = [];
                const walk = (nodes) => nodes.forEach(n => {
                    if (n.type === 'person') visiblePeople.push(n.id);
                    (n.children || []).forEach(ch => walk([ch]));
                });
                walk(shown);
                visiblePeople.forEach(id => { if (!disabled.has(String(id))) selected.add(id); });
                updateFooter();
                render();
            };
        }

        if (invertBtn) {
            invertBtn.onclick = () => {
                const shown = filterTree(orgTree, query);
                const visiblePeople = [];
                const walk = (nodes) => nodes.forEach(n => {
                    if (n.type === 'person') visiblePeople.push(n.id);
                    (n.children || []).forEach(ch => walk([ch]));
                });
                walk(shown);
                visiblePeople.forEach(id => {
                    if (disabled.has(String(id))) return;
                    if (selected.has(id)) selected.delete(id);
                    else selected.add(id);
                });
                updateFooter();
                render();
            };
        }

        const close = () => {
            modal.classList.add('hidden');
            modal.onclick = null;
        };

        modal.onclick = (e) => {
            if (e.target === modal) close();
        };
        if (cancelBtn) cancelBtn.onclick = () => close();
        if (closeBtn) closeBtn.onclick = () => close();

        modal.classList.remove('hidden');
        if (treeEl) treeEl.innerHTML = `<div style="padding:12px;color:rgba(0,0,0,.55);">正在加载组织架构…</div>`;
        refreshOrgTree({ role: String(role || '').trim(), q: '' })
            .then(() => {
                const roots = Array.isArray(orgTree) ? orgTree : [];
                if (roots[0]?.id) expanded.add(roots[0].id);
                render();
            })
            .catch((e) => {
                if (treeEl) treeEl.innerHTML = `<div style="padding:12px;color:#b42318;">加载组织架构失败：${safe(e?.message || e)}</div>`;
                renderSelectedList();
                updateFooter();
            });

        return new Promise((resolve) => {
            if (confirmBtn) {
                confirmBtn.onclick = () => {
                    const ids = Array.from(selected);
                    close();
                    resolve(ids);
                };
            }
            if (cancelBtn) {
                cancelBtn.onclick = () => {
                    selected = new Set(snapshot);
                    close();
                    resolve(null);
                };
            }
            if (closeBtn) {
                closeBtn.onclick = () => {
                    selected = new Set(snapshot);
                    close();
                    resolve(null);
                };
            }
            modal.onclick = (e) => {
                if (e.target === modal) {
                    selected = new Set(snapshot);
                    close();
                    resolve(null);
                }
            };
        });
    };

    const resolvePeople = (ids) => {
        const list = Array.isArray(ids) ? ids : [];
        return list
            .map(id => nodeMap.get(String(id || '')))
            .filter(n => n && n.type === 'person')
            .map(n => ({
                id: String(n.id || ''),
                name: String(n.name || ''),
                studentId: String(n.studentId || ''),
                className: String(n.className || ''),
                major: String(n.major || '')
            }));
    };

    window.PaperOrgPicker = { open, resolvePeople };
})();
