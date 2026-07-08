/* ═══════════════════════════════════════════════════════
   HIREHUB — APP.JS  (v4 — Formal Theme + Interview Update)
   • Employer login  → can view applicant (user) profiles
   • User login      → can view employer/company profiles from job cards
   • All features connected to Spring Boot backend (localhost:8080)
   • Falls back to localStorage when backend is offline
   ═══════════════════════════════════════════════════════ */

const API = 'http://localhost:8080/api';

const QUALIFICATIONS = [
  '10th','12th','Diploma','B.Sc','B.Com','B.A',
  'B.Tech','BCA','MCA','M.Sc','M.Tech','MBA','PhD'
];

// ── Session ──────────────────────────────────────────
let session   = { role:null, id:null, name:null, extra:{} };
let allJobs   = [];
let currentApplyJobId    = null;
let currentApplyJobTitle = '';
let pendingInterviewAppId = null;
let currentViewJobId     = null;
let backendOnline        = false;
// Track where we came from for "Back" buttons in view-profile
let viewProfileReturnPage = 'employer-dashboard';
// Resume upload state
let pendingResumeDataUrl  = null;
let pendingResumeFileName = null;
// Cache applicants list for Excel export
let currentApplicantsData = [];

// ── localStorage helpers ──────────────────────────────
const ls = {
  get:    k => { try { return JSON.parse(localStorage.getItem(k)) || []; } catch { return []; } },
  set:    (k,v) => localStorage.setItem(k, JSON.stringify(v)),
  getObj: k => { try { return JSON.parse(localStorage.getItem(k)) || {}; } catch { return {}; } }
};
const getUsers     = () => ls.get('hh_users');
const getEmployers = () => ls.get('hh_employers');
const getJobs      = () => ls.get('hh_jobs');
const getApps      = () => ls.get('hh_apps');
const nextId       = arr => arr.length ? Math.max(...arr.map(x=>x.id))+1 : 1;

/* ════════════════════════════════════════════════════
   CHECK BACKEND
════════════════════════════════════════════════════ */
async function checkBackend() {
  try {
    const res = await fetch(`${API}/users/jobs`, { signal: AbortSignal.timeout(2000) });
    backendOnline = res.ok;
  } catch {
    backendOnline = false;
  }
  if (!backendOnline) {
    console.warn('Backend offline — using localStorage mode');
    seedLocalStorage();
  }
}

function seedLocalStorage() {
  if (getJobs().length) return;
  ls.set('hh_jobs', [
    { id:1, employerId:1, company:'TCS',     title:'Java Developer',   location:'Chennai',   requiredQualification:'B.Tech', requiredExperience:2, salary:800000  },
    { id:2, employerId:1, company:'TCS',     title:'QA Engineer',      location:'Bangalore', requiredQualification:'B.Sc',   requiredExperience:1, salary:600000  },
    { id:3, employerId:2, company:'Infosys', title:'Business Analyst', location:'Hyderabad', requiredQualification:'MBA',    requiredExperience:3, salary:900000  },
    { id:4, employerId:2, company:'Infosys', title:'Data Scientist',   location:'Pune',      requiredQualification:'M.Tech', requiredExperience:2, salary:1200000 },
  ]);
  ls.set('hh_employers', [
    { id:1, name:'Ravi Kumar',  email:'ravi@tcs.com',      password:'pass123', phone:'9876543210', designation:'HR Manager', company:'TCS',     website:'https://tcs.com'     },
    { id:2, name:'Priya Singh', email:'priya@infosys.com', password:'pass456', phone:'9123456789', designation:'Recruiter',  company:'Infosys', website:'https://infosys.com' },
  ]);
  ls.set('hh_users', [
    { id:1, name:'Arjun Raj',   email:'arjun@gmail.com', password:'user123' },
    { id:2, name:'Sneha Patel', email:'sneha@gmail.com', password:'user456' },
  ]);
  ls.set('hh_apps', []);
}

/* ════════════════════════════════════════════════════
   UTILITIES
════════════════════════════════════════════════════ */
function showToast(msg, type='info') {
  const t = document.getElementById('toast');
  t.textContent = msg;
  t.className = `toast ${type} show`;
  setTimeout(() => t.className = 'toast', 3500);
}

function showPage(name) {
  document.querySelectorAll('.page').forEach(p => p.classList.remove('active'));
  const el = document.getElementById('page-'+name);
  if (!el) { console.error('Page not found: page-'+name); return; }
  el.classList.add('active');
  window.scrollTo(0, 0);

  // Clear login fields after browser autofill settles
  if (name === 'login') {
    setTimeout(() => {
      ['ulEmail','ulPass','elEmail','elPass'].forEach(id => {
        const f = document.getElementById(id);
        if (f) f.value = '';
      });
    }, 50);
  }

  const loaders = {
    'jobs':               loadPublicJobs,
    'user-dashboard':     loadUserDashboard,
    'employer-dashboard': loadEmployerDashboard,
    'user-profile':       loadUserProfile,
    'employer-profile':   loadEmployerProfile,
    'my-applications':    loadMyApplications,
    'post-job':           () => populateSelect('pjQual'),
    'apply':              () => populateSelect('applyQual'),
  };
  if (loaders[name]) loaders[name]();
}

function switchLoginTab(which) {
  document.getElementById('loginFormUser').style.display = which==='user' ? 'block' : 'none';
  document.getElementById('loginFormEmp').style.display  = which==='emp'  ? 'block' : 'none';
  document.getElementById('loginTabUser').classList.toggle('active', which==='user');
  document.getElementById('loginTabEmp').classList.toggle('active',  which==='emp');
}

function switchRegTab(which) {
  document.getElementById('regFormUser').style.display = which==='user' ? 'block' : 'none';
  document.getElementById('regFormEmp').style.display  = which==='emp'  ? 'block' : 'none';
  document.getElementById('regTabUser').classList.toggle('active', which==='user');
  document.getElementById('regTabEmp').classList.toggle('active',  which==='emp');
}

function populateSelect(id) {
  const sel = document.getElementById(id);
  if (!sel) return;
  sel.innerHTML = '<option value="">Select qualification…</option>';
  QUALIFICATIONS.forEach(q => {
    const o = document.createElement('option');
    o.value = q; o.textContent = q;
    sel.appendChild(o);
  });
}

function formatSalary(n) {
  n = Number(n);
  return n >= 100000 ? '₹'+(n/100000).toFixed(1)+' LPA' : '₹'+n.toLocaleString('en-IN');
}

function esc(s) {
  return String(s||'').replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/"/g,'&quot;');
}

function empty(icon, title, text) {
  return `<div class="empty-state"><div class="icon">${icon}</div><h3>${title}</h3><p>${text}</p></div>`;
}

function initials(name) {
  return (name||'?').split(' ').map(w=>w[0]).join('').toUpperCase().slice(0,2);
}

