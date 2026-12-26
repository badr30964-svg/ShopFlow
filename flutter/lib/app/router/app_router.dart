import 'package:flutter/material.dart';

import '../../features/auth/presentation/auth_controller.dart';
import '../../features/auth/presentation/login_page.dart';
import '../../features/connectivity/presentation/connectivity_controller.dart';
import '../../features/customers/presentation/customers_page.dart';
import '../../features/dashboard/presentation/dashboard_page.dart';
import '../../features/inventory/presentation/inventory_page.dart';
import '../../features/products/presentation/products_page.dart';
import '../../features/purchases/presentation/purchases_page.dart';
import '../../features/reports/presentation/reports_page.dart';
import '../../features/returns/presentation/returns_page.dart';
import '../../features/sales/presentation/pos_page.dart';
import '../../features/sales/presentation/sales_page.dart';
import '../../features/settings/presentation/settings_page.dart';
import '../../features/suppliers/presentation/suppliers_page.dart';
import '../../features/users/presentation/users_page.dart';
import '../dependencies.dart';
import 'app_routes.dart';

class AppRouter {
  AppRouter({
    required this.authController,
    required this.dependencies,
    required this.connectivity,
  });

  final AuthController authController;
  final Dependencies dependencies;
  final ConnectivityController connectivity;

  Route<dynamic>? onGenerateRoute(RouteSettings settings) {
    final routeName = settings.name ?? AppRoutes.dashboard;

    if (!authController.isAuthenticated) {
      return _page(const LoginPage(), AppRoutes.login);
    }

    if (routeName == AppRoutes.login) {
      return _page(_dashboard(), AppRoutes.dashboard);
    }

    final managerOnly = <String>{
      AppRoutes.suppliers,
      AppRoutes.purchases,
      AppRoutes.reports,
      AppRoutes.settings,
      AppRoutes.users,
    };

    if (managerOnly.contains(routeName) && !authController.isManager) {
      return _page(_pos(), AppRoutes.pos);
    }

    return _page(_pageFor(routeName), routeName);
  }

  Widget _pageFor(String routeName) {
    switch (routeName) {
      case AppRoutes.pos:
        return _pos();
      case AppRoutes.sales:
        return SalesPage(service: dependencies.sales);
      case AppRoutes.products:
        return ProductsPage(service: dependencies.products);
      case AppRoutes.inventory:
        return InventoryPage(
          inventoryService: dependencies.inventory,
          productService: dependencies.products,
        );
      case AppRoutes.customers:
        return CustomersPage(service: dependencies.customers);
      case AppRoutes.suppliers:
        return SuppliersPage(service: dependencies.suppliers);
      case AppRoutes.purchases:
        return PurchasesPage(
          purchaseService: dependencies.purchases,
          supplierService: dependencies.suppliers,
          inventoryService: dependencies.inventory,
          productService: dependencies.products,
        );
      case AppRoutes.returns:
        return ReturnsPage(
          returnService: dependencies.returns,
          saleService: dependencies.sales,
        );
      case AppRoutes.reports:
        return ReportsPage(service: dependencies.reports);
      case AppRoutes.settings:
        return SettingsPage(service: dependencies.settings);
      case AppRoutes.users:
        return UsersPage(service: dependencies.users);
      default:
        return _dashboard();
    }
  }

  Widget _dashboard() => DashboardPage(service: dependencies.dashboard);

  Widget _pos() => PosPage(
    productService: dependencies.products,
    inventoryService: dependencies.inventory,
    customerService: dependencies.customers,
    saleService: dependencies.sales,
    offlineQueue: dependencies.offlineQueue,
    onQueued: connectivity.refreshPending,
  );

  Route<dynamic> _page(Widget child, String name) {
    return MaterialPageRoute<void>(
      settings: RouteSettings(name: name),
      builder: (_) => child,
    );
  }
}
