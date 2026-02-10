// js/login.js

document.addEventListener("DOMContentLoaded", () => {
  const loginForm = document.getElementById("loginForm");

  if (!loginForm) return;

  loginForm.addEventListener("submit", async (e) => {
    e.preventDefault();

    const formData = new FormData(loginForm);
    const credentials = {
      email:    formData.get("email"),
      password: formData.get("password")
    };

    try {
      // 1) Authenticate and get JWT
      const response = await fetch("http://localhost:8080/api/auth/login", {
        method:  "POST",
        headers: { "Content-Type": "application/json" },
        body:    JSON.stringify(credentials)
      });

      const result = await response.json().catch(() => ({}));

      if (response.ok && result.token) {
        // 2) Store the token
        localStorage.setItem("token", result.token);

        // 3) Fetch the current user's profile to get their ID
        const profileRes = await fetch("http://localhost:8080/api/auth/me", {
          headers: {
            "Content-Type":  "application/json",
            "Authorization": `Bearer ${result.token}`
          }
        });

        if (profileRes.ok) {
          const me = await profileRes.json();
          localStorage.setItem("userId", me.id);
        } else {
          console.warn("Could not fetch user profile:", await profileRes.text());
        }

        // 4) Redirect to dashboard
        window.location.href = "dashboard.html";

      } else {
        alert(result.message || "Login failed. Please check your credentials.");
      }
    } catch (err) {
      console.error("Login error:", err);
      alert("Something went wrong. Please try again later.");
    }
  });
});
