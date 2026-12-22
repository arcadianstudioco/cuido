-- Cuido · Supabase completo (Postgres + RLS + Storage + Realtime)
-- Compatible 100% con la web (Vercel) y la app Android (cuido_app).
-- Ejecutar completo en Supabase -> SQL Editor -> Run (idempotente).

create extension if not exists pgcrypto;

-- 1. Tablas base
create table if not exists profiles(
  id uuid primary key references auth.users(id) on delete cascade,
  nombre text not null,
  correo text unique not null,
  celular text,
  rol text check(rol in('cliente','cuidador','tienda','admin')) not null default 'cliente',
  roles text[] default '{cliente}',
  categoria text,
  experiencia text,
  anos_experiencia int default 0,
  foto_url text,
  zona text default 'Medellín',
  contract_accepted_at timestamptz,
  contract_version text default '2026-12-16',
  data_auth_accepted_at timestamptz,
  data_auth_version text,
  data_auth_role text,
  data_auth_platform text,
  creado_en timestamptz default now()
);

-- Si profiles ya existía con constraint anterior, ampliar roles y columnas
alter table profiles drop constraint if exists profiles_rol_check;
alter table profiles add constraint profiles_rol_check check(rol in('cliente','cuidador','tienda','admin'));
alter table profiles add column if not exists nombre text;
alter table profiles add column if not exists correo text;
alter table profiles add column if not exists celular text;
alter table profiles add column if not exists rol text default 'cliente';
alter table profiles add column if not exists roles text[] default '{cliente}';
alter table profiles add column if not exists categoria text;
alter table profiles add column if not exists experiencia text;
alter table profiles add column if not exists anos_experiencia int default 0;
alter table profiles add column if not exists foto_url text;
alter table profiles add column if not exists zona text default 'Medellín';
alter table profiles add column if not exists contract_accepted_at timestamptz;
alter table profiles add column if not exists contract_version text default '2026-12-16';
alter table profiles add column if not exists data_auth_accepted_at timestamptz;
alter table profiles add column if not exists data_auth_version text;
alter table profiles add column if not exists data_auth_role text;
alter table profiles add column if not exists data_auth_platform text;
alter table profiles add column if not exists creado_en timestamptz default now();

create table if not exists caregivers(
  id uuid primary key default gen_random_uuid(),
  profile_id uuid unique references profiles(id) on delete cascade,
  nombre text,
  especialidad text,
  categoria text,
  anos_experiencia int default 0,
  experiencia text,
  zona text default 'Medellín',
  zona_detalle text,
  latitud double precision,
  longitud double precision,
  servicios text[] default '{}',
  tipos_mascota text[] default '{Perros,Gatos}',
  precios jsonb default '{}'::jsonb,
  service_details jsonb default '[]'::jsonb,
  foto_perfil_url text,
  banners text[] default '{}',
  verified boolean default false,
  nequi_number text,
  nu_account text,
  bancolombia_account text,
  qr_nequi_url text,
  qr_nu_url text,
  qr_bancolombia_url text,
  activo boolean default true,
  calificacion_promedio numeric default 5.0,
  review_count int default 0,
  creado_en timestamptz default now()
);

alter table caregivers add column if not exists profile_id uuid unique references profiles(id) on delete cascade;
alter table caregivers add column if not exists nombre text;
alter table caregivers add column if not exists especialidad text;
alter table caregivers add column if not exists categoria text;
alter table caregivers add column if not exists anos_experiencia int default 0;
alter table caregivers add column if not exists experiencia text;
alter table caregivers add column if not exists zona text default 'Medellín';
alter table caregivers add column if not exists zona_detalle text;
alter table caregivers add column if not exists latitud double precision;
alter table caregivers add column if not exists longitud double precision;
alter table caregivers add column if not exists servicios text[] default '{}';
alter table caregivers add column if not exists tipos_mascota text[] default '{Perros,Gatos}';
alter table caregivers add column if not exists precios jsonb default '{}'::jsonb;
alter table caregivers add column if not exists service_details jsonb default '[]'::jsonb;
alter table caregivers add column if not exists foto_perfil_url text;
alter table caregivers add column if not exists banners text[] default '{}';
alter table caregivers add column if not exists verified boolean default false;
alter table caregivers add column if not exists nequi_number text;
alter table caregivers add column if not exists nu_account text;
alter table caregivers add column if not exists bancolombia_account text;
alter table caregivers add column if not exists qr_nequi_url text;
alter table caregivers add column if not exists qr_nu_url text;
alter table caregivers add column if not exists qr_bancolombia_url text;
alter table caregivers add column if not exists activo boolean default true;
alter table caregivers add column if not exists calificacion_promedio numeric default 5.0;
alter table caregivers add column if not exists review_count int default 0;
alter table caregivers add column if not exists creado_en timestamptz default now();

