import 'package:flutter/foundation.dart';

class AppConfig {
  AppConfig._();

  static const String appName = 'ShopFlow';
  static const String appVersion = '1.0.0';

  static const String environment = String.fromEnvironment(
    'APP_ENV',
    defaultValue: 'development',
  );

  static String get apiBaseUrl {
    const configuredUrl = String.fromEnvironment('API_BASE_URL');
    if (configuredUrl.isNotEmpty) {
      return configuredUrl;
    }
    if (!kIsWeb && defaultTargetPlatform == TargetPlatform.android) {
      return 'http://10.0.2.2:8090';
    }
    return 'http://localhost:8090';
  }

  static String get apiRoot => '$apiBaseUrl/api/v1';

  static bool get isProduction => environment == 'production';

  static bool get isDevelopment => environment == 'development';
}
