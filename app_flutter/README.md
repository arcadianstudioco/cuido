# ✅ Cuido — App Flutter (Android/iOS) - APP OFICIAL

App nativa, nombre solo **Cuido**. Explorar (slide perro/gato, buscador, categorías, cuidadores, selector Lista/Mapa con mapa interactivo flutter_map/OpenStreetMap de Medellín y el Valle de Aburrá, marcadores de precio, enfocar zonas, tarjeta con coordenadas/Ver perfil y filtro avanzado sincronizado), perfil arriba con foto pequeña, **Chat Cuido** interno estilo WhatsApp (sin WhatsApp externo), Comunidad (muro, filtros, me gusta, comentarios, publicar recorte 1:1, ver perfil, etiquetas Cuidador/Cliente+zona), dos registros distintos, login por rol, solicitudes, pagos dentro con QR Nequi/Nu/Bancolombia y precios por servicio del cuidador + comprobante detallado.

## Correr
```bash
flutter create --project-name cuido --org co.arcadian .  # genera android/ ios/ si faltan
flutter pub get
flutter run
# Con Supabase:
flutter run --dart-define=SUPABASE_URL=... --dart-define=SUPABASE_ANON_KEY=...
```
Sin claves corre en modo demo local. Esquema en `supabase/schema.sql` (= `../backend_supabase/schema.sql`).

## Estructura
- `lib/main.dart` navegación: Explorar · Comunidad · Chat Cuido · Solicitudes · Mi cuenta
- `lib/theme.dart` crema/coral/verde · `lib/models.dart` · `lib/data.dart` demo
- `lib/screens/` home, explore_map (mapa + filtro avanzado), profile, register, crop (1:1), requests, community, chat, payments
