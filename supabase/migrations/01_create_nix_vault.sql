
create table public.nix_vaults (
    user_id uuid primary key
        references auth.users(id) on delete cascade,

    encrypted_payload jsonb not null,

    revision bigint not null default 1,

    updated_at timestamptz not null default now()
);

alter table public.nix_vaults
enable row level security;

create policy "Users can read own vault"
on public.nix_vaults
for select
to authenticated
using (auth.uid() = user_id);

revoke all on public.nix_vaults from anon;
revoke insert, update, delete
on public.nix_vaults from authenticated;

grant select
on public.nix_vaults to authenticated;
