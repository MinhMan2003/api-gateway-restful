// App initialization
document.addEventListener('DOMContentLoaded', () => {
    initializeApp();
});

function initializeApp() {
    setupNavigation();
    loadDashboard();
    loadUnreadNotificationCount();
    
    // Set default dates for reports
    const today = new Date();
    const firstDay = new Date(today.getFullYear(), today.getMonth(), 1);
    document.getElementById('report-start-date').value = firstDay.toISOString().split('T')[0];
    document.getElementById('report-end-date').value = today.toISOString().split('T')[0];
}

// Navigation
function setupNavigation() {
    const navItems = document.querySelectorAll('.nav-item');
    console.log('Setting up navigation for', navItems.length, 'items');
    
    navItems.forEach(item => {
        item.addEventListener('click', (e) => {
            e.preventDefault();
            e.stopPropagation();
            
            const page = item.getAttribute('data-page');
            console.log('Navigation clicked:', page);
            
            if (!page) {
                console.error('No data-page attribute found');
                return;
            }
            
            switchPage(page);
            
            // Update active state
            navItems.forEach(ni => ni.classList.remove('active'));
            item.classList.add('active');
        });
    });
}

function switchPage(pageName) {
    console.log('Switching to page:', pageName);
    
    // Hide all pages
    document.querySelectorAll('.page').forEach(page => {
        page.classList.remove('active');
    });
    
    // Show selected page
    const page = document.getElementById(`${pageName}-page`);
    if (page) {
        page.classList.add('active');
        const pageTitle = document.getElementById('page-title');
        if (pageTitle) {
            pageTitle.textContent = getPageTitle(pageName);
        }
        
        // Load page data
        loadPageData(pageName);
    } else {
        console.error('Page not found:', pageName);
        showNotification('Trang không tồn tại: ' + pageName, 'error');
    }
}

function getPageTitle(pageName) {
    const titles = {
        'dashboard': 'Dashboard',
        'products': 'Quản lý Sản phẩm',
        'inventory': 'Quản lý Tồn kho',
        'machines': 'Quản lý Máy bán hàng',
        'orders': 'Quản lý Đơn hàng',
        'payments': 'Thanh toán QR PayOS',
        'reports': 'Báo cáo & Thống kê',
        'notifications': 'Thông báo & Cảnh báo'
    };
    return titles[pageName] || 'Dashboard';
}

function loadPageData(pageName) {
    switch(pageName) {
        case 'dashboard':
            loadDashboard();
            break;
        case 'products':
            loadProducts();
            break;
        case 'inventory':
            loadInventory();
            break;
        case 'machines':
            loadMachines();
            break;
        case 'orders':
            loadOrders();
            break;
        case 'payments':
            loadPayments();
            break;
        case 'reports':
            loadReports();
            break;
        case 'notifications':
            loadNotifications();
            break;
    }
}

// Dashboard
async function loadDashboard() {
    try {
        const [products, machines, orders, lowStock] = await Promise.all([
            API.products.getAll(),
            API.machines.getAll(),
            API.orders.getAll(),
            API.inventory.getLowStock()
        ]);
        
        document.getElementById('total-products').textContent = products.length;
        document.getElementById('total-machines').textContent = machines.length;
        document.getElementById('total-orders').textContent = orders.length;
        document.getElementById('low-stock-count').textContent = lowStock.length;
        
        // Load recent orders
        const recentOrders = orders.slice(0, 5);
        displayRecentOrders(recentOrders);
        
        // Load recent notifications
        const notifications = await API.notifications.getUnread();
        displayRecentNotifications(notifications.slice(0, 5));
    } catch (error) {
        console.error('Error loading dashboard:', error);
        showNotification('Lỗi khi tải dữ liệu dashboard', 'error');
    }
}

// Helper function to get product names from order items
function getProductNames(orderItems) {
    if (!orderItems || orderItems.length === 0) {
        return '-';
    }
    const names = orderItems.map(item => {
        const productName = item.product?.name || 'Sản phẩm không xác định';
        const quantity = item.quantity || 1;
        return quantity > 1 ? `${productName} (x${quantity})` : productName;
    });
    return names.join(', ');
}

function displayRecentOrders(orders) {
    const container = document.getElementById('recent-orders');
    if (orders.length === 0) {
        container.innerHTML = '<div class="empty-state"><i class="fas fa-shopping-cart"></i><p>Chưa có đơn hàng</p></div>';
        return;
    }
    
    let html = '<table><thead><tr><th>Mã đơn</th><th>Máy</th><th>Sản phẩm</th><th>Tổng tiền</th><th>Trạng thái</th><th>Ngày tạo</th></tr></thead><tbody>';
    orders.forEach(order => {
        const productNames = getProductNames(order.orderItems);
        html += `
            <tr>
                <td>${order.orderCode}</td>
                <td>${order.machine?.name || '-'}</td>
                <td style="max-width: 200px; word-wrap: break-word;">${productNames}</td>
                <td>${formatCurrency(order.totalAmount)}</td>
                <td><span class="status-badge ${getStatusClass(order.orderStatus)}">${order.orderStatus}</span></td>
                <td>${formatDate(order.createdAt)}</td>
            </tr>
        `;
    });
    html += '</tbody></table>';
    container.innerHTML = html;
}

