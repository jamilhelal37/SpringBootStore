package com.codewithmosh.store.payments;

import com.codewithmosh.store.Dtos.ErrorDto;
import com.codewithmosh.store.Exceptions.CartEmptyException;
import com.codewithmosh.store.Exceptions.CartNotFoundException;
import com.codewithmosh.store.repositories.OrderRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/checkout")
@RequiredArgsConstructor
class CheckoutController {

 private final CheckoutService checkoutService;
    private final OrderRepository orderRepository;


    @PostMapping
    public CheckoutResponse  checkout(@Valid @RequestBody CheckoutRequest request) {

            return checkoutService.checkout(request);

    }
    @PostMapping("/webhook")
    public void handleWebhook(@RequestHeader Map<String,String> headers,@RequestBody String payload) {
        checkoutService.handleWebhookEvent(new WebhookRequest(headers,payload));

    }


    @ExceptionHandler(PaymentExcpetion.class)
    public ResponseEntity<ErrorDto> handlePaymentExcpetion(Exception ex){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(
                            new ErrorDto("error  creating a checkout session")
                    );
        }


    @ExceptionHandler({CartEmptyException.class,CartNotFoundException.class})
    public ResponseEntity<ErrorDto> handleException(Exception ex){
        return ResponseEntity.status
                (HttpStatus.BAD_REQUEST).body(new ErrorDto(ex.getMessage()));
    }

}
