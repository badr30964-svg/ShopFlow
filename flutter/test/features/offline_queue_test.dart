import 'package:flutter_test/flutter_test.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'package:shopflow_app/features/connectivity/data/offline_queue.dart';

void main() {
  setUp(() {
    SharedPreferences.setMockInitialValues(<String, Object>{});
  });

  test('queued sale gets a client transaction id', () {
    final sale = QueuedSale(
      warehouseId: 1,
      customerId: null,
      total: 20,
      items: <Map<String, dynamic>>[
        <String, dynamic>{'productId': 3, 'quantity': 2},
      ],
    );
    expect(
      sale.clientTransactionId,
      matches(
        RegExp(
          r'^[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$',
        ),
      ),
    );
  });

  test('client transaction id survives a queue round trip', () async {
    final queue = OfflineQueue();
    final sale = QueuedSale(
      warehouseId: 1,
      customerId: 7,
      total: 20,
      items: <Map<String, dynamic>>[
        <String, dynamic>{'productId': 3, 'quantity': 2},
      ],
    );
    await queue.enqueue(sale);
    expect(await queue.count(), 1);
    final restored = (await queue.pending()).single;
    expect(restored.clientTransactionId, sale.clientTransactionId);
    expect(restored.warehouseId, 1);
    expect(restored.customerId, 7);
    expect(restored.items.single['productId'], 3);
    expect(restored.items.single['quantity'], 2);
  });

  test('sync payload carries the client transaction id', () {
    final sale = QueuedSale(
      warehouseId: 2,
      customerId: null,
      total: 5,
      items: <Map<String, dynamic>>[
        <String, dynamic>{'productId': 4, 'quantity': 1},
      ],
    );
    final json = sale.toJson();
    expect(json['clientTransactionId'], sale.clientTransactionId);
    expect(json['warehouseId'], 2);
    expect(json.containsKey('total'), isFalse);
  });

  test('queue starts empty and clears', () async {
    final queue = OfflineQueue();
    expect(await queue.count(), 0);
    await queue.enqueue(
      QueuedSale(
        warehouseId: 1,
        customerId: null,
        total: 1,
        items: <Map<String, dynamic>>[
          <String, dynamic>{'productId': 1, 'quantity': 1},
        ],
      ),
    );
    await queue.clear();
    expect(await queue.count(), 0);
  });
}
