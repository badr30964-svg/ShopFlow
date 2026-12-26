import '../../../core/network/api_client.dart';
import '../../../core/utils/json.dart';
import '../domain/purchase.dart';

class PurchaseService {
  const PurchaseService(this._client);

  final ApiClient _client;

  Future<List<PurchaseSummary>> list() async {
    final data = await _client.get(
      '/purchases',
      query: <String, dynamic>{'page': 0, 'size': 50},
    );
    return Json.listAt(
      data as Map<String, dynamic>,
      'content',
    ).map(PurchaseSummary.fromJson).toList();
  }

  Future<Purchase> get(int purchaseId) async {
    final data = await _client.get('/purchases/$purchaseId');
    return Purchase.fromJson(data as Map<String, dynamic>);
  }

  Future<void> create({
    required int supplierId,
    required int warehouseId,
    required int productId,
    required double quantity,
    required double unitCost,
  }) async {
    await _client.post(
      '/purchases',
      body: <String, dynamic>{
        'supplierId': supplierId,
        'warehouseId': warehouseId,
        'items': <Map<String, dynamic>>[
          <String, dynamic>{
            'productId': productId,
            'quantity': quantity,
            'unitCost': unitCost,
          },
        ],
      },
    );
  }

  Future<void> order(int purchaseId) async {
    await _client.post('/purchases/$purchaseId/order');
  }
}
