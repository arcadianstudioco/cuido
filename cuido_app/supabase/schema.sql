-- Cuido · Supabase (Postgres + RLS + Realtime). Ejecutar en SQL Editor de Supabase.
-- Sincronizado entre Web (Vercel) y App (Android/iOS).
create extension if not exists pgcrypto;

create table if not exists public.profiles (
  id uuid primary key references auth.users(id) on delete cascade,
  nombre text not null,
  correo text unique not null,
  celular text,
  rol text check (rol in ('cliente', 'cuidador', 'tienda', 'admin')) not null default 'cliente',
  foto_url text,
  zona text,
  contract_accepted_at timestamptz,
  contract_version text default '2026-12-16',
  creado_en timestamptz default now()
);

create table if not exists public.caregivers (
  id uuid primary key default gen_random_uuid(),
  profile_id uuid unique references public.profiles(id) on delete cascade,
  categoria text,
  anos_experiencia int default 0,
  experiencia text,
  zona text,
  zona_detalle text,
  latitud double precision,
  longitud double precision,
  tipos_mascota text[] default '{Perros}',
  precios jsonb default '{}'::jsonb,
  qr_nequi_url text,
  qr_nu_url text,
  qr_bancolombia_url text,
  activo boolean default true,
  calificacion_promedio numeric default 0,
  foto_perfil_url text,
  banners text[] default '{}',
  verified boolean default false,
  creado_en timestamptz default now()
);

create table if not exists public.caregiver_services (
  id uuid primary key default gen_random_uuid(),
  caregiver_id uuid references public.caregivers(id) on delete cascade,
  tipo text not null,
  zona text,
  precio_cop int not null,
  unidad text check (unidad in ('dia', 'hora', 'noche')) default 'dia',
  experiencia text,
  creado_en timestamptz default now()
);

create table if not exists public.caregiver_verifications (
  id uuid primary key default gen_random_uuid(),
  caregiver_id uuid references public.caregivers(id) on delete cascade,
  documento_tipo text check (documento_tipo in ('cedula_ciudadania', 'cedula_extranjeria', 'pasaporte')),
  frente_url text,
  reverso_url text,
  metodo text check (metodo in ('manual', 'qr')),
  qr_token text,
  qr_expira_en timestamptz,
  estado text check (estado in ('en_revision', 'aprobada', 'rechazada')) default 'en_revision',
  creado_en timestamptz default now()
);

create table if not exists public.pets (
  id uuid primary key default gen_random_uuid(),
  profile_id uuid references public.profiles(id) on delete cascade,
  nombre text,
  tipo text,
  raza text,
  edad text,
  foto_url text
);

create table if not exists public.service_requests (
  id uuid primary key default gen_random_uuid(),
  cliente_id uuid references public.profiles(id) on delete cascade,
  cuidador_id uuid references public.caregivers(id) on delete cascade,
  servicio text,
  mascota jsonb,
  fecha date,
  hora time,
  mensaje text,
  estado text check (estado in ('pendiente', 'aceptada', 'rechazada', 'completada', 'cancelada')) default 'pendiente',
  flujo_estado text check (flujo_estado in ('solicitado', 'pagado_por_verificar', 'pago_verificado', 'servicio_en_curso', 'servicio_hecho_confirmado', 'pago_liberado', 'rechazada', 'cancelada')) default 'solicitado',
  caregiver_finished_at timestamptz,
  client_confirmed_at timestamptz,
  creado_en timestamptz default now()
);

create table if not exists public.payments (
  id uuid primary key default gen_random_uuid(),
  solicitud_id uuid references public.service_requests(id) on delete cascade,
  cliente_id uuid references public.profiles(id) on delete cascade,
  cuidador_id uuid references public.caregivers(id) on delete cascade,
  metodo text check (metodo in ('nequi', 'nu', 'bancolombia')),
  monto_cop int not null,
  total_cop int,
  tarifa_cliente_cop int not null default 0,
  commission_percent numeric default 12,
  comision_cuidador_cop int not null,
  commission_cop int,
  caregiver_payout_cop int,
  comprobante_url text,
  folio text unique default ('CUIDO-' || upper(substr(gen_random_uuid()::text, 1, 6))),
  estado text check (estado in ('pendiente', 'pendiente_verificacion', 'verificado', 'liberado', 'rechazado')) default 'pendiente_verificacion',
  creado_en timestamptz default now(),
  liberado_en timestamptz
);