function val(id) { return document.getElementById(id)?.value?.trim() || ''; }

function goToDashboard() {
  showPage(session.role==='employer' ? 'employer-dashboard' : 'user-dashboard');
}

function goToProfile() {
  showPage(session.role==='employer' ? 'employer-profile' : 'user-profile');
}

function setLoggedInUI() {
  ['loginNavBtn','registerNavBtn'].forEach(id => document.getElementById(id).classList.add('hidden'));
  ['logoutBtn','navDashboard','navProfile'].forEach(id => document.getElementById(id).classList.remove('hidden'));
}

function logout() {
  session = { role:null, id:null, name:null, extra:{} };
  ['logoutBtn','navDashboard','navProfile'].forEach(id => document.getElementById(id).classList.add('hidden'));
  ['loginNavBtn','registerNavBtn'].forEach(id => document.getElementById(id).classList.remove('hidden'));
  // Clear login form fields so password is not visible on next visit
  ['ulEmail','ulPass','elEmail','elPass'].forEach(id => {
    const el = document.getElementById(id);
    if (el) el.value = '';
  });
  showPage('home');
  showToast('Logged out successfully.', 'info');
}

/* ════════════════════════════════════════════════════
   HOME STATS
════════════════════════════════════════════════════ */
async function loadHomeStats() {
  let jobCount=0, empCount=0, userCount=0;
  if (backendOnline) {
    try {
      const [j,e,u] = await Promise.all([
        fetch(`${API}/users/jobs`).then(r=>r.json()),
        fetch(`${API}/employers`).then(r=>r.json()),
        fetch(`${API}/users`).then(r=>r.json()),
      ]);
      jobCount=j.length; empCount=e.length; userCount=u.length;
    } catch {}
  } else {
    jobCount=getJobs().length; empCount=getEmployers().length; userCount=getUsers().length;
  }
  animCount('statJobs', jobCount);
  animCount('statEmps', empCount);
  animCount('statUsers', userCount);
}

function animCount(id, target) {
  const el = document.getElementById(id);
  if (!el) return;
  let n=0, step=Math.max(1, Math.ceil(target/30));
  const t = setInterval(() => {
    n = Math.min(n+step, target);
    el.textContent = n;
    if (n >= target) clearInterval(t);
  }, 40);
}

/* ════════════════════════════════════════════════════
   JOB LISTING
════════════════════════════════════════════════════ */
async function loadPublicJobs() {
  const c = document.getElementById('jobsList');
  c.innerHTML = '<p style="color:var(--muted);padding:20px">Loading jobs…</p>';
  if (backendOnline) {
    try { allJobs = await fetch(`${API}/users/jobs`).then(r=>r.json()); }
    catch { allJobs = getJobs(); }
  } else { allJobs = getJobs(); }
  renderPublicCards(allJobs, 'jobsList');
}

function filterJobs() {
  const q = val('jobSearch').toLowerCase();
  renderPublicCards(allJobs.filter(j =>
    j.title.toLowerCase().includes(q) ||
    j.company.toLowerCase().includes(q) ||
    (j.location||'').toLowerCase().includes(q)
  ), 'jobsList');
}

function filterDashboardJobs() {
  const q = val('udJobSearch').toLowerCase();
  renderCards(allJobs.filter(j =>
    j.title.toLowerCase().includes(q) ||
    j.company.toLowerCase().includes(q) ||
    (j.location||'').toLowerCase().includes(q)
  ), 'udJobsList', true);
}

// Public job cards (not logged in) — show company name as clickable only if logged in as user
function renderPublicCards(jobs, containerId) {
  const c = document.getElementById(containerId);
  if (!c) return;
  if (!jobs || !jobs.length) { c.innerHTML = empty('🔍','No jobs found','Try a different search term.'); return; }
  c.innerHTML = jobs.map(j => `
    <div class="job-card">
      <div class="job-company">${esc(j.company)}</div>
      <div class="job-title">${esc(j.title)}</div>
      <div class="job-meta">
        <span class="tag">📍 ${esc(j.location)}</span>
        <span class="tag">🎓 ${esc(j.requiredQualification)}</span>
        <span class="tag">💼 ${j.requiredExperience}+ yrs</span>
      </div>
      <div class="job-salary">${formatSalary(j.salary)} <span>per annum</span></div>
      <div class="job-footer">
        <button class="btn-ghost btn-sm" onclick="showPage('login')">Login to Apply</button>
      </div>
    </div>`).join('');
}

// Logged-in user job cards — with Apply + View Company buttons
function renderCards(jobs, containerId, showApply) {
  const c = document.getElementById(containerId);
  if (!c) return;
  if (!jobs || !jobs.length) { c.innerHTML = empty('🔍','No jobs found','Try a different search term.'); return; }
  c.innerHTML = jobs.map(j => `
    <div class="job-card">
      <div class="job-company">${esc(j.company)}</div>
      <div class="job-title">${esc(j.title)}</div>
      <div class="job-meta">
        <span class="tag">📍 ${esc(j.location)}</span>
        <span class="tag">🎓 ${esc(j.requiredQualification)}</span>
        <span class="tag">💼 ${j.requiredExperience}+ yrs</span>
      </div>
      <div class="job-salary">${formatSalary(j.salary)} <span>per annum</span></div>
      <div class="job-footer">
        ${showApply
          ? `<button class="btn-ghost btn-sm" onclick="viewEmployerProfile(${j.employerId||0},'user-dashboard')">🏢 Company</button>
             <button class="btn-primary btn-sm" onclick="openApply(${j.id},'${esc(j.title)}')">Apply Now</button>`
          : `<button class="btn-ghost btn-sm" onclick="showPage('login')">Login to Apply</button>`}
      </div>
    </div>`).join('');
}

/* ════════════════════════════════════════════════════
   USER REGISTER & LOGIN
════════════════════════════════════════════════════ */
async function registerUser() {
  const name=val('ruName'), email=val('ruEmail'), password=val('ruPass');
  if (!name||!email||!password) { showToast('Please fill all fields.','error'); return; }

  if (backendOnline) {
    try {
      const res = await fetch(`${API}/users/register`, {
        method:'POST', headers:{'Content-Type':'application/json'},
        body: JSON.stringify({name,email,password})
      });
      const data = await res.json();
      if (!res.ok) throw new Error(data.error||'Registration failed.');
      showToast('Account created! Please login.','success');
      showPage('login'); return;
    } catch(err) { showToast(err.message,'error'); return; }
  }

  const users = getUsers();
  if (users.find(u=>u.email===email)) { showToast('Email already registered.','error'); return; }
  ls.set('hh_users', [...users, {id:nextId(users), name, email, password}]);
  showToast('Account created! Please login.','success');
  showPage('login');
}

