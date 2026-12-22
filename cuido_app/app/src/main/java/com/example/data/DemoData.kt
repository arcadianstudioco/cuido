package com.example.data

import com.example.R
import com.example.model.AlliedStore
import com.example.model.BookingFlowStatus
import com.example.model.CUIDO_ADMIN_EMAIL
import com.example.model.CUIDO_CONTRACT_VERSION
import com.example.model.Caregiver
import com.example.model.CaregiverServiceItem
import com.example.model.CaregiverVerification
import com.example.model.ChatMessage
import com.example.model.CommunityComment
import com.example.model.CommunityPost
import com.example.model.CommunityTopic
import com.example.model.ExploreSlide
import com.example.model.Favorite
import com.example.model.FeeCalculator
import com.example.model.PaymentChannelMode
import com.example.model.PaymentMethod
import com.example.model.PaymentSettings
import com.example.model.Pet
import com.example.model.PetType
import com.example.model.Profile
import com.example.model.RequestStatus
import com.example.model.Review
import com.example.model.ServiceCategory
import com.example.model.ServiceRequest
import com.example.model.ServiceUnit
import com.example.model.StoreCategory
import com.example.model.StorePlan
import com.example.model.StoreProduct
import com.example.model.StoreStatus
import com.example.model.UserRole
import com.example.model.VerificationDocType
import com.example.model.VerificationMethod
import com.example.model.VerificationStatus
import com.example.model.buildChatThreadKey
import com.example.model.buildStoreChatThreadKey

object DemoData {

    val exploreSlides: List<ExploreSlide> = listOf(
        ExploreSlide(
            title = "Paseos seguros en Laureles",
            subtitle = "Caminatas personalizadas en parques y avenidas arborizadas",
            zone = "Laureles, Medellín",
            drawableRes = R.drawable.img_slide_paseo
        ),
        ExploreSlide(
            title = "Visitas dedicadas para gatos",
            subtitle = "Alimentación, juego y compañía en la tranquilidad de tu hogar",
            zone = "El Poblado, Medellín",
            drawableRes = R.drawable.img_slide_gato
        ),
        ExploreSlide(
            title = "Perros y gatos en armonía",
            subtitle = "Alojamiento familiar libre de jaulas con atención continua",
            zone = "Sabaneta",
            drawableRes = R.drawable.img_slide_juntos
        ),
        ExploreSlide(
            title = "Guardería campestre con jardín",
            subtitle = "Patios amplios y grupos pequeños (máx. 8 perros Ley Kiara)",
            zone = "Envigado",
            drawableRes = R.drawable.img_guarderia
        ),
        ExploreSlide(
            title = "Baño, cepillado y cuidado gentil",
            subtitle = "Cuidadores pacientes que consienten a tu mascota sin estrés",
            zone = "Itagüí",
            drawableRes = R.drawable.img_cuidador_bano
        ),
        ExploreSlide(
            title = "Descanso cálido como en casa",
            subtitle = "Reportes con fotos y pago protegido por Nequi, Nu y Bancolombia",
            zone = "Belén, Medellín",
            drawableRes = R.drawable.img_slide_gato_sofa
        )
    )

    val demoClientProfile = Profile(
        id = "client-demo-1",
        nombre = "Mariana Saldarriaga",
        correo = "mariana@cuido.co",
        telefono = "+573004128890",
        rol = UserRole.CLIENTE,
        roles = setOf(UserRole.CLIENTE),
        avatarRes = R.drawable.img_avatar_clienta,
        zona = "Laureles",
        contractAcceptedAt = "2026-12-10T09:00:00Z",
        contractVersion = CUIDO_CONTRACT_VERSION
    )

    val demoClientPet = Pet(
        id = "pet-demo-1",
        profileId = "client-demo-1",
        nombre = "Bruno",
        tipo = PetType.PERRO,
        raza = "Criollo mediano",
        edad = "3 años",
        fotoRes = R.drawable.img_slide_perro_dorado
    )

    val demoCaregiverProfile = Profile(
        id = "caregiver-profile-1",
        nombre = "Sofía Restrepo",
        correo = "sofia@cuido.co",
        telefono = "+573115550101",
        rol = UserRole.CUIDADOR,
        roles = setOf(UserRole.CUIDADOR, UserRole.CLIENTE),
        avatarRes = R.drawable.img_avatar_cuidadora,
        zona = "Laureles",
        contractAcceptedAt = "2026-12-10T09:00:00Z",
        contractVersion = CUIDO_CONTRACT_VERSION
    )

    val demoStoreProfile = Profile(
        id = "store-owner-1",
        nombre = "NutriHuellas Laureles",
        correo = "tienda@cuido.co",
        telefono = "+573145550901",
        rol = UserRole.TIENDA,
        roles = setOf(UserRole.TIENDA),
        avatarRes = R.drawable.img_tienda_alimentos,
        zona = "Laureles",
        contractAcceptedAt = "2026-12-10T09:00:00Z",
        contractVersion = CUIDO_CONTRACT_VERSION
    )

    val demoAdminProfile = Profile(
        id = "admin-arcadian-1",
        nombre = "Edwin · Administración Cuido",
        correo = CUIDO_ADMIN_EMAIL,
        telefono = "+573008452025",
        rol = UserRole.ADMIN,
        roles = setOf(UserRole.ADMIN),
        avatarRes = R.drawable.img_cuido_icon,
        zona = "Medellín",
        contractAcceptedAt = "2026-12-16T08:00:00Z",
        contractVersion = CUIDO_CONTRACT_VERSION
    )

    val initialPaymentSettings = PaymentSettings(
        nequiQrUrl = null,
        nequiLlave = "300 845 2025 · Cuido Medellín",
        nuQrUrl = null,
        nuLlave = "@cuido.pagos · Cuenta Nu 4820-9104",
        bancolombiaQrUrl = null,
        bancolombiaLlave = "",
        commissionPercent = 12,
        titular = "Cuido · Arcadian Medellín",
        instrucciones = "El cliente paga el 100% del servicio a Cuido por Nequi, Nu o Bancolombia. Cuido descuenta el 12% de comisión y libera el 88% al cuidador solo tras doble confirmación."
    )

