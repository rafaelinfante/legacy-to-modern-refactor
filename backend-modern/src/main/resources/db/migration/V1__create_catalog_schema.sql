create table category (
    id   bigint       not null auto_increment primary key,
    name varchar(255) not null,
    constraint uq_category_name unique (name)
);

create table customer (
    id         bigint       not null auto_increment primary key,
    email      varchar(255) not null,
    full_name  varchar(255) not null,
    created_at timestamp    not null,
    constraint uq_customer_email unique (email)
);

create table product (
    id             bigint        not null auto_increment primary key,
    sku            varchar(255)  not null,
    name           varchar(255)  not null,
    description    varchar(2000),
    price_cents    bigint        not null,
    stock_quantity integer       not null,
    active         char(1)       not null,
    category_id    bigint        not null,
    created_at     timestamp     not null,
    version        bigint        not null,
    constraint uq_product_sku unique (sku),
    constraint fk_product_category foreign key (category_id) references category (id)
);

create table orders (
    id          bigint      not null auto_increment primary key,
    customer_id bigint      not null,
    status      varchar(20) not null,
    placed_at   timestamp   not null,
    total_cents bigint      not null,
    version     bigint      not null,
    constraint fk_order_customer foreign key (customer_id) references customer (id)
);

create table order_item (
    id               bigint       not null auto_increment primary key,
    order_id         bigint       not null,
    product_id       bigint       not null,
    sku              varchar(255) not null,
    product_name     varchar(255) not null,
    quantity         integer      not null,
    unit_price_cents bigint       not null,
    constraint fk_item_order foreign key (order_id) references orders (id),
    constraint fk_item_product foreign key (product_id) references product (id)
);
