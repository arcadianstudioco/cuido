import 'dart:typed_data';
import 'dart:ui' as ui;

import 'package:flutter/material.dart';
import 'package:flutter/rendering.dart';

import '../theme.dart';

/// Recorte de foto: arrastra y haz zoom para encuadrar dentro del marco,
/// luego confirma. Devuelve los bytes PNG del área recortada.
class CropScreen extends StatefulWidget {
  const CropScreen({super.key, required this.imageBytes});
  final Uint8List imageBytes;

  @override
  State<CropScreen> createState() => _CropScreenState();
}

class _CropScreenState extends State<CropScreen> {
  final _boundary = GlobalKey();
  double _turns = 0;

  Future<void> _confirm() async {
    final boundary =
        _boundary.currentContext!.findRenderObject() as RenderRepaintBoundary;
    final image = await boundary.toImage(pixelRatio: 2);
    final data = await image.toByteData(format: ui.ImageByteFormat.png);
    if (!mounted) return;
    Navigator.of(context).pop(data?.buffer.asUint8List());
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: Colors.black,
      appBar: AppBar(
        backgroundColor: Colors.black,
        foregroundColor: Colors.white,
        title: const Text('Recorta tu foto'),
      ),
      body: Column(
        children: [
          const Padding(
            padding: EdgeInsets.all(16),
            child: Text(
              'Arrastra y pellizca para encuadrar tu foto dentro del marco.',
              style: TextStyle(color: Colors.white70),
            ),
          ),
          Expanded(
            child: Center(
              child: AspectRatio(
                aspectRatio: 1,
                child: Container(
                  margin: const EdgeInsets.all(20),
                  decoration: BoxDecoration(
                    border: Border.all(color: AppColors.coral, width: 2.5),
                    borderRadius: BorderRadius.circular(24),
                  ),
                  child: ClipRRect(
                    borderRadius: BorderRadius.circular(22),
                    child: RepaintBoundary(
                      key: _boundary,
                      child: InteractiveViewer(
                        minScale: 1,
                        maxScale: 5,
                        child: RotatedBox(
                          quarterTurns: _turns.round(),
                          child: Image.memory(widget.imageBytes,
                              fit: BoxFit.cover,
                              width: double.infinity,
                              height: double.infinity),
                        ),
                      ),
                    ),
                  ),
                ),
              ),
            ),
          ),
          Padding(
            padding: const EdgeInsets.fromLTRB(20, 8, 20, 28),
            child: Row(
              children: [
                OutlinedButton.icon(
                  onPressed: () => setState(() => _turns = (_turns + 1) % 4),
                  icon: const Icon(Icons.rotate_right, color: Colors.white),
                  label:
                      const Text('Girar', style: TextStyle(color: Colors.white)),
                ),
                const SizedBox(width: 14),
                Expanded(
                  child: FilledButton(
                      onPressed: _confirm, child: const Text('Usar esta foto')),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}
