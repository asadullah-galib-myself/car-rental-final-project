package com.carrental.repository;

import com.carrental.interfaces.IRentalRepository;
import com.carrental.model.Rental;
import com.carrental.model.RentalStatus;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class RentalRepository extends JdbcRepository implements IRentalRepository {
    private static final String SELECT = "SELECT id, customer_id, vehicle_id, approved_by, start_date, "
            + "end_date, total_price, status FROM rentals";

    private Rental map(ResultSet rs) throws SQLException {
        Rental rental = new Rental(rs.getInt("customer_id"), rs.getInt("vehicle_id"),
                LocalDate.parse(rs.getString("start_date")), LocalDate.parse(rs.getString("end_date")),
                rs.getDouble("total_price"));
        rental.setId(rs.getInt("id"));
        rental.setApprovedBy(getInteger(rs, "approved_by"));
        rental.setStatus(RentalStatus.valueOf(rs.getString("status")));
        return rental;
    }

    @Override
    public Optional<Rental> findById(int id) {
        return queryOne(SELECT + " WHERE id = ?", ps -> ps.setInt(1, id), this::map);
    }

    @Override
    public List<Rental> findAll() {
        return query(SELECT + " ORDER BY start_date DESC, id DESC", NO_PARAMS, this::map);
    }

    @Override
    public List<Rental> findByCustomer(int customerId) {
        return query(SELECT + " WHERE customer_id = ? ORDER BY start_date DESC, id DESC",
                ps -> ps.setInt(1, customerId), this::map);
    }

    @Override
    public List<Rental> findByStatus(RentalStatus status) {
        return query(SELECT + " WHERE status = ? ORDER BY start_date DESC, id DESC",
                ps -> ps.setString(1, status.name()), this::map);
    }

    @Override
    public boolean hasConflict(int vehicleId, LocalDate start, LocalDate end, int excludeRentalId) {
        return !query("SELECT 1 FROM rentals WHERE vehicle_id = ? AND id <> ? "
                + "AND status IN ('PENDING','APPROVED','ACTIVE') AND ? < end_date AND ? > start_date", ps -> {
            ps.setInt(1, vehicleId);
            ps.setInt(2, excludeRentalId);
            ps.setString(3, start.toString());
            ps.setString(4, end.toString());
        }, rs -> 1).isEmpty();
    }

    @Override
    public Rental add(Rental r) {
        int id = insert("INSERT INTO rentals (customer_id, vehicle_id, approved_by, start_date, end_date, "
                + "total_price, status) VALUES (?, ?, ?, ?, ?, ?, ?)", ps -> {
            ps.setInt(1, r.getCustomerId());
            ps.setInt(2, r.getVehicleId());
            setInteger(ps, 3, r.getApprovedBy());
            ps.setString(4, r.getStartDate().toString());
            ps.setString(5, r.getEndDate().toString());
            ps.setDouble(6, r.getTotalPrice());
            ps.setString(7, r.getStatus().name());
        });
        r.setId(id);
        return r;
    }

    @Override
    public void update(Rental r) {
        execute("UPDATE rentals SET approved_by = ?, start_date = ?, end_date = ?, total_price = ?, "
                + "status = ? WHERE id = ?", ps -> {
            setInteger(ps, 1, r.getApprovedBy());
            ps.setString(2, r.getStartDate().toString());
            ps.setString(3, r.getEndDate().toString());
            ps.setDouble(4, r.getTotalPrice());
            ps.setString(5, r.getStatus().name());
            ps.setInt(6, r.getId());
        });
    }

    @Override
    public void delete(int id) {
        execute("DELETE FROM rentals WHERE id = ?", ps -> ps.setInt(1, id));
    }
}
