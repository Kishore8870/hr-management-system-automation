/* Demo authentication. Credentials are intentionally visible on the login page. */
const Auth = (() => {
  const KEY = 'hrms.session';
  const USERS = [{ username: 'admin', password: 'Admin@123', displayName: 'Admin' }];
  const current = () => { try { return JSON.parse(localStorage.getItem(KEY)); } catch (_) { return null; } };
  const redirect = () => location.replace('index.html?reason=login-required');
  return {
    current,
    login(username, password) {
      const user = USERS.find(u => u.username === username.trim().toLowerCase() && u.password === password);
      if (!user) return null;
      localStorage.setItem(KEY, JSON.stringify({ username: user.username, displayName: user.displayName }));
      return user;
    },
    logout() { localStorage.removeItem(KEY); location.href = 'index.html?reason=signed-out'; },
    require() {
      window.addEventListener('pageshow', e => { if (e.persisted && !current()) redirect(); });
      if (current()) return true;
      redirect(); return false;
    }
  };
})();
