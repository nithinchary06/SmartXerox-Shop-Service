package com.smartxerox.queue.client;

import com.smartxerox.queue.dto.PaymentSnapshot;
import com.smartxerox.payment.service.PaymentService;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class PaymentClient {
    private final PaymentService payments;
    public PaymentClient(PaymentService payments) { this.payments = payments; }
    public PaymentSnapshot getByOrder(String orderId) {
        try {
            var p = payments.getByOrderInternal(UUID.fromString(orderId));
            return new PaymentSnapshot(p.paymentId(), p.orderId(), p.status().name(), p.gateway(), p.gatewayPaymentId());
        } catch (RuntimeException e) {
            throw new QueueExternalServiceException("Payment module lookup failed", e);
        }
    }
    public void refund(String paymentId) {
        try { payments.refund(UUID.fromString(paymentId)); }
        catch (RuntimeException e) { throw new QueueExternalServiceException("Payment module refund failed", e); }
    }
}
