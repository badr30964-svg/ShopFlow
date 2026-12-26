import 'package:flutter/material.dart';

import '../../../app/router/app_routes.dart';
import '../../../core/network/api_exception.dart';
import '../../../core/utils/formatters.dart';
import '../../../shared/widgets/app_shell.dart';
import '../../../shared/widgets/error_banner.dart';
import '../../../shared/widgets/loading_view.dart';
import '../../../shared/widgets/page_header.dart';
import '../../../shared/widgets/stat_tile.dart';
import '../data/dashboard_service.dart';
import '../domain/dashboard_summary.dart';

class DashboardPage extends StatefulWidget {
  const DashboardPage({super.key, required this.service});

  final DashboardService service;

  @override
  State<DashboardPage> createState() => _DashboardPageState();
}

class _DashboardPageState extends State<DashboardPage> {
  DashboardSummary? _summary;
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
      final summary = await widget.service.load();
      if (!mounted) {
        return;
      }
      setState(() {
        _summary = summary;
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

  @override
  Widget build(BuildContext context) {
    final summary = _summary;
    return AppShell(
      currentRoute: AppRoutes.dashboard,
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: <Widget>[
          const PageHeader(
            title: 'Dashboard',
            subtitle: "Today's trading, stock position and customer balances.",
          ),
          const SizedBox(height: 20),
          if (_loading)
            const LoadingView()
          else if (_error != null)
            ErrorBanner(message: _error!)
          else if (summary != null)
            Wrap(
              spacing: 16,
              runSpacing: 16,
              children: <Widget>[
                StatTile(
                  label: 'Sales today',
                  value: summary.salesToday.toString(),
                ),
                StatTile(
                  label: 'Revenue today',
                  value: Formatters.money(summary.revenueToday),
                ),
                StatTile(
                  label: 'Stock value at cost',
                  value: Formatters.money(summary.stockValueAtCost),
                ),
                StatTile(
                  label: 'Low stock products',
                  value: summary.lowStockProducts.toString(),
                ),
                StatTile(
                  label: 'Customer outstanding',
                  value: Formatters.money(summary.customerOutstanding),
                ),
              ],
            ),
        ],
      ),
    );
  }
}
