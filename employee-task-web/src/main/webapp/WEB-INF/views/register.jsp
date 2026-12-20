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
    <title>Employee Task Tracker - Register</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/common.css?v=${assetVersion}">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/login.css?v=${assetVersion}">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/loader.css?v=${assetVersion}">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/alerts.css?v=${assetVersion}">
</head>
<body class="login-body">

<div class="login-wave-top" aria-hidden="true"></div>
<div class="login-wave-bottom" aria-hidden="true"></div>

<main class="login-shell">
    <section class="login-illustration-col" aria-label="Task tracker illustration">
        <svg class="hero-svg" viewBox="0 0 520 400" fill="none" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Employee managing daily tasks">
            <path d="M55 215C40 120 135 55 245 70C355 85 450 115 462 215C474 315 390 365 265 362C140 359 70 310 55 215Z" fill="#EAF2FF"/>
            <rect x="85" y="102" width="76" height="72" rx="10" fill="#FFFFFF" stroke="#DCE7F9" stroke-width="2"/>
            <rect x="85" y="102" width="76" height="20" rx="10" fill="#2878E5"/>
            <rect x="85" y="114" width="76" height="8" fill="#2878E5"/>
            <rect x="100" y="95" width="8" height="14" rx="4" fill="#0B3B8C"/>
            <rect x="138" y="95" width="8" height="14" rx="4" fill="#0B3B8C"/>
            <rect x="98" y="132" width="12" height="10" rx="2" fill="#DCE7F9"/>
            <rect x="117" y="132" width="12" height="10" rx="2" fill="#DCE7F9"/>
            <rect x="136" y="132" width="12" height="10" rx="2" fill="#DCE7F9"/>
            <rect x="98" y="150" width="12" height="10" rx="2" fill="#DCE7F9"/>
            <rect x="117" y="150" width="12" height="10" rx="2" fill="#93C5FD"/>
            <rect x="136" y="150" width="12" height="10" rx="2" fill="#DCE7F9"/>
            <rect x="196" y="92" width="218" height="162" rx="12" fill="#FFFFFF" stroke="#D7E4F8" stroke-width="2"/>
            <rect x="196" y="92" width="218" height="28" rx="12" fill="#1769E0"/>
            <rect x="196" y="108" width="218" height="12" fill="#1769E0"/>
            <rect x="214" y="104" width="38" height="5" rx="2.5" fill="#93C5FD"/>
            <rect x="218" y="140" width="24" height="24" rx="5" fill="#1769E0"/>
            <path d="M224 152L228.5 156.5L236.5 147.5" stroke="#FFFFFF" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"/>
            <rect x="256" y="144" width="124" height="7" rx="3.5" fill="#B9CBE8"/>
            <rect x="256" y="156" width="84" height="6" rx="3" fill="#DAE5F7"/>
            <rect x="218" y="178" width="24" height="24" rx="5" fill="#1769E0"/>
            <path d="M224 190L228.5 194.5L236.5 185.5" stroke="#FFFFFF" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"/>
            <rect x="256" y="182" width="108" height="7" rx="3.5" fill="#B9CBE8"/>
            <rect x="256" y="194" width="72" height="6" rx="3" fill="#DAE5F7"/>
            <rect x="218" y="216" width="24" height="24" rx="5" fill="#F4F7FC" stroke="#B9CBE8" stroke-width="2"/>
            <rect x="256" y="220" width="96" height="7" rx="3.5" fill="#B9CBE8"/>
            <rect x="256" y="232" width="58" height="6" rx="3" fill="#DAE5F7"/>
            <circle cx="408" cy="248" r="36" fill="#FFFFFF" stroke="#1769E0" stroke-width="5"/>
            <path d="M408 228V248L422 254" stroke="#0B3B8C" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/>
            <rect x="40" y="302" width="320" height="10" rx="5" fill="#8FB3DF"/>
            <rect x="76" y="312" width="10" height="48" fill="#A9C4E8"/>
            <rect x="308" y="312" width="10" height="48" fill="#A9C4E8"/>
            <rect x="64" y="268" width="26" height="34" rx="4" fill="#3B82F6"/>
            <path d="M77 268C77 250 56 244 50 232C64 234 74 246 77 268Z" fill="#2FA48B"/>
            <path d="M77 268C78 246 98 240 104 226C90 228 80 242 77 268Z" fill="#228B73"/>
            <path d="M77 268C75 244 77 224 77 212C83 226 83 246 77 268Z" fill="#34B396"/>
            <path d="M226 258H298L286 302H214L226 258Z" fill="#1E4D92"/>
            <rect x="190" y="298" width="96" height="6" rx="3" fill="#0B2E66"/>
            <circle cx="156" cy="212" r="21" fill="#F9C9B6"/>
            <path d="M135 210C135 193 151 186 168 190C178 192 180 202 174 206C166 205 158 202 152 210C148 216 146 220 140 220C136 218 135 214 135 210Z" fill="#061E45"/>
            <path d="M126 238C128 228 142 226 158 228C178 230 198 244 218 264L212 288L164 282L122 276L126 238Z" fill="#2E82F6"/>
            <path d="M114 272L178 282L192 346L172 346L154 302L118 300L114 272Z" fill="#0B2E66"/>
            <path d="M98 258C98 252 104 248 112 250L154 258L150 302H106L98 258Z" fill="#09316E"/>
            <rect x="116" y="302" width="12" height="48" fill="#103E85"/>
        </svg>
    </section>

    <section class="login-card-col">
        <div class="login-card">
            <div class="login-card-header">
                <h1 class="login-title">Employee Task Tracker</h1>
                <p class="login-subtitle">Create your account to get started</p>
            </div>

            <form id="registerForm" novalidate>
                <div class="form-group">
                    <label for="registerName" class="form-label">Full Name</label>
                    <div class="input-with-icon">
                        <span class="input-icon-left" aria-hidden="true">
                            <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                                <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"></path>
                                <circle cx="12" cy="7" r="4"></circle>
                            </svg>
                        </span>
                        <input type="text"
                               id="registerName"
                               name="employeeName"
                               class="form-control"
                               placeholder="Enter your full name"
                               autocomplete="name"
                               required>
                    </div>
                    <span class="field-error" id="registerNameError"></span>
                </div>

                <div class="form-group">
                    <label for="registerEmail" class="form-label">Email</label>
                    <div class="input-with-icon">
                        <span class="input-icon-left" aria-hidden="true">
                            <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                                <rect x="3" y="5" width="18" height="14" rx="2"></rect>
                                <polyline points="3 7 12 13 21 7"></polyline>
                            </svg>
                        </span>
                        <input type="email"
                               id="registerEmail"
                               name="email"
                               class="form-control"
                               placeholder="Enter your email"
                               autocomplete="email"
                               required>
                    </div>
                    <span class="field-error" id="registerEmailError"></span>
                </div>

                <div class="form-group">
                    <label for="registerPassword" class="form-label">Password</label>
                    <div class="input-with-icon">
                        <span class="input-icon-left" aria-hidden="true">
                            <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                                <rect x="5" y="11" width="14" height="10" rx="2"></rect>
                                <path d="M8 11V7a4 4 0 0 1 8 0v4"></path>
                            </svg>
                        </span>
                        <input type="password"
                               id="registerPassword"
                               name="password"
                               class="form-control has-right-icon"
                               placeholder="Minimum 6 characters"
                               autocomplete="new-password"
                               required>
                        <button type="button"
                                class="input-icon-right"
                                id="toggleRegisterPasswordBtn"
                                aria-label="Show password">
                            <svg viewBox="0 0 24 24" width="19" height="19" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                                <path d="M1 12s4-7 11-7 11 7 11 7-4 7-11 7-11-7-11-7z"></path>
                                <circle cx="12" cy="12" r="3"></circle>
                            </svg>
                        </button>
                    </div>
                    <span class="field-error" id="registerPasswordError"></span>
                </div>

                <div class="login-form-error" id="registerFormError" role="alert"></div>

                <button type="submit" class="btn btn-login-primary btn-block" id="registerSubmitBtn">
                    Register
                </button>

                <p class="auth-switch-text">
                    Already have an account?
                    <a href="${pageContext.request.contextPath}/login" class="auth-switch-btn">Login</a>
                </p>
            </form>
        </div>
    </section>
</main>

<jsp:include page="/WEB-INF/views/common/loader.jsp"/>
<jsp:include page="/WEB-INF/views/common/alert.jsp"/>

<script src="${pageContext.request.contextPath}/js/loader.js?v=${assetVersion}"></script>
<script src="${pageContext.request.contextPath}/js/alerts.js?v=${assetVersion}"></script>
<script src="${pageContext.request.contextPath}/js/api.js?v=${assetVersion}"></script>
<script src="${pageContext.request.contextPath}/js/register.js?v=${assetVersion}"></script>
</body>
</html>
