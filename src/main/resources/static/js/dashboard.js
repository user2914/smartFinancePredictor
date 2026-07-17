document.addEventListener('DOMContentLoaded', () => {

    // Global layout logic
    const sidebar = document.getElementById('sidebar');
    const content = document.getElementById('content');
    const sidebarCollapse = document.getElementById('sidebarCollapse');
    const logoutBtn = document.getElementById('logoutBtn');
    const userNameDisplay = document.getElementById('userNameDisplay');
    const userInitial = document.getElementById('userInitial');
    
    // Check auth
    const token = localStorage.getItem('token');
    const user = JSON.parse(localStorage.getItem('user'));
    
    if (!token && !window.location.pathname.includes('index.html') && !window.location.pathname.includes('login.html') && !window.location.pathname.includes('register.html')) {
        window.location.href = '/login.html';
        return;
    }

    if (user && userNameDisplay) {
        userNameDisplay.textContent = user.firstName;
        userInitial.textContent = user.firstName.charAt(0).toUpperCase();
        const welcomeName = document.getElementById('welcomeName');
        if (welcomeName) welcomeName.textContent = user.firstName;
    }

    if (sidebarCollapse) {
        sidebarCollapse.addEventListener('click', () => {
            sidebar.classList.toggle('active');
            content.classList.toggle('active');
        });
    }

    if (logoutBtn) {
        logoutBtn.addEventListener('click', (e) => {
            e.preventDefault();
            localStorage.removeItem('token');
            localStorage.removeItem('user');
            window.location.href = '/login.html';
        });
    }

    // If on dashboard page
    if (document.getElementById('cashFlowChart')) {
        initDashboard();
    }
});

let cashFlowChartInstance = null;
let categoryChartInstance = null;

async function initDashboard() {
    try {
        const data = await apiCall('/dashboard');
        
        // Update Summary Cards
        document.getElementById('totalSavings').textContent = formatCurrency(data.totalSavings);
        document.getElementById('monthlyIncome').textContent = formatCurrency(data.monthlyIncome);
        document.getElementById('totalIncomeAll').textContent = formatCurrency(data.totalIncome);
        document.getElementById('monthlyExpense').textContent = formatCurrency(data.monthlyExpense);
        document.getElementById('totalExpenseAll').textContent = formatCurrency(data.totalExpense);
        document.getElementById('monthlyBudget').textContent = formatCurrency(data.monthlyBudget);
        
        // Health Score
        const healthStatusEl = document.getElementById('healthStatus');
        healthStatusEl.innerHTML = `<i class="fa-solid fa-heart me-1"></i> ${data.healthStatus}`;
        if(data.healthStatus === 'POOR') healthStatusEl.className = 'text-danger';
        else if(data.healthStatus === 'FAIR') healthStatusEl.className = 'text-warning';
        else healthStatusEl.className = 'text-success';
        
        document.getElementById('healthProgressBar').style.width = `${data.healthScore}%`;

        // Date Context
        const months = ["January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"];
        document.getElementById('currentMonthYear').textContent = `${months[data.currentMonth - 1]} ${data.currentYear}`;

        // Notifications
        updateNotifications(data.unreadNotifications);

        // Recent Transactions
        renderRecentTransactions(data.recentIncomes, data.recentExpenses);

        // Budget Alerts
        renderBudgetAlerts(data.currentMonthBudgets);

        // Render Charts
        renderCashFlowChart(data.monthlyIncomeChart, data.monthlyExpenseChart);
        renderCategoryChart(data.expenseCategoryChart);
        
    } catch (error) {
        showAlert('Failed to load dashboard data.');
    }
}

function updateNotifications(count) {
    const badge = document.getElementById('notificationCount');
    if (count > 0) {
        badge.textContent = count;
        badge.classList.remove('d-none');
    } else {
        badge.classList.add('d-none');
    }
}

