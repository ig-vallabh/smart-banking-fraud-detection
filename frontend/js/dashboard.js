const API_BASE = window.APP_CONFIG.API_BASE_URL;
const token = localStorage.getItem("jwt_token");
const authUser = JSON.parse(localStorage.getItem("auth_user") || "null");

if (!token) {
  window.location.href = "login.html";
}

let splitChart = null;
let riskChart = null;

function authHeaders() {
  return {
    "Content-Type": "application/json",
    "Authorization": `Bearer ${token}`
  };
}

async function apiFetch(path, options = {}) {
  const res = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers: { ...authHeaders(), ...(options.headers || {}) }
  });
  if (res.status === 401) {
    localStorage.removeItem("jwt_token");
    window.location.href = "login.html";
    return null;
  }
  const data = await res.json().catch(() => ({}));
  if (!res.ok) {
    throw new Error(data.error || `Request failed (${res.status})`);
  }
  return data;
}

function showNotice(msg, type = "warning") {
  const box = document.getElementById("globalNotice");
  box.className = `alert alert-${type} small`;
  box.textContent = msg;
  box.classList.remove("d-none");
}

function hideNotice() {
  document.getElementById("globalNotice").classList.add("d-none");
}

function formatInr(amount) {
  return "₹" + Number(amount || 0).toLocaleString("en-IN", { maximumFractionDigits: 2 });
}

function formatTime(iso) {
  if (!iso) return "—";
  return new Date(iso).toLocaleString();
}

function initUserUi() {
  if (authUser) {
    document.getElementById("userBadge").textContent = `${authUser.fullName} (${authUser.role})`;
  }
  document.getElementById("logoutBtn").addEventListener("click", () => {
    localStorage.removeItem("jwt_token");
    localStorage.removeItem("auth_user");
    window.location.href = "login.html";
  });
  document.getElementById("menuToggle").addEventListener("click", () => {
    document.getElementById("sidebar").classList.toggle("show");
  });
}

function updateCharts(summary, transactions) {
  const splitCtx = document.getElementById("fraudSplitChart").getContext("2d");
  if (splitChart) splitChart.destroy();
  splitChart = new Chart(splitCtx, {
    type: "doughnut",
    data: {
      labels: ["Legitimate", "Suspicious"],
      datasets: [{
        data: [summary.legitimateTransactions || 0, summary.suspiciousTransactions || 0],
        backgroundColor: ["#10b981", "#ef4444"],
        borderWidth: 0
      }]
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      plugins: { legend: { labels: { color: "#e2e8f0" } } }
    }
  });

  const recent = (transactions || []).slice(0, 8).reverse();
  const riskCtx = document.getElementById("riskBarChart").getContext("2d");
  if (riskChart) riskChart.destroy();
  riskChart = new Chart(riskCtx, {
    type: "bar",
    data: {
      labels: recent.map(t => t.transactionCode.slice(-6)),
      datasets: [{
        label: "AI Risk Score (0-100)",
        data: recent.map(t => t.riskScore),
        backgroundColor: recent.map(t => t.riskScore >= 55 ? "#ef4444" : "#3b82f6"),
        borderRadius: 6
      }]
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      scales: {
        y: { min: 0, max: 100, ticks: { color: "#94a3b8" }, grid: { color: "#1e293b" } },
        x: { ticks: { color: "#94a3b8" }, grid: { display: false } }
      },
      plugins: { legend: { labels: { color: "#e2e8f0" } } }
    }
  });
}

function renderTransactions(transactions) {
  const tbody = document.getElementById("transactionsTableBody");
  if (!transactions || transactions.length === 0) {
    tbody.innerHTML = `<tr><td colspan="8" class="text-center text-secondary py-3">No transactions recorded yet.</td></tr>`;
    return;
  }

  tbody.innerHTML = transactions.map(tx => {
    const statusBadge = tx.status === "SUSPICIOUS"
      ? `<span class="badge bg-danger">SUSPICIOUS</span>`
      : `<span class="badge bg-success">LEGITIMATE</span>`;

    const riskBadge = tx.riskScore >= 75
      ? `<span class="text-danger fw-bold">${tx.riskScore}/100</span>`
      : (tx.riskScore >= 45
        ? `<span class="text-warning fw-bold">${tx.riskScore}/100</span>`
        : `<span class="text-success">${tx.riskScore}/100</span>`);

    const bcCell = tx.blockchainVerified
      ? `<button class="btn btn-outline-info btn-sm py-0 px-2" onclick="verifyTransaction('${tx.transactionCode}')">Verified ✓</button>`
      : `<button class="btn btn-outline-secondary btn-sm py-0 px-2" onclick="verifyTransaction('${tx.transactionCode}')">Check</button>`;

    return `
      <tr>
        <td class="hash-mono">${tx.transactionCode}</td>
        <td>${tx.customerId}</td>
        <td class="fw-semibold">${formatInr(tx.amount)}</td>
        <td>${tx.location}</td>
        <td class="small text-secondary">${formatTime(tx.transactionTimestamp)}</td>
        <td>${riskBadge}</td>
        <td>${statusBadge}</td>
        <td>${bcCell}</td>
      </tr>`;
  }).join("");
}

