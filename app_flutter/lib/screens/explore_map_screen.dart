import 'package:flutter/material.dart';
import 'package:flutter_map/flutter_map.dart';
import 'package:latlong2/latlong.dart';

import '../data.dart';
import '../models.dart';
import '../theme.dart';

/// Filtro avanzado de Explorar, sincronizado entre Lista y Mapa.
class ExploreFilters {
  const ExploreFilters({
    this.minPrice = 10000,
    this.maxPrice = 60000,
    this.minRating = 0,
    this.minYears = 0,
    this.petType = '',
    this.onlyFavs = false,
    this.sort = 'recomendados',
  });
  final int minPrice;
  final int maxPrice;
  final double minRating;
  final int minYears;
  final String petType; // '' | Perros | Gatos
  final bool onlyFavs;
  final String sort;

  int get activeCount => [
        minPrice > 10000,
        maxPrice < 60000,
        minRating > 0,
        minYears > 0,
        petType.isNotEmpty,
        onlyFavs,
        sort != 'recomendados',
      ].where((e) => e).length;

  List<Caregiver> apply(
      List<Caregiver> list, String category, Set<String> favorites) {
    final out = list.where((c) {
      final p = c.priceFor(category);
      return p >= minPrice &&
          p <= maxPrice &&
          c.rating >= minRating &&
          c.years >= minYears &&
          (petType.isEmpty || c.petTypes.contains(petType)) &&
          (!onlyFavs || favorites.contains(c.id));
    }).toList();
    switch (sort) {
      case 'precio_menor':
        out.sort(
            (a, b) => a.priceFor(category).compareTo(b.priceFor(category)));
      case 'precio_mayor':
        out.sort(
            (a, b) => b.priceFor(category).compareTo(a.priceFor(category)));
      case 'calificacion':
        out.sort((a, b) => b.rating.compareTo(a.rating));
      case 'experiencia':
        out.sort((a, b) => b.years.compareTo(a.years));
      default:
        out.sort(
            (a, b) => (b.rating * b.reviews).compareTo(a.rating * a.reviews));
    }
    return out;
  }
}

