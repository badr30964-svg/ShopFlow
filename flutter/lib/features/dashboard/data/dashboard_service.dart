import '../../../core/network/api_client.dart';
import '../domain/dashboard_summary.dart';

class DashboardService {
  const DashboardService(this._client);

  final ApiClient _client;

  Future<DashboardSummary> load() async {
    final data = await _client.get('/reports/dashboard');
    return DashboardSummary.fromJson(data as Map<String, dynamic>);
  }
}
