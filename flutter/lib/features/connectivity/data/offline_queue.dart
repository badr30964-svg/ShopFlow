import 'dart:convert';
import 'dart:math';

import 'package:shared_preferences/shared_preferences.dart';

import '../../../core/network/api_client.dart';
import '../../../core/network/api_exception.dart';

String newClientTransactionId() {
  final random = Random.secure();
  final bytes = List<int>.generate(16, (_) => random.nextInt(256));
  bytes[6] = (bytes[6] & 0x0f) | 0x40;
  bytes[8] = (bytes[8] & 0x3f) | 0x80;
  final hex = bytes
      .map((int value) => value.toRadixString(16).padLeft(2, '0'))
      .join();
  return '${hex.substring(0, 8)}-${hex.substring(8, 12)}-'
      '${hex.substring(12, 16)}-${hex.substring(16, 20)}-${hex.substring(20)}';
}

class QueuedSale {
  QueuedSale({
    String? clientTransactionId,
    required this.warehouseId,
    required this.customerId,
    required this.items,
    required this.total,
  }) : clientTransactionId = clientTransactionId ?? newClientTransactionId();

  factory QueuedSale.fromJson(Map<String, dynamic> json) {
    return QueuedSale(
      clientTransactionId: json['clientTransactionId'] as String?,
      warehouseId: json['warehouseId'] as int? ?? 0,
      customerId: json['customerId'] as int?,
      total: (json['total'] as num?)?.toDouble() ?? 0,
      items: (json['items'] as List<dynamic>? ?? <dynamic>[])
          .whereType<Map<String, dynamic>>()
          .map(
            (Map<String, dynamic> item) => <String, dynamic>{
              'productId': item['productId'],
              'quantity': item['quantity'],
            },
          )
          .toList(),
    );
  }

  final String clientTransactionId;
  final int warehouseId;
  final int? customerId;
  final double total;
  final List<Map<String, dynamic>> items;

  Map<String, dynamic> toJson() {
    return <String, dynamic>{
      'clientTransactionId': clientTransactionId,
      'warehouseId': warehouseId,
      'customerId': customerId,
      'items': items,
    };
  }
}

class OfflineQueue {
  static const String _key = 'shopflow.pending-sales';

  Future<List<QueuedSale>> pending() async {
    final prefs = await SharedPreferences.getInstance();
    final raw = prefs.getString(_key);
    if (raw == null || raw.isEmpty) {
      return <QueuedSale>[];
    }
    try {
      final decoded = jsonDecode(raw);
      if (decoded is! List) {
        return <QueuedSale>[];
      }
      return decoded
          .whereType<Map<String, dynamic>>()
          .map(QueuedSale.fromJson)
          .toList();
    } on FormatException {
      return <QueuedSale>[];
    }
  }

  Future<int> count() async => (await pending()).length;

  Future<void> enqueue(QueuedSale sale) async {
    final sales = await pending();
    sales.add(sale);
    await _write(sales);
  }

  Future<void> clear() async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.remove(_key);
  }

  Future<int> sync(ApiClient client) async {
    final sales = await pending();
    if (sales.isEmpty) {
      return 0;
    }
    try {
      await client.post(
        '/sales/sync',
        body: <String, dynamic>{
          'sales': sales.map((QueuedSale sale) => sale.toJson()).toList(),
        },
      );
      await clear();
      return sales.length;
    } on ApiException {
      return 0;
    }
  }

  Future<void> _write(List<QueuedSale> sales) async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.setString(
      _key,
      jsonEncode(sales.map((QueuedSale sale) => sale.toJson()).toList()),
    );
  }
}