create table if not exists caregiver_services(
  id uuid primary key default gen_random_uuid(),
  caregiver_id uuid references caregivers(id) on delete cascade,
  tipo text not null,
  zona text,
  zona_detalle text,
  precio_cop int not null,
  unidad text check(unidad in('dia','hora','noche','visita')) default 'dia',
  experiencia text,
  creado_en timestamptz default now()
);
alter table caregiver_services add column if not exists zona_detalle text;
alter table caregiver_services drop constraint if exists caregiver_services_unidad_check;
alter table caregiver_services add constraint caregiver_services_unidad_check check(unidad in('dia','hora','noche','visita'));

create table if not exists caregiver_verifications(
  id uuid primary key default gen_random_uuid(),
  caregiver_id uuid references caregivers(id) on delete cascade,
  profile_id uuid references profiles(id) on delete cascade,
  documento_tipo text check(documento_tipo in('cedula_ciudadania','cedula_extranjeria','pasaporte')),
  frente_url text,
  reverso_url text,
  metodo text check(metodo in('manual','qr')) default 'manual',
  qr_token text,
  qr_expira_en timestamptz,
  estado text check(estado in('en_revision','pendiente','aprobada','rechazada')) default 'en_revision',
  nota text,
  creado_en timestamptz default now()
);
alter table caregiver_verifications add column if not exists profile_id uuid references profiles(id) on delete cascade;
alter table caregiver_verifications add column if not exists nota text;
create unique index if not exists caregiver_verifications_caregiver_uniq on caregiver_verifications(caregiver_id);

create table if not exists pets(
  id uuid primary key default gen_random_uuid(),
  profile_id uuid references profiles(id) on delete cascade,
  nombre text,
  tipo text,
  raza text,
  edad text,
  foto_url text
);
alter table pets add column if not exists profile_id uuid references profiles(id) on delete cascade;
alter table pets add column if not exists nombre text;
alter table pets add column if not exists tipo text;
alter table pets add column if not exists raza text;
alter table pets add column if not exists edad text;
alter table pets add column if not exists foto_url text;
alter table pets add column if not exists cuidados_especiales text default '';

create table if not exists service_requests(
  id uuid primary key default gen_random_uuid(),
  cliente_id uuid references profiles(id) on delete cascade,
  cliente_nombre text,
  cuidador_id uuid references caregivers(id) on delete cascade,
  servicio text,
  mascota jsonb,
  fecha date,
  fecha_fin date,
  hora time default '09:00:00',
  mensaje text,
  precio_cop int default 0,
  estado text check(estado in('pendiente','aceptada','rechazada','completada','cancelada')) default 'pendiente',
  flujo_estado text default 'solicitado',
  caregiver_finished_at timestamptz,
  client_confirmed_at timestamptz,
  creado_en timestamptz default now()
);
alter table service_requests add column if not exists cliente_id uuid references profiles(id) on delete cascade;
alter table service_requests add column if not exists cliente_nombre text;
alter table service_requests add column if not exists cuidador_id uuid references caregivers(id) on delete cascade;
alter table service_requests add column if not exists servicio text;
alter table service_requests add column if not exists mascota jsonb;
alter table service_requests add column if not exists fecha date;
alter table service_requests add column if not exists fecha_fin date;
alter table service_requests add column if not exists hora time default '09:00:00';
alter table service_requests add column if not exists mensaje text;
alter table service_requests add column if not exists precio_cop int default 0;
alter table service_requests add column if not exists estado text default 'pendiente';
alter table service_requests add column if not exists caregiver_finished_at timestamptz;
alter table service_requests add column if not exists client_confirmed_at timestamptz;
alter table service_requests add column if not exists flujo_estado text default 'solicitado';
alter table service_requests add column if not exists creado_en timestamptz default now();

