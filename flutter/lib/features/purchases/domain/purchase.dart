import '../../../core/utils/json.dart';

class PurchaseSummary {
  const PurchaseSummary({
    required this.id,
    required this.invoiceNumber,
    required this.supplierName,
    required this.warehouseName,
    required this.totalAmount,
    required this.createdAt,
  });

  factory PurchaseSummary.fromJson(Map<String, dynamic> json) {
    return PurchaseSummary(
      id: Json.integer(json, 'id'),
      invoiceNumber: Json.text(json, 'invoiceNumber'),
      supplierName: Json.text(json, 'supplierName'),
      warehouseName: Json.text(json, 'warehouseName'),
      totalAmount: Json.number(json, 'totalAmount'),
      createdAt: Json.text(json, 'createdAt'),
    );
  }

  final int id;
  final String invoiceNumber;
  final String supplierName;
  final String warehouseName;
  final double totalAmount;
  final String createdAt;
}

class PurchaseItem {
  const PurchaseItem({
    required this.productName,
    required this.orderedQuantity,
    required this.receivedQuantity,
    required this.unitCost,
    required this.subtotal,
  });

  factory PurchaseItem.fromJson(Map<String, dynamic> json) {
    return PurchaseItem(
      productName: Json.text(json, 'productName'),
      orderedQuantity: Json.number(json, 'orderedQuantity'),
      receivedQuantity: Json.number(json, 'receivedQuantity'),
      unitCost: Json.number(json, 'unitCost'),
      subtotal: Json.number(json, 'subtotal'),
    );
  }

  final String productName;
  final double orderedQuantity;
  final double receivedQuantity;
  final double unitCost;
  final double subtotal;
}

class Purchase {
  const Purchase({
    required this.id,
    required this.invoiceNumber,
    required this.supplierName,
    required this.status,
    required this.totalAmount,
    required this.items,
  });

  factory Purchase.fromJson(Map<String, dynamic> json) {
    return Purchase(
      id: Json.integer(json, 'id'),
      invoiceNumber: Json.text(json, 'invoiceNumber'),
      supplierName: Json.text(json, 'supplierName'),
      status: Json.text(json, 'status'),
      totalAmount: Json.number(json, 'totalAmount'),
      items: Json.listAt(json, 'items').map(PurchaseItem.fromJson).toList(),
    );
  }

  final int id;
  final String invoiceNumber;
  final String supplierName;
  final String status;
  final double totalAmount;
  final List<PurchaseItem> items;
}
