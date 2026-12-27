package com.healthconnect.appointment.exception;

/**
 * Thrown when a patient tries to book a doctor's time slot that is
 * already reserved by another (or the same) patient on the same date.
 */
public class SlotAlreadyBookedException extends RuntimeException {

    public SlotAlreadyBookedException(String message) {
        super(message);
    }
}
