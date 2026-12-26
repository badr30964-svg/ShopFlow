import 'package:flutter/material.dart';

import '../../../app/router/app_routes.dart';
import '../../../core/network/api_exception.dart';
import '../../../core/utils/formatters.dart';
import '../../../shared/widgets/app_card.dart';
import '../../../shared/widgets/app_table.dart';
import '../../../shared/widgets/empty_state.dart';
import '../../../shared/widgets/error_banner.dart';
import '../../../shared/widgets/filter_field.dart';
import '../../../shared/widgets/loading_view.dart';
import '../../../shared/widgets/page_scaffold.dart';
import '../../../shared/widgets/status_badge.dart';
import '../data/product_service.dart';
import '../domain/product.dart';

class ProductsPage extends StatefulWidget {
  const ProductsPage({super.key, required this.service});

  final ProductService service;

  @override
  State<ProductsPage> createState() => _ProductsPageState();
}

class _ProductsPageState extends State<ProductsPage> {
  final _sku = TextEditingController();
  final _name = TextEditingController();
  final _sellingPrice = TextEditingController();
  final _costPrice = TextEditingController();
  final _minStock = TextEditingController(text: '0');
  final _categoryName = TextEditingController();

  List<Product> _products = const <Product>[];
  List<Category> _categories = const <Category>[];
  int? _categoryId;
  String _search = '';
  String? _error;
  bool _loading = true;

  @override
  void initState() {
    super.initState();
    _load();
  }

  @override
  void dispose() {
    _sku.dispose();
    _name.dispose();
    _sellingPrice.dispose();
    _costPrice.dispose();
    _minStock.dispose();
    _categoryName.dispose();
    super.dispose();
  }

  Future<void> _load() async {
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      final products = await widget.service.search(_search);
      final categories = await widget.service.categories();
      if (!mounted) {
        return;
      }
      setState(() {
        _products = products;
        _categories = categories;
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
    if (_sku.text.trim().isEmpty || _name.text.trim().isEmpty) {
      setState(() => _error = 'SKU and name are required');
      return;
    }
    try {
      await widget.service.createProduct(
        sku: _sku.text.trim(),
        name: _name.text.trim(),
        categoryId: _categoryId,
        sellingPrice: double.tryParse(_sellingPrice.text) ?? 0,
        costPrice: double.tryParse(_costPrice.text) ?? 0,
        minStockLevel: double.tryParse(_minStock.text) ?? 0,
      );
      _sku.clear();
      _name.clear();
      _sellingPrice.clear();
      _costPrice.clear();
      _minStock.text = '0';
      await _load();
    } on ApiException catch (error) {
      setState(() => _error = error.message);
    }
  }

  Future<void> _createCategory() async {
    if (_categoryName.text.trim().isEmpty) {
      return;
    }
    try {
      await widget.service.createCategory(_categoryName.text.trim());
      _categoryName.clear();
      await _load();
    } on ApiException catch (error) {
      setState(() => _error = error.message);
    }
  }

  Future<void> _toggle(Product product) async {
    try {
      await widget.service.setStatus(product.id, !product.active);
      await _load();
    } on ApiException catch (error) {
      setState(() => _error = error.message);
    }
  }

  @override
  Widget build(BuildContext context) {
    return PageScaffold(
      route: AppRoutes.products,
      title: 'Products',
      subtitle: 'Catalogue, prices and minimum stock levels.',
      actions: <Widget>[
        FilterField(
          hint: 'Search by name or SKU',
          onChanged: (String value) {
            _search = value;
            _load();
          },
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
            title: 'New product',
            child: Wrap(
              spacing: 12,
              runSpacing: 12,
              crossAxisAlignment: WrapCrossAlignment.end,
              children: <Widget>[
                _Field(label: 'SKU', controller: _sku, width: 150),
                _Field(label: 'Name', controller: _name, width: 220),
                SizedBox(
                  width: 180,
                  child: DropdownButtonFormField<int?>(
                    key: ValueKey<int?>(_categoryId),
                    initialValue: _categoryId,
                    decoration: const InputDecoration(labelText: 'Category'),
                    items: <DropdownMenuItem<int?>>[
                      const DropdownMenuItem<int?>(
                        value: null,
                        child: Text('No category'),
                      ),
                      ..._categories.map(
                        (Category category) => DropdownMenuItem<int?>(
                          value: category.id,
                          child: Text(category.name),
                        ),
                      ),
                    ],
                    onChanged: (int? value) =>
                        setState(() => _categoryId = value),
                  ),
                ),
                _Field(
                  label: 'Selling price',
                  controller: _sellingPrice,
                  width: 140,
                ),
                _Field(label: 'Cost price', controller: _costPrice, width: 140),
                _Field(
                  label: 'Minimum stock',
                  controller: _minStock,
                  width: 140,
                ),
                FilledButton(
                  onPressed: _create,
                  child: const Text('Create product'),
                ),
              ],
            ),
          ),
          const SizedBox(height: 16),
          AppCard(
            child: _loading
                ? const LoadingView()
                : _products.isEmpty
                ? const EmptyState()
                : AppTable(
                    columns: const <String>[
                      'SKU',
                      'PRODUCT',
                      'CATEGORY',
                      'SELLING',
                      'COST',
                      'MIN STOCK',
                      'STATUS',
                      '',
                    ],
                    rows: _products.map((Product product) {
                      return <Widget>[
                        Text(product.sku),
                        Text(product.name),
                        Text(product.categoryName ?? '-'),
                        Text(Formatters.money(product.sellingPrice)),
                        Text(Formatters.money(product.costPrice)),
                        Text(Formatters.quantity(product.minStockLevel)),
                        StatusBadge(
                          label: product.active ? 'Active' : 'Inactive',
                          positive: product.active,
                        ),
                        TextButton(
                          onPressed: () => _toggle(product),
                          child: Text(
                            product.active ? 'Deactivate' : 'Activate',
                          ),
                        ),
                      ];
                    }).toList(),
                  ),
          ),
          const SizedBox(height: 16),
          AppCard(
            title: 'Categories',
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: <Widget>[
                Wrap(
                  spacing: 12,
                  runSpacing: 12,
                  crossAxisAlignment: WrapCrossAlignment.end,
                  children: <Widget>[
                    _Field(
                      label: 'New category',
                      controller: _categoryName,
                      width: 240,
                    ),
                    FilledButton(
                      onPressed: _createCategory,
                      child: const Text('Add category'),
                    ),
                  ],
                ),
                const SizedBox(height: 16),
                Wrap(
                  spacing: 8,
                  runSpacing: 8,
                  children: _categories
                      .map(
                        (Category category) => Chip(
                          label: Text(category.name),
                          visualDensity: VisualDensity.compact,
                        ),
                      )
                      .toList(),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}

class _Field extends StatelessWidget {
  const _Field({
    required this.label,
    required this.controller,
    required this.width,
  });

  final String label;
  final TextEditingController controller;
  final double width;

  @override
  Widget build(BuildContext context) {
    return SizedBox(
      width: width,
      child: TextField(
        controller: controller,
        decoration: InputDecoration(labelText: label),
      ),
    );
  }
}
