class SidebarRenderer {
    constructor(data, containerIds) {
        this.data = data;
        this.mainNavContainer = document.getElementById(containerIds.mainNav);
        this.subMenuContainer = document.getElementById(containerIds.subMenu);
        this.subHeaderContainer = document.getElementById(containerIds.subHeader);
        this.subSidebarContainer = this.subMenuContainer?.closest('.sub-sidebar');

        const modules = (this.data || []);
        const saved = (() => {
            try {
                return {
                    moduleId: String(sessionStorage.getItem('sidebar:activeModuleId') || '').trim(),
                    subId: String(sessionStorage.getItem('sidebar:activeSubModuleId') || '').trim()
                };
            } catch {
                return { moduleId: '', subId: '' };
            }
        })();
        const savedModule = saved.moduleId ? modules.find(m => m.id === saved.moduleId) : null;
        const defaultModule = savedModule || modules.find(m => m.id === 'diagnosis') || modules[0] || null;
        this.activeModuleId = defaultModule?.id || null;
        const subMods = Array.isArray(defaultModule?.subModules) ? defaultModule.subModules : [];
        const savedSub = saved.subId ? subMods.find(s => s.id === saved.subId) : null;
        this.activeSubModuleId = savedSub?.id || null;
    }

    getDiagnosisCollapsed() {
        try {
            return sessionStorage.getItem('subSidebarCollapsed:diagnosis') === '1';
        } catch {
            return false;
        }
    }

    setDiagnosisCollapsed(val) {
        try {
            sessionStorage.setItem('subSidebarCollapsed:diagnosis', val ? '1' : '0');
        } catch {
        }
    }

    init() {
        if (!this.activeModuleId && this.data && this.data.length) {
            this.activeModuleId = this.data[0].id;
        }
        const module = this.data.find(m => m.id === this.activeModuleId);
        if (module?.subModules?.length) {
            if (!this.activeSubModuleId || !module.subModules.some(s => s.id === this.activeSubModuleId)) {
                this.activeSubModuleId = module.subModules[0].id;
            }
        }
        this.renderMainNav();
        this.renderSubNav();
        this.updateBreadcrumb();

        if (this.activeSubModuleId) {
            window.dispatchEvent(new CustomEvent('subModuleChanged', { 
                detail: { subModuleId: this.activeSubModuleId } 
            }));
        }
    }

    renderMainNav() {
        this.mainNavContainer.innerHTML = '';
        this.data.forEach(module => {
            const item = document.createElement('div');
            item.className = `nav-item ${module.id === this.activeModuleId ? 'active' : ''}`;
            item.title = module.label;
            
            // Create label span
            const label = document.createElement('span');
            label.textContent = module.label;
            
            if (module.icon) {
                const icon = document.createElement('i');
                icon.className = module.icon;
                item.appendChild(icon);
            }
            item.appendChild(label);
            
            item.addEventListener('click', () => {
                this.handleMainModuleClick(module);
            });
            
            this.mainNavContainer.appendChild(item);
        });
    }

