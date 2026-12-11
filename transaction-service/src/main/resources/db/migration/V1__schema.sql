create table ledger_accounts (
    id uuid primary key, currency varchar(3) not null, balance numeric(24,2) not null
);
create table postings (
    id uuid primary key, actor uuid not null, request_key varchar(96) not null,
    source uuid, destination uuid, source_owner uuid, destination_owner uuid,
    amount numeric(18,2) not null check(amount>0), currency varchar(3) not null,
    kind varchar(20) not null, posted_at timestamptz not null,
    unique(actor,request_key), check(source is not null or destination is not null)
);
create table journal_lines (
    posting_id uuid not null references postings(id),
    ledger_account_id uuid not null references ledger_accounts(id),
    signed_amount numeric(18,2) not null check(signed_amount<>0),
    primary key(posting_id,ledger_account_id)
);
create table outbox (
    id uuid primary key, account_key varchar(36) not null, payload text not null,
    created_at timestamptz not null default now(), published_at timestamptz
);
create index outbox_pending on outbox(created_at,id) where published_at is null;