create table if not exists reviews(
  id uuid primary key default gen_random_uuid(),
  cliente_id uuid references profiles(id) on delete cascade,
  cuidador_id uuid references caregivers(id) on delete cascade,
  solicitud_id uuid references service_requests(id) on delete set null,
  autor_nombre text,
  mascota_nombre text,
  estrellas int check(estrellas between 1 and 5),
  comentario text,
  creado_en timestamptz default now()
);
alter table reviews add column if not exists cliente_id uuid references profiles(id) on delete cascade;
alter table reviews add column if not exists cuidador_id uuid references caregivers(id) on delete cascade;
alter table reviews add column if not exists solicitud_id uuid references service_requests(id) on delete set null;
alter table reviews add column if not exists autor_nombre text;
alter table reviews add column if not exists mascota_nombre text;
alter table reviews add column if not exists estrellas int;
alter table reviews add column if not exists comentario text;
alter table reviews add column if not exists creado_en timestamptz default now();
create unique index if not exists reviews_una_por_solicitud on reviews(solicitud_id) where solicitud_id is not null;

create table if not exists community_posts(
  id uuid primary key default gen_random_uuid(),
  autor_id uuid references profiles(id) on delete cascade,
  tema text check(tema in('Cómo nos va cuidando','Nuestras mascotas','Recomendaciones')),
  tipo text default 'historia',
  pet_name text,
  pet_type text,
  caregiver_name text,
  rating int,
  texto text not null,
  foto_url text,
  zona text,
  oculto boolean default false,
  creado_en timestamptz default now()
);
alter table community_posts add column if not exists autor_id uuid references profiles(id) on delete cascade;
alter table community_posts add column if not exists tema text;
alter table community_posts add column if not exists tipo text default 'historia';
alter table community_posts add column if not exists pet_name text;
alter table community_posts add column if not exists pet_type text;
alter table community_posts add column if not exists caregiver_name text;
alter table community_posts add column if not exists rating int;
alter table community_posts add column if not exists texto text;
alter table community_posts add column if not exists foto_url text;
alter table community_posts add column if not exists zona text;
alter table community_posts add column if not exists oculto boolean default false;
alter table community_posts add column if not exists creado_en timestamptz default now();

create table if not exists post_likes(
  post_id uuid references community_posts(id) on delete cascade,
  profile_id uuid references profiles(id) on delete cascade,
  primary key(post_id, profile_id)
);

create table if not exists post_comments(
  id uuid primary key default gen_random_uuid(),
  post_id uuid references community_posts(id) on delete cascade,
  autor_id uuid references profiles(id) on delete cascade,
  texto text not null,
  oculto boolean default false,
  creado_en timestamptz default now()
);
alter table post_comments add column if not exists oculto boolean default false;

create table if not exists content_reports(
  id uuid primary key default gen_random_uuid(),
  target_type text check(target_type in('post','comment')) default 'post',
  post_id uuid references community_posts(id) on delete cascade,
  comment_id uuid references post_comments(id) on delete cascade,
  reportante_id uuid references profiles(id) on delete cascade,
  motivo text,
  creado_en timestamptz default now()
);
alter table content_reports add column if not exists target_type text default 'post';
alter table content_reports add column if not exists comment_id uuid references post_comments(id) on delete cascade;

create table if not exists conversations(
  id uuid primary key default gen_random_uuid(),
  cliente_id uuid references profiles(id) on delete cascade,
  cuidador_id uuid references caregivers(id) on delete cascade,
  solicitud_id uuid references service_requests(id) on delete set null,
  unread_cliente int default 0,
  unread_cuidador int default 0,
  creado_en timestamptz default now(),
  unique(cliente_id, cuidador_id)
);
alter table conversations add column if not exists unread_cliente int default 0;
alter table conversations add column if not exists unread_cuidador int default 0;

create table if not exists chat_messages(
  id uuid primary key default gen_random_uuid(),
  conversation_id uuid references conversations(id) on delete cascade,
  thread_key text not null,
  autor_id uuid references profiles(id) on delete cascade,
  texto text,
  foto_url text,
  leido boolean default false,
  creado_en timestamptz default now()
);
alter table chat_messages add column if not exists conversation_id uuid references conversations(id) on delete cascade;
alter table chat_messages add column if not exists autor_id uuid references profiles(id) on delete cascade;
alter table chat_messages add column if not exists texto text;
alter table chat_messages add column if not exists foto_url text;
alter table chat_messages add column if not exists leido boolean default false;
alter table chat_messages add column if not exists creado_en timestamptz default now();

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

