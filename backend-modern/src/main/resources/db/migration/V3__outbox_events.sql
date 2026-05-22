create table outbox_event (
    id             bigint       not null auto_increment primary key,
    aggregate_type varchar(64)  not null,
    aggregate_id   bigint       not null,
    event_type     varchar(64)  not null,
    payload        varchar(4000) not null,
    status         varchar(20)  not null,
    created_at     timestamp    not null,
    published_at   timestamp
);

create index ix_outbox_status on outbox_event (status);
