create table beneficiaries (
    id uuid primary key, owner uuid not null, created_at timestamptz not null,
    nickname varchar(100) not null, target_account_id uuid not null, unique(owner, target_account_id)
);
create index beneficiaries_owner_time on beneficiaries(owner, created_at desc);
