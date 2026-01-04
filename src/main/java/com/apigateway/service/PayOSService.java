package com.apigateway.service;

import com.apigateway.dto.PayOSCreatePaymentResponse;
import com.apigateway.dto.PayOSPaymentRequest;
import com.apigateway.dto.PayOSWebhookData;
import com.apigateway.model.Order;
import com.apigateway.service.DispenseService;
import com.apigateway.model.PaymentTransaction;
import com.apigateway.model.PaymentTransactionStatus;
import com.apigateway.repository.OrderRepository;
import com.apigateway.repository.PaymentTransactionRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class PayOSService {

    private final PaymentTransactionRepository paymentTransactionRepository;
    private final OrderRepository orderRepository;
    private final DispenseService dispenseService;
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${payos.client-id}")
    private String clientId;

    @Value("${payos.api-key}")
    private String apiKey;

    @Value("${payos.checksum-key}")
    private String checksumKey;

    @Value("${payos.base-url}")
    private String baseUrl;

    @Value("${payos.webhook-url}")
    private String webhookUrl;

    @Value("${payos.cancel-url}")
    private String cancelUrl;

    @Value("${payos.return-url}")
    private String returnUrl;

    @Transactional
    public PaymentTransaction createPayment(PayOSPaymentRequest request) {
        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng với ID: " + request.getOrderId()));

        // Kiểm tra xem đã có transaction chưa
        PaymentTransaction existingTransaction = paymentTransactionRepository.findByOrder(order)
                .orElse(null);

        if (existingTransaction != null && existingTransaction.getStatus() == PaymentTransactionStatus.PENDING) {
            // Nếu đã có transaction pending và chưa hết hạn, trả về transaction cũ
            if (!existingTransaction.isExpired()) {
                return existingTransaction;
            } else {
                // Nếu đã hết hạn, cập nhật status
                existingTransaction.setStatus(PaymentTransactionStatus.EXPIRED);
                paymentTransactionRepository.save(existingTransaction);
            }
        }

        try {
            // Tạo order code cho PayOS (phải là số nguyên dương)
            long payosOrderCode = System.currentTimeMillis() % 1000000000L; // Giới hạn 9 chữ số

            // Kiểm tra nếu PayOS chưa được cấu hình (demo mode)
            boolean isDemoMode = "your-client-id".equals(clientId) || 
                                 "your-api-key".equals(apiKey) || 
                                 clientId == null || apiKey == null ||
                                 clientId.isEmpty() || apiKey.isEmpty();

            if (isDemoMode) {
                log.warn("PayOS chưa được cấu hình, sử dụng chế độ DEMO");
                // Tạo QR code demo với số tiền
                String formattedAmount = formatCurrency(order.getTotalAmount());
                String demoQRCode = generateDemoQRCode(formattedAmount);
                String demoCheckoutUrl = "javascript:alert('DEMO MODE: Thanh toán thành công!');";

                // Tạo payment transaction demo
                PaymentTransaction transaction = new PaymentTransaction();
                transaction.setOrder(order);
                transaction.setPayosCode(String.valueOf(payosOrderCode));
                transaction.setQrCode(demoQRCode);
                transaction.setCheckoutUrl(demoCheckoutUrl);
                transaction.setAmount(order.getTotalAmount());
                transaction.setDescription(request.getDescription() != null ? request.getDescription() : "Thanh toán đơn hàng " + order.getOrderCode() + " (DEMO)");
                transaction.setStatus(PaymentTransactionStatus.PENDING);

                PaymentTransaction savedTransaction = paymentTransactionRepository.save(transaction);
                log.info("Demo payment transaction created: {}", savedTransaction.getId());
                return savedTransaction;
            }

            // Tạo request body
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("orderCode", payosOrderCode);
            requestBody.put("amount", (long) (order.getTotalAmount() * 100)); // PayOS yêu cầu số tiền tính bằng xu
            requestBody.put("description", request.getDescription() != null ? request.getDescription() : "Thanh toán đơn hàng " + order.getOrderCode());
            requestBody.put("cancelUrl", cancelUrl);
            requestBody.put("returnUrl", returnUrl);
            requestBody.put("expiredAt", request.getExpiredAt() != null ? request.getExpiredAt() : 300); // 5 phút

            // Tạo checksum
            String data = String.format("amount=%d&cancelUrl=%s&description=%s&orderCode=%d&returnUrl=%s",
                    requestBody.get("amount"), cancelUrl, requestBody.get("description"), payosOrderCode, returnUrl);
            String checksum = createHMAC(data, checksumKey);

            requestBody.put("signature", checksum);

            // Gọi API PayOS
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("x-client-id", clientId);
            headers.set("x-api-key", apiKey);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            String url = baseUrl + "/v2/payment-requests";

            ResponseEntity<PayOSCreatePaymentResponse> response = restTemplate.exchange(
                    url, HttpMethod.POST, entity, PayOSCreatePaymentResponse.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                PayOSCreatePaymentResponse.PayOSData payosData = response.getBody().getData();

                // Tạo payment transaction
                PaymentTransaction transaction = new PaymentTransaction();
                transaction.setOrder(order);
                transaction.setPayosCode(String.valueOf(payosOrderCode));
                transaction.setQrCode(payosData.getQrCode());
                transaction.setCheckoutUrl(payosData.getCheckoutUrl());
                transaction.setAmount(order.getTotalAmount());
                transaction.setDescription(request.getDescription());
                transaction.setStatus(PaymentTransactionStatus.PENDING);

                try {
                    transaction.setPayosResponse(objectMapper.writeValueAsString(response.getBody()));
                } catch (Exception e) {
                    log.error("Error serializing PayOS response", e);
                }

                PaymentTransaction savedTransaction = paymentTransactionRepository.save(transaction);
                return savedTransaction;
            } else {
                throw new RuntimeException("Không thể tạo mã QR thanh toán từ PayOS");
            }
        } catch (Exception e) {
            log.error("Error creating PayOS payment", e);
            throw new RuntimeException("Lỗi khi tạo mã QR thanh toán: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public PaymentTransaction getPaymentStatus(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng với ID: " + orderId));

        PaymentTransaction transaction = paymentTransactionRepository.findByOrder(order)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giao dịch thanh toán cho đơn hàng này"));

        // Kiểm tra trạng thái từ PayOS nếu đang pending
        if (transaction.getStatus() == PaymentTransactionStatus.PENDING) {
            try {
                checkPaymentStatusFromPayOS(transaction);
            } catch (Exception e) {
                log.error("Error checking payment status from PayOS", e);
            }
        }

        return paymentTransactionRepository.findById(transaction.getId())
                .orElse(transaction);
    }

    @Transactional
    public void checkPaymentStatusFromPayOS(PaymentTransaction transaction) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("x-client-id", clientId);
            headers.set("x-api-key", apiKey);

            HttpEntity<Void> entity = new HttpEntity<>(headers);
            String url = baseUrl + "/v2/payment-requests/" + transaction.getPayosCode();

            ResponseEntity<PayOSCreatePaymentResponse> response = restTemplate.exchange(
                    url, HttpMethod.GET, entity, PayOSCreatePaymentResponse.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                // Cập nhật trạng thái dựa trên response
                // PayOS trả về code = 0 nghĩa là đã thanh toán
                if (response.getBody().getCode() == 0) {
                    transaction.setStatus(PaymentTransactionStatus.PAID);
                    transaction.setPaidAt(java.time.LocalDateTime.now());
                }
            }
        } catch (Exception e) {
            log.error("Error checking payment status from PayOS", e);
        }
    }

    @Transactional
    public void handleWebhook(String webhookData) {
        try {
            PayOSWebhookData webhook = objectMapper.readValue(webhookData, PayOSWebhookData.class);

            if ("00".equals(webhook.getCode()) && webhook.getData() != null) {
                String orderCode = webhook.getData().getOrderCode();
                PaymentTransaction transaction = paymentTransactionRepository.findByPayosCode(orderCode)
                        .orElse(null);

                if (transaction != null && transaction.getStatus() == PaymentTransactionStatus.PENDING) {
                    transaction.setStatus(PaymentTransactionStatus.PAID);
                    transaction.setPaidAt(java.time.LocalDateTime.now());
                    transaction.setWebhookData(webhookData);
                    paymentTransactionRepository.save(transaction);

                    // Cập nhật trạng thái đơn hàng
                    Order order = transaction.getOrder();
                    order.setPaymentStatus(com.apigateway.model.PaymentStatus.PAID);
                    if (order.getOrderStatus() == com.apigateway.model.OrderStatus.PENDING) {
                        order.setOrderStatus(com.apigateway.model.OrderStatus.PAID);
                    }
                    orderRepository.save(order);

                    // Tự động xả hàng sau khi thanh toán thành công
                    try {
                        dispenseService.dispenseOrder(order.getId(), false);
                    } catch (Exception e) {
                        log.error("Error auto-dispensing order after payment", e);
                        // Không throw exception để không ảnh hưởng đến việc xử lý thanh toán
                    }
                }
            }
        } catch (Exception e) {
            log.error("Error handling webhook", e);
            throw new RuntimeException("Lỗi xử lý webhook: " + e.getMessage());
        }
    }

    private String createHMAC(String data, String key) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKeySpec);
            byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new RuntimeException("Error creating HMAC", e);
        }
    }

    /**
     * Tạo QR code demo SVG với số tiền
     */
    private String generateDemoQRCode(String amount) {
        // Escape HTML entities và URL encode trong amount
        String escapedAmount = amount.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        
        // Tạo SVG với số tiền - sử dụng StringBuilder để tránh lỗi format
        StringBuilder svgBuilder = new StringBuilder();
        svgBuilder.append("<svg width=\"250\" height=\"280\" xmlns=\"http://www.w3.org/2000/svg\">");
        svgBuilder.append("<rect width=\"250\" height=\"280\" fill=\"#f3f4f6\" rx=\"8\"/>");
        svgBuilder.append("<rect x=\"10\" y=\"10\" width=\"230\" height=\"200\" fill=\"white\" rx=\"4\" stroke=\"#e5e7eb\" stroke-width=\"2\"/>");
        svgBuilder.append("<text x=\"125\" y=\"70\" font-family=\"Arial, sans-serif\" font-size=\"16\" font-weight=\"600\" fill=\"#1f2937\" text-anchor=\"middle\">DEMO/TEST</text>");
        svgBuilder.append("<text x=\"125\" y=\"90\" font-family=\"Arial, sans-serif\" font-size=\"12\" fill=\"#6b7280\" text-anchor=\"middle\">Mã này thanh toán</text>");
        svgBuilder.append("<rect x=\"25\" y=\"110\" width=\"200\" height=\"2\" fill=\"#e5e7eb\"/>");
        svgBuilder.append("<text x=\"125\" y=\"135\" font-family=\"Arial, sans-serif\" font-size=\"14\" font-weight=\"500\" fill=\"#64748b\" text-anchor=\"middle\">Số tiền:</text>");
        svgBuilder.append("<text x=\"125\" y=\"160\" font-family=\"Arial, sans-serif\" font-size=\"20\" font-weight=\"700\" fill=\"#4f46e5\" text-anchor=\"middle\">").append(escapedAmount).append("</text>");
        svgBuilder.append("<text x=\"125\" y=\"190\" font-family=\"Arial, sans-serif\" font-size=\"10\" fill=\"#9ca3af\" text-anchor=\"middle\">Quét mã để thanh toán</text>");
        svgBuilder.append("</svg>");
        
        String svg = svgBuilder.toString();
        
        // Sử dụng URL encoding thay vì base64 để đảm bảo browser render được
        try {
            String encoded = java.net.URLEncoder.encode(svg, StandardCharsets.UTF_8.toString())
                    .replace("+", "%20")
                    .replace("%0A", "")
                    .replace("%0D", "");
            return "data:image/svg+xml;charset=utf-8," + encoded;
        } catch (Exception e) {
            // Fallback to base64 nếu URL encoding fail
            String base64 = Base64.getEncoder().encodeToString(svg.getBytes(StandardCharsets.UTF_8));
            return "data:image/svg+xml;base64," + base64;
        }
    }

    /**
     * Format currency theo định dạng VND
     */
    private String formatCurrency(Double amount) {
        if (amount == null) {
            return "0 ₫";
        }
        java.text.NumberFormat formatter = java.text.NumberFormat.getNumberInstance(new java.util.Locale("vi", "VN"));
        return formatter.format(amount.longValue()) + " ₫";
    }
}

