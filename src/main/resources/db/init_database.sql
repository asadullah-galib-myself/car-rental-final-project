CREATE TABLE IF NOT EXISTS users (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    first_name    TEXT NOT NULL CHECK (length(trim(first_name)) > 0),
    last_name     TEXT NOT NULL CHECK (length(trim(last_name)) > 0),
    username      TEXT NOT NULL UNIQUE COLLATE NOCASE,
    password_hash TEXT NOT NULL,
    role          TEXT NOT NULL CHECK (role IN ('ADMIN','MANAGER','CUSTOMER')),
    email         TEXT UNIQUE,
    phone         TEXT
);
--@@
CREATE TABLE IF NOT EXISTS vehicle_groups (
    id               INTEGER PRIMARY KEY AUTOINCREMENT,
    name             TEXT NOT NULL UNIQUE,
    manager_id       INTEGER REFERENCES users(id) ON DELETE SET NULL,
    min_daily_rate   REAL NOT NULL CHECK (min_daily_rate > 0),
    max_daily_rate   REAL NOT NULL,
    max_discount_pct REAL NOT NULL CHECK (max_discount_pct BETWEEN 0 AND 50),
    CHECK (max_daily_rate >= min_daily_rate)
);
--@@
CREATE TABLE IF NOT EXISTS vehicles (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    group_id      INTEGER NOT NULL REFERENCES vehicle_groups(id) ON DELETE RESTRICT,
    type          TEXT NOT NULL CHECK (type IN ('ECONOMY','LUXURY','ELECTRIC','SUV')),
    make          TEXT NOT NULL,
    model         TEXT NOT NULL,
    year          INTEGER NOT NULL CHECK (year BETWEEN 1990 AND 2100),
    license_plate TEXT NOT NULL UNIQUE COLLATE NOCASE,
    daily_rate    REAL NOT NULL CHECK (daily_rate > 0),
    discount_pct  REAL NOT NULL DEFAULT 0 CHECK (discount_pct BETWEEN 0 AND 50),
    status        TEXT NOT NULL DEFAULT 'AVAILABLE'
                  CHECK (status IN ('AVAILABLE','MAINTENANCE','RETIRED'))
);
--@@
CREATE TABLE IF NOT EXISTS electric_vehicles (
    vehicle_id    INTEGER PRIMARY KEY REFERENCES vehicles(id) ON DELETE CASCADE,
    battery_kwh   REAL NOT NULL CHECK (battery_kwh > 0),
    battery_level INTEGER NOT NULL CHECK (battery_level BETWEEN 0 AND 100)
);
--@@
CREATE TABLE IF NOT EXISTS rentals (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    customer_id INTEGER NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    vehicle_id  INTEGER NOT NULL REFERENCES vehicles(id) ON DELETE RESTRICT,
    approved_by INTEGER REFERENCES users(id) ON DELETE SET NULL,
    start_date  TEXT NOT NULL CHECK (start_date IS date(start_date)),
    end_date    TEXT NOT NULL CHECK (end_date IS date(end_date)),
    total_price REAL NOT NULL CHECK (total_price >= 0),
    status      TEXT NOT NULL DEFAULT 'PENDING'
                CHECK (status IN ('PENDING','APPROVED','ACTIVE','COMPLETED','CANCELLED')),
    CHECK (end_date > start_date)
);
--@@
CREATE TABLE IF NOT EXISTS maintenance_logs (
    id           INTEGER PRIMARY KEY AUTOINCREMENT,
    vehicle_id   INTEGER NOT NULL REFERENCES vehicles(id) ON DELETE CASCADE,
    service_date TEXT NOT NULL CHECK (service_date IS date(service_date)),
    description  TEXT NOT NULL,
    cost         REAL NOT NULL DEFAULT 0 CHECK (cost >= 0),
    status       TEXT NOT NULL CHECK (status IN ('SCHEDULED','COMPLETED','CANCELLED'))
);
--@@
CREATE TRIGGER IF NOT EXISTS trg_rental_overlap_insert
BEFORE INSERT ON rentals WHEN NEW.status IN ('PENDING','APPROVED','ACTIVE')
BEGIN
    SELECT RAISE(ABORT, 'DOUBLE_BOOKING') WHERE EXISTS (
        SELECT 1 FROM rentals WHERE vehicle_id = NEW.vehicle_id
        AND status IN ('PENDING','APPROVED','ACTIVE')
        AND NEW.start_date < end_date AND NEW.end_date > start_date);
