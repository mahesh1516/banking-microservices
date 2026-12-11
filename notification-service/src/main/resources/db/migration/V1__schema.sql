create table notification_entries (
    event_id uuid primary key, posting_id uuid not null, account_id uuid not null, owner uuid not null,
    delta numeric(18,2) not null, currency varchar(3) not null, kind varchar(20) not null, posted_at timestamptz not null
);
create index notification_entries_owner_time on notification_entries(owner,posted_at desc);
