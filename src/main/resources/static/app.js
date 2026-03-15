// ======================== STATE ========================
const state = {
  currentStep: 1,
  totalSteps: 6,
  skills: [],
  certifications: [],
  experienceCount: 0,
  educationCount: 0,
  projectCount: 0,
};

// ======================== INIT ========================
document.addEventListener('DOMContentLoaded', () => {
  updateProgress();

  // Navigation
  document.getElementById('nextBtn').addEventListener('click', goNext);
  document.getElementById('prevBtn').addEventListener('click', goPrev);

  // Dynamic lists
  document.getElementById('addExperience').addEventListener('click', addExperienceCard);
  document.getElementById('addEducation').addEventListener('click', addEducationCard);
  document.getElementById('addProject').addEventListener('click', addProjectCard);

  // Tags
  document.getElementById('addSkillBtn').addEventListener('click', () => addTag('skill'));
  document.getElementById('addCertBtn').addEventListener('click', () => addTag('cert'));
  document.getElementById('skillInput').addEventListener('keydown', (e) => {
    if (e.key === 'Enter') { e.preventDefault(); addTag('skill'); }
  });
  document.getElementById('certInput').addEventListener('keydown', (e) => {
    if (e.key === 'Enter') { e.preventDefault(); addTag('cert'); }
  });

  // Handle pasted comma lists
  document.getElementById('skillInput').addEventListener('paste', (e) => {
    setTimeout(() => {
      const val = document.getElementById('skillInput').value;
      if (val.includes(',')) {
        val.split(',').map(s => s.trim()).filter(Boolean).forEach(s => {
          document.getElementById('skillInput').value = s;
          addTag('skill');
        });
      }
    }, 50);
  });

  // Form submit
  document.getElementById('resumeForm').addEventListener('submit', handleSubmit);

  // Add one entry of each type by default
  addExperienceCard();
  addEducationCard();
});

// ======================== NAVIGATION ========================
function goNext() {
  if (!validateStep(state.currentStep)) return;
  if (state.currentStep < state.totalSteps) {
    if (state.currentStep === state.totalSteps - 1) buildSummaryPreview();
    setStep(state.currentStep + 1);
  }
}

function goPrev() {
  if (state.currentStep > 1) setStep(state.currentStep - 1);
}

function setStep(n) {
  document.getElementById(`step${state.currentStep}`).classList.remove('active');
  document.querySelectorAll('.step').forEach((el, i) => {
    el.classList.remove('active');
    if (i < n - 1) el.classList.add('done');
    else el.classList.remove('done');
  });

  state.currentStep = n;
  document.getElementById(`step${n}`).classList.add('active');
  document.querySelectorAll('.step')[n - 1].classList.add('active');

  document.getElementById('prevBtn').style.display = n === 1 ? 'none' : 'inline-flex';
  const nextBtn = document.getElementById('nextBtn');
  if (n === state.totalSteps) {
    nextBtn.style.display = 'none';
  } else {
    nextBtn.style.display = 'inline-flex';
    nextBtn.textContent = n === state.totalSteps - 1 ? 'Review →' : 'Next →';
  }

  updateProgress();
  window.scrollTo({ top: 0, behavior: 'smooth' });
}

function updateProgress() {
  const pct = ((state.currentStep - 1) / (state.totalSteps - 1)) * 100;
  document.getElementById('progressFill').style.width = pct + '%';
}

// ======================== VALIDATION ========================
function validateStep(step) {
  if (step === 1) {
    const name = document.getElementById('fullName').value.trim();
    const email = document.getElementById('email').value.trim();
    if (!name) { showToast('Please enter your full name.', 'error'); return false; }
    if (!email || !email.includes('@')) { showToast('Please enter a valid email address.', 'error'); return false; }
  }
  return true;
}

// ======================== EXPERIENCE CARDS ========================
function addExperienceCard() {
  const id = ++state.experienceCount;
  const container = document.getElementById('experienceList');

  const card = document.createElement('div');
  card.className = 'entry-card';
  card.id = `expCard${id}`;
  card.innerHTML = `
    <div class="entry-card-header">
      <span class="entry-card-title">Position #${id}</span>
      <button type="button" class="btn-remove" onclick="removeCard('expCard${id}')">✕ Remove</button>
    </div>
    <div class="form-grid">
      <div class="field"><label>Job Title <span class="req">*</span></label><input type="text" name="exp_title_${id}" placeholder="Software Engineer" /></div>
      <div class="field"><label>Company <span class="req">*</span></label><input type="text" name="exp_company_${id}" placeholder="Acme Corp" /></div>
      <div class="field"><label>Location</label><input type="text" name="exp_location_${id}" placeholder="San Francisco, CA" /></div>
      <div class="field" style="display:grid;grid-template-columns:1fr 1fr;gap:10px;">
        <div><label>Start Date</label><input type="text" name="exp_start_${id}" placeholder="Jan 2022" /></div>
        <div><label>End Date</label><input type="text" name="exp_end_${id}" placeholder="Present" /></div>
      </div>
    </div>
    <div class="bullets-wrap">
      <label>Key Achievements / Responsibilities</label>
      <div id="bullets_${id}"></div>
      <button type="button" class="btn-add-bullet" onclick="addBullet(${id})">+ Add bullet point</button>
    </div>
  `;
  container.appendChild(card);
  addBullet(id);
}

