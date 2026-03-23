-- Smart Internship Tracker schema (Supabase Postgres)
-- Run via Flyway at backend startup.

create extension if not exists pgcrypto;

create table if not exists users (
    id uuid primary key default gen_random_uuid(),
    email text not null unique,
    created_at timestamptz not null default now()
);

create table if not exists applications (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null references users(id) on delete cascade,

    company_name text not null,
    role text not null,
    date_applied date not null,
    deadline timestamptz not null,

    stage text not null,
    -- Example stages:
    -- INTERESTED, APPLIED, INTERVIEWING, OFFER_REJECTED
    updated_at timestamptz not null default now(),
    last_reminded_at timestamptz null,

    created_at timestamptz not null default now(),
    constraint applications_stage_ck check (stage in ('INTERESTED','APPLIED','INTERVIEWING','OFFER_REJECTED'))
);

create index if not exists idx_applications_user_id on applications(user_id);
create index if not exists idx_applications_deadline on applications(deadline);
create index if not exists idx_applications_stage_deadline on applications(stage, deadline);

create table if not exists resume_documents (
    id uuid primary key default gen_random_uuid(),
    application_id uuid not null references applications(id) on delete cascade,
    original_filename text not null,
    content_type text null,
    stored_path text not null,
    uploaded_at timestamptz not null default now()
);

create index if not exists idx_resume_documents_application_id on resume_documents(application_id);