async function loginUser() {
  const email=val('ulEmail'), password=val('ulPass');
  if (!email||!password) { showToast('Please fill all fields.','error'); return; }

  if (backendOnline) {
    try {
      const res = await fetch(`${API}/users/login`, {
        method:'POST', headers:{'Content-Type':'application/json'},
        body: JSON.stringify({email, password})
      });
      const data = await res.json();
      if (!res.ok) throw new Error(data.error||'Login failed.');
      session = { role:'user', id:data.userId, name:data.name, extra:{email} };
      afterUserLogin(); return;
    } catch(err) { showToast(err.message,'error'); return; }
  }

  const user = getUsers().find(u=>u.email===email && u.password===password);
  if (!user) { showToast('Invalid email or password.','error'); return; }
  session = { role:'user', id:user.id, name:user.name, extra:user };
  afterUserLogin();
}

function afterUserLogin() {
  setLoggedInUI();
  document.getElementById('udName').textContent = session.name;
  showToast(`Welcome back, ${session.name}!`,'success');
  showPage('user-dashboard');
}

/* ════════════════════════════════════════════════════
   EMPLOYER REGISTER & LOGIN
════════════════════════════════════════════════════ */
async function registerEmployer() {
  const name=val('reName'), email=val('reEmail'), password=val('rePass'),
        phone=val('rePhone'), designation=val('reDesig'),
        company=val('reCompany'), website=val('reWebsite');
  if (!name||!email||!password||!phone||!designation||!company||!website) {
    showToast('Please fill all fields.','error'); return;
  }

  if (backendOnline) {
    try {
      const res = await fetch(`${API}/employers/register`, {
        method:'POST', headers:{'Content-Type':'application/json'},
        body: JSON.stringify({name,email,password,phone,designation,company,website})
      });
      const data = await res.json();
      if (!res.ok) throw new Error(data.error||'Registration failed.');
      showToast('Employer account created! Please login.','success');
      showPage('login'); return;
    } catch(err) { showToast(err.message,'error'); return; }
  }

  const employers = getEmployers();
  if (employers.find(e=>e.email===email)) { showToast('Email already registered.','error'); return; }
  ls.set('hh_employers', [...employers, {id:nextId(employers),name,email,password,phone,designation,company,website}]);
  showToast('Employer account created! Please login.','success');
  showPage('login');
}

async function loginEmployer() {
  const email=val('elEmail'), password=val('elPass');
  if (!email||!password) { showToast('Please fill all fields.','error'); return; }

  if (backendOnline) {
    try {
      const res = await fetch(`${API}/employers/login`, {
        method:'POST', headers:{'Content-Type':'application/json'},
        body: JSON.stringify({email, password})
      });
      const data = await res.json();
      if (!res.ok) throw new Error(data.error||'Login failed.');
      const allEmps = await fetch(`${API}/employers`).then(r=>r.json()).catch(()=>[]);
      const emp = allEmps.find(e=>e.id===data.employerId) || {};
      session = { role:'employer', id:data.employerId, name:data.name, extra:{...data,...emp} };
      afterEmployerLogin(); return;
    } catch(err) { showToast(err.message,'error'); return; }
  }

  const emp = getEmployers().find(e=>e.email===email && e.password===password);
  if (!emp) { showToast('Invalid email or password.','error'); return; }
  session = { role:'employer', id:emp.id, name:emp.name, extra:emp };
  afterEmployerLogin();
}

function afterEmployerLogin() {
  setLoggedInUI();
  document.getElementById('edCompany').textContent = session.extra.company || '';
  showToast(`Welcome, ${session.name}!`,'success');
  showPage('employer-dashboard');
}

/* ════════════════════════════════════════════════════
   USER PROFILE (own)
════════════════════════════════════════════════════ */
async function loadUserProfile() {
  document.getElementById('upAvatar').textContent = initials(session.name);
  document.getElementById('upName').textContent   = session.name||'';
  document.getElementById('upEmail').textContent  = session.extra?.email||'';
  const c = document.getElementById('upApplications');
  c.innerHTML = '<p style="color:var(--muted)">Loading…</p>';
  const apps = await fetchUserApps();
  c.innerHTML = apps.length
    ? apps.map(renderAppCard).join('')
    : empty('📋','No applications yet','Apply for jobs from the dashboard.');
}

/* ════════════════════════════════════════════════════
   EMPLOYER PROFILE (own)
════════════════════════════════════════════════════ */
async function loadEmployerProfile() {
  const d = session.extra||{};
  document.getElementById('epAvatar').textContent  = initials(session.name);
  document.getElementById('epName').textContent    = session.name||'';
  document.getElementById('epDesig').textContent   = d.designation||'';
  document.getElementById('epCompany').textContent = d.company||'';
  document.getElementById('epEmail').textContent   = d.email||'';
  document.getElementById('epPhone').textContent   = d.phone||'';
  document.getElementById('epWebsite').textContent = d.website||'';

  // Also load the employer's posted jobs in profile
  const c = document.getElementById('epJobsList');
  if (!c) return;
  c.innerHTML = '<p style="color:var(--muted);padding:12px 0">Loading…</p>';
  let jobs = [];
  if (backendOnline) {
    try { jobs = await fetch(`${API}/employers/${session.id}/jobs`).then(r=>r.json()); }
    catch { jobs = getJobs().filter(j=>j.employerId===session.id); }
  } else { jobs = getJobs().filter(j=>j.employerId===session.id); }
  if (!jobs.length) { c.innerHTML = empty('📋','No jobs posted yet','Click "+ Post Job" to add one.'); return; }
  c.innerHTML = jobs.map(j => `
    <div class="job-card">
      <div class="job-company">${esc(j.company)}</div>
      <div class="job-title">${esc(j.title)}</div>
      <div class="job-meta">
        <span class="tag">📍 ${esc(j.location)}</span>
        <span class="tag">🎓 ${esc(j.requiredQualification)}</span>
        <span class="tag">💼 ${j.requiredExperience}+ yrs</span>
      </div>
      <div class="job-salary">${formatSalary(j.salary)} <span>per annum</span></div>
      <div class="job-footer">
        <button class="btn-ghost btn-sm" onclick="viewApplicants(${j.id},'${esc(j.title)}')">👥 Applicants</button>
        <button class="btn-danger btn-sm" onclick="deleteJob(${j.id})">Delete</button>
      </div>
    </div>`).join('');
}

