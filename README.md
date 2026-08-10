# NorthStar Bill Calculation Engine

A Spring Boot modular monolith for current-account billing. Modules are separated under `customer`, `transactions`, `pricing`, `billing`, and `shared`; they communicate through explicit service/repository APIs in one transactional deployment.

## Run and test

The application uses Oracle by default. Configure `ORACLE_URL`, `ORACLE_USERNAME`, and `ORACLE_PASSWORD` environment variables before running it.

Before the first startup, execute `docs/oracle-schema.sql` against the target Oracle schema (F5 in Oracle SQL Developer). The application validates its schema at startup; it does not create tables automatically.

```powershell
$env:MAVEN_USER_HOME="$PWD\.maven-home"
.\mvnw.cmd '-Dmaven.repo.local=.maven-home/repository' test
.\mvnw.cmd '-Dmaven.repo.local=.maven-home/repository' spring-boot:run
```

## Key endpoints

After startup, open `http://localhost:8080/` or `http://localhost:8080/swagger-ui.html` for Swagger UI. The generated OpenAPI document is at `/v3/api-docs`.

- `POST /api/customers`, `GET /api/customers/{id}`, `POST /api/customers/{id}/products`
- `POST /api/transactions`, `GET /api/transactions?customerId=C1001&month=7&year=2026`
- `POST /api/billing-rules`, `PUT /api/billing-rules/{id}/new-version`, `GET /api/billing-rules?productCode=RCA_STANDARD&transactionType=IMPS&billDate=2026-07-31`
- `POST /api/bills/calculate`, `GET /api/bills/{id}`, `GET /api/bills?customerId=C1001&month=7&year=2026`

Example calculation request:

```json
{"customerId":"C1001","billMonth":7,"billYear":2026}
```

Every request receives an `X-Correlation-ID` response header (or propagates the supplied one). Bills preserve the selected rule ID/version in line items, are protected by a unique customer/account/period constraint, and write audit records at start, rule application, and completion.

## Rule types

`AMOUNT_SLAB`, `FREE_QUANTITY_THEN_UNIT_FEE`, `MONTHLY_THRESHOLD_RATE_WITH_MINIMUM`, and `CONDITIONAL_FIXED_FEE` are strategy implementations. Rules are effective-dated; new versions close the old rule and create a new record instead of overwriting history.

For a UI, an Oracle JET or other admin client should call these REST endpoints; this backend deliberately remains UI-independent.
