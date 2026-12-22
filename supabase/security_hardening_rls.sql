-- Endurecimiento de Privacidad y RLS · Cuido (Supabase SQL Editor)
-- Objetivo: que NINGÚN perfil ni usuario anónimo pueda leer datos privados de otro perfil.
-- Ejecutar en Supabase -> SQL Editor -> Run (idempotente)

begin;

-- 0. Reemplazar is_cuido_admin() para evitar recursión infinita (NO consultar profiles).
--    Usa únicamente el email firmado en el JWT de Supabase Auth.
create or replace function public.is_cuido_admin()
returns boolean
language sql
stable
security definer
set search_path = public
as $$
  select lower(coalesce(auth.jwt() ->> 'email', '')) = 'agencyarcadian@gmail.com';
$$;

-- 1. PROFILES: cada usuario lee y edita SOLO su propio perfil (o admin).
--    Nunca exponer correo, celular, whatsapp ni pruebas de autorización a terceros/anon.
--    Además revocamos SELECT directo al rol anon para que no exista consulta pública.
drop policy if exists "profiles_select" on public.profiles;
drop policy if exists "profiles_own" on public.profiles;
drop policy if exists "profiles_insert" on public.profiles;
drop policy if exists "profiles_update" on public.profiles;
drop policy if exists "profiles_delete" on public.profiles;

create policy "profiles_select" on public.profiles
  for select to authenticated
  using (auth.uid() = id or public.is_cuido_admin());
create policy "profiles_insert" on public.profiles
  for insert to authenticated
  with check (auth.uid() = id or public.is_cuido_admin());
create policy "profiles_update" on public.profiles
  for update to authenticated
  using (auth.uid() = id or public.is_cuido_admin())
  with check (auth.uid() = id or public.is_cuido_admin());
create policy "profiles_delete" on public.profiles
  for delete to authenticated
  using (auth.uid() = id or public.is_cuido_admin());

revoke all on table public.profiles from anon;
grant select, insert, update, delete on table public.profiles to authenticated;

-- 2. CHAT_MESSAGES: validar que quien inserta sea realmente cliente o cuidador de ESA conversación.
drop policy if exists "msg_insert" on public.chat_messages;
create policy "msg_insert" on public.chat_messages
  for insert
  with check (
    auth.uid() = autor_id
    and exists (
      select 1
      from public.conversations cv
      where cv.id = conversation_id
        and (
          cv.cliente_id = auth.uid()
          or exists (
            select 1
            from public.caregivers c
            where c.id = cv.cuidador_id
              and c.profile_id = auth.uid()
          )
        )
    )
  );

-- 3. CONVERSATIONS: impedir que un cliente cree chat sin solicitud o con el ID de otro.
drop policy if exists "conv_all" on public.conversations;
drop policy if exists "conv_select" on public.conversations;
drop policy if exists "conv_insert" on public.conversations;
drop policy if exists "conv_update" on public.conversations;
create policy "conv_select" on public.conversations
  for select using (
    auth.uid() = cliente_id
    or exists (select 1 from public.caregivers c where c.id = cuidador_id and c.profile_id = auth.uid())
    or public.is_cuido_admin()
  );
create policy "conv_insert" on public.conversations
  for insert with check (
    auth.uid() = cliente_id
    or exists (select 1 from public.caregivers c where c.id = cuidador_id and c.profile_id = auth.uid())
  );
create policy "conv_update" on public.conversations
  for update using (
    auth.uid() = cliente_id
    or exists (select 1 from public.caregivers c where c.id = cuidador_id and c.profile_id = auth.uid())
    or public.is_cuido_admin()
  );

-- 4. Revocar SELECT directo de anon sobre tablas estrictamente privadas
revoke select on table public.anti_bypass_alerts from anon;
revoke select on table public.caregiver_verifications from anon;
revoke select on table public.payments from anon;
revoke select on table public.service_requests from anon;
revoke select on table public.conversations from anon;
revoke select on table public.chat_messages from anon;
revoke select on table public.store_conversations from anon;
revoke select on table public.store_chat_messages from anon;
revoke select on table public.pets from anon;
revoke select on table public.favorites from anon;

commit;

-- Verificación de políticas activas
select tablename, policyname, cmd, roles, qual
from pg_policies
where schemaname = 'public'
  and tablename in ('profiles','chat_messages','conversations','caregiver_verifications','payments','anti_bypass_alerts','pets','service_requests')
order by tablename, policyname;