/* ════════════════════════════════════════════════════
   VIEW PROFILE — EMPLOYER views APPLICANT (user) profile
   Called from applicants page: viewUserProfile(userId, appData)
════════════════════════════════════════════════════ */
async function viewUserProfile(userId, appData, returnPage) {
  viewProfileReturnPage = returnPage || 'applicants';

  let user = null;
  if (backendOnline) {
    try { user = await fetch(`${API}/users/${userId}`).then(r=>r.json()); } catch {}
  }
  if (!user) {
    user = getUsers().find(u=>u.id===userId) || { id:userId, name: appData.userName||'Unknown', email: appData.userEmail||'' };
  }

  // Get all applications for this user
  let userApps = [];
  if (backendOnline) {
    try { userApps = await fetch(`${API}/applications/user/${userId}`).then(r=>r.json()); } catch {}
  }
  if (!userApps.length) {
    const apps  = getApps().filter(a=>a.userId===userId);
    const jobs  = getJobs();
    userApps = apps.map(a => {
      const j = jobs.find(x=>x.id===a.jobId)||{};
      return {...a, jobTitle:j.title, company:j.company, location:j.location, salary:j.salary};
    });
  }

  const sc = {PENDING:'status-pending',ACCEPTED:'status-accepted',REJECTED:'status-rejected'};
  const si = {PENDING:'⏳',ACCEPTED:'✅',REJECTED:'❌'};

  const appsHtml = userApps.length ? userApps.map(a => `
    <div class="app-card">
      <div class="app-card-header">
        <div>
          <div class="app-company">${esc(a.company||'')}</div>
          <div class="app-job-title">${esc(a.jobTitle||a.title||'')}</div>
        </div>
        <span class="status-badge ${sc[a.status]||'status-pending'}">${si[a.status]||'⏳'} ${a.status}</span>
      </div>
      <div class="job-meta">
        <span class="tag">🎓 ${esc(a.qualification)}</span>
        <span class="tag">💼 ${a.experience} yr(s)</span>
      </div>
    </div>`).join('')
    : empty('📋','No application history','This applicant has not applied to other jobs.');

  document.getElementById('viewProfileContent').innerHTML = `
    <button class="btn-ghost back-btn" onclick="showPage('${viewProfileReturnPage}')">← Back</button>
    <div class="profile-hero">
      <div class="profile-avatar user-av">${initials(user.name)}</div>
      <div class="profile-info">
        <h2>${esc(user.name)}</h2>
        <p class="muted">${esc(user.email)}</p>
        <span class="role-badge user-badge">Job Seeker</span>
      </div>
    </div>
    <div class="profile-cards">
      <div class="info-card"><div class="info-label">Current Application</div><div class="info-value">${esc(appData?.qualification||'—')} · ${appData?.experience??'—'} yr(s)</div></div>
      <div class="info-card"><div class="info-label">Application Status</div><div class="info-value">
        <span class="status-badge ${sc[appData?.status]||'status-pending'}">${si[appData?.status]||'⏳'} ${appData?.status||'—'}</span>
      </div></div>
      ${appData?.interviewDate ? `
      <div class="info-card"><div class="info-label">Interview Date</div><div class="info-value">${esc(appData.interviewDate)} at ${esc(appData.interviewTime||'—')}</div></div>
      <div class="info-card"><div class="info-label">Interview Mode</div><div class="info-value">${esc(appData.interviewMode||'—')}</div></div>` : ''}
    </div>
    <h3 class="section-title">Application History</h3>
    ${appsHtml}
  `;

  showPage('view-profile');
}

/* ════════════════════════════════════════════════════
   VIEW PROFILE — USER views EMPLOYER/COMPANY profile
   Called from job cards: viewEmployerProfile(employerId, returnPage)
════════════════════════════════════════════════════ */
async function viewEmployerProfile(employerId, returnPage) {
  viewProfileReturnPage = returnPage || 'user-dashboard';

  let emp = null;
  if (backendOnline) {
    try {
      const allEmps = await fetch(`${API}/employers`).then(r=>r.json());
      emp = allEmps.find(e=>e.id===employerId);
    } catch {}
  }
  if (!emp) {
    emp = getEmployers().find(e=>e.id===employerId) || { id:employerId, name:'Unknown', company:'Unknown Company', email:'', phone:'', website:'', designation:'' };
  }

  // Jobs by this employer
  let empJobs = [];
  if (backendOnline) {
    try { empJobs = await fetch(`${API}/employers/${employerId}/jobs`).then(r=>r.json()); } catch {}
  }
  if (!empJobs.length) empJobs = getJobs().filter(j=>j.employerId===employerId);

  const jobsHtml = empJobs.length ? empJobs.map(j => `
    <div class="job-card">
      <div class="job-company">${esc(j.company)}</div>
      <div class="job-title">${esc(j.title)}</div>
      <div class="job-meta">
        <span class="tag">📍 ${esc(j.location)}</span>
        <span class="tag">🎓 ${esc(j.requiredQualification)}</span>
        <span class="tag">💼 ${j.requiredExperience}+ yrs</span>
      </div>
      <div class="job-salary">${formatSalary(j.salary)} <span>per annum</span></div>
      <div class="job-footer">
        ${session.role==='user'
          ? `<button class="btn-primary btn-sm" onclick="openApply(${j.id},'${esc(j.title)}')">Apply Now</button>`
          : ''}
      </div>
    </div>`).join('')
    : empty('📋','No open positions','This company has no active job postings.');

  document.getElementById('viewProfileContent').innerHTML = `
    <button class="btn-ghost back-btn" onclick="showPage('${viewProfileReturnPage}')">← Back</button>
    <div class="profile-hero">
      <div class="profile-avatar emp-av">${initials(emp.name)}</div>
      <div class="profile-info">
        <h2>${esc(emp.name)}</h2>
        <p class="muted">${esc(emp.designation||'')}</p>
        <span class="role-badge employer-badge">Employer · ${esc(emp.company)}</span>
      </div>
    </div>
    <div class="profile-cards">
      <div class="info-card"><div class="info-label">Company</div><div class="info-value">${esc(emp.company)}</div></div>
      <div class="info-card"><div class="info-label">Email</div><div class="info-value">${esc(emp.email)}</div></div>
      <div class="info-card"><div class="info-label">Phone</div><div class="info-value">${esc(emp.phone||'—')}</div></div>
      <div class="info-card"><div class="info-label">Website</div><div class="info-value">
        ${emp.website ? `<a href="${esc(emp.website)}" target="_blank" rel="noopener">${esc(emp.website)}</a>` : '—'}
      </div></div>
    </div>
    <h3 class="section-title">Open Positions at ${esc(emp.company)}</h3>
    <div class="jobs-grid">${jobsHtml}</div>
  `;

  showPage('view-profile');
}

/* ════════════════════════════════════════════════════
   USER DASHBOARD
════════════════════════════════════════════════════ */
async function loadUserDashboard() {
  const c = document.getElementById('udJobsList');
  c.innerHTML = '<p style="color:var(--muted);padding:20px">Loading jobs…</p>';
  if (backendOnline) {
    try { allJobs = await fetch(`${API}/users/jobs`).then(r=>r.json()); }
    catch { allJobs = getJobs(); }
  } else { allJobs = getJobs(); }
  renderCards(allJobs, 'udJobsList', true);
}