create table if not exists payment_settings(
  id int primary key default 1,
  nequi_qr_url text,
  nequi_llave text default '3127792985',
  nu_qr_url text,
  nu_llave text default '43074249',
  bancolombia_qr_url text,
  bancolombia_llave text default '',
  commission_percent numeric not null default 12,
  titular text default 'Edwin Manuel vicente Guzman',
  instrucciones text default '',
  actualizado_en timestamptz default now()
);
insert into payment_settings(id, nequi_llave, nu_llave, commission_percent, titular)
values (1, '3127792985', '43074249', 12, 'Edwin Manuel vicente Guzman')
on conflict (id) do update set commission_percent = coalesce(payment_settings.commission_percent, 12);

create table if not exists payments(
  id uuid primary key default gen_random_uuid(),
  solicitud_id uuid references service_requests(id) on delete cascade,
  cliente_id uuid references profiles(id) on delete cascade,
  cuidador_id uuid references caregivers(id) on delete cascade,
  metodo text check(metodo in('nequi','nu','bancolombia')),
  monto_cop int not null,
  total_cop int,
  tarifa_cliente_cop int default 0,
  commission_percent numeric default 12,
  comision_cuidador_cop int not null,
  commission_cop int,
  caregiver_payout_cop int,
  comprobante_url text,
  folio text unique default ('CUIDO-'||upper(substr(gen_random_uuid()::text,1,6))),
  estado text check(estado in('pendiente','pendiente_verificacion','protegido','verificado','liberado','rechazado','reembolsado')) default 'pendiente_verificacion',
  creado_en timestamptz default now(),
  liberado_en timestamptz
);
alter table payments add column if not exists total_cop int;
alter table payments add column if not exists commission_percent numeric default 12;
alter table payments add column if not exists commission_cop int;
alter table payments add column if not exists caregiver_payout_cop int;
alter table payments drop constraint if exists payments_estado_check;
alter table payments add constraint payments_estado_check check(estado in('pendiente','pendiente_verificacion','protegido','verificado','liberado','rechazado','reembolsado'));

create table if not exists favorites(
  cliente_id uuid references profiles(id) on delete cascade,
  cuidador_id uuid references caregivers(id) on delete cascade,
  primary key(cliente_id, cuidador_id)
);
alter table favorites add column if not exists cliente_id uuid references profiles(id) on delete cascade;
alter table favorites add column if not exists cuidador_id uuid references caregivers(id) on delete cascade;

create table if not exists stores(
  id uuid primary key default gen_random_uuid(),
  profile_id uuid references profiles(id) on delete cascade,
  nombre text not null,
  categoria text default 'alimentos',
  direccion text not null,
  zona text default 'Medellín',
  zona_detalle text default '',
  latitud double precision,
  longitud double precision,
  vende text[] default '{}',
  no_vende text[] default '{}',
  no_vende_texto text default '',
  plan text default 'basico',
  status text check(status in('pendiente','aprobada','rechazada')) default 'pendiente',
  activo boolean default false,
  foto_url text,
  descripcion text,
  horario text,
  telefono text,
  correo text,
  owner_name text,
  hace_domicilios boolean not null default false,
  solo_recogida boolean not null default true,
  contract_accepted_at timestamptz,
  creado_en timestamptz default now()
);
alter table stores add column if not exists profile_id uuid references profiles(id) on delete cascade;
alter table stores add column if not exists nombre text;
alter table stores add column if not exists categoria text default 'alimentos';
alter table stores add column if not exists direccion text;
alter table stores add column if not exists zona text default 'Medellín';
alter table stores add column if not exists zona_detalle text default '';
alter table stores add column if not exists latitud double precision;
alter table stores add column if not exists longitud double precision;
alter table stores add column if not exists vende text[] default '{}';
alter table stores add column if not exists no_vende text[] default '{}';
alter table stores add column if not exists status text default 'pendiente';
alter table stores add column if not exists activo boolean default false;
alter table stores add column if not exists no_vende_texto text default '';
alter table stores add column if not exists plan text default 'basico';
alter table stores add column if not exists foto_url text;
alter table stores add column if not exists descripcion text;
alter table stores add column if not exists horario text;
alter table stores add column if not exists telefono text;
alter table stores add column if not exists correo text;
alter table stores add column if not exists owner_name text;
alter table stores add column if not exists hace_domicilios boolean not null default false;
alter table stores add column if not exists solo_recogida boolean not null default true;
alter table stores add column if not exists contract_accepted_at timestamptz;
alter table stores add column if not exists creado_en timestamptz default now();

