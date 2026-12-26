# ShopFlow Reporting Requirements

## 1. Purpose

This document defines the reports ShopFlow provides, the metric each one uses, its data source, its filters, and who may see it.

## 2. Access Rules

Every report is manager-only. Cashiers sell; they do not read shop performance or financial data. Every report endpoint carries the manager role rule and is covered by a test that a cashier token receives 403.

## 3. Common Filters

- `from` and `to` are ISO-8601 instants. Omitting them means all time.
- Reports aggregate only what belongs to the metric: sales reports use completed sales, purchase reports use received purchase orders, returns use completed returns.
- Lists that can grow (daily sales) are returned as an array; the reporting endpoints are aggregates, so no pagination is needed.

## 4. Reports

| Report | Endpoint | Metric |
|---|---|---|
| Sales summary | `GET /api/v1/reports/sales-summary` | completed sales count, subtotal, discounts, tax, net sales |
| Daily sales | `GET /api/v1/reports/sales-by-day` | per day: sales count and net sales |
| Inventory | `GET /api/v1/reports/inventory` | stock value at cost, total quantity, products at or below minimum |
| Purchasing | `GET /api/v1/reports/purchases-summary` | received purchase orders and total spend |
| Gross profit | `GET /api/v1/reports/gross-profit` | revenue after line discounts and sale discounts, cost of goods sold at the cost recorded on each sale line, gross profit |
| Returns | `GET /api/v1/reports/returns-summary` | completed returns and refunded amount |
| Dashboard | `GET /api/v1/reports/dashboard` | today's sales summary, inventory position, customer outstanding balance, low-stock count |

## 5. Metric Definitions

- **Net sales**: sum of sale totals, where a sale total already includes discounts and tax.
- **Revenue for gross profit**: sum of line amounts after line discounts, minus sale-level discounts. Tax is excluded because it is not shop income.
- **Cost of goods sold**: sum of the quantity sold multiplied by the cost stored on the sale line at the time of sale. Later cost changes never rewrite history.
- **Stock value**: balance quantity multiplied by the product's current cost price.
- **Customer outstanding**: total of completed sales that carry a customer, minus all completed payments.

## 6. Data Sources

All reports read the operational tables directly (sales, sale items, payments, purchases, inventory balances, sales returns). There is no separate reporting store, so a report can never disagree with the shop's own records.

## 7. Export

Reports are returned as JSON so the web and Flutter clients can render and export them (CSV) without the backend having to know the client's format.