function renderIotPanel(summary, logs) {
  const badge = document.getElementById("atmBadge");
  const details = document.getElementById("iotStatusDetails");
  const status = summary.atmSecurityStatus || "NO_DATA";

  badge.textContent = status;
  badge.className = "badge " + (status === "ALERT" ? "bg-danger" : status === "WARNING" ? "bg-warning text-dark" : "bg-success");

  if (summary.latestIotReading) {
    const r = summary.latestIotReading;
    details.innerHTML = `
      <div><strong>ATM:</strong> ${r.atmId} (${r.location}) · <span class="badge bg-dark border">${r.sourceMode}</span></div>
      <div class="mt-1"><strong>PIR Motion:</strong> ${r.motionDetected ? "DETECTED" : "Clear"} |
           <strong>Door Sensor:</strong> ${r.doorOpen ? '<span class="text-danger fw-bold">OPEN</span>' : "Closed"} |
           <strong>Vibration:</strong> ${r.vibrationLevel}g</div>
      <div class="mt-1 text-info">${r.alertMessage || ""}</div>`;
  }

  const logsBox = document.getElementById("iotLogsList");
  logsBox.innerHTML = (logs || []).slice(0, 4).map(l =>
    `<div class="d-flex justify-content-between border-bottom border-secondary-subtle py-1">
       <span>${l.atmId} · ${l.securityStatus} (${l.sourceMode})</span>
       <span>${formatTime(l.recordedAt)}</span>
     </div>`
  ).join("");
}

function renderAlerts(alerts) {
  const container = document.getElementById("alertsList");
  if (!alerts || alerts.length === 0) {
    container.innerHTML = `<div class="text-secondary small p-2">No security alerts generated.</div>`;
    return;
  }

  const isAdmin = authUser && authUser.role === "ROLE_ADMIN";
  container.innerHTML = alerts.map(a => {
    const sevClass = a.severity === "HIGH" ? "bg-danger" : a.severity === "MEDIUM" ? "bg-warning text-dark" : "bg-info text-dark";
    const actionBtn = a.resolved
      ? `<span class="badge bg-secondary">Resolved</span>`
      : (isAdmin
        ? `<button class="btn btn-outline-light btn-sm py-0" onclick="resolveAlert(${a.id})">Resolve</button>`
        : `<span class="badge bg-dark border">Open</span>`);

    return `
      <div class="list-group-item bg-transparent text-white border-secondary-subtle d-flex justify-content-between align-items-start gap-3">
        <div>
          <span class="badge ${sevClass} me-2">${a.severity}</span>
          <span class="badge bg-dark border border-secondary me-2">${a.alertType}</span>
          <strong>${a.title}</strong>
          <div class="small text-secondary mt-1">${a.description} · ${formatTime(a.createdAt)}</div>
        </div>
        <div>${actionBtn}</div>
      </div>`;
  }).join("");
}