create table if not exists store_products(
  id uuid primary key default gen_random_uuid(),
  store_id uuid references stores(id) on delete cascade,
  nombre text not null,
  presentacion text,
  descripcion text,
  precio_cop int not null default 0,
  foto_url text,
  activo boolean default true,
  orden int default 0,
  creado_en timestamptz default now(),
  actualizado_en timestamptz default now()
);
alter table store_products add column if not exists store_id uuid references stores(id) on delete cascade;
alter table store_products add column if not exists nombre text;
alter table store_products add column if not exists presentacion text;
alter table store_products add column if not exists descripcion text;
alter table store_products add column if not exists precio_cop int not null default 0;
alter table store_products add column if not exists foto_url text;
alter table store_products add column if not exists activo boolean default true;
alter table store_products add column if not exists orden int default 0;
alter table store_products add column if not exists creado_en timestamptz default now();
alter table store_products add column if not exists actualizado_en timestamptz default now();
create index if not exists store_products_store_idx on store_products(store_id, activo, orden);

create table if not exists store_conversations(
  id uuid primary key default gen_random_uuid(),
  cliente_id uuid references profiles(id) on delete cascade,
  store_id uuid references stores(id) on delete cascade,
  producto_id uuid references store_products(id) on delete set null,
  unread_cliente int default 0,
  unread_tienda int default 0,
  creado_en timestamptz default now(),
  unique(cliente_id, store_id)
);
alter table store_conversations add column if not exists unread_cliente int default 0;
alter table store_conversations add column if not exists unread_tienda int default 0;

create table if not exists store_chat_messages(
  id uuid primary key default gen_random_uuid(),
  conversation_id uuid references store_conversations(id) on delete cascade,
  autor_id uuid references profiles(id) on delete cascade,
  texto text,
  foto_url text,
  leido boolean default false,
  creado_en timestamptz default now()
);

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

-- 2. Función administradora única + protección estricta de columna verified y rol admin
create or replace function public.is_cuido_admin()
returns boolean
language sql
stable
as $$
  select lower(coalesce(auth.jwt() ->> 'email', '')) = 'agencyarcadian@gmail.com';
$$;

create or replace function public.protect_admin_role()
returns trigger
language plpgsql
security definer
as $$
begin
  if lower(coalesce(new.correo, '')) = 'agencyarcadian@gmail.com' then
    new.rol := 'admin';
    new.roles := array['admin'];
  else
    if new.rol = 'admin' then
      new.rol := 'cliente';
    end if;
    new.roles := array_remove(coalesce(new.roles, array[coalesce(new.rol, 'cliente')]), 'admin');
  end if;
  return new;
end;
$$;

drop trigger if exists trg_protect_admin_role on public.profiles;
create trigger trg_protect_admin_role
before insert or update on public.profiles
for each row execute function public.protect_admin_role();

create or replace function public.protect_caregiver_verified()
returns trigger
language plpgsql
security definer
as $$
begin
  if current_user not in ('postgres', 'service_role', 'supabase_admin') and not public.is_cuido_admin() then
    if tg_op = 'INSERT' then
      new.verified := false;
    elsif tg_op = 'UPDATE' then
      new.verified := old.verified;
    end if;
  end if;
  return new;
end;
$$;

drop trigger if exists trg_protect_caregiver_verified on public.caregivers;
create trigger trg_protect_caregiver_verified
before insert or update on public.caregivers
for each row execute function public.protect_caregiver_verified();

-- Verificación QR segura desde el teléfono (expira en minutos)
create or replace function public.submit_verification_by_qr_code(
  p_code text,
  p_doc_type text,
  p_front_url text,
  p_back_url text
)
returns jsonb
language plpgsql
security definer
as $$
declare
  v_row public.caregiver_verifications%rowtype;
