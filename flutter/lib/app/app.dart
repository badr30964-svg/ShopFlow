import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import 'package:provider/single_child_widget.dart';

import '../core/network/api_client.dart';
import '../core/storage/session_store.dart';
import '../features/auth/data/auth_service.dart';
import '../features/auth/presentation/auth_controller.dart';
import '../features/connectivity/presentation/connectivity_controller.dart';
import '../shared/theme/app_theme.dart';
import 'dependencies.dart';
import 'router/app_router.dart';
import 'router/app_routes.dart';

class ShopFlowApp extends StatefulWidget {
  const ShopFlowApp({super.key});

  @override
  State<ShopFlowApp> createState() => _ShopFlowAppState();
}

class _ShopFlowAppState extends State<ShopFlowApp> {
  late final ApiClient _apiClient;
  late final Dependencies _dependencies;
  late final AuthController _authController;
  late final ConnectivityController _connectivity;

  @override
  void initState() {
    super.initState();
    _apiClient = ApiClient();
    _dependencies = Dependencies(_apiClient);
    _authController = AuthController(
      client: _apiClient,
      authService: AuthService(_apiClient),
      sessionStore: SessionStore(),
    );
    _connectivity = ConnectivityController(
      client: _apiClient,
      queue: _dependencies.offlineQueue,
    );
    _apiClient.onConnectionLost = _connectivity.markOffline;
    _authController.restore();
  }

  @override
  void dispose() {
    _connectivity.dispose();
    _authController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return MultiProvider(
      providers: <SingleChildWidget>[
        ChangeNotifierProvider<AuthController>.value(value: _authController),
        ChangeNotifierProvider<ConnectivityController>.value(
          value: _connectivity,
        ),
      ],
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
              dependencies: _dependencies,
              connectivity: _connectivity,
            ).onGenerateRoute,
          );
        },
      ),
    );
  }
}
