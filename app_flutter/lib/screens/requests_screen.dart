import 'package:flutter/material.dart';

import '../models.dart';
import '../theme.dart';

class RequestsScreen extends StatefulWidget {
  const RequestsScreen({super.key, required this.requests});
  final List<ServiceRequest> requests;

  @override
  State<RequestsScreen> createState() => _RequestsScreenState();
}

class _RequestsScreenState extends State<RequestsScreen> {
  @override
  Widget build(BuildContext context) {
    if (widget.requests.isEmpty) {
      return const Center(
        child: Padding(
          padding: EdgeInsets.all(32),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              Icon(Icons.inbox_outlined, size: 56, color: AppColors.muted),
              SizedBox(height: 14),
              Text('Todavía no tienes solicitudes',
                  style: TextStyle(fontSize: 18, fontWeight: FontWeight.w800)),
              SizedBox(height: 6),
              Text(
                'Cuando solicites un servicio, o un cliente te solicite a ti, aparecerá aquí para aceptarlo, rechazarlo o completarlo.',
                textAlign: TextAlign.center,
                style: TextStyle(color: AppColors.muted),
              ),
            ],
          ),
        ),
      );
    }
    return ListView.builder(
      padding: const EdgeInsets.all(20),
      itemCount: widget.requests.length,
      itemBuilder: (_, i) {
        final r = widget.requests[i];
        return Card(
          color: Colors.white,
          elevation: 0,
          shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(20),
            side: const BorderSide(color: AppColors.line),
          ),
          margin: const EdgeInsets.only(bottom: 14),
          child: Padding(
            padding: const EdgeInsets.all(18),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Row(children: [
                  Expanded(
                      child: Text('${r.service} para ${r.petName}',
                          style: const TextStyle(
                              fontSize: 17, fontWeight: FontWeight.w800))),
                  Chip(
                      label: Text(r.status),
                      backgroundColor: r.status == 'Aceptada'
                          ? const Color(0xFFDFF3EE)
                          : const Color(0xFFFFE9E2),
                      side: BorderSide.none),
                ]),
                Text('Cuidador: ${r.caregiverName} · Fecha: ${r.date}',
                    style: const TextStyle(color: AppColors.muted)),
                const SizedBox(height: 14),
                Row(children: [
                  Expanded(
                    child: FilledButton(
                      onPressed: r.status == 'Pendiente'
                          ? () => setState(() => r.status = 'Aceptada')
                          : null,
                      child: const Text('Aceptar'),
                    ),
                  ),
                  const SizedBox(width: 10),
                  Expanded(
                    child: OutlinedButton(
                      onPressed: r.status == 'Aceptada'
                          ? () => setState(() => r.status = 'Completada')
                          : () => setState(() => r.status = 'Rechazada'),
                      style: OutlinedButton.styleFrom(
                          minimumSize: const Size.fromHeight(56)),
                      child: Text(r.status == 'Aceptada'
                          ? 'Marcar completada'
                          : 'Rechazar'),
                    ),
                  ),
                ]),
              ],
            ),
          ),
        );
      },
    );
  }
}
