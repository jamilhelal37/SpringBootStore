package com.codewithmosh.store.payments;

import com.codewithmosh.store.entities.Order;
import com.codewithmosh.store.entities.OrderItem;
import com.codewithmosh.store.entities.OrderStatus;
import com.stripe.exception.EventDataObjectDeserializationException;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.PaymentIntent;
import com.stripe.model.StripeObject;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@Service
public class StripePaymentGateway implements PaymentGateway{
    @Value("${websiteUrl}")
    private  String webSiteUrl ;
    @Value("${stripe.webhookSecretKey}")
    private String webhookSecretKey;

//    StripePaymentGateway(HttpStatus.BAD_REQUEST)
//
//    StripePaymentGateway();

    @Override
    public CheckoutSession createCheckoutSession(Order order) {

       try {
           var bulider = SessionCreateParams.builder()
                   .setMode(SessionCreateParams.Mode.PAYMENT)
                   .setSuccessUrl(webSiteUrl + "/checkout-success?orderId=" + order.getId())
                   .setCancelUrl(webSiteUrl + "/checkout-cancel")
                   .putMetadata("order_id", order.getId().toString())
                   .setPaymentIntentData(
                           SessionCreateParams.PaymentIntentData.builder()
                                   .putMetadata("order_id", order.getId().toString())
                                   .build()
                   );
           order.getItems().forEach(item -> {
               var lineItem = createLineItem(item);
               bulider.addLineItem(lineItem);
           });
           var session = Session.create(bulider.build());
           return new CheckoutSession(session.getUrl());
       }
       catch (StripeException ex)
       {
           throw new PaymentExcpetion("koko");
       }
    }

    @Override
    public Optional<PaymentResult> pareWebhookRequest(WebhookRequest request) {
        try {
            var signature = getHeader(request.getHeaders(), "stripe-signature");
            var payload = request.getPayload();
            var event = Webhook.constructEvent(payload, signature, webhookSecretKey);
            return switch (event.getType()) {
                case "payment_intent.succeeded" ->
                        Optional.of(new PaymentResult(extratOrderId(event), OrderStatus.PAID));
                case "payment_intent.payment_failed" ->
                        Optional.of(new PaymentResult(extratOrderId(event), OrderStatus.FAILED));
                default -> Optional.empty();
            };

        } catch (SignatureVerificationException ex) {
            throw new PaymentExcpetion("error");
        }
    }

    private String getHeader(Map<String, String> headers, String name) {
        return headers.entrySet()
                .stream()
                .filter(entry -> entry.getKey().toLowerCase(Locale.ROOT).equals(name))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(null);
    }


    private SessionCreateParams.LineItem createLineItem (OrderItem item){
                return SessionCreateParams.LineItem.builder()
                        .setQuantity(Long.valueOf(item.getQuantity()))
                        .setPriceData(
                                createPirceData(item)
                        ).build();
            }

            private SessionCreateParams.LineItem.PriceData createPirceData (OrderItem item){
                return SessionCreateParams.LineItem.PriceData.builder().setCurrency("usd")
                        .setUnitAmountDecimal(item.getUnitPrice().multiply(BigDecimal.valueOf(100)))
                        .setProductData(
                                createProductData(item))
                        .build();
            }

            private SessionCreateParams.LineItem.PriceData.ProductData createProductData (OrderItem item){
                return SessionCreateParams.LineItem.PriceData.ProductData.builder()
                        .setName(item.getProduct().getName())
                        .build();
            }


    private Long extratOrderId(Event event) {
        var deserializer = event.getDataObjectDeserializer();
        var stripeObject = deserializer.getObject().orElseGet(() -> deserializeUnsafe(deserializer));

        if (!(stripeObject instanceof PaymentIntent paymentIntent)) {
            throw new PaymentExcpetion("Expected PaymentIntent but got " + stripeObject.getClass().getSimpleName());
        }

        var orderId = paymentIntent.getMetadata().get("order_id");
        if (orderId == null || orderId.isBlank()) {
            throw new PaymentExcpetion("Stripe payment intent is missing order_id metadata");
        }

        try {
            return Long.valueOf(orderId);
        } catch (NumberFormatException ex) {
            throw new PaymentExcpetion("Invalid order_id metadata: " + orderId);
        }

    }

    private StripeObject deserializeUnsafe(EventDataObjectDeserializer deserializer) {
        try {
            return deserializer.deserializeUnsafe();
        } catch (EventDataObjectDeserializationException ex) {
            throw new PaymentExcpetion("Could not deserialize Stripe event data");
        }
    }

}
