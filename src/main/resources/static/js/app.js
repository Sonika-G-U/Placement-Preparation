/* ==========================================================================
   PlacementPrep - Frontend Application Logic & REST API Client
   ========================================================================== */

const API_BASE = '/api';

const state = {
    token: localStorage.getItem('pp_token') || null,
    user: JSON.parse(localStorage.getItem('pp_user') || 'null'),
    companies: [],
    selectedCompanyId: null,
    activeQuestionCategory: 'JAVA',
    activeAdminTab: 'students',
    currentModalExperienceId: null
};

// ==================== INITIALIZATION ====================
document.addEventListener('DOMContentLoaded', async () => {
    bindNavigation();
    bindFormsAndButtons();
    setDefaultInterviewDate();

    if (state.token) {
        await refreshCurrentUser();
    }
    updateAuthUI();

    const initialRoute = (window.location.hash || '#dashboard').replace('#', '');
    navigateTo(initialRoute || 'dashboard', false);
});

window.addEventListener('hashchange', () => {
    const route = (window.location.hash || '#dashboard').replace('#', '');
    navigateTo(route || 'dashboard', false);
});

// ==================== API HELPER ====================
async function apiFetch(endpoint, options = {}) {
    const headers = { 'Content-Type': 'application/json', ...(options.headers || {}) };
    if (state.token) {
        headers['Authorization'] = `Bearer ${state.token}`;
    }

    const response = await fetch(`${API_BASE}${endpoint}`, {
        ...options,
        headers
    });

    const contentType = response.headers.get('content-type') || '';
    const data = contentType.includes('application/json') ? await response.json() : null;

    if (!response.ok) {
        if (response.status === 401 && state.token) {
            clearSession();
            updateAuthUI();
        }
        let message = (data && data.message) ? data.message : `Request failed (${response.status})`;
        if (data && data.fieldErrors) {
            const details = Object.values(data.fieldErrors).join(' | ');
            message = `${message} ${details}`;
        }
        throw new Error(message);
    }

    return data;
}

// ==================== AUTH & SESSION ====================
async function refreshCurrentUser() {
    try {
        const user = await apiFetch('/auth/me');
        state.user = user;
        localStorage.setItem('pp_user', JSON.stringify(user));
    } catch (err) {
        clearSession();
    }
}

function setSession(token, user) {
    state.token = token;
    state.user = user;
    localStorage.setItem('pp_token', token);
    localStorage.setItem('pp_user', JSON.stringify(user));
    updateAuthUI();
}

function clearSession() {
    state.token = null;
    state.user = null;
    localStorage.removeItem('pp_token');
    localStorage.removeItem('pp_user');
}

function updateAuthUI() {
    const container = document.getElementById('navAuthActions');
    const adminLink = document.getElementById('adminNavLink');

    if (state.user) {
        const initials = getInitials(state.user.fullName);
        container.innerHTML = `
            <button class="user-chip" onclick="navigateTo('profile')" title="View Student Profile">
                <span class="chip-dot">${escapeHtml(initials)}</span>
                <span>${escapeHtml(state.user.fullName.split(' ')[0])}</span>
            </button>
            <button class="btn btn-sm btn-outline-light" id="logoutBtn">Logout</button>
        `;
        document.getElementById('logoutBtn').addEventListener('click', handleLogout);

        if (state.user.role === 'ADMIN') {
            adminLink.classList.remove('hidden');
        } else {
            adminLink.classList.add('hidden');
        }
    } else {
        container.innerHTML = `
            <button class="btn btn-sm btn-outline-light" onclick="navigateTo('login')">Login</button>
            <button class="btn btn-sm btn-light" onclick="navigateTo('register')">Register</button>
        `;
        adminLink.classList.add('hidden');
    }
}

async function handleLogout() {
    try {
        await apiFetch('/auth/logout', { method: 'POST' });
    } catch (_) {
        // Ignore network errors on stateless logout
    }
    clearSession();
    updateAuthUI();
    showToast('Signed out successfully.', 'success');
    navigateTo('dashboard');
}

// ==================== NAVIGATION ====================
function bindNavigation() {
    const navToggle = document.getElementById('navToggle');
    const navLinks = document.getElementById('navLinks');

    navToggle.addEventListener('click', () => {
        const isOpen = navLinks.classList.toggle('open');
        navToggle.setAttribute('aria-expanded', String(isOpen));
    });

    document.querySelectorAll('.nav-link').forEach(link => {
        link.addEventListener('click', (e) => {
            e.preventDefault();
            navLinks.classList.remove('open');
            navigateTo(link.dataset.route);
        });
    });
}

function navigateTo(route, updateHash = true) {
    const protectedRoutes = ['share', 'bookmarks', 'profile'];
    if (protectedRoutes.includes(route) && !state.user) {
        showToast('Please sign in to access this feature.', 'info');
        route = 'login';
    }
    if (route === 'admin') {
        if (!state.user || state.user.role !== 'ADMIN') {
            showToast('Administrator privileges required.', 'error');
            route = 'dashboard';
        }
    }

    const targetView = document.getElementById(`view-${route}`);
    if (!targetView) {
        route = 'dashboard';
    }

    document.querySelectorAll('.page-view').forEach(view => view.classList.remove('active'));
    document.getElementById(`view-${route}`).classList.add('active');

    document.querySelectorAll('.nav-link').forEach(link => {
        link.classList.toggle('active', link.dataset.route === route);
    });

    if (updateHash && window.location.hash !== `#${route}`) {
        window.location.hash = route;
    }

    window.scrollTo({ top: 0, behavior: 'smooth' });

    // Load live data for the active route
    switch (route) {
        case 'dashboard':
            loadDashboard();
            break;
        case 'experiences':
            loadCompaniesAndExperiences();
            break;
        case 'share':
            populateShareCompanyDropdown();
            break;
        case 'questions':
            loadQuestionBank();
            break;
        case 'bookmarks':
            loadBookmarksPage();
            break;
        case 'profile':
            loadProfilePage();
            break;
        case 'admin':
            loadAdminDashboard();
            break;
        default:
            break;
    }
}

