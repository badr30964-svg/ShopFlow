import '../../../core/network/api_client.dart';
import '../../../core/utils/json.dart';
import '../domain/inventory_models.dart';

class InventoryService {
  const InventoryService(this._client);

  final ApiClient _client;

  Future<List<Warehouse>> warehouses() async {
    final data = await _client.get(
      '/warehouses',
      query: <String, dynamic>{'page': 0, 'size': 100},
    );
    return Json.listAt(
      data as Map<String, dynamic>,
      'content',
    ).map(Warehouse.fromJson).toList();
  }

  Future<List<StockBalance>> balances(int warehouseId) async {
    final data = await _client.get(
      '/inventory/balances',
      query: <String, dynamic>{
        'warehouseId': warehouseId,
        'page': 0,
        'size': 100,
      },
    );
    return Json.listAt(
      data as Map<String, dynamic>,
      'content',
    ).map(StockBalance.fromJson).toList();
  }

  Future<List<LowStockItem>> lowStock(int warehouseId) async {
    final data = await _client.get(
      '/inventory/low-stock',
      query: <String, dynamic>{'warehouseId': warehouseId},
    );
    return Json.rows(data).map(LowStockItem.fromJson).toList();
  }

  Future<void> recordMovement({
    required int productId,
    required int warehouseId,
    required double quantity,
    required String reason,
  }) async {
    await _client.post(
      '/inventory/movements',
      body: <String, dynamic>{
        'productId': productId,
        'warehouseId': warehouseId,
        'quantity': quantity,
        'reason': reason,
        'allowNegativeStock': false,
      },
    );
  }
}
