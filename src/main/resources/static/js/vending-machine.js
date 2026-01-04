// API Base URL
const API_BASE_URL = 'http://localhost:8080/api';

// Get machine ID from URL parameter or default to 1
const urlParams = new URLSearchParams(window.location.search);
const machineId = urlParams.get('machineId') || 1;

// State
let products = [];
let cart = [];
let currentOrder = null;
let paymentCheckInterval = null;

// Initialize
document.addEventListener('DOMContentLoaded', () => {
    loadMachineInfo();
    loadProducts();
    
    // Tự động refresh sản phẩm mỗi 30 giây để cập nhật sản phẩm mới
    setInterval(() => {
        console.log('Auto-refreshing products...');
        loadProducts();
    }, 30000); // 30 giây
});

// Load machine info
async function loadMachineInfo() {
    try {
        console.log(`Loading machine info for machineId: ${machineId}`);
        const response = await fetch(`${API_BASE_URL}/customer/machine/${machineId}`);
        
        if (!response.ok) {
            const errorData = await response.json().catch(() => ({ error: 'Unknown error' }));
            console.error('Machine info error:', errorData);
            document.getElementById('machine-name').textContent = 'Máy không tồn tại';
            document.getElementById('machine-location').textContent = `ID: ${machineId}`;
            return;
        }
        
        const machine = await response.json();
        console.log('Machine info loaded:', machine);
        const machineNameEl = document.getElementById('machine-name');
        const machineLocationEl = document.getElementById('machine-location');
        
        machineNameEl.textContent = machine.name || 'Máy bán nước';
        let locationText = machine.location || '';
        if (machine.isOnline !== undefined) {
            const statusIcon = machine.isOnline ? '🟢' : '🔴';
            const statusText = machine.isOnline ? 'Online' : 'Offline';
            locationText = locationText ? `${locationText} | ${statusIcon} ${statusText}` : `${statusIcon} ${statusText}`;
        }
        machineLocationEl.textContent = locationText;
    } catch (error) {
        console.error('Error loading machine info:', error);
        document.getElementById('machine-name').textContent = 'Lỗi tải thông tin máy';
        document.getElementById('machine-location').textContent = error.message || '';
    }
}

// Load available products
async function loadProducts() {
    const grid = document.getElementById('products-grid');
    
    try {
        console.log(`Loading products for machineId: ${machineId}`);
        console.log(`API URL: ${API_BASE_URL}/customer/machine/${machineId}/products`);
        
        const response = await fetch(`${API_BASE_URL}/customer/machine/${machineId}/products`);
        
        console.log('Response status:', response.status, response.statusText);
        
        if (!response.ok) {
            const errorText = await response.text();
            console.error('API Error Response:', errorText);
            throw new Error(`HTTP ${response.status}: ${response.statusText}`);
        }
        
        const data = await response.json();
        console.log('Raw API response:', data);
        
        if (!Array.isArray(data)) {
            console.error('Response is not an array:', typeof data, data);
            throw new Error('API trả về dữ liệu không đúng định dạng');
        }
        
        products = data;
        console.log(`Products loaded: ${products.length} items`, products);
        
        displayProducts();
    } catch (error) {
        console.error('Error loading products:', error);
        console.error('Error stack:', error.stack);
        
        grid.innerHTML = `
            <div class="loading">
                <i class="fas fa-exclamation-triangle"></i>
                <p><strong>Lỗi khi tải sản phẩm</strong></p>
                <p style="font-size: 0.875rem; margin-top: 0.5rem; color: var(--text-secondary);">
                    ${error.message || 'Lỗi không xác định'}
                </p>
                <p style="font-size: 0.875rem; margin-top: 1rem;">Vui lòng kiểm tra:</p>
                <ul style="text-align: left; display: inline-block; margin-top: 0.5rem; font-size: 0.875rem;">
                    <li>Máy có ID <strong>${machineId}</strong> có tồn tại không?</li>
                    <li>Máy có sản phẩm trong tồn kho không?</li>
                    <li>Backend API có đang chạy tại <strong>${API_BASE_URL}</strong> không?</li>
                    <li>Mở Console (F12) để xem chi tiết lỗi</li>
                </ul>
                <button class="btn btn-primary" onclick="location.reload()" style="margin-top: 1rem;">
                    <i class="fas fa-redo"></i> Thử lại
                </button>
            </div>
        `;
    }
}