async function loadDashboard() {
  try {
    hideNotice();
    const [summary, transactions, iotLogs, bcStatus] = await Promise.all([
      apiFetch("/dashboard/summary"),
      apiFetch("/transactions"),
      apiFetch("/iot/logs"),
      apiFetch("/blockchain/status")
    ]);
    if (!summary) return;

    document.getElementById("kpiTotal").textContent = summary.totalTransactions;
    document.getElementById("kpiLegit").textContent = summary.legitimateTransactions;
    document.getElementById("kpiSuspicious").textContent = summary.suspiciousTransactions;
    document.getElementById("kpiFraudPct").textContent = `${summary.fraudDetectionPercentage}%`;
    document.getElementById("kpiTotalValue").textContent = formatInr(summary.totalTransactionValue);
    document.getElementById("unresolvedAlertsBadge").textContent = `${summary.unresolvedAlertsCount} Unresolved`;
    document.getElementById("bcVerifiedCountBadge").textContent = `${summary.blockchainVerifiedCount} Verified`;

    document.getElementById("aiDot").className = "status-dot " + (summary.aiServiceHealthy ? "dot-green" : "dot-amber");
    document.getElementById("aiStatusText").textContent = summary.aiServiceHealthy ? "Online" : "Offline Fallback";

    document.getElementById("bcDot").className = "status-dot " + (summary.blockchainConnected ? "dot-green" : "dot-amber");
    document.getElementById("bcStatusText").textContent = summary.blockchainConnected ? "Hardhat Connected" : "Offline";
    document.getElementById("bcContractText").textContent = bcStatus.contractAddress || "Not configured";

    const suspBox = document.getElementById("recentSuspiciousList");
    const susp = summary.recentSuspiciousActivities || [];
    suspBox.innerHTML = susp.length === 0
      ? `<div class="text-secondary">No suspicious transactions detected.</div>`
      : susp.slice(0, 5).map(s => `
          <div class="border-bottom border-secondary-subtle py-2">
            <div class="d-flex justify-content-between">
              <span class="hash-mono">${s.transactionCode}</span>
              <span class="text-danger fw-bold">Risk ${s.riskScore}%</span>
            </div>
            <div class="text-secondary">${s.customerId} · ${formatInr(s.amount)} · ${s.location}</div>
          </div>`).join("");

    renderTransactions(transactions);
    renderIotPanel(summary, iotLogs);
    renderAlerts(summary.recentAlerts);
    updateCharts(summary, transactions);
  } catch (err) {
    showNotice("Dashboard error: " + err.message, "danger");
  }
}

window.verifyTransaction = async (code) => {
  document.getElementById("verifyTxnInput").value = code;
  const box = document.getElementById("verifyResultBox");
  box.textContent = "Querying smart contract on Hardhat...";
  try {
    const res = await apiFetch(`/blockchain/verify/${encodeURIComponent(code)}`);
    const cls = res.integrityValid ? "text-success" : "text-warning";
    box.innerHTML = `
      <div class="fw-bold ${cls}">${res.message}</div>
      <div class="mt-1">Computed Hash: <span class="hash-mono">${res.computedPayloadHash || "—"}</span></div>
      <div>On-Chain Hash: <span class="hash-mono">${res.storedPayloadHash || "—"}</span></div>
      <div>Blockchain Tx: <span class="hash-mono">${res.blockchainTxHash || "Not recorded"}</span></div>`;
    await loadDashboard();
  } catch (err) {
    box.innerHTML = `<span class="text-danger">${err.message}</span>`;
  }
};

window.resolveAlert = async (id) => {
  try {
    await apiFetch(`/alerts/${id}/resolve`, { method: "PATCH" });
    await loadDashboard();
  } catch (err) {
    showNotice(err.message, "danger");
  }
};

function bindEvents() {
  document.getElementById("refreshBtn").addEventListener("click", loadDashboard);

  document.getElementById("simLegitBtn").addEventListener("click", async () => {
    await apiFetch("/transactions/simulate?highRisk=false", { method: "POST" });
    await loadDashboard();
  });

  document.getElementById("simFraudBtn").addEventListener("click", async () => {
    await apiFetch("/transactions/simulate?highRisk=true", { method: "POST" });
    await loadDashboard();
  });

  document.getElementById("customTxnForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    const isIntl = document.getElementById("txIntl").value === "true";
    const payload = {
      customerId: document.getElementById("txCustomer").value.trim(),
      amount: Number(document.getElementById("txAmount").value),
      currency: "INR",
      location: document.getElementById("txLocation").value.trim(),
      merchantCategory: document.getElementById("txCategory").value,
      deviceType: "WEB_BROWSER",
      transactionHour: isIntl ? 2 : 14,
      international: isIntl,
      failedAttempts24h: isIntl ? 3 : 0,
      distanceFromHomeKm: isIntl ? 3500 : 10
    };
    await apiFetch("/transactions", { method: "POST", body: JSON.stringify(payload) });
    await loadDashboard();
  });

  document.getElementById("simIotNormalBtn").addEventListener("click", async () => {
    await apiFetch("/iot/simulate?intrusion=false", { method: "POST" });
    await loadDashboard();
  });

  document.getElementById("simIotIntrusionBtn").addEventListener("click", async () => {
    await apiFetch("/iot/simulate?intrusion=true", { method: "POST" });
    await loadDashboard();
  });

  document.getElementById("verifyTxnBtn").addEventListener("click", () => {
    const code = document.getElementById("verifyTxnInput").value.trim();
    if (code) window.verifyTransaction(code);
  });
}

initUserUi();
bindEvents();
loadDashboard();
