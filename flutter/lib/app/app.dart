import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../core/network/api_client.dart';
import '../core/storage/session_store.dart';
import '../features/auth/data/auth_service.dart';
import '../features/auth/presentation/auth_controller.dart';
import '../shared/theme/app_theme.dart';
import 'router/app_router.dart';
import 'router/app_routes.dart';

class ShopFlowApp extends StatefulWidget {
  const ShopFlowApp({super.key});

  @override
  State<ShopFlowApp> createState() => _ShopFlowAppState();
}

class _ShopFlowAppState extends State<ShopFlowApp> {
  late final ApiClient _apiClient;
  late final AuthController _authController;

  @override
  void initState() {
    super.initState();
    _apiClient = ApiClient();
    _authController = AuthController(
      client: _apiClient,
      authService: AuthService(_apiClient),
      sessionStore: SessionStore(),
    );
    _authController.restore();
  }

  @override
  void dispose() {
    _authController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return ChangeNotifierProvider<AuthController>.value(
      value: _authController,
      child: Consumer<AuthController>(
        builder: (BuildContext context, AuthController auth, Widget? child) {
          return MaterialApp(
            title: 'ShopFlow',
            debugShowCheckedModeBanner: false,
            theme: AppTheme.lightTheme,
            initialRoute: auth.isAuthenticated
                ? AppRoutes.dashboard
                : AppRoutes.login,
            onGenerateRoute: AppRouter(
              authController: auth,
              apiClient: _apiClient,
            ).onGenerateRoute,
          );
        },
      ),
    );
  }
}