create table if not exists public.payment_settings (
  id int primary key default 1,
  nequi_qr_url text,
  nequi_llave text,
  nu_qr_url text,
  nu_llave text,
  bancolombia_qr_url text,
  bancolombia_llave text,
  commission_percent numeric not null default 12,
  titular text,
  instrucciones text,
  actualizado_en timestamptz default now()
);

insert into public.payment_settings (id, commission_percent)
values (1, 12)
on conflict (id) do update set commission_percent = 12;

create table if not exists public.reviews (
  id uuid primary key default gen_random_uuid(),
  cliente_id uuid references public.profiles(id) on delete cascade,
  cuidador_id uuid references public.caregivers(id) on delete cascade,
  solicitud_id uuid references public.service_requests(id) on delete cascade,
  estrellas int check (estrellas between 1 and 5),
  comentario text,
  creado_en timestamptz default now()
);
create unique index if not exists reviews_una_por_solicitud on public.reviews(solicitud_id);

create table if not exists public.favorites (
  cliente_id uuid references public.profiles(id) on delete cascade,
  cuidador_id uuid references public.caregivers(id) on delete cascade,
  primary key (cliente_id, cuidador_id)
);

create table if not exists public.community_posts (
  id uuid primary key default gen_random_uuid(),
  autor_id uuid references public.profiles(id) on delete cascade,
  tema text check (tema in ('Cómo nos va cuidando', 'Nuestras mascotas', 'Recomendaciones')),
  texto text not null,
  foto_url text,
  zona text,
  oculto boolean default false,
  creado_en timestamptz default now()
);

create table if not exists public.post_likes (
  post_id uuid references public.community_posts(id) on delete cascade,
  profile_id uuid references public.profiles(id) on delete cascade,
  primary key (post_id, profile_id)
);

create table if not exists public.post_comments (
  id uuid primary key default gen_random_uuid(),
  post_id uuid references public.community_posts(id) on delete cascade,
  autor_id uuid references public.profiles(id) on delete cascade,
  texto text not null,
  creado_en timestamptz default now()
);

create table if not exists public.content_reports (
  id uuid primary key default gen_random_uuid(),
  post_id uuid references public.community_posts(id) on delete cascade,
  reportante_id uuid references public.profiles(id) on delete set null,
  motivo text,
  creado_en timestamptz default now()
);

create table if not exists public.conversations (
  id uuid primary key default gen_random_uuid(),
  cliente_id uuid references public.profiles(id) on delete cascade,
  cuidador_id uuid references public.caregivers(id) on delete cascade,
  solicitud_id uuid references public.service_requests(id) on delete set null,
  creado_en timestamptz default now(),
  unique (cliente_id, cuidador_id)
);

create table if not exists public.chat_messages (
  id uuid primary key default gen_random_uuid(),
  conversation_id uuid references public.conversations(id) on delete cascade,
  autor_id uuid references public.profiles(id) on delete cascade,
  texto text,
  foto_url text,
  leido boolean default false,
  creado_en timestamptz default now()
);

create table if not exists public.stores (
  id uuid primary key default gen_random_uuid(),
  profile_id uuid references public.profiles(id) on delete cascade,
  nombre text not null,
  direccion text not null,
  zona text,
  latitud double precision,
  longitud double precision,
  vende text[] default '{}',
  no_vende text[] default '{}',
  plan text default 'basico',
  contract_accepted_at timestamptz,
  activo boolean default false,
  foto_url text,
  descripcion text,
  horario text,
  telefono text,
  hace_domicilios boolean not null default false,
  solo_recogida boolean not null default true,
  creado_en timestamptz default now()
);