    val initialCaregivers: List<Caregiver> = listOf(
        Caregiver(
            id = "cg-1",
            profileId = "caregiver-profile-1",
            nombre = "Sofía Restrepo",
            telefono = "+573115550101",
            categoria = ServiceCategory.PASEOS,
            especialidad = "Paseadora verificada en rutas verdes",
            anosExperiencia = 5,
            experiencia = "Llevo 5 años guiando paseos individuales y en grupos muy pequeños por los bulevares de Laureles y el Primer Parque. Trabajo con arnés antitiro, hidratación constante y envío reporte y fotos en Chat Cuido.",
            zona = "Laureles",
            servicios = listOf("Paseos", "Guardería", "Cuidado de mascota"),
            preciosCop = mapOf(
                "Paseos · Primer Parque Laureles (por hora)" to 14000,
                "Guardería · Laureles (por día)" to 28000,
                "Cuidado de mascota · Laureles (por día)" to 35000
            ),
            servicesList = listOf(
                CaregiverServiceItem("srv-1a", "cg-1", ServiceCategory.PASEOS, "Laureles · Primer Parque", 14000, ServiceUnit.HORA, "Paseo personalizado con arnés en Y y agua fresca."),
                CaregiverServiceItem("srv-1b", "cg-1", ServiceCategory.GUARDERIA, "Laureles", 28000, ServiceUnit.DIA, "Jornada diurna con juegos tranquilos y siesta supervisada."),
                CaregiverServiceItem("srv-1c", "cg-1", ServiceCategory.CUIDADO_MASCOTA, "Laureles", 35000, ServiceUnit.DIA, "Cuidado dedicado en casa con reportes periódicos.")
            ),
            activo = true,
            verified = true,
            calificacionPromedio = 4.9,
            fotoPrincipalRes = R.drawable.img_slide_paseo,
            avatarRes = R.drawable.img_avatar_cuidadora,
            galeriaRes = listOf(
                R.drawable.img_slide_paseo,
                R.drawable.img_slide_perro_dorado,
                R.drawable.img_cuidador_bano
            ),
            esEjemplo = true,
            latitud = 6.2468,
            longitud = -75.5956,
            ubicacionExacta = "Sector Primer Parque de Laureles · Cra 73",
            tiposMascota = listOf("Perros", "Gatos")
        ),
        Caregiver(
            id = "cg-2",
            profileId = "cg-prof-2",
            nombre = "Mateo Gómez",
            telefono = "+573125550202",
            categoria = ServiceCategory.GUARDERIA,
            especialidad = "Guardería con jardín en casa",
            anosExperiencia = 6,
            experiencia = "Casa amplia con patio engramado en Envigado cerca al Parque Principal. Recibo máximo 6 perros al día para garantizar supervisión constante, juegos dirigidos y siestas tranquilas.",
            zona = "Envigado",
            servicios = listOf("Guardería", "Alojamiento", "Paseos"),
            preciosCop = mapOf(
                "Guardería · Envigado (por día)" to 30000,
                "Alojamiento · Envigado (por noche)" to 42000,
                "Paseos · Envigado (por hora)" to 15000
            ),
            servicesList = listOf(
                CaregiverServiceItem("srv-2a", "cg-2", ServiceCategory.GUARDERIA, "Envigado · Parque Principal", 30000, ServiceUnit.DIA, "Jardín cerrado con supervisión permanente."),
                CaregiverServiceItem("srv-2b", "cg-2", ServiceCategory.ALOJAMIENTO, "Envigado", 42000, ServiceUnit.NOCHE, "Alojamiento nocturno sin jaulas dentro de casa."),
                CaregiverServiceItem("srv-2c", "cg-2", ServiceCategory.PASEOS, "Envigado", 15000, ServiceUnit.HORA, "Caminata recreativa en zonas verdes.")
            ),
            activo = true,
            verified = true,
            calificacionPromedio = 4.9,
            fotoPrincipalRes = R.drawable.img_guarderia,
            avatarRes = R.drawable.img_slide_perro_dorado,
            galeriaRes = listOf(
                R.drawable.img_guarderia,
                R.drawable.img_alojamiento_patio,
                R.drawable.img_slide_paseo
            ),
            esEjemplo = true,
            latitud = 6.1712,
            longitud = -75.5872,
            ubicacionExacta = "Sector Parque Principal Envigado · Cll 38 Sur",
            tiposMascota = listOf("Perros")
        ),
        Caregiver(
            id = "cg-3",
            profileId = "cg-prof-3",
            nombre = "Valentina Montoya",
            telefono = "+573145550303",
            categoria = ServiceCategory.VISITAS_GATOS,
            especialidad = "Especialista en comportamiento felino",
            anosExperiencia = 4,
            experiencia = "Entiendo el lenguaje y las rutinas de los gatos para que no sufran estrés al viajar sus familias. Renuevo areneros, alimento según porción exacta, juego con cañas y administro medicación oral si lo necesitan.",
            zona = "El Poblado",
            servicios = listOf("Visitas a gatos", "Alojamiento"),
            preciosCop = mapOf(
                "Visitas a gatos · El Poblado (por hora)" to 18000,
                "Cuidado de mascota · El Poblado (por día)" to 32000,
                "Alojamiento · El Poblado (por noche)" to 38000
            ),
            servicesList = listOf(
                CaregiverServiceItem("srv-3a", "cg-3", ServiceCategory.VISITAS_GATOS, "El Poblado · Manila", 18000, ServiceUnit.HORA, "Limpieza de arenero, alimento y juego con cañas."),
                CaregiverServiceItem("srv-3b", "cg-3", ServiceCategory.CUIDADO_MASCOTA, "El Poblado", 32000, ServiceUnit.DIA, "Doble visita diaria en tu domicilio."),
                CaregiverServiceItem("srv-3c", "cg-3", ServiceCategory.ALOJAMIENTO, "El Poblado", 38000, ServiceUnit.NOCHE, "Espacio tranquilo adaptado para felinos.")
            ),
            activo = true,
            verified = true,
            calificacionPromedio = 5.0,
            fotoPrincipalRes = R.drawable.img_slide_gato,
            avatarRes = R.drawable.img_avatar_clienta,
            galeriaRes = listOf(
                R.drawable.img_slide_gato,
                R.drawable.img_slide_gato_sofa,
                R.drawable.img_slide_juntos
            ),
            esEjemplo = true,
            latitud = 6.2096,
            longitud = -75.5678,
            ubicacionExacta = "Sector Manila / Lleras · Cra 43E",
            tiposMascota = listOf("Gatos")
        ),
        Caregiver(
            id = "cg-4",
            profileId = "cg-prof-4",
            nombre = "Sebastián Toro",
            telefono = "+573155550404",
            categoria = ServiceCategory.ALOJAMIENTO,
            especialidad = "Alojamiento familiar sin jaulas",
            anosExperiencia = 7,
            experiencia = "Trabajo desde casa en Sabaneta, por lo que tu perro o gato nunca estará solo. Contamos con balcón protegido con malla de seguridad, camas ortopédicas y salidas tres veces al día.",
            zona = "Sabaneta",
            servicios = listOf("Alojamiento", "Guardería", "Paseos"),
            preciosCop = mapOf(
                "Alojamiento · Sabaneta (por noche)" to 45000,
                "Guardería · Sabaneta (por día)" to 32000,
                "Paseos · Sabaneta (por hora)" to 13000
            ),
            servicesList = listOf(
                CaregiverServiceItem("srv-4a", "cg-4", ServiceCategory.ALOJAMIENTO, "Sabaneta · Parque", 45000, ServiceUnit.NOCHE, "Balcón con malla de seguridad y camas ortopédicas."),
                CaregiverServiceItem("srv-4b", "cg-4", ServiceCategory.GUARDERIA, "Sabaneta", 32000, ServiceUnit.DIA, "Cuidado diurno sin jaulas."),
                CaregiverServiceItem("srv-4c", "cg-4", ServiceCategory.PASEOS, "Sabaneta", 13000, ServiceUnit.HORA, "Paseos diarios en zona residencial.")
            ),
            activo = true,
            verified = true,
            calificacionPromedio = 4.8,
            fotoPrincipalRes = R.drawable.img_slide_juntos,
            avatarRes = R.drawable.img_slide_paseo,
            galeriaRes = listOf(
                R.drawable.img_slide_juntos,
                R.drawable.img_alojamiento_patio,
                R.drawable.img_slide_gato_sofa
            ),
            esEjemplo = true,
            latitud = 6.1518,
            longitud = -75.6164,
            ubicacionExacta = "Sector Parque de Sabaneta · Cra 45",
            tiposMascota = listOf("Perros", "Gatos")
        ),
        Caregiver(
            id = "cg-5",
            profileId = "cg-prof-5",
            nombre = "Camila Vélez",
            telefono = "+573165550505",
            categoria = ServiceCategory.BANO,
            especialidad = "Baño relajante y peluquería suave",
            anosExperiencia = 5,
            experiencia = "Estética canina y felina de bajo estrés en Itagüí. Uso champú hipoalergénico de avena, secado silencioso y cepillado profundo sin ataduras ni jaulas de espera.",
            zona = "Itagüí",
            servicios = listOf("Baño", "Paseos"),
            preciosCop = mapOf(
                "Baño · Itagüí (por día)" to 35000,
                "Cuidado de mascota · Itagüí (por día)" to 40000,
                "Paseos · Itagüí (por hora)" to 12000
            ),
            servicesList = listOf(
                CaregiverServiceItem("srv-5a", "cg-5", ServiceCategory.BANO, "Itagüí · Parque Obrero", 35000, ServiceUnit.DIA, "Baño hidratante con avena y secado silencioso."),
                CaregiverServiceItem("srv-5b", "cg-5", ServiceCategory.CUIDADO_MASCOTA, "Itagüí", 40000, ServiceUnit.DIA, "Cuidado y cepillado personalizado."),
                CaregiverServiceItem("srv-5c", "cg-5", ServiceCategory.PASEOS, "Itagüí", 12000, ServiceUnit.HORA, "Paseo tranquilo cerca de tu casa.")
            ),
            activo = true,
            verified = true,
            calificacionPromedio = 4.9,
            fotoPrincipalRes = R.drawable.img_mascota_bulldog,
            avatarRes = R.drawable.img_avatar_cuidadora,
            galeriaRes = listOf(
                R.drawable.img_mascota_bulldog,
                R.drawable.img_slide_perro_dorado,
                R.drawable.img_guarderia
            ),
            esEjemplo = true,
            latitud = 6.1730,
            longitud = -75.6112,
            ubicacionExacta = "Sector Parque Obrero Itagüí · Cll 51",
            tiposMascota = listOf("Perros", "Gatos")
        ),
        Caregiver(
            id = "cg-6",
            profileId = "cg-prof-6",
            nombre = "Andrés Ospina",
            telefono = "+573175550606",
            categoria = ServiceCategory.ADIESTRAMIENTO,
            especialidad = "Educación canina en refuerzo positivo",
            anosExperiencia = 8,
            experiencia = "Educador canino enfocado en paseo sin tirones, socialización respetuosa y manejo de ansiedad por separación en Medellín. Sesiones prácticas en Belén y sectores aledaños.",
            zona = "Belén",
            servicios = listOf("Adiestramiento", "Paseos", "Guardería"),
            preciosCop = mapOf(
                "Adiestramiento · Belén (por hora)" to 55000,
                "Paseos · Belén (por hora)" to 16000,
                "Guardería · Belén (por día)" to 35000
            ),
            servicesList = listOf(
                CaregiverServiceItem("srv-6a", "cg-6", ServiceCategory.ADIESTRAMIENTO, "Belén · Parque", 55000, ServiceUnit.HORA, "Refuerzo positivo y obediencia básica."),
                CaregiverServiceItem("srv-6b", "cg-6", ServiceCategory.PASEOS, "Belén", 16000, ServiceUnit.HORA, "Paseo educativo sin tirones."),
                CaregiverServiceItem("srv-6c", "cg-6", ServiceCategory.GUARDERIA, "Belén", 35000, ServiceUnit.DIA, "Guardería con rutinas educativas.")
            ),
            activo = true,
            verified = false,
            calificacionPromedio = 4.8,
            fotoPrincipalRes = R.drawable.img_slide_perro_dorado,
            avatarRes = R.drawable.img_guarderia,
            galeriaRes = listOf(
                R.drawable.img_slide_perro_dorado,
                R.drawable.img_slide_paseo,
                R.drawable.img_guarderia
            ),
            esEjemplo = true,
            latitud = 6.2314,
            longitud = -75.6042,
            ubicacionExacta = "Sector Parque de Belén · Cll 30",
            tiposMascota = listOf("Perros")
        ),
        Caregiver(
            id = "cg-7",
            profileId = "cg-prof-7",
            nombre = "Lucía Echeverri",
            telefono = "+573185550707",
            categoria = ServiceCategory.VISITAS_GATOS,
            especialidad = "Cuidadora cat-friendly y mascotas senior",
            anosExperiencia = 4,
            experiencia = "Amo acompañar gatos tímidos y perros mayores que requieren calma y rutinas puntuales en Laureles. Envío reporte detallado con foto en Chat Cuido en cada visita.",
            zona = "Laureles",
            servicios = listOf("Visitas a gatos", "Guardería", "Alojamiento"),
            preciosCop = mapOf(
                "Visitas a gatos · Laureles (por hora)" to 16000,
                "Guardería · Laureles (por día)" to 26000,
                "Alojamiento · Laureles (por noche)" to 38000
            ),
            servicesList = listOf(
                CaregiverServiceItem("srv-7a", "cg-7", ServiceCategory.VISITAS_GATOS, "Laureles · Segundo Parque", 16000, ServiceUnit.HORA, "Cuidado gentil para gatos tímidos o senior."),
                CaregiverServiceItem("srv-7b", "cg-7", ServiceCategory.GUARDERIA, "Laureles", 26000, ServiceUnit.DIA, "Ambiente silencioso y cómodo."),
                CaregiverServiceItem("srv-7c", "cg-7", ServiceCategory.ALOJAMIENTO, "Laureles", 38000, ServiceUnit.NOCHE, "Descanso supervisado toda la noche.")
            ),
            activo = true,
            verified = true,
            calificacionPromedio = 4.9,
            fotoPrincipalRes = R.drawable.img_slide_gato_sofa,
            avatarRes = R.drawable.img_avatar_cuidadora,
            galeriaRes = listOf(
                R.drawable.img_slide_gato_sofa,
                R.drawable.img_slide_gato,
                R.drawable.img_slide_juntos
            ),
            esEjemplo = true,
            latitud = 6.2404,
            longitud = -75.5908,
            ubicacionExacta = "Sector Segundo Parque Laureles · Circular 74",
            tiposMascota = listOf("Gatos", "Perros")
        ),
        Caregiver(
            id = "cg-8",
            profileId = "cg-prof-8",
            nombre = "Juan Pablo Arango",
            telefono = "+573195550808",
            categoria = ServiceCategory.VETERINARIO,
            especialidad = "Médico veterinario a domicilio",
            anosExperiencia = 9,
            experiencia = "Médico veterinario egresado en Antioquia. Realizo consultas preventivas, vacunación, desparasitación y emisión de certificados de salud en la comodidad de tu casa sin el estrés de la clínica.",
            zona = "Envigado",
            servicios = listOf("Veterinario a domicilio", "Alojamiento"),
            preciosCop = mapOf(
                "Veterinario a domicilio · Envigado (por hora)" to 65000,
                "Cuidado de mascota · Envigado (por día)" to 45000,
                "Alojamiento · Envigado (por noche)" to 50000
            ),
            servicesList = listOf(
                CaregiverServiceItem("srv-8a", "cg-8", ServiceCategory.VETERINARIO, "Envigado · El Esmeraldal", 65000, ServiceUnit.HORA, "Consulta preventiva y certificado de salud en casa."),
                CaregiverServiceItem("srv-8b", "cg-8", ServiceCategory.CUIDADO_MASCOTA, "Envigado", 45000, ServiceUnit.DIA, "Supervisión de post-operatorios o medicación."),
                CaregiverServiceItem("srv-8c", "cg-8", ServiceCategory.ALOJAMIENTO, "Envigado", 50000, ServiceUnit.NOCHE, "Alojamiento con monitoreo médico veterinario.")
            ),
            activo = true,
            verified = true,
            calificacionPromedio = 5.0,
            fotoPrincipalRes = R.drawable.img_alojamiento_patio,
            avatarRes = R.drawable.img_cuidador_bano,
            galeriaRes = listOf(
                R.drawable.img_alojamiento_patio,
                R.drawable.img_cuidador_bano,
                R.drawable.img_guarderia
            ),
            esEjemplo = true,
            latitud = 6.1656,
            longitud = -75.5798,
            ubicacionExacta = "Sector Loma del Esmeraldal · Envigado",
            tiposMascota = listOf("Perros", "Gatos")
        )
    )

