/**
 * Shared frontend API helper used across all pages:
 * - Reads context path and backend API base URL from JSP <meta> tags
 * - Attaches session cookies and CSRF token header (X-XSRF-TOKEN)
 * - Shows/hides the global loader around every API call using try-finally
 * - Handles profile modal events, logout, date formatting, and Excel (CSV) export
 */
(function () {
    "use strict";

    let cachedCsrfToken = null;

    /** Reads the app context path ("" on embedded Tomcat, "/app-name" on external Tomcat). */
    function getContextPath() {
        const meta = document.querySelector("meta[name='context-path']");
        return meta ? (meta.getAttribute("content") || "") : "";
    }

    function getApiBaseUrl() {
        const meta = document.querySelector("meta[name='api-base-url']");
        const base = meta ? (meta.getAttribute("content") || "http://localhost:8081") : "http://localhost:8081";
        return base.replace(/\/+$/, "");
    }

    function getCookie(name) {
        const escaped = name.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");
        const match = document.cookie.match(new RegExp("(?:^|; )" + escaped + "=([^;]*)"));
        return match ? decodeURIComponent(match[1]) : null;
    }

    function getCsrfToken() {
        return getCookie("XSRF-TOKEN") || cachedCsrfToken;
    }

    /** Executes a Fetch API request with loader, CSRF header, and 401 session-expired handling. */
    async function apiRequest(endpoint, options) {
        const opts = Object.assign({
            method: "GET",
            headers: {},
            showGlobalLoader: true,
            loaderMessage: "Please wait...",
            skipAuthRedirect: false
        }, options || {});

        const method = opts.method.toUpperCase();
        const headers = Object.assign({
            "Accept": "application/json"
        }, opts.headers);

        if (opts.body !== undefined && opts.body !== null && !headers["Content-Type"]) {
            headers["Content-Type"] = "application/json";
        }

        if (opts.showGlobalLoader && typeof window.showLoader === "function") {
            window.showLoader(opts.loaderMessage);
        }

        try {
            if (method !== "GET" && method !== "HEAD" && method !== "OPTIONS") {
                const csrfToken = getCsrfToken();
                if (csrfToken) {
                    headers["X-XSRF-TOKEN"] = csrfToken;
                }
            }

            const fetchOptions = {
                method: method,
                headers: headers,
                credentials: "include"
            };

            if (opts.body !== undefined && opts.body !== null) {
                fetchOptions.body = typeof opts.body === "string" ? opts.body : JSON.stringify(opts.body);
            }

            const response = await fetch(getApiBaseUrl() + endpoint, fetchOptions);

            const refreshedToken = response.headers.get("X-XSRF-TOKEN");
            if (refreshedToken) {
                cachedCsrfToken = refreshedToken;
            }

            let payload = null;
            const contentType = response.headers.get("content-type") || "";
            if (contentType.includes("application/json")) {
                payload = await response.json();
            }

            if (response.status === 401 && !opts.skipAuthRedirect) {
                window.location.href = getContextPath() + "/login?expired=true";
                throw new Error("Session expired. Please sign in again.");
            }

            if (!response.ok || (payload && payload.success === false)) {
                const msg = (payload && payload.message) ? payload.message : "Request failed (" + response.status + ").";
                throw new Error(msg);
            }

            return payload || { success: true, message: "Success", data: null };
        } catch (error) {
            if (error instanceof TypeError) {
                throw new Error("Cannot reach API server (" + getApiBaseUrl() + "). Please ensure employee-task-api is running.");
            }
            throw error;
        } finally {
            if (opts.showGlobalLoader && typeof window.hideLoader === "function") {
                window.hideLoader();
            }
        }
    }

    function formatDate(dateString) {
        if (!dateString) return "-";
        const raw = String(dateString).split("T")[0];
        const parts = raw.split("-");
        if (parts.length !== 3) return raw;
        const months = ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"];
        const monthIndex = parseInt(parts[1], 10) - 1;
        return parts[2] + " " + (months[monthIndex] || parts[1]) + " " + parts[0];
    }

    function getStatusBadgeClass(status) {
        if (status === "Completed") return "status-badge status-completed";
        if (status === "In Progress") return "status-badge status-in-progress";
        return "status-badge status-pending";
    }

    function createDueDateElement(dateString) {
        const wrap = document.createElement("span");
        wrap.className = "due-date-cell";
        const svgNS = "http://www.w3.org/2000/svg";
        const svg = document.createElementNS(svgNS, "svg");
        svg.setAttribute("viewBox", "0 0 24 24");
        svg.setAttribute("width", "15");
        svg.setAttribute("height", "15");
        svg.setAttribute("fill", "none");
        svg.setAttribute("stroke", "currentColor");
        svg.setAttribute("stroke-width", "1.9");
        svg.setAttribute("stroke-linecap", "round");
        svg.setAttribute("stroke-linejoin", "round");

        const rect = document.createElementNS(svgNS, "rect");
        rect.setAttribute("x", "3"); rect.setAttribute("y", "4");
        rect.setAttribute("width", "18"); rect.setAttribute("height", "18");
        rect.setAttribute("rx", "2");
        svg.appendChild(rect);

        [[16, 2, 16, 6], [8, 2, 8, 6], [3, 10, 21, 10]].forEach(function (coords) {
            const line = document.createElementNS(svgNS, "line");
            line.setAttribute("x1", coords[0]); line.setAttribute("y1", coords[1]);
            line.setAttribute("x2", coords[2]); line.setAttribute("y2", coords[3]);
            svg.appendChild(line);
        });

        const text = document.createElement("span");
        text.textContent = formatDate(dateString);
        wrap.appendChild(svg);
        wrap.appendChild(text);
        return wrap;
    }

    function createIconSvg(type) {
        const svgNS = "http://www.w3.org/2000/svg";
        const svg = document.createElementNS(svgNS, "svg");
        svg.setAttribute("viewBox", "0 0 24 24");
        svg.setAttribute("width", "15");
        svg.setAttribute("height", "15");
        svg.setAttribute("fill", "none");
        svg.setAttribute("stroke", "currentColor");
        svg.setAttribute("stroke-width", "2");
        svg.setAttribute("stroke-linecap", "round");
        svg.setAttribute("stroke-linejoin", "round");

        if (type === "edit") {
            const p1 = document.createElementNS(svgNS, "path");
            p1.setAttribute("d", "M12 20h9");
            const p2 = document.createElementNS(svgNS, "path");
            p2.setAttribute("d", "M16.5 3.5a2.12 2.12 0 0 1 3 3L7 19l-4 1 1-4L16.5 3.5z");
            svg.appendChild(p1);
            svg.appendChild(p2);
        } else {
            const poly = document.createElementNS(svgNS, "polyline");
            poly.setAttribute("points", "3 6 5 6 21 6");
            const p = document.createElementNS(svgNS, "path");
            p.setAttribute("d", "M19 6l-1 14a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2L5 6m5 0V4a1 1 0 0 1 1-1h2a1 1 0 0 1 1 1v2");
            svg.appendChild(poly);
            svg.appendChild(p);
        }
        return svg;
    }

    async function loadHeaderEmployeeInfo() {
        const nameEl = document.getElementById("headerUserName");
        if (!nameEl) return null;

        try {
            const response = await apiRequest("/api/auth/me", {
                method: "GET",
                showGlobalLoader: false
            });
            const emp = response.data;
            if (!emp) return null;

            nameEl.textContent = emp.employeeName || "Employee";
            const emailEl = document.getElementById("headerUserEmail");
            if (emailEl) emailEl.textContent = emp.email || "";

            const initialEl = document.getElementById("headerUserInitial");
            if (initialEl && emp.employeeName) {
                initialEl.textContent = emp.employeeName.trim().charAt(0).toUpperCase();
            }

            const welcomeEl = document.getElementById("welcomeUserName");
            if (welcomeEl) welcomeEl.textContent = emp.employeeName || "Employee";

            return emp;
        } catch (err) {
            return null;
        }
    }

    async function handleLogout(button) {
        if (button) button.disabled = true;
        try {
            await apiRequest("/api/auth/logout", {
                method: "POST",
                loaderMessage: "Signing out..."
            });
            cachedCsrfToken = null;
            window.location.href = getContextPath() + "/login?logout=true";
        } catch (err) {
            if (button) button.disabled = false;
            window.showError(err.message || "Unable to log out.");
        }
    }

    function bindSharedLayoutEvents() {
        const sidebar = document.getElementById("appSidebar");
        const toggleBtn = document.getElementById("sidebarToggleBtn");
        const backdrop = document.getElementById("sidebarBackdrop");
        const logoutBtn = document.getElementById("logoutBtn");
        const topbarLogoutBtn = document.getElementById("topbarLogoutBtn");
        const profileMenuBtn = document.getElementById("profileMenuBtn");
        const profileModal = document.getElementById("profileModal");

        if (toggleBtn && sidebar && backdrop) {
            toggleBtn.addEventListener("click", function () {
                sidebar.classList.toggle("open");
                backdrop.classList.toggle("open");
            });
            backdrop.addEventListener("click", function () {
                sidebar.classList.remove("open");
                backdrop.classList.remove("open");
            });
        }

        if (profileMenuBtn && profileModal) {
            const closeProfileModal = function () {
                profileModal.classList.remove("visible");
                profileModal.setAttribute("aria-hidden", "true");
                profileMenuBtn.setAttribute("aria-expanded", "false");
            };

            profileMenuBtn.addEventListener("click", function (event) {
                event.stopPropagation();
                const isOpen = profileModal.classList.toggle("visible");
                profileModal.setAttribute("aria-hidden", isOpen ? "false" : "true");
                profileMenuBtn.setAttribute("aria-expanded", isOpen ? "true" : "false");
            });

            profileModal.addEventListener("click", function (event) {
                event.stopPropagation();
            });

            document.addEventListener("click", closeProfileModal);
            document.addEventListener("keydown", function (event) {
                if (event.key === "Escape") {
                    closeProfileModal();
                }
            });
        }

        if (logoutBtn) logoutBtn.addEventListener("click", function () { handleLogout(logoutBtn); });
        if (topbarLogoutBtn) topbarLogoutBtn.addEventListener("click", function () { handleLogout(topbarLogoutBtn); });
    }

    document.addEventListener("DOMContentLoaded", function () {
        bindSharedLayoutEvents();
        loadHeaderEmployeeInfo();
    });

    /** Exports the currently filtered task array to an Excel-friendly UTF-8 CSV file. */
    function exportTasksToExcel(tasks, filename) {
        if (!Array.isArray(tasks) || tasks.length === 0) {
            window.showWarning("No tasks available to export.");
            return;
        }

        const escapeCell = function (val) {
            const str = String(val === null || val === undefined ? "" : val).replace(/"/g, "\"\"");
            return "\"" + str + "\"";
        };

        const headers = ["Sl.No", "Task Title", "Description", "Due Date", "Status", "Created Date"];
        const rows = [headers.map(escapeCell).join(",")];

        tasks.forEach(function (task, index) {
            rows.push([
                index + 1,
                task.title || "",
                task.description || "",
                formatDate(task.dueDate),
                task.status || "Pending",
                formatDate(task.createdAt)
            ].map(escapeCell).join(","));
        });

        const csvContent = "\uFEFF" + rows.join("\r\n");
        const blob = new Blob([csvContent], { type: "text/csv;charset=utf-8;" });
        const url = URL.createObjectURL(blob);
        const link = document.createElement("a");
        link.href = url;
        link.download = filename || "tasks.csv";
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
        URL.revokeObjectURL(url);
        window.showSuccess("Tasks exported successfully.");
    }

    window.getContextPath = getContextPath;
    window.getApiBaseUrl = getApiBaseUrl;
    window.apiRequest = apiRequest;
    window.formatDate = formatDate;
    window.getStatusBadgeClass = getStatusBadgeClass;
    window.createDueDateElement = createDueDateElement;
    window.createIconSvg = createIconSvg;
    window.exportTasksToExcel = exportTasksToExcel;
})();
