import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../../../app/router/app_routes.dart';
import '../../../core/network/api_exception.dart';
import '../../../core/utils/formatters.dart';
import '../../../shared/widgets/app_card.dart';
import '../../../shared/widgets/empty_state.dart';
import '../../../shared/widgets/error_banner.dart';
import '../../../shared/widgets/filter_field.dart';
import '../../../shared/widgets/loading_view.dart';
import '../../../shared/widgets/page_scaffold.dart';
import '../../connectivity/data/offline_queue.dart';
import '../../connectivity/presentation/connectivity_controller.dart';
import '../../customers/data/customer_service.dart';
import '../../customers/domain/customer.dart';
import '../../inventory/data/inventory_service.dart';
import '../../inventory/domain/inventory_models.dart';
import '../../products/data/product_service.dart';
import '../../products/domain/product.dart';
import '../data/sale_service.dart';
import '../domain/sale.dart';

class PosPage extends StatefulWidget {
  const PosPage({
    super.key,
    required this.productService,
    required this.inventoryService,
    required this.customerService,
    required this.saleService,
    required this.offlineQueue,
    required this.connectivity,
  });

  final ProductService productService;
  final InventoryService inventoryService;
  final CustomerService customerService;
  final SaleService saleService;
  final OfflineQueue offlineQueue;
  final ConnectivityController connectivity;

  @override
  State<PosPage> createState() => _PosPageState();
}

class _PosPageState extends State<PosPage> {
  final List<CartLine> _cart = <CartLine>[];
  final _amount = TextEditingController();

  List<Product> _products = const <Product>[];
  List<Warehouse> _warehouses = const <Warehouse>[];
  List<Customer> _customers = const <Customer>[];
  int? _warehouseId;
  int? _customerId;
  String _method = 'CASH';
  Sale? _sale;
  Receipt? _receipt;
  String _search = '';
  String? _error;
  bool _loading = true;
  bool _busy = false;

  @override
  void initState() {
    super.initState();
    _load();
  }

  @override
  void dispose() {
    _amount.dispose();
    super.dispose();
  }

