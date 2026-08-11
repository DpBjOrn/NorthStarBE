# NorthStar Frontend API Reference

This document describes every API currently exposed by the NorthStar backend. It is intended as the integration contract for the frontend.

## Quick start

- **Local base URL:** `http://localhost:8080`
- **Content type:** send `Content-Type: application/json` for all request bodies.
- **Authentication:** no authentication or authorization is implemented currently.
- **Interactive documentation:** `GET /swagger-ui.html`
- **OpenAPI JSON:** `GET /v3/api-docs`
- **Dates:** ISO-8601 calendar dates, e.g. `2026-07-10`.
- **Money:** JSON numbers; all billing results are in **INR**.

## Correlation ID and errors

Every response includes an `X-Correlation-ID` header. The frontend may send the same header on a request (for example `X-Correlation-ID: UI-8d3b...`); otherwise the backend creates one such as `BILL-<uuid>`. Preserve it when reporting an issue. It is also stored with calculated bills.

Application and validation failures use this shape:

```json
{
  "code": "VALIDATION_ERROR",
  "message": "customerId must not be blank",
  "correlationId": "BILL-...",
  "timestamp": "2026-08-11T12:00:00Z"
}
```

Common status codes: `201 Created` (customer, product, transaction), `200 OK` (all other successful requests), `400 Bad Request`, `404 Not Found`, `409 Conflict`, and `500 Internal Server Error`.

## Integration order

1. Create products.
2. Create a customer.
3. Assign each product to the customer's account.
4. Create the applicable billing rules.
5. Post transactions.
6. Calculate one monthly bill, then retrieve it as needed.

The transaction endpoint rejects an inactive product or a product not enrolled for the supplied customer, account, and transaction date. A bill can be calculated only once per customer/month/year.

## Endpoint index

| Area | Method | Path |
| --- | --- | --- |
| Product catalog | `POST` | `/api/products` |
| Product catalog | `GET` | `/api/products` |
| Product catalog | `PATCH` | `/api/products/{productCode}/deactivate` |
| Customers | `POST` | `/api/customers` |
| Customers | `GET` | `/api/customers/{id}` |
| Product enrollment | `GET` | `/api/customers/{id}/products` |
| Product enrollment | `POST` | `/api/customers/{id}/products` |
| Transactions | `POST` | `/api/transactions` |
| Transactions | `GET` | `/api/transactions` |
| Billing rules | `POST` | `/api/billing-rules` |
| Billing rules | `GET` | `/api/billing-rules` |
| Billing rules | `PUT` | `/api/billing-rules/{id}/new-version` |
| Bills | `POST` | `/api/bills/calculate` |
| Bills | `GET` | `/api/bills/{id}` |
| Bills | `GET` | `/api/bills` |

## Products

### Create product

`POST /api/products` — returns `201 Created`.

```json
{
  "productCode": "FUND_TRANSFER",
  "productName": "Fund transfers",
  "description": "IMPS, NEFT and RTGS transfer service",
  "category": "PAYMENTS"
}
```

Required: `productCode`, `productName`, `category` (non-blank). A duplicate code returns `409 PRODUCT_EXISTS`.

Response is a product object:

```json
{
  "productCode": "FUND_TRANSFER",
  "productName": "Fund transfers",
  "description": "IMPS, NEFT and RTGS transfer service",
  "category": "PAYMENTS",
  "status": "ACTIVE",
  "createdAt": "2026-08-11T10:00:00Z",
  "updatedAt": "2026-08-11T10:00:00Z"
}
```

### List products

`GET /api/products` — returns every product, active and inactive, as an array of the product object above.

### Deactivate product

`PATCH /api/products/{productCode}/deactivate` — changes an active product's `status` to `INACTIVE` and returns the updated product. An unknown code returns `400 INVALID_PRODUCT`; an already inactive product returns `400 INACTIVE_PRODUCT`.

## Customers and account-product enrollment

### Create customer

`POST /api/customers` — returns `201 Created`.

```json
{
  "customerId": "C1001",
  "customerName": "Asha Patel",
  "address": "Mumbai",
  "contactNumber": "9000000001",
  "email": "asha@example.test"
}
```

Required: `customerId`, `customerName` (non-blank). Duplicate IDs return `409 CUSTOMER_EXISTS`.

Response:

```json
{
  "customerId": "C1001",
  "customerName": "Asha Patel",
  "address": "Mumbai",
  "contactNumber": "9000000001",
  "email": "asha@example.test",
  "status": "ACTIVE"
}
```

### Get customer

`GET /api/customers/{id}` — returns a customer object. Unknown IDs return `404 CUSTOMER_NOT_FOUND`.

