import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:provider/provider.dart';
import 'package:shopflow_app/core/network/api_client.dart';
import 'package:shopflow_app/core/storage/session_store.dart';
import 'package:shopflow_app/features/auth/data/auth_service.dart';
import 'package:shopflow_app/features/auth/presentation/auth_controller.dart';
import 'package:shopflow_app/features/auth/presentation/login_page.dart';
import 'package:shopflow_app/shared/theme/app_theme.dart';

Widget _wrap(Widget child, AuthController controller) {
  return ChangeNotifierProvider<AuthController>.value(
    value: controller,
    child: MaterialApp(theme: AppTheme.lightTheme, home: child),
  );
}

void main() {
  late AuthController controller;

  setUp(() {
    final client = ApiClient();
    controller = AuthController(
      client: client,
      authService: AuthService(client),
      sessionStore: SessionStore(),
    );
  });

  testWidgets('login page shows the shop name and sign in button', (
    WidgetTester tester,
  ) async {
    await tester.pumpWidget(_wrap(const LoginPage(), controller));
    expect(find.text('ShopFlow'), findsOneWidget);
    expect(find.byKey(const Key('login-submit')), findsOneWidget);
  });

  testWidgets('login page validates an empty form', (
    WidgetTester tester,
  ) async {
    await tester.pumpWidget(_wrap(const LoginPage(), controller));
    await tester.tap(find.byKey(const Key('login-submit')));
    await tester.pumpAndSettle();
    expect(find.text('Enter your email'), findsOneWidget);
    expect(find.text('Enter your password'), findsOneWidget);
  });

  testWidgets('login page accepts text in both fields', (
    WidgetTester tester,
  ) async {
    await tester.pumpWidget(_wrap(const LoginPage(), controller));
    await tester.enterText(
      find.byKey(const Key('login-email')),
      'ahmed@shopflow.test',
    );
    await tester.enterText(
      find.byKey(const Key('login-password')),
      'Password123',
    );
    await tester.pump();
    expect(find.text('ahmed@shopflow.test'), findsOneWidget);
  });
}
