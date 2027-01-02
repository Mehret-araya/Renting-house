# Betoch Database Setup Guide

## Requirements

- MySQL Server 8.0 or later
- The SQL scripts included in the Betoch project

## 1. Start MySQL

Check the MySQL service:

```bash
sudo systemctl status mysql
```

If MySQL is not running, start it:

```bash
sudo systemctl start mysql
```


## 2. Create the Database and Tables

On a fresh installation, run this from the project directory:

`sudo mysql < database/schema.sql`

**Warning:** Do not run the schema script against an existing database containing important information without reviewing the SQL first.

## 3. Insert Sample Data

Inspect the sample data script:

`head -n 30 database/sample_data.sql`

The script selects `betoch_db` itself. On a fresh setup, run:

`sudo mysql < database/sample_data.sql`

Only run this script once on a fresh setup unless you have checked that its inserts are safe to repeat.

## 4. Create an Application Database User

Open the MySQL shell:

`sudo mysql`

Run the following SQL, replacing the example password with a strong password of your own:

```sql
CREATE USER 'betoch_app'@'localhost' IDENTIFIED BY 'REPLACE_WITH_A_STRONG_PASSWORD';

GRANT ALL PRIVILEGES ON betoch_db.* TO 'betoch_app'@'localhost';

FLUSH PRIVILEGES;

EXIT;
```

Do not use the example password literally.

## 5. Configure Database Credentials

Create a private configuration directory and file:

```bash
mkdir -p ~/.config/betoch
chmod 700 ~/.config/betoch
nano ~/.config/betoch/db.env
```

Add these lines, replacing the example values:

```bash
export BETOCH_DB_URL="jdbc:mysql://localhost:3306/betoch_db"
export BETOCH_DB_USER="betoch_app"
export BETOCH_DB_PASSWORD="YOUR_MYSQL_PASSWORD"
```

Save the file and restrict its permissions:

```bash
chmod 600 ~/.config/betoch/db.env
```

Load the configuration in your terminal:

```bash
source ~/.config/betoch/db.env
```

To load it automatically in future terminal sessions, add this line to the end of `~/.bashrc`:

```bash
source "$HOME/.config/betoch/db.env"
```

Never commit `db.env` or publish your database password.

## 6. Start Betoch

Launch the installed application from a terminal where the database configuration has been loaded:

```bash
source ~/.config/betoch/db.env
/opt/betoch/bin/Betoch
```

If the database has no users, the application guides the user through creating the first administrator account. Otherwise, it opens the login screen.

## 7. Back Up the Database

To create a database backup, run:

```bash
mysqldump -u betoch_app -p betoch_db > betoch_db_backup.sql
```

MySQL prompts for the database user password. Keep the backup file in a secure location because it contains application data.
