document.addEventListener("DOMContentLoaded", () => {
    const signupForm = document.getElementById("signupForm");
  
    if (signupForm) {
      signupForm.addEventListener("submit", async (e) => {
        e.preventDefault();
  
        const formData = new FormData(signupForm);
        const user = {
          firstName: formData.get("firstName"),
          lastName: formData.get("lastName"),
          email: formData.get("email"),
          password: formData.get("password")
        };
  
        try {
          const response = await fetch("http://localhost:8080/api/auth/register", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(user)
          });
  
          const result = await response.json();
  
          if (response.ok) {
            alert("Account created successfully! Please log in.");
            window.location.href = "index.html";
          } else {
            alert(result.message || "Signup failed. Please try again.");
          }
        } catch (error) {
          console.error("Signup error:", error);
          alert("Something went wrong. Please try again later.");
        }
      });
    }
});
