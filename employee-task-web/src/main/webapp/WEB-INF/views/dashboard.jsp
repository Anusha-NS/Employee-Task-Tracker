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
        </main>

        <jsp:include page="/WEB-INF/views/common/footer.jsp"/>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/loader.jsp"/>
<jsp:include page="/WEB-INF/views/common/alert.jsp"/>

<script src="${pageContext.request.contextPath}/js/loader.js?v=${assetVersion}"></script>
<script src="${pageContext.request.contextPath}/js/alerts.js?v=${assetVersion}"></script>
<script src="${pageContext.request.contextPath}/js/api.js?v=${assetVersion}"></script>
<script src="${pageContext.request.contextPath}/js/dashboard.js?v=${assetVersion}"></script>
</body>
</html>
