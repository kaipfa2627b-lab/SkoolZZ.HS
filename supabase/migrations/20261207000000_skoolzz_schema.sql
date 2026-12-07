-- $koolZZ HS Supabase Schema, Storage & RLS Migration
-- Deployment: supabase db push (oder im Supabase SQL-Editor ausführen)

create table if not exists public.skoolzz_sync_records (
  record_id text primary key,
  owner_id uuid references auth.users(id) on delete cascade default auth.uid(),
  entity_type text not null,
  summary text not null default '',
  payload text,
  updated_at_millis bigint not null,
  device_owner text not null default '',
  created_at timestamptz not null default now()
);

-- Upgrade-Sicherheit, falls die Tabelle bereits aus einer früheren Version existiert:
alter table public.skoolzz_sync_records
  add column if not exists owner_id uuid references auth.users(id) on delete cascade default auth.uid();
alter table public.skoolzz_sync_records
  add column if not exists created_at timestamptz not null default now();

create index if not exists idx_skoolzz_sync_records_updated_at
  on public.skoolzz_sync_records (updated_at_millis desc);

create index if not exists idx_skoolzz_sync_records_entity_type
  on public.skoolzz_sync_records (entity_type);

create index if not exists idx_skoolzz_sync_records_owner_id
  on public.skoolzz_sync_records (owner_id);

alter table public.skoolzz_sync_records enable row level security;

drop policy if exists "skoolzz_authenticated_select" on public.skoolzz_sync_records;
create policy "skoolzz_authenticated_select"
  on public.skoolzz_sync_records
  for select
  to authenticated
  using (owner_id = auth.uid());

drop policy if exists "skoolzz_authenticated_insert" on public.skoolzz_sync_records;
create policy "skoolzz_authenticated_insert"
  on public.skoolzz_sync_records
  for insert
  to authenticated
  with check (owner_id = auth.uid());

drop policy if exists "skoolzz_authenticated_update" on public.skoolzz_sync_records;
create policy "skoolzz_authenticated_update"
  on public.skoolzz_sync_records
  for update
  to authenticated
  using (owner_id = auth.uid())
  with check (owner_id = auth.uid());

drop policy if exists "skoolzz_authenticated_delete" on public.skoolzz_sync_records;
create policy "skoolzz_authenticated_delete"
  on public.skoolzz_sync_records
  for delete
  to authenticated
  using (owner_id = auth.uid());

-- Gekoppelte Endgeräte (max. 4 aktive Endpunkte & Fern-Sperrung synchronisiert)
create table if not exists public.skoolzz_devices (
  owner_id uuid not null references auth.users(id) on delete cascade default auth.uid(),
  device_code text not null,
  device_name text not null,
  endpoint_type text not null,
  is_revoked boolean not null default false,
  last_seen_millis bigint not null default 0,
  updated_at timestamptz not null default now(),
  primary key (owner_id, device_code)
);

alter table public.skoolzz_devices enable row level security;

drop policy if exists "skoolzz_devices_owner_all" on public.skoolzz_devices;
create policy "skoolzz_devices_owner_all"
  on public.skoolzz_devices
  for all
  to authenticated
  using (owner_id = auth.uid())
  with check (owner_id = auth.uid());

-- Privater Storage-Bucket für verschlüsselte Scan- & Dokument-Backups (.enc)
insert into storage.buckets (id, name, public)
values ('skoolzz-scans', 'skoolzz-scans', false)
on conflict (id) do nothing;

drop policy if exists "skoolzz_scans_owner_select" on storage.objects;
create policy "skoolzz_scans_owner_select"
  on storage.objects
  for select
  to authenticated
  using (bucket_id = 'skoolzz-scans' and (storage.foldername(name))[1] = auth.uid()::text);

drop policy if exists "skoolzz_scans_owner_insert" on storage.objects;
create policy "skoolzz_scans_owner_insert"
  on storage.objects
  for insert
  to authenticated
  with check (bucket_id = 'skoolzz-scans' and (storage.foldername(name))[1] = auth.uid()::text);

drop policy if exists "skoolzz_scans_owner_delete" on storage.objects;
create policy "skoolzz_scans_owner_delete"
  on storage.objects
  for delete
  to authenticated
  using (bucket_id = 'skoolzz-scans' and (storage.foldername(name))[1] = auth.uid()::text);
