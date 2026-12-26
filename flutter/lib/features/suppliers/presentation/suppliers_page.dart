import 'package:flutter/material.dart';

import '../../../app/router/app_routes.dart';
import '../../../core/network/api_exception.dart';
import '../../../shared/widgets/app_card.dart';
import '../../../shared/widgets/app_table.dart';
import '../../../shared/widgets/empty_state.dart';
import '../../../shared/widgets/error_banner.dart';
import '../../../shared/widgets/filter_field.dart';
import '../../../shared/widgets/loading_view.dart';
import '../../../shared/widgets/page_scaffold.dart';
import '../../../shared/widgets/status_badge.dart';
import '../data/supplier_service.dart';
import '../domain/supplier.dart';

class SuppliersPage extends StatefulWidget {
  const SuppliersPage({super.key, required this.service});

  final SupplierService service;

  @override
  State<SuppliersPage> createState() => _SuppliersPageState();
}

class _SuppliersPageState extends State<SuppliersPage> {
  final _name = TextEditingController();
  final _phone = TextEditingController();
  final _email = TextEditingController();
  final _address = TextEditingController();

  List<Supplier> _suppliers = const <Supplier>[];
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
    _name.dispose();
    _phone.dispose();
    _email.dispose();
    _address.dispose();
    super.dispose();
  }

  Future<void> _load() async {
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      final suppliers = await widget.service.search(_search);
      if (!mounted) {
        return;
      }
      setState(() {
        _suppliers = suppliers;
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
    if (_name.text.trim().isEmpty) {
      setState(() => _error = 'Supplier name is required');
      return;
    }
    try {
      await widget.service.create(
        name: _name.text.trim(),
        phone: _phone.text.trim(),
        email: _email.text.trim(),
        address: _address.text.trim(),
      );
      _name.clear();
      _phone.clear();
      _email.clear();
      _address.clear();
      await _load();
    } on ApiException catch (error) {
      setState(() => _error = error.message);
    }
  }

  @override
  Widget build(BuildContext context) {
    return PageScaffold(
      route: AppRoutes.suppliers,
      title: 'Suppliers',
      subtitle: 'Suppliers you buy stock from.',
      actions: <Widget>[
        FilterField(
          hint: 'Search suppliers',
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
            child: Wrap(
              spacing: 12,
              runSpacing: 12,
              crossAxisAlignment: WrapCrossAlignment.end,
              children: <Widget>[
                SizedBox(
                  width: 200,
                  child: TextField(
                    controller: _name,
                    decoration: const InputDecoration(labelText: 'Name'),
                  ),
                ),
                SizedBox(
                  width: 180,
                  child: TextField(
                    controller: _phone,
                    decoration: const InputDecoration(labelText: 'Phone'),
                  ),
                ),
                SizedBox(
                  width: 200,
                  child: TextField(
                    controller: _email,
                    decoration: const InputDecoration(labelText: 'Email'),
                  ),
                ),
                SizedBox(
                  width: 220,
                  child: TextField(
                    controller: _address,
                    decoration: const InputDecoration(labelText: 'Address'),
                  ),
                ),
                FilledButton(
                  onPressed: _create,
                  child: const Text('Add supplier'),
                ),
              ],
            ),
          ),
          const SizedBox(height: 16),
          AppCard(
            child: _loading
                ? const LoadingView()
                : _suppliers.isEmpty
                ? const EmptyState()
                : AppTable(
                    columns: const <String>[
                      'NAME',
                      'PHONE',
                      'EMAIL',
                      'ADDRESS',
                      'STATUS',
                    ],
                    rows: _suppliers.map((Supplier supplier) {
                      return <Widget>[
                        Text(supplier.name),
                        Text(supplier.phone),
                        Text(supplier.email),
                        Text(supplier.address),
                        StatusBadge(
                          label: supplier.active ? 'Active' : 'Inactive',
                          positive: supplier.active,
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
