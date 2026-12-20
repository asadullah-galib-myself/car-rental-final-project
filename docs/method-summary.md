# Method purpose summary

Use these tables for the "purpose of the methods" section of the report.

## Model - users

| Class.method | Purpose |
|---|---|
| `User` (abstract) | Base class with private fields and validating setters (names must not be empty, e-mail and phone must match a pattern). |
| `User.getRole()` | Returns the role of the concrete subclass. |
| `User.getRolePermissions()` | Text describing what the role may do (polymorphic; shown in each window header). |
| `User.showInformation()` | One-line description of the user; each subclass formats it differently (polymorphism). |
| `User.canEditPricing(group, rate, discount)` | Decides if the user may set a price: admin any valid price, manager only inside the limits of an own group, customer never. |
| `User.defaultUsername(firstName)` / `defaultPassword(lastName)` | Login generation rule: username = first name, password = last name. |
| `Administrator`, `Manager`, `Customer` | Concrete roles; they implement the abstract methods above. |

## Model - vehicles

| Class.method | Purpose |
|---|---|
| `Vehicle` (abstract) | Base class of the fleet. Validating setters reject negative rates, discounts outside 0-50, invalid plates and years. |
| `Vehicle.calculateRentalPrice(days)` | Abstract; each subclass applies its own price rule (polymorphism). |
| `Vehicle.discountedBase(days)` | Shared part of the price: daily rate x days with the manager's discount; rejects days < 1. |
| `Vehicle.getServiceIntervalDays()` | Abstract; days between services for this vehicle type. |
| `Vehicle.isMaintenanceDue()` | True if there is no completed service or the interval has passed (`IMaintainable`). |
| `Vehicle.scheduleMaintenance(date, description, cost)` | Validates the data and creates a scheduled `MaintenanceLog` (`IMaintainable`). |
| `EconomyCar.calculateRentalPrice` | 10% weekly discount for 7 or more days. Service interval 180 days. |
| `LuxuryCar.calculateRentalPrice` | 20% luxury surcharge. Service interval 120 days. |
| `SUV.calculateRentalPrice` | 10% mileage factor plus 12 EUR per day insurance. Service interval 150 days. |
| `ElectricCar.calculateRentalPrice` | 5% eco discount plus a 10 EUR charging fee. Service interval 365 days. |
| `ElectricCar.calculateChargingCost(target)` | kWh needed x 0.25 EUR (`IChargeable`). |
| `ElectricCar.chargeVehicle(target)` | Raises the battery level; rejects targets at or below the current level or above 100 (`IChargeable`). |

## Model - other

| Class.method | Purpose |
|---|---|
| `VehicleGroup.isRateAllowed(rate)` / `isDiscountAllowed(pct)` | Check a price or discount against the limits set by the administrator. |
| `Rental.setPeriod(start, end)` | Validates that both dates exist and the end is after the start. |
| `Rental.getDays()` | Number of rental days (the return date is not charged). |
| `Rental.isOpen()` | True for PENDING, APPROVED, ACTIVE (blocks the vehicle). |
| `MaintenanceLog` | One service record; setters validate date, text and non-negative cost. |

## Utilities and exceptions

| Class.method | Purpose |
|---|---|
| `Validator.requireText / requirePositive / requireRange / optionalEmail / optionalPhone` | Reusable input checks that throw `ValidationException`. |
| `PasswordHasher.hash / verify` | Salted PBKDF2 hashing and constant-time comparison. |
| `DatabaseConnection.getConnection()` | Opens a SQLite connection with foreign keys enabled. |
| `DatabaseInitializer.initialize()` | Creates the schema and loads sample data on first start, in one transaction; hashes the seed passwords. |
| `ValidationException` | Invalid input or violated business rule. |
| `AuthenticationException` | Wrong login or missing permission. |
| `VehicleUnavailableException` | Vehicle not bookable (double booking, maintenance, retired). |
| `DatabaseException` | Wraps unexpected SQL errors. |

## Repositories (JDBC, SQLite)

