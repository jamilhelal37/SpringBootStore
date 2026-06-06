package com.codewithmosh.store.payments;

import com.codewithmosh.store.Services.AuthService;
import com.codewithmosh.store.Services.CartService;
import com.codewithmosh.store.Exceptions.CartEmptyException;
import com.codewithmosh.store.Exceptions.CartNotFoundException;
import com.codewithmosh.store.entities.Order;
import com.codewithmosh.store.repositories.CartRepository;
import com.codewithmosh.store.repositories.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
public class CheckoutService {
    private final CartService cartService;
    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;
    private final AuthService authService;
    private final PaymentGateway paymentGateway;


    @Transactional
    public CheckoutResponse checkout(CheckoutRequest request) {
        var cart = cartRepository.getCartWithItems(request.getCartId()).orElse(null);
        if (cart== null) {
            throw new CartNotFoundException();
        }
        if (cart.isEmpty()) {
            throw new CartEmptyException();
        }
        var order = Order.fromCart(cart,authService.getCurrentUser());
        orderRepository.save(order);
        // create
       try {
           var session = paymentGateway.createCheckoutSession(order);
           cartService.clearCart(cart.getId());

           return new CheckoutResponse(order.getId(),session.getCheckoutUrl());
       }
       catch (PaymentExcpetion ex) {
           orderRepository.delete(order);
           throw ex;
       }
    }
    public void handleWebhookEvent(WebhookRequest request) {
        paymentGateway.pareWebhookRequest(request)
                .ifPresent(paymentResult -> {

                    var order = orderRepository.findById(paymentResult.getOrderId()).orElseThrow();
                    order.setStatus(paymentResult.getStatus());
                    orderRepository.save(order);
                });


    }



}
