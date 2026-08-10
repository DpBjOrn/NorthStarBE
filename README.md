<a id="readme-top"></a>

[![Java][java-shield]][java-url]
[![Spring Boot][spring-boot-shield]][spring-boot-url]
[![Oracle][oracle-shield]][oracle-url]
[![OpenAPI][openapi-shield]][openapi-url]
[![Maven][maven-shield]][maven-url]

<br />
<div align="center">
  <h3 align="center">NorthStar Bill Calculation Engine</h3>

  <p align="center">
    A Spring Boot backend for calculating customer banking-service charges from enrolled products, transactions, and effective-dated pricing rules.
    <br />
    <a href="#getting-started"><strong>Get started &raquo;</strong></a>
    <br />
    <br />
    <a href="#api-overview">API overview</a>
    &middot;
    <a href="#sample-scenario">Sample scenario</a>
    &middot;
    <a href="#testing">Testing</a>
  </p>
</div>

<details>
  <summary>Table of Contents</summary>
  <ol>
    <li><a href="#about-the-project">About the Project</a></li>
    <li><a href="#architecture">Architecture</a></li>
    <li><a href="#built-with">Built With</a></li>
    <li><a href="#getting-started">Getting Started</a></li>
    <li><a href="#api-overview">API Overview</a></li>
    <li><a href="#sample-scenario">Sample Scenario</a></li>
    <li><a href="#pricing-rules">Pricing Rules</a></li>
    <li><a href="#testing">Testing</a></li>
    <li><a href="#project-structure">Project Structure</a></li>
    <li><a href="#license">License</a></li>
  </ol>
</details>

## About the Project

NorthStar is a modular-monolith billing backend for chargeable banking services. It calculates a single monthly bill for a customer by combining:

- a service catalog (`products`);
- customer-account service enrollments (`customer_products`);
- posted transaction activity (`bank_transactions`); and
- effective-dated, versioned pricing rules (`billing_rules`).

The application supports services such as fund transfers, non-home-bank ATM withdrawals, and cheque-book requests. Price data is deliberately kept out of the product catalog: the catalog defines *what* the service is, while billing rules define *how* it is charged.

The companion UI is maintained separately; this repository is API-first and exposes Swagger UI for integration.

<p align="right">(<a href="#readme-top">back to top</a>)</p>

## Architecture

```text
Client / companion UI
          |
          v
Spring Boot API :8080
  |
  +-- Product catalog       products
  +-- Customer enrollment   customers, customer_products
  +-- Transaction capture   bank_transactions
  +-- Pricing               billing_rules, billing_rule_slabs
  `-- Billing               bills, bill_line_items, billing_audits
          |
          v
       Oracle Database
```

### Billing flow

1. An administrator creates a chargeable product and enrolls it for a customer account.
2. The transaction API accepts activity only when the product is active and enrolled for that customer, account, and date.
3. A monthly bill request groups the period's transactions by account, product, and transaction type.
4. The engine selects the active pricing rule, runs the matching strategy, and creates auditable bill line items.
5. One bill is retained per customer and billing period, including the rule ID and version used for every charge.

<p align="right">(<a href="#readme-top">back to top</a>)</p>

## Built With

- [![Java][java-shield]][java-url]
- [![Spring Boot][spring-boot-shield]][spring-boot-url]
- [![Spring Data JPA][spring-data-jpa-shield]][spring-data-jpa-url]
- [![Oracle][oracle-shield]][oracle-url]
- [![OpenAPI][openapi-shield]][openapi-url]
- [![Maven][maven-shield]][maven-url]

<p align="right">(<a href="#readme-top">back to top</a>)</p>

## Getting Started

### Prerequisites

- JDK 21
- Oracle Database 12c or newer
- Maven Wrapper (included)
- Git (optional, for cloning)

### Database setup

1. Create or select an Oracle schema for the application.
2. Configure its connection in `src/main/resources/application-oracle.properties`. Do not commit real credentials.
3. For a new schema, run [docs/oracle-schema.sql](docs/oracle-schema.sql).
4. For a schema created by an earlier version, run [docs/oracle-migration-product-catalog.sql](docs/oracle-migration-product-catalog.sql). It creates the catalog, preserves existing product codes as active `LEGACY` products, and applies the new constraints.
5. For a ready-to-demo dataset, run [docs/oracle-sample-data.sql](docs/oracle-sample-data.sql) after the baseline schema.

> The application uses Hibernate schema validation (`ddl-auto=validate`); it does not create or modify Oracle tables at startup.

### Run locally

```powershell
$env:MAVEN_USER_HOME="$PWD\.maven-home"
.\mvnw.cmd '-Dmaven.repo.local=.maven-home/repository' spring-boot:run
```

Open [Swagger UI](http://localhost:8080/swagger-ui.html) after startup. The OpenAPI document is available at [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs).

<p align="right">(<a href="#readme-top">back to top</a>)</p>

## API Overview

| Area | Endpoints | Purpose |
| --- | --- | --- |
| Products | `POST /api/products`, `GET /api/products`, `PATCH /api/products/{productCode}/deactivate` | Manage the chargeable-service catalog. |
| Customers | `POST /api/customers`, `GET /api/customers/{id}` | Create and retrieve customers. |
| Enrollments | `GET/POST /api/customers/{id}/products` | View or assign a service to a customer account. |
| Transactions | `POST /api/transactions`, `GET /api/transactions` | Capture and retrieve billable activity. |
| Pricing | `POST /api/billing-rules`, `GET /api/billing-rules`, `PUT /api/billing-rules/{id}/new-version` | Maintain effective-dated charging rules. |
| Billing | `POST /api/bills/calculate`, `GET /api/bills/{id}`, `GET /api/bills` | Calculate and retrieve customer-period bills. |

All responses receive an `X-Correlation-ID` header. Supply one in the request to trace work across logs and billing-audit records; otherwise the service generates it.

### Calculate a bill

```bash
curl --request POST http://localhost:8080/api/bills/calculate \
  --header "Content-Type: application/json" \
  --header "X-Correlation-ID: BILL-DEMO-202607" \
  --data '{"customerId":"C1001","billMonth":7,"billYear":2026}'
