const appVersion = window.__APP_VERSION__ || 'v12.2';
const versionEl = document.getElementById('app-version');
if (versionEl) versionEl.textContent = appVersion;
