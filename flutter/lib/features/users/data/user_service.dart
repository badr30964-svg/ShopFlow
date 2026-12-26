import '../../../core/network/api_client.dart';
import '../../../core/utils/json.dart';
import '../domain/app_user_row.dart';

class UserService {
  const UserService(this._client);

  final ApiClient _client;

  Future<List<AppUserRow>> list() async {
    final data = await _client.get(
      '/users',
      query: <String, dynamic>{'page': 0, 'size': 100},
    );
    return Json.listAt(
      data as Map<String, dynamic>,
      'content',
    ).map(AppUserRow.fromJson).toList();
  }

  Future<void> create({
    required String fullName,
    required String email,
    required String password,
    required String role,
  }) async {
    await _client.post(
      '/users',
      body: <String, dynamic>{
        'fullName': fullName,
        'email': email,
        'password': password,
        'role': role,
      },
    );
  }
}
