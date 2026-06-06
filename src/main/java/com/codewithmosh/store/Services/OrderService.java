package com.codewithmosh.store.Services;

import com.codewithmosh.store.Dtos.OrderDto;
import com.codewithmosh.store.Exceptions.OrderNotFoundException;
import com.codewithmosh.store.mappers.OrderMapper;
import com.codewithmosh.store.repositories.OrderRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@Service
@AllArgsConstructor
public class OrderService {
    private final AuthService authService;
    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    public List<OrderDto> getAllOrders() {
        var user = authService.getCurrentUser();
        var orders= orderRepository.getAllByCustomer(user);
        return orders.stream().map(orderMapper::toDto).toList();
    }

    public OrderDto getOrder ( Long orderID){
        var order = orderRepository
                .getOrderWithItems(orderID).orElseThrow(
                        OrderNotFoundException::new
                );
        var user = authService.getCurrentUser();
        if (!order.isPlacedBy(user) ) {
            throw new AccessDeniedException("You don't have access to this order");
        }
        return orderMapper.toDto(order);
    }
}