/// Hoja inferior con el filtro avanzado completo. Devuelve null si se cancela.
Future<ExploreFilters?> showExploreFilterSheet(
    BuildContext context, ExploreFilters current) {
  var range =
      RangeValues(current.minPrice.toDouble(), current.maxPrice.toDouble());
  var rating = current.minRating;
  var years = current.minYears;
  var pet = current.petType;
  var favs = current.onlyFavs;
  var sort = current.sort;
  return showModalBottomSheet<ExploreFilters>(
    context: context,
    isScrollControlled: true,
    builder: (ctx) => StatefulBuilder(
      builder: (ctx, setSheet) => Padding(
        padding: EdgeInsets.fromLTRB(
            20, 20, 20, 20 + MediaQuery.of(ctx).viewInsets.bottom),
        child: SingleChildScrollView(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            mainAxisSize: MainAxisSize.min,
            children: [
              Row(children: [
                const Expanded(
                    child: Text('Filtro avanzado',
                        style: TextStyle(
                            fontSize: 20, fontWeight: FontWeight.w900))),
                TextButton(
                    onPressed: () => Navigator.pop(ctx, const ExploreFilters()),
                    child: const Text('Limpiar')),
              ]),
              Text(
                  'Tarifa en COP: \$${range.start.round()} – \$${range.end.round()}',
                  style: const TextStyle(fontWeight: FontWeight.w700)),
              RangeSlider(
                values: range,
                min: 10000,
                max: 60000,
                divisions: 50,
                labels: RangeLabels(
                    '\$${range.start.round()}', '\$${range.end.round()}'),
                onChanged: (v) => setSheet(() => range = v),
              ),
              const Text('Calificación mínima',
                  style: TextStyle(fontWeight: FontWeight.w700)),
              Wrap(spacing: 8, children: [
                for (final r in [0.0, 4.5, 4.8, 4.9, 5.0])
                  ChoiceChip(
                    label: Text(r == 0 ? 'Cualquiera' : '$r o más'),
                    selected: rating == r,
                    onSelected: (_) => setSheet(() => rating = r),
                  ),
              ]),
              const SizedBox(height: 12),
              const Text('Años de experiencia',
                  style: TextStyle(fontWeight: FontWeight.w700)),
              Wrap(spacing: 8, children: [
                for (final y in [0, 2, 3, 5])
                  ChoiceChip(
                    label: Text(y == 0 ? 'Cualquiera' : '$y años o más'),
                    selected: years == y,
                    onSelected: (_) => setSheet(() => years = y),
                  ),
              ]),
              const SizedBox(height: 12),
              const Text('Tipo de mascota',
                  style: TextStyle(fontWeight: FontWeight.w700)),
              Wrap(spacing: 8, children: [
                for (final t in ['', 'Perros', 'Gatos'])
                  ChoiceChip(
                    label: Text(t.isEmpty ? 'Perros y gatos' : t),
                    selected: pet == t,
                    onSelected: (_) => setSheet(() => pet = t),
                  ),
              ]),
              SwitchListTile(
                contentPadding: EdgeInsets.zero,
                title: const Text('Solo favoritos'),
                value: favs,
                onChanged: (v) => setSheet(() => favs = v),
              ),
              DropdownButtonFormField<String>(
                initialValue: sort,
                decoration: const InputDecoration(labelText: 'Ordenar por'),
                items: const [
                  DropdownMenuItem(
                      value: 'recomendados', child: Text('Recomendados')),
                  DropdownMenuItem(
                      value: 'precio_menor',
                      child: Text('Precio: menor a mayor')),
                  DropdownMenuItem(
                      value: 'precio_mayor',
                      child: Text('Precio: mayor a menor')),
                  DropdownMenuItem(
                      value: 'calificacion', child: Text('Calificación')),
                  DropdownMenuItem(
                      value: 'experiencia', child: Text('Experiencia')),
                ],
                onChanged: (v) => setSheet(() => sort = v ?? sort),
              ),
              const SizedBox(height: 16),
              FilledButton(
                onPressed: () => Navigator.pop(
                    ctx,
                    ExploreFilters(
                      minPrice: range.start.round(),
                      maxPrice: range.end.round(),
                      minRating: rating,
                      minYears: years,
                      petType: pet,
                      onlyFavs: favs,
                      sort: sort,
                    )),
                child: const Text('Aplicar filtros'),
              ),
            ],
          ),
        ),
      ),
    ),
  );
}

/// Mapa interactivo de Medellín y el Valle de Aburrá: arrastrar, zoom,
/// enfocar zonas y marcadores de precio con tarjeta al perfil.
class ExploreMap extends StatefulWidget {
  const ExploreMap({
    super.key,
    required this.caregivers,
    required this.category,
    required this.favorites,
    required this.onFavorite,
    required this.onOpenProfile,
  });
  final List<Caregiver> caregivers;
  final String category;
  final Set<String> favorites;
  final void Function(Caregiver) onFavorite;
  final void Function(Caregiver) onOpenProfile;

  @override
  State<ExploreMap> createState() => _ExploreMapState();
}

class _ExploreMapState extends State<ExploreMap> {
  final _controller = MapController();
  String _zoneFocus = mapZones.first.name;
  String? _selectedId;

  String _cop(int n) =>
      '\$${n.toString().replaceAllMapped(RegExp(r'(\d)(?=(\d{3})+$)'), (m) => '${m[1]}.')}';

