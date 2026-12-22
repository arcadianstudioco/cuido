import 'dart:async';

import 'package:flutter/material.dart';

import '../data.dart';
import '../models.dart';
import '../theme.dart';
import 'explore_map_screen.dart';
import 'profile_screen.dart';

class HomeScreen extends StatefulWidget {
  const HomeScreen({super.key, required this.onRequest});
  final void Function(ServiceRequest) onRequest;

  @override
  State<HomeScreen> createState() => _HomeScreenState();
}

class _HomeScreenState extends State<HomeScreen> {
  final _page = PageController();
  Timer? _timer;
  int _slide = 0;
  String _category = 'Todos';
  String _zone = 'Itagüí';
  final _favorites = <String>{};
  bool _mapView = false;
  ExploreFilters _filters = const ExploreFilters();

  @override
  void initState() {
    super.initState();
    _timer = Timer.periodic(const Duration(seconds: 4), (_) {
      if (!_page.hasClients) return;
      final next = (_slide + 1) % heroImages.length;
      _page.animateToPage(next,
          duration: const Duration(milliseconds: 650), curve: Curves.easeInOut);
    });
  }

  @override
  void dispose() {
    _timer?.cancel();
    _page.dispose();
    super.dispose();
  }

  List<Caregiver> get _filtered => _filters.apply(
      demoCaregivers
          .where((c) => _category == 'Todos' || c.services.contains(_category))
          .toList(),
      _category,
      _favorites);

  void _toggleFavorite(Caregiver c) => setState(() => _favorites.contains(c.id)
      ? _favorites.remove(c.id)
      : _favorites.add(c.id));

  void _openProfile(Caregiver c) =>
      Navigator.of(context).push(MaterialPageRoute(
        builder: (_) =>
            ProfileScreen(caregiver: c, onRequest: widget.onRequest),
      ));

  @override
  Widget build(BuildContext context) {
    return ListView(
      padding: EdgeInsets.zero,
      children: [
        _hero(),
        const SizedBox(height: 20),
        _searchPill(),
        const SizedBox(height: 18),
        _categoryRow(),
        const SizedBox(height: 8),
        _exploreBar(),
        if (_mapView)
          ExploreMap(
            caregivers: _filtered,
            category: _category,
            favorites: _favorites,
            onFavorite: _toggleFavorite,
            onOpenProfile: _openProfile,
          ),
        Padding(
          padding: const EdgeInsets.fromLTRB(20, 12, 20, 4),
          child: Text('Cuidadores cerca de ti',
              style: Theme.of(context)
                  .textTheme
                  .headlineSmall
                  ?.copyWith(fontWeight: FontWeight.w800)),
        ),
        if (_filtered.isEmpty)
          const Padding(
            padding: EdgeInsets.all(32),
            child: Text(
                'Sin resultados con esos filtros. Ajusta el filtro avanzado.'),
          ),
        ..._filtered.map((c) => _CaregiverCard(
              caregiver: c,
              favorite: _favorites.contains(c.id),
              onFavorite: () => _toggleFavorite(c),
              onTap: () => _openProfile(c),
            )),
        const SizedBox(height: 32),
      ],
    );
  }