    val initialVerifications: List<CaregiverVerification> = listOf(
        CaregiverVerification(
            id = "ver-pending-1",
            caregiverId = "cg-6",
            caregiverName = "Andrés Ospina",
            documentoTipo = VerificationDocType.CEDULA_CIUDADANIA,
            frenteUrl = null,
            reversoUrl = null,
            metodo = VerificationMethod.MANUAL,
            qrToken = null,
            estado = VerificationStatus.EN_REVISION,
            creadoEn = "Hoy"
        )
    )

    val initialReviews: List<Review> = listOf(
        Review(
            id = "rev-1",
            clienteId = "c-101",
            clienteNombre = "Carolina Mejía",
            cuidadorId = "cg-1",
            solicitudId = "req-seed-1",
            estrellas = 5,
            comentario = "Sofía es increíble. Mi perra Luna sale feliz apenas la ve y siempre nos manda fotos por Chat Cuido.",
            creadoEn = "Hace 3 días"
        ),
        Review(
            id = "rev-2",
            clienteId = "c-102",
            clienteNombre = "Daniela Zapata",
            cuidadorId = "cg-1",
            solicitudId = "req-seed-2",
            estrellas = 5,
            comentario = "Muy puntual y cariñosa. Excelente manejo de correa y mucha paciencia.",
            creadoEn = "Hace 2 semanas"
        ),
        Review(
            id = "rev-3",
            clienteId = "c-103",
            clienteNombre = "Felipe Uribe",
            cuidadorId = "cg-2",
            solicitudId = "req-seed-3",
            estrellas = 5,
            comentario = "El jardín de Mateo en Envigado es un paraíso para los perros. Volvió cansado y feliz.",
            creadoEn = "Hace 5 días"
        ),
        Review(
            id = "rev-4",
            clienteId = "c-104",
            clienteNombre = "Natalia Londoño",
            cuidadorId = "cg-3",
            solicitudId = "req-seed-4",
            estrellas = 5,
            comentario = "Valentina conquistó a mi gato en la primera visita. Todo limpio y súper cumplida.",
            creadoEn = "Hace 1 semana"
        ),
        Review(
            id = "rev-5",
            clienteId = "c-105",
            clienteNombre = "Esteban Correa",
            cuidadorId = "cg-4",
            solicitudId = "req-seed-5",
            estrellas = 5,
            comentario = "Dejé a Max 3 noches en Sabaneta y estuvo como rey. Muy recomendado.",
            creadoEn = "Hace 4 días"
        ),
        Review(
            id = "rev-6",
            clienteId = "c-106",
            clienteNombre = "Laura Giraldo",
            cuidadorId = "cg-5",
            solicitudId = "req-seed-6",
            estrellas = 5,
            comentario = "Camila dejó a mi bulldog francés oliendo delicioso y súper tranquilo.",
            creadoEn = "Hace 6 días"
        ),
        Review(
            id = "rev-7",
            clienteId = "c-107",
            clienteNombre = "Alejandro Ríos",
            cuidadorId = "cg-6",
            solicitudId = "req-seed-7",
            estrellas = 5,
            comentario = "En dos sesiones con Andrés mejoró muchísimo el paseo sin jalones en Belén.",
            creadoEn = "Hace 10 días"
        ),
        Review(
            id = "rev-8",
            clienteId = "c-108",
            clienteNombre = "Paula Valencia",
            cuidadorId = "cg-7",
            solicitudId = "req-seed-8",
            estrellas = 5,
            comentario = "Lucía cuidó a mis dos gatos con muchísima delicadeza.",
            creadoEn = "Hace 2 días"
        ),
        Review(
            id = "rev-9",
            clienteId = "c-109",
            clienteNombre = "Santiago Pérez",
            cuidadorId = "cg-8",
            solicitudId = "req-seed-9",
            estrellas = 5,
            comentario = "Atención veterinaria súper profesional en casa y certificado al día.",
            creadoEn = "Hace 1 semana"
        )
    )

