-- Cuido · Supabase (Postgres + RLS). Ejecutar en SQL Editor de Supabase.
create extension if not exists pgcrypto;
create table if not exists profiles(id uuid primary key references auth.users(id) on delete cascade,
 nombre text not null, correo text unique not null, celular text, rol text check(rol in('cliente','cuidador','admin')) not null,
 foto_url text, zona text, creado_en timestamptz default now());
create table if not exists caregivers(id uuid primary key default gen_random_uuid(),
 profile_id uuid unique references profiles(id) on delete cascade, categoria text, anos_experiencia int default 0,
 experiencia text, zona text, zona_detalle text, latitud double precision, longitud double precision,
 tipos_mascota text[] default '{Perros}', precios jsonb default '{}'::jsonb, -- {"Guardería":30000,"Paseos":14000}
 qr_nequi_url text, qr_nu_url text, qr_bancolombia_url text, activo boolean default true,
 calificacion_promedio numeric default 0, creado_en timestamptz default now());
create table if not exists pets(id uuid primary key default gen_random_uuid(),
 profile_id uuid references profiles(id) on delete cascade, nombre text, tipo text, raza text, edad text, foto_url text);
create table if not exists service_requests(id uuid primary key default gen_random_uuid(),
 cliente_id uuid references profiles(id), cuidador_id uuid references caregivers(id), servicio text,
 mascota jsonb, fecha date, hora time, mensaje text,
 estado text check(estado in('pendiente','aceptada','rechazada','completada','cancelada')) default 'pendiente',
 creado_en timestamptz default now());
create table if not exists reviews(id uuid primary key default gen_random_uuid(),
 cliente_id uuid references profiles(id), cuidador_id uuid references caregivers(id),
 solicitud_id uuid references service_requests(id), estrellas int check(estrellas between 1 and 5),
 comentario text, creado_en timestamptz default now());
create table if not exists community_posts(id uuid primary key default gen_random_uuid(),
 autor_id uuid references profiles(id) on delete cascade, tema text check(tema in('Cómo nos va cuidando','Nuestras mascotas','Recomendaciones')),
 texto text not null, foto_url text, zona text, oculto boolean default false, creado_en timestamptz default now());
create table if not exists post_likes(post_id uuid references community_posts(id) on delete cascade,
 profile_id uuid references profiles(id) on delete cascade, primary key(post_id,profile_id));
create table if not exists post_comments(id uuid primary key default gen_random_uuid(),
 post_id uuid references community_posts(id) on delete cascade, autor_id uuid references profiles(id),
 texto text not null, creado_en timestamptz default now());
create table if not exists content_reports(id uuid primary key default gen_random_uuid(),
 post_id uuid references community_posts(id) on delete cascade, reportante_id uuid references profiles(id),
 motivo text, creado_en timestamptz default now());
create table if not exists conversations(id uuid primary key default gen_random_uuid(),
 cliente_id uuid references profiles(id), cuidador_id uuid references caregivers(id),
 solicitud_id uuid references service_requests(id), creado_en timestamptz default now(), unique(cliente_id,cuidador_id));
create table if not exists chat_messages(id uuid primary key default gen_random_uuid(),
 conversation_id uuid references conversations(id) on delete cascade, autor_id uuid references profiles(id),
 texto text, foto_url text, leido boolean default false, creado_en timestamptz default now());
create table if not exists payments(id uuid primary key default gen_random_uuid(),
 solicitud_id uuid references service_requests(id), cliente_id uuid references profiles(id),
 cuidador_id uuid references caregivers(id), metodo text check(metodo in('nequi','nu','bancolombia')),
 monto_cop int not null, tarifa_cliente_cop int not null, comision_cuidador_cop int not null,
 comprobante_url text, folio text unique default ('CUIDO-'||upper(substr(gen_random_uuid()::text,1,6))),
 estado text check(estado in('pendiente','pendiente_verificacion','verificado','liberado','rechazado')) default 'pendiente_verificacion',
 creado_en timestamptz default now(), liberado_en timestamptz);