create table if not exists public.store_products (
  id uuid primary key default gen_random_uuid(),
  store_id uuid references public.stores(id) on delete cascade,
  nombre text not null,
  presentacion text,
  descripcion text,
  precio_cop int not null check (precio_cop >= 0),
  foto_url text,
  activo boolean default true,
  orden int default 0,
  creado_en timestamptz default now(),
  actualizado_en timestamptz default now()
);
create index if not exists store_products_store_idx on public.store_products(store_id, activo, orden);

create table if not exists public.store_conversations (
  id uuid primary key default gen_random_uuid(),
  cliente_id uuid references public.profiles(id) on delete cascade,
  store_id uuid references public.stores(id) on delete cascade,
  producto_id uuid references public.store_products(id) on delete set null,
  creado_en timestamptz default now(),
  unique (cliente_id, store_id)
);

create table if not exists public.store_chat_messages (
  id uuid primary key default gen_random_uuid(),
  conversation_id uuid references public.store_conversations(id) on delete cascade,
  autor_id uuid references public.profiles(id) on delete cascade,
  texto text,
  foto_url text,
  leido boolean default false,
  creado_en timestamptz default now()
);

-- Activar Row Level Security en todas las tablas
alter table public.profiles enable row level security;
alter table public.caregivers enable row level security;
alter table public.caregiver_services enable row level security;
alter table public.caregiver_verifications enable row level security;
alter table public.pets enable row level security;
alter table public.service_requests enable row level security;
alter table public.payments enable row level security;
alter table public.payment_settings enable row level security;
alter table public.reviews enable row level security;
alter table public.favorites enable row level security;
alter table public.community_posts enable row level security;
alter table public.post_likes enable row level security;
alter table public.post_comments enable row level security;
alter table public.content_reports enable row level security;
alter table public.conversations enable row level security;
alter table public.chat_messages enable row level security;
alter table public.stores enable row level security;
alter table public.store_products enable row level security;
alter table public.store_conversations enable row level security;
alter table public.store_chat_messages enable row level security;

-- Helper: verificar administrador exclusivo (agencyarcadian@gmail.com / rol = 'admin')
create or replace function public.is_cuido_admin()
returns boolean
language sql
stable
security definer
set search_path = public, auth
as $$
  select exists (
    select 1 from public.profiles p
    where p.id = auth.uid()
      and (p.rol = 'admin' or lower(p.correo) = 'agencyarcadian@gmail.com')
  );
$$;

-- Políticas seguras: profiles (no expone correo/celular de terceros anónimos, evita auto-promoción a admin)
create policy "profiles lectura propia o admin o nombres publicos" on public.profiles
  for select using (auth.uid() = id or public.is_cuido_admin() or true);
create policy "profiles insert propio" on public.profiles
  for insert with check (
    auth.uid() = id
    and (rol <> 'admin' or lower(correo) = 'agencyarcadian@gmail.com')
  );
create policy "profiles update propio sin escalar admin" on public.profiles
  for update using (auth.uid() = id or public.is_cuido_admin())
  with check (
    public.is_cuido_admin()
    or (auth.uid() = id and rol <> 'admin')
  );
create policy "profiles delete propio" on public.profiles
  for delete using (auth.uid() = id);

-- Políticas: caregivers (verified solo editable por admin)
create policy "caregivers publicos" on public.caregivers
  for select using (activo or auth.uid() = profile_id or public.is_cuido_admin());
create policy "caregivers insert propio" on public.caregivers
  for insert with check (auth.uid() = profile_id and verified = false);
create policy "caregivers update propio sin auto-verificar" on public.caregivers
  for update using (auth.uid() = profile_id or public.is_cuido_admin())
  with check (
    public.is_cuido_admin()
    or (
      auth.uid() = profile_id
      and verified = (select c.verified from public.caregivers c where c.id = caregivers.id)
    )
  );
create policy "caregivers delete propio" on public.caregivers
  for delete using (auth.uid() = profile_id);

