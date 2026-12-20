(function () {
  if (!Auth.current()) return;
  UI.renderSidebar('employees'); UI.showFlash();
  const $ = id => document.getElementById(id);
  const tbody = $('employee-table').querySelector('tbody');
  let pendingDelete = null;
  Store.DEPARTMENTS.forEach(d => $('department-filter').insertAdjacentHTML('beforeend', `<option value="${d}">${d}</option>`));

  function matches(e) {
    const dept = $('department-filter').value, q = $('search-input').value.trim().toLowerCase();
    if (dept && e.department !== dept) return false;
    return !q || [e.id, e.name, e.email, e.designation, e.department].some(v => v.toLowerCase().includes(q));
  }
  function render() {
    const all = Store.all(), list = all.filter(matches);
    tbody.innerHTML = list.map(e => `<tr data-id="${e.id}">
      <td class="c-id">${e.id}</td>
      <td class="c-name"><span class="avatar" aria-hidden="true">${UI.esc(UI.initials(e.name))}</span><span class="name-text">${UI.esc(e.name)}</span></td>
      <td class="c-email">${UI.esc(e.email)}</td><td class="c-department">${UI.esc(e.department)}</td><td class="c-designation">${UI.esc(e.designation)}</td>
      <td class="c-status"><span class="chip ${e.status === 'Active' ? 'active' : 'leave'}">${e.status}</span></td>
      <td class="actions"><a class="btn small btn-view" href="employee-view.html?id=${e.id}">View</a><a class="btn small btn-edit" href="employee-form.html?id=${e.id}">Edit</a><button class="btn small danger btn-delete" type="button">Delete</button></td></tr>`).join('');
    $('empty-state').hidden = list.length > 0;
    $('result-count').textContent = `Showing ${list.length} of ${all.length} employees`;
  }
  $('search-input').addEventListener('input', render);
  $('department-filter').addEventListener('change', render);
  $('search-btn').addEventListener('click', render);
  $('clear-btn').addEventListener('click', () => { $('search-input').value = ''; $('department-filter').value = ''; render(); $('search-input').focus(); });

  tbody.addEventListener('click', ev => {
    const btn = ev.target.closest('.btn-delete'); if (!btn) return;
    const e = Store.get(btn.closest('tr').dataset.id); if (!e) return;
    pendingDelete = e;
    $('delete-modal-text').textContent = `Delete ${e.name} (${e.id})? This cannot be undone.`;
    $('delete-modal').hidden = false; $('cancel-delete').focus();
  });
  const closeModal = () => { $('delete-modal').hidden = true; pendingDelete = null; };
  $('cancel-delete').addEventListener('click', closeModal);
  document.addEventListener('keydown', ev => { if (ev.key === 'Escape' && !$('delete-modal').hidden) closeModal(); });
  $('confirm-delete').addEventListener('click', () => {
    if (!pendingDelete) return;
    const { id, name } = pendingDelete; Store.remove(id); closeModal(); render();
    UI.toast(`Employee ${name} (${id}) deleted.`);
  });
  render();
})();
