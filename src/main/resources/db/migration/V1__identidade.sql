create table usuario (
    id varchar(36) primary key,
    nome varchar(80) not null,
    email varchar(254) not null unique,
    senha_hash varchar(100) not null,
    criado_em timestamp not null default current_timestamp
);

create table espaco (
    id varchar(36) primary key,
    nome varchar(80) not null,
    tipo varchar(20) not null
);

create table espaco_membro (
    espaco_id varchar(36) not null references espaco (id),
    usuario_id varchar(36) not null references usuario (id),
    papel varchar(20) not null,
    primary key (espaco_id, usuario_id)
);

create index idx_espaco_membro_usuario on espaco_membro (usuario_id);
