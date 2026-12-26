import 'package:flutter_test/flutter_test.dart';
import 'package:shopflow_app/features/dashboard/domain/dashboard_summary.dart';

void main() {
  test('maps the dashboard payload', () {
    final summary = DashboardSummary.fromJson(<String, dynamic>{
      'todaySales': <String, dynamic>{
        'completedSales': 3,
        'subtotal': 75.00,
        'discounts': 0.00,
        'tax': 0.00,
        'netSales': 75.00,
      },
      'inventory': <String, dynamic>{
        'stockValue': 925.50,
        'totalQuantity': 141.0,
        'lowStockProducts': 1,
      },
      'customerOutstanding': -75.00,
      'lowStockProducts': 1,
    });

    expect(summary.salesToday, 3);
    expect(summary.revenueToday, 75.00);
    expect(summary.stockValueAtCost, 925.50);
    expect(summary.lowStockProducts, 1);
    expect(summary.customerOutstanding, -75.00);
  });

  test('falls back to zero for missing values', () {
    final summary = DashboardSummary.fromJson(<String, dynamic>{});
    expect(summary.salesToday, 0);
    expect(summary.revenueToday, 0);
    expect(summary.stockValueAtCost, 0);
  });
}
