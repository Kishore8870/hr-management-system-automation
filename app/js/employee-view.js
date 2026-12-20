(function () {
  if (!Auth.current()) return;
  UI.renderSidebar('employees');
  const $ = id => document.getElementById(id);
  const id = new URLSearchParams(location.search).get('id');
  const e = id ? Store.get(id) : null;
  if (!e) { $('details-panel').hidden = true; $('not-found').hidden = false; $('edit-btn').hidden = true; return; }
  $('view-heading').textContent = e.name; $('view-subtitle').textContent = `${e.designation}, ${e.department}`;
  $('edit-btn').href = 'employee-form.html?id=' + e.id;
  $('view-id').textContent = e.id; $('view-name').textContent = e.name; $('view-email').textContent = e.email; $('view-phone').textContent = e.phone;
  $('view-department').textContent = e.department; $('view-designation').textContent = e.designation;
  $('view-salary').textContent = UI.formatINR(e.salary); $('view-joindate').textContent = UI.formatDate(e.joinDate); $('view-status').textContent = e.status;
})();
