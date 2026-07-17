'use strict';

document.addEventListener('DOMContentLoaded', () => {
    if (!document.getElementById('reportHistoryBody')) return;

    // Default month/year
    const now = new Date();
    document.getElementById('reportMonth').value = now.getMonth() + 1;
    document.getElementById('reportYear').value  = now.getFullYear();

    loadReportHistory();

    document.getElementById('reportForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        await downloadReport();
    });
});

async function loadReportHistory() {
    try {
        const history = await apiCall('/reports/history');
        renderReportHistory(history);
    } catch (_) {
        showAlert('Could not load report history.');
    }
}

function renderReportHistory(reports) {
    const tbody = document.getElementById('reportHistoryBody');

    if (!reports || reports.length === 0) {
        tbody.innerHTML = `<tr>
            <td colspan="4" class="text-center text-muted py-4">
                <i class="fa-solid fa-folder-open me-2"></i>No reports generated yet.
            </td>
        </tr>`;
        return;
    }

    const months = ["Jan","Feb","Mar","Apr","May","Jun",
                    "Jul","Aug","Sep","Oct","Nov","Dec"];

    tbody.innerHTML = reports.map(r => `
        <tr>
            <td class="fw-medium">${months[r.month - 1]} ${r.year}</td>
            <td><span class="badge bg-light text-dark border">${r.reportType}</span></td>
            <td class="text-muted">${new Date(r.generatedAt).toLocaleString()}</td>
            <td class="text-center">
                <button class="btn btn-sm btn-outline-danger rounded-pill px-3"
                        onclick="reDownload(${r.month}, ${r.year})">
                    <i class="fa-solid fa-download me-1"></i>Download
                </button>
            </td>
        </tr>
    `).join('');
}

async function downloadReport() {
    const month = document.getElementById('reportMonth').value;
    const year  = document.getElementById('reportYear').value;

    const btn = document.getElementById('downloadBtn');
    btn.disabled = true;
    btn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span>Generating…';

    try {
        const token = localStorage.getItem('token');
        const response = await fetch(`/api/reports/monthly?month=${month}&year=${year}`, {
            method: 'GET',
            headers: { 'Authorization': `Bearer ${token}` }
        });

        if (!response.ok) {
            const err = await response.json();
            throw new Error(err.message || 'Failed to generate report');
        }

        const blob    = await response.blob();
        const url     = window.URL.createObjectURL(blob);
        const anchor  = document.createElement('a');
        anchor.href     = url;
        anchor.download = `SFP_Report_${month}_${year}.pdf`;
        document.body.appendChild(anchor);
        anchor.click();
        document.body.removeChild(anchor);
        window.URL.revokeObjectURL(url);

        showAlert('Report downloaded successfully!', 'success');
        loadReportHistory();

    } catch (err) {
        showAlert(err.message || 'Could not download report.');
    } finally {
        btn.disabled = false;
        btn.innerHTML = '<i class="fa-solid fa-download me-2"></i>Download PDF';
    }
}

function reDownload(month, year) {
    document.getElementById('reportMonth').value = month;
    document.getElementById('reportYear').value  = year;
    downloadReport();
}