function displayRecentNotifications(notifications) {
    const container = document.getElementById('recent-notifications');
    if (notifications.length === 0) {
        container.innerHTML = '<div class="empty-state"><i class="fas fa-bell"></i><p>Không có thông báo mới</p></div>';
        return;
    }
    
    let html = '';
    notifications.forEach(notif => {
        html += `
            <div class="notification-item ${notif.severity?.toLowerCase() || 'info'}">
                <div class="notification-header">
                    <span class="notification-title">${notif.title}</span>
                    <span class="notification-time">${formatDate(notif.createdAt)}</span>
                </div>
                <div class="notification-message">${notif.message}</div>
            </div>
        `;
    });
    container.innerHTML = html;
}

// Products
async function loadProducts() {
    try {
        const products = await API.products.getAll();
        displayProducts(products);
    } catch (error) {
        console.error('Error loading products:', error);
        showNotification('Lỗi khi tải danh sách sản phẩm', 'error');
    }
}

function displayProducts(products) {
    const container = document.getElementById('products-list');
    if (products.length === 0) {
        container.innerHTML = '<div class="empty-state"><i class="fas fa-box"></i><p>Chưa có sản phẩm</p></div>';
        return;
    }
    
    let html = '<table><thead><tr><th>ID</th><th>Tên</th><th>Danh mục</th><th>Giá</th><th>Trạng thái</th><th>Thao tác</th></tr></thead><tbody>';
    products.forEach(product => {
        html += `
            <tr>
                <td>${product.id}</td>
                <td>${product.name}</td>
                <td>${product.category?.displayName || product.category}</td>
                <td>${formatCurrency(product.basePrice)}</td>
                <td><span class="status-badge ${getStatusClass(product.status)}">${product.status?.displayName || product.status}</span></td>
                <td>
                    <div class="action-buttons">
                        <button class="action-btn btn-primary" onclick="editProduct(${product.id})">
                            <i class="fas fa-edit"></i>
                        </button>
                        <button class="action-btn btn-danger" onclick="deleteProduct(${product.id})">
                            <i class="fas fa-trash"></i>
                        </button>
                    </div>
                </td>
            </tr>
        `;
    });
    html += '</tbody></table>';
    container.innerHTML = html;
}

async function searchProducts() {
    const keyword = document.getElementById('product-search').value;
    if (keyword.length < 2) {
        loadProducts();
        return;
    }
    try {
        const products = await API.products.search(keyword);
        displayProducts(products);
    } catch (error) {
        console.error('Error searching products:', error);
    }
}

async function filterProducts() {
    const category = document.getElementById('category-filter').value;
    const status = document.getElementById('status-filter').value;
    
    try {
        let products = [];
        if (category) {
            products = await API.products.getByCategory(category);
        } else {
            products = await API.products.getAll();
        }
        
        if (status) {
            products = products.filter(p => p.status === status);
        }
        
        displayProducts(products);
    } catch (error) {
        console.error('Error filtering products:', error);
    }
}

// Inventory
async function loadInventory() {
    try {
        console.log('Loading machines for inventory...');
        const machines = await API.machines.getAll();
        console.log('Machines loaded:', machines);
        
        const select = document.getElementById('machine-select');
        if (!select) {
            console.error('Machine select element not found');
            return;
        }
        
        select.innerHTML = '<option value="">Chọn máy...</option>';
        
        if (!machines || machines.length === 0) {
            const option = document.createElement('option');
            option.value = '';
            option.textContent = 'Không có máy nào';
            option.disabled = true;
            select.appendChild(option);
            document.getElementById('inventory-list').innerHTML = `
                <div class="empty-state">
                    <i class="fas fa-exclamation-triangle"></i>
                    <p>Chưa có máy nào</p>
                    <p style="font-size: 0.875rem; color: var(--text-secondary); margin-top: 0.5rem;">
                        Vui lòng tạo máy ở trang "Máy bán hàng" trước
                    </p>
                </div>
            `;
            return;
        }
        
        machines.forEach(machine => {
            const option = document.createElement('option');
            option.value = machine.id;
            option.textContent = `${machine.code || ''} - ${machine.name || 'Máy #' + machine.id}`;
            select.appendChild(option);
        });
        
        console.log(`Populated ${machines.length} machines in dropdown`);
        
        // Tự động chọn máy đầu tiên và load tồn kho
        if (machines.length > 0) {
            select.value = machines[0].id;
            loadInventoryByMachine();
        }
    } catch (error) {
        console.error('Error loading inventory:', error);
        showNotification('Lỗi khi tải danh sách máy: ' + (error.message || 'Unknown error'), 'error');
    }
}

async function loadInventoryByMachine() {
    const machineSelect = document.getElementById('machine-select');
    const inventoryList = document.getElementById('inventory-list');
    
    if (!machineSelect || !inventoryList) {
        console.error('Required elements not found');
        return;
    }
    
    const machineId = machineSelect.value;
    if (!machineId) {
        inventoryList.innerHTML = '<div class="empty-state"><i class="fas fa-info-circle"></i><p>Vui lòng chọn máy để xem tồn kho</p></div>';
        return;
    }
    
    // Show loading
    inventoryList.innerHTML = '<div class="loading"><i class="fas fa-spinner fa-spin"></i><p>Đang tải tồn kho...</p></div>';
    
    try {
        console.log(`Loading inventory for machine ID: ${machineId}`);
        const inventory = await API.inventory.getByMachine(machineId);
        console.log('Inventory loaded:', inventory);
        displayInventory(inventory);
    } catch (error) {
        console.error('Error loading inventory:', error);
        inventoryList.innerHTML = `
            <div class="empty-state">
                <i class="fas fa-exclamation-triangle"></i>
                <p>Lỗi khi tải tồn kho</p>
                <p style="font-size: 0.875rem; color: var(--text-secondary); margin-top: 0.5rem;">
                    ${error.message || 'Unknown error'}
                </p>
            </div>
        `;
        showNotification('Lỗi khi tải tồn kho: ' + (error.message || 'Unknown error'), 'error');
    }
}

