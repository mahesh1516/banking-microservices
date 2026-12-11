create table cards (
    id uuid primary key, owner uuid not null, created_at timestamptz not null,
    account_id uuid not null, kind varchar(20) not null, last_four varchar(4) not null, status varchar(20) not null, version bigint not null
);
create index cards_owner_time on cards(owner, created_at desc);