```

<p align="right">(<a href="#readme-top">back to top</a>)</p>

## Sample Scenario

The sample-data script creates customer `C1001` and enrolls account `ACC1001` in three services for July 2026.

| Service | Product code | Activity | Charge | Total |
| --- | --- | ---: | ---: | ---: |
| Fund transfer | `FUND_TRANSFER` | 15 IMPS transfers | ₹5 each | ₹75 |
| Non-home ATM withdrawal | `NON_HOME_ATM_WITHDRAWAL` | 4 withdrawals | ₹21 each | ₹84 |
| Cheque-book request | `CHEQUE_BOOK` | 2 requests | ₹100 each | ₹200 |
| **Expected bill total** |  |  |  | **₹359** |

Run the calculation request above after loading the data to verify the scenario.

<p align="right">(<a href="#readme-top">back to top</a>)</p>

## Pricing Rules

Pricing rules are scoped to a product code, transaction type, optional channel, and effective date range. Creating a new version closes the previous rule rather than overwriting billing history.

| Rule type | Use case |
| --- | --- |
| `FREE_QUANTITY_THEN_UNIT_FEE` | Charge each transaction after a free allowance. |
| `AMOUNT_SLAB` | Charge by transaction-value bands. |
| `MONTHLY_THRESHOLD_RATE_WITH_MINIMUM` | Apply a rate above a monthly threshold with a minimum charge. |
| `CONDITIONAL_FIXED_FEE` | Apply a fixed fee when a condition, such as minimum average balance, is not met. |

<p align="right">(<a href="#readme-top">back to top</a>)</p>

## Testing

Run the Maven test suite from the repository root:

```powershell
$env:MAVEN_USER_HOME="$PWD\.maven-home"
.\mvnw.cmd '-Dmaven.repo.local=.maven-home/repository' test
```

The application-context test requires the Oracle schema to be current. Apply the baseline or migration script before running the full suite.

<p align="right">(<a href="#readme-top">back to top</a>)</p>

## Project Structure

```text
src/main/java/com/test/northstarbe/
  billing/        Bill calculation, strategies, audit, and API
  customer/       Customer records and service enrollments
  pricing/        Effective-dated billing rules and slabs
  product/        Chargeable-service catalog
  transactions/   Transaction and account-balance records
  shared/         Error handling, OpenAPI, correlation IDs, and home route
docs/
  oracle-schema.sql
  oracle-migration-product-catalog.sql
  oracle-sample-data.sql
```

## License

No license is currently included. Add an appropriate license before distributing the project outside its intended use.

<p align="right">(<a href="#readme-top">back to top</a>)</p>

[java-shield]: https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white
[java-url]: https://www.oracle.com/java/technologies/downloads/
[spring-boot-shield]: https://img.shields.io/badge/Spring%20Boot-4.1-6DB33F?style=for-the-badge&logo=springboot&logoColor=white
[spring-boot-url]: https://spring.io/projects/spring-boot
[spring-data-jpa-shield]: https://img.shields.io/badge/Spring%20Data%20JPA-Persistence-6DB33F?style=for-the-badge&logo=spring&logoColor=white
[spring-data-jpa-url]: https://spring.io/projects/spring-data-jpa
[oracle-shield]: https://img.shields.io/badge/Oracle-Database-F80000?style=for-the-badge&logo=oracle&logoColor=white
[oracle-url]: https://www.oracle.com/database/
[openapi-shield]: https://img.shields.io/badge/OpenAPI-springdoc-6BA539?style=for-the-badge&logo=swagger&logoColor=white
[openapi-url]: https://springdoc.org/
[maven-shield]: https://img.shields.io/badge/Apache%20Maven-Build%20Tool-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white
[maven-url]: https://maven.apache.org/
