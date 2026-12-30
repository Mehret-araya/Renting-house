# Betoch database setup

1. Execute `schema.sql` in MySQL 8.0.16 or later.
2. Execute `sample_data.sql` to add Addis Ababa neighborhoods and landmarks. It does not add users, so the first-admin screen remains available.
3. Configure `BETOCH_DB_USER` and `BETOCH_DB_PASSWORD` (optionally `BETOCH_DB_URL`, defaulting to `jdbc:mysql://localhost:3306/betoch_db`).
4. Start the application and use the first-admin setup view while the `users` table is empty.
5. For a demo landlord and listings, execute `demo_properties_after_admin_setup.sql` after creating the first admin.

The demo landlord credentials are for local demonstration only. Never use them in a deployed database.