function displayInventory(inventory) {
    const container = document.getElementById('inventory-list');
    if (!container) {
        console.error('Inventory list container not found');
        return;
    }
    
    if (!inventory || inventory.length === 0) {
        container.innerHTML = `
            <div class="empty-state">
                <i class="fas fa-warehouse"></i>
                <p>Chưa có tồn kho cho máy này</p>
                <p style="font-size: 0.875rem; color: var(--text-secondary); margin-top: 0.5rem;">
                    Vui lòng nhập hàng để thêm sản phẩm vào tồn kho
                </p>
            </div>
        `;
        return;
    }
    
    console.log(`Displaying ${inventory.length} inventory items`);
    
    let html = '<table><thead><tr><th>Sản phẩm</th><th>Số lượng</th><th>Ngưỡng</th><th>Trạng thái</th><th>Lần nhập cuối</th></tr></thead><tbody>';
    inventory.forEach(item => {
        const lowStock = item.lowStock ? 'warning' : 'success';
        const productName = item.product?.name || item.product?.id || 'Sản phẩm không xác định';
        html += `
            <tr>
                <td>${productName}</td>
                <td>${item.quantity || 0}</td>
                <td>${item.threshold || 10}</td>
                <td><span class="status-badge ${lowStock}">${item.lowStock ? 'Sắp hết' : 'Đủ hàng'}</span></td>
                <td>${formatDate(item.lastRestockedAt)}</td>
            </tr>
        `;
    });
    html += '</tbody></table>';
    
    // Thêm phần lịch sử nhập hàng
    html += '<div style="margin-top: 2rem;"><h3 style="margin-bottom: 1rem;">Lịch sử nhập hàng</h3>';
    html += '<button class="btn btn-secondary" onclick="loadInventoryHistory()" style="margin-bottom: 1rem;">';
    html += '<i class="fas fa-history"></i> Xem lịch sử nhập hàng</button>';
    html += '<div id="inventory-history-list"></div></div>';
    
    container.innerHTML = html;
    
    // Tự động load lịch sử nhập hàng
    loadInventoryHistory();
}

// Load inventory history
async function loadInventoryHistory() {
    const machineSelect = document.getElementById('machine-select');
    if (!machineSelect) return;
    
    const machineId = machineSelect.value;
    if (!machineId) {
        const historyList = document.getElementById('inventory-history-list');
        if (historyList) {
            historyList.innerHTML = '<p style="color: var(--text-secondary);">Vui lòng chọn máy</p>';
        }
        return;
    }
    
    const historyList = document.getElementById('inventory-history-list');
    if (!historyList) return;
    
    historyList.innerHTML = '<div class="loading"><i class="fas fa-spinner fa-spin"></i><p>Đang tải lịch sử...</p></div>';
    
    try {
        console.log('Loading inventory history for machine:', machineId);
        const history = await API.inventory.getHistory(machineId);
        console.log('Inventory history loaded:', history);
        displayInventoryHistory(history);
    } catch (error) {
        console.error('Error loading inventory history:', error);
        historyList.innerHTML = `
            <div class="empty-state">
                <i class="fas fa-exclamation-triangle"></i>
                <p>Lỗi khi tải lịch sử nhập hàng: ${error.message || 'Unknown error'}</p>
            </div>
        `;
    }
}

function displayInventoryHistory(history) {
    const container = document.getElementById('inventory-history-list');
    if (!container) {
        console.error('Inventory history container not found');
        return;
    }
    
    if (!history || history.length === 0) {
        container.innerHTML = '<div class="empty-state"><i class="fas fa-history"></i><p>Chưa có lịch sử nhập hàng</p></div>';
        return;
    }
    
    console.log('Displaying inventory history:', history);
    console.log('First item note:', history[0]?.note);
    
    let html = '<table><thead><tr><th>Thời gian</th><th>Sản phẩm</th><th>Loại</th><th>Số lượng</th><th>Trước</th><th>Sau</th><th>Ghi chú</th><th>Người thực hiện</th></tr></thead><tbody>';
    history.forEach((item, index) => {
        const typeText = item.type === 'IN' ? 'Nhập' : item.type === 'OUT' ? 'Xuất' : 'Điều chỉnh';
        const typeClass = item.type === 'IN' ? 'success' : item.type === 'OUT' ? 'danger' : 'warning';
        const note = item.note || '';
        console.log(`Item ${index}: note = "${note}"`);
        html += `
            <tr>
                <td>${formatDate(item.createdAt)}</td>
                <td>${item.product?.name || '-'}</td>
                <td><span class="status-badge ${typeClass}">${typeText}</span></td>
                <td>${item.quantity || 0}</td>
                <td>${item.quantityBefore || 0}</td>
                <td>${item.quantityAfter || 0}</td>
                <td style="max-width: 200px; word-wrap: break-word; white-space: pre-wrap;">${note || '<span style="color: #999;">-</span>'}</td>
                <td>${item.createdBy || '-'}</td>
            </tr>
        `;
    });
    html += '</tbody></table>';
    container.innerHTML = html;
}

