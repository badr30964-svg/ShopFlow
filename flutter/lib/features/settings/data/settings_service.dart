import '../../../core/network/api_client.dart';
import '../../../core/utils/json.dart';
import '../domain/setting.dart';

class SettingsService {
  const SettingsService(this._client);

  final ApiClient _client;

  Future<List<Setting>> list() async {
    final data = await _client.get('/settings');
    return Json.rows(data).map(Setting.fromJson).toList();
  }

  Future<void> update(String key, String value) async {
    await _client.put(
      '/settings/$key',
      body: <String, dynamic>{'value': value},
    );
  }

  Future<List<AuditEntry>> auditLogs(String action) async {
    final data = await _client.get(
      '/audit-logs',
      query: <String, dynamic>{
        'page': 0,
        'size': 50,
        if (action.isNotEmpty) 'action': action,
      },
    );
    return Json.listAt(
      data as Map<String, dynamic>,
      'content',
    ).map(AuditEntry.fromJson).toList();
  }
}
