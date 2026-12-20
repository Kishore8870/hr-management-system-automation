(function () {
  if (!Auth.current()) return;
  UI.renderSidebar('dashboard'); UI.showFlash();
  const emps = Store.all();
  const byDept = {}; emps.forEach(e => { byDept[e.department] = (byDept[e.department] || 0) + 1; });
  const $ = id => document.getElementById(id);
  $('welcome').textContent = 'Welcome back, ' + Auth.current().displayName;
  $('stat-total').textContent = emps.length;
  $('stat-active').textContent = emps.filter(e => e.status === 'Active').length;
  $('stat-departments').textContent = Object.keys(byDept).length;
  $('stat-payroll').textContent = UI.formatINR(emps.reduce((s, e) => s + e.salary, 0) / 12);

  const recent = [...emps].sort((a, b) => b.joinDate.localeCompare(a.joinDate)).slice(0, 5);
  $('recent-hires').querySelector('tbody').innerHTML = recent.map(e =>
    `<tr data-id="${e.id}"><td class="c-name">${UI.esc(e.name)}</td><td>${UI.esc(e.department)}</td><td>${UI.formatDate(e.joinDate)}</td></tr>`).join('');

  const rows = Object.entries(byDept).sort((a, b) => b[1] - a[1] || a[0].localeCompare(b[0]));
  const max = rows.length ? rows[0][1] : 1;
  $('dept-breakdown').innerHTML = rows.map(([d, n]) =>
    `<li data-dept="${UI.esc(d)}"><span class="dept-name">${UI.esc(d)}</span><span class="bar"><i style="width:${(n / max) * 100}%"></i></span><strong class="dept-count">${n}</strong></li>`).join('');
})();
