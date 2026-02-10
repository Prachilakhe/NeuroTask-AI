let allTasks = [];
let allTasksBackup = [];

function parseJwt(token) {
  try {
    const base64Url = token.split('.')[1];
    const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
    const jsonPayload = decodeURIComponent(atob(base64).split('').map(function (c) {
      return '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2);
    }).join(''));
    return JSON.parse(jsonPayload);
  } catch (e) {
    console.error('Failed to parse JWT', e);
    return null;
  }
}

document.addEventListener('DOMContentLoaded', () => {
  const token = localStorage.getItem('token');
  if (!token) {
    window.location.href = 'index.html';
    return;
  }
  loadDashboard(token);

  const btn = document.querySelector('.btn-create');
  btn.addEventListener('click', () => {
    window.location.href = './task.html';
  });

  setupFilters();
});

async function loadDashboard(token) {
  try {
    let userId = localStorage.getItem('userId');
    if (!userId) {
      const profileRes = await fetch("http://localhost:8080/api/auth/me", {
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${token}`
        }
      });
      if (!profileRes.ok) throw new Error('Failed to fetch user profile');
      const me = await profileRes.json();
      userId = me.id;
      localStorage.setItem('userId', userId);
    }

    const url = `http://localhost:8080/api/tasks?userId=${userId}`;
    const res = await fetch(url, {
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      }
    });
    if (!res.ok) throw new Error(await res.text());
    const tasks = await res.json();

    allTasksBackup = tasks;
    allTasks = tasks.filter(t => t.status !== 'COMPLETED');

    applyFilters();
    renderUpcoming(allTasksBackup); // Render from all tasks (not filtered)
  } catch (err) {
    console.error('Error loading dashboard:', err);
  }
}

function setupFilters() {
  const categoryDropdown = document.querySelector('#category-filter');
  const priorityDropdown = document.querySelector('#priority-filter');
  const searchBar = document.querySelector('#search-bar');

  categoryDropdown.addEventListener('change', applyFilters);
  priorityDropdown.addEventListener('change', applyFilters);
  searchBar.addEventListener('input', applyFilters);
}

function applyFilters() {
  const category = document.querySelector('#category-filter').value;
  const priorityInput = document.querySelector('#priority-filter').value;
  const search = document.querySelector('#search-bar').value.toLowerCase();

  let priority = mapPriorityValue(priorityInput);

  let filtered = allTasks;

  if (category && category !== 'All') {
    filtered = filtered.filter(t => t.category && t.category.toLowerCase() === category.toLowerCase());
  }

  if (priority && priority !== 'ALL') {
    filtered = filtered.filter(t => t.priority === priority);
  }

  if (search) {
    filtered = filtered.filter(t => t.title.toLowerCase().includes(search));
  }

  renderTasks(filtered);
  updateStats(filtered);
}

function mapPriorityValue(value) {
  const normalized = value.trim().toLowerCase();
  if (normalized === 'low') return 'LOW';
  if (normalized === 'medium' || normalized === 'mid') return 'MID';
  if (normalized === 'high') return 'HIGH';
  return 'ALL';
}

function renderTasks(tasks) {
  const container = document.getElementById('task-list');
  container.innerHTML = '';
  tasks.forEach(t => {
    const card = document.createElement('article');
    card.className = `task-card ${t.priority.toLowerCase()}`;
    card.innerHTML = `
      <h3>${t.title}</h3>
      <div class="due">⏰ Due ${formatDateRelative(t.dueDate)}</div>
      <div class="score">📊 AI Score: ${(t.aiScore || 0).toFixed(1)}</div>
      <div class="priority-pill ${t.priority.toLowerCase()}">
        ${capitalize(t.priority)} Priority
      </div>
      <div class="actions">
        <button onclick="editTask(${t.id})" aria-label="Edit">✎</button>
        <button onclick="deleteTask(${t.id})" aria-label="Delete">🗑️</button>
      </div>
    `;
    container.appendChild(card);
  });
}

function renderUpcoming(tasks) {
  const ul = document.getElementById('upcoming-list');
  ul.innerHTML = '';

  const now = new Date();
  const upcoming = tasks
    .filter(t => t.status !== 'COMPLETED')
    .filter(t => {
      const d = new Date(t.dueDate + 'T00:00:00'); // Force timezone-neutral date
      const diff = (d - now) / (1000 * 60 * 60 * 24);
      return diff >= 0 && diff <= 5;
    })
    .sort((a, b) => {
      const pOrder = { HIGH: 1, MID: 2, LOW: 3 };
      if (a.priority !== b.priority) return pOrder[a.priority] - pOrder[b.priority];
      return new Date(a.dueDate + 'T00:00:00') - new Date(b.dueDate + 'T00:00:00');
    });

  upcoming.forEach(t => {
    const label = formatDateRelative(t.dueDate);
    const li = document.createElement('li');
    li.innerHTML = `${t.title} <span class="highlight">${label}</span>`;
    ul.appendChild(li);
  });
}

function updateStats(tasks) {
  const activeCount = document.getElementById('active-task-count');
  if (activeCount) {
    activeCount.textContent = `${tasks.length} Active`;
  }

  const completedCount = allTasksBackup.filter(t => t.status === 'COMPLETED').length;
  const total = allTasksBackup.length;
  const completionRate = total ? Math.round((completedCount / total) * 100) : 0;
  document.getElementById('completed-percentage-ring').textContent = `${completionRate}%`;

  const pendingCount = allTasksBackup.filter(t => t.status !== 'COMPLETED').length;
  document.getElementById('pending-task-count').textContent = pendingCount;

  const avgAi = total ? allTasksBackup.reduce((sum, t) => sum + (t.aiScore || 0), 0) / total : 0;
  document.getElementById('ai-efficiency-score').textContent = avgAi.toFixed(1);
}

function formatDateRelative(dateStr) {
  const today = new Date();
  const due = new Date(dateStr + 'T00:00:00'); // Use local midnight to avoid timezone bugs
  const diffDays = Math.floor((due - today) / (1000 * 60 * 60 * 24));

  if (diffDays < 0) {
    return `Overdue by ${Math.abs(diffDays)} day${Math.abs(diffDays) !== 1 ? 's' : ''}`;
  } else if (diffDays === 0) {
    return "Today";
  } else if (diffDays === 1) {
    return "Tomorrow";
  } else {
    return `In ${diffDays} days`;
  }
}

function capitalize(str) {
  return str.charAt(0).toUpperCase() + str.slice(1).toLowerCase();
}

function editTask(id) {
  window.location.href = `create-task.html?edit=${id}`;
}

async function deleteTask(id) {
  if (!confirm('Delete this task?')) return;
  try {
    const token = localStorage.getItem('token');
    await fetch(`http://localhost:8080/api/tasks/${id}`, {
      method: 'DELETE',
      headers: { 'Authorization': `Bearer ${token}` }
    });
    loadDashboard(token);
  } catch (err) {
    console.error('Failed to delete task:', err);
  }
}

const showCompletedBtn = document.getElementById('show-completed');
if (showCompletedBtn) {
  showCompletedBtn.addEventListener('click', () => {
    const completed = allTasksBackup.filter(t => t.status === 'COMPLETED');
    renderTasks(completed);
    updateStats(completed);
  });
}