### List a customer's assigned products

`GET /api/customers/{id}/products` — returns an array. **Note:** this endpoint does not currently verify that the customer exists; an unknown ID returns an empty array.

```json
[
  {
    "id": 1,
    "customerId": "C1001",
    "productCode": "FUND_TRANSFER",
    "accountNumber": "ACC1001",
    "effectiveFrom": "2026-01-01",
    "effectiveTo": null,
    "status": "ACTIVE"
  }
]
```

### Assign product to customer account

`POST /api/customers/{id}/products` — returns `200 OK`.

```json
{
  "productCode": "FUND_TRANSFER",
  "accountNumber": "ACC1001",
  "effectiveFrom": "2026-01-01",
  "effectiveTo": null
}
```

Required: `productCode`, `accountNumber`, `effectiveFrom`. The product must exist and be active. `effectiveTo`, if present, cannot precede `effectiveFrom` (`400 INVALID_DATE_RANGE`). An unknown customer gives `404 CUSTOMER_NOT_FOUND`; a missing/inactive product gives `400 INVALID_PRODUCT` / `INACTIVE_PRODUCT`.

## Transactions

### Create transaction

`POST /api/transactions` — returns `201 Created`.

```json
{
  "transactionDate": "2026-07-10",
  "customerId": "C1001",
  "accountNumber": "ACC1001",
  "productCode": "FUND_TRANSFER",
  "transactionType": "IMPS",
  "channel": "MOBILE",
  "transactionAmount": 1000.00,
  "quantity": 1,
  "transactionReference": "IMPS-001"
}
```

Required: all fields except `transactionReference`; `transactionAmount` must be at least `0.01`, and `quantity` at least `1`. The product must be active and assigned to the customer/account on `transactionDate`, otherwise `400 PRODUCT_NOT_ENROLLED` (or `INVALID_PRODUCT` / `INACTIVE_PRODUCT`).

Response includes the generated `id` and `status: "POSTED"`:

```json
{
  "id": 101,
  "transactionDate": "2026-07-10",
  "customerId": "C1001",
  "accountNumber": "ACC1001",
  "productCode": "FUND_TRANSFER",
  "transactionType": "IMPS",
  "channel": "MOBILE",
  "status": "POSTED",
  "transactionAmount": 1000.00,
  "quantity": 1,
  "transactionReference": "IMPS-001"
}
```

### List customer transactions for a month

`GET /api/transactions?customerId=C1001&month=7&year=2026`

`customerId`, `month`, and `year` are required. `month` is `1`–`12`; `year` is at least `2000`. Returns an array of transaction objects, including transactions on the first and last day of the requested month.

## Billing rules

Billing rules are effective-dated pricing configurations. The API accepts and returns the persistence model directly. Use the fields below; optional unused fields may be omitted or `null`.

### Create rule

`POST /api/billing-rules` — returns `200 OK`.

```json
{
  "productCode": "FUND_TRANSFER",
  "transactionType": "IMPS",
  "channel": "MOBILE",
  "ruleType": "FREE_QUANTITY_THEN_UNIT_FEE",
  "freeQuantity": 0,
  "rateAmount": 5.00,
  "effectiveFrom": "2026-01-01",
  "effectiveTo": null,
  "slabs": []
}
```

`effectiveFrom` is required. The server defaults omitted `status` to `ACTIVE` and omitted `version` to `1`. It does not validate that the product exists. Rules with missing `effectiveFrom` return `400 INVALID_RULE`; overlapping slabs return `400 OVERLAPPING_SLAB`; invalid slab bounds return `400 INVALID_SLAB`.

### Find active rules

`GET /api/billing-rules?productCode=FUND_TRANSFER&transactionType=IMPS&billDate=2026-07-31`

All three query parameters are required. Returns rules whose `status` is `ACTIVE` and whose effective range contains `billDate` (inclusive). An empty array means no matching rule.

### Create a new version

`PUT /api/billing-rules/{id}/new-version`

Send the complete replacement-rule payload (as in Create rule), with its desired `effectiveFrom`. The backend closes the old rule on the day before that date, assigns the new rule a new ID and increments the old rule's version. The request's `id` and `version` are ignored. The existing rule ID must exist (otherwise the current implementation returns a generic `500` rather than a structured not-found error).

### Rule response fields and supported calculations

Responses contain `id`, `productCode`, `transactionType`, `channel`, `ruleType`, `freeQuantity`, `monthlyFreeAmount`, `rateAmount`, `minimumCharge`, `fixedCharge`, `effectiveFrom`, `effectiveTo`, `version`, `status`, and `slabs`. Each slab uses `id`, `amountFrom`, `amountTo` (`null` means no upper bound), `chargeAmount`, `ratePerUnit`, and `sortOrder`.

