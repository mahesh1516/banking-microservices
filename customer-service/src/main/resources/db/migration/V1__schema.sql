create table customers (
    id uuid primary key, owner uuid not null, created_at timestamptz not null,
    full_name varchar(100) not null, email varchar(200) not null, phone varchar(24) not null
);
create index customers_owner_time on customers(owner, created_at desc);