    val initialRequests: List<ServiceRequest> = listOf(
        ServiceRequest(
            id = "req-demo-completed",
            clienteId = "client-demo-1",
            clienteNombre = "Mariana Saldarriaga",
            clienteTelefono = "+573004128890",
            cuidadorId = "cg-2",
            cuidadorNombre = "Mateo Gómez",
            cuidadorTelefono = "+573125550202",
            cuidadorZona = "Envigado",
            servicio = "Guardería · Envigado (por día)",
            mascotaResumen = "Bruno · Perro · Criollo mediano · 3 años",
            mascotaNombre = "Bruno",
            mascotaTipo = "Perro",
            mascotaRaza = "Criollo mediano",
            mascotaEdad = "3 años",
            fecha = "10 Dic 2026",
            hora = "09:00 AM",
            mensaje = "Bruno es muy sociable y le encanta jugar con pelota.",
            estado = RequestStatus.COMPLETADA,
            flujoEstado = BookingFlowStatus.PAGO_LIBERADO,
            precioBaseCop = 40000,
            tarifaClienteCop = 0,
            comisionCuidadorCop = FeeCalculator.caregiverCommission(40000),
            totalPagadoCop = 40000,
            metodoPago = PaymentMethod.NEQUI_QR,
            canalPago = PaymentChannelMode.QR,
            comprobanteCodigo = "CUIDO-104820",
            comprobanteReferencia = "NEQ-784120",
            pagoProtegidoLiberado = true,
            caregiverFinishedAt = "10 Dic 2026 · 05:30 PM",
            clientConfirmedAt = "10 Dic 2026 · 06:00 PM",
            creadoEn = "10 Dic 2026"
        ),
        ServiceRequest(
            id = "req-demo-pending",
            clienteId = "client-demo-1",
            clienteNombre = "Mariana Saldarriaga",
            clienteTelefono = "+573004128890",
            cuidadorId = "cg-1",
            cuidadorNombre = "Sofía Restrepo",
            cuidadorTelefono = "+573115550101",
            cuidadorZona = "Laureles",
            servicio = "Paseos · Primer Parque Laureles (por hora)",
            mascotaResumen = "Bruno · Perro · Criollo mediano · 3 años",
            mascotaNombre = "Bruno",
            mascotaTipo = "Perro",
            mascotaRaza = "Criollo mediano",
            mascotaEdad = "3 años",
            fecha = "18 Dic 2026",
            hora = "04:00 PM",
            mensaje = "Hola Sofía, quisiera paseo por el Primer Parque de Laureles.",
            estado = RequestStatus.PENDIENTE,
            flujoEstado = BookingFlowStatus.PAGADO_POR_VERIFICAR,
            precioBaseCop = 14000,
            tarifaClienteCop = 0,
            comisionCuidadorCop = FeeCalculator.caregiverCommission(14000),
            totalPagadoCop = 14000,
            metodoPago = PaymentMethod.NU,
            canalPago = PaymentChannelMode.LLAVE,
            comprobanteCodigo = "CUIDO-109312",
            comprobanteReferencia = "NU-993014",
            pagoProtegidoLiberado = false,
            creadoEn = "Hoy"
        )
    )

