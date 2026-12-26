import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../../app/router/app_routes.dart';
import '../../features/auth/presentation/auth_controller.dart';
import '../../features/connectivity/presentation/connectivity_controller.dart';
import '../theme/app_theme.dart';

typedef AppDestination = ({
  String route,
  String label,
  IconData icon,
  bool manager,
});

class AppShell extends StatelessWidget {
  const AppShell({super.key, required this.currentRoute, required this.child});

  final String currentRoute;
  final Widget child;

  static const List<AppDestination> destinations = <AppDestination>[
    (
      route: AppRoutes.dashboard,
      label: 'Dashboard',
      icon: Icons.dashboard_outlined,
      manager: true,
    ),
    (
      route: AppRoutes.pos,
      label: 'Point of sale',
      icon: Icons.point_of_sale_outlined,
      manager: false,
    ),
    (
      route: AppRoutes.sales,
      label: 'Sales',
      icon: Icons.receipt_long_outlined,
      manager: false,
    ),
    (
      route: AppRoutes.products,
      label: 'Products',
      icon: Icons.inventory_2_outlined,
      manager: false,
    ),
    (
      route: AppRoutes.inventory,
      label: 'Inventory',
      icon: Icons.warehouse_outlined,
      manager: false,
    ),
    (
      route: AppRoutes.customers,
      label: 'Customers',
      icon: Icons.people_outline,
      manager: false,
    ),
    (
      route: AppRoutes.suppliers,
      label: 'Suppliers',
      icon: Icons.local_shipping_outlined,
      manager: true,
    ),
    (
      route: AppRoutes.purchases,
      label: 'Purchasing',
      icon: Icons.shopping_cart_outlined,
      manager: true,
    ),
    (
      route: AppRoutes.returns,
      label: 'Returns',
      icon: Icons.assignment_return_outlined,
      manager: false,
    ),
    (
      route: AppRoutes.reports,
      label: 'Reports',
      icon: Icons.bar_chart_outlined,
      manager: true,
    ),
    (
      route: AppRoutes.settings,
      label: 'Settings',
      icon: Icons.settings_outlined,
      manager: true,
    ),
    (
      route: AppRoutes.users,
      label: 'Users',
      icon: Icons.manage_accounts_outlined,
      manager: true,
    ),
  ];

  static List<AppDestination> visibleDestinations({required bool isManager}) {
    return destinations
        .where((AppDestination item) => !item.manager || isManager)
        .toList();
  }

