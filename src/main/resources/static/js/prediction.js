document.addEventListener('DOMContentLoaded', () => {
    if (document.getElementById('predictionHistoryBody')) {
        
        // Init target year to current or next
        const now = new Date();
        const nextMonth = new Date(now.getFullYear(), now.getMonth() + 1, 1);
        document.getElementById('targetMonth').value = nextMonth.getMonth() + 1;
        document.getElementById('targetYear').value = nextMonth.getFullYear();
        
        loadHistory();
        
        document.getElementById('predictionForm').addEventListener('submit', async (e) => {
            e.preventDefault();
            await generatePrediction();
        });
        
        // Auto-generate when date inputs change
        document.getElementById('targetMonth').addEventListener('change', async () => {
            await generatePrediction();
        });
        document.getElementById('targetYear').addEventListener('change', async () => {
            await generatePrediction();
        });
    }
});

async function loadHistory() {
    try {
        const history = await apiCall('/prediction/history');
        renderHistoryTable(history);
    } catch (error) {
        showAlert('Failed to load prediction history');
    }
}

function renderHistoryTable(history) {
    const tbody = document.getElementById('predictionHistoryBody');
    if (history.length === 0) {
        tbody.innerHTML = `<tr><td colspan="6" class="text-center text-muted">No prediction history found.</td></tr>`;
        return;
    }
    
    const months = ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"];
    
    tbody.innerHTML = history.map(p => `
        <tr>
            <td class="fw-medium">${months[p.targetMonth - 1]} ${p.targetYear}</td>
            <td><span class="badge bg-light text-dark border">${p.algorithmUsed}</span></td>
            <td class="text-end fw-bold text-success">${formatCurrency(p.predictedIncome)}</td>
            <td class="text-end fw-bold text-danger">${formatCurrency(p.predictedExpense)}</td>
            <td class="text-end fw-bold text-primary">${formatCurrency(p.predictedSavings)}</td>
            <td class="text-center"><span class="badge ${p.confidenceScore >= 80 ? 'bg-success' : 'bg-warning'}">${p.confidenceScore}%</span></td>
        </tr>
    `).join('');
}

async function generatePrediction() {
    const month = document.getElementById('targetMonth').value;
    const year = document.getElementById('targetYear').value;
    
    const btn = document.getElementById('generateBtn');
    btn.disabled = true;
    btn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span>Predicting...';
    
    try {
        const result = await apiCall(`/prediction/generate?targetMonth=${month}&targetYear=${year}`, 'POST');
        
        // Show result card
        const card = document.getElementById('predictionResultCard');
        card.classList.remove('d-none');
        
        const months = ["January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"];
        document.getElementById('resultTitle').textContent = `Forecast for ${months[result.targetMonth - 1]} ${result.targetYear}`;
        
        document.getElementById('predIncome').textContent = formatCurrency(result.predictedIncome);
        document.getElementById('predExpense').textContent = formatCurrency(result.predictedExpense);
        document.getElementById('predSavings').textContent = formatCurrency(result.predictedSavings);
        
        document.getElementById('algorithmUsed').textContent = `Algorithm: ${result.algorithmUsed}`;
        
        const badge = document.getElementById('confidenceBadge');
        badge.textContent = `${result.confidenceScore}% Confidence`;
        badge.className = `badge ${result.confidenceScore >= 80 ? 'bg-success' : 'bg-warning'}`;
        
        loadHistory();
        
    } catch (error) {
        showAlert(error.message);
    } finally {
        btn.disabled = false;
        btn.innerHTML = 'Predict Now';
    }
}
