package com.smartxerox.queue.client;

import com.smartxerox.queue.dto.OrderSnapshot;
import com.smartxerox.order.service.OrderService;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component("queueOrderClient")
public class OrderClient {
    private final OrderService orders;
    public OrderClient(OrderService orders) { this.orders = orders; }
    public OrderSnapshot getOrder(String orderId, String accessToken) {
        try {
            var o = orders.get(UUID.fromString(orderId), accessToken);
            var q = o.quote();
            return new OrderSnapshot(o.orderId(), o.shopId(), o.documentId(), o.documentSha256(),
                    o.status().name(), o.paymentStatus().name(),
                    new OrderSnapshot.QuoteSnapshot(q.currency(), q.documentPageCount(), q.selectedPageCount(),
                            q.copies(), q.color(), q.paperSize().name(), q.sides().name(), q.total().toPlainString()));
        } catch (RuntimeException e) {
            throw new QueueExternalServiceException("Order module lookup failed or access was denied", e);
        }
    }
    public void updateStatus(String orderId, String status) {
        try {
            orders.updateStatus(UUID.fromString(orderId), com.smartxerox.order.enums.OrderStatus.valueOf(status));
        } catch (RuntimeException e) {
            throw new QueueExternalServiceException("Order module status update failed", e);
        }
    }
}
