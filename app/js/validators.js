const Validators = (() => {
  const EMAIL = /^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\.[A-Za-z0-9-]+)*\.[A-Za-z]{2,}$/;
  const NAME = /^[A-Za-z][A-Za-z .'-]*$/;
  const pad = n => String(n).padStart(2, '0');
  const todayIso = () => { const d = new Date(); return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`; };
  function validDate(s) {
    if (!/^\d{4}-\d{2}-\d{2}$/.test(s)) return false;
    const [y, m, d] = s.split('-').map(Number); const dt = new Date(y, m - 1, d);
    return dt.getFullYear() === y && dt.getMonth() === m - 1 && dt.getDate() === d;
  }
  /** Returns an object of { field: message } - empty when the data is valid. */
  function validateEmployee(d, exceptId) {
    const e = {};
    if (!d.name) e.name = 'Full name is required.';
    else if (d.name.length < 2 || d.name.length > 50) e.name = 'Full name must be 2 to 50 characters.';
    else if (!NAME.test(d.name)) e.name = 'Full name can contain only letters, spaces, apostrophes, dots and hyphens.';

    if (!d.email) e.email = 'Email address is required.';
    else if (d.email.length > 100 || !EMAIL.test(d.email)) e.email = 'Enter a valid email address.';
    else if (Store.emailExists(d.email, exceptId)) e.email = 'An employee with this email already exists.';

    if (!d.phone) e.phone = 'Phone number is required.';
    else if (!/^[6-9]\d{9}$/.test(d.phone)) e.phone = 'Phone number must be 10 digits starting with 6, 7, 8 or 9.';

    if (!d.department) e.department = 'Select a department.';

    if (!d.designation) e.designation = 'Designation is required.';
    else if (d.designation.length < 2 || d.designation.length > 50) e.designation = 'Designation must be 2 to 50 characters.';

    if (d.salary === '') e.salary = 'Salary is required.';
    else if (!/^\d+$/.test(d.salary)) e.salary = 'Salary must be a whole number.';
    else if (Number(d.salary) <= 0) e.salary = 'Salary must be greater than zero.';
    else if (Number(d.salary) > 10000000) e.salary = 'Salary cannot exceed 10,000,000.';

    if (!d.joinDate) e.joinDate = 'Join date is required.';
    else if (!validDate(d.joinDate)) e.joinDate = 'Enter a valid join date.';
    else if (d.joinDate > todayIso()) e.joinDate = 'Join date cannot be in the future.';
    else if (d.joinDate < '1990-01-01') e.joinDate = 'Join date cannot be before 01 Jan 1990.';
    return e;
  }
  return { validateEmployee };
})();