// ==================== 1. DASHBOARD ====================
async function loadDashboard() {
    const greeting = document.getElementById('heroGreeting');
    greeting.textContent = state.user
        ? `Welcome back, ${state.user.fullName.split(' ')[0]}!`
        : 'Ace Your Next Campus Interview';

    try {
        const data = await apiFetch('/dashboard/summary');
        document.getElementById('statTotalExperiences').textContent = data.totalExperiences;
        document.getElementById('statTotalCompanies').textContent = data.totalCompanies;
        document.getElementById('statTotalQuestions').textContent = data.totalQuestions;
        document.getElementById('statMyBookmarks').textContent = data.myBookmarksCount;

        state.companies = data.availableCompanies || [];
        renderDashboardCompanies(state.companies);
        renderExperienceGrid('dashboardRecentGrid', data.recentExperiences || [], 'No interview experiences shared yet.');

        if (!state.user) {
            document.getElementById('dashboardBookmarksGrid').innerHTML = `
                <div class="empty-state">
                    <h3>Save Experiences for Revision</h3>
                    <p>Sign in to bookmark useful company interview stories and access them anytime.</p>
                    <button class="btn btn-primary btn-sm" style="margin-top:0.75rem" onclick="navigateTo('login')">Sign In Now</button>
                </div>`;
        } else {
            renderExperienceGrid('dashboardBookmarksGrid', data.bookmarkedExperiences || [],
                'You have not bookmarked any experiences yet. Click the bookmark icon on any card to save it.');
        }
    } catch (err) {
        showToast(err.message, 'error');
    }
}

function renderDashboardCompanies(companies) {
    const grid = document.getElementById('dashboardCompaniesGrid');
    if (!companies.length) {
        grid.innerHTML = `<div class="empty-state"><p>No companies available yet.</p></div>`;
        return;
    }

    grid.innerHTML = companies.slice(0, 8).map(c => `
        <div class="company-chip" onclick="openCompanyExperiences(${c.id})">
            <div class="company-avatar" style="background:${escapeHtml(c.logoColor || '#1e3a8a')}">
                ${escapeHtml(c.name.charAt(0).toUpperCase())}
            </div>
            <div class="company-chip-meta">
                <h4>${escapeHtml(c.name)}</h4>
                <span>${c.experienceCount} ${c.experienceCount === 1 ? 'Experience' : 'Experiences'}</span>
            </div>
        </div>
    `).join('');
}

function openCompanyExperiences(companyId) {
    state.selectedCompanyId = companyId;
    navigateTo('experiences');
}

// ==================== 2. COMPANY-WISE EXPERIENCES ====================
async function loadCompaniesAndExperiences() {
    try {
        const companies = await apiFetch('/companies');
        state.companies = companies;
        renderCompanyFilterPills(companies);
        await fetchFilteredExperiences();
    } catch (err) {
        showToast(err.message, 'error');
    }
}

function renderCompanyFilterPills(companies) {
    const container = document.getElementById('companyFilterPills');
    const allPill = `<button class="company-pill ${!state.selectedCompanyId ? 'active' : ''}" onclick="selectCompanyFilter(null)">All Companies</button>`;
    const pills = companies.map(c => `
        <button class="company-pill ${state.selectedCompanyId === c.id ? 'active' : ''}" onclick="selectCompanyFilter(${c.id})">
            ${escapeHtml(c.name)} (${c.experienceCount})
        </button>
    `).join('');
    container.innerHTML = allPill + pills;
}

function selectCompanyFilter(companyId) {
    state.selectedCompanyId = companyId;
    if (companyId) {
        document.getElementById('filterCompanyInput').value = '';
    }
    renderCompanyFilterPills(state.companies);
    fetchFilteredExperiences();
}

async function fetchFilteredExperiences() {
    const companyName = document.getElementById('filterCompanyInput').value.trim();
    const jobRole = document.getElementById('filterRoleInput').value.trim();
    const difficulty = document.getElementById('filterDifficultySelect').value;
    const finalResult = document.getElementById('filterResultSelect').value;

    if (companyName) {
        state.selectedCompanyId = null;
        renderCompanyFilterPills(state.companies);
    }

    const params = new URLSearchParams();
    if (state.selectedCompanyId) params.append('companyId', state.selectedCompanyId);
    if (companyName) params.append('companyName', companyName);
    if (jobRole) params.append('jobRole', jobRole);
    if (difficulty) params.append('difficulty', difficulty);
    if (finalResult) params.append('finalResult', finalResult);

    updateSelectedCompanyBanner();

    try {
        const experiences = await apiFetch(`/experiences?${params.toString()}`);
        document.getElementById('experiencesResultsMeta').textContent =
            `Showing ${experiences.length} interview ${experiences.length === 1 ? 'experience' : 'experiences'}`;
        renderExperienceGrid('experiencesListGrid', experiences,
            'No interview experiences match your search filters. Try clearing filters or share your own!');
    } catch (err) {
        showToast(err.message, 'error');
    }
}