function openApply(jobId, jobTitle) {
  currentApplyJobId    = jobId;
  currentApplyJobTitle = jobTitle;
  document.getElementById('applyJobTitle').textContent = jobTitle;
  populateSelect('applyQual');
  showPage('apply');
}

async function submitApplication() {
  const qual = val('applyQual');
  const exp  = parseInt(val('applyExp'));
  if (!qual)      { showToast('Please select your qualification.','error'); return; }
  if (isNaN(exp)) { showToast('Please enter your experience.','error'); return; }

  if (backendOnline) {
    try {
      const res = await fetch(`${API}/applications/apply`, {
        method:'POST', headers:{'Content-Type':'application/json'},
        body: JSON.stringify({userId:session.id, jobId:currentApplyJobId, qualification:qual, experience:exp})
      });
      const data = await res.json();
      if (data.success) {
        // Save resume locally even in backend mode (resume stored client-side)
        if (pendingResumeDataUrl && data.applicationId) {
          const resumes = ls.getObj('hh_resumes');
          resumes[data.applicationId] = { dataUrl: pendingResumeDataUrl, fileName: pendingResumeFileName };
          ls.set('hh_resumes', resumes);
        }
        clearResume();
        showToast(data.message,'success'); showPage('user-dashboard');
      }
      else showToast(data.message,'error');
      return;
    } catch {}
  }

  // localStorage
  const job = getJobs().find(j=>j.id===currentApplyJobId);
  if (!job) { showToast('Job not found.','error'); return; }
  const qIdx = QUALIFICATIONS.indexOf(qual);
  const rIdx = QUALIFICATIONS.indexOf(job.requiredQualification);
  if (qIdx < rIdx)           { showToast(`Not eligible. Required: ${job.requiredQualification}`,'error'); return; }
  if (exp < job.requiredExperience) { showToast(`Not eligible. Required experience: ${job.requiredExperience}+ yrs`,'error'); return; }
  const apps = getApps();
  if (apps.find(a=>a.userId===session.id && a.jobId===currentApplyJobId)) { showToast('Already applied.','error'); return; }
  const newApp = {
    id:nextId(apps), userId:session.id, jobId:currentApplyJobId,
    qualification:qual, experience:exp, status:'PENDING',
    interviewDate:null, interviewTime:null, interviewMode:null, interviewVenue:null, interviewNotes:null
  };
  ls.set('hh_apps', [...apps, newApp]);

  // Save resume keyed by application id
  if (pendingResumeDataUrl) {
    const resumes = ls.getObj('hh_resumes');
    resumes[newApp.id] = { dataUrl: pendingResumeDataUrl, fileName: pendingResumeFileName };
    ls.set('hh_resumes', resumes);
  }
  clearResume();
  showToast('Application submitted successfully!','success');
  showPage('user-dashboard');
}

/* ════════════════════════════════════════════════════
   MY APPLICATIONS
════════════════════════════════════════════════════ */
async function loadMyApplications() {
  const c = document.getElementById('myAppsList');
  c.innerHTML = '<p style="color:var(--muted);padding:20px">Loading…</p>';
  const apps = await fetchUserApps();
  c.innerHTML = apps.length
    ? apps.map(renderAppCard).join('')
    : empty('📋','No applications yet','Apply for jobs from the dashboard.');
}

async function fetchUserApps() {
  if (backendOnline) {
    try { return await fetch(`${API}/applications/user/${session.id}`).then(r=>r.json()); }
    catch {}
  }
  const apps = getApps().filter(a=>a.userId===session.id);
  const jobs = getJobs();
  return apps.map(a => {
    const j = jobs.find(j=>j.id===a.jobId)||{};
    return {...a, jobTitle:j.title, company:j.company, location:j.location, salary:j.salary};
  });
}

function renderAppCard(a) {
  const status = String(a.status||'').toUpperCase();
  const sc = {PENDING:'status-pending',ACCEPTED:'status-accepted',REJECTED:'status-rejected'}[status]||'status-pending';
  const si = {PENDING:'⏳',ACCEPTED:'✅',REJECTED:'❌'}[status]||'⏳';
  const ivHtml = status==='ACCEPTED' ? `
    <div class="interview-details">
      <h4>🗓 Interview Scheduled</h4>
      <div class="interview-grid">
        <div class="iv-item"><div class="iv-label">Date</div><div class="iv-val">${esc(a.interviewDate||'—')}</div></div>
        <div class="iv-item"><div class="iv-label">Time</div><div class="iv-val">${esc(a.interviewTime||'—')}</div></div>
        <div class="iv-item"><div class="iv-label">Mode</div><div class="iv-val">${esc(a.interviewMode||'—')}</div></div>
        <div class="iv-item"><div class="iv-label">Venue / Link</div><div class="iv-val">${esc(a.interviewVenue||'—')}</div></div>
        ${a.interviewNotes ? `<div class="iv-item" style="grid-column:1/-1"><div class="iv-label">Notes</div><div class="iv-val">${esc(a.interviewNotes)}</div></div>` : ''}
      </div>
    </div>` : '';
  return `
    <div class="app-card">
      <div class="app-card-header">
        <div>
          <div class="app-company">${esc(a.company||'')}</div>
          <div class="app-job-title">${esc(a.jobTitle||a.title||'')}</div>
        </div>
        <span class="status-badge ${sc}">${si} ${a.status}</span>
      </div>
      <div class="job-meta">
        <span class="tag">📍 ${esc(a.location||'')}</span>
        <span class="tag">🎓 ${esc(a.qualification)}</span>
        <span class="tag">💼 ${a.experience} yr(s)</span>
        ${a.salary ? `<span class="tag">💰 ${formatSalary(a.salary)}</span>` : ''}
      </div>
      ${ivHtml}
    </div>`;
}

/* ════════════════════════════════════════════════════
   EMPLOYER DASHBOARD
════════════════════════════════════════════════════ */
async function loadEmployerDashboard() {
  const c = document.getElementById('edJobsList');
  c.innerHTML = '<p style="color:var(--muted);padding:20px">Loading your jobs…</p>';
  let jobs = [];
  if (backendOnline) {
    try { jobs = await fetch(`${API}/employers/${session.id}/jobs`).then(r=>r.json()); }
    catch { jobs = getJobs().filter(j=>j.employerId===session.id); }
  } else { jobs = getJobs().filter(j=>j.employerId===session.id); }
  if (!jobs.length) { c.innerHTML = empty('📋','No jobs posted yet','Click "+ Post Job" to get started.'); return; }
  c.innerHTML = jobs.map(j => `
    <div class="job-card">
      <div class="job-company">${esc(j.company)}</div>
      <div class="job-title">${esc(j.title)}</div>
      <div class="job-meta">
        <span class="tag">📍 ${esc(j.location)}</span>
        <span class="tag">🎓 ${esc(j.requiredQualification)}</span>
        <span class="tag">💼 ${j.requiredExperience}+ yrs</span>
      </div>
      <div class="job-salary">${formatSalary(j.salary)} <span>per annum</span></div>
      <div class="job-footer">
        <button class="btn-ghost btn-sm"  onclick="viewApplicants(${j.id},'${esc(j.title)}')">👥 Applicants</button>
        <button class="btn-danger btn-sm" onclick="deleteJob(${j.id})">Delete</button>
      </div>
    </div>`).join('');
}

