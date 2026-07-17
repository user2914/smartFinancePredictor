document.addEventListener('DOMContentLoaded', () => {
    if (document.getElementById('incomeTableBody')) {
        loadIncomes();
        
        // Form submission
        document.getElementById('incomeForm').addEventListener('submit', async (e) => {
            e.preventDefault();
            await saveIncome();
        });
        
        // Filter
        document.getElementById('filterBtn').addEventListener('click', () => {
            loadIncomes(0);
        });
    }
});

let currentIncomePage = 0;
let incomeModalInstance = null;

async function loadIncomes(page = 0) {
    currentIncomePage = page;
    const category = document.getElementById('categoryFilter').value;
    const search = document.getElementById('searchInput').value;
    
    let url = `/income?page=${page}&size=10`;
    if (search) url = `/income/search?title=${search}&page=${page}&size=10`;
    else if (category) url = `/income/filter/category?category=${category}&page=${page}&size=10`;
    
    try {
        const data = await apiCall(url);
        renderIncomeTable(data.content);
        renderIncomePagination(data);
    } catch (error) {
        showAlert('Failed to load income data');
    }
}

function renderIncomeTable(incomes) {
    const tbody = document.getElementById('incomeTableBody');
    
    if (incomes.length === 0) {
        tbody.innerHTML = `<tr><td colspan="5" class="text-center text-muted">No income records found.</td></tr>`;
        return;
    }
    
    tbody.innerHTML = incomes.map(i => `
        <tr>
            <td>${formatDate(i.incomeDate)}</td>
            <td class="fw-medium">${i.title}</td>
            <td><span class="badge bg-light text-dark border">${i.category}</span></td>
            <td class="text-end fw-bold text-success">+${formatCurrency(i.amount)}</td>
            <td class="text-center">
                <button class="btn btn-sm btn-outline-primary rounded-circle me-1" onclick="editIncome(${i.id})"><i class="fa-solid fa-pen"></i></button>
                <button class="btn btn-sm btn-outline-danger rounded-circle" onclick="deleteIncome(${i.id})"><i class="fa-solid fa-trash"></i></button>
            </td>
        </tr>
    `).join('');
}

function renderIncomePagination(pageData) {
    const pag = document.getElementById('pagination');
    let html = '';
    
    if (pageData.totalPages > 1) {
        // Prev
        html += `<li class="page-item ${pageData.first ? 'disabled' : ''}">
                    <a class="page-link" href="#" onclick="loadIncomes(${currentIncomePage - 1})">Previous</a>
                 </li>`;
        
        for (let i = 0; i < pageData.totalPages; i++) {
            html += `<li class="page-item ${i === currentIncomePage ? 'active' : ''}">
                        <a class="page-link" href="#" onclick="loadIncomes(${i})">${i + 1}</a>
                     </li>`;
        }
        
        // Next
        html += `<li class="page-item ${pageData.last ? 'disabled' : ''}">
                    <a class="page-link" href="#" onclick="loadIncomes(${currentIncomePage + 1})">Next</a>
                 </li>`;
    }
    pag.innerHTML = html;
}

function resetIncomeForm() {
    document.getElementById('incomeId').value = '';
    document.getElementById('incomeForm').reset();
    document.getElementById('modalTitle').textContent = 'Add Income';
}

async function saveIncome() {
    const id = document.getElementById('incomeId').value;
    const payload = {
        title: document.getElementById('title').value,
        amount: parseFloat(document.getElementById('amount').value),
        incomeDate: document.getElementById('incomeDate').value,
        category: document.getElementById('category').value,
        description: document.getElementById('description').value
    };
    
    try {
        const btn = document.getElementById('saveIncomeBtn');
        btn.disabled = true;
        btn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span>Saving...';
        
        if (id) {
            await apiCall(`/income/${id}`, 'PUT', payload);
            showAlert('Income updated successfully', 'success');
        } else {
            await apiCall(`/income`, 'POST', payload);
            showAlert('Income added successfully', 'success');
        }
        
        // Close modal
        if (!incomeModalInstance) {
            incomeModalInstance = bootstrap.Modal.getInstance(document.getElementById('incomeModal'));
        }
        incomeModalInstance.hide();
        
        loadIncomes(currentIncomePage);
    } catch (error) {
        showAlert(error.message);
    } finally {
        const btn = document.getElementById('saveIncomeBtn');
        btn.disabled = false;
        btn.innerHTML = 'Save Income';
    }
}

async function editIncome(id) {
    try {
        const income = await apiCall(`/income/${id}`);
        
        document.getElementById('incomeId').value = income.id;
        document.getElementById('title').value = income.title;
        document.getElementById('amount').value = income.amount;
        document.getElementById('incomeDate').value = income.incomeDate;
        document.getElementById('category').value = income.category;
        document.getElementById('description').value = income.description;
        
        document.getElementById('modalTitle').textContent = 'Edit Income';
        
        if (!incomeModalInstance) {
            incomeModalInstance = new bootstrap.Modal(document.getElementById('incomeModal'));
        }
        incomeModalInstance.show();
    } catch (error) {
        showAlert('Failed to load income details');
    }
}

async function deleteIncome(id) {
    if (confirm('Are you sure you want to delete this income record?')) {
        try {
            await apiCall(`/income/${id}`, 'DELETE');
            showAlert('Income deleted', 'success');
            loadIncomes(currentIncomePage);
        } catch (error) {
            showAlert('Failed to delete income');
        }
    }
}
