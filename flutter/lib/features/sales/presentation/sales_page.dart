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
import '../data/sale_service.dart';
import '../domain/sale.dart';

class SalesPage extends StatefulWidget {
  const SalesPage({super.key, required this.service});

  final SaleService service;

  @override
  State<SalesPage> createState() => _SalesPageState();
}

class _SalesPageState extends State<SalesPage> {
  List<SaleSummary> _sales = const <SaleSummary>[];
  String? _status;
  String? _error;
  bool _loading = true;

  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      final sales = await widget.service.list(status: _status);
      if (!mounted) {
        return;
      }
      setState(() {
        _sales = sales;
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

  Future<void> _open(SaleSummary summary) async {
    try {
      final sale = await widget.service.get(summary.id);
      if (!mounted) {
        return;
      }
      await showDialog<void>(
        context: context,
        builder: (BuildContext context) => AlertDialog(
          title: Text(sale.invoiceNumber),
          content: SizedBox(
            width: 420,
            child: Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.start,
              children: <Widget>[
                Text('Status: ${sale.status}'),
                const SizedBox(height: 8),
                ...sale.lines.map(
                  (SaleLine line) => Text(
                    '${Formatters.quantity(line.quantity)} x ${line.productName} = ${Formatters.money(line.subtotal)}',
                  ),
                ),
                const Divider(),
                Text('Subtotal: ${Formatters.money(sale.subtotal)}'),
                Text('Discount: ${Formatters.money(sale.discountAmount)}'),
                Text('Tax: ${Formatters.money(sale.taxAmount)}'),
                Text(
                  'Total: ${Formatters.money(sale.totalAmount)}',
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
      route: AppRoutes.sales,
      title: 'Sales',
      subtitle: 'Completed, draft and cancelled sales.',
      actions: <Widget>[
        SizedBox(
          width: 200,
          child: DropdownButtonFormField<String?>(
            initialValue: _status,
            decoration: const InputDecoration(labelText: 'Status'),
            items: const <DropdownMenuItem<String?>>[
              DropdownMenuItem<String?>(
                value: null,
                child: Text('All statuses'),
              ),
              DropdownMenuItem<String?>(
                value: 'COMPLETED',
                child: Text('Completed'),
              ),
              DropdownMenuItem<String?>(value: 'DRAFT', child: Text('Draft')),
              DropdownMenuItem<String?>(
                value: 'CANCELLED',
                child: Text('Cancelled'),
              ),
            ],
            onChanged: (String? value) {
              setState(() => _status = value);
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
                : _sales.isEmpty
                ? const EmptyState()
                : AppTable(
                    columns: const <String>[
                      'INVOICE',
                      'CUSTOMER',
                      'CASHIER',
                      'TOTAL',
                      'STATUS',
                      'CREATED',
                      '',
                    ],
                    rows: _sales.map((SaleSummary sale) {
                      return <Widget>[
                        Text(sale.invoiceNumber),
                        Text(sale.customerName),
                        Text(sale.cashierName),
                        Text(Formatters.money(sale.totalAmount)),
                        StatusBadge(
                          label: sale.status,
                          positive: sale.status == 'COMPLETED',
                        ),
                        Text(Formatters.dateTime(sale.createdAt)),
                        TextButton(
                          onPressed: () => _open(sale),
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
