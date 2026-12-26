import '../../../core/utils/json.dart';

class Product {
  const Product({
    required this.id,
    required this.sku,
    required this.name,
    required this.categoryId,
    required this.categoryName,
    required this.sellingPrice,
    required this.costPrice,
    required this.minStockLevel,
    required this.active,
  });

  factory Product.fromJson(Map<String, dynamic> json) {
    return Product(
      id: Json.integer(json, 'id'),
      sku: Json.text(json, 'sku'),
      name: Json.text(json, 'name'),
      categoryId: Json.optionalInt(Json.object(json, 'category'), 'id'),
      categoryName: Json.optionalText(Json.object(json, 'category'), 'name'),
      sellingPrice: Json.number(json, 'sellingPrice'),
      costPrice: Json.number(json, 'costPrice'),
      minStockLevel: Json.number(json, 'minStockLevel'),
      active: Json.flag(json, 'active'),
    );
  }

  final int id;
  final String sku;
  final String name;
  final int? categoryId;
  final String? categoryName;
  final double sellingPrice;
  final double costPrice;
  final double minStockLevel;
  final bool active;
}

class Category {
  const Category({required this.id, required this.name});

  factory Category.fromJson(Map<String, dynamic> json) {
    return Category(
      id: Json.integer(json, 'id'),
      name: Json.text(json, 'name'),
    );
  }

  final int id;
  final String name;
}
