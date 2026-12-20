(function () {
  if (!Auth.current()) return;
  const $ = id => document.getElementById(id);
  const id = new URLSearchParams(location.search).get('id');
  const existing = id ? Store.get(id) : null;
  UI.renderSidebar(id ? 'employees' : 'add');
  Store.DEPARTMENTS.forEach(d => $('emp-department').insertAdjacentHTML('beforeend', `<option value="${d}">${d}</option>`));
  Store.STATUSES.forEach(s => $('emp-status').insertAdjacentHTML('beforeend', `<option value="${s}">${s}</option>`));
  const FIELDS = { name: 'emp-name', email: 'emp-email', phone: 'emp-phone', department: 'emp-department', designation: 'emp-designation', salary: 'emp-salary', joinDate: 'emp-joindate' };

  if (id && !existing) { $('employee-form').hidden = true; $('not-found').hidden = false; $('form-title').textContent = 'Edit employee'; $('form-subtitle').textContent = ''; return; }
  if (existing) {
    $('form-title').textContent = 'Edit employee'; $('form-subtitle').textContent = 'Update the details and save.';
    $('id-row').hidden = false; $('id-spacer').hidden = false; $('emp-id').value = existing.id;
    Object.entries(FIELDS).forEach(([k, el]) => { $(el).value = existing[k]; });
    $('emp-status').value = existing.status;
  }
  const read = () => {
    const v = k => $(FIELDS[k]).value.trim();
    return { name: v('name').replace(/\s+/g, ' '), email: v('email'), phone: v('phone'), department: v('department'), designation: v('designation').replace(/\s+/g, ' '), salary: v('salary'), joinDate: $('emp-joindate').value, status: $('emp-status').value };
  };
  function showErrors(errors) {
    Object.keys(FIELDS).forEach(k => { $('err-' + k).textContent = errors[k] || ''; $(FIELDS[k]).setAttribute('aria-invalid', String(Boolean(errors[k]))); });
  }
  Object.entries(FIELDS).forEach(([k, el]) => $(el).addEventListener('input', () => { $('err-' + k).textContent = ''; $(el).setAttribute('aria-invalid', 'false'); }));

  $('employee-form').addEventListener('submit', ev => {
    ev.preventDefault();
    const data = read(), errors = Validators.validateEmployee(data, existing && existing.id);
    showErrors(errors);
    const firstBad = Object.keys(FIELDS).find(k => errors[k]);
    if (firstBad) { $(FIELDS[firstBad]).focus(); return; }
    data.salary = Number(data.salary);
    if (existing) { Store.update(existing.id, data); UI.flash(`Employee ${data.name} (${existing.id}) updated successfully.`); }
    else { const e = Store.add(data); UI.flash(`Employee ${e.name} (${e.id}) added successfully.`); }
    location.href = 'employees.html';
  });
})();
