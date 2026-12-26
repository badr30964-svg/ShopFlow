import '../../../core/network/api_client.dart';
import '../../../core/utils/json.dart';
import '../domain/sales_return.dart';

class ReturnService {
  const ReturnService(this._client);

  final ApiClient _client;

  Future<List<SalesReturn>> list() async {
    final data = await _client.get(
      '/returns',
      query: <String, dynamic>{'page': 0, 'size': 50},
    );
    return Json.listAt(
      data as Map<String, dynamic>,
      'content',
    ).map(SalesReturn.fromJson).toList();
  }

  Future<void> createForSale({
    required int saleId,
    required int saleItemId,
    required double quantity,
    required String reason,
  }) async {
    await _client.post(
      '/returns/sales/$saleId',
      body: <String, dynamic>{
        'reason': reason,
        'restock': true,
        'items': <Map<String, dynamic>>[
          <String, dynamic>{'saleItemId': saleItemId, 'quantity': quantity},
        ],
      },
    );
  }

  Future<void> approve(int returnId) async {
    await _client.post(
      '/returns/$returnId/approve',
      body: <String, dynamic>{'inspectionResult': 'GOOD', 'restock': true},
    );
  }

  Future<void> complete(int returnId) async {
    await _client.post('/returns/$returnId/complete');
  }

  Future<void> reject(int returnId, String notes) async {
    await _client.post(
      '/returns/$returnId/reject',
      body: <String, dynamic>{'notes': notes},
    );
  }
}