function updateSelectedCompanyBanner() {
    const banner = document.getElementById('selectedCompanyBanner');
    if (!state.selectedCompanyId) {
        banner.classList.add('hidden');
        return;
    }
    const company = state.companies.find(c => c.id === state.selectedCompanyId);
    if (!company) {
        banner.classList.add('hidden');
        return;
    }
    banner.classList.remove('hidden');
    banner.innerHTML = `
        <div>
            <h2 style="color:var(--navy-900);margin-bottom:0.2rem">${escapeHtml(company.name)}</h2>
            <p style="font-size:0.88rem;color:var(--text-muted)">
                ${escapeHtml(company.industry || 'Technology')} &bull;
                ${escapeHtml(company.headquarters || 'Global')}
                ${company.description ? ` &mdash; ${escapeHtml(company.description)}` : ''}
            </p>
        </div>
        <div style="display:flex;gap:0.65rem;align-items:center">
            <span class="pill pill-info">${company.experienceCount} Experiences</span>
            <span class="pill pill-selected">${company.selectedCount} Selected</span>
            ${company.website ? `<a class="btn btn-sm btn-secondary" href="${escapeHtml(company.website)}" target="_blank" rel="noopener">Website</a>` : ''}
        </div>
    `;
}

// ==================== EXPERIENCE CARD RENDERER ====================
function renderExperienceGrid(containerId, list, emptyText) {
    const container = document.getElementById(containerId);
    if (!list || !list.length) {
        container.innerHTML = `
            <div class="empty-state">
                <h3>Nothing Here Yet</h3>
                <p>${escapeHtml(emptyText)}</p>
            </div>`;
        return;
    }

    container.innerHTML = list.map(exp => {
        const diffClass = `pill-${exp.difficulty.toLowerCase()}`;
        const resClass = `pill-${exp.finalResult.toLowerCase()}`;
        return `
            <article class="exp-card">
                <div>
                    <div class="exp-card-top">
                        <div class="exp-company-row">
                            <div class="company-avatar" style="background:${escapeHtml(exp.companyLogoColor || '#1e3a8a')}">
                                ${escapeHtml(exp.companyName.charAt(0).toUpperCase())}
                            </div>
                            <div>
                                <h3>${escapeHtml(exp.companyName)}</h3>
                                <div class="exp-role">${escapeHtml(exp.jobRole)}</div>
                            </div>
                        </div>
                        <button class="bookmark-btn ${exp.bookmarked ? 'saved' : ''}"
                                onclick="handleToggleBookmark(${exp.id}, this)"
                                title="${exp.bookmarked ? 'Remove bookmark' : 'Bookmark experience'}"
                                aria-label="Toggle bookmark">
                            <svg width="17" height="17" viewBox="0 0 24 24" fill="${exp.bookmarked ? 'currentColor' : 'none'}" stroke="currentColor" stroke-width="2.2">
                                <path d="M19 21l-7-5-7 5V5a2 2 0 0 1 2-2h10a2 2 0 0 1 2 2z"/>
                            </svg>
                        </button>
                    </div>

                    <div class="exp-badges" style="margin:0.85rem 0">
                        <span class="pill ${diffClass}">${escapeHtml(exp.difficulty)}</span>
                        <span class="pill ${resClass}">${escapeHtml(exp.finalResult)}</span>
                        <span class="pill pill-info">${exp.numRounds} Rounds</span>
                        <span class="pill pill-info">${escapeHtml(exp.interviewDate)}</span>
                    </div>

                    <p class="exp-snippet">${escapeHtml(exp.experienceDescription)}</p>
                </div>

                <div class="exp-card-footer">
                    <span>By <strong>${escapeHtml(exp.authorName)}</strong></span>
                    <button class="btn btn-sm btn-secondary" onclick="openExperienceDetail(${exp.id})">Read Full Story</button>
                </div>
            </article>
        `;
    }).join('');
}

async function handleToggleBookmark(experienceId, btnEl) {
    if (!state.user) {
        showToast('Please sign in to bookmark interview experiences.', 'info');
        navigateTo('login');
        return;
    }
    try {
        const res = await apiFetch(`/bookmarks/toggle/${experienceId}`, { method: 'POST' });
        showToast(res.message, 'success');
        if (btnEl) {
            btnEl.classList.toggle('saved', res.bookmarked);
            const svg = btnEl.querySelector('svg');
            if (svg) svg.setAttribute('fill', res.bookmarked ? 'currentColor' : 'none');
        }
        const activeRoute = (window.location.hash || '#dashboard').replace('#', '');
        if (activeRoute === 'bookmarks') loadBookmarksPage();
        if (activeRoute === 'dashboard') loadDashboard();
    } catch (err) {
        showToast(err.message, 'error');
    }
}

