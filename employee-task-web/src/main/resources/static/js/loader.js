(function () {
    "use strict";

    let activeRequests = 0;
    let showTimer = null;

    function getLoaderElement() {
        return document.getElementById("globalLoader");
    }

    function getLoaderTextElement() {
        return document.getElementById("globalLoaderText");
    }

    function showLoader(message) {
        activeRequests += 1;

        const loader = getLoaderElement();
        if (!loader) {
            return;
        }

        const textEl = getLoaderTextElement();
        if (textEl) {
            textEl.textContent = message || "Please wait...";
        }

        if (activeRequests === 1 && !showTimer) {
            showTimer = window.setTimeout(function () {
                showTimer = null;
                if (activeRequests > 0) {
                    loader.classList.add("visible");
                    loader.setAttribute("aria-hidden", "false");
                }
            }, 120);
        }
    }

    function hideLoader() {
        if (activeRequests > 0) {
            activeRequests -= 1;
        }

        if (activeRequests > 0) {
            return;
        }

        if (showTimer) {
            window.clearTimeout(showTimer);
            showTimer = null;
        }

        const loader = getLoaderElement();
        if (loader) {
            loader.classList.remove("visible");
            loader.setAttribute("aria-hidden", "true");
        }
    }

    function forceHideLoader() {
        activeRequests = 0;
        if (showTimer) {
            window.clearTimeout(showTimer);
            showTimer = null;
        }
        const loader = getLoaderElement();
        if (loader) {
            loader.classList.remove("visible");
            loader.setAttribute("aria-hidden", "true");
        }
    }

    window.addEventListener("pageshow", forceHideLoader);

    window.showLoader = showLoader;
    window.hideLoader = hideLoader;
    window.forceHideLoader = forceHideLoader;
})();
