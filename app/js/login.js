(function () {
  if (Auth.current()) { location.replace('dashboard.html'); return; }
  const $ = id => document.getElementById(id);
  const reasons = { 'login-required': 'Please sign in to continue.', 'signed-out': 'You have been signed out.' };
  const note = reasons[new URLSearchParams(location.search).get('reason')];
  if (note) { $('login-info').textContent = note; $('login-info').hidden = false; }

  $('login-form').addEventListener('submit', ev => {
    ev.preventDefault();
    const u = $('username').value.trim(), p = $('password').value;
    $('err-username').textContent = u ? '' : 'Username is required.';
    $('err-password').textContent = p ? '' : 'Password is required.';
    $('login-error').hidden = true;
    $('username').setAttribute('aria-invalid', String(!u)); $('password').setAttribute('aria-invalid', String(!p));
    if (!u || !p) return;
    if (Auth.login(u, p)) { location.href = 'dashboard.html'; return; }
    $('login-error').textContent = 'Invalid username or password.'; $('login-error').hidden = false;
    $('password').value = '';
  });
})();
