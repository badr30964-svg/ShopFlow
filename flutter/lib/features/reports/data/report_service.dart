import '../../../core/network/api_client.dart';
import '../../../core/utils/json.dart';
import '../domain/report_models.dart';

class ReportService {
  const ReportService(this._client);

  final ApiClient _client;

  Future<SalesSummary> summary({String? from, String? to}) async {
    final query = <String, dynamic>{'from': ?from, 'to': ?to};

    final sales = await _client.get('/reports/sales-summary', query: query);
    final profit = await _client.get('/reports/gross-profit', query: query);
    final purchases = await _client.get(
      '/reports/purchases-summary',
      query: query,
    );
    final returns = await _client.get('/reports/returns-summary', query: query);
    return SalesSummary.fromJson(
      sales as Map<String, dynamic>,
      profit as Map<String, dynamic>,
      purchases as Map<String, dynamic>,
      returns as Map<String, dynamic>,
    );
  }

  Future<List<SalesByDay>> salesByDay({String? from, String? to}) async {
    final data = await _client.get(
      '/reports/sales-by-day',
      query: <String, dynamic>{'from': ?from, 'to': ?to},
    );
    return Json.rows(data).map(SalesByDay.fromJson).toList();
  }
}
