create table identities (
    id uuid primary key,
    username varchar(64) not null unique,
    password_hash varchar(100) not null,
    role varchar(20) not null check (role in ('CUSTOMER','ADMIN'))
);
