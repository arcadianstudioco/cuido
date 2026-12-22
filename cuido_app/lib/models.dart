enum UserRole {
  cuidador('cuidador', 'Cuidador'),
  cliente('cliente', 'Cliente');

  const UserRole(this.dbValue, this.label);
  final String dbValue;
  final String label;

  static UserRole fromDb(String? value) {
    return UserRole.values.firstWhere(
      (role) => role.dbValue == value?.toLowerCase(),
      orElse: () => UserRole.cliente,
    );
  }
}

enum RequestStatus {
  pendiente('pendiente', 'Pendiente'),
  aceptada('aceptada', 'Aceptada'),
  rechazada('rechazada', 'Rechazada'),
  completada('completada', 'Completada');

  const RequestStatus(this.dbValue, this.label);
  final String dbValue;
  final String label;

  static RequestStatus fromDb(String? value) {
    return RequestStatus.values.firstWhere(
      (status) => status.dbValue == value?.toLowerCase(),
      orElse: () => RequestStatus.pendiente,
    );
  }
}

class Profile {
  const Profile({
    required this.id,
    required this.nombre,
    required this.correo,
    required this.whatsapp,
    required this.rol,
    this.fotoUrl,
    this.creadoEn,
  });

  final String id;
  final String nombre;
  final String correo;
  final String whatsapp;
  final UserRole rol;
  final String? fotoUrl;
  final DateTime? creadoEn;

  factory Profile.fromJson(Map<String, dynamic> json) {
    return Profile(
      id: json['id'] as String,
      nombre: (json['nombre'] as String?) ?? '',
      correo: (json['correo'] as String?) ?? '',
      whatsapp: (json['whatsapp'] as String?) ?? '',
      rol: UserRole.fromDb(json['rol'] as String?),
      fotoUrl: json['foto_url'] as String?,
      creadoEn: json['creado_en'] != null
          ? DateTime.tryParse(json['creado_en'].toString())
          : null,
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'nombre': nombre,
      'correo': correo,
      'whatsapp': whatsapp,
      'rol': rol.dbValue,
      'foto_url': fotoUrl,
      if (creadoEn != null) 'creado_en': creadoEn!.toIso8601String(),
    };
  }

  Profile copyWith({
    String? id,
    String? nombre,
    String? correo,
    String? whatsapp,
    UserRole? rol,
    String? fotoUrl,
    DateTime? creadoEn,
  }) {
    return Profile(
      id: id ?? this.id,
      nombre: nombre ?? this.nombre,
      correo: correo ?? this.correo,
      whatsapp: whatsapp ?? this.whatsapp,
      rol: rol ?? this.rol,
      fotoUrl: fotoUrl ?? this.fotoUrl,
      creadoEn: creadoEn ?? this.creadoEn,
    );
  }
}

class Caregiver {
  const Caregiver({
    required this.id,
    required this.profileId,
    required this.categoria,
    required this.anosExperiencia,
    required this.experiencia,
    required this.zona,
    required this.servicios,
    required this.preciosCop,
    this.activo = true,
    this.calificacionPromedio = 5.0,
    this.nombre,
    this.whatsapp,
    this.fotoUrl,
    this.galeriaUrls = const [],
    this.esEjemplo = false,
  });

  final String id;
  final String profileId;
  final String categoria;
  final int anosExperiencia;
  final String experiencia;
  final String zona;
  final List<String> servicios;
  final Map<String, int> preciosCop;
  final bool activo;
  final double calificacionPromedio;

  // Campos de apoyo al unir con profiles o usar datos de ejemplo en Cuido
  final String? nombre;
  final String? whatsapp;
  final String? fotoUrl;
  final List<String> galeriaUrls;
  final bool esEjemplo;

  int get precioMinimoCop {
    if (preciosCop.isEmpty) return 0;
    return preciosCop.values.reduce((a, b) => a < b ? a : b);
  }