// ==================== EXPERIENCE DETAIL MODAL + FEEDBACK ====================
async function openExperienceDetail(experienceId) {
    state.currentModalExperienceId = experienceId;
    const modal = document.getElementById('experienceDetailModal');
    const body = document.getElementById('experienceModalBody');
    body.innerHTML = '<p>Loading experience details...</p>';
    modal.classList.remove('hidden');

    try {
        const [exp, feedbackList] = await Promise.all([
            apiFetch(`/experiences/${experienceId}`),
            apiFetch(`/feedback/experience/${experienceId}`)
        ]);

        const diffClass = `pill-${exp.difficulty.toLowerCase()}`;
        const resClass = `pill-${exp.finalResult.toLowerCase()}`;

        body.innerHTML = `
            <div style="display:flex;justify-content:space-between;align-items:flex-start;gap:1rem;padding-right:2rem;flex-wrap:wrap">
                <div class="exp-company-row">
                    <div class="company-avatar" style="background:${escapeHtml(exp.companyLogoColor || '#1e3a8a')}">
                        ${escapeHtml(exp.companyName.charAt(0).toUpperCase())}
                    </div>
                    <div>
                        <h2 style="color:var(--navy-900)">${escapeHtml(exp.companyName)} &mdash; ${escapeHtml(exp.jobRole)}</h2>
                        <p style="font-size:0.86rem;color:var(--text-muted)">
                            Shared by <strong>${escapeHtml(exp.authorName)}</strong>
                            ${exp.authorCollege ? `(${escapeHtml(exp.authorCollege)}, ${escapeHtml(exp.authorBranch || '')} ${exp.authorGraduationYear || ''})` : ''}
                        </p>
                    </div>
                </div>
                <button class="btn btn-sm ${exp.bookmarked ? 'btn-primary' : 'btn-secondary'}"
                        onclick="handleToggleBookmark(${exp.id}); openExperienceDetail(${exp.id});">
                    ${exp.bookmarked ? 'Bookmarked' : 'Bookmark Story'}
                </button>
            </div>

            <div class="exp-badges" style="margin:1rem 0">
                <span class="pill ${diffClass}">Difficulty: ${escapeHtml(exp.difficulty)}</span>
                <span class="pill ${resClass}">Result: ${escapeHtml(exp.finalResult)}</span>
                <span class="pill pill-info">${exp.numRounds} Interview Rounds</span>
                <span class="pill pill-info">Date: ${escapeHtml(exp.interviewDate)}</span>
                ${exp.feedbackCount > 0 ? `<span class="pill pill-role">Rating: ${exp.averageRating}/5 (${exp.feedbackCount})</span>` : ''}
            </div>

            <div class="detail-section">
                <h4>Interview Experience Overview</h4>
                <p>${escapeHtml(exp.experienceDescription)}</p>
            </div>

            ${exp.technicalQuestions ? `
            <div class="detail-section">
                <h4>Technical Questions Asked</h4>
                <p>${escapeHtml(exp.technicalQuestions)}</p>
            </div>` : ''}

            ${exp.codingQuestions ? `
            <div class="detail-section">
                <h4>Coding Questions Asked</h4>
                <p>${escapeHtml(exp.codingQuestions)}</p>
            </div>` : ''}

            ${exp.hrQuestions ? `
            <div class="detail-section">
                <h4>HR Questions Asked</h4>
                <p>${escapeHtml(exp.hrQuestions)}</p>
            </div>` : ''}

            ${exp.preparationTips ? `
            <div class="detail-section">
                <h4>Preparation Tips &amp; Resources</h4>
                <p>${escapeHtml(exp.preparationTips)}</p>
            </div>` : ''}

            <div class="feedback-box">
                <h3 style="margin-bottom:0.75rem;color:var(--navy-900)">Student Feedback &amp; Reviews (${feedbackList.length})</h3>
                <div id="modalFeedbackList">
                    ${feedbackList.length ? feedbackList.map(f => `
                        <div class="feedback-item">
                            <div style="display:flex;justify-content:space-between;margin-bottom:0.25rem">
                                <strong>${escapeHtml(f.authorName)}</strong>
                                <span style="color:#d97706;font-weight:700">${'★'.repeat(f.rating)}${'☆'.repeat(5 - f.rating)}</span>
                            </div>
                            <p>${escapeHtml(f.comment)}</p>
                        </div>
                    `).join('') : '<p style="font-size:0.86rem;color:var(--text-muted);margin-bottom:0.8rem">No feedback yet. Be the first to rate this experience!</p>'}
                </div>

                ${state.user ? `
                <form id="experienceFeedbackForm" style="margin-top:0.85rem;background:#f8fafd;padding:0.9rem;border-radius:8px;border:1px solid var(--border)">
                    <div class="form-grid" style="margin-bottom:0.5rem">
                        <div class="form-group" style="margin-bottom:0">
                            <label for="fbRating">Helpfulness Rating</label>
                            <select id="fbRating">
                                <option value="5">5 - Very Helpful</option>
                                <option value="4">4 - Helpful</option>
                                <option value="3">3 - Good</option>
                                <option value="2">2 - Fair</option>
                                <option value="1">1 - Needs Detail</option>
                            </select>
                        </div>
                        <div class="form-group" style="margin-bottom:0">
                            <label for="fbComment">Your Comment</label>
                            <input type="text" id="fbComment" placeholder="Was this helpful for your prep?" required>
                        </div>
                    </div>
                    <button type="submit" class="btn btn-sm btn-primary">Post Feedback</button>
                </form>` : `<p style="font-size:0.84rem;color:var(--text-muted)"><a href="#login" onclick="closeAllModals();navigateTo('login');return false;">Sign in</a> to post feedback on this experience.</p>`}
            </div>
        `;

        const fbForm = document.getElementById('experienceFeedbackForm');
        if (fbForm) {
            fbForm.addEventListener('submit', async (e) => {
                e.preventDefault();
                const rating = parseInt(document.getElementById('fbRating').value, 10);
                const comment = document.getElementById('fbComment').value.trim();
                if (comment.length < 3) {
                    showToast('Please enter a short comment.', 'error');
                    return;
                }
                try {
                    await apiFetch('/feedback', {
                        method: 'POST',
                        body: JSON.stringify({ experienceId: exp.id, rating, comment })
                    });
                    showToast('Feedback posted!', 'success');
                    openExperienceDetail(exp.id);
                } catch (err) {
                    showToast(err.message, 'error');
                }
            });
        }
    } catch (err) {
        body.innerHTML = `<p style="color:var(--danger-text)">${escapeHtml(err.message)}</p>`;
    }
}

// ==================== 3. SHARE INTERVIEW EXPERIENCE ====================
async function populateShareCompanyDropdown() {
    try {
        const companies = await apiFetch('/companies');
        state.companies = companies;
        const select = document.getElementById('expCompanySelect');
        const options = companies.map(c => `<option value="${c.id}">${escapeHtml(c.name)}</option>`).join('');
        select.innerHTML = `<option value="">-- Choose an existing company --</option>${options}<option value="__OTHER__">+ Other (Enter new company name)</option>`;
    } catch (err) {
        showToast(err.message, 'error');
    }
}

function setDefaultInterviewDate() {
    const dateInput = document.getElementById('expInterviewDate');
    if (dateInput && !dateInput.value) {
        dateInput.value = new Date().toISOString().split('T')[0];
    }
}