    val initialFavorites: List<Favorite> = listOf(
        Favorite(
            id = "fav-1",
            clienteId = "client-demo-1",
            clienteNombre = "Mariana Saldarriaga",
            cuidadorId = "cg-1"
        ),
        Favorite(
            id = "fav-2",
            clienteId = "c-101",
            clienteNombre = "Carolina Mejía",
            cuidadorId = "cg-1"
        ),
        Favorite(
            id = "fav-3",
            clienteId = "client-demo-1",
            clienteNombre = "Mariana Saldarriaga",
            cuidadorId = "cg-3"
        )
    )

    val initialCommunityPosts: List<CommunityPost> = listOf(
        CommunityPost(
            id = "post-1",
            authorId = "caregiver-profile-1",
            authorName = "Sofía Restrepo",
            authorRole = UserRole.CUIDADOR,
            authorAvatarRes = R.drawable.img_avatar_cuidadora,
            zone = "Laureles",
            petName = "Max y Kira",
            topic = CommunityTopic.MOMENTOS_CUIDADO,
            caption = "Tarde fresca caminando por la Av. Nutibara. Max ya domina el paseo sin tirones y Kira disfrutó muchísimo el descanso a la sombra con agua fresca.",
            fallbackRes = R.drawable.img_slide_paseo,
            likesCount = 18,
            likedByMe = false,
            comments = listOf(
                CommunityComment(
                    id = "com-1",
                    authorName = "Carolina Mejía",
                    authorRole = UserRole.CLIENTE,
                    text = "Qué belleza verlos tan tranquilos, Sofía siempre cuida cada detalle.",
                    createdAt = "Hace 2 h"
                )
            ),
            caregiverId = "cg-1",
            createdAt = "Hace 3 horas",
            isExample = true
        ),
        CommunityPost(
            id = "post-2",
            authorId = "client-demo-1",
            authorName = "Mariana Saldarriaga",
            authorRole = UserRole.CLIENTE,
            authorAvatarRes = R.drawable.img_avatar_clienta,
            zone = "Envigado",
            petName = "Bruno",
            topic = CommunityTopic.MASCOTAS,
            caption = "Les presento a Bruno después de su día de guardería con Mateo. Llegó feliz, cansado de jugar en el jardín y súper consentido.",
            fallbackRes = R.drawable.img_guarderia,
            likesCount = 24,
            likedByMe = true,
            comments = listOf(
                CommunityComment(
                    id = "com-2",
                    authorName = "Mateo Gómez",
                    authorRole = UserRole.CUIDADOR,
                    text = "¡Bruno es un caballero en el patio! Siempre bienvenido.",
                    createdAt = "Ayer"
                )
            ),
            caregiverId = "cg-2",
            createdAt = "Ayer",
            isExample = true
        ),
        CommunityPost(
            id = "post-3",
            authorId = "cg-prof-3",
            authorName = "Valentina Montoya",
            authorRole = UserRole.CUIDADOR,
            authorAvatarRes = R.drawable.img_avatar_clienta,
            zone = "El Poblado",
            petName = "Milo",
            topic = CommunityTopic.RECOMENDACIONES,
            caption = "Consejo para visitas a gatos: en los primeros 10 minutos deja que te huelan sin forzar el contacto y usa juego con caña antes de servir su comida.",
            fallbackRes = R.drawable.img_slide_gato,
            likesCount = 31,
            likedByMe = false,
            comments = emptyList(),
            caregiverId = "cg-3",
            createdAt = "Hace 2 días",
            isExample = true
        ),
        CommunityPost(
            id = "post-4",
            authorId = "cg-prof-4",
            authorName = "Sebastián Toro",
            authorRole = UserRole.CUIDADOR,
            authorAvatarRes = R.drawable.img_slide_paseo,
            zone = "Sabaneta",
            petName = "Coco y Nala",
            topic = CommunityTopic.MOMENTOS_CUIDADO,
            caption = "Siesta tranquila en casa después de la caminata de la mañana. Adaptación perfecta entre perro y gato con supervisión permanente.",
            fallbackRes = R.drawable.img_slide_juntos,
            likesCount = 15,
            likedByMe = false,
            comments = emptyList(),
            caregiverId = "cg-4",
            createdAt = "Hace 3 días",
            isExample = true
        )
    )

