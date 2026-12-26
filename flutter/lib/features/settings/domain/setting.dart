import '../../../core/utils/json.dart';

class Setting {
  const Setting({
    required this.key,
    required this.value,
    required this.description,
    required this.updatedAt,
  });

  factory Setting.fromJson(Map<String, dynamic> json) {
    return Setting(
      key: Json.text(json, 'key'),
      value: Json.text(json, 'value'),
      description: Json.text(json, 'description'),
      updatedAt: Json.text(json, 'updatedAt'),
    );
  }

  final String key;
  final String value;
  final String description;
  final String updatedAt;
}

class AuditEntry {
  const AuditEntry({
    required this.action,
    required this.entityType,
    required this.details,
    required this.createdAt,
  });

  factory AuditEntry.fromJson(Map<String, dynamic> json) {
    return AuditEntry(
      action: Json.text(json, 'action'),
      entityType: Json.text(json, 'entityType'),
      details: Json.optionalText(json, 'details') ?? '-',
      createdAt: Json.text(json, 'createdAt'),
    );
  }

  final String action;
  final String entityType;
  final String details;
  final String createdAt;
}
