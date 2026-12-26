import 'package:flutter/material.dart';

import '../../../app/router/app_routes.dart';
import '../../../core/network/api_exception.dart';
import '../../../core/utils/formatters.dart';
import '../../../shared/widgets/app_card.dart';
import '../../../shared/widgets/app_table.dart';
import '../../../shared/widgets/empty_state.dart';
import '../../../shared/widgets/error_banner.dart';
import '../../../shared/widgets/loading_view.dart';
import '../../../shared/widgets/page_scaffold.dart';
import '../../../shared/widgets/status_badge.dart';
import '../../products/data/product_service.dart';
import '../../products/domain/product.dart';
import '../data/inventory_service.dart';
import '../domain/inventory_models.dart';

class InventoryPage extends StatefulWidget {
  const InventoryPage({
    super.key,
    required this.inventoryService,
    required this.productService,
  });

  final InventoryService inventoryService;
  final ProductService productService;

  @override
  State<InventoryPage> createState() => _InventoryPageState();
}

class _InventoryPageState extends State<InventoryPage> {
  final _quantity = TextEditingController();
  final _reason = TextEditingController();

  List<Warehouse> _warehouses = const <Warehouse>[];
  List<StockBalance> _balances = const <StockBalance>[];
  List<LowStockItem> _lowStock = const <LowStockItem>[];
  List<Product> _products = const <Product>[];
  int? _warehouseId;
  int? _productId;
  String _movementType = 'Stock in';
  String? _error;
  bool _loading = true;

  @override
  void initState() {
    super.initState();
    _load();
  }

  @override
  void dispose() {
    _quantity.dispose();
    _reason.dispose();
    super.dispose();
  }

  Future<void> _load() async {
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      final warehouses = await widget.inventoryService.warehouses();
      final products = await widget.productService.search('');
      final selected =
          _warehouseId ?? (warehouses.isEmpty ? null : warehouses.first.id);
      final balances = selected == null
          ? const <StockBalance>[]
          : await widget.inventoryService.balances(selected);
      final lowStock = selected == null
          ? const <LowStockItem>[]
          : await widget.inventoryService.lowStock(selected);
      if (!mounted) {
        return;
      }
      setState(() {
        _warehouses = warehouses;
        _products = products;
        _lowStock = lowStock;
        _warehouseId = selected;
        _balances = balances;
        _loading = false;
      });
    } on ApiException catch (error) {
      if (!mounted) {
        return;
      }
      setState(() {
        _error = error.message;
        _loading = false;
      });
    }
  }

  Future<void> _record() async {
    final productId = _productId;
    final warehouseId = _warehouseId;
    final quantity = double.tryParse(_quantity.text);
    if (productId == null || warehouseId == null || quantity == null) {
      setState(() => _error = 'Pick a product, a warehouse and a quantity');
      return;
    }
    final signed = _movementType == 'Stock in' ? quantity : -quantity;
    try {
      await widget.inventoryService.recordMovement(
        productId: productId,
        warehouseId: warehouseId,
        quantity: signed,
        reason: _reason.text.trim(),
      );
      _quantity.clear();
      _reason.clear();
      await _load();
    } on ApiException catch (error) {
      setState(() => _error = error.message);
    }
  }

  @override
  Widget build(BuildContext context) {
    return PageScaffold(
      route: AppRoutes.inventory,
      title: 'Inventory',
      subtitle: 'Stock by warehouse, movements and low-stock alerts.',
      actions: <Widget>[
        SizedBox(
          width: 220,
          child: DropdownButtonFormField<int>(
            key: ValueKey<int?>(_warehouseId),
            initialValue: _warehouseId,
            decoration: const InputDecoration(labelText: 'Warehouse'),
            items: _warehouses
                .map(
                  (Warehouse warehouse) => DropdownMenuItem<int>(
                    value: warehouse.id,
                    child: Text(warehouse.name),
                  ),
                )
                .toList(),
            onChanged: (int? value) {
              if (value == null) {
                return;
              }
              setState(() => _warehouseId = value);
              _load();
            },
          ),
        ),
      ],
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: <Widget>[
          if (_error != null) ...<Widget>[
            ErrorBanner(message: _error!),
            const SizedBox(height: 16),
          ],
          AppCard(
            child: _loading
                ? const LoadingView()
                : _balances.isEmpty
                ? const EmptyState()
                : AppTable(
                    columns: const <String>[
                      'SKU',
                      'PRODUCT',
                      'WAREHOUSE',
                      'QUANTITY',
                      'MINIMUM',
                      'STATE',
                    ],
                    rows: _balances.map((StockBalance balance) {
                      return <Widget>[
                        Text(balance.sku),
                        Text(balance.productName),
                        Text(balance.warehouseName),
                        Text(Formatters.quantity(balance.quantity)),
                        Text(Formatters.quantity(balance.minStockLevel)),
                        StatusBadge(
                          label: balance.lowStock ? 'Low' : 'OK',
                          positive: !balance.lowStock,
                        ),
                      ];
                    }).toList(),
                  ),
          ),
          const SizedBox(height: 16),
          AppCard(
            title: 'Record stock movement',
            child: Wrap(
              spacing: 12,
              runSpacing: 12,
              crossAxisAlignment: WrapCrossAlignment.end,
              children: <Widget>[
                SizedBox(
                  width: 220,
                  child: DropdownButtonFormField<int>(
                    key: ValueKey<int?>(_productId),
                    initialValue: _productId,
                    decoration: const InputDecoration(labelText: 'Product'),
                    items: _products
                        .map(
                          (Product product) => DropdownMenuItem<int>(
                            value: product.id,
                            child: Text(product.name),
                          ),
                        )
                        .toList(),
                    onChanged: (int? value) =>
                        setState(() => _productId = value),
                  ),
                ),
                SizedBox(
                  width: 160,
                  child: DropdownButtonFormField<String>(
                    initialValue: _movementType,
                    decoration: const InputDecoration(labelText: 'Type'),
                    items: const <DropdownMenuItem<String>>[
                      DropdownMenuItem<String>(
                        value: 'Stock in',
                        child: Text('Stock in'),
                      ),
                      DropdownMenuItem<String>(
                        value: 'Stock out',
                        child: Text('Stock out'),
                      ),
                    ],
                    onChanged: (String? value) {
                      if (value == null) {
                        return;
                      }
                      setState(() => _movementType = value);
                    },
                  ),
                ),
                SizedBox(
                  width: 140,
                  child: TextField(
                    controller: _quantity,
                    decoration: const InputDecoration(labelText: 'Quantity'),
                  ),
                ),
                SizedBox(
                  width: 220,
                  child: TextField(
                    controller: _reason,
                    decoration: const InputDecoration(labelText: 'Reason'),
                  ),
                ),
                FilledButton(onPressed: _record, child: const Text('Record')),
              ],
            ),
          ),
          const SizedBox(height: 16),
          AppCard(
            title: 'Low stock',
            child: _lowStock.isEmpty
                ? const EmptyState(
                    message: 'Every product is above its minimum.',
                  )
                : AppTable(
                    columns: const <String>[
                      'SKU',
                      'PRODUCT',
                      'ON HAND',
                      'MINIMUM',
                    ],
                    rows: _lowStock.map((LowStockItem item) {
                      return <Widget>[
                        Text(item.sku),
                        Text(item.productName),
                        Text(Formatters.quantity(item.quantity)),
                        Text(Formatters.quantity(item.minStockLevel)),
                      ];
                    }).toList(),
                  ),
          ),
        ],
      ),
    );
  }
}
