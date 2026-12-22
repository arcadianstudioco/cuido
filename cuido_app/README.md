# Cuido

Aplicación móvil nativa para Android (Kotlin + Jetpack Compose + Material 3) para encontrar y contratar cuidadores de mascotas de confianza en **Medellín, Laureles, El Poblado, Belén, Envigado, Itagüí y Sabaneta**.

## Características principales

- **Explorar estilo Airbnb**: Buscador tipo píldora (*¿Dónde? · ¿Qué servicio? · ¿Cuándo?*), carrusel automático de 6 fotografías reales, categorías filtrables, filtro por zona y 8 cuidadores de ejemplo con tarifas reales en COP.
- **Perfil del cuidador**: Galería deslizable, experiencia, cumplimiento **Ley Kiara 2480 de 2025** (máximo 8 perros por cuidador, contrato obligatorio y certificado de salud), lista de precios en COP, reseñas reales y chat interno dentro de Cuido.
- **Solicitud de servicio y Pago Protegido**: Desglose transparente antes de confirmar (tarifa de servicio cliente **5%**, comisión plataforma cuidador **12%**) y flujo de pago protegido por **Nequi con QR, Nu o Bancolombia** con comprobante en la app liberado al completar el servicio.
- **Dos registros diferenciados**:
  - **Cuidador (anfitrión)**: datos personales, celular, categoría, años de experiencia, experiencia escrita, zona, servicios con precios en COP y foto de perfil con recortador cuadrado.
  - **Cliente (dueño de mascota)**: datos personales, celular, datos de su mascota (nombre, tipo, raza, edad) y foto opcional con recortador cuadrado.
- **Recortador de foto integrado**: Arrastrar para encuadrar, zoom con pinza o deslizador, rotar 90° y guardar recorte cuadrado `1:1`.
- **Reseñas verificadas**: Solo clientes con un servicio en estado `completada` pueden publicar reseñas de 1 a 5 estrellas.

## Cómo abrir y compilar en Android Studio

1. Abre la carpeta del proyecto en **Android Studio** (Meerkat o superior).
2. Permite que Gradle sincronice automáticamente (`./gradlew assembleDebug`).
3. Ejecuta en un emulador o dispositivo físico Android (`minSdk 24`).

## Cómo conectar Supabase

La app inicia automáticamente en **Modo Demo Local** si aún no conectas tu proyecto de Supabase. Para habilitar la base de datos y autenticación en la nube:

1. Crea un proyecto en [Supabase](https://supabase.com).
2. En el **SQL Editor** de Supabase, ejecuta el script completo de `supabase/schema.sql` (crea las tablas `profiles`, `caregivers`, `pets`, `service_requests`, `reviews`, `favorites` y activa Row Level Security).
3. Configura `SUPABASE_URL` y `SUPABASE_ANON_KEY` en el panel **Secrets** de AI Studio (o en `.env` local sin subirlo a Git).
4. Vuelve a compilar la aplicación.