create table if not exists favorites(cliente_id uuid references profiles(id) on delete cascade,
 cuidador_id uuid references caregivers(id) on delete cascade, primary key(cliente_id,cuidador_id));
alter table profiles enable row level security; alter table caregivers enable row level security;
alter table pets enable row level security; alter table service_requests enable row level security;
alter table reviews enable row level security; alter table community_posts enable row level security;
alter table post_likes enable row level security; alter table post_comments enable row level security;
alter table content_reports enable row level security; alter table conversations enable row level security;
alter table chat_messages enable row level security; alter table payments enable row level security;
alter table favorites enable row level security;
-- Lectura pública: cuidadores activos, reseñas, comunidad visible
create policy "caregivers publicos" on caregivers for select using(activo);
create policy "reviews publicas" on reviews for select using(true);
create policy "posts publicos" on community_posts for select using(not oculto);
create policy "comments publicos" on post_comments for select using(true);
create policy "profiles lectura" on profiles for select using(true);
-- Cada quien lo suyo
create policy "mi perfil" on profiles for all using(auth.uid()=id) with check(auth.uid()=id);
create policy "mi ficha cuidador" on caregivers for all using(auth.uid()=profile_id) with check(auth.uid()=profile_id);
create policy "mis mascotas" on pets for all using(auth.uid()=profile_id) with check(auth.uid()=profile_id);
create policy "mis favoritos" on favorites for all using(auth.uid()=cliente_id) with check(auth.uid()=cliente_id);
create policy "solicitudes partes" on service_requests for select using(auth.uid()=cliente_id or exists(select 1 from caregivers c where c.id=cuidador_id and c.profile_id=auth.uid()));
create policy "crear solicitud" on service_requests for insert with check(auth.uid()=cliente_id);
create policy "actualizar solicitud" on service_requests for update using(auth.uid()=cliente_id or exists(select 1 from caregivers c where c.id=cuidador_id and c.profile_id=auth.uid()));
create policy "crear resena" on reviews for insert with check(auth.uid()=cliente_id);
create policy "publicar" on community_posts for insert with check(auth.uid()=autor_id);
create policy "editar mi post" on community_posts for update using(auth.uid()=autor_id);
create policy "like propio" on post_likes for all using(auth.uid()=profile_id) with check(auth.uid()=profile_id);
create policy "comentar" on post_comments for insert with check(auth.uid()=autor_id);
create policy "reportar" on content_reports for insert with check(auth.uid()=reportante_id);
create policy "mis conversaciones" on conversations for all
 using(auth.uid()=cliente_id or exists(select 1 from caregivers c where c.id=cuidador_id and c.profile_id=auth.uid()))
 with check(auth.uid()=cliente_id);
create policy "mis mensajes" on chat_messages for select using(exists(select 1 from conversations cv where cv.id=conversation_id and (cv.cliente_id=auth.uid() or exists(select 1 from caregivers c where c.id=cv.cuidador_id and c.profile_id=auth.uid()))));
create policy "enviar mensaje" on chat_messages for insert with check(auth.uid()=autor_id);
create policy "mis pagos" on payments for select using(auth.uid()=cliente_id or exists(select 1 from caregivers c where c.id=cuidador_id and c.profile_id=auth.uid()) or exists(select 1 from profiles p where p.id=auth.uid() and p.rol='admin'));
create policy "registrar pago" on payments for insert with check(auth.uid()=cliente_id);
create policy "admin verifica pago" on payments for update using(exists(select 1 from profiles p where p.id=auth.uid() and p.rol='admin'));
-- Storage: crear buckets publicos 'fotos' y privados 'comprobantes' y 'qr' en Supabase Storage.

