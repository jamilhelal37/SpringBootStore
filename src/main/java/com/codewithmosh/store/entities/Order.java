package com.codewithmosh.store.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;


    @ManyToOne
    @JoinColumn(name = "customer_id")
    private User customer;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private OrderStatus status;


    @Column(name = "created_at", updatable = false,insertable = false)
    private LocalDateTime createdAt;

    @NotNull
    @Column(name = "total_pirce")
    private BigDecimal totalPirce;

    @OneToMany(mappedBy = "order",cascade = {CascadeType.PERSIST, CascadeType.REMOVE})
    private Set<OrderItem> Items = new LinkedHashSet<>();

    public static Order fromCart(Cart cart,User customer){
        var order =new Order();
        order.setCustomer(customer);
        order.setStatus(OrderStatus.PENDING);
        order.setTotalPirce(cart.getTotalPrice());
        cart.getItems().forEach(
                item -> {
                    var orderItem = new OrderItem(order,item.getProduct(),item.getQuantity());
                    order.Items.add(orderItem);
                }
        );
        return order;

    }

    public BigDecimal getTotalPrice(){
        return Items.stream().map(OrderItem::getTotalPrice).reduce(BigDecimal.ZERO,BigDecimal::add);
    }

    public boolean isPlacedBy(User customer){
        return this.customer.equals(customer);
    }


}