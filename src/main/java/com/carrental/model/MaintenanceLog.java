package com.carrental.model;

import com.carrental.exception.ValidationException;
import com.carrental.util.Validator;
import java.time.LocalDate;

/** One service or repair record of a vehicle. */
public class MaintenanceLog {
    private int id;
    private int vehicleId;
    private LocalDate serviceDate;
    private String description;
    private double cost;
    private MaintenanceStatus status;

    public MaintenanceLog(int vehicleId, LocalDate serviceDate, String description,
                          double cost, MaintenanceStatus status) {
        this.vehicleId = vehicleId;
        setServiceDate(serviceDate);
        setDescription(description);
        setCost(cost);
        setStatus(status);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getVehicleId() { return vehicleId; }

    public LocalDate getServiceDate() { return serviceDate; }
    public final void setServiceDate(LocalDate date) {
        if (date == null) {
            throw new ValidationException("Service date is required.");
        }
        this.serviceDate = date;
    }

    public String getDescription() { return description; }
    public final void setDescription(String description) {
        this.description = Validator.requireText(description, "Description");
    }

    public double getCost() { return cost; }
    public final void setCost(double cost) {
        this.cost = Validator.requireRange(cost, 0, 1_000_000, "Cost");
    }

    public MaintenanceStatus getStatus() { return status; }
    public final void setStatus(MaintenanceStatus status) {
        this.status = java.util.Objects.requireNonNull(status, "status");
    }
}