END;
--@@
CREATE TRIGGER IF NOT EXISTS trg_rental_overlap_update
BEFORE UPDATE ON rentals WHEN NEW.status IN ('PENDING','APPROVED','ACTIVE')
BEGIN
    SELECT RAISE(ABORT, 'DOUBLE_BOOKING') WHERE EXISTS (
        SELECT 1 FROM rentals WHERE vehicle_id = NEW.vehicle_id AND id <> OLD.id
        AND status IN ('PENDING','APPROVED','ACTIVE')
        AND NEW.start_date < end_date AND NEW.end_date > start_date);
END;
--SEED
INSERT INTO users (id, first_name, last_name, username, password_hash, role, email) VALUES
 (1,'System','Admin','admin','PLAIN:admin123','ADMIN','admin@rental.lt'),
 (2,'Jonas','Jonaitis','Jonas','PLAIN:Jonaitis','MANAGER','jonas@rental.lt'),
 (3,'Ruta','Kazlauske','Ruta','PLAIN:Kazlauske','MANAGER','ruta@rental.lt'),
 (4,'Petras','Petraitis','Petras','PLAIN:Petraitis','CUSTOMER','petras@mail.lt'),
 (5,'Egle','Vaitkute','Egle','PLAIN:Vaitkute','CUSTOMER','egle@mail.lt');
--@@
INSERT INTO vehicle_groups (id, name, manager_id, min_daily_rate, max_daily_rate, max_discount_pct) VALUES
 (1,'City',2,20,60,20), (2,'Premium',3,80,250,10), (3,'Electric',2,40,120,15), (4,'Family SUV',3,45,130,15);
--@@
INSERT INTO vehicles (id, group_id, type, make, model, year, license_plate, daily_rate, discount_pct, status) VALUES
 (1,1,'ECONOMY','Toyota','Yaris',2023,'ABC123',32,0,'AVAILABLE'),
 (2,1,'ECONOMY','Skoda','Fabia',2022,'DEF456',29,5,'AVAILABLE'),
 (3,2,'LUXURY','BMW','7 Series',2024,'LUX001',160,0,'AVAILABLE'),
 (4,3,'ELECTRIC','Tesla','Model 3',2024,'EV0001',75,0,'AVAILABLE'),
 (5,3,'ELECTRIC','Nissan','Leaf',2023,'EV0002',55,10,'AVAILABLE'),
 (6,4,'SUV','Volvo','XC60',2023,'SUV777',90,0,'MAINTENANCE');
--@@
INSERT INTO electric_vehicles (vehicle_id, battery_kwh, battery_level) VALUES (4,60,85), (5,40,35);
--@@
INSERT INTO rentals (customer_id, vehicle_id, approved_by, start_date, end_date, total_price, status) VALUES
 (4,1,2,date('now','-30 day'),date('now','-25 day'),160,'COMPLETED'),
 (5,3,3,date('now','-1 day'),date('now','+3 day'),768,'ACTIVE'),
 (4,4,NULL,date('now','+7 day'),date('now','+10 day'),225,'PENDING');
--@@
INSERT INTO maintenance_logs (vehicle_id, service_date, description, cost, status) VALUES
 (1,date('now','-60 day'),'Oil and filter change',85,'COMPLETED'),
 (6,date('now'),'Brake pad replacement',220,'SCHEDULED');
