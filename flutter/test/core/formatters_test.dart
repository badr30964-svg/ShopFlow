import 'package:flutter_test/flutter_test.dart';
import 'package:shopflow_app/core/utils/formatters.dart';

void main() {
  group('Formatters.money', () {
    test('always renders two decimals with the currency', () {
      expect(Formatters.money(25), '25.00 EGP');
      expect(Formatters.money(1234.5), '1,234.50 EGP');
      expect(Formatters.money(null), '0.00 EGP');
    });

    test('can drop the currency suffix', () {
      expect(Formatters.money(9.9, currency: ''), '9.90');
    });
  });

  group('Formatters.quantity', () {
    test('renders whole numbers without trailing zeros', () {
      expect(Formatters.quantity(47), '47');
      expect(Formatters.quantity(47.5), '47.5');
      expect(Formatters.quantity(null), '0');
    });
  });

  group('Formatters.date', () {
    test('returns a placeholder for unusable values', () {
      expect(Formatters.date(null), '-');
      expect(Formatters.date('not a date'), '-');
    });

    test('formats an iso timestamp as a date', () {
      expect(Formatters.date('2026-12-26T03:18:31Z'), '26/12/2026');
    });
  });
}
