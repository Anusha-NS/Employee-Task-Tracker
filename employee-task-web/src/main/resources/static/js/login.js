/**
 * Handles employee login page validation, password show/hide toggle,
 * status toast messages (registered/logout/expired), and POST /api/auth/login.
 */
(function () {
    "use strict";

    document.addEventListener("DOMContentLoaded", function () {
        const body = document.body;
        const form = document.getElementById("loginForm");
        const emailInput = document.getElementById("email");
        const passwordInput = document.getElementById("password");
        const emailError = document.getElementById("emailError");
        const passwordError = document.getElementById("passwordError");
        const formError = document.getElementById("loginFormError");
        const toggleBtn = document.getElementById("togglePasswordBtn");
        const submitBtn = document.getElementById("loginSubmitBtn");

        if (body.dataset.registered === "true") {
            window.showSuccess("Account created successfully! Please sign in.");
        } else if (body.dataset.logout === "true") {
            window.showSuccess("You have been logged out successfully.");
        } else if (body.dataset.expired === "true") {
            window.showWarning("Your session has expired. Please sign in again.");
        }

        if (toggleBtn && passwordInput) {
            toggleBtn.addEventListener("click", function () {
                const isPassword = passwordInput.type === "password";
                passwordInput.type = isPassword ? "text" : "password";
                toggleBtn.setAttribute("aria-label", isPassword ? "Hide password" : "Show password");
            });
        }

        function clearErrors() {
            emailError.textContent = "";
            passwordError.textContent = "";
            emailInput.classList.remove("is-invalid");
            passwordInput.classList.remove("is-invalid");
            formError.textContent = "";
            formError.classList.remove("visible");
        }

        function validateForm() {
            let valid = true;
            const email = emailInput.value.trim();
            const password = passwordInput.value;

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
                    await window.apiRequest("/api/auth/login", {
                        method: "POST",
                        body: {
                            email: emailInput.value.trim(),
                            password: passwordInput.value
                        },
                        loaderMessage: "Signing in...",
                        skipAuthRedirect: true
                    });

                    window.location.href = window.getContextPath() + "/dashboard";
                } catch (err) {
                    const message = err.message || "Invalid email address or password.";
                    formError.textContent = message;
                    formError.classList.add("visible");
                    window.showError(message);
                    submitBtn.disabled = false;
                }
            });
        }
    });
})();