  @override
  Widget build(BuildContext context) {
    final list = widget.caregivers;
    Caregiver? selected;
    for (final c in list) {
      if (c.id == _selectedId) selected = c;
    }
    selected ??= list.isEmpty ? null : list.first;
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        SizedBox(
          height: 44,
          child: ListView.separated(
            scrollDirection: Axis.horizontal,
            padding: const EdgeInsets.symmetric(horizontal: 20),
            itemCount: mapZones.length,
            separatorBuilder: (_, __) => const SizedBox(width: 8),
            itemBuilder: (_, i) {
              final z = mapZones[i];
              return ChoiceChip(
                label: Text(z.name),
                selected: _zoneFocus == z.name,
                onSelected: (_) {
                  setState(() => _zoneFocus = z.name);
                  _controller.move(LatLng(z.lat, z.lng), z.zoom);
                },
              );
            },
          ),
        ),
        Padding(
          padding: const EdgeInsets.fromLTRB(20, 8, 20, 0),
          child: ClipRRect(
            borderRadius: BorderRadius.circular(24),
            child: SizedBox(
              height: 460,
              child: Stack(
                children: [
                  FlutterMap(
                    mapController: _controller,
                    options: MapOptions(
                      initialCenter:
                          LatLng(mapZones.first.lat, mapZones.first.lng),
                      initialZoom: mapZones.first.zoom,
                    ),
                    children: [
                      TileLayer(
                        urlTemplate:
                            'https://tile.openstreetmap.org/{z}/{x}/{y}.png',
                        userAgentPackageName: 'co.arcadian.cuido',
                      ),
                      MarkerLayer(
                        markers: [
                          for (final c in list)
                            Marker(
                              point: LatLng(c.lat, c.lng),
                              width: 92,
                              height: 40,
                              child: GestureDetector(
                                onTap: () => setState(() => _selectedId = c.id),
                                child: Container(
                                  alignment: Alignment.center,
                                  decoration: BoxDecoration(
                                    color: selected?.id == c.id
                                        ? AppColors.coral
                                        : Colors.white,
                                    borderRadius: BorderRadius.circular(99),
                                    boxShadow: const [
                                      BoxShadow(
                                          color: Colors.black26, blurRadius: 8)
                                    ],
                                  ),
                                  child: Text(_cop(c.priceFor(widget.category)),
                                      style: TextStyle(
                                          fontWeight: FontWeight.w900,
                                          color: selected?.id == c.id
                                              ? Colors.white
                                              : AppColors.ink)),
                                ),
                              ),
                            ),
                        ],
                      ),
                      const RichAttributionWidget(
                        attributions: [
                          TextSourceAttribution('OpenStreetMap contributors')
                        ],
                      ),
                    ],
                  ),
                  if (selected != null)
                    Positioned(
                      left: 12,
                      right: 12,
                      bottom: 12,
                      child: Card(
                        child: Padding(
                          padding: const EdgeInsets.all(12),
                          child: Row(
                            children: [
                              ClipRRect(
                                borderRadius: BorderRadius.circular(14),
                                child: Image.network(selected.photoUrl,
                                    width: 76,
                                    height: 76,
                                    fit: BoxFit.cover,
                                    errorBuilder: (_, __, ___) => Container(
                                        width: 76,
                                        height: 76,
                                        color: AppColors.green)),
                              ),
                              const SizedBox(width: 12),
                              Expanded(
                                child: Column(
                                  crossAxisAlignment: CrossAxisAlignment.start,
                                  children: [
                                    Text(selected.name,
                                        style: const TextStyle(
                                            fontWeight: FontWeight.w900,
                                            fontSize: 16)),
                                    Text(
                                        '${selected.barrio} · ${selected.zone}'),
                                    Text(
                                        'Coordenadas: ${selected.lat.toStringAsFixed(5)}, ${selected.lng.toStringAsFixed(5)}',
                                        style: const TextStyle(
                                            color: AppColors.muted)),
                                    Text(
                                        '★ ${selected.rating} (${selected.reviews}) · ${selected.years} años · ${_cop(selected.priceFor(widget.category))} COP'),
                                    const SizedBox(height: 6),
                                    FilledButton(
                                      onPressed: () =>
                                          widget.onOpenProfile(selected!),
                                      child: const Text('Ver perfil'),
                                    ),
                                  ],
                                ),
                              ),
                              IconButton(
                                onPressed: () => widget.onFavorite(selected!),
                                icon: Icon(
                                  widget.favorites.contains(selected.id)
                                      ? Icons.favorite
                                      : Icons.favorite_border,
                                  color: AppColors.coral,
                                ),
                              ),
                            ],
                          ),
                        ),
                      ),
                    ),
                ],
              ),
            ),
          ),
        ),
        Padding(
          padding: const EdgeInsets.fromLTRB(20, 14, 20, 4),
          child: Text('${list.length} cuidadores en el mapa',
              style:
                  const TextStyle(fontSize: 18, fontWeight: FontWeight.w800)),
        ),
      ],
    );
  }
}