    val initialChatMessages: List<ChatMessage> = listOf(
        ChatMessage(
            id = "msg-1",
            threadKey = buildChatThreadKey("client-demo-1", "cg-1"),
            senderId = "system",
            senderName = "Cuido",
            senderRole = UserRole.CUIDADOR,
            text = "Solicitud enviada · Paseos para Bruno (18 Dic 2026 · 04:00 PM) · Folio #CUIDO-109312",
            timestamp = "10:15 AM",
            isSystemNotice = true
        ),
        ChatMessage(
            id = "msg-2",
            threadKey = buildChatThreadKey("client-demo-1", "cg-1"),
            senderId = "client-demo-1",
            senderName = "Mariana Saldarriaga",
            senderRole = UserRole.CLIENTE,
            text = "Hola Sofía, ¿cómo estás? Quiero saber si Bruno puede ir con arnés en Y por el Primer Parque de Laureles.",
            timestamp = "10:16 AM"
        ),
        ChatMessage(
            id = "msg-3",
            threadKey = buildChatThreadKey("client-demo-1", "cg-1"),
            senderId = "caregiver-profile-1",
            senderName = "Sofía Restrepo",
            senderRole = UserRole.CUIDADOR,
            text = "¡Hola Mariana! Claro que sí, trabajo con arnés en Y y llevo agua fresca para la caminata.",
            timestamp = "10:21 AM"
        ),
        ChatMessage(
            id = "msg-4",
            threadKey = buildChatThreadKey("client-demo-1", "cg-2"),
            senderId = "system",
            senderName = "Cuido",
            senderRole = UserRole.CUIDADOR,
            text = "Pago verificado · Guardería con Mateo Gómez · Folio #CUIDO-104820",
            timestamp = "10 Dic · 08:20 AM",
            isSystemNotice = true
        ),
        ChatMessage(
            id = "msg-5",
            threadKey = buildChatThreadKey("client-demo-1", "cg-2"),
            senderId = "cg-prof-2",
            senderName = "Mateo Gómez",
            senderRole = UserRole.CUIDADOR,
            text = "¡Hola Mariana! Bruno llegó súper contento al jardín, ya jugó pelota con otros dos perros tranquilos.",
            timestamp = "10 Dic · 11:05 AM"
        ),
        ChatMessage(
            id = "msg-6",
            threadKey = buildChatThreadKey("client-demo-1", "cg-2"),
            senderId = "client-demo-1",
            senderName = "Mariana Saldarriaga",
            senderRole = UserRole.CLIENTE,
            text = "Mil gracias Mateo, qué tranquilidad verlo tan feliz.",
            timestamp = "10 Dic · 11:12 AM"
        ),
        ChatMessage(
            id = "msg-store-1",
            threadKey = buildStoreChatThreadKey("client-demo-1", "store-1"),
            senderId = "client-demo-1",
            senderName = "Mariana Saldarriaga",
            senderRole = UserRole.CLIENTE,
            text = "Hola NutriHuellas, ¿tienen disponible Alimento Natural Salmón & Avena 4 kg? Guárdeme uno, que voy de camino.",
            timestamp = "Hoy · 09:40 AM"
        ),
        ChatMessage(
            id = "msg-store-2",
            threadKey = buildStoreChatThreadKey("client-demo-1", "store-1"),
            senderId = "store-owner-1",
            senderName = "NutriHuellas Laureles",
            senderRole = UserRole.TIENDA,
            text = "¡Hola Mariana! Sí tenemos stock disponible en el Primer Parque de Laureles hasta las 7:30 p.m. Con gusto te lo apartamos por aquí.",
            timestamp = "Hoy · 09:44 AM"
        )
    )