function addBullet(expId) {
  const container = document.getElementById(`bullets_${expId}`);
  const row = document.createElement('div');
  row.className = 'bullet-row';
  row.innerHTML = `
    <input type="text" name="bullet_${expId}" placeholder="Increased system performance by 40% through refactoring..." />
    <button type="button" class="btn-remove-bullet" onclick="this.parentElement.remove()">×</button>
  `;
  container.appendChild(row);
}

// ======================== EDUCATION CARDS ========================
function addEducationCard() {
  const id = ++state.educationCount;
  const container = document.getElementById('educationList');

  const card = document.createElement('div');
  card.className = 'entry-card';
  card.id = `eduCard${id}`;
  card.innerHTML = `
    <div class="entry-card-header">
      <span class="entry-card-title">Education #${id}</span>
      <button type="button" class="btn-remove" onclick="removeCard('eduCard${id}')">✕ Remove</button>
    </div>
    <div class="form-grid">
      <div class="field full"><label>Degree / Qualification <span class="req">*</span></label><input type="text" name="edu_degree_${id}" placeholder="B.S. in Computer Science" /></div>
      <div class="field"><label>School / University</label><input type="text" name="edu_school_${id}" placeholder="MIT" /></div>
      <div class="field"><label>Location</label><input type="text" name="edu_location_${id}" placeholder="Cambridge, MA" /></div>
      <div class="field"><label>Graduation Year</label><input type="text" name="edu_year_${id}" placeholder="2022" /></div>
      <div class="field"><label>GPA (optional)</label><input type="text" name="edu_gpa_${id}" placeholder="3.8/4.0" /></div>
    </div>
  `;
  container.appendChild(card);
}

// ======================== PROJECT CARDS ========================
function addProjectCard() {
  const id = ++state.projectCount;
  const container = document.getElementById('projectList');

  const card = document.createElement('div');
  card.className = 'entry-card';
  card.id = `projCard${id}`;
  card.innerHTML = `
    <div class="entry-card-header">
      <span class="entry-card-title">Project #${id}</span>
      <button type="button" class="btn-remove" onclick="removeCard('projCard${id}')">✕ Remove</button>
    </div>
    <div class="form-grid">
      <div class="field"><label>Project Name</label><input type="text" name="proj_name_${id}" placeholder="E-Commerce Platform" /></div>
      <div class="field"><label>Link / URL</label><input type="text" name="proj_link_${id}" placeholder="github.com/user/project" /></div>
      <div class="field full"><label>Tech Stack</label><input type="text" name="proj_tech_${id}" placeholder="React, Node.js, PostgreSQL" /></div>
      <div class="field full"><label>Description</label><textarea name="proj_desc_${id}" rows="2" placeholder="Brief description of what you built and its impact..."></textarea></div>
    </div>
  `;
  container.appendChild(card);
}

function removeCard(id) {
  const el = document.getElementById(id);
  if (el) el.remove();
}

// ======================== TAGS ========================
function addTag(type) {
  const inputId = type === 'skill' ? 'skillInput' : 'certInput';
  const listId = type === 'skill' ? 'skillTags' : 'certTags';
  const stateKey = type === 'skill' ? 'skills' : 'certifications';

  const input = document.getElementById(inputId);
  const value = input.value.trim();
  if (!value) return;

  if (state[stateKey].includes(value)) {
    showToast(`"${value}" is already added.`, 'error');
    return;
  }

  state[stateKey].push(value);
  input.value = '';
  renderTags(type);
}

function removeTag(type, value) {
  const stateKey = type === 'skill' ? 'skills' : 'certifications';
  state[stateKey] = state[stateKey].filter(s => s !== value);
  renderTags(type);
}

function renderTags(type) {
  const listId = type === 'skill' ? 'skillTags' : 'certTags';
  const stateKey = type === 'skill' ? 'skills' : 'certifications';
  const container = document.getElementById(listId);
  container.innerHTML = '';
  state[stateKey].forEach(tag => {
    const chip = document.createElement('div');
    chip.className = 'tag-chip';
    chip.innerHTML = `<span>${escHtml(tag)}</span><button type="button" onclick="removeTag('${type}', '${tag.replace(/'/g, "\\'")}')">×</button>`;
    container.appendChild(chip);
  });
}

