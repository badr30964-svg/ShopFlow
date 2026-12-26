class AppConstants {
  AppConstants._();

  static const String appName = 'ShopFlow';
  static const String appVersion = '1.0.0';

  static const String apiVersion = 'v1';

  static const Duration connectionTimeout = Duration(seconds: 30);

  static const Duration receiveTimeout = Duration(seconds: 30);

  static const int defaultPageSize = 20;
  static const int maxPageSize = 100;
}
