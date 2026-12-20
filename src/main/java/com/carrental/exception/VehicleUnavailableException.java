package com.carrental.exception;

/** Thrown when a vehicle cannot be booked (double booking, maintenance, retired). */
public class VehicleUnavailableException extends RuntimeException {
    public VehicleUnavailableException(String message) {
        super(message);
    }
}
