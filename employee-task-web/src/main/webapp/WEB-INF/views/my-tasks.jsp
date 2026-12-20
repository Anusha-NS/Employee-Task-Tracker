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
    <title>My Tasks - Employee Task Tracker</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/common.css?v=${assetVersion}">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/dashboard.css?v=${assetVersion}">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/task.css?v=${assetVersion}">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/loader.css?v=${assetVersion}">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/alerts.css?v=${assetVersion}">
</head>
<body class="app-body" data-task-page="list">

<div class="app-layout">
    <jsp:include page="/WEB-INF/views/common/sidebar.jsp"/>

    <div class="app-main">
        <jsp:include page="/WEB-INF/views/common/header.jsp"/>

        <main class="page-content">
            <!-- Row 1: Header Row -->
            <section class="page-header-row">
                <div class="page-intro compact-intro">
                    <div class="page-intro-icon" aria-hidden="true">
                        <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <rect x="4" y="4" width="16" height="16" rx="2"></rect>
                            <line x1="8" y1="9" x2="16" y2="9"></line>
                            <line x1="8" y1="13" x2="16" y2="13"></line>
                            <line x1="8" y1="17" x2="12" y2="17"></line>
                        </svg>
                    </div>
                    <div>
                        <h2 class="page-intro-title">My Tasks</h2>
                        <p class="page-intro-subtitle">Total Tasks: <strong id="taskTotalCount">0</strong></p>
                    </div>
                </div>
                <a href="${pageContext.request.contextPath}/tasks/add" class="btn btn-primary">+ Add Task</a>
            </section>

            <!-- Row 2: Filter Row (Dropdown + Reset + View) -->
            <section class="card filter-row-card">
                <div class="filter-row">
                    <div class="filter-row-left">
                        <label for="taskStatusFilter" class="filter-row-label">Status</label>
                        <select id="taskStatusFilter" class="form-control filter-row-select" aria-label="Filter by status">
                            <option value="ALL">All Statuses</option>
                            <option value="Pending">Pending</option>
                            <option value="In Progress">In Progress</option>
                            <option value="Completed">Completed</option>
                        </select>
                    </div>
                    <div class="filter-row-actions">
                        <button type="button" class="btn btn-outline" id="clearFiltersBtn">Reset</button>
                        <button type="button" class="btn btn-primary" id="viewTasksBtn">View</button>
                    </div>
                </div>
            </section>

            <!-- Row 3: DataTable Card -->
            <section class="card">
                <div class="datatable-top-bar">
                    <div class="entries-control">
                        <label for="pageSizeSelect">Show</label>
                        <select id="pageSizeSelect" class="entries-select" aria-label="Number of entries to show">
                            <option value="5" selected>5</option>
                            <option value="10">10</option>
                            <option value="30">30</option>
                            <option value="50">50</option>
                            <option value="ALL">All</option>
                        </select>
                        <span>entries</span>
                    </div>
                    <button type="button" class="btn btn-excel btn-sm" id="exportExcelBtn">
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
                    <table class="data-table themed-table" id="tasksDataTable">
                        <thead>
                        <tr class="table-header-row">
                            <th>Sl.No</th>
                            <th>Actions</th>
                            <th>Task Title</th>
                            <th>Description</th>
                            <th>Due Date</th>
                            <th>Status</th>
                            <th>Created Date</th>
                        </tr>
                        <tr class="table-search-row">
                            <th></th>
                            <th></th>
                            <th><input type="text" class="col-search-input" data-col="title" aria-label="Search Task Title"></th>
                            <th><input type="text" class="col-search-input" data-col="description" aria-label="Search Description"></th>
                            <th><input type="text" class="col-search-input" data-col="dueDate" aria-label="Search Due Date"></th>
                            <th><input type="text" class="col-search-input" data-col="status" aria-label="Search Status"></th>
                            <th><input type="text" class="col-search-input" data-col="createdAt" aria-label="Search Created Date"></th>
                        </tr>
                        </thead>
                        <tbody id="tasksTableBody">
                        <tr>
                            <td colspan="7" class="empty-cell">Select a filter and click View to load tasks.</td>
                        </tr>
                        </tbody>
                    </table>
                </div>

                <div class="pagination-bar" id="paginationBar">
                    <span class="pagination-info" id="paginationInfo"></span>
                    <div class="pagination-controls" id="paginationControls" aria-label="Table pagination"></div>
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
<script src="${pageContext.request.contextPath}/js/task.js?v=${assetVersion}"></script>
</body>
</html>
