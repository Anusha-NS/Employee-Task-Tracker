<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<header class="topbar">
    <div class="topbar-left">
        <button type="button" class="sidebar-toggle-btn" id="sidebarToggleBtn" aria-label="Toggle sidebar">
            <svg viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round">
                <line x1="3" y1="6" x2="21" y2="6"></line>
                <line x1="3" y1="12" x2="21" y2="12"></line>
                <line x1="3" y1="18" x2="21" y2="18"></line>
            </svg>
        </button>
        <span class="topbar-accent" aria-hidden="true"></span>
        <h1 class="topbar-title"><c:out value="${pageTitle}" default="Employee Task Tracker"/></h1>
    </div>

    <div class="topbar-right">
        <div class="profile-menu-wrap">
            <button type="button"
                    class="user-icon-btn"
                    id="profileMenuBtn"
                    aria-label="User profile"
                    aria-haspopup="dialog"
                    aria-expanded="false">
                <svg viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"></path>
                    <circle cx="12" cy="7" r="4"></circle>
                </svg>
            </button>

            <div class="profile-modal" id="profileModal" role="dialog" aria-label="User Profile" aria-hidden="true">
                <div class="profile-modal-header">
                    <span class="profile-modal-avatar" id="headerUserInitial">E</span>
                    <div class="profile-modal-details">
                        <span class="profile-modal-name" id="headerUserName">Employee</span>
                        <span class="profile-modal-email" id="headerUserEmail"></span>
                    </div>
                </div>
                <div class="profile-modal-footer">
                    <button type="button" class="profile-logout-btn" id="topbarLogoutBtn">
                        <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                            <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"></path>
                            <polyline points="16 17 21 12 16 7"></polyline>
                            <line x1="21" y1="12" x2="9" y2="12"></line>
                        </svg>
                        <span>Logout</span>
                    </button>
                </div>
            </div>
        </div>
    </div>
</header>
