-- Dedicated project; no personal data seeded. Each row belongs to its author.
begin;
create table public.mahoraga_library (
 id uuid primary key default gen_random_uuid(),
 user_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
 title text not null check (char_length(title) between 1 and 160),
 body text not null check (char_length(body) between 1 and 8000),
 source_url text check (char_length(source_url) <= 2048),
 created_at timestamptz not null default now()
);
create table public.mahoraga_memory (
 id uuid primary key default gen_random_uuid(),
 user_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
 label text not null check (char_length(label) between 1 and 160),
 body text not null check (char_length(body) between 1 and 2000),
 created_at timestamptz not null default now()
);
alter table public.mahoraga_library enable row level security;
alter table public.mahoraga_memory enable row level security;
create index mahoraga_library_owner_idx on public.mahoraga_library(user_id,created_at);
create index mahoraga_memory_owner_idx on public.mahoraga_memory(user_id,created_at);
revoke all on public.mahoraga_library,public.mahoraga_memory from public,anon,authenticated;
grant select,insert,update,delete on public.mahoraga_library,public.mahoraga_memory to authenticated;
create policy library_select on public.mahoraga_library for select to authenticated using ((select auth.uid()) = user_id);
create policy library_insert on public.mahoraga_library for insert to authenticated with check ((select auth.uid()) = user_id);
create policy library_update on public.mahoraga_library for update to authenticated using ((select auth.uid()) = user_id) with check ((select auth.uid()) = user_id);
create policy library_delete on public.mahoraga_library for delete to authenticated using ((select auth.uid()) = user_id);
create policy memory_select on public.mahoraga_memory for select to authenticated using ((select auth.uid()) = user_id);
create policy memory_insert on public.mahoraga_memory for insert to authenticated with check ((select auth.uid()) = user_id);
create policy memory_update on public.mahoraga_memory for update to authenticated using ((select auth.uid()) = user_id) with check ((select auth.uid()) = user_id);
create policy memory_delete on public.mahoraga_memory for delete to authenticated using ((select auth.uid()) = user_id);
commit;
