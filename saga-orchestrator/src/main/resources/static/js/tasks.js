// Tasks JavaScript for Flowable UI

let currentPage = 0;
const pageSize = 10;

document.addEventListener('DOMContentLoaded', function() {
    loadUserTasks(currentPage, pageSize);
});

function loadUserTasks(page = 0, size = 10) {
    fetch(`/api/portal/tasks?page=${page}&size=${size}`)
        .then(response => response.json())
        .then(data => {
            renderTasksTable(data);
            renderPagination(page, size);
        })
        .catch(error => {
            console.error('Error loading user tasks:', error);
            showErrorAlert('Error loading user tasks');
        });
}

function renderTasksTable(tasks) {
    const tbody = document.querySelector('#tasksTable tbody');
    tbody.innerHTML = '';
    
    tasks.forEach(task => {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td>${task.id}</td>
            <td>${task.name || 'N/A'}</td>
            <td>${task.description || 'N/A'}</td>
            <td>${task.assignee || 'Unassigned'}</td>
            <td>${formatDateTime(task.createTime)}</td>
            <td>${formatDateTime(task.dueDate)}</td>
            <td>
                <button class="btn btn-sm btn-primary me-1" onclick="viewTaskForm('${task.id}')">Form</button>
                <button class="btn btn-sm btn-success" onclick="completeTask('${task.id}')">Complete</button>
            </td>
        `;
        tbody.appendChild(row);
    });
}

function renderPagination(page, size) {
    // Simple pagination - in a real app you'd calculate total pages from API
    const pagination = document.getElementById('taskPagination');
    pagination.innerHTML = '';
    
    // Previous button
    const prevLi = document.createElement('li');
    prevLi.className = `page-item ${page === 0 ? 'disabled' : ''}`;
    prevLi.innerHTML = `<a class="page-link" href="#" onclick="changePage(${Math.max(0, page - 1)}, ${size})">Previous</a>`;
    pagination.appendChild(prevLi);
    
    // Current page indicator
    const currentLi = document.createElement('li');
    currentLi.className = 'page-item active';
    currentLi.innerHTML = `<a class="page-link" href="#">${page + 1}</a>`;
    pagination.appendChild(currentLi);
    
    // Next button
    const nextLi = document.createElement('li');
    nextLi.className = 'page-item';
    nextLi.innerHTML = `<a class="page-link" href="#" onclick="changePage(${page + 1}, ${size})">Next</a>`;
    pagination.appendChild(nextLi);
}

function changePage(page, size) {
    loadUserTasks(page, size);
}

function formatDateTime(dateString) {
    if (!dateString) return 'N/A';
    const date = new Date(dateString);
    return date.toLocaleString();
}

function viewTaskForm(taskId) {
    fetch(`/api/portal/tasks/${taskId}/form`)
        .then(response => response.json())
        .then(data => {
            // In a real app, this would render the task form
            alert(`Task form would be displayed for task: ${taskId}`);
        })
        .catch(error => {
            console.error('Error loading task form:', error);
            showErrorAlert('Error loading task form');
        });
}

function completeTask(taskId) {
    document.getElementById('taskIdInput').value = taskId;
    // Load form fields for this task
    loadTaskFormForCompletion(taskId);
    
    // Show the modal
    const modal = new bootstrap.Modal(document.getElementById('taskCompletionModal'));
    modal.show();
}

function loadTaskFormForCompletion(taskId) {
    fetch(`/api/portal/tasks/${taskId}/form`)
        .then(response => response.json())
        .then(data => {
            const container = document.getElementById('formFieldsContainer');
            container.innerHTML = '';
            
            if (data.formProperties && data.formProperties.length > 0) {
                data.formProperties.forEach(prop => {
                    const div = document.createElement('div');
                    div.className = 'mb-3';
                    
                    if (prop.type === 'string' || prop.type === 'long') {
                        div.innerHTML = `
                            <label for="field_${prop.id}" class="form-label">${prop.name || prop.id}</label>
                            <input type="text" class="form-control" id="field_${prop.id}" 
                                   placeholder="${prop.name || prop.id}" value="${prop.value || ''}">
                        `;
                    } else if (prop.type === 'boolean') {
                        div.innerHTML = `
                            <div class="form-check">
                                <input class="form-check-input" type="checkbox" id="field_${prop.id}" 
                                       ${prop.value === 'true' ? 'checked' : ''}>
                                <label class="form-check-label" for="field_${prop.id}">
                                    ${prop.name || prop.id}
                                </label>
                            </div>
                        `;
                    } else {
                        div.innerHTML = `
                            <label for="field_${prop.id}" class="form-label">${prop.name || prop.id}</label>
                            <input type="text" class="form-control" id="field_${prop.id}" 
                                   placeholder="${prop.name || prop.id}" value="${prop.value || ''}">
                        `;
                    }
                    
                    container.appendChild(div);
                });
            } else {
                container.innerHTML = '<p>No form fields required for this task.</p>';
            }
        })
        .catch(error => {
            console.error('Error loading task form for completion:', error);
            const container = document.getElementById('formFieldsContainer');
            container.innerHTML = '<p>Error loading form fields.</p>';
        });
}

function submitTaskCompletion() {
    const taskId = document.getElementById('taskIdInput').value;
    const formContainer = document.getElementById('formFieldsContainer');
    
    // Collect form data
    const formData = {};
    const inputs = formContainer.querySelectorAll('input');
    
    inputs.forEach(input => {
        if (input.type === 'checkbox') {
            formData[input.id.replace('field_', '')] = input.checked;
        } else {
            formData[input.id.replace('field_', '')] = input.value;
        }
    });
    
    // Submit the completion request
    fetch(`/api/portal/tasks/${taskId}/complete`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify(formData)
    })
    .then(response => {
        if (response.ok) {
            // Close the modal
            const modalEl = document.getElementById('taskCompletionModal');
            const modal = bootstrap.Modal.getInstance(modalEl);
            modal.hide();
            
            // Reload tasks
            loadUserTasks(currentPage, pageSize);
            
            showSuccessAlert('Task completed successfully!');
        } else {
            throw new Error('Failed to complete task');
        }
    })
    .catch(error => {
        console.error('Error completing task:', error);
        showErrorAlert('Error completing task');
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