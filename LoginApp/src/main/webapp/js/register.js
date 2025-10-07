// toggle show password
document.getElementById('showPassword').addEventListener('change', function () {
  const pass1 = document.getElementById('password');
  const pass2 = document.getElementById('confirmPassword');
  const type = this.checked ? 'text' : 'password';
  pass1.type = type;
  pass2.type = type;
});

document.getElementById('registerForm').addEventListener('submit', async function (e) {
  e.preventDefault();
  const messageDiv = document.getElementById('message');
  const username = document.getElementById('username').value.trim();
  const password = document.getElementById('password').value.trim();
  const confirmPassword = document.getElementById('confirmPassword').value.trim();

  if (!username || !password || !confirmPassword) {
    messageDiv.textContent = "All fields are required.";
    messageDiv.style.color = "orange";
    return;
  }
  if (password !== confirmPassword) {
    messageDiv.textContent = "Passwords do not match.";
    messageDiv.style.color = "red";
    return;
  }

  const params = new URLSearchParams();
  params.append("username", username);
  params.append("password", password);

  try {
    const response = await fetch("register", {
      method: "POST",
      headers: {"Content-Type": "application/x-www-form-urlencoded;charset=UTF-8"},
      body: params.toString()
    });

    const data = await response.json().catch(() => ({}));

    if (response.status === 201) {
      messageDiv.style.color = "green";
      messageDiv.textContent = data.message || "Registered successfully!";
      setTimeout(() => window.location.href = "index.html", 1500);
    } else {
      messageDiv.style.color = "red";
      messageDiv.textContent = data.message || "Error occurred.";
    }
  } catch (err) {
    messageDiv.style.color = "red";
    messageDiv.textContent = "Network/server error.";
    console.error(err);
  }
});
