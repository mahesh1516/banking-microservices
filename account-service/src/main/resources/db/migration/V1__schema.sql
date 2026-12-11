create table accounts (
    id uuid primary key, owner uuid not null, created_at timestamptz not null,
    kind varchar(20) not null, currency varchar(3) not null
);
create index accounts_owner_time on accounts(owner, created_at desc);
