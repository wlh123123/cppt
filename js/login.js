document.addEventListener('DOMContentLoaded', () => {
  const form = document.getElementById('login-form');
  const usernameEl = document.getElementById('login-username');
  const passwordEl = document.getElementById('login-password');
  const submitEl = document.getElementById('login-submit');
  const tipEl = document.getElementById('login-tip');
  if (!form || !usernameEl || !passwordEl || !submitEl) return;

  const params = new URLSearchParams(location.search || '');
  const returnUrl = params.get('returnUrl') || '';

  const API_BASE = (location.protocol === 'file:' || location.origin === 'null') ? 'http://localhost:8080' : '';
  const API_CREDENTIALS = API_BASE ? 'omit' : 'include';

  const setTip = (msg) => { if (tipEl) tipEl.textContent = String(msg || ''); };

  const doRedirect = (role) => {
    if (returnUrl) {
      location.href = returnUrl;
      return;
    }
    if (String(role || '') === 'student') {
      location.href = 'microcourse-home.html?role=student';
      return;
    }
    location.href = 'index.html';
  };

  form.addEventListener('submit', async (e) => {
    e.preventDefault();
    const username = String(usernameEl.value || '').trim();
    const password = String(passwordEl.value || '');
    if (!username || !password) return;
    submitEl.disabled = true;
    setTip('正在登录...');
    try {
      const res = await fetch(`${API_BASE}/api/auth/login`, {
        method: 'POST',
        credentials: API_CREDENTIALS,
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username, password })
      });
      const text = await res.text();
      let json;
      try { json = JSON.parse(text); } catch { json = null; }
      if (!res.ok || !json || json.code !== 0) throw new Error(json?.message || `HTTP ${res.status}`);
      const data = json.data || {};
      sessionStorage.setItem('tokenName', String(data.tokenName || 'satoken'));
      sessionStorage.setItem('tokenValue', String(data.tokenValue || ''));
      sessionStorage.setItem('userRole', String(data.role || ''));
      sessionStorage.setItem('userId', String(data.userId || ''));
      sessionStorage.setItem('username', String(data.username || ''));
      sessionStorage.setItem('displayName', String(data.name || ''));
      if (String(data.role || '') !== 'student') sessionStorage.setItem('graderId', String(data.userId || ''));
      setTip('');
      doRedirect(String(data.role || ''));
    } catch (err) {
      setTip(`登录失败：${err?.message || err}`);
      submitEl.disabled = false;
    }
  });
});

