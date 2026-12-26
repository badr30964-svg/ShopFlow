import 'package:intl/intl.dart';

class Formatters {
  Formatters._();

  static final NumberFormat _money = NumberFormat('#,##0.00');
  static final NumberFormat _quantity = NumberFormat('#,##0.###');
  static final DateFormat _dateTime = DateFormat('dd/MM/yyyy HH:mm');
  static final DateFormat _date = DateFormat('dd/MM/yyyy');

  static String money(num? value, {String currency = 'EGP'}) {
    final amount = _money.format(value ?? 0);
    return currency.isEmpty ? amount : '$amount $currency';
  }

  static String quantity(num? value) => _quantity.format(value ?? 0);

  static String dateTime(String? isoValue) {
    final parsed = DateTime.tryParse(isoValue ?? '');
    if (parsed == null) {
      return '-';
    }
    return _dateTime.format(parsed.toLocal());
  }

  static String date(String? isoValue) {
    final parsed = DateTime.tryParse(isoValue ?? '');
    if (parsed == null) {
      return '-';
    }
    return _date.format(parsed.toLocal());
  }

  static String isoDate(DateTime value) =>
      DateFormat('yyyy-MM-dd').format(value);
}
