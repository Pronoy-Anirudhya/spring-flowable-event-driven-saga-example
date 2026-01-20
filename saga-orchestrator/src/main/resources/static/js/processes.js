// Processes JavaScript for Flowable UI

let processCurrentPage = 0;
const processPageSize = 10;

document.addEventListener('DOMContentLoaded', function() {
    loadProcessInstances(processCurrentPage, processPageSize);
});

function loadProcessInstances(page = 0, size = 10) {
    // For now, we'll use a search API to get process instances
    // In a real implementation, we'd have a dedicated endpoint for this
    const searchPayload = {
        page: page,
        size: size
    };
    
    fetch('/api/portal/search', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify(searchPayload)
    })
    .then(response => response.json())
    .then(data => {
        renderProcessInstancesTable(data);
        renderProcessPagination(page, size);
    })
    .catch(error => {
        console.error('Error loading process instances:', error);
        showErrorAlert('Error loading process instances');
    });
}

function renderProcessInstancesTable(processes) {
    const tbody = document.querySelector('#processInstancesTable tbody');
    tbody.innerHTML = '';
    
    processes.forEach(process => {
        const status = process.ended ? 'Completed' : 'Active';
        const statusClass = process.ended ? 'status-completed' : 'status-active';
        
        const row = document.createElement('tr');
        row.innerHTML = `
            <td>${process.id}</td>
            <td>${process.name || 'N/A'}</td>
            <td>${process.businessKey || 'N/A'}</td>
            <td>${process.processDefinitionKey || 'N/A'}</td>
            <td>${formatDateTime(process.startTime)}</td>
            <td><span class="status-badge ${statusClass}">${status}</span></td>
        `;
        tbody.appendChild(row);
    });
}

function renderProcessPagination(page, size) {
    // Simple pagination
    const pagination = document.getElementById('processPagination');
    pagination.innerHTML = '';
    
    // Previous button
    const prevLi = document.createElement('li');
    prevLi.className = `page-item ${page === 0 ? 'disabled' : ''}`;
    prevLi.innerHTML = `<a class="page-link" href="#" onclick="changeProcessPage(${Math.max(0, page - 1)}, ${size})">Previous</a>`;
    pagination.appendChild(prevLi);
    
    // Current page indicator
    const currentLi = document.createElement('li');
    currentLi.className = 'page-item active';
    currentLi.innerHTML = `<a class="page-link" href="#">${page + 1}</a>`;
    pagination.appendChild(currentLi);
    
    // Next button
    const nextLi = document.createElement('li');
    nextLi.className = 'page-item';
    nextLi.innerHTML = `<a class="page-link" href="#" onclick="changeProcessPage(${page + 1}, ${size})">Next</a>`;
    pagination.appendChild(nextLi);
}

function changeProcessPage(page, size) {
    loadProcessInstances(page, size);
}

function formatDateTime(dateString) {
    if (!dateString) return 'N/A';
    const date = new Date(dateString);
    return date.toLocaleString();
}

function showErrorAlert(message) {
    // Create a temporary alert
    const alertDiv = document.createElement('div');
    alertDiv.className = 'alert alert-danger';
    alertDiv.textContent = message;
    alertDiv.style.position = 'fixed';
    alertDiv.style.top = '20px';
    alertDiv.style.right = '20px';
    alertDiv.style.zIndex = '9999';
    
    document.body.appendChild(alertDiv);
    
    setTimeout(() => {
        document.body.removeChild(alertDiv);
    }, 5000);
}