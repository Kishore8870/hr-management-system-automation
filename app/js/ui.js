const UI = (() => {
  const MONTHS = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'];
  const FLASH = 'hrms.flash';
  const esc = s => String(s).replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
  function formatINR(n) {
    const s = String(Math.round(n)); const last3 = s.slice(-3); const rest = s.slice(0, -3).replace(/\B(?=(\d{2})+(?!\d))/g, ',');
    return '\u20B9' + (rest ? rest + ',' + last3 : last3);
  }
  function formatDate(iso) { const [y, m, d] = iso.split('-'); return `${d} ${MONTHS[Number(m) - 1]} ${y}`; }
  const initials = name => name.split(/\s+/).filter(Boolean).slice(0, 2).map(w => w[0].toUpperCase()).join('');
  function toast(message, type) {
    let t = document.getElementById('toast');
    if (!t) { t = document.createElement('div'); t.id = 'toast'; t.setAttribute('role', 'status'); document.body.appendChild(t); }
    t.className = 'toast' + (type === 'error' ? ' error' : ''); t.textContent = message; t.hidden = false;
    clearTimeout(t._timer); t._timer = setTimeout(() => { t.hidden = true; }, 5000);
  }
  const flash = message => sessionStorage.setItem(FLASH, message);
  function showFlash() { const m = sessionStorage.getItem(FLASH); if (m) { sessionStorage.removeItem(FLASH); toast(m); } }
  function renderSidebar(active) {
    const user = Auth.current();
    const link = (key, href, label) => `<a id="nav-${key}" href="${href}"${active === key ? ' aria-current="page"' : ''}>${label}</a>`;
    document.getElementById('sidebar').innerHTML =
      `<div class="brand"><span class="mark">PD</span><span>PeopleDesk</span></div>
       <nav aria-label="Main">${link('dashboard', 'dashboard.html', 'Dashboard')}${link('employees', 'employees.html', 'Employees')}${link('add', 'employee-form.html', 'Add employee')}</nav>
       <div class="userbox"><span>Signed in as <strong id="current-user">${esc(user.displayName)}</strong></span>
       <button id="logout-btn" class="btn ghost small" type="button">Sign out</button></div>`;
    document.getElementById('logout-btn').addEventListener('click', Auth.logout);
  }
  return { esc, formatINR, formatDate, initials, toast, flash, showFlash, renderSidebar };
})();
