document.addEventListener('DOMContentLoaded', () => {
  const form = document.getElementById('LoginForm');
  const usernameEl = document.getElementById('username');
  const passwordEl = document.getElementById('password');
  const showPwdEl = document.getElementById('showPassword');
  const messageDiv = document.getElementById('message');
  const registerBtn = document.getElementById('registerBtn');

  if (!form || !usernameEl || !passwordEl || !showPwdEl || !messageDiv) {
    console.error('Missing required elements: check IDs (LoginForm, username, password, showPassword, message).');
    return;
  }

  // initialize password visibility according to checkbox state
  passwordEl.type = showPwdEl.checked ? 'text' : 'password';

  // Toggle show/hide password
  showPwdEl.addEventListener('change', (e) => {
    passwordEl.type = e.target.checked ? 'text' : 'password';
  });

  // Register button navigation
  if (registerBtn) {
    registerBtn.addEventListener('click', () => {
      window.location.href = 'register.html';
    });
  }

  // Handle login form submit via AJAX
  form.addEventListener('submit', async (e) => {
    e.preventDefault(); // crucial: prevents page reload and avoids inputs being cleared

    // get values (trim username, DO NOT trim password so leading/trailing spaces count if user intended them)
    const username = usernameEl.value.trim();
    const password = passwordEl.value; // keep exact

    // basic client-side validation
    if (!username || !password) {
      messageDiv.textContent = 'Username and password are required.';
      messageDiv.style.color = 'orange';
      // do NOT clear fields
      if (!username) usernameEl.focus();
      else passwordEl.focus();
      return;
    }

    // build body
    const body = new URLSearchParams();
    body.append('username', username);
    body.append('password', password);

    try {
      const response = await fetch('login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8' },
        body: body.toString()
      });

      // parse JSON safely
      const data = await response.json().catch(() => ({}));

      if (response.status === 200) {
        messageDiv.style.color = 'green';
        messageDiv.textContent = data.message || 'Login successful.';
        // Optional: clear fields on success (comment out if you don't want that)
        // usernameEl.value = '';
        // passwordEl.value = '';
        // Redirect after a short delay so user sees the message
        setTimeout(() => window.location.href = 'welcome.html', 900);
      } else if (response.status === 400) {
        messageDiv.style.color = 'orange';
        messageDiv.textContent = data.message || 'Bad request (missing fields).';
        // keep inputs intact, focus password for retry
        passwordEl.focus();
        passwordEl.select();
      } else if (response.status === 401) {
        messageDiv.style.color = 'red';
        messageDiv.textContent = data.message || 'Invalid username or password.';
        // keep inputs intact, focus password for retry
        passwordEl.focus();
        passwordEl.select();
      } else if (response.status === 429) {
        messageDiv.style.color = 'red';
        messageDiv.textContent = data.message || 'Too many attempts. Try later.';
        // keep inputs intact
      } else {
        messageDiv.style.color = 'red';
        messageDiv.textContent = data.message || `Error: ${response.status}`;
      }
    } catch (err) {
      messageDiv.style.color = 'red';
      messageDiv.textContent = 'Network error or server unreachable.';
      console.error(err);
      // keep inputs intact
    }
  });
});