begin
  select * into v_row
  from public.caregiver_verifications
  where qr_token = p_code
    and qr_expira_en is not null
    and qr_expira_en > now()
  limit 1;

  if not found then
    return jsonb_build_object('ok', false, 'error', 'El código QR venció o no es válido. Genera uno nuevo en la web.');
  end if;

  update public.caregiver_verifications
  set documento_tipo = p_doc_type,
      frente_url = p_front_url,
      reverso_url = p_back_url,
      metodo = 'qr',
      estado = 'en_revision',
      nota = null,
      qr_token = null,
      qr_expira_en = null,
      creado_en = now()
  where id = v_row.id;

  return jsonb_build_object('ok', true, 'caregiver_id', v_row.caregiver_id);
end;
$$;

-- 3. Permisos de esquema y tablas (evita error 42501; RLS filtra por fila)
grant usage on schema public to anon, authenticated;
grant select, insert, update, delete on all tables in schema public to anon, authenticated;
grant usage, select on all sequences in schema public to anon, authenticated;
grant execute on function public.is_cuido_admin() to anon, authenticated;
grant execute on function public.submit_verification_by_qr_code(text, text, text, text) to anon, authenticated;

-- 4. Row Level Security en todas las tablas
alter table profiles enable row level security;
alter table caregivers enable row level security;
alter table caregiver_services enable row level security;
alter table caregiver_verifications enable row level security;
alter table pets enable row level security;
alter table service_requests enable row level security;
alter table reviews enable row level security;
alter table community_posts enable row level security;
alter table post_likes enable row level security;
alter table post_comments enable row level security;
alter table content_reports enable row level security;
alter table conversations enable row level security;
alter table chat_messages enable row level security;
alter table payment_settings enable row level security;
alter table payments enable row level security;
alter table favorites enable row level security;
alter table stores enable row level security;
alter table store_products enable row level security;
alter table store_conversations enable row level security;
alter table store_chat_messages enable row level security;
alter table anti_bypass_alerts enable row level security;

-- Limpieza idempotente de políticas previas
do $$
declare
  pol record;
begin
  for pol in
    select schemaname, tablename, policyname
    from pg_policies
    where schemaname = 'public'
  loop
    execute format('drop policy if exists %I on %I.%I', pol.policyname, pol.schemaname, pol.tablename);
  end loop;
end $$;

-- Profiles: lectura y edición SOLO dueño o admin (nunca exponer correo/celular/datos a terceros)
create policy "profiles_select" on profiles for select using(auth.uid() = id or public.is_cuido_admin());
create policy "profiles_own" on profiles for all using(auth.uid() = id or public.is_cuido_admin()) with check(auth.uid() = id or public.is_cuido_admin());

-- Caregivers y servicios: catálogo activo público, edición dueño o admin
create policy "caregivers_select" on caregivers for select using(activo or auth.uid() = profile_id or public.is_cuido_admin());
create policy "caregivers_insert" on caregivers for insert with check(auth.uid() = profile_id or public.is_cuido_admin());
create policy "caregivers_update" on caregivers for update using(auth.uid() = profile_id or public.is_cuido_admin()) with check(auth.uid() = profile_id or public.is_cuido_admin());
create policy "caregivers_delete" on caregivers for delete using(auth.uid() = profile_id or public.is_cuido_admin());

create policy "services_select" on caregiver_services for select using(true);
create policy "services_own" on caregiver_services for all
  using(exists(select 1 from caregivers c where c.id = caregiver_id and (c.profile_id = auth.uid() or public.is_cuido_admin())))
  with check(exists(select 1 from caregivers c where c.id = caregiver_id and (c.profile_id = auth.uid() or public.is_cuido_admin())));

-- Verificaciones: SOLO cuidadora dueña y administrador
create policy "verifications_select" on caregiver_verifications for select
  using(auth.uid() = profile_id or exists(select 1 from caregivers c where c.id = caregiver_id and c.profile_id = auth.uid()) or public.is_cuido_admin());
create policy "verifications_insert" on caregiver_verifications for insert
  with check(auth.uid() = profile_id or exists(select 1 from caregivers c where c.id = caregiver_id and c.profile_id = auth.uid()) or public.is_cuido_admin());
create policy "verifications_update" on caregiver_verifications for update
  using(auth.uid() = profile_id or exists(select 1 from caregivers c where c.id = caregiver_id and c.profile_id = auth.uid()) or public.is_cuido_admin());

