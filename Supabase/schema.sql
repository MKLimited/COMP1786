-- COMP1786 Event Manager shared Supabase schema (coursework demonstration)
create extension if not exists pgcrypto;

create table if not exists public.events (
  id uuid primary key,
  name text not null,
  event_date date not null,
  location text not null,
  organiser text not null,
  event_type text not null check (event_type in ('Conference','Workshop','Seminar','Social','Other')),
  event_status text not null default 'Upcoming' check (event_status in ('Upcoming','Completed','Cancelled')),
  description text,
  contact_email text,
  contact_phone text,
  updated_at bigint not null
);

create table if not exists public.sessions (
  id uuid primary key,
  event_id uuid not null references public.events(id) on delete cascade,
  name text not null,
  session_time text not null,
  speaker text,
  room text,
  session_type text not null check (session_type in ('Workshop','Presentation','Panel Discussion','Networking','Keynote','Others')),
  description text,
  updated_at bigint not null
);

create index if not exists idx_events_event_date on public.events(event_date);
create index if not exists idx_events_organiser on public.events(organiser);
create index if not exists idx_sessions_event_id on public.sessions(event_id);

alter table public.events enable row level security;
alter table public.sessions enable row level security;

-- Demo policy for public event browsing. Public can read event and session information.
drop policy if exists "Public can read events" on public.events;
create policy "Public can read events" on public.events for select to anon, authenticated using (true);
drop policy if exists "Public can read sessions" on public.sessions;
create policy "Public can read sessions" on public.sessions for select to anon, authenticated using (true);

-- Coursework demo: allow anonymous admin upload of public, non-sensitive event data.
-- For production, replace these write policies with Supabase Auth and an admin role.
drop policy if exists "Demo can insert events" on public.events;
create policy "Demo can insert events" on public.events for insert to anon, authenticated with check (true);
drop policy if exists "Demo can update events" on public.events;
create policy "Demo can update events" on public.events for update to anon, authenticated using (true) with check (true);
drop policy if exists "Demo can insert sessions" on public.sessions;
create policy "Demo can insert sessions" on public.sessions for insert to anon, authenticated with check (true);
drop policy if exists "Demo can update sessions" on public.sessions;
create policy "Demo can update sessions" on public.sessions for update to anon, authenticated using (true) with check (true);

-- Match SQL privileges to the coursework client operations (public read + admin demo upsert).
grant usage on schema public to anon, authenticated;
grant select, insert, update on table public.events to anon, authenticated;
grant select, insert, update on table public.sessions to anon, authenticated;
