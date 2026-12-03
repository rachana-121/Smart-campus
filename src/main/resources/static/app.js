let authHeader = null;
let currentUser = null;
let allResources = [];
let currentFilter = 'ALL';

function showToast(title, message, type = 'success') {
    const container = document.getElementById('toast-container');
    const toast = document.createElement('div');
    toast.className = `toast ${type}`;
    toast.innerHTML = `<div class="toast-title">${title}</div><div>${message}</div>`;
    container.appendChild(toast);
    setTimeout(() => toast.remove(), 4500);
}

async function apiFetch(url, options = {}) {
    const headers = { 'Content-Type': 'application/json', ...(options.headers || {}) };
    if (authHeader) headers['Authorization'] = authHeader;

    const res = await fetch(url, { ...options, headers });
    const data = await res.json().catch(() => ({}));

    if (!res.ok) {
        const exName = data.exception || 'Error';
        const msg = data.message || 'Request failed';
        showToast(`⚠️ ${exName}`, msg, 'error');
        throw { exception: exName, message: msg };
    }
    return data;
}

// Auth UI
function switchAuthTab(tab) {
    document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
    event.target.classList.add('active');
    document.getElementById('login-form').classList.toggle('hidden', tab !== 'login');
    document.getElementById('register-form').classList.toggle('hidden', tab !== 'register');
}

function fillDemo(email, pass) {
    document.getElementById('login-email').value = email;
    document.getElementById('login-password').value = pass;
}

async function handleLogin(e) {
    e.preventDefault();
    const email = document.getElementById('login-email').value;
    const pass = document.getElementById('login-password').value;
    authHeader = 'Basic ' + btoa(`${email}:${pass}`);

    try {
        currentUser = await apiFetch('/api/auth/me');
        document.getElementById('auth-screen').classList.add('hidden');
        document.getElementById('dashboard-screen').classList.remove('hidden');
        document.getElementById('user-name-display').textContent = currentUser.name;

        const badge = document.getElementById('user-role-badge');
        badge.textContent = currentUser.role;
        badge.className = `role-badge ${currentUser.role === 'ADMIN' ? 'admin' : ''}`;
        document.getElementById('admin-tab-btn').classList.toggle('hidden', currentUser.role !== 'ADMIN');

        showToast('Welcome Back!', `Signed in as ${currentUser.name} (${currentUser.role})`);
        loadAllData();
    } catch (err) {
        authHeader = null;
    }
}

async function handleRegister(e) {
    e.preventDefault();
    const name = document.getElementById('reg-name').value;
    const email = document.getElementById('reg-email').value;
    const password = document.getElementById('reg-password').value;

    try {
        await apiFetch('/api/auth/register', {
            method: 'POST',
            body: JSON.stringify({ name, email, password })
        });
        showToast('Account Created!', 'You can now sign in with your new credentials.');
        document.getElementById('login-email').value = email;
        document.getElementById('login-password').value = password;
        document.querySelector('.tab-btn').click();
    } catch (err) {}
}

function logout() {
    authHeader = null;
    currentUser = null;
    document.getElementById('dashboard-screen').classList.add('hidden');
    document.getElementById('auth-screen').classList.remove('hidden');
}

function showSection(secId, btn) {
    document.querySelectorAll('.dash-section').forEach(s => s.classList.add('hidden'));
    document.getElementById(secId).classList.remove('hidden');
    document.querySelectorAll('.dash-tab').forEach(b => b.classList.remove('active'));
    btn.classList.add('active');
    loadAllData();
}

async function loadAllData() {
    await loadResources();
    await loadMyBookings();
    await loadMyWaitlist();
    if (currentUser && currentUser.role === 'ADMIN') {
        await loadAdminBookings();
    }
}

// Resources
async function loadResources() {
    allResources = await apiFetch('/api/resources');
    renderResources();
}

function filterResources(type, btn) {
    currentFilter = type;
    document.querySelectorAll('.pill').forEach(p => p.classList.remove('active'));
    btn.classList.add('active');
    renderResources();
}

