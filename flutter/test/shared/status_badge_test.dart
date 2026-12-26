import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:shopflow_app/shared/widgets/status_badge.dart';

void main() {
  testWidgets('renders the label in upper case', (WidgetTester tester) async {
    await tester.pumpWidget(
      const MaterialApp(
        home: Scaffold(body: StatusBadge(label: 'Active')),
      ),
    );
    expect(find.text('ACTIVE'), findsOneWidget);
  });

  testWidgets('renders a negative badge', (WidgetTester tester) async {
    await tester.pumpWidget(
      const MaterialApp(
        home: Scaffold(body: StatusBadge(label: 'Cancelled', positive: false)),
      ),
    );
    expect(find.text('CANCELLED'), findsOneWidget);
  });
}
