# Betoch House Rental & Property Finder System

Betoch is a JavaFX desktop application for managing and finding rental properties in Addis Ababa, Ethiopia.

## Main Features

- Tenant property search and visit requests
- Tenant visit-request history
- Landlord property creation and management
- Landlord visit-request approval and rejection
- Property status management
- Administrator user and listing management
- Administrative reports

## Technology Stack

- Java 21
- JavaFX 21
- Maven
- MySQL 8+
- JDBC
- JUnit 5

## Linux Release

The Linux release is provided as a Debian package for compatible 64-bit Ubuntu/Debian systems.

**Installer:** `release/betoch_1.0.0_amd64.deb`

The application includes its Java runtime and Java dependencies. MySQL Server and the Betoch database must be installed and configured separately.

## Installation

See the [Linux Installation Guide](docs/installation-linux.md).

## Database Setup

See the [Database Setup Guide](docs/database-setup.md).

## Screenshots

### Login

![Login screen](docs/screenshots/login.png)

### Tenant Property Search

![Tenant search](docs/screenshots/tenant-search.png)

### Landlord Property Management

![Landlord properties](docs/screenshots/landlord-properties.png)

### Admin Dashboard

![Admin dashboard](docs/screenshots/admin-dashboard.png)

## Development

Requirements:

- JDK 21
- Maven
- MySQL 8+

Build and run:

```bash
mvn clean package
mvn javafx:run
```

Run tests:

```bash
mvn test
```

## Security and Deployment Notes

- Never commit database passwords or other secrets.
- Configure database credentials separately on each computer.
- Use demonstration SQL scripts only with a separate demonstration database.
- This is an academic/demo desktop application, not a hardened public production deployment.

## License

Add the project's chosen license before public redistribution.