// ==================== 4. INTERVIEW QUESTION BANK ====================
async function loadQuestionBank() {
    try {
        const counts = await apiFetch('/questions/counts');
        Object.entries(counts).forEach(([cat, count]) => {
            const badge = document.getElementById(`qCount-${cat}`);
            if (badge) badge.textContent = count;
        });
        await fetchQuestions();
    } catch (err) {
        showToast(err.message, 'error');
    }
}

async function fetchQuestions() {
    const difficulty = document.getElementById('questionDifficultyFilter').value;
    const keyword = document.getElementById('questionSearchInput').value.trim();

    const params = new URLSearchParams();
    params.append('category', state.activeQuestionCategory);
    if (difficulty) params.append('difficulty', difficulty);
    if (keyword) params.append('keyword', keyword);

    try {
        const questions = await apiFetch(`/questions?${params.toString()}`);
        const container = document.getElementById('questionsListContainer');

        if (!questions.length) {
            container.innerHTML = `
                <div class="empty-state">
                    <h3>No Questions Found</h3>
                    <p>Try another keyword or contribute a new question to this category.</p>
                </div>`;
            return;
        }

        container.innerHTML = questions.map((q, idx) => `
            <div class="question-card">
                <div class="question-header">
                    <div>
                        <div class="question-title">${idx + 1}. ${escapeHtml(q.questionText)}</div>
                        <div class="question-meta">
                            <span class="pill pill-${q.difficulty.toLowerCase()}">${escapeHtml(q.difficulty)}</span>
                            ${q.companyTag ? `<span class="pill pill-info">Asked at: ${escapeHtml(q.companyTag)}</span>` : ''}
                            <span>Added by ${escapeHtml(q.createdByName || 'PlacementPrep Team')}</span>
                        </div>
                    </div>
                    <div style="display:flex;gap:0.45rem;flex-shrink:0">
                        ${q.answerHint ? `<button class="btn btn-sm btn-secondary" onclick="toggleAnswerHint(${q.id}, this)">Show Answer</button>` : ''}
                        ${state.user && state.user.role === 'ADMIN' ? `<button class="btn btn-sm btn-danger" onclick="adminDeleteQuestion(${q.id})">Delete</button>` : ''}
                    </div>
                </div>
                ${q.answerHint ? `<div class="answer-box hidden" id="answer-${q.id}">${escapeHtml(q.answerHint)}</div>` : ''}
            </div>
        `).join('');
    } catch (err) {
        showToast(err.message, 'error');
    }
}

function toggleAnswerHint(id, btn) {
    const box = document.getElementById(`answer-${id}`);
    if (!box) return;
    const isHidden = box.classList.toggle('hidden');
    btn.textContent = isHidden ? 'Show Answer' : 'Hide Answer';
}

async function adminDeleteQuestion(id) {
    if (!confirm('Delete this question from the Question Bank?')) return;
    try {
        await apiFetch(`/admin/questions/${id}`, { method: 'DELETE' });
        showToast('Question deleted.', 'success');
        loadQuestionBank();
    } catch (err) {
        showToast(err.message, 'error');
    }
}

// ==================== 5. BOOKMARKS ====================
async function loadBookmarksPage() {
    try {
        const list = await apiFetch('/bookmarks');
        renderExperienceGrid('bookmarksListGrid', list,
            'You have no bookmarked experiences yet. Browse Companies & Experiences and click the bookmark icon!');
    } catch (err) {
        showToast(err.message, 'error');
    }
}

// ==================== 6. PROFILE ====================
async function loadProfilePage() {
    try {
        const [profile, myExps] = await Promise.all([
            apiFetch('/auth/me'),
            apiFetch('/experiences/my')
        ]);

        state.user = profile;
        localStorage.setItem('pp_user', JSON.stringify(profile));

        document.getElementById('profileAvatarInitials').textContent = getInitials(profile.fullName);
        document.getElementById('profileDisplayName').textContent = profile.fullName;
        document.getElementById('profileDisplayEmail').textContent = profile.email;
        document.getElementById('profileRoleBadge').textContent = profile.role;

        document.getElementById('profFullName').value = profile.fullName || '';
        document.getElementById('profCollege').value = profile.college || '';
        document.getElementById('profBranch').value = profile.branch || '';
        document.getElementById('profGradYear').value = profile.graduationYear || '';
        document.getElementById('profBio').value = profile.bio || '';

        const listEl = document.getElementById('mySharedExperiencesList');
        if (!myExps.length) {
            listEl.innerHTML = `<p style="color:var(--text-muted);font-size:0.9rem">You haven't shared any experiences yet. <a href="#share" onclick="navigateTo('share');return false;">Share your first one!</a></p>`;
        } else {
            listEl.innerHTML = myExps.map(exp => `
                <div class="my-shared-item">
                    <div>
                        <strong>${escapeHtml(exp.companyName)} &mdash; ${escapeHtml(exp.jobRole)}</strong>
                        <div style="font-size:0.8rem;color:var(--text-muted)">
                            ${escapeHtml(exp.interviewDate)} &bull; ${escapeHtml(exp.difficulty)} &bull; ${escapeHtml(exp.finalResult)}
                        </div>
                    </div>
                    <div style="display:flex;gap:0.4rem">
                        <button class="btn btn-sm btn-secondary" onclick="openExperienceDetail(${exp.id})">View</button>
                        <button class="btn btn-sm btn-danger" onclick="deleteMyExperience(${exp.id})">Delete</button>
                    </div>
                </div>
            `).join('');
        }
    } catch (err) {
        showToast(err.message, 'error');
    }
}

async function deleteMyExperience(id) {
    if (!confirm('Are you sure you want to delete this interview experience?')) return;
    try {
        await apiFetch(`/experiences/${id}`, { method: 'DELETE' });
        showToast('Experience deleted.', 'success');
        loadProfilePage();
    } catch (err) {
        showToast(err.message, 'error');
    }
}