// Display products
function displayProducts() {
    const grid = document.getElementById('products-grid');
    console.log('Displaying products:', products);
    
    if (!products || products.length === 0) {
        grid.innerHTML = `
            <div class="loading">
                <i class="fas fa-box-open"></i>
                <p>Không có sản phẩm nào trong máy này</p>
                <p style="font-size: 0.875rem; margin-top: 0.5rem; color: var(--text-secondary);">
                    Vui lòng thêm sản phẩm vào tồn kho của máy ${machineId} trong giao diện quản lý.
                </p>
            </div>
        `;
        return;
    }

    grid.innerHTML = products.map(product => `
        <div class="product-card ${!product.available ? 'out-of-stock' : ''}" 
             onclick="${product.available ? `addToCart(${product.id})` : ''}">
            <div class="product-image">
                ${product.imageUrl ? 
                    `<img src="${product.imageUrl}" alt="${product.name}">` : 
                    `<i class="fas fa-cube"></i>`
                }
            </div>
            <div class="product-name">${product.name}</div>
            <div class="product-price">${formatCurrency(product.currentPrice || product.basePrice)}</div>
            <div class="product-quantity">Còn: ${product.quantity} sản phẩm</div>
        </div>
    `).join('');
}

// Add to cart
function addToCart(productId) {
    const product = products.find(p => p.id === productId);
    if (!product || !product.available) return;

    const cartItem = cart.find(item => item.id === productId);
    if (cartItem) {
        cartItem.quantity += 1;
    } else {
        cart.push({
            id: product.id,
            name: product.name,
            price: product.currentPrice || product.basePrice,
            quantity: 1
        });
    }

    updateCart();
    showCart();
}

// Remove from cart
function removeFromCart(productId) {
    cart = cart.filter(item => item.id !== productId);
    updateCart();
    if (cart.length === 0) {
        hideCart();
    }
}

// Update quantity
function updateQuantity(productId, change) {
    const item = cart.find(item => item.id === productId);
    if (!item) return;

    item.quantity += change;
    if (item.quantity <= 0) {
        removeFromCart(productId);
    } else {
        updateCart();
    }
}

// Update cart display
function updateCart() {
    const cartItems = document.getElementById('cart-items');
    const cartTotal = document.getElementById('cart-total');
    
    if (cart.length === 0) {
        cartItems.innerHTML = '<p style="text-align: center; color: var(--text-secondary);">Giỏ hàng trống</p>';
        cartTotal.textContent = '0 đ';
        return;
    }

    cartItems.innerHTML = cart.map(item => `
        <div class="cart-item">
            <div class="cart-item-info">
                <div class="cart-item-name">${item.name}</div>
                <div class="cart-item-price">${formatCurrency(item.price)}/sản phẩm</div>
            </div>
            <div class="cart-item-quantity">
                <button class="quantity-btn" onclick="updateQuantity(${item.id}, -1)">
                    <i class="fas fa-minus"></i>
                </button>
                <span>${item.quantity}</span>
                <button class="quantity-btn" onclick="updateQuantity(${item.id}, 1)">
                    <i class="fas fa-plus"></i>
                </button>
            </div>
            <div class="cart-item-total">${formatCurrency(item.price * item.quantity)}</div>
            <button class="quantity-btn" onclick="removeFromCart(${item.id})" style="margin-left: 1rem;">
                <i class="fas fa-trash"></i>
            </button>
        </div>
    `).join('');

    const total = cart.reduce((sum, item) => sum + (item.price * item.quantity), 0);
    cartTotal.textContent = formatCurrency(total);
}

// Show/hide cart
function showCart() {
    document.getElementById('products-section').style.display = 'none';
    document.getElementById('cart-section').style.display = 'block';
    document.getElementById('payment-section').style.display = 'none';
    document.getElementById('success-section').style.display = 'none';
}

