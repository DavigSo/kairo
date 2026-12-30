create table cadastro_item (
    id varchar(36) primary key,
    espaco_id varchar(36) not null references espaco (id),
    tipo varchar(20) not null,
    dados varchar(20000) not null
);

create index idx_cadastro_item_espaco on cadastro_item (espaco_id);

create table reserva_espaco (
    espaco_id varchar(36) primary key references espaco (id),
    valor numeric(14, 2) not null
);