    val initialStores: List<AlliedStore> = listOf(
        AlliedStore(
            id = "store-1",
            ownerId = "store-owner-1",
            nombre = "NutriHuellas Laureles",
            correo = "tienda@cuido.co",
            telefono = "+573145550901",
            zona = "Medellín",
            sector = "Laureles",
            direccion = "Circular 73B # 39-18, Primer Parque",
            categoria = StoreCategory.ALIMENTOS,
            descripcion = "Tienda especializada en nutrición natural, dietas BARF balanceadas, concentrados holísticos y snacks horneados sin conservantes para perros y gatos.",
            fotoRes = R.drawable.img_tienda_alimentos,
            horario = "Lun–Sáb 8:30 a.m. – 7:30 p.m. · Dom 10:00 a.m. – 3:00 p.m.",
            vende = listOf("Alimento natural y holístico", "Snacks deshidratados", "Arenas para gato"),
            noVende = listOf("Medicamentos formulados de control especial", "Venta de animales"),
            haceDomicilios = true,
            soloRecogida = false,
            plan = StorePlan.PREMIUM,
            estado = StoreStatus.ACTIVA,
            contractAcceptedAt = "2026-12-10T09:00:00Z",
            esEjemplo = true,
            latitud = 6.2452,
            longitud = -75.5952,
            products = listOf(
                StoreProduct(
                    id = "prod-1",
                    storeId = "store-1",
                    nombre = "Alimento Natural Salmón & Avena",
                    presentacion = "Bolsa x 4 kg",
                    precioCop = 118000,
                    fallbackRes = R.drawable.img_prod_salmon_alimento,
                    descripcion = "Fórmula hipoalergénica para perros adultos con omegas naturales de salmón y avena integral."
                ),
                StoreProduct(
                    id = "prod-2",
                    storeId = "store-1",
                    nombre = "Snacks Deshidratados de Pechuga",
                    presentacion = "Paquete x 150 g",
                    precioCop = 24000,
                    fallbackRes = R.drawable.img_prod_snacks_pollo,
                    descripcion = "Premios 100% proteína horneados a baja temperatura para entrenamientos y paseos."
                ),
                StoreProduct(
                    id = "prod-3",
                    storeId = "store-1",
                    nombre = "Arena Aglutinante Lavanda",
                    presentacion = "Saco x 10 kg",
                    precioCop = 42000,
                    fallbackRes = R.drawable.img_prod_arena_lavanda,
                    descripcion = "Control prolongado de olores, compactación rápida y libre de polvo para gatos."
                )
            )
        ),
        AlliedStore(
            id = "store-2",
            ownerId = "store-owner-2",
            nombre = "Itagüí Pet Market & Hogar",
            correo = "hola@itaguipetmarket.co",
            telefono = "+573155550902",
            zona = "Itagüí",
            sector = "Santa María",
            direccion = "Calle 75 # 52D-24, frente al Parque del Artista",
            categoria = StoreCategory.ALIMENTOS,
            descripcion = "Supermercado para mascotas en Itagüí con alimento seco y húmedo, antipulgas, arenas y domicilios el mismo día en todo el sur.",
            fotoRes = R.drawable.img_tienda_alimentos,
            horario = "Lun–Sáb 8:00 a.m. – 7:00 p.m.",
            vende = listOf("Concentrados adultos y cachorros", "Comederos y bebederos", "Arenas sanitarias"),
            noVende = listOf("Consulta veterinaria presencial", "Guardería"),
            haceDomicilios = true,
            soloRecogida = false,
            plan = StorePlan.DESTACADO,
            estado = StoreStatus.ACTIVA,
            contractAcceptedAt = "2026-12-10T09:00:00Z",
            esEjemplo = true,
            latitud = 6.1835,
            longitud = -75.6038,
            products = listOf(
                StoreProduct(
                    id = "prod-4",
                    storeId = "store-2",
                    nombre = "Concentrado Cordero Razas Medianas",
                    presentacion = "Bulto x 8 kg",
                    precioCop = 149000,
                    fallbackRes = R.drawable.img_prod_salmon_alimento,
                    descripcion = "Alta digestibilidad y cuidado articular diario."
                ),
                StoreProduct(
                    id = "prod-5",
                    storeId = "store-2",
                    nombre = "Comedero Doble Antideslizante Cerámica",
                    presentacion = "2 tazones 600 ml + base",
                    precioCop = 56000,
                    fallbackRes = R.drawable.img_tienda_accesorios,
                    descripcion = "Base en madera natural con dos tazones lavables."
                )
            )
        ),
        AlliedStore(
            id = "store-3",
            ownerId = "store-owner-3",
            nombre = "Taller del Collar",
            correo = "contacto@tallerdelcollar.co",
            telefono = "+573165550903",
            zona = "Medellín",
            sector = "El Poblado",
            direccion = "Carrera 37 # 8A-42, Provenza",
            categoria = StoreCategory.ACCESORIOS,
            descripcion = "Arneses ergonómicos en Y, correas manos libres, camas tejidas lavables y placas grabadas en acero inoxidable para paseos seguros.",
            fotoRes = R.drawable.img_tienda_accesorios,
            horario = "Mar–Dom 10:00 a.m. – 7:00 p.m.",
            vende = listOf("Arneses antitiro en Y", "Camas ortopédicas y nido", "Placas grabadas"),
            noVende = listOf("Alimento húmedo", "Medicamentos"),
            haceDomicilios = false,
            soloRecogida = true,
            plan = StorePlan.DESTACADO,
            estado = StoreStatus.ACTIVA,
            contractAcceptedAt = "2026-12-10T09:00:00Z",
            esEjemplo = true,
            latitud = 6.2089,
            longitud = -75.5665,
            products = listOf(
                StoreProduct(
                    id = "prod-6",
                    storeId = "store-3",
                    nombre = "Arnés Ergonómico Antitiro en Y",
                    presentacion = "Tallas S / M / L",
                    precioCop = 78000,
                    fallbackRes = R.drawable.img_prod_arnes_antitiro,
                    descripcion = "Ajuste en cuatro puntos sin presión en el cuello."
                ),
                StoreProduct(
                    id = "prod-7",
                    storeId = "store-3",
                    nombre = "Cama Nido Tejida Lavable",
                    presentacion = "Mediana (70 cm)",
                    precioCop = 135000,
                    fallbackRes = R.drawable.img_prod_cama_nido,
                    descripcion = "Relleno hipoalergénico suave para descanso profundo."
                )
            )
        ),
        AlliedStore(
            id = "store-4",
            ownerId = "store-owner-4",
            nombre = "Clínica & Spa Garrafitas",
            correo = "citas@garrafitas.co",
            telefono = "+573175550904",
            zona = "Itagüí",
            sector = "Ditaires",
            direccion = "Carrera 59 # 36-14, Sector Ditaires",
            categoria = StoreCategory.VETERINARIA,
            descripcion = "Consulta general, vacunación completa, certificados de salud Ley Kiara 2480 y farmacia veterinaria con atención cálida sin estrés.",
            fotoRes = R.drawable.img_tienda_veterinaria,
            horario = "Lun–Sáb 8:00 a.m. – 6:30 p.m.",
            vende = listOf("Certificados de salud Ley Kiara", "Pipetas antipulgas", "Vacunas al día"),
            noVende = listOf("Accesorios de moda", "Hospitalización nocturna"),
            haceDomicilios = false,
            soloRecogida = true,
            plan = StorePlan.BASICO,
            estado = StoreStatus.ACTIVA,
            contractAcceptedAt = "2026-12-10T09:00:00Z",
            esEjemplo = true,
            latitud = 6.1674,
            longitud = -75.6192,
            products = listOf(
                StoreProduct(
                    id = "prod-8",
                    storeId = "store-4",
                    nombre = "Certificado de Salud + Chequeo Preventivo",
                    presentacion = "Consulta presencial",
                    precioCop = 48000,
                    fallbackRes = R.drawable.img_tienda_veterinaria,
                    descripcion = "Valoración clínica completa y validación de vacunas."
                ),
                StoreProduct(
                    id = "prod-9",
                    storeId = "store-4",
                    nombre = "Pipeta Antipulgas Mensual",
                    presentacion = "Dosis 10–25 kg",
                    precioCop = 38000,
                    fallbackRes = R.drawable.img_prod_pipeta_antipulgas,
                    descripcion = "Protección externa de amplio espectro por 30 días."
                )
            )
        ),
        AlliedStore(
            id = "store-5",
            ownerId = "store-owner-5",
            nombre = "Estética Canina & Felina Belén",
            correo = "agenda@esteticabelen.co",
            telefono = "+573185550905",
            zona = "Medellín",
            sector = "Belén",
            direccion = "Calle 30A # 76-22, Belén La Palma",
            categoria = StoreCategory.PELUQUERIA,
            descripcion = "Baño dermatológico con agua tibia, deslanado sin máquinas agresivas, corte de uñas y spa relajante con aromaterapia suave.",
            fotoRes = R.drawable.img_cuidador_bano,
            horario = "Lun–Sáb 9:00 a.m. – 6:00 p.m.",
            vende = listOf("Baño dermatológico", "Corte higiénico y uñas", "Deslanado suave"),
            noVende = listOf("Concentrados", "Cirugías"),
            haceDomicilios = false,
            soloRecogida = true,
            plan = StorePlan.BASICO,
            estado = StoreStatus.ACTIVA,
            contractAcceptedAt = "2026-12-10T09:00:00Z",
            esEjemplo = true,
            latitud = 6.2328,
            longitud = -75.5998,
            products = listOf(
                StoreProduct(
                    id = "prod-10",
                    storeId = "store-5",
                    nombre = "Baño Hidratante + Corte de Uñas",
                    presentacion = "Raza mediana",
                    precioCop = 45000,
                    fallbackRes = R.drawable.img_cuidador_bano,
                    descripcion = "Shampoo de avena, secado silencioso y cepillado."
                )
            )
        ),
        AlliedStore(
            id = "store-6",
            ownerId = "store-owner-6",
            nombre = "Repostería Bigotes Sur",
            correo = "pedidos@bigotessur.co",
            telefono = "+573195550906",
            zona = "Itagüí",
            sector = "Centro Itagüí",
            direccion = "Carrera 50 # 51-19, Itagüí",
            categoria = StoreCategory.OTRO,
            descripcion = "Tortas de cumpleaños aptas para perros y gatos, helados de yogur griego sin lactosa y kits de bienvenida para cachorros.",
            fotoRes = R.drawable.img_tienda_accesorios,
            horario = "Mar–Dom 10:00 a.m. – 6:00 p.m.",
            vende = listOf("Tortas pet-friendly", "Helados sin lactosa", "Kits de bienvenida"),
            noVende = listOf("Medicamentos", "Alimento seco por bulto"),
            haceDomicilios = true,
            soloRecogida = false,
            plan = StorePlan.DESTACADO,
            estado = StoreStatus.PENDIENTE,
            contractAcceptedAt = "2026-12-15T11:00:00Z",
            esEjemplo = true,
            latitud = 6.1726,
            longitud = -75.6114,
            products = listOf(
                StoreProduct(
                    id = "prod-11",
                    storeId = "store-6",
                    nombre = "Torta Celebración Zanahoria & Manzana",
                    presentacion = "Porción 400 g",
                    precioCop = 36000,
                    fallbackRes = R.drawable.img_tienda_alimentos,
                    descripcion = "Sin azúcar ni sal añadida, decorada con algarrobo."
                )
            )
        )
    )
}
