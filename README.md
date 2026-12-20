# Car Rental System

Desktop application for a car rental company, written in **Java 21** with **Swing** (FlatLaf look and feel) and an **SQLite** database accessed through **JDBC**. Practice assignment for Object-Oriented Programming at Vilnius kolegija (VIKO).

There are three user levels (administrator, fleet manager, customer), electric and luxury vehicles with their own price rules, live price calculation, double-booking protection and maintenance tracking.

## Features

| Role | What the user can do |
|---|---|
| **Administrator** | Full CRUD, search and filter for users, vehicles, rentals and maintenance. Creates bookings for customers, resets passwords. |
| **Fleet manager** | Sees only the vehicle groups assigned to them. Adjusts prices and discounts within the group limits, approves/rejects/hands over/completes rentals, schedules maintenance, charges electric cars. |
| **Customer** | Searches and filters free vehicles for a period, sees the estimated price, books a vehicle, views and cancels own bookings, edits own profile. |

### Automatic login generation

When a manager or customer is registered, the login is created automatically:

* username = **first name**
* password = **last name**

The registration dialog previews the generated login while typing. If the first name is already taken, a number is added (`Jonas`, `Jonas2`, ...). Passwords are stored as salted PBKDF2 hashes.

### Price rules (`calculateRentalPrice`)

The manager's discount is applied first, then the type-specific rule:

| Type | Rule | Service interval |
|---|---|---|
| `EconomyCar` | 10% off for 7 or more days | 180 days |
| `LuxuryCar` | +20% luxury surcharge | 120 days |
| `ElectricCar` | -5% eco discount, +10 EUR charging fee | 365 days |
| `SUV` | +10% mileage factor, +12 EUR per day insurance | 150 days |

The return day is not charged and is free for the next customer.

## Seeded accounts

| Role | Username | Password |
|---|---|---|
| Administrator | `admin` | `admin123` |
| Manager (City, Electric) | `Jonas` | `Jonaitis` |
| Manager (Premium, Family SUV) | `Ruta` | `Kazlauske` |
| Customer | `Petras` | `Petraitis` |
| Customer | `Egle` | `Vaitkute` |

Sample data also contains vehicles of all four types, past/active/pending rentals and maintenance logs.

## Requirements

* JDK 21 or newer
* Maven 3.9+ (VS Code Java extensions and IntelliJ include it)

## Run

**In an IDE (VS Code, IntelliJ, Eclipse):** open the project folder as a Maven project and run `com.carrental.Main`. The database file `car_rental.db` is created and filled automatically on the first start. VS Code users can use the included launch configuration.

**From the command line:**

```
mvn package
java -jar target/car-rental-1.0.0.jar
```

To reset the data, close the application and delete `car_rental.db`.

## Project structure

```
car-rental/
├── pom.xml
├── docs/                      class diagram, ERD, method summary, report outline
└── src/main/
    ├── java/com/carrental/
    │   ├── Main.java          entry point
    │   ├── AppContext.java    composition root (creates repositories and services)
    │   ├── model/             User hierarchy, Vehicle hierarchy, Rental, MaintenanceLog, enums
    │   ├── interfaces/        IChargeable, IMaintainable, IRepository and specific repositories
    │   ├── repository/        JDBC implementations (PreparedStatement only)
    │   ├── service/           business logic and access rules
    │   ├── ui/                Swing frames, panels and dialogs
    │   ├── exception/         ValidationException, DatabaseException, ...
    │   └── util/              database connection/initializer, Validator, PasswordHasher
    └── resources/
        ├── db/init_database.sql   schema and sample data
        └── images/                role images and logo
```

## OOP and SOLID in this project

| Principle | Where |
|---|---|
| Encapsulation | Private fields with validating setters in all model classes. |
| Inheritance | `User` -> `Administrator`, `Manager`, `Customer`; `Vehicle` -> `EconomyCar`, `LuxuryCar`, `SUV`, `ElectricCar`. |
| Polymorphism | `calculateRentalPrice()`, `showInformation()`, `getRolePermissions()`, `canEditPricing()`. |
| Abstraction | `IRepository<T>` and specific repository interfaces; `IChargeable`, `IMaintainable`. |
| Single responsibility | UI has no SQL or price math; services hold rules; repositories hold SQL; `AccessPolicy` holds permission checks. |
| Open/closed | A new vehicle type is a new subclass; services and UI need no change in pricing. |
| Liskov | Any `Vehicle`/`User` subclass can be used where the base type is expected. |
| Interface segregation | Only electric cars implement `IChargeable`; small repository interfaces. |
| Dependency inversion | Services depend on repository interfaces; only `AppContext` knows the JDBC classes. |

## Database

Six tables in 3NF: `users`, `vehicle_groups`, `vehicles`, `electric_vehicles`, `rentals`, `maintenance_logs`, with primary keys, foreign keys (`ON DELETE` rules), `UNIQUE` (username, e-mail, license plate, group name) and `CHECK` constraints (positive rates, valid dates, battery 0-100). Triggers reject overlapping rentals of one vehicle. See [docs/erd.md](docs/erd.md) and [src/main/resources/db/init_database.sql](src/main/resources/db/init_database.sql).

## Error handling

Custom exceptions (`ValidationException`, `AuthenticationException`, `VehicleUnavailableException`, `DatabaseException`) are converted into friendly dialogs. Users never see stack traces.

## Documentation

* [Class diagrams](docs/class-diagram.md)
* [ERD](docs/erd.md)
* [Method purpose summary](docs/method-summary.md)

## Author

Md Asaduj Jaman, Vilnius kolegija (VIKO), Object-Oriented Programming practice.
