import 'package:flutter_test/flutter_test.dart';
import 'package:shopflow_app/app/app.dart';

void main() {
  testWidgets('ShopFlow app displays welcome message',
      (WidgetTester tester) async {
    await tester.pumpWidget(const ShopFlowApp());

    expect(find.text('Welcome to ShopFlow'), findsOneWidget);
  });
}