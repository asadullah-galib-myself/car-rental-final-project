package com.carrental.service;

import com.carrental.exception.AuthenticationException;
import com.carrental.exception.ValidationException;
import com.carrental.exception.VehicleUnavailableException;
import com.carrental.interfaces.IRentalRepository;
import com.carrental.interfaces.IVehicleRepository;
import com.carrental.model.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;

/** Booking, approval and rental life cycle. */
public class RentalService {
    private final IRentalRepository rentals;
    private final IVehicleRepository vehicles;
    private final AccessPolicy policy;

    public RentalService(IRentalRepository rentals, IVehicleRepository vehicles, AccessPolicy policy) {
        this.rentals = rentals;
        this.vehicles = vehicles;
        this.policy = policy;
    }

    /** Live price shown while the customer picks dates. */
    public double estimate(int vehicleId, LocalDate start, LocalDate end) {
        checkPeriod(start, end);
        return loadVehicle(vehicleId).calculateRentalPrice(days(start, end));
    }

    public Rental book(User actor, int customerId, int vehicleId, LocalDate start, LocalDate end) {
        if (actor.getRole() == Role.CUSTOMER && actor.getId() != customerId) {
            throw new AuthenticationException("Customers can only book for themselves.");
        }
        checkPeriod(start, end);
        Vehicle vehicle = loadVehicle(vehicleId);
        if (vehicle.getStatus() != VehicleStatus.AVAILABLE) {
            throw new VehicleUnavailableException(
                    vehicle.getDisplayName() + " is not available (" + vehicle.getStatus() + ").");
        }
        if (rentals.hasConflict(vehicleId, start, end, 0)) {
            throw new VehicleUnavailableException(
                    vehicle.getDisplayName() + " is already booked for these dates.");
        }
        double price = vehicle.calculateRentalPrice(days(start, end));
        return rentals.add(new Rental(customerId, vehicleId, start, end, price));
    }

    public void approve(User actor, int rentalId) {
        Rental rental = requireStaffAccess(actor, rentalId);
        requireStatus(rental, RentalStatus.PENDING, "Only pending rentals can be approved.");
        if (rentals.hasConflict(rental.getVehicleId(), rental.getStartDate(), rental.getEndDate(), rentalId)) {
            throw new VehicleUnavailableException("The vehicle is already booked for these dates.");
        }
        rental.setApprovedBy(actor.getId());
        rental.setStatus(RentalStatus.APPROVED);
        rentals.update(rental);
    }

    /** Vehicle handed over to the customer. */
    public void startRental(User actor, int rentalId) {
        Rental rental = requireStaffAccess(actor, rentalId);
        requireStatus(rental, RentalStatus.APPROVED, "Only approved rentals can be started.");
        rental.setStatus(RentalStatus.ACTIVE);
        rentals.update(rental);
    }

    /** Vehicle returned. */
    public void completeRental(User actor, int rentalId) {
        Rental rental = requireStaffAccess(actor, rentalId);
        requireStatus(rental, RentalStatus.ACTIVE, "Only active rentals can be completed.");
        rental.setStatus(RentalStatus.COMPLETED);
        rentals.update(rental);
    }

    /** Customers cancel their own pending/approved bookings; staff can also reject or cancel. */
    public void cancel(User actor, int rentalId) {
        Rental rental = load(rentalId);
        if (actor.getRole() == Role.CUSTOMER) {
            if (rental.getCustomerId() != actor.getId()) {
                throw new AuthenticationException("This is not your rental.");
            }
            if (rental.getStatus() != RentalStatus.PENDING && rental.getStatus() != RentalStatus.APPROVED) {
                throw new ValidationException("Only pending or approved bookings can be cancelled.");
            }
        } else {
            requireStaffAccess(actor, rentalId);
        }
        if (!rental.isOpen()) {
            throw new ValidationException("This rental is already closed.");
        }
        rental.setStatus(RentalStatus.CANCELLED);
        rentals.update(rental);
    }

    public void deleteRental(User actor, int rentalId) {
        policy.requireAdmin(actor);
        rentals.delete(rentalId);
    }

    /** Rentals the user may see: own (customer), own groups (manager) or all (admin). */
    public List<Rental> findVisible(User actor) {
        return switch (actor.getRole()) {
            case CUSTOMER -> rentals.findByCustomer(actor.getId());
            case ADMIN -> rentals.findAll();
            case MANAGER -> {
                Set<Integer> ids = policy.visibleVehicleIds(actor);
                yield rentals.findAll().stream().filter(r -> ids.contains(r.getVehicleId())).toList();
            }
        };
    }

    public List<Rental> findVisible(User actor, RentalStatus status) {
        return findVisible(actor).stream().filter(r -> status == null || r.getStatus() == status).toList();
    }

    // ---- helpers ----

    private void checkPeriod(LocalDate start, LocalDate end) {
        if (start == null || end == null) {
            throw new ValidationException("Start and end dates are required.");
        }
        if (start.isBefore(LocalDate.now())) {
            throw new ValidationException("The start date cannot be in the past.");
        }
        if (!end.isAfter(start)) {
            throw new ValidationException("The end date must be after the start date.");
        }
    }

    private static int days(LocalDate start, LocalDate end) {
        return (int) ChronoUnit.DAYS.between(start, end);
    }

    private Rental load(int id) {
        return rentals.findById(id).orElseThrow(() -> new ValidationException("Rental not found."));
    }

    private Vehicle loadVehicle(int id) {
        return vehicles.findById(id).orElseThrow(() -> new ValidationException("Vehicle not found."));
    }

    private Rental requireStaffAccess(User actor, int rentalId) {
        Rental rental = load(rentalId);
        policy.requireGroupAccess(actor, loadVehicle(rental.getVehicleId()).getGroupId());
        return rental;
    }

    private static void requireStatus(Rental rental, RentalStatus expected, String message) {
        if (rental.getStatus() != expected) {
            throw new ValidationException(message);
        }
    }
}