  Widget _exploreBar() {
    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: 20),
      child: Row(
        children: [
          SegmentedButton<bool>(
            segments: const [
              ButtonSegment(
                  value: false,
                  label: Text('Lista'),
                  icon: Icon(Icons.view_list)),
              ButtonSegment(
                  value: true,
                  label: Text('Mapa'),
                  icon: Icon(Icons.map_outlined)),
            ],
            selected: {_mapView},
            onSelectionChanged: (v) => setState(() => _mapView = v.first),
          ),
          const Spacer(),
          OutlinedButton.icon(
            icon: const Icon(Icons.tune),
            label: Text(_filters.activeCount == 0
                ? 'Filtro avanzado'
                : 'Filtro avanzado (${_filters.activeCount})'),
            onPressed: () async {
              final f = await showExploreFilterSheet(context, _filters);
              if (f != null && mounted) setState(() => _filters = f);
            },
          ),
        ],
      ),
    );
  }

  Widget _hero() {
    return SizedBox(
      height: 340,
      child: Stack(
        fit: StackFit.expand,
        children: [
          PageView.builder(
            controller: _page,
            itemCount: heroImages.length,
            onPageChanged: (i) => setState(() => _slide = i),
            itemBuilder: (_, i) => Image.network(heroImages[i],
                fit: BoxFit.cover,
                errorBuilder: (_, __, ___) =>
                    Container(color: AppColors.green)),
          ),
          const DecoratedBox(
            decoration: BoxDecoration(
              gradient: LinearGradient(
                begin: Alignment.topCenter,
                end: Alignment.bottomCenter,
                colors: [Colors.transparent, Color(0xB3000000)],
              ),
            ),
          ),
          const Positioned(
            left: 20,
            right: 20,
            bottom: 44,
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text('Cuido',
                    style: TextStyle(
                        color: Colors.white,
                        fontSize: 40,
                        fontWeight: FontWeight.w900)),
                Text('Cuidado de mascotas en Medellín e Itagüí',
                    style: TextStyle(color: Colors.white, fontSize: 17)),
              ],
            ),
          ),
          Positioned(
            left: 0,
            right: 0,
            bottom: 16,
            child: Row(
              mainAxisAlignment: MainAxisAlignment.center,
              children: List.generate(
                heroImages.length,
                (i) => AnimatedContainer(
                  duration: const Duration(milliseconds: 300),
                  margin: const EdgeInsets.symmetric(horizontal: 3),
                  width: i == _slide ? 22 : 8,
                  height: 8,
                  decoration: BoxDecoration(
                    color: i == _slide ? AppColors.coral : Colors.white70,
                    borderRadius: BorderRadius.circular(99),
                  ),
                ),
              ),
            ),
          ),
        ],
      ),
    );
  }

  Widget _searchPill() {
    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: 20),
      child: Material(
        color: Colors.white,
        elevation: 3,
        shadowColor: Colors.black26,
        borderRadius: BorderRadius.circular(99),
        child: Padding(
          padding: const EdgeInsets.fromLTRB(20, 8, 8, 8),
          child: Row(
            children: [
              const Icon(Icons.search, color: AppColors.coral),
              const SizedBox(width: 10),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    const Text('¿Dónde?',
                        style: TextStyle(fontWeight: FontWeight.w800)),
                    DropdownButton<String>(
                      value: _zone,
                      isDense: true,
                      underline: const SizedBox.shrink(),
                      items: zones
                          .map(
                              (z) => DropdownMenuItem(value: z, child: Text(z)))
                          .toList(),
                      onChanged: (v) => setState(() => _zone = v ?? _zone),
                    ),
                  ],
                ),
              ),
              FilledButton(
                onPressed: () => ScaffoldMessenger.of(context).showSnackBar(
                  SnackBar(content: Text('Buscando cuidadores en $_zone')),
                ),
                style: FilledButton.styleFrom(
                  minimumSize: const Size(52, 52),
                  shape: const CircleBorder(),
                  padding: EdgeInsets.zero,
                ),
                child: const Icon(Icons.arrow_forward),
              ),
            ],
          ),
        ),
      ),
    );
  }

  Widget _categoryRow() {
    const icons = <String, IconData>{
      'Todos': Icons.pets,
      'Paseos': Icons.directions_walk,
      'Guardería': Icons.wb_sunny_outlined,
      'Alojamiento': Icons.nightlight_outlined,
      'Visitas a gatos': Icons.home_outlined,
      'Baño': Icons.shower_outlined,
      'Adiestramiento': Icons.school_outlined,
    };
    return SizedBox(
      height: 76,
      child: ListView.separated(
        scrollDirection: Axis.horizontal,
        padding: const EdgeInsets.symmetric(horizontal: 20),
        itemCount: categories.length,
        separatorBuilder: (_, __) => const SizedBox(width: 18),
        itemBuilder: (_, i) {
          final c = categories[i];
          final selected = c == _category;
          return InkWell(
            onTap: () => setState(() => _category = c),
            child: Column(
              children: [
                Icon(icons[c],
                    size: 28,
                    color: selected ? AppColors.coral : AppColors.muted),
                const SizedBox(height: 6),
                Text(c,
                    style: TextStyle(
                        fontWeight:
                            selected ? FontWeight.w800 : FontWeight.w500,
                        color: selected ? AppColors.ink : AppColors.muted)),
                const SizedBox(height: 4),
                Container(
                    height: 2.5,
                    width: 36,
                    color: selected ? AppColors.coral : Colors.transparent),
              ],
            ),
          );
        },
      ),
    );
  }
}

class _CaregiverCard extends StatelessWidget {
  const _CaregiverCard({
    required this.caregiver,
    required this.favorite,
    required this.onFavorite,
    required this.onTap,
  });

  final Caregiver caregiver;
  final bool favorite;
  final VoidCallback onFavorite;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final c = caregiver;
    return Padding(
      padding: const EdgeInsets.fromLTRB(20, 12, 20, 8),
      child: InkWell(
        onTap: onTap,
        borderRadius: BorderRadius.circular(24),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Stack(
              children: [
                ClipRRect(
                  borderRadius: BorderRadius.circular(24),
                  child: AspectRatio(
                    aspectRatio: 4 / 3,
                    child: Image.network(c.photoUrl,
                        fit: BoxFit.cover,
                        errorBuilder: (_, __, ___) =>
                            Container(color: AppColors.green)),
                  ),
                ),
                Positioned(
                  top: 14,
                  right: 14,
                  child: IconButton.filled(
                    onPressed: onFavorite,
                    style: IconButton.styleFrom(
                        backgroundColor: Colors.white.withValues(alpha: .92)),
                    icon: Icon(
                        favorite ? Icons.favorite : Icons.favorite_border,
                        color: AppColors.coral),
                  ),
                ),
                if (c.verified)
                  Positioned(
                    top: 16,
                    left: 16,
                    child: Chip(
                      avatar: const Icon(Icons.verified,
                          size: 16, color: AppColors.green),
                      label: const Text('Verificado'),
                      backgroundColor: Colors.white.withValues(alpha: .94),
                      side: BorderSide.none,
                    ),
                  ),
              ],
            ),
            const SizedBox(height: 12),
            Row(
              children: [
                Expanded(
                  child: Text('${c.name} · ${c.zone}',
                      style: const TextStyle(
                          fontSize: 17, fontWeight: FontWeight.w800)),
                ),
                const Icon(Icons.star, size: 18, color: AppColors.ink),
                Text(' ${c.rating} (${c.reviews})'),
              ],
            ),
            Text('${c.category} · ${c.years} años de experiencia',
                style: const TextStyle(color: AppColors.muted)),
            const SizedBox(height: 4),
            Text.rich(TextSpan(children: [
              TextSpan(
                  text: c.priceLabel,
                  style: const TextStyle(fontWeight: FontWeight.w800)),
              const TextSpan(text: ' / servicio'),
            ])),
          ],
        ),
      ),
    );
  }
}
