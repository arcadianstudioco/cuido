import 'package:flutter/material.dart';
import 'package:supabase_flutter/supabase_flutter.dart';

import 'models.dart';
import 'screens/home_screen.dart';
import 'screens/register_screen.dart';
import 'screens/requests_screen.dart';
import 'screens/community_screen.dart';
import 'screens/chat_screen.dart';
import 'data.dart';
import 'theme.dart';

/// Para conectar Supabase, compila con:
/// flutter run --dart-define=SUPABASE_URL=... --dart-define=SUPABASE_ANON_KEY=...
/// Sin esas claves la app corre en modo demostración local.
Future<void> main() async {
  WidgetsFlutterBinding.ensureInitialized();
  const url = String.fromEnvironment('SUPABASE_URL');
  const anonKey = String.fromEnvironment('SUPABASE_ANON_KEY');
  if (url.isNotEmpty && anonKey.isNotEmpty) {
    await Supabase.initialize(url: url, anonKey: anonKey);
  }
  runApp(const CuidoAnimalApp());
}

class CuidoAnimalApp extends StatelessWidget {
  const CuidoAnimalApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Cuido',
      debugShowCheckedModeBanner: false,
      theme: appTheme(),
      home: const Shell(),
    );
  }
}

class Shell extends StatefulWidget {
  const Shell({super.key});

  @override
  State<Shell> createState() => _ShellState();
}

class _ShellState extends State<Shell> {
  int _tab = 0;
  final _requests = <ServiceRequest>[];
  String? _userName;
  Role? _role;

  @override
  Widget build(BuildContext context) {
    final pages = [
      HomeScreen(
          onRequest: (r) => setState(() {
                _requests.insert(0, r);
                _tab = 3;
              })),
      CommunityScreen(onRequest: (r) => setState(() { _requests.insert(0, r); _tab = 3; })),
      ChatScreen(caregiver: demoCaregivers.first),
      RequestsScreen(requests: _requests),
      RegisterScreen(
          onDone: (role, name) => setState(() {
                _role = role;
                _userName = name;
                _tab = 0;
              })),
    ];
    return Scaffold(
      appBar: AppBar(
        title: Row(children: [
          Container(
            padding: const EdgeInsets.all(8),
            decoration: const BoxDecoration(
                color: AppColors.coral, shape: BoxShape.circle),
            child: const Icon(Icons.pets, color: Colors.white, size: 20),
          ),
          const SizedBox(width: 10),
          const Text('Cuido',
              style: TextStyle(fontWeight: FontWeight.w900, fontSize: 21)),
        ]),
        actions: [
          if (_userName != null)
            Padding(
              padding: const EdgeInsets.only(right: 16),
              child: Chip(
                avatar: const Icon(Icons.person, size: 17),
                label: Text(
                    '${_role == Role.caregiver ? 'Cuidador' : 'Cliente'} · $_userName'),
                backgroundColor: Colors.white,
                side: const BorderSide(color: AppColors.line),
              ),
            ),
        ],
      ),
      body: IndexedStack(index: _tab, children: pages),
      bottomNavigationBar: NavigationBar(
        selectedIndex: _tab,
        onDestinationSelected: (i) => setState(() => _tab = i),
        backgroundColor: Colors.white,
        indicatorColor: const Color(0xFFFFE9E2),
        destinations: [
          const NavigationDestination(
              icon: Icon(Icons.search), label: 'Explorar'),
          const NavigationDestination(icon: Icon(Icons.groups_outlined), label: 'Comunidad'),
          const NavigationDestination(icon: Icon(Icons.chat_bubble_outline), label: 'Chat Cuido'),
          NavigationDestination(
            icon: Badge(
              isLabelVisible: _requests.isNotEmpty,
              label: Text('${_requests.length}'),
              child: const Icon(Icons.inbox_outlined),
            ),
            label: 'Solicitudes',
          ),
          const NavigationDestination(
              icon: Icon(Icons.person_outline), label: 'Mi cuenta'),
        ],
      ),
    );
  }
}
