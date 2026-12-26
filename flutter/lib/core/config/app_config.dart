import 'dart:io';

class AppConfig {
  AppConfig._();

  // Application environment
  static const String environment = String.fromEnvironment(
    'APP_ENV',
    defaultValue: 'development',
  );

  // Backend API URL
  static String get apiBaseUrl {
    const configuredUrl = String.fromEnvironment('API_BASE_URL');

    if (configuredUrl.isNotEmpty) {
      return configuredUrl;
    }

    if (Platform.isAndroid) {
      return 'http://10.0.2.2:8090';
    }

    return 'http://localhost:8090';
  }

  static bool get isProduction => environment == 'production';

  static bool get isDevelopment => environment == 'development';
}
