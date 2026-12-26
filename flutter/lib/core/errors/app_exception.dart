class AppException implements Exception {
  final String message;
  final String? code;
  final int? statusCode;
  final Object? cause;

  const AppException({
    required this.message,
    this.code,
    this.statusCode,
    this.cause,
  });

  @override
  String toString() {
    return 'AppException: $message';
  }
}
