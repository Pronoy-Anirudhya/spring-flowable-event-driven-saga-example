// Metrics JavaScript for Flowable UI

document.addEventListener('DOMContentLoaded', function() {
    loadDetailedSummaryMetrics();
    loadBottleneckMetrics();
    initializeCharts();
});

function loadDetailedSummaryMetrics() {
    fetch('/api/portal/metrics/summary')
        .then(response => response.json())
        .then(data => {
            document.getElementById('metricsActiveInstances').textContent = data.activeInstances;
            document.getElementById('metricsCompletedToday').textContent = data.completedToday;
            document.getElementById('metricsOpenTasks').textContent = data.openTasks;
        })
        .catch(error => {
            console.error('Error loading detailed summary metrics:', error);
            showErrorAlert('Error loading detailed summary metrics');
        });
}

function loadBottleneckMetrics() {
    fetch('/api/portal/metrics/bottlenecks')
        .then(response => response.json())
        .then(data => {
            const tbody = document.querySelector('#detailedBottleneckTable tbody');
            tbody.innerHTML = '';
            
            data.forEach(bottleneck => {
                // Determine performance indicator based on average duration
                let perfIndicator = 'Good';
                let indicatorClass = 'status-active';
                
                if (bottleneck.avgDurationInDays > 7) {
                    perfIndicator = 'Poor';
                    indicatorClass = 'status-error';
                } else if (bottleneck.avgDurationInDays > 3) {
                    perfIndicator = 'Fair';
                    indicatorClass = 'status-warning';
                }
                
                const row = document.createElement('tr');
                row.innerHTML = `
                    <td>${bottleneck.taskName}</td>
                    <td>${bottleneck.avgDurationInDays.toFixed(2)}</td>
                    <td>${bottleneck.executionCount}</td>
                    <td><span class="status-badge ${indicatorClass}">${perfIndicator}</span></td>
                `;
                tbody.appendChild(row);
            });
        })
        .catch(error => {
            console.error('Error loading bottleneck metrics:', error);
            showErrorAlert('Error loading bottleneck metrics');
        });
}

function initializeCharts() {
    // Sample chart - in a real implementation, this would use actual data from the API
    const ctx = document.getElementById('processDurationChart').getContext('2d');
    
    // This is a placeholder - in a real app, you'd fetch this data from the backend
    const chart = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: ['Process A', 'Process B', 'Process C', 'Process D'],
            datasets: [{
                label: 'Average Duration (days)',
                data: [2.5, 4.2, 1.8, 6.1],
                backgroundColor: [
                    'rgba(54, 162, 235, 0.2)',
                    'rgba(255, 99, 132, 0.2)',
                    'rgba(255, 206, 86, 0.2)',
                    'rgba(75, 192, 192, 0.2)'
                ],
                borderColor: [
                    'rgba(54, 162, 235, 1)',
                    'rgba(255, 99, 132, 1)',
                    'rgba(255, 206, 86, 1)',
                    'rgba(75, 192, 192, 1)'
                ],
                borderWidth: 1
            }]
        },
        options: {
            responsive: true,
            scales: {
                y: {
                    beginAtZero: true
                }
            }
        }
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