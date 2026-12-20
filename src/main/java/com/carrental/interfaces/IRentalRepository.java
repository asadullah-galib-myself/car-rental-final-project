package com.carrental.interfaces;

import com.carrental.model.Rental;
import com.carrental.model.RentalStatus;
import java.time.LocalDate;
import java.util.List;

public interface IRentalRepository extends IRepository<Rental> {
    List<Rental> findByCustomer(int customerId);

    List<Rental> findByStatus(RentalStatus status);

    /** True if an open rental of the vehicle overlaps the period (excluding one rental id). */
    boolean hasConflict(int vehicleId, LocalDate start, LocalDate end, int excludeRentalId);
}