async function postJob() {
  const title=val('pjTitle'), location=val('pjLocation'),
        salary=parseFloat(val('pjSalary')), exp=parseInt(val('pjExp')),
        qual=val('pjQual');
  if (!title||!location||isNaN(salary)||isNaN(exp)||!qual) { showToast('Please fill all fields.','error'); return; }

  if (backendOnline) {
    try {
      const res = await fetch(`${API}/employers/${session.id}/jobs`, {
        method:'POST', headers:{'Content-Type':'application/json'},
        body: JSON.stringify({title,salary,location,requiredQualification:qual,requiredExperience:exp})
      });
      const data = await res.json();
      if (!res.ok) throw new Error(data.error||'Failed.');
      showToast('Job posted!','success'); showPage('employer-dashboard'); return;
    } catch(err) { showToast(err.message,'error'); return; }
  }

  const jobs = getJobs();
  ls.set('hh_jobs', [...jobs, {
    id:nextId(jobs), employerId:session.id,
    company: session.extra?.company||'Company',
    title, salary, location, requiredQualification:qual, requiredExperience:exp
  }]);
  // Clear form
  ['pjTitle','pjLocation','pjSalary','pjExp'].forEach(id => { const el=document.getElementById(id); if(el) el.value=''; });
  showToast('Job posted!','success');
  showPage('employer-dashboard');
}

async function deleteJob(jobId) {
  if (!confirm('Delete this job and all its applications?')) return;
  if (backendOnline) {
    try {
      await fetch(`${API}/employers/${session.id}/jobs/${jobId}`, {method:'DELETE'});
      showToast('Job deleted.','info'); loadEmployerDashboard(); return;
    } catch {}
  }
  ls.set('hh_jobs', getJobs().filter(j=>j.id!==jobId));
  ls.set('hh_apps', getApps().filter(a=>a.jobId!==jobId));
  showToast('Job deleted.','info'); loadEmployerDashboard();
}

/* ════════════════════════════════════════════════════
   VIEW APPLICANTS
════════════════════════════════════════════════════ */
async function viewApplicants(jobId, jobTitle) {
  currentViewJobId = jobId;
  document.getElementById('applicantsJobTitle').textContent = jobTitle;
  showPage('applicants');
  const c = document.getElementById('applicantsList');
  c.innerHTML = '<p style="color:var(--muted);padding:20px">Loading…</p>';

  let apps = [];
  if (backendOnline) {
    try { apps = await fetch(`${API}/applications/job/${jobId}?employerId=${session.id}`).then(r=>r.json()); }
    catch { apps = buildLocalApplicants(jobId); }
  } else { apps = buildLocalApplicants(jobId); }

  currentApplicantsData = apps; // cache for Excel export

  if (!apps.length) { c.innerHTML = empty('👤','No applicants yet','Share the job to attract candidates.'); return; }

  const resumes = ls.getObj('hh_resumes');

  c.innerHTML = apps.map((a,i) => {
    const status = String(a.status||'').toUpperCase();
    const sc = {PENDING:'status-pending',ACCEPTED:'status-accepted',REJECTED:'status-rejected'}[status]||'status-pending';
    const si = {PENDING:'⏳',ACCEPTED:'✅',REJECTED:'❌'}[status]||'⏳';
    const ivSummary = status==='ACCEPTED' ? `
      <div class="iv-summary">
        <strong>Interview Scheduled</strong> · ${esc(a.interviewDate)} at ${esc(a.interviewTime)}
        · ${esc(a.interviewMode)} · ${esc(a.interviewVenue)}
        ${a.interviewNotes ? `<br>Notes: ${esc(a.interviewNotes)}` : ''}
      </div>` : '';
    const appId = a.applicationId || a.id;
    const hasResume = !!(resumes[appId]);
    const resumeBtn = `<button class="btn-resume btn-sm ${hasResume ? '' : 'btn-resume-none'}"
      onclick="openResumeModal(${appId},'${esc(a.userName||a.name||'Applicant')}')"
      title="${hasResume ? 'View Resume' : 'No resume uploaded'}">
      📄 ${hasResume ? 'Resume' : 'No Resume'}
    </button>`;
    const editBtn = status==='ACCEPTED'
      ? `<button class="btn-edit-iv btn-sm" onclick="openUpdateModal(${appId},'${esc(a.userName||a.name||'Applicant')}')">✏ Edit Interview</button>`
      : '';
    const actions = status==='PENDING'
      ? `<button class="btn-success btn-sm" onclick="openInterviewModal(${appId},'${esc(a.userName||a.name)}')">✅ Accept &amp; Schedule</button>
         <button class="btn-danger btn-sm"  onclick="rejectApp(${appId})">❌ Reject</button>`
      : `<span class="status-badge ${sc}">${si} ${a.status}</span> ${editBtn}`;
    return `
      <div class="applicant-card">
        <div class="applicant-top">
          <div class="applicant-info">
            <div class="name">#${String(i+1).padStart(2,'0')} ${esc(a.userName||a.name||'User')}</div>
            <div class="email">${esc(a.userEmail||a.email||'')}</div>
            <div class="qual-exp">🎓 ${esc(a.qualification)} &nbsp;·&nbsp; 💼 ${a.experience} yr(s)</div>
          </div>
          <div class="applicant-actions">
            <button class="btn-outline btn-sm" onclick='viewUserProfile(${a.userId||a.id}, ${JSON.stringify(a)}, "applicants")'>👤 Profile</button>
            ${resumeBtn}
            ${actions}
          </div>
        </div>
        ${ivSummary}
      </div>`;
  }).join('');
}

function buildLocalApplicants(jobId) {
  const users = getUsers();
  return getApps().filter(a=>a.jobId===jobId).map(a => {
    const u = users.find(u=>u.id===a.userId)||{};
    return {...a, applicationId:a.id, userName:u.name, userEmail:u.email};
  });
}

/* ════════════════════════════════════════════════════
   INTERVIEW MODAL
════════════════════════════════════════════════════ */
function openInterviewModal(appId, applicantName) {
  pendingInterviewAppId = appId;
  document.getElementById('modalApplicantName').textContent = 'For: ' + applicantName;
  // Set min date to today
  document.getElementById('iDate').min = new Date().toISOString().split('T')[0];
  document.getElementById('interviewModal').style.display = 'flex';
}

