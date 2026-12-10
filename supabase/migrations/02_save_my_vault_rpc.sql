
create or replace function public.save_my_vault(
    p_payload jsonb,
    p_expected_revision bigint
)
returns table (
    new_revision bigint,
    saved_at timestamptz
)
language plpgsql
security definer
set search_path = ''
as $$
declare
    v_user_id uuid;
begin
    v_user_id := auth.uid();

    if v_user_id is null then
        raise exception 'Authentication required';
    end if;

    if p_payload is null
       or jsonb_typeof(p_payload) <> 'object' then
        raise exception 'Invalid encrypted payload';
    end if;

    if octet_length(p_payload::text) > 2097152 then
        raise exception 'Payload exceeds 2 MB limit';
    end if;

    if p_expected_revision is null
       or p_expected_revision < 0 then
        raise exception 'Invalid revision';
    end if;

    if p_expected_revision = 0 then
        return query
        insert into public.nix_vaults (
            user_id,
            encrypted_payload,
            revision,
            updated_at
        )
        values (
            v_user_id,
            p_payload,
            1,
            now()
        )
        on conflict (user_id) do nothing
        returning revision, updated_at;

    else
        return query
        update public.nix_vaults
        set
            encrypted_payload = p_payload,
            revision = revision + 1,
            updated_at = now()
        where user_id = v_user_id
          and revision = p_expected_revision
        returning revision, updated_at;
    end if;

    if not found then
        raise exception 'Vault conflict: revision mismatch'
            using errcode = '40001';
    end if;
end;
$$;

revoke all on function public.save_my_vault(jsonb, bigint)
from public, anon;

grant execute on function public.save_my_vault(jsonb, bigint)
to authenticated;
