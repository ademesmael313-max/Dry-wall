-- CeilingCraft: "Request this design" contact settings & design codes
-- Run AFTER schema.sql in Supabase Dashboard -> SQL Editor

-- 1. Add short unique code to designs (e.g., CC-101)
alter table public.designs
    add column if not exists code text;

create unique index if not exists idx_designs_code
    on public.designs (code)
    where code is not null;

-- 2. Singleton contact_settings table
create table if not exists public.contact_settings (
    id integer primary key default 1 check (id = 1),
    whatsapp_number text not null default '',
    whatsapp_enabled boolean not null default false,
    telegram_username text not null default '',
    telegram_enabled boolean not null default false,
    phone_number text not null default '',
    phone_enabled boolean not null default false,
    updated_at timestamptz not null default now()
);

-- Seed the single row (id = 1)
insert into public.contact_settings (id)
values (1)
on conflict (id) do nothing;

-- Auto-update timestamp
drop trigger if exists contact_settings_set_updated_at on public.contact_settings;
create trigger contact_settings_set_updated_at
    before update on public.contact_settings
    for each row execute function public.set_updated_at();

-- 3. Row Level Security: everyone can read, only admin can write
alter table public.contact_settings enable row level security;

create policy "Public can read contact settings"
    on public.contact_settings
    for select
    to anon, authenticated
    using (true);

create policy "Admins can insert contact settings"
    on public.contact_settings
    for insert
    to authenticated
    with check (public.is_admin());

create policy "Admins can update contact settings"
    on public.contact_settings
    for update
    to authenticated
    using (public.is_admin())
    with check (public.is_admin());

create policy "Admins can delete contact settings"
    on public.contact_settings
    for delete
    to authenticated
    using (public.is_admin());
