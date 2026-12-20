package com.carrental.repository;

import com.carrental.interfaces.IVehicleRepository;
import com.carrental.model.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** SQLite implementation of the vehicle repository (vehicles + electric_vehicles tables). */
public class VehicleRepository extends JdbcRepository implements IVehicleRepository {
    private static final String SELECT = "SELECT v.*, e.battery_kwh, e.battery_level, "
            + "(SELECT MAX(service_date) FROM maintenance_logs m WHERE m.vehicle_id = v.id AND m.status = 'COMPLETED') AS last_service, "
            + "(SELECT COALESCE(SUM(cost), 0) FROM maintenance_logs m WHERE m.vehicle_id = v.id AND m.status = 'COMPLETED') AS maint_cost "
            + "FROM vehicles v LEFT JOIN electric_vehicles e ON e.vehicle_id = v.id";

    private static final String INSERT = "INSERT INTO vehicles (type, group_id, make, model, year, license_plate, "
            + "daily_rate, discount_pct, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String UPDATE = "UPDATE vehicles SET group_id = ?, make = ?, model = ?, year = ?, "
            + "license_plate = ?, daily_rate = ?, discount_pct = ?, status = ? WHERE id = ?";

    private Vehicle map(ResultSet rs) throws SQLException {
        int group = rs.getInt("group_id");
        String make = rs.getString("make");
        String model = rs.getString("model");
        int year = rs.getInt("year");
        String plate = rs.getString("license_plate");
        double rate = rs.getDouble("daily_rate");
        double discount = rs.getDouble("discount_pct");
        Vehicle vehicle = switch (VehicleType.valueOf(rs.getString("type"))) {
            case ECONOMY -> new EconomyCar(group, make, model, year, plate, rate, discount);
            case LUXURY -> new LuxuryCar(group, make, model, year, plate, rate, discount);
            case SUV -> new SUV(group, make, model, year, plate, rate, discount);
            case ELECTRIC -> new ElectricCar(group, make, model, year, plate, rate, discount,
                    rs.getDouble("battery_kwh"), rs.getInt("battery_level"));
        };
        vehicle.setId(rs.getInt("id"));
        vehicle.setStatus(VehicleStatus.valueOf(rs.getString("status")));
        String lastService = rs.getString("last_service");
        if (lastService != null) {
            vehicle.setLastServiceDate(LocalDate.parse(lastService));
        }
        vehicle.setMaintenanceCost(rs.getDouble("maint_cost"));
        return vehicle;
    }

    @Override
    public Optional<Vehicle> findById(int id) {
        return queryOne(SELECT + " WHERE v.id = ?", ps -> ps.setInt(1, id), this::map);
    }

    @Override
    public List<Vehicle> findAll() {
        return query(SELECT + " ORDER BY v.id", NO_PARAMS, this::map);
    }

    @Override
    public List<Vehicle> findByGroup(int groupId) {
        return query(SELECT + " WHERE v.group_id = ? ORDER BY v.id", ps -> ps.setInt(1, groupId), this::map);
    }

    @Override
    public List<Vehicle> search(String text, VehicleType type, VehicleStatus status, Double maxDailyRate) {
        StringBuilder sql = new StringBuilder(SELECT + " WHERE 1 = 1");
        List<Object> params = new ArrayList<>();
        if (text != null && !text.isBlank()) {
            sql.append(" AND (v.make || ' ' || v.model LIKE ? OR v.license_plate LIKE ?)");
            String like = "%" + text.trim() + "%";
            params.add(like);
            params.add(like);
        }
        if (type != null) {
            sql.append(" AND v.type = ?");
            params.add(type.name());
        }
        if (status != null) {
            sql.append(" AND v.status = ?");
            params.add(status.name());
        }
        if (maxDailyRate != null) {
            sql.append(" AND v.daily_rate <= ?");
            params.add(maxDailyRate);
        }
        sql.append(" ORDER BY v.id");
        return query(sql.toString(), bindAll(params), this::map);
    }

    @Override
    public List<Vehicle> findAvailable(LocalDate start, LocalDate end) {
        return query(SELECT + " WHERE v.status = 'AVAILABLE' AND NOT EXISTS (SELECT 1 FROM rentals r "
                        + "WHERE r.vehicle_id = v.id AND r.status IN ('PENDING','APPROVED','ACTIVE') "
                        + "AND ? < r.end_date AND ? > r.start_date) ORDER BY v.id",
                ps -> {
                    ps.setString(1, start.toString());
                    ps.setString(2, end.toString());
                }, this::map);
    }

    @Override
    public boolean plateExists(String licensePlate, int excludeVehicleId) {
        return !query("SELECT 1 FROM vehicles WHERE license_plate = ? AND id <> ?", ps -> {
            ps.setString(1, licensePlate);
            ps.setInt(2, excludeVehicleId);
        }, rs -> 1).isEmpty();
    }

    @Override
    public Vehicle add(Vehicle vehicle) {
        store(vehicle, true);
        return vehicle;
    }

    @Override
    public void update(Vehicle vehicle) {
        store(vehicle, false);
    }

    @Override
    public void delete(int id) {
        execute("DELETE FROM vehicles WHERE id = ?", ps -> ps.setInt(1, id));
    }

    /** Writes the vehicle and its battery data in one transaction. */
    private void store(Vehicle v, boolean isNew) {
        try (Connection c = open()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(isNew ? INSERT : UPDATE,
                        Statement.RETURN_GENERATED_KEYS)) {
                    int i = 1;
                    if (isNew) {
                        ps.setString(i++, v.getType().name());
                    }
                    ps.setInt(i++, v.getGroupId());
                    ps.setString(i++, v.getMake());
                    ps.setString(i++, v.getModel());
                    ps.setInt(i++, v.getYear());
                    ps.setString(i++, v.getLicensePlate());
                    ps.setDouble(i++, v.getDailyRate());
                    ps.setDouble(i++, v.getDiscountPct());
                    ps.setString(i++, v.getStatus().name());
                    if (!isNew) {
                        ps.setInt(i, v.getId());
                    }
                    ps.executeUpdate();
                    if (isNew) {
                        try (ResultSet keys = ps.getGeneratedKeys()) {
                            keys.next();
                            v.setId(keys.getInt(1));
                        }
                    }
                }
                if (v instanceof ElectricCar ev) {
                    try (PreparedStatement ps = c.prepareStatement("INSERT OR REPLACE INTO electric_vehicles "
                            + "(vehicle_id, battery_kwh, battery_level) VALUES (?, ?, ?)")) {
                        ps.setInt(1, ev.getId());
                        ps.setDouble(2, ev.getBatteryCapacityKwh());
                        ps.setInt(3, ev.getBatteryLevel());
                        ps.executeUpdate();
                    }
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw translate(e);
        }
    }
}