// ==================== 7. ADMIN DASHBOARD ====================
async function loadAdminDashboard() {
    try {
        const stats = await apiFetch('/admin/stats');
        document.getElementById('adminStatStudents').textContent = stats.totalStudents;
        document.getElementById('adminStatExperiences').textContent = stats.totalExperiences;
        document.getElementById('adminStatCompanies').textContent = stats.totalCompanies;
        document.getElementById('adminStatFeedback').textContent = stats.totalFeedback;

        renderAdminTab(state.activeAdminTab);
    } catch (err) {
        showToast(err.message, 'error');
    }
}

async function renderAdminTab(tab) {
    state.activeAdminTab = tab;
    document.querySelectorAll('#adminTabs .cat-tab').forEach(btn => {
        btn.classList.toggle('active', btn.dataset.adminTab === tab);
    });

    const panel = document.getElementById('adminTabContent');
    panel.innerHTML = '<p>Loading...</p>';

    try {
        if (tab === 'students') {
            const users = await apiFetch('/admin/students');
            panel.innerHTML = `
                <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:1rem">
                    <h3>Registered Students &amp; Users (${users.length})</h3>
                </div>
                <div class="table-responsive">
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Name</th>
                                <th>Email</th>
                                <th>College</th>
                                <th>Branch</th>
                                <th>Grad Year</th>
                                <th>Role</th>
                                <th>Shared</th>
                            </tr>
                        </thead>
                        <tbody>
                            ${users.map(u => `
                                <tr>
                                    <td><strong>${escapeHtml(u.fullName)}</strong></td>
                                    <td>${escapeHtml(u.email)}</td>
                                    <td>${escapeHtml(u.college || '-')}</td>
                                    <td>${escapeHtml(u.branch || '-')}</td>
                                    <td>${u.graduationYear || '-'}</td>
                                    <td><span class="pill pill-role">${escapeHtml(u.role)}</span></td>
                                    <td>${u.sharedCount}</td>
                                </tr>
                            `).join('')}
                        </tbody>
                    </table>
                </div>`;
        } else if (tab === 'experiences') {
            const exps = await apiFetch('/admin/experiences');
            panel.innerHTML = `
                <h3 style="margin-bottom:1rem">Submitted Interview Experiences (${exps.length})</h3>
                <div class="table-responsive">
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Company</th>
                                <th>Job Role</th>
                                <th>Author</th>
                                <th>Difficulty</th>
                                <th>Result</th>
                                <th>Date</th>
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            ${exps.map(e => `
                                <tr>
                                    <td><strong>${escapeHtml(e.companyName)}</strong></td>
                                    <td>${escapeHtml(e.jobRole)}</td>
                                    <td>${escapeHtml(e.authorName)}</td>
                                    <td><span class="pill pill-${e.difficulty.toLowerCase()}">${escapeHtml(e.difficulty)}</span></td>
                                    <td><span class="pill pill-${e.finalResult.toLowerCase()}">${escapeHtml(e.finalResult)}</span></td>
                                    <td>${escapeHtml(e.interviewDate)}</td>
                                    <td style="display:flex;gap:0.4rem">
                                        <button class="btn btn-sm btn-secondary" onclick="openExperienceDetail(${e.id})">Inspect</button>
                                        <button class="btn btn-sm btn-danger" onclick="adminDeleteExperience(${e.id})">Delete</button>
                                    </td>
                                </tr>
                            `).join('')}
                        </tbody>
                    </table>
                </div>`;
        } else if (tab === 'companies') {
            const companies = await apiFetch('/companies');
            state.companies = companies;
            panel.innerHTML = `
                <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:1rem;flex-wrap:wrap;gap:0.75rem">
                    <h3>Manage Companies (${companies.length})</h3>
                    <button class="btn btn-primary btn-sm" onclick="openCompanyModal()">+ Add Company</button>
                </div>
                <div class="table-responsive">
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Company</th>
                                <th>Industry</th>
                                <th>Headquarters</th>
                                <th>Experiences</th>
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            ${companies.map(c => `
                                <tr>
                                    <td><strong>${escapeHtml(c.name)}</strong></td>
                                    <td>${escapeHtml(c.industry || '-')}</td>
                                    <td>${escapeHtml(c.headquarters || '-')}</td>
                                    <td>${c.experienceCount}</td>
                                    <td style="display:flex;gap:0.4rem">
                                        <button class="btn btn-sm btn-secondary" onclick="openCompanyModal(${c.id})">Edit</button>
                                        <button class="btn btn-sm btn-danger" onclick="adminDeleteCompany(${c.id})">Delete</button>
                                    </td>
                                </tr>
                            `).join('')}
                        </tbody>
                    </table>
                </div>`;
        } else if (tab === 'feedback') {
            const feedback = await apiFetch('/admin/feedback');
            panel.innerHTML = `
                <h3 style="margin-bottom:1rem">User Feedback &amp; Reviews (${feedback.length})</h3>
                <div class="table-responsive">
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Student</th>
                                <th>Experience</th>
                                <th>Rating</th>
                                <th>Comment</th>
                                <th>Action</th>
                            </tr>
                        </thead>
                        <tbody>
                            ${feedback.map(f => `
                                <tr>
                                    <td><strong>${escapeHtml(f.authorName)}</strong></td>
                                    <td>${escapeHtml(f.experienceSummary || 'Platform')}</td>
                                    <td>${f.rating}/5</td>
                                    <td>${escapeHtml(f.comment)}</td>
                                    <td><button class="btn btn-sm btn-danger" onclick="adminDeleteFeedback(${f.id})">Delete</button></td>
                                </tr>
                            `).join('')}
                        </tbody>
                    </table>
                </div>`;
        }
    } catch (err) {
        panel.innerHTML = `<p style="color:var(--danger-text)">${escapeHtml(err.message)}</p>`;
    }
}

