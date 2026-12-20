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
    <title>Add Task - Employee Task Tracker</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/common.css?v=${assetVersion}">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/dashboard.css?v=${assetVersion}">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/task.css?v=${assetVersion}">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/loader.css?v=${assetVersion}">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/alerts.css?v=${assetVersion}">
</head>
<body class="app-body" data-task-page="add">

<div class="app-layout">
    <jsp:include page="/WEB-INF/views/common/sidebar.jsp"/>

    <div class="app-main">
        <jsp:include page="/WEB-INF/views/common/header.jsp"/>

        <main class="page-content">
            <section class="page-intro">
                <div class="page-intro-icon" aria-hidden="true">
                    <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M9 4h6a1 1 0 0 1 1 1v1H8V5a1 1 0 0 1 1-1z"></path>
                        <rect x="5" y="5" width="14" height="16" rx="2"></rect>
                        <line x1="12" y1="10" x2="12" y2="16"></line>
                        <line x1="9" y1="13" x2="15" y2="13"></line>
                    </svg>
                </div>
                <div>
                    <h2 class="page-intro-title">Add Task</h2>
                    <p class="page-intro-subtitle">Create a new task and track your work progress</p>
                </div>
            </section>

            <section class="card form-card">
                <div class="form-card-header">
                    <svg viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                        <path d="M9 4h6a1 1 0 0 1 1 1v1H8V5a1 1 0 0 1 1-1z"></path>
                        <rect x="5" y="5" width="14" height="16" rx="2"></rect>
                        <line x1="12" y1="10" x2="12" y2="16"></line>
                        <line x1="9" y1="13" x2="15" y2="13"></line>
                    </svg>
                    <h3 class="form-card-title">Task Details</h3>
                </div>

                <form id="addTaskForm" class="task-form-grid" novalidate>
                    <div class="form-group">
                        <label for="title" class="form-label">Task Title <span class="required-mark">*</span></label>
                        <input type="text" id="title" name="title" class="form-control" maxlength="150" placeholder="Enter task title" required>
                        <span class="field-error" id="titleError"></span>
                    </div>

                    <div class="form-group">
                        <label for="dueDate" class="form-label">Due Date <span class="required-mark">*</span></label>
                        <input type="date" id="dueDate" name="dueDate" class="form-control" required>
                        <span class="field-error" id="dueDateError"></span>
                    </div>

                    <div class="form-group">
                        <label for="status" class="form-label">Status <span class="required-mark">*</span></label>
                        <select id="status" name="status" class="form-control">
                            <option value="Pending" selected>Pending</option>
                            <option value="In Progress">In Progress</option>
                            <option value="Completed">Completed</option>
                        </select>
                    </div>

                    <div class="form-group">
                        <label for="description" class="form-label">Description</label>
                        <textarea id="description" name="description" class="form-control" rows="3" maxlength="1000" placeholder="Enter optional task description"></textarea>
                        <span class="field-error" id="descriptionError"></span>
                    </div>

                    <div class="form-actions form-span-full">
                        <a href="${pageContext.request.contextPath}/tasks" class="btn btn-outline">Cancel</a>
                        <button type="submit" class="btn btn-primary" id="saveTaskBtn">Save Task</button>
                    </div>
                </form>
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
