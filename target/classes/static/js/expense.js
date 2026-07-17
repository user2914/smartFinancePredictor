document.addEventListener('DOMContentLoaded', () => {
    if (document.getElementById('expenseTableBody')) {
        loadExpenses();
        
        // Form submission
        document.getElementById('expenseForm').addEventListener('submit', async (e) => {
            e.preventDefault();
            await saveExpense();
        });
        
        // Filter
        document.getElementById('filterBtn').addEventListener('click', () => {
            loadExpenses(0);
        });
    }
});

let currentExpensePage = 0;
let expenseModalInstance = null;

async function loadExpenses(page = 0) {
    currentExpensePage = page;
    const category = document.getElementById('categoryFilter').value;
    const search = document.getElementById('searchInput').value;
    
    let url = `/expense?page=${page}&size=10`;
    if (search) url = `/expense/search?title=${search}&page=${page}&size=10`;
    else if (category) url = `/expense/filter/category?category=${category}&page=${page}&size=10`;
    
    try {
        const data = await apiCall(url);
        renderExpenseTable(data.content);
        renderExpensePagination(data);
    } catch (error) {
        showAlert('Failed to load expense data');
    }
}

function renderExpenseTable(expenses) {
    const tbody = document.getElementById('expenseTableBody');
    
    if (expenses.length === 0) {
        tbody.innerHTML = `<tr><td colspan="5" class="text-center text-muted">No expense records found.</td></tr>`;
        return;
    }
    
    tbody.innerHTML = expenses.map(i => `
        <tr>
            <td>${formatDate(i.expenseDate)}</td>
            <td class="fw-medium">${i.title}</td>
            <td><span class="badge bg-light text-dark border">${i.category}</span></td>
            <td class="text-end fw-bold text-danger">-${formatCurrency(i.amount)}</td>
            <td class="text-center">
                <button class="btn btn-sm btn-outline-primary rounded-circle me-1" onclick="editExpense(${i.id})"><i class="fa-solid fa-pen"></i></button>
                <button class="btn btn-sm btn-outline-danger rounded-circle" onclick="deleteExpense(${i.id})"><i class="fa-solid fa-trash"></i></button>
            </td>
        </tr>
    `).join('');
}

function renderExpensePagination(pageData) {
    const pag = document.getElementById('pagination');
    let html = '';
    
    if (pageData.totalPages > 1) {
        // Prev
        html += `<li class="page-item ${pageData.first ? 'disabled' : ''}">
                    <a class="page-link" href="#" onclick="loadExpenses(${currentExpensePage - 1})">Previous</a>
                 </li>`;
        
        for (let i = 0; i < pageData.totalPages; i++) {
            html += `<li class="page-item ${i === currentExpensePage ? 'active' : ''}">
                        <a class="page-link" href="#" onclick="loadExpenses(${i})">${i + 1}</a>
                     </li>`;
        }
        
        // Next
        html += `<li class="page-item ${pageData.last ? 'disabled' : ''}">
                    <a class="page-link" href="#" onclick="loadExpenses(${currentExpensePage + 1})">Next</a>
                 </li>`;
    }
    pag.innerHTML = html;
}

function resetExpenseForm() {
    document.getElementById('expenseId').value = '';
    document.getElementById('expenseForm').reset();
    document.getElementById('modalTitle').textContent = 'Add Expense';
}

async function saveExpense() {
    const id = document.getElementById('expenseId').value;
    const payload = {
        title: document.getElementById('title').value,
        amount: parseFloat(document.getElementById('amount').value),
        expenseDate: document.getElementById('expenseDate').value,
        category: document.getElementById('category').value,
        description: document.getElementById('description').value
    };
    
    try {
        const btn = document.getElementById('saveExpenseBtn');
        btn.disabled = true;
        btn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span>Saving...';
        
        if (id) {
            await apiCall(`/expense/${id}`, 'PUT', payload);
            showAlert('Expense updated successfully', 'success');
        } else {
            await apiCall(`/expense`, 'POST', payload);
            showAlert('Expense added successfully', 'success');
        }
        
        if (!expenseModalInstance) {
            expenseModalInstance = bootstrap.Modal.getInstance(document.getElementById('expenseModal'));
        }
        expenseModalInstance.hide();
        
        loadExpenses(currentExpensePage);
    } catch (error) {
        let msg = error.message;
        if (typeof error === 'object' && !error.message) {
            msg = Object.values(error).join('<br>');
        }
        showAlert(msg);
    } finally {
        const btn = document.getElementById('saveExpenseBtn');
        btn.disabled = false;
        btn.innerHTML = 'Save Expense';
    }
}

async function editExpense(id) {
    try {
        const expense = await apiCall(`/expense/${id}`);
        
        document.getElementById('expenseId').value = expense.id;
        document.getElementById('title').value = expense.title;
        document.getElementById('amount').value = expense.amount;
        document.getElementById('expenseDate').value = expense.expenseDate;
        document.getElementById('category').value = expense.category;
        document.getElementById('description').value = expense.description;
        
        document.getElementById('modalTitle').textContent = 'Edit Expense';
        
        if (!expenseModalInstance) {
            expenseModalInstance = new bootstrap.Modal(document.getElementById('expenseModal'));
        }
        expenseModalInstance.show();
    } catch (error) {
        showAlert('Failed to load expense details');
    }
}

async function deleteExpense(id) {
    if (confirm('Are you sure you want to delete this expense record?')) {
        try {
            await apiCall(`/expense/${id}`, 'DELETE');
            showAlert('Expense deleted', 'success');
            loadExpenses(currentExpensePage);
        } catch (error) {
            showAlert('Failed to delete expense');
        }
    }
}
