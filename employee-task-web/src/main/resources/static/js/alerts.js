/**
 * Reusable toast notification system (stays open until dismissed with the close button)
 * and top-positioned custom confirmation modal (replaces browser alert/confirm dialogs).
 */
(function () {
    "use strict";

    const TOAST_META = {
        success: { title: "Success", icon: "\u2713" },
        error: { title: "Error", icon: "!" },
        warning: { title: "Warning", icon: "!" },
        info: { title: "Info", icon: "i" }
    };

    function getToastContainer() {
        return document.getElementById("toastContainer");
    }

    function dismissToast(toast) {
        if (!toast || toast.dataset.dismissing === "true") {
            return;
        }
        toast.dataset.dismissing = "true";
        toast.classList.add("hiding");
        window.setTimeout(function () {
            if (toast.parentNode) {
                toast.parentNode.removeChild(toast);
            }
        }, 250);
    }

    function showToast(type, message) {
        const container = getToastContainer();
        if (!container || !message) {
            return;
        }

        const meta = TOAST_META[type] || TOAST_META.info;

        const toast = document.createElement("div");
        toast.className = "toast toast-" + type;
        toast.setAttribute("role", "alert");

        const iconEl = document.createElement("div");
        iconEl.className = "toast-icon";
        iconEl.setAttribute("aria-hidden", "true");
        iconEl.textContent = meta.icon;

        const contentEl = document.createElement("div");
        contentEl.className = "toast-content";

        const titleEl = document.createElement("div");
        titleEl.className = "toast-title";
        titleEl.textContent = meta.title;

        const msgEl = document.createElement("div");
        msgEl.className = "toast-message";
        msgEl.textContent = String(message);

        contentEl.appendChild(titleEl);
        contentEl.appendChild(msgEl);

        const closeBtn = document.createElement("button");
        closeBtn.type = "button";
        closeBtn.className = "toast-close";
        closeBtn.setAttribute("aria-label", "Close notification");
        closeBtn.textContent = "\u00d7";
        closeBtn.addEventListener("click", function () {
            dismissToast(toast);
        });

        toast.appendChild(iconEl);
        toast.appendChild(contentEl);
        toast.appendChild(closeBtn);
        container.appendChild(toast);
    }

    function showSuccess(message) { showToast("success", message); }
    function showError(message) { showToast("error", message); }
    function showWarning(message) { showToast("warning", message); }
    function showInfo(message) { showToast("info", message); }

    // Shared confirmation modal state (prevents accidental double clicks while deleting).
    let activeConfirmCallback = null;
    let confirmBusy = false;

    function getModalElements() {
        return {
            modal: document.getElementById("confirmModal"),
            title: document.getElementById("confirmModalTitle"),
            message: document.getElementById("confirmModalMessage"),
            cancelBtn: document.getElementById("confirmCancelBtn"),
            acceptBtn: document.getElementById("confirmAcceptBtn")
        };
    }

    function closeConfirmation() {
        const els = getModalElements();
        if (!els.modal) {
            return;
        }
        els.modal.classList.remove("visible");
        els.modal.setAttribute("aria-hidden", "true");
        if (els.cancelBtn) els.cancelBtn.disabled = false;
        if (els.acceptBtn) els.acceptBtn.disabled = false;
        activeConfirmCallback = null;
        confirmBusy = false;
    }

    function showConfirmation(title, message, onConfirm, confirmLabel) {
        const els = getModalElements();
        if (!els.modal) {
            return;
        }

        activeConfirmCallback = typeof onConfirm === "function" ? onConfirm : null;
        confirmBusy = false;

        if (els.message) els.message.textContent = message || "Are you sure you want to delete this task?";
        if (els.acceptBtn) {
            els.acceptBtn.textContent = confirmLabel || "Yes";
            els.acceptBtn.disabled = false;
        }
        if (els.cancelBtn) {
            els.cancelBtn.textContent = "No";
            els.cancelBtn.disabled = false;
        }

        els.modal.classList.add("visible");
        els.modal.setAttribute("aria-hidden", "false");

        if (els.cancelBtn) els.cancelBtn.focus();
    }

    document.addEventListener("DOMContentLoaded", function () {
        const els = getModalElements();
        if (!els.modal) {
            return;
        }

        if (els.cancelBtn) {
            els.cancelBtn.addEventListener("click", function () {
                if (!confirmBusy) closeConfirmation();
            });
        }

        const closeIconBtn = document.getElementById("confirmCloseIconBtn");
        if (closeIconBtn) {
            closeIconBtn.addEventListener("click", function () {
                if (!confirmBusy) closeConfirmation();
            });
        }

        if (els.acceptBtn) {
            els.acceptBtn.addEventListener("click", async function () {
                if (confirmBusy || !activeConfirmCallback) return;
                confirmBusy = true;
                els.acceptBtn.disabled = true;
                if (els.cancelBtn) els.cancelBtn.disabled = true;

                const callback = activeConfirmCallback;
                try {
                    await callback();
                    closeConfirmation();
                } catch (err) {
                    confirmBusy = false;
                    els.acceptBtn.disabled = false;
                    if (els.cancelBtn) els.cancelBtn.disabled = false;
                }
            });
        }

        els.modal.addEventListener("click", function (event) {
            if (event.target === els.modal && !confirmBusy) closeConfirmation();
        });

        document.addEventListener("keydown", function (event) {
            if (event.key === "Escape" && els.modal.classList.contains("visible") && !confirmBusy) {
                closeConfirmation();
            }
        });
    });

    window.showSuccess = showSuccess;
    window.showError = showError;
    window.showWarning = showWarning;
    window.showInfo = showInfo;
    window.showConfirmation = showConfirmation;
    window.closeConfirmation = closeConfirmation;
})();
