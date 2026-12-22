-- Migración Cuido · Correcciones 2026-12-19
-- Ejecutar en Supabase -> SQL Editor -> Run (idempotente)

-- 1. Autorización de tratamiento de datos personales (Ley 1581 de 2012)
alter table profiles add column if not exists data_auth_accepted_at timestamptz;
alter table profiles add column if not exists data_auth_version text;
alter table profiles add column if not exists data_auth_role text;
alter table profiles add column if not exists data_auth_platform text;

-- 2. Trigger thread_key en chat_messages (mantiene restricción NOT NULL intacta)
create or replace function public.set_chat_message_thread_key()
returns trigger
language plpgsql
security definer
as $$
declare
  v_cli uuid;
  v_cg uuid;
begin
  if new.thread_key is null or btrim(new.thread_key) = '' then
    select cliente_id, cuidador_id into v_cli, v_cg
    from public.conversations
    where id = new.conversation_id;
    if v_cli is not null and v_cg is not null then
      new.thread_key := v_cli::text || '__' || v_cg::text;
    elsif new.conversation_id is not null then
      new.thread_key := new.conversation_id::text;
    end if;
  end if;
  return new;
end;
$$;

drop trigger if exists trg_set_chat_message_thread_key on public.chat_messages;
create trigger trg_set_chat_message_thread_key
before insert on public.chat_messages
for each row execute function public.set_chat_message_thread_key();

-- 3. Alertas anti-fuga para revisión de administración
create table if not exists anti_bypass_alerts(
  id uuid primary key default gen_random_uuid(),
  user_id uuid references profiles(id) on delete set null,
  user_name text,
  user_email text,
  user_role text,
  conversation_id text,
  conversation_type text default 'cuidador',
  message_text text not null,
  detected_reason text,
  platform text default 'web',
  creado_en timestamptz default now()
);
create index if not exists anti_bypass_alerts_created_idx on anti_bypass_alerts(creado_en desc);

grant select, insert on table public.anti_bypass_alerts to authenticated;
alter table anti_bypass_alerts enable row level security;

drop policy if exists "anti_bypass_select" on anti_bypass_alerts;
drop policy if exists "anti_bypass_insert" on anti_bypass_alerts;
create policy "anti_bypass_select" on anti_bypass_alerts for select
  using(public.is_cuido_admin());
create policy "anti_bypass_insert" on anti_bypass_alerts for insert to authenticated
  with check(auth.uid() = user_id);

do $$
begin
  execute 'alter publication supabase_realtime add table public.anti_bypass_alerts';
exception when duplicate_object then
  null;
end $$;
