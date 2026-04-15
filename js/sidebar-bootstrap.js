(function () {
    function safeGetSession(key) {
        try {
            return String(sessionStorage.getItem(key) || '');
        } catch (e) {
            return '';
        }
    }

    function safeSetSession(key, value) {
        try {
            sessionStorage.setItem(key, String(value || ''));
        } catch (e) {
        }
    }

    function dispatch(name, detail) {
        try {
            window.dispatchEvent(new CustomEvent(name, { detail: detail || {} }));
        } catch (e) {
            try {
                var evt = document.createEvent('CustomEvent');
                evt.initCustomEvent(name, false, false, detail || {});
                window.dispatchEvent(evt);
            } catch (e2) {
            }
        }
    }

    function findModules() {
        try {
            if (typeof sidebarData !== 'undefined' && sidebarData && sidebarData.length != null) return sidebarData;
        } catch (e) {
        }
        if (window.sidebarData && window.sidebarData.length != null) return window.sidebarData;
        return [];
    }

    function setActiveClass(container, activeIndex) {
        if (!container) return;
        var kids = container.children || [];
        for (var i = 0; i < kids.length; i++) {
            if (!kids[i] || !kids[i].classList) continue;
            if (i === activeIndex) kids[i].classList.add('active');
            else kids[i].classList.remove('active');
        }
    }

    function renderMainNav(modules, mainNavEl, onPickModule) {
        if (!mainNavEl) return;
        if (mainNavEl.children && mainNavEl.children.length) return;
        for (var i = 0; i < modules.length; i++) {
            var m = modules[i] || {};
            var item = document.createElement('div');
            item.className = 'nav-item';
            item.title = String(m.label || '');
            if (m.icon) {
                var icon = document.createElement('i');
                icon.className = String(m.icon || '');
                item.appendChild(icon);
            }
            var label = document.createElement('span');
            label.textContent = String(m.label || '');
            item.appendChild(label);
            (function (idx) {
                item.addEventListener('click', function () {
                    setActiveClass(mainNavEl, idx);
                    onPickModule(modules[idx] || null);
                });
            })(i);
            mainNavEl.appendChild(item);
        }
    }

    function renderSubNav(module, subHeaderEl, subMenuEl, onPickSub) {
        if (!subMenuEl) return;
        var subSidebar = subMenuEl.closest ? subMenuEl.closest('.sub-sidebar') : null;
        var subs = module && module.subModules && module.subModules.length ? module.subModules : [];
        if (subSidebar) subSidebar.style.display = subs.length ? '' : 'none';
        if (subHeaderEl) subHeaderEl.style.display = subs.length ? '' : 'none';
        if (subHeaderEl) subHeaderEl.textContent = String(module && module.label ? module.label : '');
        while (subMenuEl.firstChild) subMenuEl.removeChild(subMenuEl.firstChild);
        if (!subs.length) return;
        for (var i = 0; i < subs.length; i++) {
            var s = subs[i] || {};
            var li = document.createElement('li');
            li.className = 'sub-menu-item';
            var span = document.createElement('span');
            span.textContent = String(s.label || '');
            li.appendChild(span);
            (function (idx) {
                li.addEventListener('click', function () {
                    var kids = subMenuEl.children || [];
                    for (var j = 0; j < kids.length; j++) {
                        if (kids[j] && kids[j].classList) {
                            if (j === idx) kids[j].classList.add('active');
                            else kids[j].classList.remove('active');
                        }
                    }
                    onPickSub(subs[idx] || null);
                });
            })(i);
            subMenuEl.appendChild(li);
        }
    }

    function hideAllViews() {
        var views = document.querySelectorAll ? document.querySelectorAll('.module-view') : null;
        if (!views) return;
        for (var i = 0; i < views.length; i++) {
            if (views[i] && views[i].classList) views[i].classList.add('hidden');
        }
    }

    function showView(viewId) {
        if (!viewId) return;
        hideAllViews();
        var el = document.getElementById(viewId);
        if (el && el.classList) el.classList.remove('hidden');
    }

    function setBreadcrumb(l1, l2) {
        var b1 = document.getElementById('breadcrumb-l1');
        var b2 = document.getElementById('breadcrumb-l2');
        if (b1) b1.textContent = String(l1 || '');
        if (b2) b2.textContent = String(l2 || '');
    }

    function getLabelById(modules, moduleId, subId) {
        var mLabel = '';
        var sLabel = '';
        var m = null;
        for (var i = 0; i < (modules || []).length; i++) {
            if (modules[i] && String(modules[i].id || '') === String(moduleId || '')) {
                m = modules[i];
                break;
            }
        }
        mLabel = m && m.label ? String(m.label) : '';
        var subs = m && m.subModules && m.subModules.length ? m.subModules : [];
        for (var j = 0; j < subs.length; j++) {
            if (subs[j] && String(subs[j].id || '') === String(subId || '')) {
                sLabel = subs[j].label ? String(subs[j].label) : '';
                break;
            }
        }
        return { moduleLabel: mLabel, subLabel: sLabel };
    }

    document.addEventListener('DOMContentLoaded', function () {
        var mainNavEl = document.getElementById('main-nav');
        var subHeaderEl = document.getElementById('sub-sidebar-header');
        var subMenuEl = document.getElementById('sub-menu-list');
        if (!mainNavEl) return;

        var modules = findModules();
        if (!modules || !modules.length) return;

        var currentModuleId = safeGetSession('sidebar:activeModuleId') || '';

        window.addEventListener('moduleChanged', function (e) {
            var mid = e && e.detail ? String(e.detail.moduleId || '') : '';
            if (!mid) return;
            currentModuleId = mid;
            var labels = getLabelById(modules, currentModuleId, '');
            if (mid === 'job-model') {
                showView('view-model-management');
                setBreadcrumb(labels.moduleLabel || '岗位模型管理', '岗位模型管理');
                try { window.ModelManager && window.ModelManager.init && window.ModelManager.init(); } catch (err) {}
                return;
            }
            if (mid === 'personality-model') {
                showView('view-personality-model');
                setBreadcrumb(labels.moduleLabel || '性格测评', '性格测评');
                try { window.PersonalityModelPage && window.PersonalityModelPage.init && window.PersonalityModelPage.init(); } catch (err) {}
                return;
            }
            if (mid === 'report-center') {
                setBreadcrumb(labels.moduleLabel || '报告中心', '');
                return;
            }
            if (mid === 'teacher-marking') {
                setBreadcrumb(labels.moduleLabel || '教师阅卷', '');
                return;
            }
            if (mid === 'diagnosis') {
                setBreadcrumb(labels.moduleLabel || '测评中心', '');
                return;
            }
        });

        window.addEventListener('subModuleChanged', function (e) {
            var sid = e && e.detail ? String(e.detail.subModuleId || '') : '';
            if (!sid) return;
            var labels = getLabelById(modules, currentModuleId, sid);
            var l1 = labels.moduleLabel || '测评中心';
            var l2 = labels.subLabel || '';
            if (sid === 'question-bank') {
                showView('view-question-bank');
                setBreadcrumb(l1, l2 || '题库管理');
                try { window.QuestionBankManager && window.QuestionBankManager.init && window.QuestionBankManager.init(); } catch (err) {}
                return;
            }
            if (sid === 'homework-library') {
                showView('view-homework-library');
                setBreadcrumb(l1, l2 || '作业库');
                try { window.HomeworkLibraryManager && window.HomeworkLibraryManager.init && window.HomeworkLibraryManager.init(); } catch (err) {}
                return;
            }
            if (sid === 'paper-mgmt') {
                showView('view-paper-management');
                setBreadcrumb(l1, l2 || '试卷库');
                try { window.PaperManagement && window.PaperManagement.init && window.PaperManagement.init(); } catch (err) {}
                return;
            }
            if (sid === 'assessment-mgmt') {
                showView('view-assessment-management');
                setBreadcrumb(l1, l2 || '测评管理');
                try { window.initAssessmentManagement && window.initAssessmentManagement(); } catch (err) {}
                return;
            }
            if (sid === 'marking-tasks') {
                showView('view-marking-tasks');
                setBreadcrumb(l1, l2 || '阅卷任务');
                return;
            }
            if (sid === 'report-library') {
                showView('view-report-library');
                setBreadcrumb(l1, l2 || '报告库');
                return;
            }
            if (sid === 'report-templates') {
                showView('view-report-templates');
                setBreadcrumb(l1, l2 || '模板管理');
                return;
            }
        });

        var savedModuleId = safeGetSession('sidebar:activeModuleId');
        var savedSubId = safeGetSession('sidebar:activeSubModuleId');
        var activeModule = null;
        for (var i = 0; i < modules.length; i++) {
            if (modules[i] && String(modules[i].id || '') === savedModuleId) {
                activeModule = modules[i];
                break;
            }
        }
        if (!activeModule) {
            for (var j = 0; j < modules.length; j++) {
                if (modules[j] && String(modules[j].id || '') === 'diagnosis') {
                    activeModule = modules[j];
                    break;
                }
            }
        }
        if (!activeModule) activeModule = modules[0];

        function pickModule(m) {
            if (!m) return;
            safeSetSession('sidebar:activeModuleId', m.id || '');
            currentModuleId = String(m.id || '');
            var subs = m.subModules && m.subModules.length ? m.subModules : [];
            if (subs.length) {
                var sub = subs[0];
                safeSetSession('sidebar:activeSubModuleId', sub.id || '');
                renderSubNav(m, subHeaderEl, subMenuEl, pickSub);
                dispatch('subModuleChanged', { subModuleId: sub.id });
            } else {
                safeSetSession('sidebar:activeSubModuleId', '');
                renderSubNav(m, subHeaderEl, subMenuEl, pickSub);
            }
            dispatch('moduleChanged', { moduleId: m.id });
        }

        function pickSub(s) {
            if (!s) return;
            safeSetSession('sidebar:activeSubModuleId', s.id || '');
            dispatch('subModuleChanged', { subModuleId: s.id });
        }

        renderMainNav(modules, mainNavEl, pickModule);

        var mainKids = mainNavEl.children || [];
        for (var k = 0; k < mainKids.length; k++) {
            if (modules[k] && String(modules[k].id || '') === String(activeModule.id || '')) {
                if (mainKids[k] && mainKids[k].classList) mainKids[k].classList.add('active');
            }
        }

        renderSubNav(activeModule, subHeaderEl, subMenuEl, pickSub);
        dispatch('moduleChanged', { moduleId: activeModule.id });

        if (activeModule.subModules && activeModule.subModules.length) {
            var activeSub = null;
            if (savedSubId) {
                for (var t = 0; t < activeModule.subModules.length; t++) {
                    if (activeModule.subModules[t] && String(activeModule.subModules[t].id || '') === savedSubId) {
                        activeSub = activeModule.subModules[t];
                        break;
                    }
                }
            }
            if (!activeSub) activeSub = activeModule.subModules[0];
            safeSetSession('sidebar:activeSubModuleId', activeSub.id || '');
            dispatch('subModuleChanged', { subModuleId: activeSub.id });
            var subKids = subMenuEl ? (subMenuEl.children || []) : [];
            for (var u = 0; u < subKids.length; u++) {
                if (activeModule.subModules[u] && String(activeModule.subModules[u].id || '') === String(activeSub.id || '')) {
                    if (subKids[u] && subKids[u].classList) subKids[u].classList.add('active');
                }
            }
        }
    });
})();