function renderResources() {
    const grid = document.getElementById('resources-grid');
    const filtered = currentFilter === 'ALL' ? allResources : allResources.filter(r => r.type === currentFilter);

    grid.innerHTML = filtered.map(r => `
        <div class="res-card">
            <div>
                <div class="res-top">
                    <span class="type-tag type-${r.type}">${r.type.replace('_', ' ')}</span>
                    <span class="status-dot ${r.active ? 'active' : 'inactive'}">● ${r.active ? 'Available' : 'Deactivated'}</span>
                </div>
                <h3>${r.name}</h3>
                <p class="res-meta">📍 ${r.location} &bull; 👥 Cap: ${r.capacity}</p>
                <p class="res-meta">${r.description || ''}</p>
                <div class="res-rules">
                    <span>⏱️ Max: ${r.maxHours} hrs</span>
                    <span>${r.requiresApproval ? '🛡️ Admin Approval' : '⚡ Instant Booking'}</span>
                </div>
            </div>
            <div class="card-actions">
                <button class="btn-primary full-width" onclick="openBookingModal(${r.id})">Book / Request</button>
                ${currentUser.role === 'ADMIN' ? `
                    <button class="btn-outline" onclick="toggleResource(${r.id})">${r.active ? 'Disable' : 'Enable'}</button>
                ` : ''}
            </div>
        </div>
    `).join('');
}

// Booking Modal
function openBookingModal(resourceId) {
    const r = allResources.find(x => x.id === resourceId);
    document.getElementById('book-res-id').value = r.id;
    document.getElementById('modal-res-title').textContent = `Book: ${r.name}`;
    document.getElementById('modal-res-meta').textContent =
        `${r.type.replace('_', ' ')} • Max ${r.maxHours} hour(s) • ${r.requiresApproval ? 'Requires Admin Approval' : 'Instant Confirmation'}`;

    // Pre-fill next hour slot for smooth demo
    const now = new Date();
    now.setMinutes(0, 0, 0);
    now.setHours(now.getHours() + 1);
    const end = new Date(now.getTime() + 60 * 60 * 1000);
    const toLocalISO = d => new Date(d.getTime() - d.getTimezoneOffset() * 60000).toISOString().slice(0, 16);

    document.getElementById('book-start').value = toLocalISO(now);
    document.getElementById('book-end').value = toLocalISO(end);
    document.getElementById('waitlist-btn').classList.add('hidden');
    document.getElementById('booking-modal').classList.remove('hidden');
}

function closeModal() {
    document.getElementById('booking-modal').classList.add('hidden');
}

async function handleCreateBooking(e) {
    e.preventDefault();
    const payload = {
        resourceId: document.getElementById('book-res-id').value,
        startTime: document.getElementById('book-start').value,
        endTime: document.getElementById('book-end').value,
        purpose: document.getElementById('book-purpose').value
    };

    try {
        const res = await apiFetch('/api/bookings', { method: 'POST', body: JSON.stringify(payload) });
        showToast('Booking Submitted!', `Status: ${res.status}`);
        closeModal();
        loadAllData();
    } catch (err) {
        if (err.exception === 'BookingConflictException') {
            document.getElementById('waitlist-btn').classList.remove('hidden');
        }
    }
}

async function handleJoinWaitlist() {
    const payload = {
        resourceId: document.getElementById('book-res-id').value,
        startTime: document.getElementById('book-start').value,
        endTime: document.getElementById('book-end').value,
        purpose: document.getElementById('book-purpose').value || 'Waitlist Request'
    };

    try {
        await apiFetch('/api/waitlist', { method: 'POST', body: JSON.stringify(payload) });
        showToast('Joined FCFS Waitlist!', 'You will be auto-promoted if the current booking is cancelled.');
        closeModal();
        loadAllData();
    } catch (err) {}
}