async function adminDeleteExperience(id) {
    if (!confirm('Remove this interview experience permanently?')) return;
    try {
        await apiFetch(`/admin/experiences/${id}`, { method: 'DELETE' });
        showToast('Experience removed.', 'success');
        loadAdminDashboard();
    } catch (err) {
        showToast(err.message, 'error');
    }
}

function openCompanyModal(companyId = null) {
    const modal = document.getElementById('companyFormModal');
    const title = document.getElementById('companyModalTitle');
    document.getElementById('adminCompanyForm').reset();
    document.getElementById('editCompanyId').value = companyId || '';

    if (companyId) {
        title.textContent = 'Edit Company Information';
        const c = state.companies.find(item => item.id === companyId);
        if (c) {
            document.getElementById('compName').value = c.name || '';
            document.getElementById('compIndustry').value = c.industry || '';
            document.getElementById('compHq').value = c.headquarters || '';
            document.getElementById('compWebsite').value = c.website || '';
            document.getElementById('compColor').value = c.logoColor || '#1e3a8a';
            document.getElementById('compDesc').value = c.description || '';
        }
    } else {
        title.textContent = 'Add New Company';
        document.getElementById('compColor').value = '#1e3a8a';
    }
    modal.classList.remove('hidden');
}

async function adminDeleteCompany(id) {
    if (!confirm('Deleting a company also removes its linked interview experiences. Continue?')) return;
    try {
        await apiFetch(`/admin/companies/${id}`, { method: 'DELETE' });
        showToast('Company deleted.', 'success');
        loadAdminDashboard();
    } catch (err) {
        showToast(err.message, 'error');
    }
}

async function adminDeleteFeedback(id) {
    if (!confirm('Delete this feedback entry?')) return;
    try {
        await apiFetch(`/admin/feedback/${id}`, { method: 'DELETE' });
        showToast('Feedback deleted.', 'success');
        loadAdminDashboard();
    } catch (err) {
        showToast(err.message, 'error');
    }
}