function renderRecentTransactions(incomes, expenses) {
    const tbody = document.getElementById('recentTransactionsTable');
    if (!tbody) return;
    
    let all = [];
    incomes.forEach(i => all.push({ ...i, type: 'income', dateStr: i.incomeDate }));
    expenses.forEach(e => all.push({ ...e, type: 'expense', dateStr: e.expenseDate }));
    
    // Sort by date desc
    all.sort((a, b) => new Date(b.dateStr) - new Date(a.dateStr));
    all = all.slice(0, 6); // take top 6
    
    if (all.length === 0) {
        tbody.innerHTML = `<tr><td colspan="4" class="text-center text-muted">No recent transactions.</td></tr>`;
        return;
    }
    
    tbody.innerHTML = all.map(tx => `
        <tr>
            <td class="text-muted text-sm">${formatDate(tx.dateStr)}</td>
            <td class="fw-medium">${tx.title}</td>
            <td><span class="badge bg-light text-dark border">${tx.category}</span></td>
            <td class="text-end fw-bold ${tx.type === 'income' ? 'text-success' : 'text-danger'}">
                ${tx.type === 'income' ? '+' : '-'}${formatCurrency(tx.amount)}
            </td>
        </tr>
    `).join('');
}

function renderBudgetAlerts(budgets) {
    const container = document.getElementById('budgetAlertsList');
    if (!container) return;
    
    if (!budgets || budgets.length === 0) {
        container.innerHTML = `<p class="text-muted text-center py-3">No budgets configured for this month.</p>`;
        return;
    }
    
    let html = '';
    budgets.forEach(b => {
        let color = 'success';
        if (b.status === 'WARNING') color = 'warning';
        if (b.status === 'EXCEEDED') color = 'danger';
        
        html += `
            <div class="mb-3">
                <div class="d-flex justify-content-between mb-1 text-sm">
                    <span class="fw-medium">${b.category}</span>
                    <span class="text-muted">${formatCurrency(b.spentAmount)} / ${formatCurrency(b.limitAmount)}</span>
                </div>
                <div class="progress" style="height: 6px;">
                    <div class="progress-bar bg-${color}" role="progressbar" style="width: ${Math.min(b.usagePercent, 100)}%"></div>
                </div>
            </div>
        `;
    });
    container.innerHTML = html;
}

function renderCashFlowChart(incomeData, expenseData) {
    const ctx = document.getElementById('cashFlowChart');
    if (!ctx) return;
    
    // Process data to merge months properly - simplified for demo
    const labels = incomeData.map(d => `${d.month}/${d.year}`);
    const incMap = incomeData.map(d => d.amount);
    const expMap = expenseData.map(d => d.amount);

    if (cashFlowChartInstance) {
        cashFlowChartInstance.destroy();
    }

    cashFlowChartInstance = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: labels,
            datasets: [
                {
                    label: 'Income',
                    data: incMap,
                    backgroundColor: 'rgba(16, 185, 129, 0.8)',
                    borderRadius: 4
                },
                {
                    label: 'Expense',
                    data: expMap,
                    backgroundColor: 'rgba(239, 68, 68, 0.8)',
                    borderRadius: 4
                }
            ]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: { position: 'top' }
            },
            scales: {
                y: { beginAtZero: true, grid: { borderDash: [2, 4] } },
                x: { grid: { display: false } }
            }
        }
    });
}

function renderCategoryChart(catData) {
    const ctx = document.getElementById('expenseCategoryChart');
    if (!ctx) return;
    
    if (!catData || catData.length === 0) {
        return; // Empty state handling
    }

    const labels = catData.map(c => c.category);
    const data = catData.map(c => c.amount);

    if (categoryChartInstance) {
        categoryChartInstance.destroy();
    }

    categoryChartInstance = new Chart(ctx, {
        type: 'doughnut',
        data: {
            labels: labels,
            datasets: [{
                data: data,
                backgroundColor: [
                    '#4F46E5', '#10B981', '#F59E0B', '#EF4444', 
                    '#3B82F6', '#8B5CF6', '#EC4899', '#14B8A6'
                ],
                borderWidth: 0,
                hoverOffset: 4
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: { position: 'bottom' }
            },
            cutout: '75%'
        }
    });
}