// Machines
async function loadMachines() {
    try {
        const machines = await API.machines.getAll();
        displayMachines(machines);
    } catch (error) {
        console.error('Error loading machines:', error);
        showNotification('Lỗi khi tải danh sách máy', 'error');
    }
}

function displayMachines(machines) {
    const container = document.getElementById('machines-list');
    if (machines.length === 0) {
        container.innerHTML = '<div class="empty-state"><i class="fas fa-server"></i><p>Chưa có máy</p></div>';
        return;
    }
    
    let html = '<table><thead><tr><th>Mã máy</th><th>Tên</th><th>Vị trí</th><th>Trạng thái</th><th>Online</th><th>Nhiệt độ</th><th>Thao tác</th></tr></thead><tbody>';
    machines.forEach(machine => {
        const onlineStatus = machine.isOnline ? 'success' : 'danger';
        html += `
            <tr>
                <td>${machine.code}</td>
                <td>${machine.name}</td>
                <td>${machine.location || '-'}</td>
                <td><span class="status-badge ${machine.status ? 'success' : 'danger'}">${machine.status ? 'Hoạt động' : 'Tạm dừng'}</span></td>
                <td><span class="status-badge ${onlineStatus}">${machine.isOnline ? 'Online' : 'Offline'}</span></td>
                <td>${machine.temperature ? machine.temperature + '°C' : '-'}</td>
                <td>
                    <div class="action-buttons">
                        <button class="action-btn btn-primary" onclick="editMachine(${machine.id})">
                            <i class="fas fa-edit"></i>
                        </button>
                        <button class="action-btn btn-info" onclick="viewMachineSlots(${machine.id})">
                            <i class="fas fa-map"></i>
                        </button>
                    </div>
                </td>
            </tr>
        `;
    });
    html += '</tbody></table>';
    container.innerHTML = html;
}

// Orders
async function loadOrders() {
    try {
        const orders = await API.orders.getAll();
        displayOrders(orders);
    } catch (error) {
        console.error('Error loading orders:', error);
        showNotification('Lỗi khi tải danh sách đơn hàng', 'error');
    }
}

function displayOrders(orders) {
    const container = document.getElementById('orders-list');
    if (orders.length === 0) {
        container.innerHTML = '<div class="empty-state"><i class="fas fa-shopping-cart"></i><p>Chưa có đơn hàng</p></div>';
        return;
    }
    
    let html = '<table><thead><tr><th>Mã đơn</th><th>Máy</th><th>Sản phẩm</th><th>Tổng tiền</th><th>Trạng thái</th><th>Thanh toán</th><th>Ngày tạo</th><th>Thao tác</th></tr></thead><tbody>';
    orders.forEach(order => {
        const productNames = getProductNames(order.orderItems);
        html += `
            <tr>
                <td>${order.orderCode}</td>
                <td>${order.machine?.name || '-'}</td>
                <td style="max-width: 200px; word-wrap: break-word;">${productNames}</td>
                <td>${formatCurrency(order.totalAmount)}</td>
                <td><span class="status-badge ${getStatusClass(order.orderStatus)}">${order.orderStatus}</span></td>
                <td><span class="status-badge ${getPaymentStatusClass(order.paymentStatus)}">${order.paymentStatus}</span></td>
                <td>${formatDate(order.createdAt)}</td>
                <td>
                    <div class="action-buttons">
                        <button class="action-btn btn-primary" onclick="viewOrder(${order.id})">
                            <i class="fas fa-eye"></i>
                        </button>
                        ${order.paymentStatus === 'PENDING' ? `
                            <button class="action-btn btn-danger" onclick="cancelOrder(${order.id})">
                                <i class="fas fa-times"></i>
                            </button>
                        ` : ''}
                    </div>
                </td>
            </tr>
        `;
    });
    html += '</tbody></table>';
    container.innerHTML = html;
}

async function filterOrders() {
    const status = document.getElementById('order-status-filter').value;
    const date = document.getElementById('order-date-filter').value;
    
    try {
        const params = {};
        if (status) params.orderStatus = status;
        if (date) {
            params.startDate = new Date(date).toISOString();
            params.endDate = new Date(date).toISOString();
        }
        
        const orders = await API.orders.filter(params);
        displayOrders(orders);
    } catch (error) {
        console.error('Error filtering orders:', error);
    }
}

// Payments
async function loadPayments() {
    try {
        const transactions = await API.payments.getTransactions();
        displayPayments(transactions);
    } catch (error) {
        console.error('Error loading payments:', error);
        showNotification('Lỗi khi tải lịch sử thanh toán', 'error');
    }
}

