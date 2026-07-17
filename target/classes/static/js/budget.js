document.addEventListener('DOMContentLoaded', () => {
    if (document.getElementById('allBudgetsTableBody')) {
        loadBudgets();
        
        // Form submission
        document.getElementById('budgetForm').addEventListener('submit', async (e) => {
            e.preventDefault();
            await saveBudget();
        });
    }
});

let budgetModalInstance = null;

async function loadBudgets() {
    try {
        const [currentBudgets, allBudgets] = await Promise.all([
            apiCall('/budget/current'),
            apiCall('/budget')
        ]);
        
        renderCurrentBudgets(currentBudgets);
        renderAllBudgetsTable(allBudgets);
    } catch (error) {
        showAlert('Failed to load budget data');
    }
}

function renderCurrentBudgets(budgets) {
    const container = document.getElementById('budgetCardsContainer');
    
    if (budgets.length === 0) {
        container.innerHTML = `<div class="col-12"><p class="text-muted text-center py-5">No budgets configured for this month.</p></div>`;
        return;
    }
    
    container.innerHTML = budgets.map(b => {
        let color = 'success';
        let icon = 'fa-check-circle';
        
        if (b.status === 'WARNING') { color = 'warning'; icon = 'fa-exclamation-triangle'; }
        if (b.status === 'EXCEEDED') { color = 'danger'; icon = 'fa-times-circle'; }
        
        const usage = Math.min(b.usagePercent, 100);
        
        return `
        <div class="col-md-6 col-xl-4">
            <div class="card border-0 shadow-sm rounded-4 h-100">
                <div class="card-body p-4">
                    <div class="d-flex justify-content-between align-items-center mb-3">
                        <h5 class="fw-bold mb-0">${b.category}</h5>
                        <i class="fa-solid ${icon} text-${color} fs-5"></i>
                    </div>
                    <div class="d-flex justify-content-between text-sm mb-2">
                        <span class="text-muted">Spent: ${formatCurrency(b.spentAmount)}</span>
                        <span class="fw-medium">Limit: ${formatCurrency(b.limitAmount)}</span>
                    </div>
                    <div class="progress mb-3" style="height: 8px;">
                        <div class="progress-bar bg-${color}" role="progressbar" style="width: ${usage}%"></div>
                    </div>
                    <p class="text-muted mb-0 text-sm">
                        ${b.status === 'EXCEEDED' ? 'Over budget by ' + formatCurrency(Math.abs(b.remainingAmount)) : formatCurrency(b.remainingAmount) + ' remaining'}
                    </p>
                </div>
            </div>
        </div>
        `;
    }).join('');
}

function renderAllBudgetsTable(budgets) {
    const tbody = document.getElementById('allBudgetsTableBody');
    
    if (budgets.length === 0) {
        tbody.innerHTML = `<tr><td colspan="7" class="text-center text-muted">No budget history found.</td></tr>`;
        return;
    }
    
    // Sort by year desc, month desc
    budgets.sort((a, b) => {
        if(a.year !== b.year) return b.year - a.year;
        return b.month - a.month;
    });
    
    const months = ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"];
    
    tbody.innerHTML = budgets.map(b => {
        let statusBadge = `<span class="badge bg-success">ACTIVE</span>`;
        if(b.status === 'WARNING') statusBadge = `<span class="badge bg-warning text-dark">WARNING</span>`;
        if(b.status === 'EXCEEDED') statusBadge = `<span class="badge bg-danger">EXCEEDED</span>`;
        
        return `
        <tr>
            <td class="fw-medium">${months[b.month - 1]} ${b.year}</td>
            <td><span class="badge bg-light text-dark border">${b.category}</span></td>
            <td class="fw-bold">${formatCurrency(b.limitAmount)}</td>
            <td class="${b.status === 'EXCEEDED' ? 'text-danger fw-bold' : ''}">${formatCurrency(b.spentAmount)}</td>
            <td>${formatCurrency(b.remainingAmount)}</td>
            <td>${statusBadge}</td>
            <td class="text-center">
                <button class="btn btn-sm btn-outline-primary rounded-circle me-1" onclick="editBudget(${b.id})"><i class="fa-solid fa-pen"></i></button>
                <button class="btn btn-sm btn-outline-danger rounded-circle" onclick="deleteBudget(${b.id})"><i class="fa-solid fa-trash"></i></button>
            </td>
        </tr>
        `;
    }).join('');
}

function resetBudgetForm() {
    document.getElementById('budgetId').value = '';
    document.getElementById('budgetForm').reset();
    
    // Set current month/year as default
    const now = new Date();
    document.getElementById('month').value = now.getMonth() + 1;
    document.getElementById('year').value = now.getFullYear();
    
    document.getElementById('modalTitle').textContent = 'Set Budget';
}

async function saveBudget() {
    const id = document.getElementById('budgetId').value;
    const payload = {
        category: document.getElementById('category').value,
        limitAmount: parseFloat(document.getElementById('limitAmount').value),
        month: parseInt(document.getElementById('month').value),
        year: parseInt(document.getElementById('year').value)
    };
    
    try {
        const btn = document.getElementById('saveBudgetBtn');
        btn.disabled = true;
        btn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span>Saving...';
        
        if (id) {
            await apiCall(`/budget/${id}`, 'PUT', payload);
            showAlert('Budget updated successfully', 'success');
        } else {
            await apiCall(`/budget`, 'POST', payload);
            showAlert('Budget added successfully', 'success');
        }
        
        if (!budgetModalInstance) {
            budgetModalInstance = bootstrap.Modal.getInstance(document.getElementById('budgetModal'));
        }
        budgetModalInstance.hide();
        
        loadBudgets();
    } catch (error) {
        let msg = error.message;
        if (typeof error === 'object' && !error.message) {
            msg = Object.values(error).join('<br>');
        }
        showAlert(msg);
    } finally {
        const btn = document.getElementById('saveBudgetBtn');
        btn.disabled = false;
        btn.innerHTML = 'Save Budget';
    }
}

async function editBudget(id) {
    try {
        // Fetch all budgets and find the one to edit (since no single budget endpoint)
        const allBudgets = await apiCall('/budget');
        const budget = allBudgets.find(b => b.id === id);
        
        if(!budget) throw new Error('Budget not found');
        
        document.getElementById('budgetId').value = budget.id;
        document.getElementById('category').value = budget.category;
        document.getElementById('limitAmount').value = budget.limitAmount;
        document.getElementById('month').value = budget.month;
        document.getElementById('year').value = budget.year;
        
        document.getElementById('modalTitle').textContent = 'Edit Budget';
        
        if (!budgetModalInstance) {
            budgetModalInstance = new bootstrap.Modal(document.getElementById('budgetModal'));
        }
        budgetModalInstance.show();
    } catch (error) {
        showAlert('Failed to load budget details');
    }
}

async function deleteBudget(id) {
    if (confirm('Are you sure you want to delete this budget?')) {
        try {
            await apiCall(`/budget/${id}`, 'DELETE');
            showAlert('Budget deleted', 'success');
            loadBudgets();
        } catch (error) {
            showAlert('Failed to delete budget');
        }
    }
}
