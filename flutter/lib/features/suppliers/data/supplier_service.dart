import '../../../core/network/api_client.dart';
import '../../../core/utils/json.dart';
import '../domain/supplier.dart';

class SupplierService {
  const SupplierService(this._client);

  final ApiClient _client;

  Future<List<Supplier>> search(String term) async {
    final data = await _client.get(
      '/suppliers',
      query: <String, dynamic>{
        'page': 0,
        'size': 100,
        if (term.isNotEmpty) 'search': term,
      },
    );
    return Json.listAt(
      data as Map<String, dynamic>,
      'content',
    ).map(Supplier.fromJson).toList();
  }

  Future<void> create({
    required String name,
    required String phone,
    required String email,
    required String address,
  }) async {
    await _client.post(
      '/suppliers',
      body: <String, dynamic>{
        'name': name,
        'phone': phone,
        'email': email,
        'address': address,
      },
    );
  }
}
