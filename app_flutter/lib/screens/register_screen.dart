import 'dart:typed_data';

import 'package:flutter/material.dart';
import 'package:image_picker/image_picker.dart';

import '../data.dart';
import '../theme.dart';
import 'crop_screen.dart';

enum Role { caregiver, client }

class RegisterScreen extends StatefulWidget {
  const RegisterScreen({super.key, required this.onDone});
  final void Function(Role role, String name) onDone;

  @override
  State<RegisterScreen> createState() => _RegisterScreenState();
}

class _RegisterScreenState extends State<RegisterScreen> {
  Role _role = Role.caregiver;
  final _form = GlobalKey<FormState>();
  final _name = TextEditingController();
  final _email = TextEditingController();
  final _password = TextEditingController();
  final _phone = TextEditingController();
  final _years = TextEditingController();
  final _experience = TextEditingController();
  final _priceGuarderia = TextEditingController();
  final _pricePaseos = TextEditingController();
  final _priceAlojamiento = TextEditingController();
  final _petName = TextEditingController();
  final _petBreed = TextEditingController();
  final _petAge = TextEditingController();
  String _category = 'Paseos y guardería';
  String _zone = 'Itagüí';
  String _petType = 'Perro';
  Uint8List? _photo;

  @override
  void dispose() {
    for (final c in [
      _name, _email, _password, _phone, _years, _experience, _priceGuarderia, _pricePaseos, _priceAlojamiento,
      _petName, _petBreed, _petAge
    ]) {
      c.dispose();
    }
    super.dispose();
  }

  Future<void> _pickPhoto() async {
    final picked =
        await ImagePicker().pickImage(source: ImageSource.gallery);
    if (picked == null || !mounted) return;
    final bytes = await picked.readAsBytes();
    if (!mounted) return;
    final cropped = await Navigator.of(context).push<Uint8List>(
      MaterialPageRoute(builder: (_) => CropScreen(imageBytes: bytes)),
    );
    if (cropped != null) setState(() => _photo = cropped);
  }

  String? _required(String? v) =>
      (v == null || v.trim().isEmpty) ? 'Este campo es obligatorio' : null;

  void _submit() {
    if (!_form.currentState!.validate()) return;
    widget.onDone(_role, _name.text.trim());
    ScaffoldMessenger.of(context).showSnackBar(SnackBar(
        content: Text(_role == Role.caregiver
            ? 'Cuenta de cuidador creada. Completa tu perfil y precios.'
            : 'Cuenta de cliente creada. Ya puedes solicitar servicios.')));
  }

