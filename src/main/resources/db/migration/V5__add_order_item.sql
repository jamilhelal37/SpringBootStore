create table order_ietms
(
    id          bigint auto_increment
        primary key,
    order_id    bigint         not null,
    product_id  bigint         not null,
    unit_price  decimal(10, 2) not null,
    quantity    int            not null,
    total_price decimal(10, 2) not null,
    constraint order_ietms_orders_id_fk
        foreign key (order_id) references orders (id),
    constraint order_ietms_products_id_fk
        foreign key (product_id) references products (id)
);