function hideCart() {
    document.getElementById('products-section').style.display = 'block';
    document.getElementById('cart-section').style.display = 'none';
}

function clearCart() {
    cart = [];
    updateCart();
    hideCart();
}

// Checkout
async function checkout() {
    if (cart.length === 0) {
        alert('Giỏ hàng trống!');
        return;
    }

    try {
        // Create order
        const orderItems = cart.map(item => ({
            productId: item.id,
            quantity: item.quantity,
            price: item.price
        }));

        console.log('Creating order with items:', orderItems);

        const orderResponse = await fetch(`${API_BASE_URL}/orders`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                machineId: parseInt(machineId),
                orderItems: orderItems
            })
        });

        if (!orderResponse.ok) {
            const errorText = await orderResponse.text();
            console.error('Order creation error:', errorText);
            throw new Error('Không thể tạo đơn hàng: ' + (errorText || orderResponse.statusText));
        }

        const order = await orderResponse.json();
        console.log('Order created:', order);
        currentOrder = order;

        // Create payment QR
        console.log('Creating payment QR for order:', order.id);
        const paymentResponse = await fetch(`${API_BASE_URL}/payments/create-qr`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                orderId: order.id,
                description: `Thanh toán đơn hàng ${order.orderCode}`
            })
        });

        if (!paymentResponse.ok) {
            const errorData = await paymentResponse.json().catch(() => ({ message: paymentResponse.statusText }));
            console.error('Payment QR creation error:', errorData);
            
            // Show detailed error message
            let errorMessage = 'Không thể tạo mã QR thanh toán';
            if (errorData.message) {
                errorMessage += ': ' + errorData.message;
            } else if (errorData.error) {
                errorMessage += ': ' + errorData.error;
            }
            
            // Check if it's a PayOS configuration issue
            if (errorMessage.includes('client-id') || errorMessage.includes('api-key') || 
                errorMessage.includes('PayOS') || paymentResponse.status === 500) {
                errorMessage += '\n\nLưu ý: PayOS chưa được cấu hình. Vui lòng cấu hình PayOS credentials trong application.yml hoặc sử dụng chế độ demo.';
            }
            
            alert(errorMessage);
            return;
        }

        const payment = await paymentResponse.json();
        console.log('Payment QR created:', payment);
        showPayment(payment, order);

    } catch (error) {
        console.error('Error during checkout:', error);
        alert('Lỗi: ' + error.message);
    }
}

