package com.smartxerox.payment.client;

import com.smartxerox.payment.dto.OrderPaymentInfo;
import com.smartxerox.payment.enums.PaymentStatus;
import com.smartxerox.order.service.OrderService;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component("paymentOrderClient")
public class OrderClient {
    private final OrderService orders;
    public OrderClient(OrderService orders) { this.orders = orders; }

    public OrderPaymentInfo getOrder(String orderId, String accessToken) {
        try {
            var order = orders.get(UUID.fromString(orderId), accessToken);
            return new OrderPaymentInfo(order.orderId(), order.status().name(),
                    PaymentStatus.valueOf(order.paymentStatus().name()),
                    new OrderPaymentInfo.QuoteInfo(order.quote().currency(), order.quote().total()));
        } catch (RuntimeException e) {
            throw new PaymentExternalServiceException("Order module lookup failed or access was denied", e);
        }
    }

    public void updatePayment(String orderId, PaymentStatus status) {
        try {
            orders.updatePayment(UUID.fromString(orderId),
                    com.smartxerox.order.enums.PaymentStatus.valueOf(status.name()));
        } catch (RuntimeException e) {
            throw new PaymentExternalServiceException("Order module payment update failed", e);
        }
    }
}
