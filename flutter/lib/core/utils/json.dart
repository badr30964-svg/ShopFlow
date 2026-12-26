class Json {
  Json._();

  static String text(Map<String, dynamic> json, String key) {
    return json[key]?.toString() ?? '';
  }

  static String? optionalText(Map<String, dynamic> json, String key) {
    final value = json[key];
    if (value == null) {
      return null;
    }
    final text = value.toString();
    return text.isEmpty ? null : text;
  }

  static double number(Map<String, dynamic> json, String key) {
    final value = json[key];
    if (value is num) {
      return value.toDouble();
    }
    return double.tryParse(value?.toString() ?? '') ?? 0;
  }

  static int integer(Map<String, dynamic> json, String key) {
    final value = json[key];
    if (value is num) {
      return value.toInt();
    }
    return int.tryParse(value?.toString() ?? '') ?? 0;
  }

  static int? optionalInt(Map<String, dynamic> json, String key) {
    final value = json[key];
    if (value == null) {
      return null;
    }
    if (value is num) {
      return value.toInt();
    }
    return int.tryParse(value.toString());
  }

  static bool flag(
    Map<String, dynamic> json,
    String key, {
    bool fallback = true,
  }) {
    final value = json[key];
    if (value is bool) {
      return value;
    }
    return fallback;
  }

  static List<Map<String, dynamic>> rows(Object? value) {
    if (value is List) {
      return value
          .whereType<Map<String, dynamic>>()
          .map((Map<String, dynamic> item) => item)
          .toList();
    }
    return const <Map<String, dynamic>>[];
  }

  static List<Map<String, dynamic>> listAt(
    Map<String, dynamic> json,
    String key,
  ) {
    return rows(json[key]);
  }

  static Map<String, dynamic> object(Map<String, dynamic> json, String key) {
    final value = json[key];
    if (value is Map<String, dynamic>) {
      return value;
    }
    return <String, dynamic>{};
  }
}
