import '../../../core/network/api_client.dart';
import '../../../core/utils/json.dart';
import '../domain/product.dart';

class ProductService {
  const ProductService(this._client);

  final ApiClient _client;

  Future<List<Product>> search(String term, {int size = 50}) async {
    final data = await _client.get(
      '/products',
      query: <String, dynamic>{
        'page': 0,
        'size': size,
        if (term.isNotEmpty) 'search': term,
      },
    );
    return Json.listAt(
      data as Map<String, dynamic>,
      'content',
    ).map(Product.fromJson).toList();
  }

  Future<List<Category>> categories() async {
    final data = await _client.get(
      '/categories',
      query: <String, dynamic>{'page': 0, 'size': 100},
    );
    return Json.listAt(
      data as Map<String, dynamic>,
      'content',
    ).map(Category.fromJson).toList();
  }

  Future<void> createProduct({
    required String sku,
    required String name,
    required int? categoryId,
    required double sellingPrice,
    required double costPrice,
    required double minStockLevel,
  }) async {
    await _client.post(
      '/products',
      body: <String, dynamic>{
        'sku': sku,
        'name': name,
        'categoryId': categoryId,
        'sellingPrice': sellingPrice,
        'costPrice': costPrice,
        'minStockLevel': minStockLevel,
      },
    );
  }

  Future<void> setStatus(int productId, bool active) async {
    await _client.patch(
      '/products/$productId/status',
      body: <String, dynamic>{'active': active},
    );
  }

  Future<void> createCategory(String name) async {
    await _client.post('/categories', body: <String, dynamic>{'name': name});
  }
}
