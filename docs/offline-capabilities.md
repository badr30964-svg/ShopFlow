# ShopFlow Offline Capabilities

## 1. Purpose

This document defines what ShopFlow clients may do without a network connection, what they must not do offline, and how queued work is synchronised with the backend.

## 2. Supported Offline Operations

| Operation | React Web | Flutter Mobile & Desktop |
|---|---|---|
| Create a sale (POS checkout) | Yes, queued | Yes, queued |
| Read product list and prices | Yes, cached | Yes, cached |
| Read customer list | Yes, cached | Yes, cached |
| Read stock balances | Cached view only | Cached view only |
| Record a payment | No | No |
| Create or edit products | No | No |
| Purchase orders and goods receipts | No | No |
| Returns and refunds | No | No |
| Reports | No | No |
| User management, settings, audit logs | No | No |

Only sales may be created offline. Everything that changes stock, money, or master data requires a live connection, because those operations depend on server-side validation and on the database inventory trigger.

## 3. Restricted Offline Operations

The following are explicitly refused while offline:

- Any write outside sales creation.
- Payments of any kind. A sale created offline is recorded with no payment; the payment is taken when the sale synchronises.
- Stock adjustments, transfers, and receiving.
- Discounts above the configured limit, and any discount applied by a cashier.

## 4. Data Stored Locally

Clients may cache:

- The product catalogue: id, SKU, name, selling price, active flag.
- Customers: id, name, phone.
- The current user's session token and role.
- The pending sales queue.

Local storage holds no passwords, no payment details, and no other user's data. Cached catalogue data expires after 24 hours; the queue never expires until it is synchronised.

## 5. Offline Queue and Synchronisation

1. Each offline sale is given a client transaction id (UUID) when it is created on the device.
2. The sale is stored locally with its lines and its total, calculated with the same rounding rules as the backend.
3. When the connection returns, the client posts the queue to `POST /api/v1/sales/sync` in order.
4. The backend processes each sale in its own transaction and answers per sale:
   - `SYNCED` - the sale was created and confirmed; the response carries the server invoice number.
   - `DUPLICATE` - the client transaction id was already received; the original sale is returned and nothing is written twice.
   - `CONFLICT` - the sale was refused (for example not enough stock); the message explains why and the client keeps it for the cashier to resolve.
5. The client removes `SYNCED` and `DUPLICATE` entries from the queue and keeps `CONFLICT` entries visible until a manager resolves them.

## 6. Conflict Resolution

- Duplicate submissions are idempotent: the client transaction id is unique in the database, so a retry can never create a second sale.
- A stock conflict is never resolved silently. The sale stays in the queue, the cashier is told which line failed, and the sale is either adjusted or cancelled by a manager.
- Prices are always taken from the server catalogue at synchronisation time. If a price changed while the device was offline, the server price wins and the difference is reported back in the sale record.

## 7. Synchronisation Status in the UI

Both clients show the same three states:

- Online and idle.
- Offline with a count of pending sales.
- Synchronising, then a summary of synced, duplicate, and conflicted sales.

The status is visible on every screen so a cashier never has to guess whether a sale reached the server.
