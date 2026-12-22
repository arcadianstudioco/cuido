-- Limpieza de perfiles falsos / QA en Cuido (Supabase SQL Editor)
-- Conserva ÚNICAMENTE:
--   1) agencyarcadian@gmail.com (Edwin Guzmán · admin)
--   2) mariacamilazh@hotmail.com (Maria Camila · cuidador)
--
-- Ejecutar en Supabase -> SQL Editor -> Run

begin;

-- 1. Eliminar datos dependientes de cuentas que NO sean las dos reales
delete from public.chat_messages
where autor_id in (
  select id from public.profiles
  where lower(coalesce(correo, '')) not in ('agencyarcadian@gmail.com', 'mariacamilazh@hotmail.com')
);

delete from public.conversations
where cliente_id in (
  select id from public.profiles
  where lower(coalesce(correo, '')) not in ('agencyarcadian@gmail.com', 'mariacamilazh@hotmail.com')
);

delete from public.reviews
where cliente_id in (
  select id from public.profiles
  where lower(coalesce(correo, '')) not in ('agencyarcadian@gmail.com', 'mariacamilazh@hotmail.com')
);

delete from public.community_posts
where autor_id in (
  select id from public.profiles
  where lower(coalesce(correo, '')) not in ('agencyarcadian@gmail.com', 'mariacamilazh@hotmail.com')
);

delete from public.payments
where cliente_id in (
  select id from public.profiles
  where lower(coalesce(correo, '')) not in ('agencyarcadian@gmail.com', 'mariacamilazh@hotmail.com')
);

delete from public.service_requests
where cliente_id in (
  select id from public.profiles
  where lower(coalesce(correo, '')) not in ('agencyarcadian@gmail.com', 'mariacamilazh@hotmail.com')
);

delete from public.stores
where profile_id in (
  select id from public.profiles
  where lower(coalesce(correo, '')) not in ('agencyarcadian@gmail.com', 'mariacamilazh@hotmail.com')
);

delete from public.pets
where profile_id in (
  select id from public.profiles
  where lower(coalesce(correo, '')) not in ('agencyarcadian@gmail.com', 'mariacamilazh@hotmail.com')
);

delete from public.caregivers
where profile_id in (
  select id from public.profiles
  where lower(coalesce(correo, '')) not in ('agencyarcadian@gmail.com', 'mariacamilazh@hotmail.com')
);

-- 2. Eliminar los 36 perfiles falsos/QA de public.profiles
delete from public.profiles
where lower(coalesce(correo, '')) not in ('agencyarcadian@gmail.com', 'mariacamilazh@hotmail.com');

-- 3. Eliminar esas mismas cuentas de auth.users para que no queden huérfanas
delete from auth.users
where lower(coalesce(email, '')) not in ('agencyarcadian@gmail.com', 'mariacamilazh@hotmail.com');

commit;

-- 4. Verificación final (deben quedar exactamente 2 perfiles y 1 cuidador)
select id, rol, correo, nombre from public.profiles order by creado_en asc;
select
  (select count(*) from public.profiles) as profiles_restantes,
  (select count(*) from public.caregivers) as caregivers_restantes,
  (select count(*) from public.stores) as stores_restantes,
  (select count(*) from public.service_requests) as solicitudes_restantes,
  (select count(*) from public.reviews) as resenas_restantes,
  (select count(*) from public.community_posts) as posts_restantes;
