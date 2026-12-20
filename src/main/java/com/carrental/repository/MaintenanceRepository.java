package com.carrental.repository;

import com.carrental.interfaces.IMaintenanceRepository;
import com.carrental.model.MaintenanceLog;
import com.carrental.model.MaintenanceStatus;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class MaintenanceRepository extends JdbcRepository implements IMaintenanceRepository {
    private static final String SELECT =
            "SELECT id, vehicle_id, service_date, description, cost, status FROM maintenance_logs";

    private MaintenanceLog map(ResultSet rs) throws SQLException {
        MaintenanceLog log = new MaintenanceLog(rs.getInt("vehicle_id"), LocalDate.parse(rs.getString("service_date")),
                rs.getString("description"), rs.getDouble("cost"), MaintenanceStatus.valueOf(rs.getString("status")));
        log.setId(rs.getInt("id"));
        return log;
    }

    @Override
    public Optional<MaintenanceLog> findById(int id) {
        return queryOne(SELECT + " WHERE id = ?", ps -> ps.setInt(1, id), this::map);
    }

    @Override
    public List<MaintenanceLog> findAll() {
        return query(SELECT + " ORDER BY service_date DESC, id DESC", NO_PARAMS, this::map);
    }

    @Override
    public List<MaintenanceLog> findByVehicle(int vehicleId) {
        return query(SELECT + " WHERE vehicle_id = ? ORDER BY service_date DESC, id DESC",
                ps -> ps.setInt(1, vehicleId), this::map);
    }

    @Override
    public List<MaintenanceLog> findByStatus(MaintenanceStatus status) {
        return query(SELECT + " WHERE status = ? ORDER BY service_date DESC, id DESC",
                ps -> ps.setString(1, status.name()), this::map);
    }

    @Override
    public MaintenanceLog add(MaintenanceLog log) {
        int id = insert("INSERT INTO maintenance_logs (vehicle_id, service_date, description, cost, status) "
                + "VALUES (?, ?, ?, ?, ?)", ps -> {
            ps.setInt(1, log.getVehicleId());
            ps.setString(2, log.getServiceDate().toString());
            ps.setString(3, log.getDescription());
            ps.setDouble(4, log.getCost());
            ps.setString(5, log.getStatus().name());
        });
        log.setId(id);
        return log;
    }

    @Override
    public void update(MaintenanceLog log) {
        execute("UPDATE maintenance_logs SET service_date = ?, description = ?, cost = ?, status = ? WHERE id = ?",
                ps -> {
                    ps.setString(1, log.getServiceDate().toString());
                    ps.setString(2, log.getDescription());
                    ps.setDouble(3, log.getCost());
                    ps.setString(4, log.getStatus().name());
                    ps.setInt(5, log.getId());
                });
    }

    @Override
    public void delete(int id) {
        execute("DELETE FROM maintenance_logs WHERE id = ?", ps -> ps.setInt(1, id));
    }
}