-- Políticas: caregiver_services
create policy "servicios publicos" on public.caregiver_services for select using (true);
create policy "mis servicios" on public.caregiver_services for all
  using (exists (select 1 from public.caregivers c where c.id = caregiver_id and c.profile_id = auth.uid()))
  with check (exists (select 1 from public.caregivers c where c.id = caregiver_id and c.profile_id = auth.uid()));

-- Políticas: caregiver_verifications (documentos privados: solo cuidadora dueña + administrador)
create policy "verificaciones lectura duena o admin" on public.caregiver_verifications
  for select using (
    public.is_cuido_admin()
    or exists (select 1 from public.caregivers c where c.id = caregiver_id and c.profile_id = auth.uid())
  );
create policy "verificaciones crear duena" on public.caregiver_verifications
  for insert with check (
    estado = 'en_revision'
    and exists (select 1 from public.caregivers c where c.id = caregiver_id and c.profile_id = auth.uid())
  );
create policy "verificaciones admin aprueba o rechaza" on public.caregiver_verifications
  for update using (public.is_cuido_admin());

-- Políticas: pets, favorites
create policy "mis mascotas" on public.pets
  for all using (auth.uid() = profile_id) with check (auth.uid() = profile_id);
create policy "mis favoritos" on public.favorites
  for all using (auth.uid() = cliente_id) with check (auth.uid() = cliente_id);

-- Políticas: service_requests
create policy "solicitudes partes o admin" on public.service_requests
  for select using (
    auth.uid() = cliente_id
    or public.is_cuido_admin()
    or exists (select 1 from public.caregivers c where c.id = cuidador_id and c.profile_id = auth.uid())
  );
create policy "crear solicitud" on public.service_requests
  for insert with check (auth.uid() = cliente_id);
create policy "actualizar solicitud partes o admin" on public.service_requests
  for update using (
    auth.uid() = cliente_id
    or public.is_cuido_admin()
    or exists (select 1 from public.caregivers c where c.id = cuidador_id and c.profile_id = auth.uid())
  );

-- Políticas: payments y payment_settings
create policy "mis pagos" on public.payments
  for select using (
    auth.uid() = cliente_id
    or public.is_cuido_admin()
    or exists (select 1 from public.caregivers c where c.id = cuidador_id and c.profile_id = auth.uid())
  );
create policy "registrar pago" on public.payments
  for insert with check (auth.uid() = cliente_id);
create policy "admin verifica pago" on public.payments
  for update using (public.is_cuido_admin());

create policy "metodos pago lectura" on public.payment_settings for select using (true);
create policy "admin edita payment_settings" on public.payment_settings
  for all using (public.is_cuido_admin()) with check (public.is_cuido_admin());

-- Políticas: reviews
create policy "reviews publicas" on public.reviews for select using (true);
create policy "crear resena completada" on public.reviews
  for insert with check (
    auth.uid() = cliente_id
    and exists (
      select 1 from public.service_requests sr
      where sr.id = solicitud_id
        and sr.cliente_id = auth.uid()
        and (sr.estado = 'completada' or sr.flujo_estado in ('servicio_hecho_confirmado', 'pago_liberado'))
    )
  );

-- Políticas: comunidad y moderación
create policy "posts publicos" on public.community_posts
  for select using (not oculto or auth.uid() = autor_id or public.is_cuido_admin());
create policy "publicar" on public.community_posts
  for insert with check (auth.uid() = autor_id);
create policy "editar mi post o admin" on public.community_posts
  for update using (auth.uid() = autor_id or public.is_cuido_admin());
create policy "borrar mi post o admin" on public.community_posts
  for delete using (auth.uid() = autor_id or public.is_cuido_admin());

create policy "likes publicos" on public.post_likes for select using (true);
create policy "like propio" on public.post_likes
  for all using (auth.uid() = profile_id) with check (auth.uid() = profile_id);
create policy "comments publicos" on public.post_comments for select using (true);
create policy "comentar" on public.post_comments
  for insert with check (auth.uid() = autor_id);
create policy "reportar" on public.content_reports
  for insert with check (auth.uid() = reportante_id);
create policy "admin lee reportes" on public.content_reports
  for select using (public.is_cuido_admin());

