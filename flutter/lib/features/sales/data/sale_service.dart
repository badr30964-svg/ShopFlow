import '../../../core/network/api_client.dart';
import '../../../core/utils/json.dart';
import '../domain/sale.dart';

class SaleService {
  const SaleService(this._client);

  final ApiClient _client;

  Future<List<SaleSummary>> list({String? status}) async {
    final data = await _client.get(
      '/sales',
      query: <String, dynamic>{
        'page': 0,
        'size': 50,
        if (status != null && status.isNotEmpty) 'status': status,
      },
    );
    return Json.listAt(
      data as Map<String, dynamic>,
      'content',
    ).map(SaleSummary.fromJson).toList();
  }

  Future<Sale> get(int saleId) async {
    final data = await _client.get('/sales/$saleId');
    return Sale.fromJson(data as Map<String, dynamic>);
  }

  Future<Sale> create({
    required int warehouseId,
    required int? customerId,
    required List<CartLine> lines,
  }) async {
    final data = await _client.post(
      '/sales',
      body: <String, dynamic>{
        'warehouseId': warehouseId,
        'customerId': customerId,
        'items': lines
            .map(
              (CartLine line) => <String, dynamic>{
                'productId': line.productId,
                'quantity': line.quantity,
              },
            )
            .toList(),
      },
    );
    return Sale.fromJson(data as Map<String, dynamic>);
  }

  Future<Sale> confirm(int saleId) async {
    final data = await _client.post('/sales/$saleId/confirm');
    return Sale.fromJson(data as Map<String, dynamic>);
  }

  Future<void> cancel(int saleId) async {
    await _client.post('/sales/$saleId/cancel');
  }

  Future<void> addPayment(
    int saleId,
    double amount, {
    String method = 'CASH',
  }) async {
    await _client.post(
      '/sales/$saleId/payments',
      body: <String, dynamic>{
        'amount': amount,
        'paymentMethod': method,
        'transactionReference': 'POS-$saleId',
      },
    );
  }

  Future<Receipt> receipt(int saleId) async {
    final data = await _client.get('/sales/$saleId/receipt');
    return Receipt.fromJson(data as Map<String, dynamic>);
  }
}
