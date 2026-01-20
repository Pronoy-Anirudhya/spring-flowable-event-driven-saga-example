// Admin JavaScript for Flowable UI

document.addEventListener('DOMContentLoaded', function() {
    loadSystemJobs();
});

function loadSystemJobs() {
    fetch('/api/portal/admin/jobs')
        .then(response => response.json())
        .then(data => {
            renderJobsTable(data);
        })
        .catch(error => {
            console.error('Error loading system jobs:', error);
            showErrorAlert('Error loading system jobs');
        });
}

function renderJobsTable(jobs) {
    const tbody = document.querySelector('#jobsTable tbody');
    tbody.innerHTML = '';
    
    jobs.forEach(job => {
        // Determine job type based on available fields
        let jobType = 'Unknown';
        if (job.jobHandlerType) {
            if (job.jobHandlerType.includes('timer')) {
                jobType = 'Timer';
            } else if (job.jobHandlerType.includes('async')) {
                jobType = 'Async';
            } else if (job.jobHandlerType.includes('deadletter')) {
                jobType = 'Dead Letter';
            } else {
                jobType = job.jobHandlerType;
            }
        }
        
        // Determine status based on retries
        let status = 'Ready';
        let statusClass = 'status-active';
        if (job.retries === '0') {
            status = 'Failed';
            statusClass = 'status-error';
        }
        
        const row = document.createElement('tr');
        row.innerHTML = `
            <td>${job.id}</td>
            <td>${jobType}</td>
            <td>${job.processInstanceId || 'N/A'}</td>
            <td>${job.executionId || 'N/A'}</td>
            <td>${job.retries}</td>
            <td>${formatDateTime(job.createTime)}</td>
            <td>${formatDateTime(job.dueDate)}</td>
            <td><span class="status-badge ${statusClass}">${status}</span></td>
            <td>
                ${job.jobHandlerType && job.jobHandlerType.includes('deadletter') 
                  ? `<button class="btn btn-sm btn-warning me-1" onclick="moveJobBack('${job.id}')">Retry</button>` 
                  : '<span class="text-muted">N/A</span>'}
            </td>
        `;
        tbody.appendChild(row);
    });
}

function moveJobBack(jobId) {
    // Show confirmation modal
    document.getElementById('jobIdDisplay').textContent = jobId;
    document.getElementById('jobActionDisplay').textContent = 'Move Dead Letter Job Back to Queue';
    
    // Store the job ID for later use
    window.currentJobId = jobId;
    window.currentJobAction = 'moveBack';
    
    const modal = new bootstrap.Modal(document.getElementById('jobActionModal'));
    modal.show();
}

function confirmJobAction() {
    if (window.currentJobAction === 'moveBack') {
        fetch(`/api/portal/admin/jobs/${window.currentJobId}/move-back`, {
            method: 'POST'
        })
        .then(response => {
            if (response.ok) {
                // Close the modal
                const modalEl = document.getElementById('jobActionModal');
                const modal = bootstrap.Modal.getInstance(modalEl);
                modal.hide();
                
                // Reload jobs
                loadSystemJobs();
                
                showSuccessAlert('Job moved back successfully!');
            } else {
                throw new Error('Failed to move job back');
            }
        })
        .catch(error => {
            console.error('Error moving job back:', error);
            showErrorAlert('Error moving job back');
        });
    }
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

function showSuccessAlert(message) {
    // Create a temporary alert
    const alertDiv = document.createElement('div');
    alertDiv.className = 'alert alert-success';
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