    renderSubNav() {
        const currentModule = this.data.find(m => m.id === this.activeModuleId);
        if (!currentModule) return;
        const isJobModelModule = currentModule.id === 'job-model';
        const isDiagnosisModule = currentModule.id === 'diagnosis';
        const hasSubModules = Array.isArray(currentModule.subModules) && currentModule.subModules.length > 0;
        
        if (this.subSidebarContainer) {
            this.subSidebarContainer.style.display = (isJobModelModule || !hasSubModules) ? 'none' : '';
            this.subSidebarContainer.classList.toggle('sub-sidebar--collapsible', isDiagnosisModule);
            this.subSidebarContainer.classList.toggle('collapsed', isDiagnosisModule && this.getDiagnosisCollapsed());
        }

        // Update Header
        if (this.subHeaderContainer) {
            const hideHeader = (isJobModelModule || !hasSubModules);
            this.subHeaderContainer.style.display = hideHeader ? 'none' : '';
            if (hideHeader) {
                this.subHeaderContainer.textContent = '';
            } else if (isDiagnosisModule) {
                const collapsed = this.getDiagnosisCollapsed();
                const title = collapsed ? '展开' : '收起';
                const icon = collapsed ? 'ri-menu-unfold-line' : 'ri-menu-fold-line';
                this.subHeaderContainer.innerHTML = `
                    <div class="sub-header-title">${currentModule.label}</div>
                    <button class="sub-sidebar-toggle" type="button" title="${title}" aria-label="${title}">
                        <i class="${icon}"></i>
                    </button>
                `;
                const btn = this.subHeaderContainer.querySelector('.sub-sidebar-toggle');
                if (btn) {
                    btn.addEventListener('click', (e) => {
                        e.preventDefault();
                        e.stopPropagation();
                        const next = !this.getDiagnosisCollapsed();
                        this.setDiagnosisCollapsed(next);
                        this.renderSubNav();
                    });
                }
            } else {
                this.subHeaderContainer.textContent = currentModule.label;
            }
        }

        // Clear existing list
        this.subMenuContainer.innerHTML = '';

        if (hasSubModules) {
            currentModule.subModules.forEach(sub => {
                const li = document.createElement('li');
                li.className = `sub-menu-item ${sub.id === this.activeSubModuleId ? 'active' : ''}`;
                
                // Optional icon for sub-menu if needed, for now just text
                // const icon = document.createElement('i');
                // icon.className = 'ri-file-list-line'; // Default icon
                // li.appendChild(icon);

                const span = document.createElement('span');
                span.textContent = sub.label;
                li.appendChild(span);

                li.addEventListener('click', () => {
                    this.handleSubModuleClick(sub);
                });

                this.subMenuContainer.appendChild(li);
            });
        } else if (currentModule.id !== 'job-model') {
            const empty = document.createElement('li');
            empty.className = 'sub-menu-item disabled';
            empty.textContent = '暂无子模块';
            empty.style.cursor = 'default';
            empty.style.color = '#ccc';
            this.subMenuContainer.appendChild(empty);
        }
    }

    handleMainModuleClick(module) {
        if (this.activeModuleId === module.id) return;
        
        this.activeModuleId = module.id;
        
        // Auto-select first sub-module if available
        if (module.subModules && module.subModules.length > 0) {
            this.activeSubModuleId = module.subModules[0].id;
        } else {
            this.activeSubModuleId = null;
        }
        try {
            sessionStorage.setItem('sidebar:activeModuleId', String(this.activeModuleId || ''));
            sessionStorage.setItem('sidebar:activeSubModuleId', String(this.activeSubModuleId || ''));
        } catch {
        }

        this.renderMainNav();
        this.renderSubNav();
        this.updateBreadcrumb();
        
        // Dispatch custom event for other components
        window.dispatchEvent(new CustomEvent('moduleChanged', { 
            detail: { moduleId: this.activeModuleId } 
        }));

        if (this.activeSubModuleId) {
            window.dispatchEvent(new CustomEvent('subModuleChanged', { 
                detail: { subModuleId: this.activeSubModuleId } 
            }));
        }
    }

    handleSubModuleClick(subModule) {
        if (this.activeSubModuleId === subModule.id) return;

        this.activeSubModuleId = subModule.id;
        try {
            sessionStorage.setItem('sidebar:activeSubModuleId', String(this.activeSubModuleId || ''));
        } catch {
        }
        this.renderSubNav(); // Re-render to update active class
        this.updateBreadcrumb();
        
        // Dispatch custom event
        window.dispatchEvent(new CustomEvent('subModuleChanged', { 
            detail: { subModuleId: this.activeSubModuleId } 
        }));
    }

    updateBreadcrumb() {
        const l1 = document.getElementById('breadcrumb-l1');
        const l2 = document.getElementById('breadcrumb-l2');
        
        const module = this.data.find(m => m.id === this.activeModuleId);
        const breadcrumb = l1?.closest?.('.breadcrumb') || l2?.closest?.('.breadcrumb');
        if (breadcrumb) {
            breadcrumb.style.display = module?.id === 'job-model' ? 'none' : '';
        }
        if (l1 && module) l1.textContent = module.label;
        
        if (l2) {
            if (this.activeSubModuleId && module.subModules) {
                const sub = module.subModules.find(s => s.id === this.activeSubModuleId);
                if (sub) {
                    l2.textContent = sub.label;
                    l2.style.display = 'inline';
                    // Ensure separator is visible if hidden previously
                    const sep = l2.previousElementSibling;
                    if (sep) sep.style.display = 'inline';
                }
            } else {
                l2.style.display = 'none';
                const sep = l2.previousElementSibling;
                if (sep) sep.style.display = 'none';
            }
        }
    }
}
