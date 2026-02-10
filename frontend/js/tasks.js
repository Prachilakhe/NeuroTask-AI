document.addEventListener('DOMContentLoaded', () => {
  const token = localStorage.getItem('token');
  console.log('JWT Token:', token);
  if (!token) return window.location.href = 'index.html';

  const userId = Number(localStorage.getItem('userId') || 0);
  if (!userId) {
    alert('User ID not found. Please log in again.');
    return window.location.href = 'index.html';
  }

  const form = document.getElementById('taskForm');
  const taskList = document.getElementById('task-list');
  const params = new URLSearchParams(window.location.search);
  const editId = params.get('edit');

  form.dataset.method = 'POST';

  if (editId) {
    fetch(`http://localhost:8080/api/tasks/${editId}`, {
      headers: {
        'Accept': 'application/json',
        'Authorization': `Bearer ${token}`
      }
    })
      .then(res => {
        if (!res.ok) throw new Error(`Load failed: ${res.status}`);
        return res.json();
      })
      .then(task => {
        form.title.value = task.title;
        form.category.value = task.category;
        form.dueDate.value = task.dueDate;
        form.priority.value = task.priority;
        form.description.value = task.description;
        form.dataset.method = 'PUT';
      })
      .catch(err => {
        console.error(err);
        alert(err.message);
      });
  }

  form.addEventListener('submit', async e => {
    e.preventDefault();
    const method = form.dataset.method;
    const url = method === 'PUT'
      ? `http://localhost:8080/api/tasks/${editId}`
      : 'http://localhost:8080/api/tasks';

    const payload = {
      title: form.title.value,
      category: form.category.value,
      dueDate: form.dueDate.value,
      priority: form.priority.value,
      description: form.description.value,
      userId
    };

    try {
      const res = await fetch(url, {
        method,
        headers: {
          'Content-Type': 'application/json',
          'Accept': 'application/json',
          'Authorization': `Bearer ${token}`
        },
        body: JSON.stringify(payload)
      });

      if (res.status === 401) {
        alert('Unauthorized – please log in again.');
        return window.location.href = 'index.html';
      }
      if (!res.ok) {
        const errBody = await res.json().catch(() => ({}));
        throw new Error(errBody.message || `Save failed: ${res.status}`);
      }

      form.reset();
      if (method === 'PUT') {
        delete form.dataset.method;
        history.replaceState(null, '', 'task.html');
      }
      loadTasks();
    } catch (err) {
      console.error('Error saving task:', err);
      alert(err.message);
    }
  });

  async function loadTasks() {
    taskList.innerHTML = '';
    try {
      const res = await fetch(`http://localhost:8080/api/tasks?userId=${userId}`, {
        headers: {
          'Accept': 'application/json',
          'Authorization': `Bearer ${token}`
        }
      });

      if (res.status === 401) {
        alert('Session expired – please log in.');
        return window.location.href = 'index.html';
      }
      if (!res.ok) throw new Error(`Load tasks failed: ${res.status}`);

      const tasks = await res.json();

      if (tasks.length === 0) {
        taskList.innerHTML = '<li class="task-item empty">No tasks found!</li>';
        return;
      }

      tasks.forEach(t => {
        const li = document.createElement('li');
        li.className = 'task-item';
        li.dataset.id = t.id;

        li.innerHTML = `
          <div>
            <input type="checkbox" class="complete-checkbox" ${t.status === 'COMPLETED' ? 'checked disabled' : ''}/>
            <span class="task-title">${t.title}</span>
            <span class="task-date">${new Date(t.dueDate).toLocaleDateString()}</span>
            <span class="priority ${t.priority.toLowerCase()}">${t.priority}</span>
          </div>
          <div class="task-actions">
            <button onclick="edit(${t.id})">✎</button>
            <button onclick="remove(${t.id})">🗑️</button>
          </div>
        `;

        if (t.status !== 'COMPLETED') {
          const checkbox = li.querySelector('.complete-checkbox');
          checkbox.addEventListener('change', async () => {
            if (checkbox.checked) {
              try {
                const res = await fetch(`http://localhost:8080/api/tasks/${t.id}/status`, {
                  method: 'PATCH',
                  headers: {
                    'Content-Type': 'application/json',
                    'Accept': 'application/json',
                    'Authorization': `Bearer ${token}`
                  },
                  body: JSON.stringify({ status: 'COMPLETED' })
                });
                if (!res.ok) throw new Error('Failed to update task');
                li.remove(); // remove the completed task from list
              } catch (err) {
                console.error('Failed to mark task as completed:', err);
                alert('Error completing task');
                checkbox.checked = false;
              }
            }
          });
        }

        taskList.appendChild(li);
      });
    } catch (err) {
      console.error('Error loading tasks:', err);
      alert('Failed to load tasks. Please try again later.');
    }
  }

  window.edit = id => window.location.href = `task.html?edit=${id}`;
  window.remove = async id => {
    if (!confirm('Delete this task?')) return;
    try {
      await fetch(`http://localhost:8080/api/tasks/${id}`, {
        method: 'DELETE',
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });
      loadTasks();
    } catch (err) {
      console.error('Delete failed:', err);
    }
  };

  loadTasks(); // Initial load
});
