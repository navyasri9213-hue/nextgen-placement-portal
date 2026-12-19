async function loadMyApps() {
  const tbody = document.getElementById('appsTable');
  try {
    const res = await fetch(`${API}/applications/student/${user.id}`);
    const apps = res.ok ? await res.json() : [];
    appliedJobIds = new Set(apps.map(a => a.jobId));

    if (!apps.length) {
      tbody.innerHTML = '<tr><td colspan="4" class="empty">You have not applied to any drives yet.</td></tr>';
      return;
    }
    tbody.innerHTML = apps.map(a => `
      <tr>
        <td>${a.companyName || '-'}</td>
        <td>${a.jobTitle || '-'}</td>
        <td>${a.location || '-'}</td>
        <td><span class="status ${a.status || 'Applied'}">${a.status || 'Applied'}</span></td>
      </tr>
    `).join('');
  } catch (err) {
    console.error('Applications load error:', err);
    tbody.innerHTML = '<tr><td colspan="4" class="empty">Could not load applications. Make sure backend is running.</td></tr>';
  }
}

async function loadJobs() {
  const grid = document.getElementById('jobsGrid');
  try {
    const res = await fetch(`${API}/jobs`);
    const jobs = res.ok ? await res.json() : [];

    if (!jobs.length) {
      grid.innerHTML = '<div class="empty">No live placement drives right now.</div>';
      return;
    }

    grid.innerHTML = jobs.map(j => {
      const applied = appliedJobIds.has(j.id);
      const eligible = user.cgpa == null || user.cgpa >= j.minCgpa;
      let btnHtml = '';

      if (applied) {
        btnHtml = `<button class="apply-btn" disabled>Applied ✓</button>`;
      } else if (!eligible) {
        btnHtml = `<button class="apply-btn" disabled>Not Eligible (Min CGPA ${j.minCgpa})</button>`;
      } else {
        btnHtml = `<button class="apply-btn" onclick='openModal(${JSON.stringify(j)})'>Apply Now</button>`;
      }

      return `
        <div class="card">
          <div>
            <div class="company">${j.companyName}</div>
            <div class="title">${j.title}</div>
            <div class="loc-pill">📍 ${j.location || 'Not specified'}</div>
            <div class="meta">Package: <strong>${j.salary}</strong></div>
            <div class="meta">Min CGPA: <strong>${j.minCgpa}</strong></div>
          </div>
          ${btnHtml}
        </div>
      `;
    }).join('');
  } catch (err) {
    console.error('Jobs load error:', err);
    grid.innerHTML = '<div class="empty">Could not load drives. Check if Spring Boot backend is running on port 8080.</div>';
  }
}