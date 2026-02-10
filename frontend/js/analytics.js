document.addEventListener('DOMContentLoaded', async () => {
  const token = localStorage.getItem('token');
  const userId = localStorage.getItem('userId'); // Must be set during login
  if (!token || !userId) {
    console.error("Missing auth token or userId");
    return;
  }

  const productivityEndpoint = `http://localhost:8080/api/analytics/${userId}`;
  const emailNotificationEndpoint = `http://localhost:8080/api/analytics/${userId}/notify/email`;
  const pushNotificationEndpoint = `http://localhost:8080/api/analytics/${userId}/notify/push`;

  try {
    const response = await fetch(productivityEndpoint, {
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json'
      }
    });

    if (!response.ok) throw new Error('Failed to fetch productivity data');
    const data = await response.json();

    // -------- Render Status Summary --------
    const statusSummary = document.getElementById('status-summary');
    if (statusSummary && data.statusCounts) {
      statusSummary.innerHTML = '<p>Task Completion Status</p>';
      for (const [status, count] of Object.entries(data.statusCounts)) {
        const p = document.createElement('p');
        p.textContent = `${status}: ${count}`;
        statusSummary.appendChild(p);
      }
    }

    // -------- Render Priority Summary --------
    const prioritySummary = document.getElementById('priority-summary');
    if (prioritySummary && data.priorityCounts) {
      prioritySummary.innerHTML = '<p>Task Priority Summary</p>';
      for (const [priority, count] of Object.entries(data.priorityCounts)) {
        const p = document.createElement('p');
        p.textContent = `${priority}: ${count}`;
        prioritySummary.appendChild(p);
      }
    }

    // -------- Render Bar Chart --------
    const barCtx = document.getElementById('weekly-chart');
    if (barCtx && data.weeklyCompletions) {
      barCtx.innerHTML = ''; // Clear existing bars
      data.weeklyCompletions.forEach(entry => {
        const bar = document.createElement('div');
        bar.className = 'bar';
        const height = entry.completedCount * 5; // scale height
        bar.style.height = `${height}%`;
        const span = document.createElement('span');
        span.textContent = entry.date;
        bar.appendChild(span);
        barCtx.appendChild(bar);
      });
    }

    // -------- CSV Export --------
    document.getElementById('export-csv-btn')?.addEventListener('click', () => {
      let csv = "Date,Tasks Completed\n";
      data.weeklyCompletions.forEach(entry => {
        csv += `${entry.date},${entry.completedCount}\n`;
      });

      const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
      const link = document.createElement("a");
      link.href = URL.createObjectURL(blob);
      link.download = "productivity_trend.csv";
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
    });

    // -------- Email Notification Toggle --------
    const emailToggle = document.getElementById('email-toggle');
    emailToggle.addEventListener('change', async () => {
      if (emailToggle.checked) {
        try {
          const emailRes = await fetch(emailNotificationEndpoint, {
            method: 'POST',
            headers: {
              'Authorization': `Bearer ${token}`,
              'Content-Type': 'application/json'
            }
          });
          if (!emailRes.ok) throw new Error("Email notification failed");
          alert("✅ Email notification sent successfully!");
        } catch (error) {
          console.error("❌ Failed to send email:", error);
          alert("Failed to send email notification.");
        }
      } else {
        alert("📭 Email notifications turned off.");
      }
    });

    // -------- Push Notification Toggle --------
    const pushToggle = document.getElementById('push-toggle');
    pushToggle.addEventListener('change', async () => {
      if (pushToggle.checked) {
        try {
          const pushRes = await fetch(pushNotificationEndpoint, {
            method: 'POST',
            headers: {
              'Authorization': `Bearer ${token}`,
              'Content-Type': 'application/json'
            }
          });
          if (!pushRes.ok) throw new Error("Push notification failed");
          alert("📲 Push notification sent!");
        } catch (error) {
          console.error("❌ Push notification failed:", error);
          alert("Failed to send push notification.");
        }
      } else {
        alert("🔕 Push notifications turned off.");
      }
    });

    // -------- Analytics Report Table --------
    const reportTable = document.getElementById("analytics-report-table")?.querySelector("tbody");
    if (reportTable && data.weeklyCompletions) {
      reportTable.innerHTML = "";
      data.weeklyCompletions.forEach(entry => {
        const row = document.createElement("tr");
        row.innerHTML = `
          <td>${entry.date}</td>
          <td>${entry.completedCount}</td>
          <td>${entry.pendingCount || 0}</td>
          <td>${entry.overdueCount || 0}</td>
        `;
        reportTable.appendChild(row);
      });
    }

    // -------- AI Productivity Score --------
    const aiScoreElement = document.getElementById("ai-productivity-score");
    if (aiScoreElement && data.aiProductivityScore !== undefined) {
      aiScoreElement.textContent = `AI Productivity Score: ${data.aiProductivityScore.toFixed(2)}`;
    }

  } catch (err) {
    console.error("❌ Error fetching analytics:", err);
  }
});