function displayPayments(transactions) {
    const container = document.getElementById('payment-transactions');
    if (transactions.length === 0) {
        container.innerHTML = '<div class="empty-state"><i class="fas fa-qrcode"></i><p>Chưa có giao dịch</p></div>';
        return;
    }
    
    let html = '<table><thead><tr><th>Mã giao dịch</th><th>Đơn hàng</th><th>Sản phẩm</th><th>Số tiền</th><th>Trạng thái</th><th>Ngày tạo</th><th>QR Code</th></tr></thead><tbody>';
    transactions.forEach(trans => {
        const productNames = trans.order?.orderItems ? getProductNames(trans.order.orderItems) : '-';
        html += `
            <tr>
                <td>${trans.payosCode}</td>
                <td>${trans.order?.orderCode || '-'}</td>
                <td style="max-width: 200px; word-wrap: break-word;">${productNames}</td>
                <td>${formatCurrency(trans.amount)}</td>
                <td><span class="status-badge ${getStatusClass(trans.status)}">${trans.status}</span></td>
                <td>${formatDate(trans.createdAt)}</td>
                <td>
                    ${trans.qrCode ? `<img src="${trans.qrCode}" alt="QR Code" style="width: 50px; height: 50px;">` : '-'}
                </td>
            </tr>
        `;
    });
    html += '</tbody></table>';
    container.innerHTML = html;
}

// Reports
async function loadReports() {
    const period = document.getElementById('report-period').value;
    const startDate = document.getElementById('report-start-date').value;
    const endDate = document.getElementById('report-end-date').value;
    
    if (!startDate || !endDate) {
        showNotification('Vui lòng chọn khoảng thời gian', 'warning');
        return;
    }
    
    try {
        const [revenue, topProducts] = await Promise.all([
            API.reports.getRevenue(period, startDate, endDate),
            API.reports.getTopProducts(10, startDate, endDate)
        ]);
        
        displayRevenueChart(revenue);
        displayTopProducts(topProducts);
    } catch (error) {
        console.error('Error loading reports:', error);
        showNotification('Lỗi khi tải báo cáo', 'error');
    }
}

function displayRevenueChart(revenue) {
    const container = document.getElementById('revenue-chart');
    if (revenue.dataPoints.length === 0) {
        container.innerHTML = '<div class="empty-state"><p>Không có dữ liệu</p></div>';
        return;
    }
    
    // Simple chart using HTML/CSS (can be enhanced with Chart.js)
    let html = '<div style="padding: 1rem;">';
    html += `<h4>Tổng doanh thu: ${formatCurrency(revenue.totalRevenue)}</h4>`;
    html += '<div style="display: flex; align-items: flex-end; gap: 0.5rem; height: 200px; margin-top: 1rem;">';
    
    const maxRevenue = Math.max(...revenue.dataPoints.map(p => p.revenue));
    revenue.dataPoints.forEach(point => {
        const height = (point.revenue / maxRevenue) * 100;
        html += `
            <div style="flex: 1; display: flex; flex-direction: column; align-items: center;">
                <div style="background: linear-gradient(180deg, #667eea 0%, #764ba2 100%); width: 100%; height: ${height}%; border-radius: 0.25rem 0.25rem 0 0;"></div>
                <div style="margin-top: 0.5rem; font-size: 0.75rem; text-align: center;">${point.label}</div>
                <div style="font-size: 0.75rem; color: #64748b;">${formatCurrency(point.revenue)}</div>
            </div>
        `;
    });
    
    html += '</div></div>';
    container.innerHTML = html;
}

function displayTopProducts(products) {
    const container = document.getElementById('top-products');
    if (products.length === 0) {
        container.innerHTML = '<div class="empty-state"><p>Không có dữ liệu</p></div>';
        return;
    }
    
    let html = '<table><thead><tr><th>STT</th><th>Sản phẩm</th><th>Số lượng bán</th><th>Doanh thu</th></tr></thead><tbody>';
    products.forEach((product, index) => {
        html += `
            <tr>
                <td>${index + 1}</td>
                <td>${product.product?.name || '-'}</td>
                <td>${product.totalQuantity}</td>
                <td>${formatCurrency(product.totalRevenue)}</td>
            </tr>
        `;
    });
    html += '</tbody></table>';
    container.innerHTML = html;
}

// Notifications
async function loadNotifications() {
    try {
        const notifications = await API.notifications.getAll();
        displayNotifications(notifications);
    } catch (error) {
        console.error('Error loading notifications:', error);
        showNotification('Lỗi khi tải thông báo', 'error');
    }
}

function displayNotifications(notifications) {
    const container = document.getElementById('notifications-list');
    if (notifications.length === 0) {
        container.innerHTML = '<div class="empty-state"><i class="fas fa-bell"></i><p>Không có thông báo</p></div>';
        return;
    }
    
    let html = '';
    notifications.forEach(notif => {
        html += `
            <div class="notification-item ${notif.severity?.toLowerCase() || 'info'} ${notif.isRead ? '' : 'unread'}">
                <div class="notification-header">
                    <div>
                        <span class="notification-title">${notif.title}</span>
                        <span class="notification-time">${formatDate(notif.createdAt)}</span>
                    </div>
                    <div class="action-buttons">
                        ${!notif.isRead ? `
                            <button class="action-btn btn-primary" onclick="markNotificationAsRead(${notif.id})">
                                <i class="fas fa-check"></i>
                            </button>
                        ` : ''}
                        ${!notif.isResolved ? `
                            <button class="action-btn btn-success" onclick="markNotificationAsResolved(${notif.id})">
                                <i class="fas fa-check-double"></i>
                            </button>
                        ` : ''}
                    </div>
                </div>
                <div class="notification-message">${notif.message}</div>
            </div>
        `;
    });
    container.innerHTML = html;
}

