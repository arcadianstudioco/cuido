class Caregiver {
  const Caregiver({
    required this.id,
    required this.name,
    required this.category,
    required this.zone,
    required this.priceCop,
    required this.rating,
    required this.reviews,
    required this.years,
    required this.experience,
    required this.photoUrl,
    required this.services,
    this.prices = const {},
    this.qrNequi = '',
    this.qrNu = '',
    this.qrBancolombia = '',
    this.verified = true,
    this.barrio = '',
    this.lat = 6.2080,
    this.lng = -75.5950,
    this.petTypes = const ['Perros'],
  });

  final String id;
  final String name;
  final String category;
  final String zone;
  final int priceCop;
  final double rating;
  final int reviews;
  final int years;
  final String experience;
  final String photoUrl;
  final List<String> services;
  final Map<String,int> prices;
  final String qrNequi;
  final String qrNu;
  final String qrBancolombia;
  final bool verified;
  final String barrio;
  final double lat;
  final double lng;
  final List<String> petTypes;
  int priceFor(String category) => prices[category] ?? priceCop;

  String get priceLabel => '\$${priceCop.toString().replaceAllMapped(RegExp(r'(\d)(?=(\d{3})+$)'), (m) => '${m[1]}.')} COP';
}

class ServiceRequest {
  ServiceRequest({
    required this.caregiverName,
    required this.service,
    required this.date,
    required this.petName,
    this.status = 'Pendiente',
  });

  final String caregiverName;
  final String service;
  final String date;
  final String petName;
  String status;
}

class Review {
  const Review({required this.author, required this.stars, required this.text});
  final String author;
  final int stars;
  final String text;
}

class CommunityPost{CommunityPost({required this.author,required this.role,required this.zone,required this.topic,required this.text,required this.photoUrl,this.likes=0,List<String>? comments,this.caregiver}):comments=comments??[];
final String author;final String role;final String zone;final String topic;final String text;final String photoUrl;int likes;final List<String> comments;final Caregiver? caregiver;}
class ChatMessage{const ChatMessage({required this.text,required this.mine});final String text;final bool mine;}
class Payment{const Payment({required this.folio,required this.method,required this.amountCop,required this.status});
final String folio;final String method;final int amountCop;final String status;
int get feeCop=>(amountCop*0.05).round();int get totalCop=>amountCop+feeCop;}
