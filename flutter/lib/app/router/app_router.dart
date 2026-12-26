import 'package:flutter/material.dart';

import '../../core/network/api_client.dart';
import '../../features/auth/presentation/auth_controller.dart';
import '../../features/auth/presentation/login_page.dart';
import '../../features/dashboard/data/dashboard_service.dart';
import '../../features/dashboard/presentation/dashboard_page.dart';
import 'app_routes.dart';

class AppRouter {
  AppRouter({required this.authController, required this.apiClient});

  final AuthController authController;
  final ApiClient apiClient;

  Route<dynamic>? onGenerateRoute(RouteSettings settings) {
    final routeName = settings.name ?? AppRoutes.dashboard;

    if (!authController.isAuthenticated) {
      return _page(const LoginPage(), AppRoutes.login);
    }

    if (routeName == AppRoutes.login) {
      return _page(
        DashboardPage(service: _dashboardService),
        AppRoutes.dashboard,
      );
    }

    return _page(
      DashboardPage(service: _dashboardService),
      AppRoutes.dashboard,
    );
  }

  DashboardService get _dashboardService => DashboardService(apiClient);

  Route<dynamic> _page(Widget child, String name) {
    return MaterialPageRoute<void>(
      settings: RouteSettings(name: name),
      builder: (_) => child,
    );
  }
}