async function loadUnreadNotificationCount() {
    try {
        const result = await API.notifications.getUnreadCount();
        const badge = document.getElementById('notification-badge');
        if (result.count > 0) {
            badge.textContent = result.count;
            badge.style.display = 'inline-block';
        } else {
            badge.style.display = 'none';
        }
    } catch (error) {
        console.error('Error loading notification count:', error);
    }
}

// Helper functions
function getStatusClass(status) {
    if (!status) return 'info';
    const statusStr = status.toString().toUpperCase();
    if (statusStr.includes('SUCCESS') || statusStr.includes('COMPLETED') || statusStr.includes('PAID') || statusStr.includes('DISPENSED')) {
        return 'success';
    } else if (statusStr.includes('PENDING') || statusStr.includes('PROCESSING')) {
        return 'warning';
    } else if (statusStr.includes('CANCELLED') || statusStr.includes('FAILED') || statusStr.includes('EXPIRED')) {
        return 'danger';
    }
    return 'info';
}

function getPaymentStatusClass(status) {
    if (!status) return 'info';
    const statusStr = status.toString().toUpperCase();
    if (statusStr === 'PAID') return 'success';
    if (statusStr === 'PENDING') return 'warning';
    if (statusStr === 'FAILED') return 'danger';
    return 'info';
}

// Modal functions
function showModal(title, content) {
    const modalTitle = document.getElementById('modal-title');
    const modalBody = document.getElementById('modal-body');
    const modalOverlay = document.getElementById('modal-overlay');
    
    if (!modalTitle || !modalBody || !modalOverlay) {
        console.error('Modal elements not found');
        alert('Lỗi: Không tìm thấy modal. Vui lòng refresh trang.');
        return;
    }
    
    modalTitle.textContent = title;
    modalBody.innerHTML = content;
    modalOverlay.classList.add('active');
    console.log('Modal shown:', title);
}

function closeModal() {
    const modalOverlay = document.getElementById('modal-overlay');
    if (modalOverlay) {
        modalOverlay.classList.remove('active');
        console.log('Modal closed');
    }
}

// Close modal when clicking outside
document.addEventListener('DOMContentLoaded', () => {
    const modalOverlay = document.getElementById('modal-overlay');
    if (modalOverlay) {
        modalOverlay.addEventListener('click', (e) => {
            if (e.target === modalOverlay) {
                closeModal();
            }
        });
    }
});

// Refresh data
function refreshData() {
    const activePage = document.querySelector('.page.active').id.replace('-page', '');
    loadPageData(activePage);
    if (activePage === 'dashboard') {
        loadUnreadNotificationCount();
    }
    showNotification('Đã làm mới dữ liệu', 'success');
}

// Placeholder functions for modals and actions
function showAddProductModal() {
    const content = `
        <form onsubmit="createProduct(event)">
            <div class="form-group">
                <label>Tên sản phẩm *</label>
                <input type="text" id="product-name" required>
            </div>
            <div class="form-group">
                <label>Danh mục *</label>
                <select id="product-category" required>
                    <option value="NUOC_NGOT">Nước ngọt</option>
                    <option value="NUOC_SUOI">Nước suối</option>
                    <option value="CA_PHE">Cà phê</option>
                    <option value="TRA">Trà</option>
                    <option value="NUOC_TANG_LUC">Nước tăng lực</option>
                </select>
            </div>
            <div class="form-group">
                <label>Giá cơ bản *</label>
                <input type="number" id="product-price" step="1000" required>
            </div>
            <div class="form-group">
                <label>Trạng thái</label>
                <select id="product-status">
                    <option value="CON_HANG">Còn hàng</option>
                    <option value="HET_HANG">Hết hàng</option>
                    <option value="TAM_NGUNG_BAN">Tạm ngưng bán</option>
                </select>
            </div>
            <div class="form-group">
                <button type="submit" class="btn btn-primary">Tạo sản phẩm</button>
                <button type="button" class="btn btn-secondary" onclick="closeModal()">Hủy</button>
            </div>
        </form>
    `;
    showModal('Thêm sản phẩm mới', content);
}

async function createProduct(event) {
    event.preventDefault();
    const data = {
        name: document.getElementById('product-name').value,
        category: document.getElementById('product-category').value,
        basePrice: parseFloat(document.getElementById('product-price').value),
        status: document.getElementById('product-status').value
    };
    
    try {
        await API.products.create(data);
        showNotification('Tạo sản phẩm thành công', 'success');
        closeModal();
        loadProducts();
    } catch (error) {
        showNotification('Lỗi khi tạo sản phẩm', 'error');
    }
}

function showStockInModal() {
    const content = `
        <form onsubmit="stockIn(event)">
            <div class="form-group">
                <label>Máy *</label>
                <select id="stock-machine" required style="cursor: pointer;">
                    <option value="">Chọn máy...</option>
                </select>
            </div>
            <div class="form-group">
                <label>Sản phẩm *</label>
                <select id="stock-product" required style="cursor: pointer;">
                    <option value="">Chọn sản phẩm...</option>
                </select>
            </div>
            <div class="form-group">
                <label>Số lượng *</label>
                <input type="number" id="stock-quantity" min="1" value="100" required>
            </div>
            <div class="form-group">
                <label>Ghi chú</label>
                <textarea id="stock-note"></textarea>
            </div>
            <div class="form-group">
                <button type="submit" class="btn btn-primary">Nhập hàng</button>
                <button type="button" class="btn btn-secondary" onclick="closeModal()">Hủy</button>
            </div>
        </form>
    `;
    showModal('Nhập hàng', content);
    // Đợi modal hiển thị xong rồi mới load dữ liệu
    setTimeout(() => {
        loadStockInFormData();
    }, 200);
}

