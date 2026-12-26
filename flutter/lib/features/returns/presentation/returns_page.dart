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
import '../../sales/data/sale_service.dart';
import '../data/return_service.dart';
import '../domain/sales_return.dart';

class ReturnsPage extends StatefulWidget {
  const ReturnsPage({
    super.key,
    required this.returnService,
    required this.saleService,
  });

  final ReturnService returnService;
  final SaleService saleService;

  @override
  State<ReturnsPage> createState() => _ReturnsPageState();
}

class _ReturnsPageState extends State<ReturnsPage> {
  final _saleId = TextEditingController();
  final _saleItemId = TextEditingController();
  final _quantity = TextEditingController(text: '1');
  final _reason = TextEditingController();

  List<SalesReturn> _returns = const <SalesReturn>[];
  String? _error;
  bool _loading = true;

  @override
  void initState() {
    super.initState();
    _load();
  }

  @override
  void dispose() {
    _saleId.dispose();
    _saleItemId.dispose();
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
      final returns = await widget.returnService.list();
      if (!mounted) {
        return;
      }
      setState(() {
        _returns = returns;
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

  Future<void> _loadSale() async {
    final saleId = int.tryParse(_saleId.text);
    if (saleId == null) {
      setState(() => _error = 'Enter a sale id');
      return;
    }
    try {
      final sale = await widget.saleService.get(saleId);
      if (!mounted) {
        return;
      }
      setState(() {
        if (sale.lines.isNotEmpty) {
          _saleItemId.text = sale.lines.first.id.toString();
        }
        _error = null;
      });
    } on ApiException catch (error) {
      setState(() => _error = error.message);
    }
  }

  Future<void> _request() async {
    final saleId = int.tryParse(_saleId.text);
    final saleItemId = int.tryParse(_saleItemId.text);
    final quantity = double.tryParse(_quantity.text);
    if (saleId == null || saleItemId == null || quantity == null) {
      setState(() => _error = 'Fill the sale, line and quantity');
      return;
    }
    try {
      await widget.returnService.createForSale(
        saleId: saleId,
        saleItemId: saleItemId,
        quantity: quantity,
        reason: _reason.text.trim(),
      );
      _reason.clear();
      await _load();
    } on ApiException catch (error) {
      setState(() => _error = error.message);
    }
  }

  Future<void> _act(SalesReturn item, String action) async {
    try {
      switch (action) {
        case 'approve':
          await widget.returnService.approve(item.id);
        case 'complete':
          await widget.returnService.complete(item.id);
        case 'reject':
          await widget.returnService.reject(item.id, 'Rejected at the counter');
      }
      await _load();
    } on ApiException catch (error) {
      setState(() => _error = error.message);
    }
  }

  @override
  Widget build(BuildContext context) {
    return PageScaffold(
      route: AppRoutes.returns,
      title: 'Returns',
      subtitle: 'Sales returns, approvals and refunds.',
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: <Widget>[
          if (_error != null) ...<Widget>[
            ErrorBanner(message: _error!),
            const SizedBox(height: 16),
          ],
          AppCard(
            title: 'New return',
            child: Wrap(
              spacing: 12,
              runSpacing: 12,
              crossAxisAlignment: WrapCrossAlignment.end,
              children: <Widget>[
                SizedBox(
                  width: 140,
                  child: TextField(
                    controller: _saleId,
                    decoration: const InputDecoration(labelText: 'Sale id'),
                  ),
                ),
                OutlinedButton(
                  onPressed: _loadSale,
                  child: const Text('Load sale'),
                ),
                SizedBox(
                  width: 160,
                  child: TextField(
                    controller: _saleItemId,
                    decoration: const InputDecoration(
                      labelText: 'Sale line id',
                    ),
                  ),
                ),
                SizedBox(
                  width: 120,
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
                FilledButton(
                  onPressed: _request,
                  child: const Text('Request return'),
                ),
              ],
            ),
          ),
          const SizedBox(height: 16),
          AppCard(
            child: _loading
                ? const LoadingView()
                : _returns.isEmpty
                ? const EmptyState()
                : AppTable(
                    columns: const <String>[
                      'RETURN',
                      'INVOICE',
                      'REASON',
                      'REFUND',
                      'STATUS',
                      'CREATED',
                      '',
                    ],
                    rows: _returns.map((SalesReturn item) {
                      return <Widget>[
                        Text(item.returnNumber),
                        Text(item.invoiceNumber),
                        Text(item.reason),
                        Text(Formatters.money(item.refundAmount)),
                        StatusBadge(
                          label: item.status,
                          positive: item.status == 'COMPLETED',
                        ),
                        Text(Formatters.dateTime(item.createdAt)),
                        Wrap(
                          spacing: 4,
                          children: <Widget>[
                            TextButton(
                              onPressed: () => _act(item, 'approve'),
                              child: const Text('Approve'),
                            ),
                            TextButton(
                              onPressed: () => _act(item, 'complete'),
                              child: const Text('Complete'),
                            ),
                            TextButton(
                              onPressed: () => _act(item, 'reject'),
                              child: const Text('Reject'),
                            ),
                          ],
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
