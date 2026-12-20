(function () {
    "use strict";

    let allDashboardTasks = [];
    let filteredDashboardTasks = [];
    let activeStatusFilter = "ALL";
    let searchTerm = "";
    let currentPage = 1;
    let pageSize = 5;

    function setTodayDatePill() {
        const el = document.getElementById("todayDateText");
        if (!el) return;
        const now = new Date();
        const months = ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"];
        const days = ["Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"];
        const dd = String(now.getDate()).padStart(2, "0");
        el.textContent = dd + " " + months[now.getMonth()] + " " + now.getFullYear() + ", " + days[now.getDay()];
    }

    function updateCounts(summary) {
        const total = summary.totalTasks || 0;
        const pending = summary.pendingTasks || 0;
        const progress = summary.inProgressTasks || 0;
        const completed = summary.completedTasks || 0;

        const setText = function (id, val) {
            const el = document.getElementById(id);
            if (el) el.textContent = val;
        };

        setText("totalTasksCount", total);
        setText("pendingTasksCount", pending);
        setText("inProgressTasksCount", progress);
        setText("completedTasksCount", completed);

        setText("pillAllCount", total);
        setText("pillPendingCount", pending);
        setText("pillProgressCount", progress);
        setText("pillCompletedCount", completed);
    }

    function applyFilters() {
        let filtered = allDashboardTasks.slice();

        if (activeStatusFilter !== "ALL") {
            filtered = filtered.filter(function (task) {
                return task.status === activeStatusFilter;
            });
        }

        if (searchTerm) {
            const q = searchTerm.toLowerCase();
            filtered = filtered.filter(function (task) {
                return (task.title && task.title.toLowerCase().includes(q))
                    || (task.description && task.description.toLowerCase().includes(q));
            });
        }

        const colInputs = document.querySelectorAll(".dashboard-col-search");
        colInputs.forEach(function (input) {
            const needle = input.value.trim().toLowerCase();
            if (!needle) return;
            const col = input.dataset.col;
            filtered = filtered.filter(function (task) {
                const haystack = col === "dueDate"
                    ? (String(task[col] || "") + " " + window.formatDate(task[col])).toLowerCase()
                    : String(task[col] || "").toLowerCase();
                return haystack.includes(needle);
            });
        });

        filteredDashboardTasks = filtered;
        currentPage = 1;
        renderTasks();
    }

    function renderPagination() {
        const infoEl = document.getElementById("dashboardPaginationInfo");
        const controlsEl = document.getElementById("dashboardPaginationControls");
        if (!infoEl || !controlsEl) return;

        controlsEl.innerHTML = "";
        const total = filteredDashboardTasks.length;

        if (total === 0) {
            infoEl.textContent = "Showing 0 entries";
            return;
        }

        const effectiveSize = pageSize === "ALL" ? total : parseInt(pageSize, 10);
        const totalPages = Math.max(1, Math.ceil(total / effectiveSize));
        if (currentPage > totalPages) currentPage = totalPages;

        const startIdx = (currentPage - 1) * effectiveSize;
        const endIdx = Math.min(startIdx + effectiveSize, total);
        infoEl.textContent = "Showing " + (startIdx + 1) + " to " + endIdx + " of " + total + " entries";

        const createPageBtn = function (label, targetPage, disabled, active, ariaLabel) {
            const btn = document.createElement("button");
            btn.type = "button";
            btn.className = "page-btn" + (active ? " active" : "");
            btn.textContent = label;
            btn.disabled = disabled;
            if (ariaLabel) btn.setAttribute("aria-label", ariaLabel);
            btn.addEventListener("click", function () {
                if (!disabled && currentPage !== targetPage) {
                    currentPage = targetPage;
                    renderTasks();
                }
            });
            return btn;
        };

        controlsEl.appendChild(createPageBtn("<", currentPage - 1, currentPage === 1, false, "Previous page"));
        for (let p = 1; p <= totalPages; p += 1) {
            controlsEl.appendChild(createPageBtn(String(p), p, false, p === currentPage, "Page " + p));
        }
        controlsEl.appendChild(createPageBtn(">", currentPage + 1, currentPage === totalPages, false, "Next page"));
    }

    function renderTasks() {
        const tbody = document.getElementById("recentTasksTableBody");
        if (!tbody) return;

        tbody.innerHTML = "";

        if (filteredDashboardTasks.length === 0) {
            const row = document.createElement("tr");
            const cell = document.createElement("td");
            cell.colSpan = 6;
            cell.className = "empty-cell";
            cell.textContent = "No matching tasks found.";
            row.appendChild(cell);
            tbody.appendChild(row);
            renderPagination();
            return;
        }

        const effectiveSize = pageSize === "ALL" ? filteredDashboardTasks.length : parseInt(pageSize, 10);
        const totalPages = Math.max(1, Math.ceil(filteredDashboardTasks.length / effectiveSize));
        if (currentPage > totalPages) currentPage = totalPages;

        const startIdx = (currentPage - 1) * effectiveSize;
        const pageTasks = filteredDashboardTasks.slice(startIdx, startIdx + effectiveSize);
        const contextPath = window.getContextPath();

        pageTasks.forEach(function (task, index) {
            const row = document.createElement("tr");

            const idxCell = document.createElement("td");
            idxCell.textContent = startIdx + index + 1;

            const titleCell = document.createElement("td");
            titleCell.className = "task-title-cell";
            titleCell.textContent = task.title || "-";

            const descCell = document.createElement("td");
            descCell.className = "task-desc-cell";
            descCell.textContent = task.description || "-";
            descCell.title = task.description || "";

            const dueCell = document.createElement("td");
            dueCell.appendChild(window.createDueDateElement(task.dueDate));

            const statusCell = document.createElement("td");
            const badge = document.createElement("span");
            badge.className = window.getStatusBadgeClass(task.status);
            badge.textContent = task.status || "Pending";
            statusCell.appendChild(badge);

            const actionCell = document.createElement("td");
            actionCell.className = "text-right";
            const group = document.createElement("div");
            group.className = "action-group";

            const editLink = document.createElement("a");
            editLink.href = contextPath + "/tasks/edit/" + encodeURIComponent(task.id);
            editLink.className = "icon-action-btn edit-action";
            editLink.title = "Edit task";
            editLink.setAttribute("aria-label", "Edit " + (task.title || "task"));
            editLink.appendChild(window.createIconSvg("edit"));

            const deleteBtn = document.createElement("button");
            deleteBtn.type = "button";
            deleteBtn.className = "icon-action-btn delete-action";
            deleteBtn.title = "Delete task";
            deleteBtn.setAttribute("aria-label", "Delete " + (task.title || "task"));
            deleteBtn.appendChild(window.createIconSvg("delete"));
            deleteBtn.addEventListener("click", function () {
                window.showConfirmation(
                    "",
                    "Are you sure you want to delete this task?",
                    async function () {
                        await window.apiRequest("/api/tasks/" + encodeURIComponent(task.id), {
                            method: "DELETE",
                            loaderMessage: "Deleting task..."
                        });
                        window.showSuccess("Task deleted successfully.");
                        await loadDashboard();
                    },
                    "Yes"
                );
            });

            group.appendChild(editLink);
            group.appendChild(deleteBtn);
            actionCell.appendChild(group);

            row.appendChild(idxCell);
            row.appendChild(actionCell);
            row.appendChild(titleCell);
            row.appendChild(descCell);
            row.appendChild(dueCell);
            row.appendChild(statusCell);
            tbody.appendChild(row);
        });

        renderPagination();
    }

    async function loadDashboard() {
        try {
            const [summaryRes, tasksRes] = await Promise.all([
                window.apiRequest("/api/dashboard/summary", {
                    method: "GET",
                    loaderMessage: "Loading dashboard..."
                }),
                window.apiRequest("/api/tasks", {
                    method: "GET",
                    loaderMessage: "Loading dashboard..."
                })
            ]);

            updateCounts(summaryRes.data || {});
            allDashboardTasks = Array.isArray(tasksRes.data) ? tasksRes.data : [];
            applyFilters();
        } catch (err) {
            window.showError(err.message || "Unable to load dashboard data.");
            allDashboardTasks = [];
            filteredDashboardTasks = [];
            renderTasks();
        }
    }

    document.addEventListener("DOMContentLoaded", function () {
        setTodayDatePill();

        const pills = document.querySelectorAll("#dashboardStatusPills .pill-btn");
        pills.forEach(function (btn) {
            btn.addEventListener("click", function () {
                pills.forEach(function (p) { p.classList.remove("active"); });
                btn.classList.add("active");
                activeStatusFilter = btn.dataset.status || "ALL";
                applyFilters();
            });
        });

        const searchInput = document.getElementById("dashboardSearchInput");
        if (searchInput) {
            searchInput.addEventListener("input", function () {
                searchTerm = searchInput.value.trim();
                applyFilters();
            });
        }

        const pageSizeSelect = document.getElementById("dashboardPageSizeSelect");
        if (pageSizeSelect) {
            pageSize = pageSizeSelect.value;
            pageSizeSelect.addEventListener("change", function () {
                pageSize = pageSizeSelect.value;
                currentPage = 1;
                renderTasks();
            });
        }

        document.querySelectorAll(".dashboard-col-search").forEach(function (input) {
            input.addEventListener("input", applyFilters);
        });

        const exportBtn = document.getElementById("dashboardExportExcelBtn");
        if (exportBtn) {
            exportBtn.addEventListener("click", function () {
                window.exportTasksToExcel(filteredDashboardTasks, "dashboard-tasks.csv");
            });
        }

        loadDashboard();
    });
})();