  @override
  Widget build(BuildContext context) {
    final auth = context.watch<AuthController>();
    final connectivity = context.watch<ConnectivityController>();
    final items = visibleDestinations(isManager: auth.isManager);

    return LayoutBuilder(
      builder: (BuildContext context, BoxConstraints constraints) {
        final wide = constraints.maxWidth >= 900;
        final body = Column(
          children: <Widget>[
            Container(
              height: 60,
              padding: const EdgeInsets.symmetric(horizontal: 20),
              decoration: const BoxDecoration(
                color: AppTheme.surface,
                border: Border(bottom: BorderSide(color: Color(0xFFE2E8F0))),
              ),
              child: Row(
                children: <Widget>[
                  if (!wide)
                    Builder(
                      builder: (BuildContext innerContext) => IconButton(
                        onPressed: () => Scaffold.of(innerContext).openDrawer(),
                        icon: const Icon(Icons.menu),
                      ),
                    ),
                  Icon(
                    Icons.circle,
                    size: 10,
                    color: connectivity.online
                        ? AppTheme.success
                        : AppTheme.danger,
                  ),
                  const SizedBox(width: 8),
                  Text(connectivity.online ? 'Online' : 'Offline'),
                  if (connectivity.pending > 0) ...<Widget>[
                    const SizedBox(width: 10),
                    Text(
                      '${connectivity.pending} queued',
                      style: const TextStyle(color: AppTheme.danger),
                    ),
                    TextButton(
                      onPressed: connectivity.syncing
                          ? null
                          : connectivity.sync,
                      child: const Text('Sync now'),
                    ),
                  ],
                  const Spacer(),
                  Text(auth.user?.fullName ?? ''),
                  const SizedBox(width: 10),
                  Container(
                    padding: const EdgeInsets.symmetric(
                      horizontal: 8,
                      vertical: 2,
                    ),
                    decoration: BoxDecoration(
                      color: const Color(0xFFE2E8F0),
                      borderRadius: BorderRadius.circular(4),
                    ),
                    child: Text(
                      auth.user?.role ?? '',
                      style: const TextStyle(
                        fontSize: 11,
                        fontWeight: FontWeight.w700,
                      ),
                    ),
                  ),
                  const SizedBox(width: 12),
                  TextButton(
                    onPressed: () async {
                      await context.read<AuthController>().signOut();
                      if (context.mounted) {
                        Navigator.of(
                          context,
                        ).pushReplacementNamed(AppRoutes.login);
                      }
                    },
                    child: const Text('Sign out'),
                  ),
                ],
              ),
            ),
            Expanded(
              child: SingleChildScrollView(
                padding: const EdgeInsets.all(24),
                child: child,
              ),
            ),
          ],
        );

        if (!wide) {
          return Scaffold(
            drawer: Drawer(
              child: _Navigation(currentRoute: currentRoute, items: items),
            ),
            body: body,
          );
        }

        return Scaffold(
          body: Row(
            children: <Widget>[
              _Navigation(currentRoute: currentRoute, items: items),
              Expanded(child: body),
            ],
          ),
        );
      },
    );
  }
}

class _Navigation extends StatelessWidget {
  const _Navigation({required this.currentRoute, required this.items});

  final String currentRoute;
  final List<AppDestination> items;

  @override
  Widget build(BuildContext context) {
    return Container(
      width: 236,
      color: AppTheme.sidebar,
      child: SafeArea(
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: <Widget>[
            const Padding(
              padding: EdgeInsets.fromLTRB(20, 20, 20, 16),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: <Widget>[
                  Text(
                    'ShopFlow',
                    style: TextStyle(
                      color: Colors.white,
                      fontSize: 20,
                      fontWeight: FontWeight.w800,
                    ),
                  ),
                  SizedBox(height: 2),
                  Text(
                    'Inventory & sales',
                    style: TextStyle(color: Color(0xFF94A3B8), fontSize: 12),
                  ),
                ],
              ),
            ),
            Expanded(
              child: ListView(
                padding: const EdgeInsets.symmetric(horizontal: 8),
                children: items.map((AppDestination item) {
                  final selected = item.route == currentRoute;
                  return Padding(
                    padding: const EdgeInsets.symmetric(vertical: 2),
                    child: Material(
                      color: selected ? AppTheme.primary : Colors.transparent,
                      borderRadius: BorderRadius.circular(8),
                      child: InkWell(
                        borderRadius: BorderRadius.circular(8),
                        onTap: () {
                          if (selected) {
                            return;
                          }
                          Navigator.of(
                            context,
                          ).pushReplacementNamed(item.route);
                        },
                        child: Padding(
                          padding: const EdgeInsets.symmetric(
                            horizontal: 12,
                            vertical: 12,
                          ),
                          child: Row(
                            children: <Widget>[
                              Icon(
                                item.icon,
                                size: 18,
                                color: selected
                                    ? Colors.white
                                    : const Color(0xFFCBD5E1),
                              ),
                              const SizedBox(width: 10),
                              Text(
                                item.label,
                                style: TextStyle(
                                  color: selected
                                      ? Colors.white
                                      : const Color(0xFFE2E8F0),
                                  fontWeight: selected
                                      ? FontWeight.w600
                                      : FontWeight.w400,
                                ),
                              ),
                            ],
                          ),
                        ),
                      ),
                    ),
                  );
                }).toList(),
              ),
            ),
          ],
        ),
      ),
    );
  }
}
