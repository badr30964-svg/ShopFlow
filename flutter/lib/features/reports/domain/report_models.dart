import '../../../core/utils/json.dart';

class SalesSummary {
  const SalesSummary({
    required this.completedSales,
    required this.netSales,
    required this.discounts,
    required this.tax,
    required this.grossProfit,
    required this.purchasingSpend,
    required this.refunded,
  });

  factory SalesSummary.fromJson(
    Map<String, dynamic> sales,
    Map<String, dynamic> profit,
    Map<String, dynamic> purchases,
    Map<String, dynamic> returns,
  ) {
    return SalesSummary(
      completedSales: Json.integer(sales, 'completedSales'),
      netSales: Json.number(sales, 'netSales'),
      discounts: Json.number(sales, 'discounts'),
      tax: Json.number(sales, 'tax'),
      grossProfit: Json.number(profit, 'grossProfit'),
      purchasingSpend: Json.number(purchases, 'totalSpend'),
      refunded: Json.number(returns, 'refundedAmount'),
    );
  }

  final int completedSales;
  final double netSales;
  final double discounts;
  final double tax;
  final double grossProfit;
  final double purchasingSpend;
  final double refunded;
}

class SalesByDay {
  const SalesByDay({
    required this.date,
    required this.salesCount,
    required this.total,
  });

  factory SalesByDay.fromJson(Map<String, dynamic> json) {
    return SalesByDay(
      date: Json.text(json, 'date'),
      salesCount: Json.integer(json, 'salesCount'),
      total: Json.number(json, 'total'),
    );
  }

  final String date;
  final int salesCount;
  final double total;
}
