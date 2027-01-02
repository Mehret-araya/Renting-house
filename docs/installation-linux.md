# Betoch Linux Installation Guide

## System Requirements

- 64-bit Ubuntu or Debian-based Linux
- MySQL Server 8.0 or later
- A configured Betoch database
- A MySQL user with access to the Betoch database

The installer includes the Java runtime and application dependencies. You do not need a separate JDK to run the packaged application.

## 1. Install Betoch

Download `betoch_1.0.0_amd64.deb` and open a terminal in the directory containing the downloaded file.

Run:

```bash
sudo apt install ./betoch_1.0.0_amd64.deb
```

## 2. Configure the Database

Follow the [Database Setup Guide](database-setup.md) to create the database and configure the connection credentials.

The application uses these environment variables:

- `BETOCH_DB_URL`
- `BETOCH_DB_USER`
- `BETOCH_DB_PASSWORD`

## 3. Start Betoch

Load your database configuration:

```bash
source ~/.config/betoch/db.env
```

Launch the application:

```bash
/opt/betoch/bin/Betoch
```

On the first launch with an empty database, the application opens the first administrator setup screen. Otherwise, it opens the login screen.

## 4. Uninstall Betoch

To remove the application while keeping the database:

```bash
sudo apt remove betoch
```

To remove the application and its package configuration:

```bash
sudo apt purge betoch
```

Neither command deletes your MySQL database.

## 5. Troubleshooting

Check whether MySQL is running:

```bash
sudo systemctl status mysql
```

Check whether the database environment variables are loaded:

```bash
printenv BETOCH_DB_URL
printenv BETOCH_DB_USER
```

Do not share your database password when requesting help.
