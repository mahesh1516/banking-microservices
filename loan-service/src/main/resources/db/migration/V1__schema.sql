create table loans (
    id uuid primary key, owner uuid not null, created_at timestamptz not null,
    principal numeric(16,2) not null check (principal >= 100), currency varchar(3) not null, term_months integer not null check(term_months between 3 and 360), status varchar(20) not null, version bigint not null
);
create index loans_owner_time on loans(owner, created_at desc);
