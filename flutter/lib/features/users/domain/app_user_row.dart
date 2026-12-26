import '../../../core/utils/json.dart';

class AppUserRow {
  const AppUserRow({
    required this.id,
    required this.fullName,
    required this.email,
    required this.role,
    required this.active,
  });

  factory AppUserRow.fromJson(Map<String, dynamic> json) {
    return AppUserRow(
      id: Json.integer(json, 'id'),
      fullName: Json.text(json, 'fullName'),
      email: Json.text(json, 'email'),
      role: Json.text(json, 'role'),
      active: Json.flag(json, 'active'),
    );
  }

  final int id;
  final String fullName;
  final String email;
  final String role;
  final bool active;
}
