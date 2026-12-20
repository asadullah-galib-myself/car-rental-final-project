# Class diagrams

Paste the code between the fences into https://mermaid.live to export PNG/SVG for the report. GitHub renders them automatically.

## 1. Domain model (User and Vehicle hierarchies, interfaces)

```mermaid
classDiagram
    direction TB

    class User {
        <<abstract>>
        -int id
        -String firstName
        -String lastName
        -String username
        -String passwordHash
        -String email
        -String phone
        +getRole() Role*
        +getRolePermissions() String*
        +showInformation() String*
        +canEditPricing(group, rate, discount) boolean*
        +defaultUsername(firstName)$ String
        +defaultPassword(lastName)$ String
        +getFullName() String
    }
    class Administrator
    class Manager
    class Customer
    User <|-- Administrator
    User <|-- Manager
    User <|-- Customer

    class IMaintainable {
        <<interface>>
        +getLastServiceDate() LocalDate
        +isMaintenanceDue() boolean
        +getMaintenanceCost() double
        +scheduleMaintenance(date, description, cost) MaintenanceLog
    }
    class IChargeable {
        <<interface>>
        +getBatteryLevel() int
        +getBatteryCapacityKwh() double
        +calculateChargingCost(targetLevel) double
        +chargeVehicle(targetLevel) void
    }

    class Vehicle {
        <<abstract>>
        -int id
        -int groupId
        -String make
        -String model
        -int year
        -String licensePlate
        -double dailyRate
        -double discountPct
        -VehicleStatus status
        -LocalDate lastServiceDate
        -double maintenanceCost
        +getType() VehicleType*
        +calculateRentalPrice(days) double*
        +getServiceIntervalDays() int*
        #discountedBase(days) double
        +showInformation() String
        +isMaintenanceDue() boolean
        +scheduleMaintenance(date, description, cost) MaintenanceLog
    }
    class EconomyCar {
        +calculateRentalPrice(days) double
    }
    class LuxuryCar {
        +calculateRentalPrice(days) double
    }
    class SUV {
        +calculateRentalPrice(days) double
    }
    class ElectricCar {
        -double batteryCapacityKwh
        -int batteryLevel
        +calculateRentalPrice(days) double
        +calculateChargingCost(targetLevel) double
        +chargeVehicle(targetLevel) void
    }
    Vehicle <|-- EconomyCar
    Vehicle <|-- LuxuryCar
    Vehicle <|-- SUV
    Vehicle <|-- ElectricCar
    Vehicle ..|> IMaintainable
    ElectricCar ..|> IChargeable

    class VehicleGroup {
        -int id
        -String name
        -Integer managerId
        -double minDailyRate
        -double maxDailyRate
        -double maxDiscountPct
        +isRateAllowed(rate) boolean
        +isDiscountAllowed(pct) boolean
    }
    class Rental {
        -int id
        -LocalDate startDate
        -LocalDate endDate
        -double totalPrice
        -RentalStatus status
        +getDays() int
        +isOpen() boolean
    }
    class MaintenanceLog {
        -int id
        -LocalDate serviceDate
        -String description
        -double cost
        -MaintenanceStatus status
    }

    Manager "0..1" --> "0..*" VehicleGroup : manages
    VehicleGroup "1" --> "0..*" Vehicle : contains
    Customer "1" --> "0..*" Rental : places
    Vehicle "1" --> "0..*" Rental : is rented in
    Vehicle "1" --> "0..*" MaintenanceLog : has
```

## 2. Layers and dependency inversion

Services depend only on repository **interfaces**; `AppContext` is the only class that creates the JDBC implementations.

```mermaid
classDiagram
    direction LR

    class UI {
        LoginDialog
        Admin / Manager / Customer frames
        Panels and dialogs
    }
    class AppContext {
        +auth() AuthService
        +users() UserService
        +vehicles() VehicleService
        +rentals() RentalService
        +maintenance() MaintenanceService
    }
    class AccessPolicy
    class AuthService
    class UserService
    class VehicleService
    class RentalService
    class MaintenanceService

    class IRepository~T~ {
        <<interface>>
        +findById(id) Optional
        +findAll() List
        +add(entity) T
        +update(entity) void
        +delete(id) void
    }
    class IUserRepository {
        <<interface>>
    }
    class IVehicleGroupRepository {
        <<interface>>
    }
    class IVehicleRepository {
        <<interface>>
    }
    class IRentalRepository {
        <<interface>>
    }
    class IMaintenanceRepository {
        <<interface>>
    }

    class JdbcRepository {
        <<abstract>>
        #query(sql, binder, mapper) List
        #execute(sql, binder) int
        #insert(sql, binder) int
        #translate(SQLException) RuntimeException
    }
    class UserRepository
    class VehicleGroupRepository
    class VehicleRepository
    class RentalRepository
    class MaintenanceRepository

    UI --> AppContext
    AppContext --> AuthService
    AppContext --> UserService
    AppContext --> VehicleService
    AppContext --> RentalService
    AppContext --> MaintenanceService

    UserService --> AccessPolicy
    VehicleService --> AccessPolicy
    RentalService --> AccessPolicy
    MaintenanceService --> AccessPolicy

    AuthService --> IUserRepository
    UserService --> IUserRepository
    VehicleService --> IVehicleRepository
    VehicleService --> IVehicleGroupRepository
    RentalService --> IRentalRepository
    RentalService --> IVehicleRepository
    MaintenanceService --> IMaintenanceRepository
    MaintenanceService --> IVehicleRepository
    AccessPolicy --> IVehicleGroupRepository
    AccessPolicy --> IVehicleRepository

    IUserRepository --|> IRepository
    IVehicleGroupRepository --|> IRepository
    IVehicleRepository --|> IRepository
    IRentalRepository --|> IRepository
    IMaintenanceRepository --|> IRepository

    UserRepository ..|> IUserRepository
    VehicleGroupRepository ..|> IVehicleGroupRepository
    VehicleRepository ..|> IVehicleRepository
    RentalRepository ..|> IRentalRepository
    MaintenanceRepository ..|> IMaintenanceRepository

    JdbcRepository <|-- UserRepository
    JdbcRepository <|-- VehicleGroupRepository
    JdbcRepository <|-- VehicleRepository
    JdbcRepository <|-- RentalRepository
    JdbcRepository <|-- MaintenanceRepository
```
