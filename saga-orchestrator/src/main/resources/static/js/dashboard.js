// Dashboard JavaScript for Flowable Metrics

document.addEventListener('DOMContentLoaded', function() {
    loadSummaryMetrics();
    loadProcessDefinitions();
    loadBottleneckMetrics();
});

function loadSummaryMetrics() {
    fetch('/api/portal/metrics/summary')
        .then(response => response.json())
        .then(data => {
            document.getElementById('activeInstances').textContent = data.activeInstances;
            document.getElementById('completedToday').textContent = data.completedToday;
            document.getElementById('openTasks').textContent = data.openTasks;
        })
        .catch(error => {
            console.error('Error loading summary metrics:', error);
            showErrorAlert('Error loading summary metrics');
        });
}

function loadProcessDefinitions() {
    fetch('/api/portal/process-definitions')
        .then(response => response.json())
        .then(data => {
            const tbody = document.querySelector('#processDefinitionsTable tbody');
            tbody.innerHTML = '';
            
            data.forEach(def => {
                const row = document.createElement('tr');
                row.innerHTML = `
                    <td>${def.id}</td>
                    <td>${def.name || 'N/A'}</td>
                    <td>${def.key}</td>
                    <td>${def.version}</td>
                    <td>${def.category || 'N/A'}</td>
                `;
                tbody.appendChild(row);
            });
        })
        .catch(error => {
            console.error('Error loading process definitions:', error);
            showErrorAlert('Error loading process definitions');
        });
}

function loadBottleneckMetrics() {
    fetch('/api/portal/metrics/bottlenecks')
        .then(response => response.json())
        .then(data => {
            const tbody = document.querySelector('#bottleneckTable tbody');
            tbody.innerHTML = '';
            
            data.forEach(bottleneck => {
                const row = document.createElement('tr');
                row.innerHTML = `
                    <td>${bottleneck.taskName}</td>
                    <td>${bottleneck.avgDurationInDays.toFixed(2)}</td>
                    <td>${bottleneck.executionCount}</td>
                `;
                tbody.appendChild(row);
            });
        })
        .catch(error => {
            console.error('Error loading bottleneck metrics:', error);
            showErrorAlert('Error loading bottleneck metrics');
        });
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