// Show payment screen
function showPayment(payment, order) {
    document.getElementById('products-section').style.display = 'none';
    document.getElementById('cart-section').style.display = 'none';
    document.getElementById('payment-section').style.display = 'block';
    document.getElementById('success-section').style.display = 'none';

    document.getElementById('order-code').textContent = order.orderCode;
    document.getElementById('payment-total').textContent = formatCurrency(order.totalAmount);

    // Check if it's demo mode
    const isDemoMode = payment.qrCode && payment.qrCode.includes('DEMO') || 
                       payment.checkoutUrl && payment.checkoutUrl.startsWith('javascript:');

    // Display QR code with amount
    const qrDisplay = document.getElementById('qr-code-display');
    const amountText = formatCurrency(order.totalAmount);
    
    console.log('Payment QR Code:', payment.qrCode);
    console.log('Is Demo Mode:', isDemoMode);
    
    if (payment.qrCode) {
        // Tạo img element với error handling
        const img = document.createElement('img');
        img.src = payment.qrCode;
        img.alt = 'QR Code';
        img.className = 'qr-code-image';
        img.style.display = 'block';
        img.style.margin = '0 auto';
        
        img.onload = function() {
            console.log('QR Code image loaded successfully');
        };
        
        img.onerror = function() {
            console.error('Failed to load QR Code image');
            // Fallback: hiển thị text thay vì image
            img.style.display = 'none';
            const fallback = document.createElement('div');
            fallback.style.cssText = 'width: 250px; height: 280px; background: #f3f4f6; border: 2px solid #e5e7eb; border-radius: 8px; display: flex; flex-direction: column; align-items: center; justify-content: center; padding: 1rem; margin: 0 auto;';
            fallback.innerHTML = `
                <div style="font-size: 16px; font-weight: 600; color: #1f2937; margin-bottom: 0.5rem;">DEMO/TEST</div>
                <div style="font-size: 12px; color: #6b7280; margin-bottom: 1rem;">Mã này thanh toán</div>
                <div style="width: 200px; height: 2px; background: #e5e7eb; margin-bottom: 1rem;"></div>
                <div style="font-size: 14px; color: #64748b; margin-bottom: 0.5rem;">Số tiền:</div>
                <div style="font-size: 20px; font-weight: 700; color: #4f46e5;">${amountText}</div>
            `;
            qrDisplay.querySelector('.qr-code-wrapper').appendChild(fallback);
        };
        
        if (isDemoMode) {
            qrDisplay.innerHTML = `
                <div class="qr-code-wrapper">
                    <div class="qr-amount-label">
                        <i class="fas fa-money-bill-wave"></i>
                        <span class="qr-amount-text">${amountText}</span>
                    </div>
                </div>
            `;
            qrDisplay.querySelector('.qr-code-wrapper').appendChild(img);
            qrDisplay.innerHTML += `
                <p style="margin-top: 1rem; color: var(--warning-color); font-weight: 600;">
                    <i class="fas fa-info-circle"></i> CHẾ ĐỘ DEMO
                </p>
                <p style="font-size: 0.875rem; color: var(--text-secondary);">
                    PayOS chưa được cấu hình. Thanh toán sẽ tự động thành công sau 3 giây.
                </p>
            `;
            // Auto simulate payment success after 3 seconds in demo mode
            setTimeout(() => {
                simulateDemoPayment(order.id);
            }, 3000);
        } else {
            qrDisplay.innerHTML = `
                <div class="qr-code-wrapper">
                    <div class="qr-amount-label">
                        <i class="fas fa-money-bill-wave"></i>
                        <span class="qr-amount-text">${amountText}</span>
                    </div>
                </div>
            `;
            qrDisplay.querySelector('.qr-code-wrapper').appendChild(img);
        }
    } else {
        qrDisplay.innerHTML = '<p>Đang tải QR code...</p>';
    }

    // Checkout URL
    const checkoutUrl = document.getElementById('checkout-url');
    if (payment.checkoutUrl) {
        if (isDemoMode) {
            checkoutUrl.href = '#';
            checkoutUrl.onclick = (e) => {
                e.preventDefault();
                simulateDemoPayment(order.id);
            };
            checkoutUrl.innerHTML = '<i class="fas fa-check"></i> Thanh toán Demo (Tự động)';
        } else {
            checkoutUrl.href = payment.checkoutUrl;
        }
    }

    // Start checking payment status (only if not demo mode)
    if (!isDemoMode) {
        startPaymentStatusCheck(order.id);
    }
}

// Simulate demo payment
async function simulateDemoPayment(orderId) {
    try {
        console.log('Simulating demo payment for order:', orderId);
        
        // Update payment status to PAID
        const response = await fetch(`${API_BASE_URL}/payments/status/${orderId}`);
        const payment = await response.json();
        
        // In demo mode, we'll just show success directly
        // (In real implementation, you might want to update the payment status via API)
        showSuccess({ order: currentOrder });
    } catch (error) {
        console.error('Error simulating demo payment:', error);
        // Still show success in demo mode
        showSuccess({ order: currentOrder });
    }
}

// Check payment status
async function checkPaymentStatus(orderId) {
    try {
        const response = await fetch(`${API_BASE_URL}/payments/status/${orderId}`);
        const payment = await response.json();

        if (payment.status === 'PAID') {
            stopPaymentStatusCheck();
            showSuccess(payment);
        }
    } catch (error) {
        console.error('Error checking payment status:', error);
    }
}

// Start payment status check
function startPaymentStatusCheck(orderId) {
    paymentCheckInterval = setInterval(() => {
        checkPaymentStatus(orderId);
    }, 3000); // Check every 3 seconds
}

