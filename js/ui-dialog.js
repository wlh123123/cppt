(() => {
    const ensureHost = () => {
        let host = document.getElementById('ui-dialog-host');
        if (host) return host;
        host = document.createElement('div');
        host.id = 'ui-dialog-host';
        document.body.appendChild(host);
        return host;
    };

    const ensureToastHost = () => {
        let host = document.getElementById('ui-toast-host');
        if (host) return host;
        host = document.createElement('div');
        host.id = 'ui-toast-host';
        host.setAttribute('aria-live', 'polite');
        document.body.appendChild(host);
        return host;
    };

    const getToastIconClass = (type) => {
        if (type === 'success') return 'ri-checkbox-circle-fill';
        if (type === 'warning') return 'ri-error-warning-fill';
        if (type === 'error') return 'ri-close-circle-fill';
        return 'ri-information-fill';
    };

    const getToastTimeout = (type) => {
        if (type === 'success') return 1600;
        if (type === 'warning') return 2400;
        if (type === 'error') return 2600;
        return 1800;
    };

    const showToast = (message, opts) => {
        const host = ensureToastHost();
        const el = document.createElement('div');
        const type = String(opts?.type || 'info');
        el.className = `ui-toast ui-toast-${type}`;
        el.innerHTML = `
            <i class="ui-toast-icon ${getToastIconClass(type)}"></i>
            <div class="ui-toast-text"></div>
        `;
        const textEl = el.querySelector('.ui-toast-text');
        if (textEl) textEl.textContent = String(message ?? '');
        while (host.childElementCount >= 3) {
            host.firstElementChild?.remove?.();
        }
        host.appendChild(el);
        requestAnimationFrame(() => el.classList.add('show'));
        const timeout = Number(opts?.timeout ?? getToastTimeout(type));
        const timer = setTimeout(() => {
            el.classList.remove('show');
            setTimeout(() => el.remove(), 180);
        }, Math.max(0, timeout));
        el.addEventListener('click', () => {
            clearTimeout(timer);
            el.classList.remove('show');
            setTimeout(() => el.remove(), 180);
        });
    };

    const showModal = (cfg) => {
        const host = ensureHost();
        const overlay = document.createElement('div');
        overlay.className = 'ui-dialog-overlay';
        overlay.innerHTML = `
            <div class="ui-dialog-panel" role="dialog" aria-modal="true">
                <div class="ui-dialog-title"></div>
                <div class="ui-dialog-body"></div>
                <div class="ui-dialog-error"></div>
                <div class="ui-dialog-actions"></div>
            </div>
        `;
        const titleEl = overlay.querySelector('.ui-dialog-title');
        const bodyEl = overlay.querySelector('.ui-dialog-body');
        const errEl = overlay.querySelector('.ui-dialog-error');
        const actionsEl = overlay.querySelector('.ui-dialog-actions');

        if (titleEl) titleEl.textContent = String(cfg.title || '提示');
        if (bodyEl) {
            if (cfg.bodyNode) bodyEl.appendChild(cfg.bodyNode);
            else bodyEl.textContent = String(cfg.message ?? '');
        }
        if (errEl) errEl.textContent = '';

        const buttons = Array.isArray(cfg.buttons) ? cfg.buttons : [];
        buttons.forEach(b => {
            const btn = document.createElement('button');
            btn.type = 'button';
            btn.className = b.className || 'btn btn-outline';
            btn.textContent = String(b.text || '');
            btn.addEventListener('click', () => b.onClick?.());
            actionsEl?.appendChild(btn);
        });

        const close = () => overlay.remove();
        overlay.addEventListener('click', (e) => {
            if (e.target === overlay && cfg.backdropClose !== false) cfg.onCancel?.();
        });
        const onKeydown = (e) => {
            if (e.key === 'Escape' && cfg.escClose !== false) cfg.onCancel?.();
            if (e.key === 'Enter' && cfg.onEnter) cfg.onEnter();
        };
        document.addEventListener('keydown', onKeydown);
        const destroy = () => {
            document.removeEventListener('keydown', onKeydown);
            close();
        };
        host.appendChild(overlay);
        requestAnimationFrame(() => overlay.classList.add('active'));
        return { overlay, errEl, destroy };
    };

    const alertModal = (message, opts) => new Promise((resolve) => {
        const modal = showModal({
            title: opts?.title || '提示',
            message,
            buttons: [
                {
                    text: opts?.okText || '确定',
                    className: opts?.okClassName || 'btn btn-primary',
                    onClick: () => {
                        modal.destroy();
                        resolve(true);
                    }
                }
            ],
            onCancel: () => {
                modal.destroy();
                resolve(true);
            }
        });
    });

    const confirmModal = (message, opts) => new Promise((resolve) => {
        const modal = showModal({
            title: opts?.title || '确认',
            message,
            buttons: [
                {
                    text: opts?.cancelText || '取消',
                    className: opts?.cancelClassName || 'btn btn-outline',
                    onClick: () => {
                        modal.destroy();
                        resolve(false);
                    }
                },
                {
                    text: opts?.okText || '确定',
                    className: opts?.okClassName || 'btn btn-primary',
                    onClick: () => {
                        modal.destroy();
                        resolve(true);
                    }
                }
            ],
            onCancel: () => {
                modal.destroy();
                resolve(false);
            }
        });
    });

    const promptModal = (message, opts) => new Promise((resolve) => {
        const body = document.createElement('div');
        const desc = document.createElement('div');
        desc.className = 'ui-dialog-desc';
        desc.textContent = String(message ?? '');
        const input = document.createElement('input');
        input.type = opts?.type === 'number' ? 'number' : 'text';
        input.className = 'form-input';
        input.placeholder = String(opts?.placeholder || '');
        input.value = String(opts?.defaultValue ?? '');
        if (opts?.min != null) input.min = String(opts.min);
        if (opts?.max != null) input.max = String(opts.max);
        if (opts?.step != null) input.step = String(opts.step);
        body.appendChild(desc);
        body.appendChild(input);

        const validate = (v) => {
            if (!opts?.validator) return { ok: true, msg: '' };
            try {
                const res = opts.validator(v);
                if (res === true) return { ok: true, msg: '' };
                if (typeof res === 'string') return { ok: false, msg: res };
                if (res && typeof res === 'object') return { ok: !!res.ok, msg: String(res.msg || '') };
                return { ok: false, msg: '输入不合法' };
            } catch {
                return { ok: false, msg: '输入不合法' };
            }
        };

        const modal = showModal({
            title: opts?.title || '请输入',
            bodyNode: body,
            buttons: [
                {
                    text: opts?.cancelText || '取消',
                    className: opts?.cancelClassName || 'btn btn-outline',
                    onClick: () => {
                        modal.destroy();
                        resolve(null);
                    }
                },
                {
                    text: opts?.okText || '确定',
                    className: opts?.okClassName || 'btn btn-primary',
                    onClick: () => {
                        const v = String(input.value ?? '').trim();
                        const r = validate(v);
                        if (!r.ok) {
                            if (modal.errEl) modal.errEl.textContent = r.msg || '输入不合法';
                            return;
                        }
                        modal.destroy();
                        resolve(v);
                    }
                }
            ],
            onCancel: () => {
                modal.destroy();
                resolve(null);
            },
            onEnter: () => {
                const okBtn = modal.overlay.querySelector('.btn.btn-primary');
                okBtn?.click?.();
            }
        });

        setTimeout(() => input.focus(), 0);
    });

    window.UiDialog = {
        toast: showToast,
        alert: alertModal,
        confirm: confirmModal,
        prompt: promptModal
    };
})();
