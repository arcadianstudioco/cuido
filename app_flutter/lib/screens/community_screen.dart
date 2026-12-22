import 'package:flutter/material.dart';
import '../data.dart';
import '../models.dart';
import 'profile_screen.dart';

/// Comunidad: muro, filtros, me gusta, comentarios, publicar 1:1, ver perfil, etiquetas.
class CommunityScreen extends StatefulWidget {
  const CommunityScreen({super.key, this.onRequest});
  final void Function(ServiceRequest)? onRequest;
  @override
  State<CommunityScreen> createState() => _CommunityScreenState();
}

class _CommunityScreenState extends State<CommunityScreen> {
  String _topic = 'Todo';
  late final _posts = <CommunityPost>[
    CommunityPost(
        author: 'Mariana Torres',
        role: 'Cuidador',
        zone: 'Itagüí',
        topic: 'Cómo nos va cuidando',
        text: 'Hoy paseamos a Rocky por Ditaires.',
        photoUrl: heroImages[3],
        likes: 24,
        caregiver: demoCaregivers.first),
    CommunityPost(
        author: 'Laura Gómez',
        role: 'Cliente',
        zone: 'Envigado',
        topic: 'Nuestras mascotas',
        text: 'Mi gata Luna ya se acostumbró a su cuidadora.',
        photoUrl: heroImages[1],
        likes: 18),
    CommunityPost(
        author: 'Andrés Patiño',
        role: 'Cuidador',
        zone: 'Envigado',
        topic: 'Recomendaciones',
        text: 'Deja la cobija de tu perro en el alojamiento.',
        photoUrl: heroImages[0],
        likes: 31,
        caregiver: demoCaregivers[1])
  ];
  bool _sensitive(String t) =>
      RegExp(r'3\d{2}[\s-]?\d{3}[\s-]?\d{4}|calle\s+\d|carrera\s+\d',
              caseSensitive: false)
          .hasMatch(t);
  void _publish() {
    final ctrl = TextEditingController();
    String topic = 'Nuestras mascotas';
    showModalBottomSheet(
        context: context,
        isScrollControlled: true,
        builder: (ctx) => Padding(
            padding: const EdgeInsets.all(20),
            child: Column(mainAxisSize: MainAxisSize.min, children: [
              const Text('Publicar en Comunidad',
                  style: TextStyle(fontSize: 20, fontWeight: FontWeight.w800)),
              DropdownButtonFormField<String>(
                  initialValue: topic,
                  items: [
                    'Cómo nos va cuidando',
                    'Nuestras mascotas',
                    'Recomendaciones'
                  ]
                      .map((t) => DropdownMenuItem(value: t, child: Text(t)))
                      .toList(),
                  onChanged: (v) => topic = v!),
              TextField(
                  controller: ctrl,
                  maxLines: 3,
                  decoration: const InputDecoration(
                      labelText:
                          'Texto (sin teléfonos ni direcciones exactas)')),
              const ListTile(
                  leading: Icon(Icons.crop_square),
                  title: Text('Foto con recortador cuadrado 1:1')),
              FilledButton(
                  onPressed: () {
                    if (_sensitive(ctrl.text)) {
                      ScaffoldMessenger.of(context).showSnackBar(const SnackBar(
                          content: Text(
                              'No incluyas teléfonos ni direcciones exactas')));
                      return;
                    }
                    setState(() => _posts.insert(
                        0,
                        CommunityPost(
                            author: 'Cliente Cuido',
                            role: 'Cliente',
                            zone: 'Medellín',
                            topic: topic,
                            text: ctrl.text,
                            photoUrl: heroImages.first)));
                    Navigator.pop(ctx);
                  },
                  child: const Text('Publicar'))
            ])));
  }

  @override
  Widget build(BuildContext context) {
    final topics = [
      'Todo',
      'Cómo nos va cuidando',
      'Nuestras mascotas',
      'Recomendaciones'
    ];
    final list =
        _posts.where((p) => _topic == 'Todo' || p.topic == _topic).toList();
    return Scaffold(
        floatingActionButton: FloatingActionButton.extended(
            onPressed: _publish,
            icon: const Icon(Icons.add),
            label: const Text('Publicar')),
        body: Column(children: [
          SingleChildScrollView(
              scrollDirection: Axis.horizontal,
              padding: const EdgeInsets.all(12),
              child: Row(
                  children: topics
                      .map((t) => Padding(
                          padding: const EdgeInsets.only(right: 8),
                          child: ChoiceChip(
                              label: Text(t),
                              selected: _topic == t,
                              onSelected: (_) => setState(() => _topic = t))))
                      .toList())),
          Expanded(
              child: GridView.builder(
                  padding: const EdgeInsets.symmetric(horizontal: 12),
                  gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
                      crossAxisCount: 2,
                      crossAxisSpacing: 12,
                      mainAxisSpacing: 12,
                      childAspectRatio: .62),
                  itemCount: list.length,
                  itemBuilder: (_, i) {
                    final p = list[i];
                    return Card(
                        clipBehavior: Clip.antiAlias,
                        child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              AspectRatio(
                                  aspectRatio: 1,
                                  child: Image.network(p.photoUrl,
                                      fit: BoxFit.cover)),
                              Padding(
                                  padding: const EdgeInsets.all(10),
                                  child: Column(
                                      crossAxisAlignment:
                                          CrossAxisAlignment.start,
                                      children: [
                                        Wrap(spacing: 6, children: [
                                          Chip(
                                              label: Text(p.role),
                                              visualDensity:
                                                  VisualDensity.compact),
                                          Chip(
                                              label: Text(p.zone),
                                              visualDensity:
                                                  VisualDensity.compact)
                                        ]),
                                        Text(p.author,
                                            style: const TextStyle(
                                                fontWeight: FontWeight.w800)),
                                        Text(p.text,
                                            maxLines: 2,
                                            overflow: TextOverflow.ellipsis),
                                        Row(children: [
                                          IconButton(
                                              icon: const Icon(
                                                  Icons.favorite_border),
                                              onPressed: () =>
                                                  setState(() => p.likes++)),
                                          Text('${p.likes}'),
                                          IconButton(
                                              icon: const Icon(
                                                  Icons.mode_comment_outlined),
                                              onPressed: () {}),
                                          if (p.caregiver != null)
                                            TextButton(
                                                onPressed: () => Navigator.push(
                                                    context,
                                                    MaterialPageRoute(
                                                        builder: (_) =>
                                                            ProfileScreen(
                                                                caregiver: p
                                                                    .caregiver!,
                                                                onRequest: widget
                                                                        .onRequest ??
                                                                    (_) {}))),
                                                child: const Text('Ver perfil'))
                                        ])
                                      ]))
                            ]));
                  }))
        ]));
  }
}