-- ============================================================
-- ACTUALIZACIÓN 2026-12-16 · Cuido final
-- ============================================================
-- Roles completos + contrato aceptado con fecha
alter table profiles add column if not exists contract_accepted_at timestamptz;
alter table profiles add column if not exists contract_version text default '2026-12-16';
-- (rol admite 'cliente','cuidador','tienda','admin': ajustar check si su base es anterior)
-- Tiendas aliadas
create table if not exists stores(id uuid primary key default gen_random_uuid(),
 profile_id uuid references profiles(id) on delete cascade, nombre text not null,
 direccion text not null, zona text, latitud double precision, longitud double precision,
 vende text[] default '{}', no_vende text[] default '{}', plan text default 'basico',
 contract_accepted_at timestamptz, activo boolean default false, creado_en timestamptz default now());
-- Servicios múltiples por cuidador + foto/banners separados + verificado
create table if not exists caregiver_services(id uuid primary key default gen_random_uuid(),
 caregiver_id uuid references caregivers(id) on delete cascade, tipo text not null,
 zona text, precio_cop int not null, unidad text check(unidad in('dia','hora','noche')),
 experiencia text, creado_en timestamptz default now());
alter table caregivers add column if not exists foto_perfil_url text;
alter table caregivers add column if not exists banners text[] default '{}';
alter table caregivers add column if not exists verified boolean default false;
-- Verificación de identidad (documentos nunca públicos) + QR temporal
create table if not exists caregiver_verifications(id uuid primary key default gen_random_uuid(),
 caregiver_id uuid references caregivers(id) on delete cascade,
 documento_tipo text check(documento_tipo in('cedula_ciudadania','cedula_extranjeria','pasaporte')),
 frente_url text, reverso_url text, metodo text check(metodo in('manual','qr')),
 qr_token text, qr_expira_en timestamptz,
 estado text check(estado in('en_revision','aprobada','rechazada')) default 'en_revision',
 creado_en timestamptz default now());
-- Cuentas de pago de Cuido (QR + llave por método) y comisión 12%
create table if not exists payment_settings(id int primary key default 1,
 nequi_qr_url text, nequi_llave text, nu_qr_url text, nu_llave text,
 bancolombia_qr_url text, bancolombia_llave text,
 commission_percent numeric not null default 12, titular text,
 instrucciones text, actualizado_en timestamptz default now());
insert into payment_settings(id, commission_percent) values (1,12)
 on conflict (id) do update set commission_percent=12;
-- Pago protegido con reparto guardado (12%) y doble confirmación
alter table payments add column if not exists total_cop int;
alter table payments add column if not exists commission_percent numeric default 12;
alter table payments add column if not exists commission_cop int;
alter table payments add column if not exists caregiver_payout_cop int;
alter table service_requests add column if not exists caregiver_finished_at timestamptz;
alter table service_requests add column if not exists client_confirmed_at timestamptz;
-- Estados del flujo: solicitado, pagado_por_verificar, pago_verificado,
-- servicio_en_curso, servicio_hecho_confirmado, pago_liberado
alter table service_requests add column if not exists flujo_estado text default 'solicitado';
-- Reseña única por servicio completado
create unique index if not exists reviews_una_por_solicitud on reviews(solicitud_id);
-- RLS nuevas tablas
alter table stores enable row level security;
alter table caregiver_services enable row level security;
alter table caregiver_verifications enable row level security;
alter table payment_settings enable row level security;
create policy "tiendas publicas" on stores for select using(activo);
create policy "servicios publicos" on caregiver_services for select using(true);
create policy "metodos pago lectura" on payment_settings for select using(true);
-- Solo el administrador cambia comisión/cuentas y aprueba verificaciones;
-- documentos solo dueño + administrador (políticas finas en el panel).
-- REALTIME (sincronización web <-> app): activar replicación
alter publication supabase_realtime add table profiles, caregivers, caregiver_services,
 service_requests, conversations, chat_messages, payments, community_posts,
 post_likes, post_comments, stores, caregiver_verifications, payment_settings;