// Stop payment status check
function stopPaymentStatusCheck() {
    if (paymentCheckInterval) {
        clearInterval(paymentCheckInterval);
        paymentCheckInterval = null;
    }
}

// Show success screen
function showSuccess(payment) {
    document.getElementById('products-section').style.display = 'none';
    document.getElementById('cart-section').style.display = 'none';
    document.getElementById('payment-section').style.display = 'none';
    document.getElementById('success-section').style.display = 'block';

    if (currentOrder) {
        document.getElementById('success-order-code').textContent = currentOrder.orderCode;
        document.getElementById('success-amount').textContent = formatCurrency(currentOrder.totalAmount);
    }
    
    // Show dispensing animation
    showDispensingAnimation();
}

// Show dispensing animation
function showDispensingAnimation() {
    const successSection = document.getElementById('success-section');
    const successContent = successSection.querySelector('.success-content');
    
    // Add dispensing animation
    const dispensingDiv = document.createElement('div');
    dispensingDiv.id = 'dispensing-animation';
    dispensingDiv.innerHTML = `
        <div class="dispensing-animation">
            <div class="dispensing-icon">
                <i class="fas fa-box-open"></i>
            </div>
            <p style="margin-top: 1rem; font-size: 1.1rem; font-weight: 600;">
                Đang xả hàng...
            </p>
            <div class="dispensing-progress">
                <div class="progress-bar"></div>
            </div>
        </div>
    `;
    dispensingDiv.style.cssText = `
        text-align: center;
        padding: 2rem;
        margin-top: 1rem;
    `;
    
    // Insert after success info
    const successInfo = successContent.querySelector('.success-info');
    if (successInfo && successInfo.nextSibling) {
        successContent.insertBefore(dispensingDiv, successInfo.nextSibling);
    } else {
        successContent.appendChild(dispensingDiv);
    }
    
    // Simulate dispensing progress (3 seconds)
    let progress = 0;
    const progressBar = dispensingDiv.querySelector('.progress-bar');
    const interval = setInterval(() => {
        progress += 10;
        if (progressBar) {
            progressBar.style.width = `${progress}%`;
        }
        if (progress >= 100) {
            clearInterval(interval);
            setTimeout(() => {
                dispensingDiv.innerHTML = `
                    <div style="color: var(--success-color); font-size: 1.2rem; margin-top: 1rem;">
                        <i class="fas fa-check-circle"></i>
                        <p style="margin-top: 0.5rem; font-weight: 600;">Xả hàng thành công!</p>
                    </div>
                `;
            }, 500);
        }
    }, 300);
}

// Cancel payment
async function cancelPayment() {
    if (!currentOrder) return;

    if (confirm('Bạn có chắc muốn hủy đơn hàng này?')) {
        try {
            await fetch(`${API_BASE_URL}/orders/${currentOrder.id}/cancel`, {
                method: 'PUT'
            });
            stopPaymentStatusCheck();
            resetMachine();
        } catch (error) {
            console.error('Error canceling order:', error);
            alert('Lỗi khi hủy đơn hàng');
        }
    }
}

// Reset machine
function resetMachine() {
    cart = [];
    currentOrder = null;
    stopPaymentStatusCheck();
    
    document.getElementById('products-section').style.display = 'block';
    document.getElementById('cart-section').style.display = 'none';
    document.getElementById('payment-section').style.display = 'none';
    document.getElementById('success-section').style.display = 'none';
    
    loadProducts();
}

// Refresh products
function refreshProducts() {
    console.log('Manual refresh triggered');
    loadProducts();
    showNotification('Đang làm mới danh sách sản phẩm...', 'info');
}

// Show notification
function showNotification(message, type = 'info') {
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
        max-width: 300px;
    `;
    document.body.appendChild(notification);
    setTimeout(() => {
        notification.style.animation = 'slideOut 0.3s';
        setTimeout(() => notification.remove(), 300);
    }, 3000);
}

// Format currency
function formatCurrency(amount) {
    if (!amount || isNaN(amount)) {
        return '0 ₫';
    }
    return new Intl.NumberFormat('vi-VN', {
        style: 'currency',
        currency: 'VND'
    }).format(amount);
}