// ======================== SUMMARY PREVIEW ========================
function buildSummaryPreview() {
  const data = collectFormData();
  const container = document.getElementById('summaryPreview');

  let html = `<div class="summary-section"><h3 style="font-size:1.1rem;color:var(--navy)">${escHtml(data.fullName || '(No name)')}</h3><div style="color:var(--text-muted);font-size:0.85rem">${escHtml(data.email)} ${data.phone ? '· ' + escHtml(data.phone) : ''}</div></div>`;

  if (data.experience && data.experience.length) {
    html += `<div class="summary-section"><div class="summary-section-title">Experience</div>`;
    data.experience.forEach(e => {
      if (e.title || e.company) html += `<div class="summary-item"><strong>${escHtml(e.title)}</strong> at ${escHtml(e.company)}</div>`;
    });
    html += `</div>`;
  }

  if (data.education && data.education.length) {
    html += `<div class="summary-section"><div class="summary-section-title">Education</div>`;
    data.education.forEach(e => {
      if (e.degree || e.school) html += `<div class="summary-item"><strong>${escHtml(e.degree)}</strong> — ${escHtml(e.school)}</div>`;
    });
    html += `</div>`;
  }

  if (data.skills && data.skills.length) {
    html += `<div class="summary-section"><div class="summary-section-title">Skills (${data.skills.length})</div><div class="summary-item">${data.skills.map(escHtml).join(', ')}</div></div>`;
  }

  container.innerHTML = html;
}

// ======================== COLLECT DATA ========================
function collectFormData() {
  const data = {
    fullName: val('fullName'),
    email: val('email'),
    phone: val('phone'),
    location: val('location'),
    linkedin: val('linkedin'),
    website: val('website'),
    summary: val('summary'),
    skills: [...state.skills],
    certifications: [...state.certifications],
    experience: [],
    education: [],
    projects: [],
  };

  // Experience
  document.querySelectorAll('[id^="expCard"]').forEach(card => {
    const id = card.id.replace('expCard', '');
    const title = cardVal(card, `exp_title_${id}`);
    const company = cardVal(card, `exp_company_${id}`);
    if (!title && !company) return;
    const bullets = [];
    card.querySelectorAll(`[name="bullet_${id}"]`).forEach(inp => {
      if (inp.value.trim()) bullets.push(inp.value.trim());
    });
    data.experience.push({
      title, company,
      location: cardVal(card, `exp_location_${id}`),
      startDate: cardVal(card, `exp_start_${id}`),
      endDate: cardVal(card, `exp_end_${id}`),
      bullets,
    });
  });

  // Education
  document.querySelectorAll('[id^="eduCard"]').forEach(card => {
    const id = card.id.replace('eduCard', '');
    const degree = cardVal(card, `edu_degree_${id}`);
    if (!degree) return;
    data.education.push({
      degree,
      school: cardVal(card, `edu_school_${id}`),
      location: cardVal(card, `edu_location_${id}`),
      graduationYear: cardVal(card, `edu_year_${id}`),
      gpa: cardVal(card, `edu_gpa_${id}`),
    });
  });

  // Projects
  document.querySelectorAll('[id^="projCard"]').forEach(card => {
    const id = card.id.replace('projCard', '');
    const name = cardVal(card, `proj_name_${id}`);
    if (!name) return;
    data.projects.push({
      name,
      description: cardVal(card, `proj_desc_${id}`),
      techStack: cardVal(card, `proj_tech_${id}`),
      link: cardVal(card, `proj_link_${id}`),
    });
  });

  return data;
}

function val(id) {
  const el = document.getElementById(id);
  return el ? el.value.trim() : '';
}
function cardVal(card, name) {
  const el = card.querySelector(`[name="${name}"]`);
  return el ? el.value.trim() : '';
}

// ======================== SUBMIT ========================
async function handleSubmit(e) {
  e.preventDefault();

  const data = collectFormData();
  if (!data.fullName) { showToast('Please enter your full name.', 'error'); return; }

  showLoading(true);

  try {
    const response = await fetch('/api/generate', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data),
    });

    if (!response.ok) {
      const err = await response.json().catch(() => ({ error: 'Unknown error' }));
      throw new Error(err.error || 'Failed to generate PDF');
    }

    const blob = await response.blob();
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = (data.fullName.replace(/\s+/g, '_') || 'Resume') + '_Resume.pdf';
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    URL.revokeObjectURL(url);

    showToast('✓ Resume downloaded successfully!', 'success');
  } catch (err) {
    showToast('Error: ' + err.message, 'error');
  } finally {
    showLoading(false);
  }
}

// ======================== UI HELPERS ========================
function showLoading(show) {
  document.getElementById('loadingOverlay').classList.toggle('show', show);
}

let toastTimer;
function showToast(msg, type = '') {
  const toast = document.getElementById('toast');
  toast.textContent = msg;
  toast.className = 'toast show ' + type;
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => toast.classList.remove('show'), 3200);
}

function escHtml(s) {
  if (!s) return '';
  return s.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;');
}