async function loadStockInFormData() {
    const machineSelect = document.getElementById('stock-machine');
    const productSelect = document.getElementById('stock-product');
    
    if (!machineSelect || !productSelect) {
        console.error('Form elements not found');
        showNotification('Lỗi: Không tìm thấy form', 'error');
        return;
    }
    
    // Hiển thị loading
    machineSelect.disabled = true;
    productSelect.disabled = true;
    machineSelect.innerHTML = '<option value="">Đang tải...</option>';
    productSelect.innerHTML = '<option value="">Đang tải...</option>';
    
    try {
        console.log('Loading machines and products...');
        
        // Load machines và products riêng biệt để dễ debug
        let machines = [];
        let products = [];
        
        try {
            const machinesResponse = await API.machines.getAll();
            machines = Array.isArray(machinesResponse) ? machinesResponse : [];
            console.log('Machines loaded:', machines.length, machines);
        } catch (machineError) {
            console.error('Error loading machines:', machineError);
            showNotification('Lỗi khi tải danh sách máy: ' + (machineError.message || 'Unknown error'), 'error');
        }
        
        try {
            const productsResponse = await API.products.getAll();
            products = Array.isArray(productsResponse) ? productsResponse : [];
            console.log('Products loaded:', products.length, products);
        } catch (productError) {
            console.error('Error loading products:', productError);
            showNotification('Lỗi khi tải danh sách sản phẩm: ' + (productError.message || 'Unknown error'), 'error');
        }
        
        // Populate máy
        machineSelect.innerHTML = '<option value="">Chọn máy...</option>';
        if (machines && machines.length > 0) {
            machines.forEach(m => {
                const option = document.createElement('option');
                const machineId = m.id || m.machineId || '';
                const machineCode = m.code || '';
                const machineName = m.name || 'Máy #' + machineId;
                option.value = machineId;
                option.textContent = machineCode ? `${machineCode} - ${machineName}` : machineName;
                if (option.value) {
                    machineSelect.appendChild(option);
                }
            });
            console.log('Machine dropdown populated with', machines.length, 'options');
            console.log('Machine select element:', machineSelect);
            console.log('Machine select disabled?', machineSelect.disabled);
        } else {
            const option = document.createElement('option');
            option.value = '';
            option.textContent = 'Không có máy nào. Vui lòng thêm máy trước.';
            option.disabled = true;
            machineSelect.appendChild(option);
            showNotification('Chưa có máy nào. Vui lòng thêm máy trước khi nhập hàng.', 'warning');
        }
        machineSelect.disabled = false;
        machineSelect.style.pointerEvents = 'auto';
        machineSelect.style.opacity = '1';
        console.log('Machine select enabled. Disabled?', machineSelect.disabled);
        
        // Populate sản phẩm
        productSelect.innerHTML = '<option value="">Chọn sản phẩm...</option>';
        if (products && products.length > 0) {
            products.forEach(p => {
                const option = document.createElement('option');
                const productId = p.id || p.productId || '';
                const productName = p.name || `Sản phẩm #${productId}`;
                option.value = productId;
                option.textContent = productName;
                if (option.value) {
                    productSelect.appendChild(option);
                }
            });
            console.log('Product dropdown populated with', products.length, 'options');
        } else {
            const option = document.createElement('option');
            option.value = '';
            option.textContent = 'Không có sản phẩm nào. Vui lòng thêm sản phẩm trước.';
            option.disabled = true;
            productSelect.appendChild(option);
            showNotification('Chưa có sản phẩm nào. Vui lòng thêm sản phẩm trước khi nhập hàng.', 'warning');
        }
        productSelect.disabled = false;
        productSelect.style.pointerEvents = 'auto';
        productSelect.style.opacity = '1';
        console.log('Product select enabled. Disabled?', productSelect.disabled);
        
    } catch (error) {
        console.error('Error loading form data:', error);
        showNotification('Lỗi khi tải dữ liệu form: ' + (error.message || 'Unknown error'), 'error');
        
        machineSelect.innerHTML = '<option value="">Lỗi khi tải dữ liệu</option>';
        machineSelect.disabled = false;
        productSelect.innerHTML = '<option value="">Lỗi khi tải dữ liệu</option>';
        productSelect.disabled = false;
    }
}

