import '../../../core/utils/json.dart';

class Supplier {
  const Supplier({
    required this.id,
    required this.name,
    required this.phone,
    required this.email,
    required this.address,
    required this.active,
  });

  factory Supplier.fromJson(Map<String, dynamic> json) {
    return Supplier(
      id: Json.integer(json, 'id'),
      name: Json.text(json, 'name'),
      phone: Json.optionalText(json, 'phone') ?? '-',
      email: Json.optionalText(json, 'email') ?? '-',
      address: Json.optionalText(json, 'address') ?? '-',
      active: Json.flag(json, 'active'),
    );
  }

  final int id;
  final String name;
  final String phone;
  final String email;
  final String address;
  final bool active;
}
