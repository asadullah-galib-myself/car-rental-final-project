package com.carrental.repository;

import com.carrental.interfaces.IVehicleGroupRepository;
import com.carrental.model.VehicleGroup;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class VehicleGroupRepository extends JdbcRepository implements IVehicleGroupRepository {
    private static final String SELECT =
            "SELECT id, name, manager_id, min_daily_rate, max_daily_rate, max_discount_pct FROM vehicle_groups";

    private VehicleGroup map(ResultSet rs) throws SQLException {
        VehicleGroup group = new VehicleGroup(rs.getString("name"), getInteger(rs, "manager_id"),
                rs.getDouble("min_daily_rate"), rs.getDouble("max_daily_rate"), rs.getDouble("max_discount_pct"));
        group.setId(rs.getInt("id"));
        return group;
    }

    @Override
    public Optional<VehicleGroup> findById(int id) {
        return queryOne(SELECT + " WHERE id = ?", ps -> ps.setInt(1, id), this::map);
    }

    @Override
    public List<VehicleGroup> findAll() {
        return query(SELECT + " ORDER BY id", NO_PARAMS, this::map);
    }

    @Override
    public List<VehicleGroup> findByManager(int managerId) {
        return query(SELECT + " WHERE manager_id = ? ORDER BY id", ps -> ps.setInt(1, managerId), this::map);
    }

    @Override
    public VehicleGroup add(VehicleGroup g) {
        int id = insert("INSERT INTO vehicle_groups (name, manager_id, min_daily_rate, max_daily_rate, "
                + "max_discount_pct) VALUES (?, ?, ?, ?, ?)", ps -> bindFields(ps, g));
        g.setId(id);
        return g;
    }

    @Override
    public void update(VehicleGroup g) {
        execute("UPDATE vehicle_groups SET name = ?, manager_id = ?, min_daily_rate = ?, max_daily_rate = ?, "
                + "max_discount_pct = ? WHERE id = ?", ps -> {
            bindFields(ps, g);
            ps.setInt(6, g.getId());
        });
    }

    private static void bindFields(java.sql.PreparedStatement ps, VehicleGroup g) throws SQLException {
        ps.setString(1, g.getName());
        setInteger(ps, 2, g.getManagerId());
        ps.setDouble(3, g.getMinDailyRate());
        ps.setDouble(4, g.getMaxDailyRate());
        ps.setDouble(5, g.getMaxDiscountPct());
    }

    @Override
    public void delete(int id) {
        execute("DELETE FROM vehicle_groups WHERE id = ?", ps -> ps.setInt(1, id));
    }
}
