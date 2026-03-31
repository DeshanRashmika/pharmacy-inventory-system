# Pharmacy Inventory Management System

A JavaFX + MySQL desktop app for basic pharmacy inventory management.

## Implemented Working Flows

- Login and route to dashboard (`Deshan` / `1234`)
- Dashboard medicine table load from database
- Dashboard summary cards (total, low stock, expiring)
- Add medicine modal with validation and save to DB
- Inventory page with:
  - live search
  - category/status/expiry filters
  - low-stock and expired toggles
  - stat cards and record counts

## Tech Stack

- Java 22
- JavaFX 19
- Maven
- MySQL

## Database Setup

1. Create database:

```sql
CREATE DATABASE pharmacy_inventory;
```

2. Run `schema.sql` from project root.

3. Update DB credentials in `src/main/java/edu/icet/ecom/db/DbConnection.java` if needed.

## Run

```powershell
mvn clean compile
mvn javafx:run
```

If `javafx:run` is not configured in your IDE, run `edu.icet.ecom.Main` directly.

## Default Login

- Username: `Deshan`
- Password: `1234`

## Notes

- Some modules (`Sales`, `Suppliers`, `Reports`) are UI placeholders and can be extended next.
- FXML files still use mixed JavaFX namespace versions in a few views; align to `19` for cleaner startup logs.

