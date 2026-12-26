import '../../../core/utils/json.dart';

class SaleSummary {
  const SaleSummary({
    required this.id,
    required this.invoiceNumber,
    required this.totalAmount,
    required this.status,
    required this.customerName,
    required this.cashierName,
    required this.createdAt,
  });

  factory SaleSummary.fromJson(Map<String, dynamic> json) {
    return SaleSummary(
      id: Json.integer(json, 'id'),
      invoiceNumber: Json.text(json, 'invoiceNumber'),
      totalAmount: Json.number(json, 'totalAmount'),
      status: Json.text(json, 'status'),
      customerName: Json.optionalText(json, 'customerName') ?? 'Walk-in',
      cashierName: Json.text(json, 'cashierName'),
      createdAt: Json.text(json, 'createdAt'),
    );
  }

  final int id;
  final String invoiceNumber;
  final double totalAmount;
  final String status;
  final String customerName;
  final String cashierName;
  final String createdAt;
}

class SaleLine {
  const SaleLine({
    required this.id,
    required this.productName,
    required this.quantity,
    required this.unitPrice,
    required this.subtotal,
  });

  factory SaleLine.fromJson(Map<String, dynamic> json) {
    return SaleLine(
      id: Json.integer(json, 'id'),
      productName: Json.text(json, 'productName'),
      quantity: Json.number(json, 'quantity'),
      unitPrice: Json.number(json, 'unitPrice'),
      subtotal: Json.number(json, 'subtotal'),
    );
  }

  final int id;
  final String productName;
  final double quantity;
  final double unitPrice;
  final double subtotal;
}

class Sale {
  const Sale({
    required this.id,
    required this.invoiceNumber,
    required this.status,
    required this.subtotal,
    required this.discountAmount,
    required this.taxAmount,
    required this.totalAmount,
    required this.lines,
  });

  factory Sale.fromJson(Map<String, dynamic> json) {
    return Sale(
      id: Json.integer(json, 'id'),
      invoiceNumber: Json.text(json, 'invoiceNumber'),
      status: Json.text(json, 'status'),
      subtotal: Json.number(json, 'subtotal'),
      discountAmount: Json.number(json, 'discountAmount'),
      taxAmount: Json.number(json, 'taxAmount'),
      totalAmount: Json.number(json, 'totalAmount'),
      lines: Json.listAt(json, 'items').map(SaleLine.fromJson).toList(),
    );
  }

  final int id;
  final String invoiceNumber;
  final String status;
  final double subtotal;
  final double discountAmount;
  final double taxAmount;
  final double totalAmount;
  final List<SaleLine> lines;
}

class Receipt {
  const Receipt({
    required this.storeName,
    required this.invoiceNumber,
    required this.cashierName,
    required this.customerName,
    required this.lines,
    required this.subtotal,
    required this.discountAmount,
    required this.taxAmount,
    required this.totalAmount,
  });

  factory Receipt.fromJson(Map<String, dynamic> json) {
    return Receipt(
      storeName: Json.text(json, 'storeName'),
      invoiceNumber: Json.text(json, 'invoiceNumber'),
      cashierName: Json.text(json, 'cashierName'),
      customerName: Json.optionalText(json, 'customerName') ?? 'Walk-in',
      lines: Json.listAt(json, 'lines').map(SaleLine.fromJson).toList(),
      subtotal: Json.number(json, 'subtotal'),
      discountAmount: Json.number(json, 'discountAmount'),
      taxAmount: Json.number(json, 'taxAmount'),
      totalAmount: Json.number(json, 'totalAmount'),
    );
  }

  final String storeName;
  final String invoiceNumber;
  final String cashierName;
  final String customerName;
  final List<SaleLine> lines;
  final double subtotal;
  final double discountAmount;
  final double taxAmount;
  final double totalAmount;
}

class CartLine {
  CartLine({
    required this.productId,
    required this.name,
    required this.price,
    this.quantity = 1,
  });

  final int productId;
  final String name;
  final double price;
  int quantity;

  double get subtotal => price * quantity;
}