-- Pets & Favorites
create policy "pets_own" on pets for all using(auth.uid() = profile_id or public.is_cuido_admin()) with check(auth.uid() = profile_id or public.is_cuido_admin());
create policy "favorites_own" on favorites for all using(auth.uid() = cliente_id) with check(auth.uid() = cliente_id);

-- Solicitudes
create policy "requests_select" on service_requests for select
  using(auth.uid() = cliente_id or exists(select 1 from caregivers c where c.id = cuidador_id and c.profile_id = auth.uid()) or public.is_cuido_admin());
create policy "requests_insert" on service_requests for insert with check(auth.uid() = cliente_id and (fecha_fin is null or fecha is null or fecha_fin::text >= fecha::text));
create policy "requests_update" on service_requests for update
  using(auth.uid() = cliente_id or exists(select 1 from caregivers c where c.id = cuidador_id and c.profile_id = auth.uid()) or public.is_cuido_admin());

-- Pagos y configuración de pagos
create policy "payment_settings_select" on payment_settings for select using(true);
create policy "payment_settings_admin" on payment_settings for all using(public.is_cuido_admin()) with check(public.is_cuido_admin());

create policy "payments_select" on payments for select
  using(auth.uid() = cliente_id or exists(select 1 from caregivers c where c.id = cuidador_id and c.profile_id = auth.uid()) or public.is_cuido_admin());
create policy "payments_insert" on payments for insert with check(auth.uid() = cliente_id);
create policy "payments_update" on payments for update using(public.is_cuido_admin());

-- Reseñas (solo cliente con solicitud completada)
create policy "reviews_select" on reviews for select using(true);
create policy "reviews_insert" on reviews for insert with check(
  auth.uid() = cliente_id and exists(
    select 1 from service_requests sr
    where sr.cliente_id = auth.uid()
      and sr.cuidador_id = reviews.cuidador_id
      and (sr.estado = 'completada' or sr.flujo_estado in ('servicio_hecho_confirmado','pago_liberado'))
  )
);

-- Comunidad y moderación
create policy "posts_select" on community_posts for select using(not oculto or auth.uid() = autor_id or public.is_cuido_admin());
create policy "posts_insert" on community_posts for insert with check(auth.uid() = autor_id);
create policy "posts_update" on community_posts for update using(auth.uid() = autor_id or public.is_cuido_admin());
create policy "posts_delete" on community_posts for delete using(auth.uid() = autor_id or public.is_cuido_admin());

create policy "likes_select" on post_likes for select using(true);
create policy "likes_own" on post_likes for all using(auth.uid() = profile_id) with check(auth.uid() = profile_id);

create policy "comments_select" on post_comments for select using(not oculto or auth.uid() = autor_id or public.is_cuido_admin());
create policy "comments_insert" on post_comments for insert with check(auth.uid() = autor_id);
create policy "comments_mod" on post_comments for update using(auth.uid() = autor_id or public.is_cuido_admin());
create policy "comments_del" on post_comments for delete using(auth.uid() = autor_id or public.is_cuido_admin());

create policy "reports_insert" on content_reports for insert with check(auth.uid() = reportante_id);
create policy "reports_admin" on content_reports for select using(public.is_cuido_admin() or auth.uid() = reportante_id);
create policy "reports_admin_del" on content_reports for delete using(public.is_cuido_admin());

-- Chat cliente <-> cuidador
create policy "conv_all" on conversations for all
  using(auth.uid() = cliente_id or exists(select 1 from caregivers c where c.id = cuidador_id and c.profile_id = auth.uid()) or public.is_cuido_admin())
  with check(auth.uid() = cliente_id or exists(select 1 from caregivers c where c.id = cuidador_id and c.profile_id = auth.uid()));
create policy "msg_select" on chat_messages for select
  using(exists(select 1 from conversations cv where cv.id = conversation_id and (cv.cliente_id = auth.uid() or exists(select 1 from caregivers c where c.id = cv.cuidador_id and c.profile_id = auth.uid()) or public.is_cuido_admin())));
create policy "msg_insert" on chat_messages for insert
  with check(auth.uid() = autor_id and exists(select 1 from conversations cv where cv.id = conversation_id and (cv.cliente_id = auth.uid() or exists(select 1 from caregivers c where c.id = cv.cuidador_id and c.profile_id = auth.uid()))));