// ==================== EVENT BINDINGS FOR FORMS & BUTTONS ====================
function bindFormsAndButtons() {
    // Filter buttons on Experiences page
    document.getElementById('applyFiltersBtn').addEventListener('click', fetchFilteredExperiences);
    document.getElementById('resetFiltersBtn').addEventListener('click', () => {
        state.selectedCompanyId = null;
        document.getElementById('filterCompanyInput').value = '';
        document.getElementById('filterRoleInput').value = '';
        document.getElementById('filterDifficultySelect').value = '';
        document.getElementById('filterResultSelect').value = '';
        renderCompanyFilterPills(state.companies);
        fetchFilteredExperiences();
    });
    document.getElementById('filterCompanyInput').addEventListener('keydown', (e) => {
        if (e.key === 'Enter') fetchFilteredExperiences();
    });

    // Share experience company dropdown toggle
    document.getElementById('expCompanySelect').addEventListener('change', (e) => {
        const isOther = e.target.value === '__OTHER__';
        document.getElementById('expNewCompanyGroup').classList.toggle('hidden', !isOther);
    });

    // Submit Interview Experience Form
    document.getElementById('shareExperienceForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const selectVal = document.getElementById('expCompanySelect').value;
        const newCompanyName = document.getElementById('expNewCompanyInput').value.trim();

        const payload = {
            companyId: (selectVal && selectVal !== '__OTHER__') ? Number(selectVal) : null,
            companyName: (selectVal === '__OTHER__') ? newCompanyName : null,
            jobRole: document.getElementById('expJobRole').value.trim(),
            interviewDate: document.getElementById('expInterviewDate').value,
            numRounds: Number(document.getElementById('expNumRounds').value),
            difficulty: document.getElementById('expDifficulty').value,
            finalResult: document.getElementById('expFinalResult').value,
            technicalQuestions: document.getElementById('expTechnicalQuestions').value.trim(),
            codingQuestions: document.getElementById('expCodingQuestions').value.trim(),
            hrQuestions: document.getElementById('expHrQuestions').value.trim(),
            experienceDescription: document.getElementById('expDescription').value.trim(),
            preparationTips: document.getElementById('expTips').value.trim()
        };

        if (!payload.companyId && !payload.companyName) {
            showToast('Please select a company or enter a new company name.', 'error');
            return;
        }
        if (!payload.jobRole || !payload.interviewDate || payload.experienceDescription.length < 20) {
            showToast('Please fill all required fields (description must be at least 20 characters).', 'error');
            return;
        }

        try {
            const created = await apiFetch('/experiences', {
                method: 'POST',
                body: JSON.stringify(payload)
            });
            e.target.reset();
            setDefaultInterviewDate();
            document.getElementById('expNewCompanyGroup').classList.add('hidden');
            showToast('Interview experience published! Thank you for helping peers.', 'success');
            navigateTo('experiences');
            openExperienceDetail(created.id);
        } catch (err) {
            showToast(err.message, 'error');
        }
    });

    // Question Bank Category Tabs
    document.querySelectorAll('#questionCategoryTabs .cat-tab').forEach(tab => {
        tab.addEventListener('click', () => {
            document.querySelectorAll('#questionCategoryTabs .cat-tab').forEach(t => t.classList.remove('active'));
            tab.classList.add('active');
            state.activeQuestionCategory = tab.dataset.category;
            fetchQuestions();
        });
    });

    document.getElementById('searchQuestionsBtn').addEventListener('click', fetchQuestions);
    document.getElementById('questionDifficultyFilter').addEventListener('change', fetchQuestions);

    // Open Add Question Modal
    document.getElementById('openAddQuestionBtn').addEventListener('click', () => {
        if (!state.user) {
            showToast('Please sign in to contribute a question.', 'info');
            navigateTo('login');
            return;
        }
        document.getElementById('qCategory').value = state.activeQuestionCategory;
        document.getElementById('addQuestionModal').classList.remove('hidden');
    });

    document.getElementById('addQuestionForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const payload = {
            category: document.getElementById('qCategory').value,
            difficulty: document.getElementById('qDifficulty').value,
            companyTag: document.getElementById('qCompanyTag').value.trim(),
            questionText: document.getElementById('qText').value.trim(),
            answerHint: document.getElementById('qAnswerHint').value.trim()
        };
        try {
            await apiFetch('/questions', {
                method: 'POST',
                body: JSON.stringify(payload)
            });
            e.target.reset();
            closeAllModals();
            state.activeQuestionCategory = payload.category;
            document.querySelectorAll('#questionCategoryTabs .cat-tab').forEach(t => {
                t.classList.toggle('active', t.dataset.category === payload.category);
            });
            showToast('Question added to the Question Bank!', 'success');
            loadQuestionBank();
        } catch (err) {
            showToast(err.message, 'error');
        }
    });

    // Profile Update Form
    document.getElementById('profileUpdateForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const payload = {
            fullName: document.getElementById('profFullName').value.trim(),
            college: document.getElementById('profCollege').value.trim(),
            branch: document.getElementById('profBranch').value.trim(),
            graduationYear: document.getElementById('profGradYear').value ? Number(document.getElementById('profGradYear').value) : null,
            bio: document.getElementById('profBio').value.trim()
        };
        try {
            const updated = await apiFetch('/auth/profile', {
                method: 'PUT',
                body: JSON.stringify(payload)
            });
            state.user = updated;
            localStorage.setItem('pp_user', JSON.stringify(updated));
            updateAuthUI();
            loadProfilePage();
            showToast('Profile updated successfully.', 'success');
        } catch (err) {
            showToast(err.message, 'error');
        }
    });

    // Admin Tabs & Company Form
    document.querySelectorAll('#adminTabs .cat-tab').forEach(tab => {
        tab.addEventListener('click', () => renderAdminTab(tab.dataset.adminTab));
    });

    document.getElementById('adminCompanyForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const editId = document.getElementById('editCompanyId').value;
        const payload = {
            name: document.getElementById('compName').value.trim(),
            industry: document.getElementById('compIndustry').value.trim(),
            headquarters: document.getElementById('compHq').value.trim(),
            website: document.getElementById('compWebsite').value.trim(),
            logoColor: document.getElementById('compColor').value,
            description: document.getElementById('compDesc').value.trim()
        };
        try {
            if (editId) {
                await apiFetch(`/admin/companies/${editId}`, { method: 'PUT', body: JSON.stringify(payload) });
                showToast('Company updated.', 'success');
            } else {
                await apiFetch('/admin/companies', { method: 'POST', body: JSON.stringify(payload) });
                showToast('Company added.', 'success');
            }
            closeAllModals();
            loadAdminDashboard();
        } catch (err) {
            showToast(err.message, 'error');
        }
    });

    // Login Form
    document.getElementById('loginForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const email = document.getElementById('loginEmail').value.trim();
        const password = document.getElementById('loginPassword').value;
        try {
            const res = await apiFetch('/auth/login', {
                method: 'POST',
                body: JSON.stringify({ email, password })
            });
            setSession(res.token, res.user);
            e.target.reset();
            showToast(`Welcome, ${res.user.fullName}!`, 'success');
            navigateTo(res.user.role === 'ADMIN' ? 'admin' : 'dashboard');
        } catch (err) {
            showToast(err.message, 'error');
        }
    });

    // Register Form
    document.getElementById('registerForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const payload = {
            fullName: document.getElementById('regFullName').value.trim(),
            email: document.getElementById('regEmail').value.trim(),
            password: document.getElementById('regPassword').value,
            college: document.getElementById('regCollege').value.trim(),
            branch: document.getElementById('regBranch').value.trim(),
            graduationYear: Number(document.getElementById('regGradYear').value)
        };
        try {
            const res = await apiFetch('/auth/register', {
                method: 'POST',
                body: JSON.stringify(payload)
            });
            setSession(res.token, res.user);
            e.target.reset();
            showToast('Registration successful! Welcome to PlacementPrep.', 'success');
            navigateTo('dashboard');
        } catch (err) {
            showToast(err.message, 'error');
        }
    });

    // Modal close buttons & backdrop clicks
    document.getElementById('closeExperienceModal').addEventListener('click', closeAllModals);
    document.getElementById('closeAddQuestionModal').addEventListener('click', closeAllModals);
    document.getElementById('cancelAddQuestionBtn').addEventListener('click', closeAllModals);
    document.getElementById('closeCompanyFormModal').addEventListener('click', closeAllModals);
    document.getElementById('cancelCompanyModalBtn').addEventListener('click', closeAllModals);

    document.querySelectorAll('.modal-overlay').forEach(overlay => {
        overlay.addEventListener('click', (e) => {
            if (e.target === overlay) closeAllModals();
        });
    });
}

function closeAllModals() {
    document.querySelectorAll('.modal-overlay').forEach(m => m.classList.add('hidden'));
}

function fillDemoLogin(email, password) {
    document.getElementById('loginEmail').value = email;
    document.getElementById('loginPassword').value = password;
}

// ==================== UTILITIES ====================
function showToast(message, type = 'info') {
    const container = document.getElementById('toastContainer');
    const toast = document.createElement('div');
    toast.className = `toast ${type}`;
    toast.textContent = message;
    container.appendChild(toast);
    setTimeout(() => {
        toast.remove();
    }, 3600);
}

function getInitials(name = '') {
    const parts = name.trim().split(/\s+/);
    if (parts.length >= 2) {
        return (parts[0][0] + parts[parts.length - 1][0]).toUpperCase();
    }
    return name.slice(0, 2).toUpperCase() || 'U';
}

function escapeHtml(str) {
    if (str === null || str === undefined) return '';
    return String(str)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}
