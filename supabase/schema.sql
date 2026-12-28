-- CeilingCraft Database Schema & Row Level Security (RLS)
-- Run this in Supabase Dashboard -> SQL Editor -> New Query

create extension if not exists "pgcrypto";

-- 1. Profiles table to track admin role safely on the server
create table if not exists public.profiles (
    id uuid primary key references auth.users (id) on delete cascade,
    email text,
    role text not null default 'user' check (role in ('user', 'admin')),
    created_at timestamptz not null default now()
);

alter table public.profiles enable row level security;

create policy "Users can read own profile"
    on public.profiles
    for select
    to authenticated
    using (auth.uid() = id);

-- Helper function: true only if the current authenticated user is an admin
create or replace function public.is_admin()
returns boolean
language sql
stable
security definer
set search_path = public
as $$
    select exists (
        select 1
        from public.profiles
        where id = auth.uid()
          and role = 'admin'
    );
$$;

-- Automatically create a profile row whenever a new auth user signs up
create or replace function public.handle_new_user()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
begin
    insert into public.profiles (id, email, role)
    values (new.id, new.email, 'user')
    on conflict (id) do nothing;
    return new;
end;
$$;

drop trigger if exists on_auth_user_created on auth.users;
create trigger on_auth_user_created
    after insert on auth.users
    for each row execute function public.handle_new_user();

-- 2. Designs catalog table
create table if not exists public.designs (
    id uuid primary key default gen_random_uuid(),
    title text not null check (char_length(title) >= 3),
    description text not null,
    room text not null check (room in (
        'LIVING_ROOM', 'BEDROOM', 'KITCHEN', 'OFFICE', 'HALL', 'CORRIDOR', 'COMMERCIAL'
    )),
    style text not null check (style in (
        'MODERN', 'CLASSIC', 'MINIMAL', 'COFFERED', 'TRAY', 'CURVED', 'LED_COVE'
    )),
    difficulty text not null check (difficulty in (
        'BEGINNER', 'INTERMEDIATE', 'ADVANCED'
    )),
    estimated_time text not null,
    image_urls text[] not null default '{}',
    video_url text not null default '',
    materials text[] not null default '{}',
    tools text[] not null default '{}',
    steps jsonb not null default '[]'::jsonb,
    safety_tips text[] not null default '{}',
    is_featured boolean not null default false,
    is_published boolean not null default false,
    created_by uuid references auth.users (id) on delete set null,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create index if not exists idx_designs_published on public.designs (is_published);
create index if not exists idx_designs_room on public.designs (room);
create index if not exists idx_designs_style on public.designs (style);

-- Auto-update updated_at timestamp
create or replace function public.set_updated_at()
returns trigger
language plpgsql
as $$
begin
    new.updated_at = now();
    return new;
end;
$$;

drop trigger if exists designs_set_updated_at on public.designs;
create trigger designs_set_updated_at
    before update on public.designs
    for each row execute function public.set_updated_at();

-- 3. Row Level Security on designs
alter table public.designs enable row level security;

-- Anyone (even signed-out users) may read published designs
create policy "Public can read published designs"
    on public.designs
    for select
    to anon, authenticated
    using (is_published = true);

-- Only admins may read unpublished (draft) designs
create policy "Admins can read all designs"
    on public.designs
    for select
    to authenticated
    using (public.is_admin());

-- Only admins may insert, update, or delete designs
create policy "Admins can insert designs"
    on public.designs
    for insert
    to authenticated
    with check (public.is_admin());

create policy "Admins can update designs"
    on public.designs
    for update
    to authenticated
    using (public.is_admin())
    with check (public.is_admin());

create policy "Admins can delete designs"
    on public.designs
    for delete
    to authenticated
    using (public.is_admin());
