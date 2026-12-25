/**
 * Loads today's date badge and live task KPI counts (Total, Pending, In Progress, Completed)
 * from GET /api/dashboard/summary on the Dashboard page.
 */
(function () {
    "use strict";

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
        const setText = function (id, val) {
            const el = document.getElementById(id);
            if (el) el.textContent = val;
        };

        setText("totalTasksCount", summary.totalTasks || 0);
        setText("pendingTasksCount", summary.pendingTasks || 0);
        setText("inProgressTasksCount", summary.inProgressTasks || 0);
        setText("completedTasksCount", summary.completedTasks || 0);
    }

    async function loadDashboard() {
        try {
            const summaryRes = await window.apiRequest("/api/dashboard/summary", {
                method: "GET",
                loaderMessage: "Loading dashboard..."
            });
            updateCounts(summaryRes.data || {});
        } catch (err) {
            window.showError(err.message || "Unable to load dashboard data.");
        }
    }

    document.addEventListener("DOMContentLoaded", function () {
        setTodayDatePill();
        loadDashboard();
    });
})();
