<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/common/asset-version.jsp"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="context-path" content="${pageContext.request.contextPath}">
    <meta name="api-base-url" content="${apiBaseUrl}">
    <title>Dashboard - Employee Task Tracker</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/common.css?v=${assetVersion}">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/dashboard.css?v=${assetVersion}">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/task.css?v=${assetVersion}">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/loader.css?v=${assetVersion}">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/alerts.css?v=${assetVersion}">
</head>
<body class="app-body">

<div class="app-layout">
    <jsp:include page="/WEB-INF/views/common/sidebar.jsp"/>

    <div class="app-main">
        <jsp:include page="/WEB-INF/views/common/header.jsp"/>

        <main class="page-content">
            <section class="welcome-banner">
                <div>
                    <h2 class="welcome-title">Welcome, <span id="welcomeUserName">Employee</span></h2>
                    <p class="welcome-subtitle">Track, manage, and complete your daily tasks efficiently.</p>
                </div>
                <div class="date-pill" id="todayDatePill">
                    <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                        <rect x="3" y="4" width="18" height="18" rx="2"></rect>
                        <line x1="16" y1="2" x2="16" y2="6"></line>
                        <line x1="8" y1="2" x2="8" y2="6"></line>
                        <line x1="3" y1="10" x2="21" y2="10"></line>
                    </svg>
                    <span id="todayDateText">Today</span>
                </div>
            </section>

            <section class="summary-grid" aria-label="Task statistics">
                <article class="summary-card">
                    <div class="summary-icon total-icon" aria-hidden="true">
                        <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <line x1="9" y1="6" x2="20" y2="6"></line>
                            <line x1="9" y1="12" x2="20" y2="12"></line>
                            <line x1="9" y1="18" x2="20" y2="18"></line>
                            <polyline points="4 6 5 7 7 5"></polyline>
                            <polyline points="4 12 5 13 7 11"></polyline>
                            <polyline points="4 18 5 19 7 17"></polyline>
                        </svg>
                    </div>
                    <div class="summary-info">
                        <span class="summary-label">Total Tasks</span>
                        <strong class="summary-value total-value" id="totalTasksCount">0</strong>
                    </div>
                </article>

                <article class="summary-card">
                    <div class="summary-icon pending-icon" aria-hidden="true">
                        <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <circle cx="12" cy="12" r="9"></circle>
                            <polyline points="12 7 12 12 15.5 14"></polyline>
                        </svg>
                    </div>
                    <div class="summary-info">
                        <span class="summary-label">Pending</span>
                        <strong class="summary-value pending-value" id="pendingTasksCount">0</strong>
                    </div>
                </article>

                <article class="summary-card">
                    <div class="summary-icon progress-icon" aria-hidden="true">
                        <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M21 12a9 9 0 1 1-3-6.7L21 8"></path>
                            <polyline points="21 3 21 8 16 8"></polyline>
                        </svg>
                    </div>
                    <div class="summary-info">
                        <span class="summary-label">In Progress</span>
                        <strong class="summary-value progress-value" id="inProgressTasksCount">0</strong>
                    </div>
                </article>

                <article class="summary-card">
                    <div class="summary-icon completed-icon" aria-hidden="true">
                        <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <circle cx="12" cy="12" r="9"></circle>
                            <polyline points="8.5 12.5 11 15 16 9.5"></polyline>
                        </svg>
                    </div>
                    <div class="summary-info">
                        <span class="summary-label">Completed</span>
                        <strong class="summary-value completed-value" id="completedTasksCount">0</strong>
                    </div>
                </article>
            </section>

            <section class="card">
                <div class="card-header">
                    <h3 class="card-title">My Tasks</h3>
                    <div class="card-header-actions">
                        <div class="search-pill">
                            <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round">
                                <circle cx="11" cy="11" r="7"></circle>
                                <line x1="20" y1="20" x2="16.2" y2="16.2"></line>
                            </svg>
                            <input type="search" id="dashboardSearchInput" placeholder="Search tasks...">
                        </div>
                        <a href="${pageContext.request.contextPath}/tasks/add" class="btn btn-primary">
                            + Add New Task
                        </a>
                    </div>
                </div>

                <div class="status-pills" id="dashboardStatusPills" role="tablist" aria-label="Filter recent tasks">
                    <button type="button" class="pill-btn active" data-status="ALL">All (<span id="pillAllCount">0</span>)</button>
                    <button type="button" class="pill-btn" data-status="Pending">Pending (<span id="pillPendingCount">0</span>)</button>
                    <button type="button" class="pill-btn" data-status="In Progress">In Progress (<span id="pillProgressCount">0</span>)</button>
                    <button type="button" class="pill-btn" data-status="Completed">Completed (<span id="pillCompletedCount">0</span>)</button>
                </div>

                <div class="datatable-top-bar">
                    <div class="entries-control">
                        <label for="dashboardPageSizeSelect">Show</label>
                        <select id="dashboardPageSizeSelect" class="entries-select" aria-label="Number of entries to show">
                            <option value="5" selected>5</option>
                            <option value="10">10</option>
                            <option value="30">30</option>
                            <option value="50">50</option>
                            <option value="ALL">All</option>
                        </select>
                        <span>entries</span>
                    </div>
                    <button type="button" class="btn btn-excel btn-sm" id="dashboardExportExcelBtn">
                        <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                            <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path>
                            <polyline points="14 2 14 8 20 8"></polyline>
                            <line x1="9" y1="13" x2="15" y2="19"></line>
                            <line x1="15" y1="13" x2="9" y2="19"></line>
                        </svg>
                        <span>Export Excel</span>
                    </button>
                </div>

                <div class="table-responsive">
                    <table class="data-table themed-table" id="dashboardTasksTable">
                        <thead>
                        <tr class="table-header-row">
                            <th>Sl.No</th>
                            <th>Actions</th>
                            <th>Task Title</th>
                            <th>Description</th>
                            <th>Due Date</th>
                            <th>Status</th>
                        </tr>
                        <tr class="table-search-row">
                            <th></th>
                            <th></th>
                            <th><input type="text" class="col-search-input dashboard-col-search" data-col="title" aria-label="Search Task Title"></th>
                            <th><input type="text" class="col-search-input dashboard-col-search" data-col="description" aria-label="Search Description"></th>
                            <th><input type="text" class="col-search-input dashboard-col-search" data-col="dueDate" aria-label="Search Due Date"></th>
                            <th><input type="text" class="col-search-input dashboard-col-search" data-col="status" aria-label="Search Status"></th>
                        </tr>
                        </thead>
                        <tbody id="recentTasksTableBody">
                        <tr>
                            <td colspan="6" class="empty-cell">Loading recent tasks...</td>
                        </tr>
                        </tbody>
                    </table>
                </div>

                <div class="pagination-bar" id="dashboardPaginationBar">
                    <span class="pagination-info" id="dashboardPaginationInfo"></span>
                    <div class="pagination-controls" id="dashboardPaginationControls" aria-label="Table pagination"></div>
                </div>
            </section>
        </main>

        <jsp:include page="/WEB-INF/views/common/footer.jsp"/>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/loader.jsp"/>
<jsp:include page="/WEB-INF/views/common/alert.jsp"/>
<jsp:include page="/WEB-INF/views/common/confirmation.jsp"/>

<script src="${pageContext.request.contextPath}/js/loader.js?v=${assetVersion}"></script>
<script src="${pageContext.request.contextPath}/js/alerts.js?v=${assetVersion}"></script>
<script src="${pageContext.request.contextPath}/js/api.js?v=${assetVersion}"></script>
<script src="${pageContext.request.contextPath}/js/dashboard.js?v=${assetVersion}"></script>
</body>
</html>