  factory Caregiver.fromJson(Map<String, dynamic> json) {
    final rawServicios = json['servicios'];
    final parsedServicios = rawServicios is List
        ? rawServicios.map((e) => e.toString()).toList()
        : <String>[];

    final rawPrecios = json['precios_cop'];
    final parsedPrecios = <String, int>{};
    if (rawPrecios is Map) {
      rawPrecios.forEach((key, value) {
        final price = value is num
            ? value.toInt()
            : int.tryParse(value.toString()) ?? 0;
        parsedPrecios[key.toString()] = price;
      });
    }

    final profileData = json['profiles'] is Map<String, dynamic>
        ? json['profiles'] as Map<String, dynamic>
        : null;

    return Caregiver(
      id: json['id'] as String,
      profileId: json['profile_id'] as String,
      categoria: (json['categoria'] as String?) ?? '',
      anosExperiencia: (json['anos_experiencia'] as num?)?.toInt() ?? 0,
      experiencia: (json['experiencia'] as String?) ?? '',
      zona: (json['zona'] as String?) ?? '',
      servicios: parsedServicios,
      preciosCop: parsedPrecios,
      activo: (json['activo'] as bool?) ?? true,
      calificacionPromedio:
          (json['calificacion_promedio'] as num?)?.toDouble() ?? 5.0,
      nombre: (json['nombre'] as String?) ?? (profileData?['nombre'] as String?),
      whatsapp:
          (json['whatsapp'] as String?) ?? (profileData?['whatsapp'] as String?),
      fotoUrl:
          (json['foto_url'] as String?) ?? (profileData?['foto_url'] as String?),
      galeriaUrls: (json['galeria_urls'] is List)
          ? (json['galeria_urls'] as List).map((e) => e.toString()).toList()
          : const [],
      esEjemplo: (json['es_ejemplo'] as bool?) ?? false,
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'profile_id': profileId,
      'categoria': categoria,
      'anos_experiencia': anosExperiencia,
      'experiencia': experiencia,
      'zona': zona,
      'servicios': servicios,
      'precios_cop': preciosCop,
      'activo': activo,
      'calificacion_promedio': calificacionPromedio,
    };
  }

  Caregiver copyWith({
    String? id,
    String? profileId,
    String? categoria,
    int? anosExperiencia,
    String? experiencia,
    String? zona,
    List<String>? servicios,
    Map<String, int>? preciosCop,
    bool? activo,
    double? calificacionPromedio,
    String? nombre,
    String? whatsapp,
    String? fotoUrl,
    List<String>? galeriaUrls,
    bool? esEjemplo,
  }) {
    return Caregiver(
      id: id ?? this.id,
      profileId: profileId ?? this.profileId,
      categoria: categoria ?? this.categoria,
      anosExperiencia: anosExperiencia ?? this.anosExperiencia,
      experiencia: experiencia ?? this.experiencia,
      zona: zona ?? this.zona,
      servicios: servicios ?? this.servicios,
      preciosCop: preciosCop ?? this.preciosCop,
      activo: activo ?? this.activo,
      calificacionPromedio: calificacionPromedio ?? this.calificacionPromedio,
      nombre: nombre ?? this.nombre,
      whatsapp: whatsapp ?? this.whatsapp,
      fotoUrl: fotoUrl ?? this.fotoUrl,
      galeriaUrls: galeriaUrls ?? this.galeriaUrls,
      esEjemplo: esEjemplo ?? this.esEjemplo,
    );
  }
}

class Pet {
  const Pet({
    required this.id,
    required this.profileId,
    required this.nombre,
    required this.tipo,
    required this.raza,
    required this.edad,
    this.fotoUrl,
  });

  final String id;
  final String profileId;
  final String nombre;
  final String tipo; // Perro, Gato, Otro
  final String raza;
  final String edad;
  final String? fotoUrl;

  factory Pet.fromJson(Map<String, dynamic> json) {
    return Pet(
      id: json['id'] as String,
      profileId: json['profile_id'] as String,
      nombre: (json['nombre'] as String?) ?? '',
      tipo: (json['tipo'] as String?) ?? 'Perro',
      raza: (json['raza'] as String?) ?? '',
      edad: (json['edad'] as String?) ?? '',
      fotoUrl: json['foto_url'] as String?,
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'profile_id': profileId,
      'nombre': nombre,
      'tipo': tipo,
      'raza': raza,
      'edad': edad,
      'foto_url': fotoUrl,
    };
  }

  Pet copyWith({
    String? id,
    String? profileId,
    String? nombre,
    String? tipo,
    String? raza,
    String? edad,
    String? fotoUrl,
  }) {
    return Pet(
      id: id ?? this.id,
      profileId: profileId ?? this.profileId,
      nombre: nombre ?? this.nombre,
      tipo: tipo ?? this.tipo,
      raza: raza ?? this.raza,
      edad: edad ?? this.edad,
      fotoUrl: fotoUrl ?? this.fotoUrl,
    );
  }
}

