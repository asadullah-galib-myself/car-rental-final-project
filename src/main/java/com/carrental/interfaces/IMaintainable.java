package com.carrental.interfaces;

import com.carrental.model.MaintenanceLog;
import java.time.LocalDate;

/** Capability of assets that need regular servicing. */
public interface IMaintainable {
    LocalDate getLastServiceDate();

    boolean isMaintenanceDue();

    /** Total cost of the completed maintenance records. */
    double getMaintenanceCost();

    /** Creates a new scheduled maintenance record for this asset. */
    MaintenanceLog scheduleMaintenance(LocalDate date, String description, double estimatedCost);
}