function closeModal() {
  document.getElementById('interviewModal').style.display = 'none';
  pendingInterviewAppId = null;
  // Clear modal fields
  ['iDate','iTime','iVenue','iNotes'].forEach(id => { const el=document.getElementById(id); if(el) el.value=''; });
  const ms = document.getElementById('iMode'); if(ms) ms.value='';
}

async function submitInterview() {
  const date=val('iDate'), time=val('iTime'), mode=val('iMode'),
        venue=val('iVenue'), notes=val('iNotes');
  if (!date||!time||!mode||!venue) { showToast('Please fill date, time, mode and venue.','error'); return; }

  if (backendOnline) {
    try {
      const res = await fetch(`${API}/applications/${pendingInterviewAppId}/accept`, {
        method:'POST', headers:{'Content-Type':'application/json'},
        body: JSON.stringify({employerId:session.id, interviewDate:date, interviewTime:time, interviewMode:mode, interviewVenue:venue, interviewNotes:notes})
      });
      const data = await res.json();
      if (!data.success) throw new Error(data.message);
      closeModal();
      showToast('Interview scheduled!','success');
      viewApplicants(currentViewJobId, document.getElementById('applicantsJobTitle').textContent);
      return;
    } catch(err) { showToast(err.message,'error'); return; }
  }

  const apps = getApps();
  const idx  = apps.findIndex(a=>a.id===pendingInterviewAppId);
  if (idx===-1) { showToast('Application not found.','error'); return; }
  apps[idx] = {...apps[idx], status:'ACCEPTED', interviewDate:date, interviewTime:time, interviewMode:mode, interviewVenue:venue, interviewNotes:notes};
  ls.set('hh_apps', apps);
  closeModal();
  showToast('Interview scheduled!','success');
  viewApplicants(currentViewJobId, document.getElementById('applicantsJobTitle').textContent);
}

async function rejectApp(appId) {
  if (!confirm('Reject this application?')) return;
  if (backendOnline) {
    try {
      await fetch(`${API}/applications/${appId}/reject`, {
        method:'POST', headers:{'Content-Type':'application/json'},
        body: JSON.stringify({employerId:session.id})
      });
      showToast('Application rejected.','info');
      viewApplicants(currentViewJobId, document.getElementById('applicantsJobTitle').textContent);
      return;
    } catch {}
  }
  const apps=getApps(), idx=apps.findIndex(a=>a.id===appId);
  if (idx!==-1) { apps[idx].status='REJECTED'; ls.set('hh_apps',apps); }
  showToast('Application rejected.','info');
  viewApplicants(currentViewJobId, document.getElementById('applicantsJobTitle').textContent);
}

/* ════════════════════════════════════════════════════
   UPDATE INTERVIEW MODAL (employer edits existing interview)
════════════════════════════════════════════════════ */
let pendingUpdateAppId = null;

function openUpdateModal(appId, applicantName) {
  pendingUpdateAppId = appId;
  document.getElementById('updateModalApplicantName').textContent = 'For: ' + applicantName;
  // Find the application record currently rendered on the page
  const appData = currentApplicantsData.find(a => (a.applicationId || a.id) === appId) || getApps().find(a => a.id === appId) || {};
  document.getElementById('uiDate').min   = new Date().toISOString().split('T')[0];
  document.getElementById('uiDate').value  = appData.interviewDate  || '';
  document.getElementById('uiTime').value  = appData.interviewTime  || '';
  document.getElementById('uiMode').value  = appData.interviewMode  || '';
  document.getElementById('uiVenue').value = appData.interviewVenue || '';
  document.getElementById('uiNotes').value = appData.interviewNotes || '';
  document.getElementById('updateInterviewModal').style.display = 'flex';
}

function closeUpdateModal() {
  document.getElementById('updateInterviewModal').style.display = 'none';
  pendingUpdateAppId = null;
  ['uiDate','uiTime','uiMode','uiVenue','uiNotes'].forEach(id => {
    const el = document.getElementById(id); if (el) el.value = '';
  });
}

async function submitUpdateInterview() {
  const date  = val('uiDate'),  time  = val('uiTime'),
        mode  = val('uiMode'),  venue = val('uiVenue'),
        notes = val('uiNotes');
  if (!date || !time || !mode || !venue) {
    showToast('Please fill date, time, mode and venue.', 'error'); return;
  }

  if (backendOnline) {
    try {
      const res = await fetch(`${API}/applications/${pendingUpdateAppId}/interview`, {
        method: 'PUT', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          employerId: session.id,
          interviewDate: date, interviewTime: time,
          interviewMode: mode, interviewVenue: venue, interviewNotes: notes
        })
      });
      const data = await res.json();
      if (!res.ok) throw new Error(data.error || data.message || 'Failed to update.');
      closeUpdateModal();
      showToast('Interview details updated!', 'success');
      viewApplicants(currentViewJobId, document.getElementById('applicantsJobTitle').textContent);
      return;
    } catch (err) { showToast(err.message, 'error'); return; }
  }

  // localStorage fallback
  const apps = getApps();
  const idx  = apps.findIndex(a => a.id === pendingUpdateAppId);
  if (idx === -1) { showToast('Application not found.', 'error'); return; }
  apps[idx] = { ...apps[idx], interviewDate: date, interviewTime: time, interviewMode: mode, interviewVenue: venue, interviewNotes: notes };
  ls.set('hh_apps', apps);
  closeUpdateModal();
  showToast('Interview details updated!', 'success');
  viewApplicants(currentViewJobId, document.getElementById('applicantsJobTitle').textContent);
}

/* ════════════════════════════════════════════════════
   CHANGE PASSWORD
════════════════════════════════════════════════════ */
async function changePassword() {
  const np=val('newPass'), cp=val('confirmPass');
  if (!np||!cp)  { showToast('Please fill both fields.','error'); return; }
  if (np !== cp) { showToast('Passwords do not match.','error');  return; }
  if (np.length < 6) { showToast('Password must be at least 6 characters.','error'); return; }

  if (backendOnline) {
    const url = session.role==='employer'
      ? `${API}/employers/${session.id}/password`
      : `${API}/users/${session.id}/password`;
    try {
      const res = await fetch(url, {method:'PUT', headers:{'Content-Type':'application/json'}, body:JSON.stringify({newPassword:np})});
      const data = await res.json();
      if (!res.ok) throw new Error(data.error||'Failed.');
      showToast('Password updated!','success');
      document.getElementById('newPass').value=''; document.getElementById('confirmPass').value='';
      goToDashboard(); return;
    } catch(err) { showToast(err.message,'error'); return; }
  }

  if (session.role==='employer') {
    const emps=getEmployers(), idx=emps.findIndex(e=>e.id===session.id);
    if (idx!==-1) { emps[idx].password=np; ls.set('hh_employers',emps); session.extra.password=np; }
  } else {
    const users=getUsers(), idx=users.findIndex(u=>u.id===session.id);
    if (idx!==-1) { users[idx].password=np; ls.set('hh_users',users); session.extra.password=np; }
  }
  showToast('Password updated!','success');
  document.getElementById('newPass').value=''; document.getElementById('confirmPass').value='';
  goToDashboard();
}