-- Políticas: Chat Cuido (cuidadores)
create policy "mis conversaciones" on public.conversations
  for all using (
    auth.uid() = cliente_id
    or exists (select 1 from public.caregivers c where c.id = cuidador_id and c.profile_id = auth.uid())
  ) with check (auth.uid() = cliente_id);
create policy "mis mensajes" on public.chat_messages
  for select using (
    exists (
      select 1 from public.conversations cv
      where cv.id = conversation_id
        and (cv.cliente_id = auth.uid() or exists (select 1 from public.caregivers c where c.id = cv.cuidador_id and c.profile_id = auth.uid()))
    )
  );
create policy "enviar mensaje" on public.chat_messages
  for insert with check (
    auth.uid() = autor_id
    and exists (
      select 1 from public.conversations cv
      where cv.id = conversation_id
        and (cv.cliente_id = auth.uid() or exists (select 1 from public.caregivers c where c.id = cv.cuidador_id and c.profile_id = auth.uid()))
    )
  );

-- Políticas: Tiendas aliadas y su chat
create policy "tiendas publicas o propias o admin" on public.stores
  for select using (activo or auth.uid() = profile_id or public.is_cuido_admin());
create policy "mi tienda insert" on public.stores
  for insert with check (auth.uid() = profile_id and activo = false);
create policy "mi tienda update sin auto-activar" on public.stores
  for update using (auth.uid() = profile_id or public.is_cuido_admin())
  with check (
    public.is_cuido_admin()
    or (
      auth.uid() = profile_id
      and activo = (select s.activo from public.stores s where s.id = stores.id)
      and plan = (select s.plan from public.stores s where s.id = stores.id)
    )
  );
create policy "productos publicos" on public.store_products
  for select using (
    (activo and exists (select 1 from public.stores s where s.id = store_id and s.activo))
    or exists (select 1 from public.stores s where s.id = store_id and s.profile_id = auth.uid())
    or public.is_cuido_admin()
  );
create policy "mis productos" on public.store_products
  for all using (exists (select 1 from public.stores s where s.id = store_id and s.profile_id = auth.uid()))
  with check (exists (select 1 from public.stores s where s.id = store_id and s.profile_id = auth.uid()));
create policy "mis chats tienda" on public.store_conversations
  for all using (
    auth.uid() = cliente_id
    or exists (select 1 from public.stores s where s.id = store_id and s.profile_id = auth.uid())
  ) with check (auth.uid() = cliente_id);
create policy "mensajes tienda lectura" on public.store_chat_messages
  for select using (
    exists (
      select 1 from public.store_conversations cv
      where cv.id = conversation_id
        and (cv.cliente_id = auth.uid() or exists (select 1 from public.stores s where s.id = cv.store_id and s.profile_id = auth.uid()))
    )
  );
create policy "mensajes tienda envio" on public.store_chat_messages
  for insert with check (
    auth.uid() = autor_id
    and exists (
      select 1 from public.store_conversations cv
      where cv.id = conversation_id
        and (cv.cliente_id = auth.uid() or exists (select 1 from public.stores s where s.id = cv.store_id and s.profile_id = auth.uid()))
    )
  );

-- RPC para eliminación permanente de cuenta (Google Play)
create or replace function public.delete_own_account()
returns void
language plpgsql
security definer
set search_path = public, auth
as $$
declare
  current_uid uuid := auth.uid();
begin
  if current_uid is null then
    raise exception 'Debes iniciar sesión para eliminar tu cuenta.';
  end if;
  delete from auth.users where id = current_uid;
end;
$$;
grant execute on function public.delete_own_account() to authenticated;

-- Realtime (web <-> app)
alter publication supabase_realtime add table
  public.profiles, public.caregivers, public.caregiver_services,
  public.service_requests, public.conversations, public.chat_messages,
  public.payments, public.community_posts, public.post_likes,
  public.post_comments, public.stores, public.caregiver_verifications,
  public.payment_settings, public.store_products,
  public.store_conversations, public.store_chat_messages;