// My Bookings & Waitlist
async function loadMyBookings() {
    const bookings = await apiFetch('/api/bookings/my');
    const container = document.getElementById('my-bookings-list');
    if (bookings.length === 0) {
        container.innerHTML = `<div class="list-item"><p>No bookings yet. Go explore Campus Resources!</p></div>`;
        return;
    }
    container.innerHTML = bookings.map(b => `
        <div class="list-item">
            <div>
                <h4>${b.resource.name} <span class="badge badge-${b.status}">${b.status}</span></h4>
                <p class="res-meta">🕒 ${b.startTime.replace('T', ' ')} → ${b.endTime.replace('T', ' ')} &bull; 📝 ${b.purpose}</p>
            </div>
            ${(b.status === 'CONFIRMED' || b.status === 'PENDING_APPROVAL') ? `
                <button class="btn-danger" onclick="cancelBooking(${b.id})">Cancel Booking</button>
            ` : ''}
        </div>
    `).join('');
}

async function cancelBooking(id) {
    try {
        const res = await apiFetch(`/api/bookings/${id}/cancel`, { method: 'POST' });
        showToast('Cancellation Processed', res.message);
        loadAllData();
    } catch (err) {}
}

async function loadMyWaitlist() {
    const list = await apiFetch('/api/waitlist/my');
    const container = document.getElementById('my-waitlist-list');
    if (list.length === 0) {
        container.innerHTML = `<div class="list-item"><p>You are not in any waitlist queues right now.</p></div>`;
        return;
    }
    container.innerHTML = list.map(w => `
        <div class="list-item">
            <div>
                <h4>${w.resourceName}</h4>
                <p class="res-meta">🕒 ${w.startTime.replace('T', ' ')} → ${w.endTime.replace('T', ' ')}</p>
            </div>
            <div class="queue-badge">FCFS Position #${w.position} of ${w.queueSize}</div>
        </div>
    `).join('');
}

// Admin Functions
async function handleAddResource(e) {
    e.preventDefault();
    const payload = {
        type: document.getElementById('new-res-type').value,
        name: document.getElementById('new-res-name').value,
        location: document.getElementById('new-res-location').value,
        capacity: document.getElementById('new-res-capacity').value,
        description: document.getElementById('new-res-desc').value
    };
    try {
        await apiFetch('/api/admin/resources', { method: 'POST', body: JSON.stringify(payload) });
        showToast('Resource Added!', `${payload.name} is now live.`);
        e.target.reset();
        loadAllData();
    } catch (err) {}
}

async function toggleResource(id) {
    try {
        await apiFetch(`/api/admin/resources/${id}/toggle`, { method: 'PUT' });
        showToast('Updated', 'Resource availability status toggled.');
        loadAllData();
    } catch (err) {}
}

async function loadAdminBookings() {
    const bookings = await apiFetch('/api/admin/bookings');
    const container = document.getElementById('admin-bookings-list');
    if (bookings.length === 0) {
        container.innerHTML = `<p class="res-meta">No bookings recorded yet.</p>`;
        return;
    }
    container.innerHTML = bookings.map(b => `
        <div class="list-item">
            <div>
                <h4>${b.resource.name} <span class="badge badge-${b.status}">${b.status}</span></h4>
                <p class="res-meta">👤 ${b.user.name} (${b.user.email}) &bull; 🕒 ${b.startTime.replace('T', ' ')}</p>
            </div>
            ${b.status === 'PENDING_APPROVAL' ? `
                <div class="card-actions">
                    <button class="btn-success" onclick="adminDecision(${b.id}, 'approve')">Approve</button>
                    <button class="btn-danger" onclick="adminDecision(${b.id}, 'reject')">Reject</button>
                </div>
            ` : ''}
        </div>
    `).join('');
}

async function adminDecision(id, action) {
    try {
        await apiFetch(`/api/admin/bookings/${id}/${action}`, { method: 'PUT' });
        showToast('Decision Saved', `Request ${action}d successfully.`);
        loadAllData();
    } catch (err) {}
}