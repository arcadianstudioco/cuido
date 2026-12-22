import 'chat_screen.dart';
import 'package:flutter/material.dart';

import '../data.dart';
import '../models.dart';
import '../theme.dart';

class ProfileScreen extends StatefulWidget {
  const ProfileScreen(
      {super.key, required this.caregiver, required this.onRequest});
  final Caregiver caregiver;
  final void Function(ServiceRequest) onRequest;

  @override
  State<ProfileScreen> createState() => _ProfileScreenState();
}

class _ProfileScreenState extends State<ProfileScreen> {
  final _pet = TextEditingController();
  final _reviews = [...demoReviews];
  String? _service;
  DateTime? _date;
  int _stars = 5;
  final _comment = TextEditingController();

  @override
  void dispose() {
    _pet.dispose();
    _comment.dispose();
    super.dispose();
  }

  void _sendRequest() {
    final c = widget.caregiver;
    if (_service == null || _date == null || _pet.text.trim().isEmpty) {
      ScaffoldMessenger.of(context).showSnackBar(const SnackBar(
          content: Text('Elige servicio, fecha y nombre de tu mascota')));
      return;
    }
    widget.onRequest(ServiceRequest(
      caregiverName: c.name,
      service: _service!,
      date: '${_date!.day}/${_date!.month}/${_date!.year}',
      petName: _pet.text.trim(),
    ));
    ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Solicitud enviada al cuidador')));
    Navigator.of(context).pop();
  }

  @override
  Widget build(BuildContext context) {
    final c = widget.caregiver;
    return Scaffold(
      body: CustomScrollView(
        slivers: [
          SliverAppBar(
            expandedHeight: 320,
            pinned: true,
            flexibleSpace: FlexibleSpaceBar(
              background: Image.network(c.photoUrl,
                  fit: BoxFit.cover,
                  errorBuilder: (_, __, ___) =>
                      Container(color: AppColors.green)),
            ),
          ),
          SliverToBoxAdapter(
            child: Padding(
              padding: const EdgeInsets.all(20),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Row(children: [
                    Expanded(
                        child: Text(c.name,
                            style: Theme.of(context)
                                .textTheme
                                .headlineMedium
                                ?.copyWith(fontWeight: FontWeight.w900))),
                    const Icon(Icons.star),
                    Text(' ${c.rating} · ${c.reviews} reseñas'),
                  ]),
                  const SizedBox(height: 6),
                  Text('${c.category} · ${c.zone}',
                      style: const TextStyle(
                          color: AppColors.green, fontWeight: FontWeight.w700)),
                  Text('${c.years} años cuidando mascotas',
                      style: const TextStyle(color: AppColors.muted)),
                  const SizedBox(height: 16),
                  Text(c.experience, style: const TextStyle(height: 1.5)),
                  const SizedBox(height: 16),
                  Wrap(
                    spacing: 8,
                    children: c.services
                        .map((s) => Chip(
                            label: Text(s),
                            backgroundColor: const Color(0xFFFFE9E2),
                            side: BorderSide.none))
                        .toList(),
                  ),
                  const Divider(height: 40),
                  Text('Solicitar servicio',
                      style: Theme.of(context)
                          .textTheme
                          .titleLarge
                          ?.copyWith(fontWeight: FontWeight.w800)),
                  const SizedBox(height: 14),
                  DropdownButtonFormField<String>(
                    decoration: const InputDecoration(labelText: 'Servicio'),
                    items: c.services
                        .map((s) => DropdownMenuItem(value: s, child: Text(s)))
                        .toList(),
                    onChanged: (v) => setState(() => _service = v),
                  ),
                  const SizedBox(height: 14),
                  TextField(
                      controller: _pet,
                      decoration: const InputDecoration(
                          labelText: 'Nombre de tu mascota')),
                  const SizedBox(height: 14),
                  OutlinedButton.icon(
                    onPressed: () async {
                      final picked = await showDatePicker(
                        context: context,
                        firstDate: DateTime.now(),
                        lastDate: DateTime.now().add(const Duration(days: 365)),
                        initialDate: DateTime.now(),
                      );
                      if (picked != null) setState(() => _date = picked);
                    },
                    icon: const Icon(Icons.calendar_month_outlined),
                    label: Text(_date == null
                        ? 'Elegir fecha'
                        : '${_date!.day}/${_date!.month}/${_date!.year}'),
                  ),
                  const SizedBox(height: 16),
                  FilledButton(
                      onPressed: _sendRequest,
                      child: Text('Solicitar · ${c.priceLabel}')),
                  const SizedBox(height: 12),
                  OutlinedButton.icon(
                    onPressed: () => Navigator.push(
                        context,
                        MaterialPageRoute(
                            builder: (_) => ChatScreen(caregiver: c))),
                    icon:
                        const Icon(Icons.chat_outlined, color: AppColors.green),
                    label: const Text('Chat Cuido'),
                    style: OutlinedButton.styleFrom(
                        minimumSize: const Size.fromHeight(54)),
                  ),
                  const Divider(height: 44),
                  Text('Reseñas',
                      style: Theme.of(context)
                          .textTheme
                          .titleLarge
                          ?.copyWith(fontWeight: FontWeight.w800)),
                  const SizedBox(height: 10),
                  ..._reviews.map((r) => ListTile(
                        contentPadding: EdgeInsets.zero,
                        leading: CircleAvatar(
                            backgroundColor: const Color(0xFFFFE9E2),
                            child: Text(r.author[0])),
                        title: Row(children: [
                          Text(r.author,
                              style:
                                  const TextStyle(fontWeight: FontWeight.w700)),
                          const SizedBox(width: 8),
                          ...List.generate(
                              r.stars,
                              (_) => const Icon(Icons.star,
                                  size: 15, color: AppColors.coral)),
                        ]),
                        subtitle: Text(r.text),
                      )),
                  const SizedBox(height: 12),
                  Row(
                    children: List.generate(
                      5,
                      (i) => IconButton(
                        onPressed: () => setState(() => _stars = i + 1),
                        icon: Icon(i < _stars ? Icons.star : Icons.star_border,
                            color: AppColors.coral),
                      ),
                    ),
                  ),
                  TextField(
                    controller: _comment,
                    maxLines: 3,
                    decoration:
                        const InputDecoration(labelText: 'Escribe tu reseña'),
                  ),
                  const SizedBox(height: 12),
                  FilledButton(
                    onPressed: () {
                      if (_comment.text.trim().isEmpty) return;
                      setState(() {
                        _reviews.insert(
                            0,
                            Review(
                                author: 'Tú',
                                stars: _stars,
                                text: _comment.text.trim()));
                        _comment.clear();
                      });
                    },
                    child: const Text('Publicar reseña'),
                  ),
                  const SizedBox(height: 32),
                ],
              ),
            ),
          ),
        ],
      ),
    );
  }
}
