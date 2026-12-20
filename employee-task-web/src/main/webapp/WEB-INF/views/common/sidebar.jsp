<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<aside class="sidebar" id="appSidebar">
    <div class="sidebar-brand">
        <div class="brand-text">
            <span class="brand-name">Employee</span>
            <span class="brand-name">Task Tracker</span>
            <span class="brand-accent-bar" aria-hidden="true"></span>
        </div>
    </div>

    <nav class="sidebar-nav" aria-label="Main navigation">
        <a href="${pageContext.request.contextPath}/dashboard"
           class="nav-item ${activePage == 'dashboard' ? 'active' : ''}">
            <svg class="nav-svg" viewBox="0 0 24 24" width="19" height="19" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M3 10.5L12 3l9 7.5"></path>
                <path d="M5 9.5V20a1 1 0 0 0 1 1h12a1 1 0 0 0 1-1V9.5"></path>
            </svg>
            <span class="nav-label">Dashboard</span>
        </a>

        <a href="${pageContext.request.contextPath}/tasks"
           class="nav-item ${activePage == 'tasks' ? 'active' : ''}">
            <svg class="nav-svg" viewBox="0 0 24 24" width="19" height="19" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <rect x="4" y="4" width="16" height="16" rx="2"></rect>
                <line x1="8" y1="9" x2="16" y2="9"></line>
                <line x1="8" y1="13" x2="16" y2="13"></line>
                <line x1="8" y1="17" x2="12" y2="17"></line>
            </svg>
            <span class="nav-label">My Tasks</span>
        </a>

        <a href="${pageContext.request.contextPath}/tasks/add"
           class="nav-item ${activePage == 'add-task' ? 'active' : ''}">
            <svg class="nav-svg" viewBox="0 0 24 24" width="19" height="19" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <rect x="4" y="4" width="16" height="16" rx="2"></rect>
                <line x1="12" y1="8" x2="12" y2="16"></line>
                <line x1="8" y1="12" x2="16" y2="12"></line>
            </svg>
            <span class="nav-label">Add Task</span>
        </a>
    </nav>

    <div class="sidebar-footer">
        <button type="button" class="nav-item logout-btn" id="logoutBtn">
            <svg class="nav-svg" viewBox="0 0 24 24" width="19" height="19" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"></path>
                <polyline points="16 17 21 12 16 7"></polyline>
                <line x1="21" y1="12" x2="9" y2="12"></line>
            </svg>
            <span class="nav-label">Logout</span>
        </button>
    </div>
</aside>
<div class="sidebar-backdrop" id="sidebarBackdrop"></div>
