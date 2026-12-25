/**
 * Powers the three task pages based on body[data-task-page]:
 * - "list": filter row (Status, Reset, View), DataTable column search, pagination, Excel export, delete modal
 * - "add":  form validation and POST /api/tasks
 * - "edit": loads existing task details and submits PUT /api/tasks/{id}
 */
(function () {
    "use strict";

    let loadedTasks = [];
    let filteredTasks = [];
    let currentPage = 1;
    let pageSize = 5;

    function clearTaskFormErrors() {
        ["title", "dueDate", "description"].forEach(function (id) {
            const input = document.getElementById(id);
            const err = document.getElementById(id + "Error");
            if (input) input.classList.remove("is-invalid");
            if (err) err.textContent = "";
        });
    }

    function validateTaskForm() {
        clearTaskFormErrors();
        let valid = true;

        const titleInput = document.getElementById("title");
        const descInput = document.getElementById("description");
        const dueDateInput = document.getElementById("dueDate");
        const titleError = document.getElementById("titleError");
        const descError = document.getElementById("descriptionError");
        const dueDateError = document.getElementById("dueDateError");

        const title = titleInput ? titleInput.value.trim() : "";
        const description = descInput ? descInput.value : "";
        const dueDate = dueDateInput ? dueDateInput.value : "";

        if (!title) {
            if (titleError) titleError.textContent = "Task title is required.";
            if (titleInput) titleInput.classList.add("is-invalid");
            valid = false;
        } else if (title.length > 150) {
            if (titleError) titleError.textContent = "Task title must not exceed 150 characters.";
            if (titleInput) titleInput.classList.add("is-invalid");
            valid = false;
        }

        if (description.length > 1000) {
            if (descError) descError.textContent = "Description must not exceed 1000 characters.";
            if (descInput) descInput.classList.add("is-invalid");
            valid = false;
        }

        if (!dueDate) {
            if (dueDateError) dueDateError.textContent = "Due date is required.";
            if (dueDateInput) dueDateInput.classList.add("is-invalid");
            valid = false;
        }

        return valid;
    }

    /** Filters loadedTasks locally using all non-empty column search inputs. */
    function applyColumnFilters() {
        const searchInputs = document.querySelectorAll(".col-search-input");
        const activeFilters = {};

        searchInputs.forEach(function (input) {
            const val = input.value.trim().toLowerCase();
            if (val) {
                activeFilters[input.dataset.col] = val;
            }
        });

        filteredTasks = loadedTasks.filter(function (task) {
            return Object.keys(activeFilters).every(function (col) {
                const needle = activeFilters[col];
                let haystack = "";
                if (col === "dueDate" || col === "createdAt") {
                    haystack = (String(task[col] || "") + " " + window.formatDate(task[col])).toLowerCase();
                } else {
                    haystack = String(task[col] || "").toLowerCase();
                }
                return haystack.includes(needle);
            });
        });

        currentPage = 1;
        renderTasksTable();
    }

    /** Renders < 1 2 3 > numbered pagination controls and entry range text. */
    function renderPagination() {
        const infoEl = document.getElementById("paginationInfo");
        const controlsEl = document.getElementById("paginationControls");
        if (!infoEl || !controlsEl) return;

        controlsEl.innerHTML = "";
        const total = filteredTasks.length;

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
                    renderTasksTable();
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

    function renderTasksTable() {
        const tbody = document.getElementById("tasksTableBody");
        const totalCountEl = document.getElementById("taskTotalCount");
        if (!tbody) return;

        if (totalCountEl) totalCountEl.textContent = filteredTasks.length;
        tbody.innerHTML = "";

        if (filteredTasks.length === 0) {
            const row = document.createElement("tr");
            const cell = document.createElement("td");
            cell.colSpan = 7;
            cell.className = "empty-cell";
            cell.textContent = "No matching tasks found.";
            row.appendChild(cell);
            tbody.appendChild(row);
            renderPagination();
            return;
        }

        const effectiveSize = pageSize === "ALL" ? filteredTasks.length : parseInt(pageSize, 10);
        const totalPages = Math.max(1, Math.ceil(filteredTasks.length / effectiveSize));
        if (currentPage > totalPages) currentPage = totalPages;

        const startIdx = (currentPage - 1) * effectiveSize;
        const pageTasks = filteredTasks.slice(startIdx, startIdx + effectiveSize);
        const contextPath = window.getContextPath();

        pageTasks.forEach(function (task, i) {
            const row = document.createElement("tr");

            const idxCell = document.createElement("td");
            idxCell.textContent = startIdx + i + 1;
            idxCell.title = task.id || "";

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

            const createdCell = document.createElement("td");
            createdCell.textContent = window.formatDate(task.createdAt);

            const actionsCell = document.createElement("td");
            actionsCell.className = "text-right";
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
                        await loadTasks();
                    },
                    "Yes"
                );
            });

            group.appendChild(editLink);
            group.appendChild(deleteBtn);
            actionsCell.appendChild(group);

            row.appendChild(idxCell);
            row.appendChild(actionsCell);
            row.appendChild(titleCell);
            row.appendChild(descCell);
            row.appendChild(dueCell);
            row.appendChild(statusCell);
            row.appendChild(createdCell);
            tbody.appendChild(row);
        });

        renderPagination();
    }

    async function loadTasks() {
        const statusFilter = document.getElementById("taskStatusFilter");
        const params = new URLSearchParams();
        if (statusFilter && statusFilter.value && statusFilter.value !== "ALL") {
            params.set("status", statusFilter.value);
        }

        const qs = params.toString();
        const endpoint = qs ? "/api/tasks?" + qs : "/api/tasks";

        try {
            const response = await window.apiRequest(endpoint, {
                method: "GET",
                loaderMessage: "Loading tasks..."
            });
            loadedTasks = Array.isArray(response.data) ? response.data : [];
            applyColumnFilters();
        } catch (err) {
            window.showError(err.message || "Unable to load tasks.");
            loadedTasks = [];
            filteredTasks = [];
            renderTasksTable();
        }
    }

    function initListPage() {
        const statusFilter = document.getElementById("taskStatusFilter");
        const clearBtn = document.getElementById("clearFiltersBtn");
        const viewBtn = document.getElementById("viewTasksBtn");
        const pageSizeSelect = document.getElementById("pageSizeSelect");
        const colSearchInputs = document.querySelectorAll(".col-search-input");

        if (viewBtn) {
            viewBtn.addEventListener("click", function () {
                currentPage = 1;
                loadTasks();
            });
        }

        if (clearBtn) {
            clearBtn.addEventListener("click", function () {
                if (statusFilter) statusFilter.value = "ALL";
                colSearchInputs.forEach(function (input) {
                    input.value = "";
                });
                currentPage = 1;
                loadTasks();
            });
        }

        if (pageSizeSelect) {
            pageSize = pageSizeSelect.value;
            pageSizeSelect.addEventListener("change", function () {
                pageSize = pageSizeSelect.value;
                currentPage = 1;
                renderTasksTable();
            });
        }

        colSearchInputs.forEach(function (input) {
            input.addEventListener("input", applyColumnFilters);
        });

        const exportBtn = document.getElementById("exportExcelBtn");
        if (exportBtn) {
            exportBtn.addEventListener("click", function () {
                window.exportTasksToExcel(filteredTasks, "my-tasks.csv");
            });
        }

        loadTasks();
    }

    function initAddPage() {
        const form = document.getElementById("addTaskForm");
        const saveBtn = document.getElementById("saveTaskBtn");
        if (!form) return;

        form.addEventListener("submit", async function (event) {
            event.preventDefault();
            if (!validateTaskForm()) {
                window.showWarning("Please fill in all required fields.");
                return;
            }

            const payload = {
                title: document.getElementById("title").value.trim(),
                description: document.getElementById("description").value.trim(),
                status: document.getElementById("status").value,
                dueDate: document.getElementById("dueDate").value
            };

            saveBtn.disabled = true;
            try {
                await window.apiRequest("/api/tasks", {
                    method: "POST",
                    body: payload,
                    loaderMessage: "Saving task..."
                });
                window.showSuccess("Task created successfully.");
                window.setTimeout(function () {
                    window.location.href = window.getContextPath() + "/tasks";
                }, 700);
            } catch (err) {
                window.showError(err.message || "Unable to save task.");
                saveBtn.disabled = false;
            }
        });
    }

    async function initEditPage() {
        const form = document.getElementById("editTaskForm");
        const updateBtn = document.getElementById("updateTaskBtn");
        const taskId = document.body.dataset.taskId;
        if (!form || !taskId) return;

        updateBtn.disabled = true;
        try {
            const response = await window.apiRequest("/api/tasks/" + encodeURIComponent(taskId), {
                method: "GET",
                loaderMessage: "Loading task information..."
            });
            const task = response.data;
            if (!task) throw new Error("Task not found.");

            document.getElementById("title").value = task.title || "";
            document.getElementById("description").value = task.description || "";
            document.getElementById("status").value = task.status || "Pending";
            document.getElementById("dueDate").value = task.dueDate ? String(task.dueDate).split("T")[0] : "";
            updateBtn.disabled = false;
        } catch (err) {
            window.showError(err.message || "Unable to load task details.");
            return;
        }

        form.addEventListener("submit", async function (event) {
            event.preventDefault();
            if (!validateTaskForm()) {
                window.showWarning("Please fill in all required fields.");
                return;
            }

            const payload = {
                title: document.getElementById("title").value.trim(),
                description: document.getElementById("description").value.trim(),
                status: document.getElementById("status").value,
                dueDate: document.getElementById("dueDate").value
            };

            updateBtn.disabled = true;
            try {
                await window.apiRequest("/api/tasks/" + encodeURIComponent(taskId), {
                    method: "PUT",
                    body: payload,
                    loaderMessage: "Updating task..."
                });
                window.showSuccess("Task updated successfully.");
                window.setTimeout(function () {
                    window.location.href = window.getContextPath() + "/tasks";
                }, 700);
            } catch (err) {
                window.showError(err.message || "Unable to update task.");
                updateBtn.disabled = false;
            }
        });
    }

    document.addEventListener("DOMContentLoaded", function () {
        const pageType = document.body.dataset.taskPage;
        if (pageType === "list") initListPage();
        else if (pageType === "add") initAddPage();
        else if (pageType === "edit") initEditPage();
    });
})();
