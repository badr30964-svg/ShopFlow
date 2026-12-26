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
import '../../../shared/widgets/stat_tile.dart';
import '../data/report_service.dart';
import '../domain/report_models.dart';

class ReportsPage extends StatefulWidget {
  const ReportsPage({super.key, required this.service});

  final ReportService service;

  @override
  State<ReportsPage> createState() => _ReportsPageState();
}

class _ReportsPageState extends State<ReportsPage> {
  DateTime? _from;
  DateTime? _to;
  SalesSummary? _summary;
  List<SalesByDay> _byDay = const <SalesByDay>[];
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
      final from = _from == null ? null : Formatters.isoDate(_from!);
      final to = _to == null ? null : Formatters.isoDate(_to!);
      final summary = await widget.service.summary(from: from, to: to);
      final byDay = await widget.service.salesByDay(from: from, to: to);
      if (!mounted) {
        return;
      }
      setState(() {
        _summary = summary;
        _byDay = byDay;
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

  Future<void> _pickDate({required bool isFrom}) async {
    final picked = await showDatePicker(
      context: context,
      initialDate: DateTime.now(),
      firstDate: DateTime(2020),
      lastDate: DateTime(2100),
    );
    if (picked == null) {
      return;
    }
    setState(() {
      if (isFrom) {
        _from = picked;
      } else {
        _to = picked;
      }
    });
    await _load();
  }

  @override
  Widget build(BuildContext context) {
    final summary = _summary;
    return PageScaffold(
      route: AppRoutes.reports,
      title: 'Reports',
      subtitle: 'Sales, profit, purchasing and returns for any period.',
      actions: <Widget>[
        OutlinedButton(
          onPressed: () => _pickDate(isFrom: true),
          child: Text(
            _from == null
                ? 'From date'
                : Formatters.date(_from!.toIso8601String()),
          ),
        ),
        OutlinedButton(
          onPressed: () => _pickDate(isFrom: false),
          child: Text(
            _to == null ? 'To date' : Formatters.date(_to!.toIso8601String()),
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
          if (_loading)
            const LoadingView()
          else if (summary != null) ...<Widget>[
            Wrap(
              spacing: 16,
              runSpacing: 16,
              children: <Widget>[
                StatTile(
                  label: 'Completed sales',
                  value: summary.completedSales.toString(),
                ),
                StatTile(
                  label: 'Net sales',
                  value: Formatters.money(summary.netSales),
                ),
                StatTile(
                  label: 'Discounts',
                  value: Formatters.money(summary.discounts),
                ),
                StatTile(
                  label: 'Tax collected',
                  value: Formatters.money(summary.tax),
                ),
                StatTile(
                  label: 'Gross profit',
                  value: Formatters.money(summary.grossProfit),
                ),
                StatTile(
                  label: 'Purchasing spend',
                  value: Formatters.money(summary.purchasingSpend),
                ),
                StatTile(
                  label: 'Refunded',
                  value: Formatters.money(summary.refunded),
                ),
              ],
            ),
            const SizedBox(height: 16),
            AppCard(
              title: 'Sales by day',
              child: _byDay.isEmpty
                  ? const EmptyState()
                  : AppTable(
                      columns: const <String>['DATE', 'SALES', 'TOTAL'],
                      rows: _byDay.map((SalesByDay day) {
                        return <Widget>[
                          Text(day.date),
                          Text(day.salesCount.toString()),
                          Text(Formatters.money(day.total)),
                        ];
                      }).toList(),
                    ),
            ),
          ],
        ],
      ),
    );
  }
}