| Class.method | Purpose |
|---|---|
| `IRepository<T>` | Contract: `findById`, `findAll`, `add`, `update`, `delete`. Services depend on this, not on JDBC (Dependency Inversion). |
| `JdbcRepository.query / execute / insert` | Run parameterized `PreparedStatement`s and map rows to objects. |
| `JdbcRepository.translate(SQLException)` | Converts UNIQUE, FOREIGN KEY, CHECK and trigger errors into readable exceptions. |
| `UserRepository.search(text, role)` | Search by name, username or e-mail and filter by role. |
| `VehicleRepository.search(...)` | Filter by text, type, status and maximum rate. |
| `VehicleRepository.findAvailable(start, end)` | Vehicles that are AVAILABLE and have no overlapping open rental. |
| `VehicleRepository.add / update` | Write the vehicle and its battery data in one transaction. |
| `RentalRepository.hasConflict(...)` | Detects overlapping open rentals of one vehicle. |
| `MaintenanceRepository.findByVehicle / findByStatus` | Maintenance history queries. |

## Services (business logic)

| Class.method | Purpose |
|---|---|
| `AccessPolicy.requireAdmin / requireStaff / requireGroupAccess` | Central role and ownership checks; managers only reach their own groups. |
| `AuthService.login(username, password)` | Authenticates a user; same message for wrong name or password. |
| `UserService.previewCredentials(first, last)` | Shows the login that will be generated (used by the registration dialog). |
| `UserService.createUser / registerCustomer` | Create a user with the generated login; adds 2, 3... to the username if the first name is taken. |
| `UserService.updateUser / deleteUser / search` | Administrator CRUD; customers may edit only themselves; nobody can delete their own account. |
| `UserService.changeOwnPassword / resetPassword` | Password change with check of the old password; admin reset to the last name. |
| `VehicleService.search / browseAvailable` | Staff search (scoped by role) and customer search for a period. |
| `VehicleService.addVehicle / updateVehicle / deleteVehicle` | Fleet CRUD with permission, price-limit and unique-plate checks. |
| `VehicleService.setPricing(vehicleId, rate, discount)` | Manager adjusts price and discount within the group limits. |
| `VehicleService.chargingCost / chargeVehicle` | Preview and perform EV charging through `IChargeable`. |
| `VehicleService.getGroups / addGroup / updateGroup / deleteGroup` | Vehicle group management (group changes are administrator only). |
| `RentalService.estimate(vehicleId, start, end)` | Live price for the booking dialog. |
| `RentalService.book(...)` | Validates dates, status and conflicts, calculates the price, saves a PENDING rental. |
| `RentalService.approve / startRental / completeRental` | Staff workflow: PENDING -> APPROVED -> ACTIVE -> COMPLETED. |
| `RentalService.cancel` | Customer cancels own pending/approved booking; staff can reject or cancel. |
| `RentalService.findVisible(user)` | Own rentals (customer), own groups (manager) or all (admin). |
| `MaintenanceService.schedule / complete / cancel / delete` | Maintenance life cycle; completing frees a vehicle that was in maintenance. |
| `MaintenanceService.findDueVehicles(user)` | Vehicles whose service interval has passed. |

## User interface

| Class | Purpose |
|---|---|
| `Main` | Starts FlatLaf, prepares the database, shows login, opens the dashboard of the user's role. |
| `LoginDialog` | Login form and link to customer registration. |
| `AdminDashboardFrame`, `ManagerDashboardFrame`, `CustomerDashboardFrame` | Role windows built from reusable tab panels (extend `BaseDashboardFrame`). |
| `UserDialog` | Add/edit user; previews the generated login live. |
| `VehicleDialog` | Add/edit vehicle; battery fields only for electric cars. |
| `BookingDialog` | Book a vehicle with live price calculation. |
| `MaintenanceDialog`, `ChargeDialog` | Schedule maintenance; charge an EV with live cost. |
| `UsersPanel`, `VehiclesPanel`, `RentalsPanel`, `MaintenancePanel`, `BrowsePanel`, `ProfilePanel` | Tab contents with search, filter and action buttons. |
| `UiUtil.showError` | Converts exceptions into friendly dialogs; never shows a stack trace. |
