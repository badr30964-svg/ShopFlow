import 'package:dio/dio.dart';

import '../config/app_config.dart';
import '../constants/app_constants.dart';
import 'api_exception.dart';

class ApiClient {
  ApiClient({Dio? dio}) : _dio = dio ?? _buildDio();

  static Dio _buildDio() {
    return Dio(
      BaseOptions(
        baseUrl: AppConfig.apiRoot,
        connectTimeout: AppConstants.connectionTimeout,
        receiveTimeout: AppConstants.receiveTimeout,
        contentType: Headers.jsonContentType,
        responseType: ResponseType.json,
      ),
    );
  }

  final Dio _dio;

  String? accessToken;
  void Function()? onUnauthorized;
  void Function()? onConnectionLost;

  Future<dynamic> get(String path, {Map<String, dynamic>? query}) {
    return _send('GET', path, query: query);
  }

  Future<dynamic> post(String path, {Object? body}) {
    return _send('POST', path, body: body);
  }

  Future<dynamic> put(String path, {Object? body}) {
    return _send('PUT', path, body: body);
  }

  Future<dynamic> patch(String path, {Object? body}) {
    return _send('PATCH', path, body: body);
  }

  Future<dynamic> delete(String path) {
    return _send('DELETE', path);
  }

  Future<dynamic> _send(
    String method,
    String path, {
    Object? body,
    Map<String, dynamic>? query,
  }) async {
    try {
      final response = await _dio.request<dynamic>(
        path,
        data: body,
        queryParameters: query,
        options: Options(method: method, headers: _headers()),
      );
      return _unwrap(response.data);
    } on DioException catch (error) {
      throw _mapError(error);
    }
  }

  Map<String, String>? _headers() {
    final token = accessToken;
    if (token == null || token.isEmpty) {
      return null;
    }
    return <String, String>{'Authorization': 'Bearer $token'};
  }

  dynamic _unwrap(dynamic payload) {
    if (payload is Map<String, dynamic> && payload.containsKey('data')) {
      return payload['data'];
    }
    return payload;
  }

  ApiException _mapError(DioException error) {
    final response = error.response;
    if (response == null) {
      onConnectionLost?.call();
      return ApiException(
        'Could not reach the server. Check the connection and the API address.',
      );
    }
    if (response.statusCode == 401) {
      onUnauthorized?.call();
    }
    final payload = response.data;
    if (payload is Map<String, dynamic>) {
      final errors = payload['errors'];
      return ApiException(
        payload['message']?.toString() ?? 'The request could not be completed',
        statusCode: response.statusCode,
        fieldErrors: errors is List
            ? errors.map((dynamic item) => item.toString()).toList()
            : const <String>[],
      );
    }
    return ApiException(
      'The request could not be completed',
      statusCode: response.statusCode,
    );
  }
}
