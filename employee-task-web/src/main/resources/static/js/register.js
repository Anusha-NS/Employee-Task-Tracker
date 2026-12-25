/**
 * Handles new employee registration form validation, password visibility toggle,
 * and POST /api/auth/register before redirecting back to the login page.
 */
(function () {
    "use strict";

    document.addEventListener("DOMContentLoaded", function () {
        const form = document.getElementById("registerForm");
        const nameInput = document.getElementById("registerName");
        const emailInput = document.getElementById("registerEmail");
        const passwordInput = document.getElementById("registerPassword");
        const nameError = document.getElementById("registerNameError");
        const emailError = document.getElementById("registerEmailError");
        const passwordError = document.getElementById("registerPasswordError");
        const formError = document.getElementById("registerFormError");
        const toggleBtn = document.getElementById("toggleRegisterPasswordBtn");
        const submitBtn = document.getElementById("registerSubmitBtn");

        if (toggleBtn && passwordInput) {
            toggleBtn.addEventListener("click", function () {
                const isPassword = passwordInput.type === "password";
                passwordInput.type = isPassword ? "text" : "password";
                toggleBtn.setAttribute("aria-label", isPassword ? "Hide password" : "Show password");
            });
        }

        function clearErrors() {
            nameError.textContent = "";
            emailError.textContent = "";
            passwordError.textContent = "";
            nameInput.classList.remove("is-invalid");
            emailInput.classList.remove("is-invalid");
            passwordInput.classList.remove("is-invalid");
            formError.textContent = "";
            formError.classList.remove("visible");
        }

        function validateForm() {
            let valid = true;
            const name = nameInput.value.trim();
            const email = emailInput.value.trim();
            const password = passwordInput.value;

            if (!name) {
                nameError.textContent = "Full name is required.";
                nameInput.classList.add("is-invalid");
                valid = false;
            }

            if (!email) {
                emailError.textContent = "Email address is required.";
                emailInput.classList.add("is-invalid");
                valid = false;
            } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
                emailError.textContent = "Please enter a valid email address.";
                emailInput.classList.add("is-invalid");
                valid = false;
            }

            if (!password) {
                passwordError.textContent = "Password is required.";
                passwordInput.classList.add("is-invalid");
                valid = false;
            } else if (password.length < 6) {
                passwordError.textContent = "Password must be at least 6 characters.";
                passwordInput.classList.add("is-invalid");
                valid = false;
            }

            return valid;
        }

        if (form) {
            form.addEventListener("submit", async function (event) {
                event.preventDefault();
                clearErrors();

                if (!validateForm()) {
                    window.showWarning("Please fill in all required fields.");
                    return;
                }

                submitBtn.disabled = true;
                try {
                    await window.apiRequest("/api/auth/register", {
                        method: "POST",
                        body: {
                            employeeName: nameInput.value.trim(),
                            email: emailInput.value.trim(),
                            password: passwordInput.value
                        },
                        loaderMessage: "Creating account...",
                        skipAuthRedirect: true
                    });

                    window.location.href = window.getContextPath() + "/login?registered=true";
                } catch (err) {
                    const message = err.message || "Unable to register account.";
                    formError.textContent = message;
                    formError.classList.add("visible");
                    window.showError(message);
                    submitBtn.disabled = false;
                }
            });
        }
    });
})();
