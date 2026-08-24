/* ============================================================
   Car Service Management — Shared JavaScript Utilities
   ============================================================ */

// ── Auth helpers ──────────────────────────────────────────────
function getToken()  { return localStorage.getItem('token'); }
function getRole()   { return localStorage.getItem('role'); }
function getUserId() { return localStorage.getItem('userId'); }

function logout() {
    localStorage.clear();
    window.location.href = 'login.html';
}

/** Returns headers with Bearer JWT for authenticated requests. */
function getAuthHeaders() {
    return {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer ' + getToken()
    };
}

/**
 * Role guard — call at top of each dashboard.
 * Redirects to login.html if no token or role doesn't match.
 */
function requireRole(expectedRole) {
    const token = getToken();
    const role  = getRole();
    if (!token || role !== expectedRole) {
        window.location.href = 'login.html';
    }
}

// ── Fetch wrapper that handles 401 globally ───────────────────
async function apiFetch(url, options = {}) {
    const response = await fetch(url, options);
    if (response.status === 401) {
        logout();
        return null;
    }
    return response;
}

// ── UI helpers ────────────────────────────────────────────────
function showAlert(elementId, message, type = 'error') {
    const el = document.getElementById(elementId);
    if (!el) return;
    el.textContent = message;
    el.className = `alert alert-${type} show`;
    setTimeout(() => el.classList.remove('show'), 5000);
}

function statusBadge(status) {
    return `<span class="badge badge-${status}">${status.replace('_', ' ')}</span>`;
}

/** Activates a sidebar section and highlights the nav link. */
function showSection(id) {
    document.querySelectorAll('.section').forEach(s => s.classList.remove('active'));
    document.querySelectorAll('.sidebar nav a').forEach(a => a.classList.remove('active'));
    const section = document.getElementById(id);
    if (section) section.classList.add('active');
    const link = document.querySelector(`[data-section="${id}"]`);
    if (link) link.classList.add('active');
}

// ── Status / enum display helpers ────────────────────────────
function formatServiceType(type) {
    return type ? type.replace(/_/g, ' ') : '';
}

function formatTier(tier) {
    return tier ? tier.charAt(0) + tier.slice(1).toLowerCase() : '';
}
