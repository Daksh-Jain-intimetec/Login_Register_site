// Fetch user details from servlet
async function loadUserDetails() {
  try {
    const response = await fetch('welcomeData');
    const data = await response.json();

    if (response.status === 200) {
      document.getElementById("accId").textContent = data.account_id;
      document.getElementById("fullName").textContent = data.firstName + " " + data.lastName;
      document.getElementById("email").textContent = data.email;
      document.getElementById("phone").textContent = data.phone;
      document.getElementById("welcomeh1").textContent = "Welcome, " + data.firstName + "!";
    } else {
      document.getElementById("userDetails").innerHTML =
        `<p style="color:red;">${data.message}</p>`;
    }
  } catch (err) {
    document.getElementById("userDetails").innerHTML =
      "<p style='color:red;'>Error loading details.</p>";
    console.error(err);
  }
}

// Handle logout
document.getElementById("logoutBtn").addEventListener("click", async () => {
  try {
    const response = await fetch('logout', { method: 'POST' });
    const data = await response.json();

    if (response.status === 200) {
      alert(data.message || "Logged out.");
      window.location.href = "index.html"; // back to login
    } else {
      alert("Logout failed: " + (data.message || response.status));
    }
  } catch (err) {
    alert("Error logging out.");
    console.error(err);
  }
});

// Load details when page opens
loadUserDetails();
