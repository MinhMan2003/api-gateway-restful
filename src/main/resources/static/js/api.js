// API Base URL
const API_BASE_URL = 'http://localhost:8080/api';

// API Client
const API = {
    // Products
    products: {
        getAll: () => fetch(`${API_BASE_URL}/products`).then(r => r.json()),
        getById: (id) => fetch(`${API_BASE_URL}/products/${id}`).then(r => r.json()),
        create: (data) => fetch(`${API_BASE_URL}/products`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        }).then(r => r.json()),
        update: (id, data) => fetch(`${API_BASE_URL}/products/${id}`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        }).then(r => r.json()),
        delete: (id) => fetch(`${API_BASE_URL}/products/${id}`, {
            method: 'DELETE'
        }).then(r => r.json()),
        uploadImage: (id, file) => {
            const formData = new FormData();
            formData.append('file', file);
            return fetch(`${API_BASE_URL}/products/${id}/upload-image`, {
                method: 'POST',
                body: formData
            }).then(r => r.json());
        },
        search: (keyword) => fetch(`${API_BASE_URL}/products/search?keyword=${keyword}`).then(r => r.json()),
        getByCategory: (category) => fetch(`${API_BASE_URL}/products/category/${category}`).then(r => r.json()),
        getByStatus: (status) => fetch(`${API_BASE_URL}/products/status/${status}`).then(r => r.json())
    },

    // Inventory
    inventory: {
        getAll: () => fetch(`${API_BASE_URL}/inventory`).then(r => r.json()),
        getByMachine: (machineId) => fetch(`${API_BASE_URL}/inventory/machine/${machineId}`).then(r => r.json()),
        getLowStock: () => fetch(`${API_BASE_URL}/inventory/low-stock`).then(r => r.json()),
        stockIn: (data) => fetch(`${API_BASE_URL}/inventory/stock-in`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        }).then(r => r.json()),
        getReport: (machineId) => fetch(`${API_BASE_URL}/inventory/machine/${machineId}/report`).then(r => r.json()),
        getHistory: (machineId) => fetch(`${API_BASE_URL}/inventory/machine/${machineId}/history`).then(r => r.json())
    },

    // Machines
    machines: {
        getAll: () => fetch(`${API_BASE_URL}/machines`).then(r => r.json()),
        getById: (id) => fetch(`${API_BASE_URL}/machines/${id}`).then(r => r.json()),
        create: (data) => fetch(`${API_BASE_URL}/machines`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        }).then(r => r.json()),
        update: (id, data) => fetch(`${API_BASE_URL}/machines/${id}`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        }).then(r => r.json()),
        updateStatus: (id, data) => fetch(`${API_BASE_URL}/machines/${id}/status`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        }).then(r => r.json()),
        getOnline: () => fetch(`${API_BASE_URL}/machines/online`).then(r => r.json()),
        getOffline: () => fetch(`${API_BASE_URL}/machines/offline`).then(r => r.json())
    },

    // Machine Slots
    slots: {
        getByMachine: (machineId) => fetch(`${API_BASE_URL}/machines/${machineId}/slots`).then(r => r.json()),
        create: (machineId, data) => fetch(`${API_BASE_URL}/machines/${machineId}/slots`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        }).then(r => r.json()),
        assignProduct: (machineId, slotCode, productId) => fetch(`${API_BASE_URL}/machines/${machineId}/slots/${slotCode}/assign-product/${productId}`, {
            method: 'PUT'
        }).then(r => r.json())
    },

    // Maintenance
    maintenance: {
        getByMachine: (machineId) => fetch(`${API_BASE_URL}/maintenance/machine/${machineId}`).then(r => r.json()),
        create: (machineId, data) => fetch(`${API_BASE_URL}/maintenance/machine/${machineId}`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        }).then(r => r.json())
    },

    // Orders
    orders: {
        getAll: () => fetch(`${API_BASE_URL}/orders`).then(r => r.json()),
        getById: (id) => fetch(`${API_BASE_URL}/orders/${id}`).then(r => r.json()),
        create: (data) => fetch(`${API_BASE_URL}/orders`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        }).then(r => r.json()),
        cancel: (id) => fetch(`${API_BASE_URL}/orders/${id}/cancel`, {
            method: 'PUT'
        }).then(r => r.json()),
        filter: (params) => {
            const query = new URLSearchParams(params).toString();
            return fetch(`${API_BASE_URL}/orders/filter?${query}`).then(r => r.json());
        },
        exportExcel: (params) => {
            const query = new URLSearchParams(params).toString();
            return fetch(`${API_BASE_URL}/orders/export/excel?${query}`).then(r => r.blob());
        },
        exportCSV: (params) => {
            const query = new URLSearchParams(params).toString();
            return fetch(`${API_BASE_URL}/orders/export/csv?${query}`).then(r => r.blob());
        }
    },

    // Payments
    payments: {
        createQR: (data) => fetch(`${API_BASE_URL}/payments/create-qr`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        }).then(r => r.json()),
        getStatus: (orderId) => fetch(`${API_BASE_URL}/payments/status/${orderId}`).then(r => r.json()),
        getTransactions: () => fetch(`${API_BASE_URL}/payments/transactions`).then(r => r.json())
    },

    // Dispense
    dispense: {
        dispense: (data) => fetch(`${API_BASE_URL}/dispense`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        }).then(r => r.json()),
        simulate: (orderId) => fetch(`${API_BASE_URL}/dispense/simulate/${orderId}`, {
            method: 'POST'
        }).then(r => r.json())
    },

    // Reports
    reports: {
        getRevenue: (period, startDate, endDate) => 
            fetch(`${API_BASE_URL}/reports/revenue?period=${period}&startDate=${startDate}&endDate=${endDate}`).then(r => r.json()),
        getTopProducts: (limit, startDate, endDate) => 
            fetch(`${API_BASE_URL}/reports/top-products?limit=${limit}&startDate=${startDate}&endDate=${endDate}`).then(r => r.json()),
        getMachineRevenue: (startDate, endDate) => 
            fetch(`${API_BASE_URL}/reports/machine-revenue?startDate=${startDate}&endDate=${endDate}`).then(r => r.json()),
        getOrderStatistics: (startDate, endDate) => 
            fetch(`${API_BASE_URL}/reports/order-statistics?startDate=${startDate}&endDate=${endDate}`).then(r => r.json()),
        getConversionRate: (startDate, endDate) => 
            fetch(`${API_BASE_URL}/reports/conversion-rate?startDate=${startDate}&endDate=${endDate}`).then(r => r.json()),
        getRevenueChart: (chartType, period, startDate, endDate) => 
            fetch(`${API_BASE_URL}/reports/revenue-chart?chartType=${chartType}&period=${period}&startDate=${startDate}&endDate=${endDate}`).then(r => r.json())
    },

    // Notifications
    notifications: {
        getAll: () => fetch(`${API_BASE_URL}/notifications`).then(r => r.json()),
        getUnread: () => fetch(`${API_BASE_URL}/notifications/unread`).then(r => r.json()),
        getUnreadCount: () => fetch(`${API_BASE_URL}/notifications/unread-count`).then(r => r.json()),
        markAsRead: (id) => fetch(`${API_BASE_URL}/notifications/${id}/read`, {
            method: 'PUT'
        }).then(r => r.json()),
        markAsResolved: (id, resolvedBy) => fetch(`${API_BASE_URL}/notifications/${id}/resolve?resolvedBy=${resolvedBy || ''}`, {
            method: 'PUT'
        }).then(r => r.json())
    },

    // System Logs
    logs: {
        getErrors: () => fetch(`${API_BASE_URL}/logs/errors`).then(r => r.json())
    }
};

// Helper function to format currency
function formatCurrency(amount) {
    return new Intl.NumberFormat('vi-VN', {
        style: 'currency',
        currency: 'VND'
    }).format(amount);
}

// Helper function to format date
function formatDate(dateString) {
    if (!dateString) return '-';
    const date = new Date(dateString);
    return new Intl.DateTimeFormat('vi-VN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
    }).format(date);
}

// Helper function to show notification
function showNotification(message, type = 'info') {
    // Simple notification implementation
    const notification = document.createElement('div');
    notification.className = `notification notification-${type}`;
    notification.textContent = message;
    notification.style.cssText = `
        position: fixed;
        top: 20px;
        right: 20px;
        background: white;
        padding: 1rem 1.5rem;
        border-radius: 0.5rem;
        box-shadow: 0 4px 12px rgba(0,0,0,0.15);
        z-index: 3000;
        animation: slideIn 0.3s;
    `;
    document.body.appendChild(notification);
    setTimeout(() => {
        notification.style.animation = 'slideOut 0.3s';
        setTimeout(() => notification.remove(), 300);
    }, 3000);
}