  Future<void> _load() async {
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      final products = await widget.productService.search(_search);
      final warehouses = await widget.inventoryService.warehouses();
      final customers = await widget.customerService.search('');
      if (!mounted) {
        return;
      }
      setState(() {
        _products = products;
        _warehouses = warehouses;
        _customers = customers;
        _warehouseId =
            _warehouseId ?? (warehouses.isEmpty ? null : warehouses.first.id);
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

  void _add(Product product) {
    setState(() {
      final index = _cart.indexWhere(
        (CartLine line) => line.productId == product.id,
      );
      if (index >= 0) {
        _cart[index].quantity += 1;
        return;
      }
      _cart.add(
        CartLine(
          productId: product.id,
          name: product.name,
          price: product.sellingPrice,
        ),
      );
    });
  }

  double get _total =>
      _cart.fold<double>(0, (double sum, CartLine line) => sum + line.subtotal);

  Future<void> _charge() async {
    final warehouseId = _warehouseId;
    if (warehouseId == null || _cart.isEmpty) {
      setState(() => _error = 'Add at least one product to the cart');
      return;
    }
    setState(() {
      _busy = true;
      _error = null;
    });
    try {
      final created = await widget.saleService.create(
        warehouseId: warehouseId,
        customerId: _customerId,
        lines: _cart,
      );
      final confirmed = await widget.saleService.confirm(created.id);
      if (!mounted) {
        return;
      }
      setState(() {
        _sale = confirmed;
        _amount.text = confirmed.totalAmount.toStringAsFixed(2);
        _busy = false;
      });
    } on ApiException catch (error) {
      final offline = error.statusCode == null;
      if (offline) {
        await widget.offlineQueue.enqueue(
          QueuedSale(
            warehouseId: warehouseId,
            customerId: _customerId,
            total: _total,
            items: _cart
                .map(
                  (CartLine line) => <String, dynamic>{
                    'productId': line.productId,
                    'quantity': line.quantity,
                  },
                )
                .toList(),
          ),
        );
        await widget.connectivity.markOffline();
      }
      if (!mounted) {
        return;
      }
      setState(() {
        if (offline) {
          _cart.clear();
        }
        _error = offline
            ? 'No connection. The sale is saved and will sync when the server is reachable.'
            : error.message;
        _busy = false;
      });
    }
  }

  Future<void> _takePayment() async {
    final sale = _sale;
    final amount = double.tryParse(_amount.text);
    if (sale == null || amount == null) {
      setState(() => _error = 'Enter the amount taken');
      return;
    }
    setState(() {
      _busy = true;
      _error = null;
    });
    try {
      await widget.saleService.addPayment(sale.id, amount, method: _method);
      final receipt = await widget.saleService.receipt(sale.id);
      if (!mounted) {
        return;
      }
      setState(() {
        _receipt = receipt;
        _busy = false;
      });
    } on ApiException catch (error) {
      if (!mounted) {
        return;
      }
      setState(() {
        _error = error.message;
        _busy = false;
      });
    }
  }

  void _newSale() {
    setState(() {
      _cart.clear();
      _sale = null;
      _receipt = null;
      _amount.clear();
      _customerId = null;
    });
  }

  @override
  Widget build(BuildContext context) {
    final online = context.watch<ConnectivityController>().online;
    final queuedOffline = _error != null && _error!.startsWith('No connection');
    final banner = queuedOffline && online ? null : _error;
    return PageScaffold(
      route: AppRoutes.pos,
      title: 'Point of sale',
      subtitle: 'Build a sale, charge the customer and print the receipt.',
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
            onChanged: (int? value) => setState(() => _warehouseId = value),
          ),
        ),
      ],
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: <Widget>[
          if (banner != null) ...<Widget>[
            ErrorBanner(message: banner),
            const SizedBox(height: 16),
          ],
          LayoutBuilder(
            builder: (BuildContext context, BoxConstraints constraints) {
              final wide = constraints.maxWidth >= 900;
              final catalogue = AppCard(
                child: _loading
                    ? const LoadingView()
                    : Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: <Widget>[
                          FilterField(
                            hint: 'Search products',
                            onChanged: (String value) {
                              _search = value;
                              _load();
                            },
                          ),
                          const SizedBox(height: 12),
                          if (_products.isEmpty)
                            const EmptyState()
                          else
                            ..._products.map(
                              (Product product) => ListTile(
                                contentPadding: EdgeInsets.zero,
                                title: Text(product.name),
                                subtitle: Text(
                                  '${product.sku} - ${Formatters.money(product.sellingPrice)}',
                                ),
                                trailing: OutlinedButton(
                                  onPressed: () => _add(product),
                                  child: const Text('Add'),
                                ),
                              ),
                            ),
                        ],
                      ),
              );
              final cart = AppCard(
                title: 'Cart',
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: <Widget>[
                    if (_cart.isEmpty)
                      const EmptyState(message: 'The cart is empty.')
                    else
                      ..._cart.map(
                        (CartLine line) => Padding(
                          padding: const EdgeInsets.symmetric(vertical: 6),
                          child: Row(
                            children: <Widget>[
                              Expanded(
                                child: Column(
                                  crossAxisAlignment: CrossAxisAlignment.start,
                                  children: <Widget>[
                                    Text(
                                      line.name,
                                      style: const TextStyle(
                                        fontWeight: FontWeight.w600,
                                      ),
                                    ),
                                    Text(
                                      Formatters.money(line.price),
                                      style: const TextStyle(
                                        fontSize: 12,
                                        color: Colors.blueGrey,
                                      ),
                                    ),
                                  ],
                                ),
                              ),
                              SizedBox(
                                width: 70,
                                child: TextFormField(
                                  initialValue: line.quantity.toString(),
                                  decoration: const InputDecoration(
                                    labelText: 'Qty',
                                  ),
                                  onChanged: (String value) {
                                    final parsed = int.tryParse(value);
                                    if (parsed == null || parsed < 1) {
                                      return;
                                    }
                                    setState(() => line.quantity = parsed);
                                  },
                                ),
                              ),
                              IconButton(
                                onPressed: () =>
                                    setState(() => _cart.remove(line)),
                                icon: const Icon(Icons.close, size: 18),
                              ),
                            ],
                          ),
                        ),
                      ),
                    const Divider(),
                    SizedBox(
                      width: double.infinity,
                      child: DropdownButtonFormField<int?>(
                        key: ValueKey<int?>(_customerId),
                        initialValue: _customerId,
                        decoration: const InputDecoration(
                          labelText: 'Customer',
                        ),
                        items: <DropdownMenuItem<int?>>[
                          const DropdownMenuItem<int?>(
                            value: null,
                            child: Text('Walk-in customer'),
                          ),
                          ..._customers.map(
                            (Customer customer) => DropdownMenuItem<int?>(
                              value: customer.id,
                              child: Text(customer.fullName),
                            ),
                          ),
                        ],
                        onChanged: (int? value) =>
                            setState(() => _customerId = value),
                      ),
                    ),
                    const SizedBox(height: 12),
                    Row(
                      children: <Widget>[
                        const Text(
                          'Total',
                          style: TextStyle(fontWeight: FontWeight.w700),
                        ),
                        const Spacer(),
                        Text(
                          Formatters.money(_total),
                          style: const TextStyle(
                            fontSize: 18,
                            fontWeight: FontWeight.w800,
                          ),
                        ),
                      ],
                    ),
                    const SizedBox(height: 12),
                    if (_receipt == null)
                      Row(
                        children: <Widget>[
                          FilledButton(
                            onPressed: _busy || _cart.isEmpty ? null : _charge,
                            child: const Text('Charge'),
                          ),
                          const SizedBox(width: 8),
                          OutlinedButton(
                            onPressed: _newSale,
                            child: const Text('Clear'),
                          ),
                        ],
                      ),
                    if (_sale != null && _receipt == null) ...<Widget>[
                      const SizedBox(height: 16),
                      Text(
                        'Payment for ${_sale!.invoiceNumber}',
                        style: const TextStyle(
                          fontSize: 16,
                          fontWeight: FontWeight.w700,
                        ),
                      ),
                      const SizedBox(height: 8),
                      Row(
                        children: <Widget>[
                          Expanded(
                            child: TextField(
                              controller: _amount,
                              decoration: const InputDecoration(
                                labelText: 'Amount',
                              ),
                            ),
                          ),
                          const SizedBox(width: 8),
                          SizedBox(
                            width: 150,
                            child: DropdownButtonFormField<String>(
                              initialValue: _method,
                              decoration: const InputDecoration(
                                labelText: 'Method',
                              ),
                              items: const <DropdownMenuItem<String>>[
                                DropdownMenuItem<String>(
                                  value: 'CASH',
                                  child: Text('Cash'),
                                ),
                                DropdownMenuItem<String>(
                                  value: 'CARD',
                                  child: Text('Card'),
                                ),
                                DropdownMenuItem<String>(
                                  value: 'WALLET',
                                  child: Text('Wallet'),
                                ),
                              ],
                              onChanged: (String? value) {
                                if (value == null) {
                                  return;
                                }
                                setState(() => _method = value);
                              },
                            ),
                          ),
                          const SizedBox(width: 8),
                          FilledButton(
                            onPressed: _busy ? null : _takePayment,
                            child: const Text('Take payment'),
                          ),
                        ],
                      ),
                    ],
                    if (_receipt != null) ...<Widget>[
                      const SizedBox(height: 16),
                      Text(
                        'Receipt',
                        style: Theme.of(context).textTheme.titleMedium
                            ?.copyWith(fontWeight: FontWeight.w700),
                      ),
                      const SizedBox(height: 8),
                      Text(_receipt!.storeName),
                      Text(_receipt!.invoiceNumber),
                      Text('Cashier: ${_receipt!.cashierName}'),
                      Text('Customer: ${_receipt!.customerName}'),
                      const SizedBox(height: 6),
                      ..._receipt!.lines.map(
                        (SaleLine line) => Text(
                          '${Formatters.quantity(line.quantity)} x ${line.productName} = ${Formatters.money(line.subtotal)}',
                        ),
                      ),
                      const SizedBox(height: 6),
                      Text('Subtotal: ${Formatters.money(_receipt!.subtotal)}'),
                      Text(
                        'Discount: ${Formatters.money(_receipt!.discountAmount)}',
                      ),
                      Text('Tax: ${Formatters.money(_receipt!.taxAmount)}'),
                      Text(
                        'Total: ${Formatters.money(_receipt!.totalAmount)}',
                        style: const TextStyle(fontWeight: FontWeight.w700),
                      ),
                      const SizedBox(height: 12),
                      OutlinedButton(
                        onPressed: _newSale,
                        child: const Text('New sale'),
                      ),
                    ],
                  ],
                ),
              );
              if (!wide) {
                return Column(
                  children: <Widget>[
                    catalogue,
                    const SizedBox(height: 16),
                    cart,
                  ],
                );
              }
              return Row(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: <Widget>[
                  Expanded(flex: 3, child: catalogue),
                  const SizedBox(width: 16),
                  Expanded(flex: 2, child: cart),
                ],
              );
            },
          ),
        ],
      ),
    );
  }
}
