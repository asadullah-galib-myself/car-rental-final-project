package com.carrental.model;

import com.carrental.exception.ValidationException;
import com.carrental.util.Validator;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** A rental order. The return date is exclusive: it is free for the next customer. */
public class Rental {
    private int id;
    private int customerId;
    private int vehicleId;
    private Integer approvedBy;
    private LocalDate startDate;
    private LocalDate endDate;
    private double totalPrice;
    private RentalStatus status = RentalStatus.PENDING;

    public Rental(int customerId, int vehicleId, LocalDate startDate, LocalDate endDate, double totalPrice) {
        this.customerId = customerId;
        this.vehicleId = vehicleId;
        setPeriod(startDate, endDate);
        setTotalPrice(totalPrice);
    }

    public final void setPeriod(LocalDate start, LocalDate end) {
        if (start == null || end == null) {
            throw new ValidationException("Start and end dates are required.");
        }
        if (!end.isAfter(start)) {
            throw new ValidationException("The end date must be after the start date.");
        }
        this.startDate = start;
        this.endDate = end;
    }

    public int getDays() {
        return (int) ChronoUnit.DAYS.between(startDate, endDate);
    }

    /** Open rentals block the vehicle for the period. */
    public boolean isOpen() {
        return status == RentalStatus.PENDING || status == RentalStatus.APPROVED
                || status == RentalStatus.ACTIVE;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCustomerId() { return customerId; }
    public int getVehicleId() { return vehicleId; }

    public Integer getApprovedBy() { return approvedBy; }
    public void setApprovedBy(Integer approvedBy) { this.approvedBy = approvedBy; }

    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }

    public double getTotalPrice() { return totalPrice; }
    public final void setTotalPrice(double price) {
        this.totalPrice = Validator.requireRange(price, 0, 1_000_000, "Total price");
    }

    public RentalStatus getStatus() { return status; }
    public void setStatus(RentalStatus status) {
        this.status = java.util.Objects.requireNonNull(status, "status");
    }
}