class ServiceRequest {
  const ServiceRequest({
    required this.id,
    required this.clienteId,
    required this.cuidadorId,
    required this.servicio,
    required this.mascota,
    required this.fecha,
    required this.hora,
    required this.mensaje,
    this.estado = RequestStatus.pendiente,
    this.creadoEn,
  });

  final String id;
  final String clienteId;
  final String cuidadorId;
  final String servicio;
  final String mascota;
  final String fecha;
  final String hora;
  final String mensaje;
  final RequestStatus estado;
  final DateTime? creadoEn;

  factory ServiceRequest.fromJson(Map<String, dynamic> json) {
    return ServiceRequest(
      id: json['id'] as String,
      clienteId: json['cliente_id'] as String,
      cuidadorId: json['cuidador_id'] as String,
      servicio: (json['servicio'] as String?) ?? '',
      mascota: (json['mascota'] as String?) ?? '',
      fecha: (json['fecha'] as String?) ?? '',
      hora: (json['hora'] as String?) ?? '',
      mensaje: (json['mensaje'] as String?) ?? '',
      estado: RequestStatus.fromDb(json['estado'] as String?),
      creadoEn: json['creado_en'] != null
          ? DateTime.tryParse(json['creado_en'].toString())
          : null,
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'cliente_id': clienteId,
      'cuidador_id': cuidadorId,
      'servicio': servicio,
      'mascota': mascota,
      'fecha': fecha,
      'hora': hora,
      'mensaje': mensaje,
      'estado': estado.dbValue,
      if (creadoEn != null) 'creado_en': creadoEn!.toIso8601String(),
    };
  }

  ServiceRequest copyWith({
    String? id,
    String? clienteId,
    String? cuidadorId,
    String? servicio,
    String? mascota,
    String? fecha,
    String? hora,
    String? mensaje,
    RequestStatus? estado,
    DateTime? creadoEn,
  }) {
    return ServiceRequest(
      id: id ?? this.id,
      clienteId: clienteId ?? this.clienteId,
      cuidadorId: cuidadorId ?? this.cuidadorId,
      servicio: servicio ?? this.servicio,
      mascota: mascota ?? this.mascota,
      fecha: fecha ?? this.fecha,
      hora: hora ?? this.hora,
      mensaje: mensaje ?? this.mensaje,
      estado: estado ?? this.estado,
      creadoEn: creadoEn ?? this.creadoEn,
    );
  }
}

class Review {
  const Review({
    required this.id,
    required this.clienteId,
    required this.cuidadorId,
    required this.solicitudId,
    required this.estrellas,
    required this.comentario,
    this.creadoEn,
    this.clienteNombre,
  });

  final String id;
  final String clienteId;
  final String cuidadorId;
  final String solicitudId;
  final int estrellas;
  final String comentario;
  final DateTime? creadoEn;
  final String? clienteNombre;

  factory Review.fromJson(Map<String, dynamic> json) {
    final profileData = json['profiles'] is Map<String, dynamic>
        ? json['profiles'] as Map<String, dynamic>
        : null;

    return Review(
      id: json['id'] as String,
      clienteId: json['cliente_id'] as String,
      cuidadorId: json['cuidador_id'] as String,
      solicitudId: json['solicitud_id'] as String,
      estrellas: ((json['estrellas'] as num?)?.toInt() ?? 5).clamp(1, 5),
      comentario: (json['comentario'] as String?) ?? '',
      creadoEn: json['creado_en'] != null
          ? DateTime.tryParse(json['creado_en'].toString())
          : null,
      clienteNombre: (json['cliente_nombre'] as String?) ??
          (profileData?['nombre'] as String?),
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'cliente_id': clienteId,
      'cuidador_id': cuidadorId,
      'solicitud_id': solicitudId,
      'estrellas': estrellas.clamp(1, 5),
      'comentario': comentario,
      if (creadoEn != null) 'creado_en': creadoEn!.toIso8601String(),
    };
  }
}

class Favorite {
  const Favorite({
    required this.id,
    required this.clienteId,
    required this.cuidadorId,
  });

  final String id;
  final String clienteId;
  final String cuidadorId;

  factory Favorite.fromJson(Map<String, dynamic> json) {
    return Favorite(
      id: json['id'] as String,
      clienteId: json['cliente_id'] as String,
      cuidadorId: json['cuidador_id'] as String,
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'cliente_id': clienteId,
      'cuidador_id': cuidadorId,
    };
  }
}
