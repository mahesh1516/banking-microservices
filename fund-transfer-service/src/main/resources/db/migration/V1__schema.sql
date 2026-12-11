create table transfer_requests (
    id uuid primary key, owner uuid not null, request_key varchar(80) not null,
    source uuid not null, destination uuid, amount numeric(18,2) not null check(amount>0),
    description varchar(140) not null, posting uuid, created_at timestamptz not null default now(),
    unique(owner,request_key)
);
