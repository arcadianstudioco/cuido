# 📱 Aplicaciones Móviles - Cuido

**Última actualización:** 24 de diciembre de 2026

---

## ✅ APP OFICIAL: Flutter

### 📍 Ubicación
`app_flutter/`

### 📊 Estado
- ✅ **Activa en producción**
- ✅ Prueba cerrada de Google Play en curso
- ✅ Package: `com.agencyarcadian.cuido.app`
- ✅ Conectada a Supabase
- ✅ Soporta Android e iOS

### 🚀 Despliegue
```bash
cd app_flutter
flutter pub get
flutter run --dart-define=SUPABASE_URL=https://ufllwzofdsxydtzaccdz.supabase.co --dart-define=SUPABASE_ANON_KEY=tu_key
```

### 📦 Build para producción
```bash
# Android
flutter build appbundle --release

# iOS (requiere Mac)
flutter build ipa --release
```

---

## 📦 APP ARCHIVADA: Android Nativo (Kotlin/Compose)

### 📍 Ubicación
`cuido_app/`

### 📊 Estado
- ⚠️ **NO ES LA APP OFICIAL**
- 📁 Archivada como referencia
- ❌ No mantener ni actualizar
- ℹ️ Package: `com.agencyarcadian.cuido.app` (mismo que Flutter)

### ℹ️ Razón
Se decidió usar Flutter como app oficial porque:
- Una sola codebase para Android + iOS
- Mejor mantenimiento
- La app Flutter ya está en prueba cerrada de Google Play
- Consistencia con el ecosistema de Supabase

---

## 🎯 DECISIÓN

**Usar únicamente `app_flutter/` para desarrollo móvil.**

La app Kotlin queda como referencia histórica pero no se debe usar ni actualizar.
