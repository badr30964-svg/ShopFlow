import '../../../core/network/api_client.dart';
import '../../../core/utils/json.dart';
import '../domain/customer.dart';

class CustomerService {
  const CustomerService(this._client);

  final ApiClient _client;

  Future<List<Customer>> search(String term, {int size = 100}) async {
    final data = await _client.get(
      '/customers',
      query: <String, dynamic>{
        'page': 0,
        'size': size,
        if (term.isNotEmpty) 'search': term,
      },
    );
    return Json.listAt(
      data as Map<String, dynamic>,
      'content',
    ).map(Customer.fromJson).toList();
  }

  Future<CustomerAccount> account(int customerId) async {
    final data = await _client.get('/customers/$customerId/account');
    return CustomerAccount.fromJson(data as Map<String, dynamic>);
  }

  Future<void> create({
    required String fullName,
    required String phone,
    required String email,
  }) async {
    await _client.post(
      '/customers',
      body: <String, dynamic>{
        'fullName': fullName,
        'phone': phone,
        'email': email,
      },
    );
  }
}
