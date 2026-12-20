# Entity relationship diagram

Paste the code between the fences into https://mermaid.live to export PNG/SVG for the report. GitHub renders it automatically.

```mermaid
erDiagram
    USERS ||--o{ VEHICLE_GROUPS : "manages"
    VEHICLE_GROUPS ||--o{ VEHICLES : "contains"
    VEHICLES ||--o| ELECTRIC_VEHICLES : "extends"
    USERS ||--o{ RENTALS : "rents (customer_id)"
    USERS |o--o{ RENTALS : "approves (approved_by)"
    VEHICLES ||--o{ RENTALS : "is rented in"
    VEHICLES ||--o{ MAINTENANCE_LOGS : "has"

    USERS {
        INTEGER id PK
        TEXT first_name
        TEXT last_name
        TEXT username UK "case-insensitive"
        TEXT password_hash "salted PBKDF2"
        TEXT role "ADMIN, MANAGER, CUSTOMER"
        TEXT email UK
        TEXT phone
    }
    VEHICLE_GROUPS {
        INTEGER id PK
        TEXT name UK
        INTEGER manager_id FK "ON DELETE SET NULL"
        REAL min_daily_rate "CHECK > 0"
        REAL max_daily_rate "CHECK >= min"
        REAL max_discount_pct "CHECK 0..50"
    }
    VEHICLES {
        INTEGER id PK
        INTEGER group_id FK "ON DELETE RESTRICT"
        TEXT type "ECONOMY, LUXURY, ELECTRIC, SUV"
        TEXT make
        TEXT model
        INTEGER year "CHECK 1990..2100"
        TEXT license_plate UK
        REAL daily_rate "CHECK > 0"
        REAL discount_pct "CHECK 0..50"
        TEXT status "AVAILABLE, MAINTENANCE, RETIRED"
    }
    ELECTRIC_VEHICLES {
        INTEGER vehicle_id PK, FK "ON DELETE CASCADE"
        REAL battery_kwh "CHECK > 0"
        INTEGER battery_level "CHECK 0..100"
    }
    RENTALS {
        INTEGER id PK
        INTEGER customer_id FK "ON DELETE RESTRICT"
        INTEGER vehicle_id FK "ON DELETE RESTRICT"
        INTEGER approved_by FK "ON DELETE SET NULL"
        TEXT start_date "valid date"
        TEXT end_date "CHECK > start_date"
        REAL total_price "CHECK >= 0"
        TEXT status "PENDING, APPROVED, ACTIVE, COMPLETED, CANCELLED"
    }
    MAINTENANCE_LOGS {
        INTEGER id PK
        INTEGER vehicle_id FK "ON DELETE CASCADE"
        TEXT service_date "valid date"
        TEXT description
        REAL cost "CHECK >= 0"
        TEXT status "SCHEDULED, COMPLETED, CANCELLED"
    }
```

## Normalization notes (3NF)

- Every table has a single-column primary key and only atomic values (1NF).
- No non-key column depends on part of a key (2NF); all keys are single columns.
- No non-key column depends on another non-key column (3NF). Customer and manager names are not copied into `rentals` or `vehicle_groups`; they are reached through foreign keys.
- Battery data exists only for electric cars, so it lives in its own table `electric_vehicles` (1:0..1) instead of nullable columns in `vehicles`.
- Whether a vehicle is currently rented is **derived** from `rentals`, not stored in `vehicles.status`, so the two cannot disagree.
- `rentals.total_price` is stored on purpose: it is the price agreed at booking time and must not change when the daily rate changes later.
- A database trigger (`trg_rental_overlap_insert` / `_update`) rejects overlapping open rentals of the same vehicle, so double booking is impossible even if application code is bypassed.
