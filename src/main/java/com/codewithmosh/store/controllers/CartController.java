package com.codewithmosh.store.controllers;

import com.codewithmosh.store.Dtos.AddItemToCartRequset;
import com.codewithmosh.store.Dtos.CartDto;
import com.codewithmosh.store.Dtos.CartItemDto;
import com.codewithmosh.store.Dtos.UpdateCartItemRequest;
import com.codewithmosh.store.Exceptions.CartNotFoundException;
import com.codewithmosh.store.Exceptions.ProductNotFoundException;
import com.codewithmosh.store.Services.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;
import java.util.UUID;
@Tag(name = "Carts")
@AllArgsConstructor
@RestController
@RequestMapping("/carts")
class CartController {
    private final CartService cartService;
    @Operation(summary = "Create a new cart")
    @PostMapping
    public ResponseEntity<CartDto> createCart(UriComponentsBuilder uriBuilder){
        var cartDto = cartService.createCart();
        var uri = uriBuilder.path("/carts/{id}").buildAndExpand(cartDto.getId()).toUri();
        return ResponseEntity.created(uri).body(cartDto);
    }
    @PostMapping("/{cartid}/items")
    public ResponseEntity<CartItemDto> addToCart(@Parameter(description = "id number") @PathVariable UUID cartid, @RequestBody AddItemToCartRequset request){
        var cartItemDto = cartService.addItemToCart(request.getProductId(),cartid);
        return ResponseEntity.status(HttpStatus.CREATED).body(cartItemDto);
    }
    @GetMapping("/{cartid}")
    public ResponseEntity<CartDto> getCart(@PathVariable UUID cartid){
       var cartDto = cartService.getCart(cartid);
       return ResponseEntity.ok(cartDto);
    }

    @PutMapping("/{cartId}/items/{productId}")
    public ResponseEntity<?> updateItem(@PathVariable(name = "cartId") UUID cartid,
                                                  @PathVariable(name = "productId") Long productid,
                                                  @Valid @RequestBody UpdateCartItemRequest request){

        var cartItemDto = cartService.updateItem(productid,cartid,request.getQuantity());
        return ResponseEntity.ok(cartItemDto);
    }

    @DeleteMapping("/{cartId}/items/{productId}")
    public ResponseEntity<?> deleteItem(@PathVariable(name = "cartId") UUID cartid,
                                                  @PathVariable(name = "productId") Long productid){
        cartService.deleteItem(productid,cartid);
        return ResponseEntity.noContent().build();
        }
        @DeleteMapping("/{cartId}/items")
        public ResponseEntity<?> clearCart(@PathVariable(name = "cartId") UUID cartid){
        cartService.clearCart(cartid);
        return ResponseEntity.noContent().build();

        }
        @ExceptionHandler(CartNotFoundException.class)
        public ResponseEntity<Map<String,String>> handleCartNotFound(){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error","Cart not found"));
        }
        @ExceptionHandler(ProductNotFoundException.class)
        public ResponseEntity<Map<String,String>> handleProductNotFound(){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error","Product not found in cart"));
        }

}
