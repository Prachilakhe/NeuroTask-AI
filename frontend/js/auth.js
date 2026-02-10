/*<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
  <title>Dashboard | NeuroTask</title>
  <link rel="stylesheet" href="css/style.css"/>
</head>
<body>
  <div class="dashboard-container">
    <!-- Sidebar -->
    <aside class="sidebar">
      <div class="logo">🧠 NeuroTask</div>
      <ul class="nav-list">
        <li class="active"><span>📊</span> Dashboard</li>
        <li><span>📝</span> My Tasks</li>
        <li><span>📈</span> Analytics</li>
      </ul>
    </aside>

    <!-- Main Content -->
    <main class="main-content">
      <!-- Top Navigation -->
      <div class="top-nav">
        <div></div>
        <div class="nav-right">
          <img src="https://img.icons8.com/ios/25/000000/appointment-reminders--v1.png"/>
          <img class="avatar" src="https://randomuser.me/api/portraits/women/44.jpg" />
        </div>
      </div>

      <!-- Header -->
      <div class="header">
        <h2>My Tasks <span class="tag-active">23 Active</span></h2>
        <p>Manage and track your tasks efficiently</p>
      </div>

      <!-- Search & Filter Row -->
      <div class="filters">
        <input type="text" placeholder="🔍 Search tasks..." />
        <select><option>All Categories</option></select>
        <select><option>Priority</option></select>
        <select><option>Due Date</option></select>
        <button class="create-btn">+ Create Task</button>
      </div>

      <!-- Main Grid -->
      <div class="dashboard-grid">
        <!-- Task List -->
        <div class="task-list">
          <div class="task-card border-red">
            <div class="task-title">Complete Project Proposal</div>
            <p>Due in 2 days</p>
            <div class="task-info">
              <span>🕒 2:00 PM</span>
              <span>🤖 AI Score: 9.5</span>
              <span class="priority red">High Priority</span>
              <span class="actions">✏️ 🗑️</span>
            </div>
          </div>

          <div class="task-card border-yellow">
            <div class="task-title">Review Team Updates</div>
            <p>Due tomorrow</p>
            <div class="task-info">
              <span>🕒 4:30 PM</span>
              <span>🤖 AI Score: 7.2</span>
              <span class="priority yellow">Medium Priority</span>
              <span class="actions">✏️ 🗑️</span>
            </div>
          </div>

          <div class="task-card border-green">
            <div class="task-title">Review Team Updates</div>
            <p>Due tomorrow</p>
            <div class="task-info">
              <span>🕒 4:30 PM</span>
              <span>🤖 AI Score: 7.2</span>
              <span class="priority green">Low Priority</span>
              <span class="actions">✏️ 🗑️</span>
            </div>
          </div>
        </div>

        <!-- Upcoming Deadlines -->
        <div class="upcoming-box">
          <h4>Upcoming Deadlines</h4>
          <ul>
            <li>Project Review <span class="due red">Today</span></li>
            <li>Team Meeting <span class="due orange">Tomorrow</span></li>
            <li>Client Presentation <span class="due gray">In 3 days</span></li>
          </ul>
        </div>
      </div>

      <!-- Summary Row -->
      <div class="summary-row">
        <div class="summary-card">
          <div class="value">75%</div>
          <div class="label">Task Completion Rate</div>
          <small class="green">+12% increase</small>
        </div>
        <div class="summary-card">
          <div class="value">12</div>
          <div class="label">Pending Tasks</div>
          <small>4 due today</small>
        </div>
        <div class="summary-card">
          <div class="value">8.5</div>
          <div class="label">AI Efficiency Score</div>
          <small>Based on completion patterns</small>
        </div>
      </div>
    </main>
  </div>
  <script src="js/dashboard.js"></script>
</body>
</html>
*/