| `ruleType` | Fields used | Behaviour |
| --- | --- | --- |
| `FREE_QUANTITY_THEN_UNIT_FEE` | `freeQuantity`, `rateAmount` | Charges `rateAmount` for every unit beyond the monthly free quantity. |
| `AMOUNT_SLAB` | `slabs[].amountFrom`, `amountTo`, `chargeAmount` | For each transaction whose amount is in a slab, charges that slab's `chargeAmount × quantity`. |
| `MONTHLY_THRESHOLD_RATE_WITH_MINIMUM` | `monthlyFreeAmount`, `rateAmount`, `minimumCharge` | Sums the month's transaction amounts, charges the rate per started ₹1,000 above the threshold, then applies the minimum. |
| `CONDITIONAL_FIXED_FEE` | `monthlyFreeAmount`, `fixedCharge` | For transaction type `MAB`, charges the fixed amount if the account's average supplied closing balance is below the threshold. |

For non-`MAB` rules, `channel` is optional: when supplied, only transactions with exactly that channel are considered. The backend does not expose an API for account-balance summaries, so MAB data must currently be loaded outside this API.

## Bills

### Calculate and store a monthly bill

`POST /api/bills/calculate` — returns `200 OK`.

```json
{
  "customerId": "C1001",
  "billMonth": 7,
  "billYear": 2026
}
```

All fields are required. `billMonth` is `1`–`12`; `billYear` is at least `2000`. The customer must be active and have at least one enrollment overlapping the month. The first successful calculation stores a `COMPLETED` bill; repeating the same customer/month/year returns `409 DUPLICATE_BILL`.

### Get bill by ID

`GET /api/bills/{id}` — returns a bill response or `404 BILL_NOT_FOUND`.

### Find bill by customer and period

`GET /api/bills?customerId=C1001&month=7&year=2026` — returns the bill response or `404 BILL_NOT_FOUND`.

All bill endpoints return this frontend-oriented shape:

```json
{
  "billId": 12,
  "customerId": "C1001",
  "customerName": "Asha Patel",
  "billMonth": 7,
  "billYear": 2026,
  "currency": "INR",
  "totalBillAmount": 359.00,
  "status": "COMPLETED",
  "correlationId": "UI-billing-001",
  "lineItems": [
    {
      "description": "FUND_TRANSFER IMPS charges",
      "quantity": 15,
      "calculatedAmount": 75.00
    }
  ]
}
```

Bill line items deliberately expose only display-ready fields. Rule IDs, account numbers, and calculation detail are persisted but are not included in the API response.

## Error-code reference

| Code | Meaning |
| --- | --- |
| `VALIDATION_ERROR` | A required field is missing/blank or a constrained number is out of range. |
| `CUSTOMER_EXISTS`, `PRODUCT_EXISTS` | Duplicate identifier when creating a resource. |
| `CUSTOMER_NOT_FOUND` | Customer requested or used for enrollment does not exist. |
| `INVALID_CUSTOMER` | Customer is absent or not active when calculating a bill. |
| `INVALID_PRODUCT`, `INACTIVE_PRODUCT` | Product is missing or inactive. |
| `INVALID_DATE_RANGE` | Enrollment `effectiveTo` is before `effectiveFrom`. |
| `PRODUCT_NOT_ENROLLED` | Product is not assigned to that customer/account for the relevant date. |
| `NO_ACTIVE_PRODUCT` | No enrollment overlaps the bill period. |
| `DUPLICATE_BILL` | A bill for that customer and period already exists. |
| `BILL_NOT_FOUND` | Requested bill does not exist. |
| `INVALID_RULE`, `INVALID_SLAB`, `OVERLAPPING_SLAB` | Billing rule configuration is invalid. |
| `UNKNOWN_RULE_TYPE` | A rule has a type not supported by the billing engine. |
| `INTERNAL_ERROR` | Unexpected backend error; include the correlation ID in support reports. |

## Frontend implementation notes

- Treat IDs and codes (`customerId`, `productCode`, account numbers) as strings, even when they contain digits.
- The backend currently has no pagination, sorting, filtering beyond the documented query parameters, update endpoints, delete endpoints, or CORS configuration in source. Coordinate backend changes if the frontend needs any of these.
- Product deactivation only prevents **new use**; list responses still include inactive products and historical data remains.
- Dates should be sent as date-only strings, not JavaScript timestamps, to avoid timezone shifts.
- For a demo, the supplied SQL data produces a July 2026 bill for `C1001` totalling `359.00` INR.
