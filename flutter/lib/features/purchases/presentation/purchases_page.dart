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
import '../../inventory/data/inventory_service.dart';
import '../../inventory/domain/inventory_models.dart';
import '../../products/data/product_service.dart';
import '../../products/domain/product.dart';
import '../../suppliers/data/supplier_service.dart';
import '../../suppliers/domain/supplier.dart';
import '../data/purchase_service.dart';
import '../domain/purchase.dart';

class PurchasesPage extends StatefulWidget {
  const PurchasesPage({
    super.key,
    required this.purchaseService,
    required this.supplierService,
    required this.inventoryService,
    required this.productService,
  });

  final PurchaseService purchaseService;
  final SupplierService supplierService;
  final InventoryService inventoryService;
  final ProductService productService;

  @override
  State<PurchasesPage> createState() => _PurchasesPageState();
}

class _PurchasesPageState extends State<PurchasesPage> {
  final _quantity = TextEditingController();
  final _unitCost = TextEditingController();

  List<PurchaseSummary> _purchases = const <PurchaseSummary>[];
  List<Supplier> _suppliers = const <Supplier>[];
  List<Warehouse> _warehouses = const <Warehouse>[];
  List<Product> _products = const <Product>[];
  int? _supplierId;
  int? _warehouseId;
  int? _productId;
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
    _unitCost.dispose();
    super.dispose();
  }

  Future<void> _load() async {
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      final purchases = await widget.purchaseService.list();
      final suppliers = await widget.supplierService.search('');
      final warehouses = await widget.inventoryService.warehouses();
      final products = await widget.productService.search('');
      if (!mounted) {
        return;
      }
      setState(() {
        _purchases = purchases;
        _suppliers = suppliers;
        _warehouses = warehouses;
        _products = products;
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

  Future<void> _create() async {
    final supplierId = _supplierId;
    final warehouseId = _warehouseId;
    final productId = _productId;
    final quantity = double.tryParse(_quantity.text);
    final unitCost = double.tryParse(_unitCost.text);
    if (supplierId == null ||
        warehouseId == null ||
        productId == null ||
        quantity == null ||
        unitCost == null) {
      setState(
        () =>
            _error = 'Fill the supplier, warehouse, product, quantity and cost',
      );
      return;
    }
    try {
      await widget.purchaseService.create(
        supplierId: supplierId,
        warehouseId: warehouseId,
        productId: productId,
        quantity: quantity,
        unitCost: unitCost,
      );
      _quantity.clear();
      _unitCost.clear();
      await _load();
    } on ApiException catch (error) {
      setState(() => _error = error.message);
    }
  }

  Future<void> _open(PurchaseSummary summary) async {
    try {
      final purchase = await widget.purchaseService.get(summary.id);
      if (!mounted) {
        return;
      }
      await showDialog<void>(
        context: context,
        builder: (BuildContext context) => AlertDialog(
          title: Text(purchase.invoiceNumber),
          content: SizedBox(
            width: 420,
            child: Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.start,
              children: <Widget>[
                Text('Supplier: ${purchase.supplierName}'),
                Text('Status: ${purchase.status}'),
                const Divider(),
                ...purchase.items.map(
                  (PurchaseItem item) => Text(
                    '${Formatters.quantity(item.orderedQuantity)} x ${item.productName} at ${Formatters.money(item.unitCost)} = ${Formatters.money(item.subtotal)}',
                  ),
                ),
                const Divider(),
                Text(
                  'Total: ${Formatters.money(purchase.totalAmount)}',
                  style: const TextStyle(fontWeight: FontWeight.w700),
                ),
              ],
            ),
          ),
          actions: <Widget>[
            TextButton(
              onPressed: () => Navigator.of(context).pop(),
              child: const Text('Close'),
            ),
          ],
        ),
      );
    } on ApiException catch (error) {
      setState(() => _error = error.message);
    }
  }

  @override
  Widget build(BuildContext context) {
    return PageScaffold(
      route: AppRoutes.purchases,
      title: 'Purchasing',
      subtitle: 'Purchase orders and goods receipts.',
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: <Widget>[
          if (_error != null) ...<Widget>[
            ErrorBanner(message: _error!),
            const SizedBox(height: 16),
          ],
          AppCard(
            title: 'New purchase order',
            child: Wrap(
              spacing: 12,
              runSpacing: 12,
              crossAxisAlignment: WrapCrossAlignment.end,
              children: <Widget>[
                SizedBox(
                  width: 200,
                  child: DropdownButtonFormField<int>(
                    key: ValueKey<int?>(_supplierId),
                    initialValue: _supplierId,
                    decoration: const InputDecoration(labelText: 'Supplier'),
                    items: _suppliers
                        .map(
                          (Supplier supplier) => DropdownMenuItem<int>(
                            value: supplier.id,
                            child: Text(supplier.name),
                          ),
                        )
                        .toList(),
                    onChanged: (int? value) =>
                        setState(() => _supplierId = value),
                  ),
                ),
                SizedBox(
                  width: 200,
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
                    onChanged: (int? value) =>
                        setState(() => _warehouseId = value),
                  ),
                ),
                SizedBox(
                  width: 200,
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
                  width: 140,
                  child: TextField(
                    controller: _quantity,
                    decoration: const InputDecoration(labelText: 'Quantity'),
                  ),
                ),
                SizedBox(
                  width: 140,
                  child: TextField(
                    controller: _unitCost,
                    decoration: const InputDecoration(labelText: 'Unit cost'),
                  ),
                ),
                FilledButton(
                  onPressed: _create,
                  child: const Text('Create order'),
                ),
              ],
            ),
          ),
          const SizedBox(height: 16),
          AppCard(
            child: _loading
                ? const LoadingView()
                : _purchases.isEmpty
                ? const EmptyState()
                : AppTable(
                    columns: const <String>[
                      'INVOICE',
                      'SUPPLIER',
                      'WAREHOUSE',
                      'TOTAL',
                      'CREATED',
                      '',
                    ],
                    rows: _purchases.map((PurchaseSummary purchase) {
                      return <Widget>[
                        Text(purchase.invoiceNumber),
                        Text(purchase.supplierName),
                        Text(purchase.warehouseName),
                        Text(Formatters.money(purchase.totalAmount)),
                        Text(Formatters.dateTime(purchase.createdAt)),
                        TextButton(
                          onPressed: () => _open(purchase),
                          child: const Text('View'),
                        ),
                      ];
                    }).toList(),
                  ),
          ),
        ],
      ),
    );
  }
}
