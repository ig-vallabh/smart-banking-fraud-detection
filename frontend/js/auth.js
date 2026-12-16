const API_BASE = window.APP_CONFIG.API_BASE_URL;

function showAuthError(message) {
  const box = document.getElementById("authAlert");
  if (!box) return;
  box.textContent = message;
  box.classList.remove("d-none");
}

function saveSessionAndRedirect(data) {
  localStorage.setItem("jwt_token", data.token);
  localStorage.setItem("auth_user", JSON.stringify({
    username: data.username,
    fullName: data.fullName,
    role: data.role
  }));
  window.location.href = "index.html";
}

const loginForm = document.getElementById("loginForm");
if (loginForm) {
  loginForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    const username = document.getElementById("username").value.trim();
    const password = document.getElementById("password").value;

    try {
      const res = await fetch(`${API_BASE}/auth/login`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ username, password })
      });
      const data = await res.json();
      if (!res.ok) {
        showAuthError(data.error || "Login failed. Check your credentials.");
        return;
      }
      saveSessionAndRedirect(data);
    } catch (err) {
      showAuthError("Cannot reach Java backend on http://localhost:8080. Make sure Spring Boot is running.");
    }
  });
}

const registerForm = document.getElementById("registerForm");
if (registerForm) {
  registerForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    const fullName = document.getElementById("fullName").value.trim();
    const username = document.getElementById("username").value.trim();
    const email = document.getElementById("email").value.trim();
    const password = document.getElementById("password").value;

    try {
      const res = await fetch(`${API_BASE}/auth/register`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ fullName, username, email, password })
      });
      const data = await res.json();
      if (!res.ok) {
        showAuthError(data.error || "Registration failed.");
        return;
      }
      saveSessionAndRedirect(data);
    } catch (err) {
      showAuthError("Cannot reach Java backend on http://localhost:8080. Make sure Spring Boot is running.");
    }
  });
}