async function stockIn(event) {
    event.preventDefault();
    const machineSelect = document.getElementById('stock-machine');
    const productSelect = document.getElementById('stock-product');
    const quantityInput = document.getElementById('stock-quantity');
    const noteInput = document.getElementById('stock-note');
    
    const machineId = parseInt(machineSelect.value);
    const productId = parseInt(productSelect.value);
    const quantity = parseInt(quantityInput.value);
    
    if (!machineId || !productId || !quantity || quantity <= 0) {
        showNotification('Vui lòng điền đầy đủ thông tin', 'error');
        return;
    }
    
    const data = {
        machineId: machineId,
        productId: productId,
        quantity: quantity,
        note: noteInput.value || '',
        createdBy: 'Admin' // Có thể lấy từ session hoặc user đăng nhập
    };
    
    try {
        console.log('Stocking in:', data);
        const result = await API.inventory.stockIn(data);
        console.log('Stock in result:', result);
        
        showNotification('Nhập hàng thành công', 'success');
        closeModal();
        
        // Đảm bảo dropdown máy được set đúng
        const mainMachineSelect = document.getElementById('machine-select');
        if (mainMachineSelect) {
            mainMachineSelect.value = machineId;
        }
        
        // Reload tồn kho
        await loadInventoryByMachine();
        
        // Reload lại danh sách máy (nếu có máy mới)
        await loadInventory();
        
        // Reload lịch sử nhập hàng để hiển thị ghi chú mới
        await loadInventoryHistory();
    } catch (error) {
        console.error('Error stocking in:', error);
        showNotification('Lỗi khi nhập hàng: ' + (error.message || 'Unknown error'), 'error');
    }
}

function showAddMachineModal() {
    const content = `
        <form onsubmit="createMachine(event)">
            <div class="form-group">
                <label>Mã máy *</label>
                <input type="text" id="machine-code" required>
            </div>
            <div class="form-group">
                <label>Tên máy *</label>
                <input type="text" id="machine-name" required>
            </div>
            <div class="form-group">
                <label>Vị trí</label>
                <input type="text" id="machine-location">
            </div>
            <div class="form-group">
                <button type="submit" class="btn btn-primary">Tạo máy</button>
                <button type="button" class="btn btn-secondary" onclick="closeModal()">Hủy</button>
            </div>
        </form>
    `;
    showModal('Thêm máy mới', content);
}

async function createMachine(event) {
    event.preventDefault();
    
    const codeInput = document.getElementById('machine-code');
    const nameInput = document.getElementById('machine-name');
    const locationInput = document.getElementById('machine-location');
    
    if (!codeInput || !nameInput) {
        showNotification('Lỗi: Không tìm thấy form', 'error');
        return;
    }
    
    const code = codeInput.value.trim();
    const name = nameInput.value.trim();
    const location = locationInput ? locationInput.value.trim() : '';
    
    if (!code || !name) {
        showNotification('Vui lòng điền đầy đủ thông tin (Mã máy và Tên máy là bắt buộc)', 'error');
        return;
    }
    
    const data = {
        code: code,
        name: name,
        location: location,
        status: true
    };
    
    try {
        console.log('Creating machine:', data);
        const result = await API.machines.create(data);
        console.log('Machine created:', result);
        showNotification('Tạo máy thành công', 'success');
        closeModal();
        await loadMachines();
    } catch (error) {
        console.error('Error creating machine:', error);
        const errorMessage = error.message || 'Unknown error';
        showNotification('Lỗi khi tạo máy: ' + errorMessage, 'error');
    }
}

function showCreateOrderModal() {
    showNotification('Tính năng đang phát triển', 'info');
}

async function markNotificationAsRead(id) {
    try {
        await API.notifications.markAsRead(id);
        showNotification('Đã đánh dấu đã đọc', 'success');
        loadNotifications();
        loadUnreadNotificationCount();
    } catch (error) {
        showNotification('Lỗi khi cập nhật thông báo', 'error');
    }
}

async function markNotificationAsResolved(id) {
    try {
        await API.notifications.markAsResolved(id, 'admin');
        showNotification('Đã đánh dấu đã xử lý', 'success');
        loadNotifications();
    } catch (error) {
        showNotification('Lỗi khi cập nhật thông báo', 'error');
    }
}

async function markAllAsRead() {
    try {
        const notifications = await API.notifications.getUnread();
        await Promise.all(notifications.map(n => API.notifications.markAsRead(n.id)));
        showNotification('Đã đánh dấu tất cả đã đọc', 'success');
        loadNotifications();
        loadUnreadNotificationCount();
    } catch (error) {
        showNotification('Lỗi khi cập nhật thông báo', 'error');
    }
}

// Placeholder functions
function editProduct(id) {
    showNotification('Tính năng đang phát triển', 'info');
}

function deleteProduct(id) {
    if (confirm('Bạn có chắc muốn xóa sản phẩm này?')) {
        API.products.delete(id).then(() => {
            showNotification('Xóa sản phẩm thành công', 'success');
            loadProducts();
        }).catch(() => {
            showNotification('Lỗi khi xóa sản phẩm', 'error');
        });
    }
}

function editMachine(id) {
    showNotification('Tính năng đang phát triển', 'info');
}

function viewMachineSlots(id) {
    showNotification('Tính năng đang phát triển', 'info');
}

function viewOrder(id) {
    showNotification('Tính năng đang phát triển', 'info');
}

async function cancelOrder(id) {
    if (confirm('Bạn có chắc muốn hủy đơn hàng này?')) {
        try {
            await API.orders.cancel(id);
            showNotification('Hủy đơn hàng thành công', 'success');
            loadOrders();
        } catch (error) {
            showNotification('Lỗi khi hủy đơn hàng', 'error');
        }
    }
}

// Auto refresh notifications every 30 seconds
setInterval(() => {
    loadUnreadNotificationCount();
}, 30000);

