import 'models.dart';

/// Datos de demostración para ver el diseño. Al conectar Supabase,
/// esta lista se reemplaza por la tabla `caregivers` (ver README).
const heroImages = <String>[
  'https://images.unsplash.com/photo-1543466835-00a7907e9de1?w=1600&q=80',
  'https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?w=1600&q=80',
  'https://images.unsplash.com/photo-1601758228041-f3b2795255f1?w=1600&q=80',
  'https://images.unsplash.com/photo-1548199973-03cce0bbc87b?w=1600&q=80',
  'https://images.unsplash.com/photo-1573865526739-10659fec78a5?w=1600&q=80',
  'https://images.unsplash.com/photo-1450778869180-41d0601e046e?w=1600&q=80',
];

const categories = <String>[
  'Todos',
  'Paseos',
  'Guardería',
  'Alojamiento',
  'Visitas a gatos',
  'Baño',
  'Adiestramiento',
];

const zones = <String>[
  'Itagüí',
  'Envigado',
  'Sabaneta',
  'Laureles',
  'El Poblado',
  'Belén',
  'La Estrella',
  'Medellín centro',
];

const demoCaregivers = <Caregiver>[
  Caregiver(
    id: 'demo-1',
    name: 'Valentina Ríos',
    category: 'Paseos y guardería',
    zone: 'Itagüí',
    priceCop: 14000,
    rating: 4.97,
    reviews: 128,
    years: 4,
    experience: 'Cuido perros de todos los tamaños en Ditaires y Santa María. Paseos con foto y ubicación en vivo, agua fresca y mucho cariño.',
    photoUrl: 'https://images.unsplash.com/photo-1601758228041-f3b2795255f1?w=1200&q=80',
    services: ['Paseos', 'Guardería'], prices: {'Paseos':14000,'Guardería':30000}, qrNequi:'QR Nequi', qrNu:'Llave Nu', qrBancolombia:'QR Bancolombia', barrio: 'Ditaires', lat: 6.18012, lng: -75.61420, petTypes: ['Perros','Gatos'], 
  ),
  Caregiver(
    id: 'demo-2',
    name: 'Andrés Molina',
    category: 'Alojamiento en casa',
    zone: 'Envigado',
    priceCop: 42000,
    rating: 4.92,
    reviews: 86,
    years: 6,
    experience: 'Casa con patio cerrado, sin jaulas. Tu perro duerme adentro, come a su hora y te mando fotos todos los días.',
    photoUrl: 'https://images.unsplash.com/photo-1543466835-00a7907e9de1?w=1200&q=80',
    services: ['Alojamiento', 'Guardería', 'Paseos'], prices: {'Alojamiento':42000,'Guardería':32000,'Paseos':15000}, qrNequi:'QR Nequi', qrNu:'Llave Nu', qrBancolombia:'QR Bancolombia', barrio: 'La Magnolia', lat: 6.17490, lng: -75.58274, petTypes: ['Perros'], 
  ),
  Caregiver(
    id: 'demo-3',
    name: 'Camila Torres',
    category: 'Especialista en gatos',
    zone: 'Laureles',
    priceCop: 18000,
    rating: 5.0,
    reviews: 64,
    years: 3,
    experience: 'Visitas a domicilio para gatos: comida, arena limpia, juego y reporte con fotos. Experiencia con gatos tímidos y medicación.',
    photoUrl: 'https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?w=1200&q=80',
    services: ['Visitas a gatos'], prices: {'Visitas a gatos':18000}, qrNequi:'QR Nequi', qrNu:'Llave Nu', qrBancolombia:'QR Bancolombia', barrio: 'Laureles', lat: 6.24520, lng: -75.59110, petTypes: ['Gatos'], 
  ),
  Caregiver(
    id: 'demo-4',
    name: 'Julián Paredes',
    category: 'Adiestramiento y paseos',
    zone: 'Sabaneta',
    priceCop: 25000,
    rating: 4.88,
    reviews: 52,
    years: 7,
    experience: 'Entrenador canino certificado. Obediencia básica, socialización y paseos estructurados para perros con mucha energía.',
    photoUrl: 'https://images.unsplash.com/photo-1548199973-03cce0bbc87b?w=1200&q=80',
    services: ['Adiestramiento', 'Paseos'], prices: {'Adiestramiento':45000,'Paseos':16000}, qrNequi:'QR Nequi', qrNu:'Llave Nu', qrBancolombia:'QR Bancolombia', barrio: 'Sabaneta centro', lat: 6.15130, lng: -75.61650, petTypes: ['Perros'], 
  ),
];

const demoReviews = <Review>[
  Review(author: 'María G.', stars: 5, text: 'Me mandó fotos todo el día. Mi perra volvió feliz y cansada de jugar.'),
  Review(author: 'Carlos M.', stars: 5, text: 'Puntual, cariñosa y la casa impecable. Ya reservé otra vez.'),
  Review(author: 'Daniela P.', stars: 5, text: 'Mi gato es tímido y con ella comió desde el primer día.'),
];

const demoPosts=<CommunityPost>[];

/// Zonas para enfocar el mapa de Explorar (Medellín y Valle de Aburrá).
const mapZones = <({String name, double lat, double lng, double zoom})>[
  (name: 'Todo el Valle de Aburrá', lat: 6.2080, lng: -75.5950, zoom: 11),
  (name: 'Itagüí', lat: 6.18012, lng: -75.61420, zoom: 14),
  (name: 'Envigado', lat: 6.17490, lng: -75.58274, zoom: 14),
  (name: 'Sabaneta', lat: 6.15130, lng: -75.61650, zoom: 14),
  (name: 'Laureles', lat: 6.24520, lng: -75.59110, zoom: 14),
  (name: 'El Poblado', lat: 6.21020, lng: -75.56730, zoom: 14),
  (name: 'Belén', lat: 6.23140, lng: -75.60420, zoom: 14),
];
