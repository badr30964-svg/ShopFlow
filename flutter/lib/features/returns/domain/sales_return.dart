import '../../../core/utils/json.dart';

class SalesReturnLine {
  const SalesReturnLine({
    required this.productName,
    required this.quantity,
    required this.unitPrice,
  });

  factory SalesReturnLine.fromJson(Map<String, dynamic> json) {
    return SalesReturnLine(
      productName: Json.text(json, 'productName'),
      quantity: Json.number(json, 'quantity'),
      unitPrice: Json.number(json, 'unitPrice'),
    );
  }

  final String productName;
  final double quantity;
  final double unitPrice;
}

class SalesReturn {
  const SalesReturn({
    required this.id,
    required this.returnNumber,
    required this.invoiceNumber,
    required this.status,
    required this.reason,
    required this.refundAmount,
    required this.createdAt,
    required this.lines,
  });

  factory SalesReturn.fromJson(Map<String, dynamic> json) {
    return SalesReturn(
      id: Json.integer(json, 'id'),
      returnNumber: Json.text(json, 'returnNumber'),
      invoiceNumber: Json.text(json, 'invoiceNumber'),
      status: Json.text(json, 'status'),
      reason: Json.text(json, 'reason'),
      refundAmount: Json.number(json, 'refundAmount'),
      createdAt: Json.text(json, 'createdAt'),
      lines: Json.listAt(json, 'items').map(SalesReturnLine.fromJson).toList(),
    );
  }

  final int id;
  final String returnNumber;
  final String invoiceNumber;
  final String status;
  final String reason;
  final double refundAmount;
  final String createdAt;
  final List<SalesReturnLine> lines;
}
