import '../../../core/utils/json.dart';

class Customer {
  const Customer({
    required this.id,
    required this.fullName,
    required this.phone,
    required this.email,
    required this.active,
  });

  factory Customer.fromJson(Map<String, dynamic> json) {
    return Customer(
      id: Json.integer(json, 'id'),
      fullName: Json.text(json, 'fullName'),
      phone: Json.optionalText(json, 'phone') ?? '-',
      email: Json.optionalText(json, 'email') ?? '-',
      active: Json.flag(json, 'active'),
    );
  }

  final int id;
  final String fullName;
  final String phone;
  final String email;
  final bool active;
}

class CustomerAccount {
  const CustomerAccount({
    required this.completedSales,
    required this.totalSales,
    required this.totalPaid,
    required this.outstandingBalance,
  });

  factory CustomerAccount.fromJson(Map<String, dynamic> json) {
    return CustomerAccount(
      completedSales: Json.integer(json, 'completedSales'),
      totalSales: Json.number(json, 'totalSales'),
      totalPaid: Json.number(json, 'totalPaid'),
      outstandingBalance: Json.number(json, 'outstandingBalance'),
    );
  }

  final int completedSales;
  final double totalSales;
  final double totalPaid;
  final double outstandingBalance;
}
