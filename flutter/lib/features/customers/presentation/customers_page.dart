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
import '../data/customer_service.dart';
import '../domain/customer.dart';

class CustomersPage extends StatefulWidget {
  const CustomersPage({super.key, required this.service});

  final CustomerService service;

  @override
  State<CustomersPage> createState() => _CustomersPageState();
}

class _CustomersPageState extends State<CustomersPage> {
  final _name = TextEditingController();
  final _phone = TextEditingController();
  final _email = TextEditingController();

  List<Customer> _customers = const <Customer>[];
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
    super.dispose();
  }

  Future<void> _load() async {
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      final customers = await widget.service.search(_search);
      if (!mounted) {
        return;
      }
      setState(() {
        _customers = customers;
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
      setState(() => _error = 'Full name is required');
      return;
    }
    try {
      await widget.service.create(
        fullName: _name.text.trim(),
        phone: _phone.text.trim(),
        email: _email.text.trim(),
      );
      _name.clear();
      _phone.clear();
      _email.clear();
      await _load();
    } on ApiException catch (error) {
      setState(() => _error = error.message);
    }
  }

  Future<void> _showAccount(Customer customer) async {
    try {
      final account = await widget.service.account(customer.id);
      if (!mounted) {
        return;
      }
      await showDialog<void>(
        context: context,
        builder: (BuildContext context) => AlertDialog(
          title: Text(customer.fullName),
          content: Column(
            mainAxisSize: MainAxisSize.min,
            crossAxisAlignment: CrossAxisAlignment.start,
            children: <Widget>[
              Text('Completed sales: ${account.completedSales}'),
              Text('Total sales: ${Formatters.money(account.totalSales)}'),
              Text('Total paid: ${Formatters.money(account.totalPaid)}'),
              Text(
                'Outstanding: ${Formatters.money(account.outstandingBalance)}',
                style: const TextStyle(fontWeight: FontWeight.w700),
              ),
            ],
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
      route: AppRoutes.customers,
      title: 'Customers',
      subtitle: 'Customer records, balances and payment history.',
      actions: <Widget>[
        FilterField(
          hint: 'Search by name or phone',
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
                  width: 220,
                  child: TextField(
                    controller: _name,
                    decoration: const InputDecoration(labelText: 'Full name'),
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
                  width: 220,
                  child: TextField(
                    controller: _email,
                    decoration: const InputDecoration(labelText: 'Email'),
                  ),
                ),
                FilledButton(
                  onPressed: _create,
                  child: const Text('Add customer'),
                ),
              ],
            ),
          ),
          const SizedBox(height: 16),
          AppCard(
            child: _loading
                ? const LoadingView()
                : _customers.isEmpty
                ? const EmptyState()
                : AppTable(
                    columns: const <String>[
                      'NAME',
                      'PHONE',
                      'EMAIL',
                      'STATUS',
                      '',
                    ],
                    rows: _customers.map((Customer customer) {
                      return <Widget>[
                        Text(customer.fullName),
                        Text(customer.phone),
                        Text(customer.email),
                        StatusBadge(
                          label: customer.active ? 'Active' : 'Inactive',
                          positive: customer.active,
                        ),
                        TextButton(
                          onPressed: () => _showAccount(customer),
                          child: const Text('Account'),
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
