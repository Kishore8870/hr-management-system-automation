/* Data layer: employees are persisted in the browser's localStorage. */
const Store = (() => {
  const KEY = 'hrms.employees';
  const DEPARTMENTS = ['Engineering', 'Finance', 'Human Resources', 'Marketing', 'Operations', 'Sales'];
  const STATUSES = ['Active', 'On Leave'];
  const mk = (id, name, dept, role, salary, join, status, phone) => ({
    id, name, email: name.toLowerCase().replace(/ /g, '.') + '@peopledesk.test', phone,
    department: dept, designation: role, salary, joinDate: join, status
  });
  const SEED = [
    mk('EMP001', 'Aarav Sharma', 'Engineering', 'Software Engineer', 720000, '2021-06-14', 'Active', '9876543210'),
    mk('EMP002', 'Priya Nair', 'Human Resources', 'HR Executive', 480000, '2020-02-03', 'Active', '9876501234'),
    mk('EMP003', 'Karthik Raman', 'Finance', 'Accountant', 520000, '2019-11-25', 'Active', '9812345678'),
    mk('EMP004', 'Meera Iyer', 'Engineering', 'QA Engineer', 600000, '2022-01-10', 'Active', '9898989898'),
    mk('EMP005', 'Rohan Mehta', 'Sales', 'Sales Manager', 850000, '2018-08-01', 'Active', '9700011122'),
    mk('EMP006', 'Divya Krishnan', 'Marketing', 'Content Strategist', 450000, '2023-03-20', 'Active', '9600022233'),
    mk('EMP007', 'Suresh Kumar', 'Operations', 'Operations Lead', 780000, '2017-05-15', 'On Leave', '9500033344'),
    mk('EMP008', 'Anjali Verma', 'Engineering', 'DevOps Engineer', 900000, '2020-09-07', 'Active', '9400044455')
  ];
  function write(list) { localStorage.setItem(KEY, JSON.stringify(list)); }
  function all() {
    const raw = localStorage.getItem(KEY);
    if (raw === null) { write(SEED); return SEED.map(e => ({ ...e })); }
    try { return JSON.parse(raw); } catch (_) { return []; }
  }
  const COUNTER_KEY = 'hrms.lastId';
  const numeric = id => parseInt(id.replace('EMP', ''), 10) || 0;
  /** IDs are never reused: the next ID is one above the highest ID ever issued, even if that employee was deleted. */
  function nextId() {
    const maxExisting = all().reduce((m, e) => Math.max(m, numeric(e.id)), 0);
    const last = Math.max(Number(localStorage.getItem(COUNTER_KEY)) || 0, maxExisting);
    return 'EMP' + String(last + 1).padStart(3, '0');
  }
  return {
    DEPARTMENTS, STATUSES, all, nextId,
    get: id => all().find(e => e.id === id) || null,
    emailExists: (email, exceptId) => all().some(e => e.email.toLowerCase() === email.toLowerCase() && e.id !== exceptId),
    add(data) { const list = all(); const emp = { id: nextId(), ...data }; list.push(emp); write(list); localStorage.setItem(COUNTER_KEY, String(numeric(emp.id))); return emp; },
    update(id, data) { const list = all(); const i = list.findIndex(e => e.id === id); if (i < 0) return null; list[i] = { ...list[i], ...data, id }; write(list); return list[i]; },
    remove(id) { const list = all(); const highest = list.reduce((m, e) => Math.max(m, numeric(e.id)), 0); localStorage.setItem(COUNTER_KEY, String(Math.max(Number(localStorage.getItem(COUNTER_KEY)) || 0, highest))); const next = list.filter(e => e.id !== id); write(next); return next.length !== list.length; }
  };
})();
