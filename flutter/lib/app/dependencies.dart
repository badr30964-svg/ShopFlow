import '../core/network/api_client.dart';
import '../features/connectivity/data/offline_queue.dart';
import '../features/customers/data/customer_service.dart';
import '../features/dashboard/data/dashboard_service.dart';
import '../features/inventory/data/inventory_service.dart';
import '../features/products/data/product_service.dart';
import '../features/purchases/data/purchase_service.dart';
import '../features/reports/data/report_service.dart';
import '../features/returns/data/return_service.dart';
import '../features/sales/data/sale_service.dart';
import '../features/settings/data/settings_service.dart';
import '../features/suppliers/data/supplier_service.dart';
import '../features/users/data/user_service.dart';

class Dependencies {
  Dependencies(this.client)
    : products = ProductService(client),
      inventory = InventoryService(client),
      customers = CustomerService(client),
      suppliers = SupplierService(client),
      purchases = PurchaseService(client),
      returns = ReturnService(client),
      sales = SaleService(client),
      reports = ReportService(client),
      settings = SettingsService(client),
      users = UserService(client),
      dashboard = DashboardService(client),
      offlineQueue = OfflineQueue();

  final ApiClient client;
  final ProductService products;
  final InventoryService inventory;
  final CustomerService customers;
  final SupplierService suppliers;
  final PurchaseService purchases;
  final ReturnService returns;
  final SaleService sales;
  final ReportService reports;
  final SettingsService settings;
  final UserService users;
  final DashboardService dashboard;
  final OfflineQueue offlineQueue;
}
