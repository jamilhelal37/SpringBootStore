package com.codewithmosh.store.payments;

import com.codewithmosh.store.entities.Order;

import java.util.Optional;

public interface PaymentGateway {
    CheckoutSession createCheckoutSession(Order order);
   Optional<PaymentResult>  pareWebhookRequest(WebhookRequest request);
}
