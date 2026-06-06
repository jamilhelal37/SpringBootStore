create table carts
(
    id           binary(16) default (uuid_to_bin(uuid())) NOT NULL
        primary key,
    date_created date       default (curdate())         not null
);

create table cart_items
(
    id         bigint auto_increment
        primary key,
    cart_id    binary(16)    not null,
    product_id bigint        not null,
    quantity   int default 1 not null,
    constraint cart_items_pk_2
        unique (cart_id, product_id),
    constraint cart_items_carts_id_fk
        foreign key (cart_id) references carts (id),
    constraint cart_items_products_id_fk
        foreign key (product_id) references products (id)
            on delete cascade
);

