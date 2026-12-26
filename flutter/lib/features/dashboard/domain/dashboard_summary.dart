class DashboardSummary {
  const DashboardSummary({
    required this.salesToday,
    required this.revenueToday,
    required this.stockValueAtCost,
    required this.lowStockProducts,
    required this.customerOutstanding,
  });

  factory DashboardSummary.fromJson(Map<String, dynamic> json) {
    final sales =
        (json['todaySales'] as Map<String, dynamic>?) ?? <String, dynamic>{};
    final inventory =
        (json['inventory'] as Map<String, dynamic>?) ?? <String, dynamic>{};
    return DashboardSummary(
      salesToday: _toInt(sales['completedSales']),
      revenueToday: _toDouble(sales['netSales']),
      stockValueAtCost: _toDouble(inventory['stockValue']),
      lowStockProducts: _toInt(json['lowStockProducts']),
      customerOutstanding: _toDouble(json['customerOutstanding']),
    );
  }

  static int _toInt(Object? value) {
    if (value is num) {
      return value.toInt();
    }
    return int.tryParse(value?.toString() ?? '') ?? 0;
  }

  static double _toDouble(Object? value) {
    if (value is num) {
      return value.toDouble();
    }
    return double.tryParse(value?.toString() ?? '') ?? 0;
  }

  final int salesToday;
  final double revenueToday;
  final double stockValueAtCost;
  final int lowStockProducts;
  final double customerOutstanding;
}
