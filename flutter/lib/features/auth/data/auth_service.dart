import '../../../core/network/api_client.dart';
import '../domain/session.dart';

class AuthService {
  const AuthService(this._client);

  final ApiClient _client;

  Future<Session> login(String email, String password) async {
    final data = await _client.post(
      '/auth/login',
      body: <String, dynamic>{'email': email, 'password': password},
    );
    return Session.fromJson(data as Map<String, dynamic>);
  }

  Future<void> logout(String refreshToken) async {
    await _client.post(
      '/auth/logout',
      body: <String, dynamic>{'refreshToken': refreshToken},
    );
  }
}
