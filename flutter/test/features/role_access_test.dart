import 'package:flutter_test/flutter_test.dart';
import 'package:shopflow_app/app/router/app_routes.dart';
import 'package:shopflow_app/shared/widgets/app_shell.dart';

void main() {
  const Set<String> managerOnly = <String>{
    AppRoutes.dashboard,
    AppRoutes.suppliers,
    AppRoutes.purchases,
    AppRoutes.reports,
    AppRoutes.settings,
    AppRoutes.users,
  };

  test('cashier navigation hides every manager destination', () {
    final visible = AppShell.visibleDestinations(isManager: false)
        .map((AppDestination item) => item.route)
        .toSet();
    for (final String route in managerOnly) {
      expect(visible.contains(route), isFalse, reason: 'cashier sees $route');
    }
    expect(visible.contains(AppRoutes.pos), isTrue);
    expect(visible.contains(AppRoutes.sales), isTrue);
  });

  test('manager navigation shows every destination', () {
    final visible = AppShell.visibleDestinations(isManager: true)
        .map((AppDestination item) => item.route)
        .toSet();
    for (final String route in managerOnly) {
      expect(visible.contains(route), isTrue, reason: 'manager misses $route');
    }
    expect(visible.length, AppShell.destinations.length);
  });
}