-- Storage buckets: fotos (público) · qr, comprobantes, documentos (privados).

-- ============================================================
-- ACTUALIZACIÓN 2026-12-16 · Tiendas aliadas tipo e-commerce
-- Tarjeta limpia (foto, nombre, ubicación, "Ver tienda") y perfil
-- completo espacioso. Sin compra/checkout en la tienda: el cliente
-- escribe por Chat Cuido y la tienda responde desde su panel.
-- ============================================================
alter table stores add column if not exists foto_url text;
alter table stores add column if not exists descripcion text;
alter table stores add column if not exists horario text;
alter table stores add column if not exists telefono text;
-- Elección explícita y obligatoria al registrarse:
alter table stores add column if not exists hace_domicilios boolean not null default false;
alter table stores add column if not exists solo_recogida boolean not null default true;
-- Catálogo: cada producto con foto, descripción, presentación y precio COP
create table if not exists store_products(id uuid primary key default gen_random_uuid(),
 store_id uuid references stores(id) on delete cascade, nombre text not null,
 presentacion text, descripcion text, precio_cop int not null,
 foto_url text, activo boolean default true, orden int default 0,
 creado_en timestamptz default now(), actualizado_en timestamptz default now());
create index if not exists store_products_store_idx on store_products(store_id, activo, orden);
-- Chat Cuido con la tienda (cliente <-> tienda), sin WhatsApp externo
create table if not exists store_conversations(id uuid primary key default gen_random_uuid(),
 cliente_id uuid references profiles(id) on delete cascade,
 store_id uuid references stores(id) on delete cascade,
 producto_id uuid references store_products(id) on delete set null,
 creado_en timestamptz default now(), unique(cliente_id, store_id));
create table if not exists store_chat_messages(id uuid primary key default gen_random_uuid(),
 conversation_id uuid references store_conversations(id) on delete cascade,
 autor_id uuid references profiles(id), texto text, foto_url text,
 leido boolean default false, creado_en timestamptz default now());
alter table store_products enable row level security;
alter table store_conversations enable row level security;
alter table store_chat_messages enable row level security;
-- Catálogo público solo de tiendas activas; la tienda dueña edita lo suyo
create policy "productos publicos" on store_products for select
 using(activo and exists(select 1 from stores s where s.id=store_id and s.activo));
create policy "mis productos" on store_products for all
 using(exists(select 1 from stores s where s.id=store_id and s.profile_id=auth.uid()))
 with check(exists(select 1 from stores s where s.id=store_id and s.profile_id=auth.uid()));
create policy "mi tienda" on stores for all
 using(auth.uid()=profile_id) with check(auth.uid()=profile_id);
-- Chat de tienda: solo cliente y tienda dueña de la conversación
create policy "mis chats tienda" on store_conversations for all
 using(auth.uid()=cliente_id or exists(select 1 from stores s where s.id=store_id and s.profile_id=auth.uid()))
 with check(auth.uid()=cliente_id);
create policy "mensajes tienda lectura" on store_chat_messages for select
 using(exists(select 1 from store_conversations cv where cv.id=conversation_id
  and (cv.cliente_id=auth.uid() or exists(select 1 from stores s where s.id=cv.store_id and s.profile_id=auth.uid()))));
create policy "mensajes tienda envio" on store_chat_messages for insert
 with check(auth.uid()=autor_id and exists(select 1 from store_conversations cv where cv.id=conversation_id
  and (cv.cliente_id=auth.uid() or exists(select 1 from stores s where s.id=cv.store_id and s.profile_id=auth.uid()))));
-- Realtime web <-> app para catálogo y chat de tienda
alter publication supabase_realtime add table store_products, store_conversations, store_chat_messages;
-- Fotos de productos: bucket público 'fotos' (subida con recortador y
-- compresión en la interfaz; solo la tienda dueña escribe su carpeta).