create policy "msg_update" on chat_messages for update
  using(exists(select 1 from conversations cv where cv.id = conversation_id and (cv.cliente_id = auth.uid() or exists(select 1 from caregivers c where c.id = cv.cuidador_id and c.profile_id = auth.uid()))));

-- Tiendas aliadas + productos + chat de tienda
create policy "stores_select" on stores for select using(activo or status = 'aprobada' or auth.uid() = profile_id or public.is_cuido_admin());
create policy "stores_own" on stores for all using(auth.uid() = profile_id or public.is_cuido_admin()) with check(auth.uid() = profile_id or public.is_cuido_admin());

create policy "products_select" on store_products for select using(activo and exists(select 1 from stores s where s.id = store_id and (s.activo or s.status = 'aprobada' or s.profile_id = auth.uid() or public.is_cuido_admin())));
create policy "products_own" on store_products for all
  using(exists(select 1 from stores s where s.id = store_id and (s.profile_id = auth.uid() or public.is_cuido_admin())))
  with check(exists(select 1 from stores s where s.id = store_id and (s.profile_id = auth.uid() or public.is_cuido_admin())));

create policy "store_conv_all" on store_conversations for all
  using(auth.uid() = cliente_id or exists(select 1 from stores s where s.id = store_id and s.profile_id = auth.uid()) or public.is_cuido_admin())
  with check(auth.uid() = cliente_id or exists(select 1 from stores s where s.id = store_id and s.profile_id = auth.uid()));
create policy "store_msg_select" on store_chat_messages for select
  using(exists(select 1 from store_conversations cv where cv.id = conversation_id and (cv.cliente_id = auth.uid() or exists(select 1 from stores s where s.id = cv.store_id and s.profile_id = auth.uid()))));
create policy "store_msg_insert" on store_chat_messages for insert
  with check(auth.uid() = autor_id and exists(select 1 from store_conversations cv where cv.id = conversation_id and (cv.cliente_id = auth.uid() or exists(select 1 from stores s where s.id = cv.store_id and s.profile_id = auth.uid()))));

drop policy if exists "anti_bypass_select" on anti_bypass_alerts;
drop policy if exists "anti_bypass_insert" on anti_bypass_alerts;
create policy "anti_bypass_select" on anti_bypass_alerts for select
  using(public.is_cuido_admin());
create policy "anti_bypass_insert" on anti_bypass_alerts for insert to authenticated
  with check(auth.uid() = user_id);

-- 5. Storage Buckets (fotos público; qr, comprobantes y documentos privados/controlados)
insert into storage.buckets (id, name, public) values ('fotos', 'fotos', true) on conflict (id) do update set public = true;
insert into storage.buckets (id, name, public) values ('qr', 'qr', true) on conflict (id) do update set public = true;
insert into storage.buckets (id, name, public) values ('comprobantes', 'comprobantes', false) on conflict (id) do update set public = false;
insert into storage.buckets (id, name, public) values ('documentos', 'documentos', false) on conflict (id) do update set public = false;

drop policy if exists "cuido_fotos_read" on storage.objects;
create policy "cuido_fotos_read" on storage.objects for select using(bucket_id in ('fotos','qr'));
drop policy if exists "cuido_fotos_write" on storage.objects;
create policy "cuido_fotos_write" on storage.objects for insert to authenticated with check(bucket_id in ('fotos','comprobantes','documentos','qr'));
drop policy if exists "cuido_priv_read" on storage.objects;
create policy "cuido_priv_read" on storage.objects for select to authenticated
  using(bucket_id in ('comprobantes','documentos') and (owner = auth.uid() or public.is_cuido_admin()));
drop policy if exists "cuido_qr_handoff_write" on storage.objects;
create policy "cuido_qr_handoff_write" on storage.objects for insert to anon
  with check(bucket_id = 'documentos' and name like 'qr_handoff/%');

-- 6. Realtime web <-> app (idempotente)
do $$
declare
  t text;
  tables text[] := array[
    'profiles','caregivers','caregiver_services','caregiver_verifications',
    'service_requests','conversations','chat_messages','payments','payment_settings',
    'community_posts','post_likes','post_comments','stores','store_products',
    'store_conversations','store_chat_messages','reviews','anti_bypass_alerts'
  ];
begin
  foreach t in array tables loop
    begin
      execute format('alter publication supabase_realtime add table public.%I', t);
    exception when duplicate_object then
      null;
    end;
  end loop;
end $$;
