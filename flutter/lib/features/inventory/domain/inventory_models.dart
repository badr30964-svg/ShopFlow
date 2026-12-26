import '../../../core/utils/json.dart';

class Warehouse {
  const Warehouse({required this.id, required this.name});

  factory Warehouse.fromJson(Map<String, dynamic> json) {
    return Warehouse(
      id: Json.integer(json, 'id'),
      name: Json.text(json, 'name'),
    );
  }

  final int id;
  final String name;
}

class StockBalance {
  const StockBalance({
    required this.productId,
    required this.sku,
    required this.productName,
    required this.warehouseName,
    required this.quantity,
    required this.minStockLevel,
    required this.lowStock,
  });

  factory StockBalance.fromJson(Map<String, dynamic> json) {
    return StockBalance(
      productId: Json.integer(json, 'productId'),
      sku: Json.text(json, 'sku'),
      productName: Json.text(json, 'productName'),
      warehouseName: Json.text(json, 'warehouseName'),
      quantity: Json.number(json, 'quantity'),
      minStockLevel: Json.number(json, 'minStockLevel'),
      lowStock: json['lowStock'] == true,
    );
  }

  final int productId;
  final String sku;
  final String productName;
  final String warehouseName;
  final double quantity;
  final double minStockLevel;
  final bool lowStock;
}

class LowStockItem {
  const LowStockItem({
    required this.sku,
    required this.productName,
    required this.quantity,
    required this.minStockLevel,
  });

  factory LowStockItem.fromJson(Map<String, dynamic> json) {
    return LowStockItem(
      sku: Json.text(json, 'sku'),
      productName: Json.text(json, 'productName'),
      quantity: Json.number(json, 'quantity'),
      minStockLevel: Json.number(json, 'minStockLevel'),
    );
  }

  final String sku;
  final String productName;
  final double quantity;
  final double minStockLevel;
}