  @override
  Widget build(BuildContext context) {
    final caregiver = _role == Role.caregiver;
    return ListView(
      padding: const EdgeInsets.fromLTRB(20, 16, 20, 40),
      children: [
        Text('Crear cuenta',
            style: Theme.of(context)
                .textTheme
                .headlineMedium
                ?.copyWith(fontWeight: FontWeight.w900)),
        const SizedBox(height: 6),
        const Text('Elige cómo quieres entrar a Cuido.',
            style: TextStyle(color: AppColors.muted)),
        const SizedBox(height: 20),
        Row(
          children: [
            Expanded(child: _roleCard(Role.caregiver, Icons.pets,
                'Soy cuidador', 'Ofrezco mis servicios')),
            const SizedBox(width: 14),
            Expanded(child: _roleCard(Role.client, Icons.favorite_outline,
                'Soy cliente', 'Busco cuidado para mi mascota')),
          ],
        ),
        const SizedBox(height: 28),
        Form(
          key: _form,
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              _section('Tus datos'),
              Center(
                child: Column(
                  children: [
                    CircleAvatar(
                      radius: 52,
                      backgroundColor: const Color(0xFFFFE9E2),
                      backgroundImage:
                          _photo == null ? null : MemoryImage(_photo!),
                      child: _photo == null
                          ? const Icon(Icons.person_outline,
                              size: 48, color: AppColors.coral)
                          : null,
                    ),
                    TextButton.icon(
                      onPressed: _pickPhoto,
                      icon: const Icon(Icons.crop),
                      label: const Text('Subir foto y recortarla'),
                    ),
                  ],
                ),
              ),
              const SizedBox(height: 10),
              _field(_name, 'Nombre completo'),
              _field(_email, 'Correo electrónico',
                  keyboard: TextInputType.emailAddress),
              _field(_password, 'Contraseña', obscure: true),
              _field(_phone, 'Celular (+57...)',
                  keyboard: TextInputType.phone),
              const SizedBox(height: 12),
              if (caregiver) ...[
                _section('Tu experiencia como cuidador'),
                DropdownButtonFormField<String>(
                  initialValue: _category,
                  decoration: const InputDecoration(labelText: 'Categoría'),
                  items: const [
                    'Paseos y guardería',
                    'Alojamiento en casa',
                    'Especialista en gatos',
                    'Adiestramiento y paseos',
                    'Baño y peluquería',
                    'Veterinario a domicilio',
                  ]
                      .map((c) => DropdownMenuItem(value: c, child: Text(c)))
                      .toList(),
                  onChanged: (v) => setState(() => _category = v!),
                ),
                const SizedBox(height: 16),
                _field(_years, 'Años cuidando mascotas',
                    keyboard: TextInputType.number),
                DropdownButtonFormField<String>(
                  initialValue: _zone,
                  decoration: const InputDecoration(labelText: 'Tu zona'),
                  items: zones
                      .map((z) => DropdownMenuItem(value: z, child: Text(z)))
                      .toList(),
                  onChanged: (v) => setState(() => _zone = v!),
                ),
                const SizedBox(height: 16),
                TextFormField(
                  controller: _experience,
                  validator: _required,
                  maxLines: 4,
                  decoration: const InputDecoration(
                      labelText: 'Tu experiencia',
                      hintText:
                          'Cuéntale a los clientes cómo cuidas a las mascotas...'),
                ),
                const SizedBox(height: 16),
                _section('Precios por servicio (COP)'),
                _field(_priceGuarderia, 'Guardería (tanto por día)', keyboard: TextInputType.number),
                _field(_pricePaseos, 'Paseos (tanto por paseo)', keyboard: TextInputType.number),
                _field(_priceAlojamiento, 'Alojamiento (tanto por noche)', keyboard: TextInputType.number),
                _section('Tu QR para recibir pagos en Cuido'),
                const ListTile(leading: Icon(Icons.qr_code_2), title: Text('Subir QR de Nequi')),
                const ListTile(leading: Icon(Icons.qr_code_2), title: Text('Subir QR de Nu')),
                const ListTile(leading: Icon(Icons.qr_code_2), title: Text('Subir QR de Bancolombia')),
              ] else ...[
                _section('Tu mascota'),
                _field(_petName, 'Nombre de tu mascota'),
                DropdownButtonFormField<String>(
                  initialValue: _petType,
                  decoration: const InputDecoration(labelText: 'Tipo'),
                  items: const ['Perro', 'Gato', 'Otro']
                      .map((t) => DropdownMenuItem(value: t, child: Text(t)))
                      .toList(),
                  onChanged: (v) => setState(() => _petType = v!),
                ),
                const SizedBox(height: 16),
                _field(_petBreed, 'Raza'),
                _field(_petAge, 'Edad (años)',
                    keyboard: TextInputType.number),
              ],
              const SizedBox(height: 24),
              FilledButton(
                onPressed: _submit,
                child: Text(caregiver
                    ? 'Crear cuenta de cuidador'
                    : 'Crear cuenta de cliente'),
              ),
            ],
          ),
        ),
      ],
    );
  }

  Widget _section(String title) => Padding(
        padding: const EdgeInsets.only(bottom: 16),
        child: Text(title,
            style: const TextStyle(fontSize: 19, fontWeight: FontWeight.w800)),
      );

  Widget _field(TextEditingController c, String label,
          {bool obscure = false, TextInputType? keyboard}) =>
      Padding(
        padding: const EdgeInsets.only(bottom: 16),
        child: TextFormField(
          controller: c,
          validator: _required,
          obscureText: obscure,
          keyboardType: keyboard,
          decoration: InputDecoration(labelText: label),
        ),
      );

  Widget _roleCard(Role role, IconData icon, String title, String subtitle) {
    final selected = _role == role;
    return InkWell(
      onTap: () => setState(() => _role = role),
      borderRadius: BorderRadius.circular(20),
      child: Container(
        padding: const EdgeInsets.all(18),
        decoration: BoxDecoration(
          color: Colors.white,
          borderRadius: BorderRadius.circular(20),
          border: Border.all(
              color: selected ? AppColors.coral : AppColors.line,
              width: selected ? 2.2 : 1),
        ),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Icon(icon,
                size: 30,
                color: selected ? AppColors.coral : AppColors.muted),
            const SizedBox(height: 12),
            Text(title,
                style:
                    const TextStyle(fontSize: 17, fontWeight: FontWeight.w800)),
            const SizedBox(height: 4),
            Text(subtitle, style: const TextStyle(color: AppColors.muted)),
          ],
        ),
      ),
    );
  }
}