/* ════════════════════════════════════════════════════
   RESUME UPLOAD HELPERS (client-side)
════════════════════════════════════════════════════ */
function handleResumeSelect(e) {
  const file = e.target.files[0];
  if (!file) return;
  if (file.size > 5 * 1024 * 1024) { showToast('Resume must be under 5 MB.', 'error'); return; }
  const allowed = ['application/pdf','application/msword','application/vnd.openxmlformats-officedocument.wordprocessingml.document'];
  if (!allowed.includes(file.type)) { showToast('Only PDF, DOC or DOCX allowed.', 'error'); return; }
  const reader = new FileReader();
  reader.onload = ev => {
    pendingResumeDataUrl  = ev.target.result;
    pendingResumeFileName = file.name;
    document.getElementById('resumeUploadLabel').textContent = 'File selected';
    document.getElementById('resumeFileName').textContent    = file.name;
    document.getElementById('resumePreviewBar').classList.remove('hidden');
  };
  reader.readAsDataURL(file);
}

function clearResume() {
  pendingResumeDataUrl  = null;
  pendingResumeFileName = null;
  document.getElementById('applyResume').value = '';
  document.getElementById('resumeUploadLabel').textContent = 'Click to upload or drag & drop';
  document.getElementById('resumePreviewBar').classList.add('hidden');
}

/* ════════════════════════════════════════════════════
   RESUME VIEWER MODAL (employer views applicant resume)
════════════════════════════════════════════════════ */
function openResumeModal(appId, applicantName) {
  const resumes = ls.getObj('hh_resumes');
  const entry   = resumes[appId];
  document.getElementById('resumeModalApplicantName').textContent = applicantName;
  const body = document.getElementById('resumeViewerBody');
  if (!entry) {
    body.innerHTML = `<div class="resume-empty">📄<p>No resume uploaded by this applicant.</p></div>`;
  } else if (entry.dataUrl.startsWith('data:application/pdf')) {
    body.innerHTML = `
      <div class="resume-pdf-actions">
        <a class="btn-primary btn-sm" href="${entry.dataUrl}" download="${esc(entry.fileName)}">⬇ Download PDF</a>
      </div>
      <iframe class="resume-pdf-frame" src="${entry.dataUrl}"></iframe>`;
  } else {
    body.innerHTML = `
      <div class="resume-doc-block">
        <div class="resume-doc-icon">📄</div>
        <div class="resume-doc-name">${esc(entry.fileName)}</div>
        <a class="btn-primary btn-sm" href="${entry.dataUrl}" download="${esc(entry.fileName)}">⬇ Download Resume</a>
      </div>`;
  }
  document.getElementById('resumeModal').style.display = 'flex';
}

function closeResumeModal() {
  document.getElementById('resumeModal').style.display = 'none';
}

/* ════════════════════════════════════════════════════
   EXCEL EXPORT — applicants for current job
════════════════════════════════════════════════════ */
function exportApplicantsExcel() {
  if (!currentApplicantsData.length) { showToast('No applicants to export.', 'error'); return; }
  const jobTitle = document.getElementById('applicantsJobTitle').textContent || 'Job';
  const rows = currentApplicantsData.map((a, i) => ({
    '#':              i + 1,
    'Name':           a.userName || a.name || 'Unknown',
    'Email':          a.userEmail || a.email || '',
    'Qualification':  a.qualification || '',
    'Experience (yrs)': a.experience ?? '',
    'Status':         a.status || 'PENDING',
    'Interview Date': a.interviewDate || '',
    'Interview Time': a.interviewTime || '',
    'Interview Mode': a.interviewMode || '',
    'Venue / Link':   a.interviewVenue || '',
    'Notes':          a.interviewNotes || '',
  }));

  const wb = XLSX.utils.book_new();
  const ws = XLSX.utils.json_to_sheet(rows);

  // Column widths
  ws['!cols'] = [
    {wch:4},{wch:22},{wch:28},{wch:18},{wch:16},
    {wch:12},{wch:16},{wch:14},{wch:16},{wch:28},{wch:30}
  ];

  // Header style (bold + teal background) — applies to A1:K1
  const headerStyle = { font:{bold:true,color:{rgb:'FFFFFF'}}, fill:{fgColor:{rgb:'0D9488'}}, alignment:{horizontal:'center'} };
  const range = XLSX.utils.decode_range(ws['!ref']);
  for (let C = range.s.c; C <= range.e.c; C++) {
    const cell = ws[XLSX.utils.encode_cell({r:0,c:C})];
    if (cell) cell.s = headerStyle;
  }

  XLSX.utils.book_append_sheet(wb, ws, 'Applicants');

  // Summary sheet
  const summary = [
    ['Job Title', jobTitle],
    ['Employer',  session.name || ''],
    ['Company',   session.extra?.company || ''],
    ['Exported',  new Date().toLocaleString('en-IN')],
    ['Total Applicants', rows.length],
    ['Accepted', rows.filter(r=>r.Status==='ACCEPTED').length],
    ['Rejected', rows.filter(r=>r.Status==='REJECTED').length],
    ['Pending',  rows.filter(r=>r.Status==='PENDING').length],
  ];
  const ws2 = XLSX.utils.aoa_to_sheet(summary);
  ws2['!cols'] = [{wch:20},{wch:30}];
  XLSX.utils.book_append_sheet(wb, ws2, 'Summary');

  const safeTitle = jobTitle.replace(/[\\/:*?"<>|]/g,'_').slice(0,40);
  XLSX.writeFile(wb, `HireHub_Applicants_${safeTitle}.xlsx`);
  showToast('Excel sheet downloaded!', 'success');
}

/* ════════════════════════════════════════════════════
   CLOSE RESUME MODAL ON BACKGROUND CLICK
════════════════════════════════════════════════════ */
document.addEventListener('click', e => {
  if (e.target.id === 'resumeModal') closeResumeModal();
  if (e.target.id === 'updateInterviewModal') closeUpdateModal();
});

/* ════════════════════════════════════════════════════
   INIT
════════════════════════════════════════════════════ */
document.addEventListener('DOMContentLoaded', async () => {
  await checkBackend();
  loadHomeStats();
  populateSelect('applyQual');
  populateSelect('pjQual');
  showPage('home');
});
