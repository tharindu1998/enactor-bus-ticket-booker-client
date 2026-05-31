package org.bus_ticket_booker.client;

import java.util.List;

public class SimulationResult {

    private final int userId;

    private final boolean success;

    private final String message;

    private final String reservationNumber;

    private final List<String> seatNumbers;

    public SimulationResult(int userId, boolean success, String message, String reservationNumber, List<String> seatNumbers) {
        this.userId = userId;
        this.success = success;
        this.message = message;
        this.reservationNumber = reservationNumber;
        this.seatNumbers = seatNumbers;
    }

    public static SimulationResult success(int userId, String reservationNumber, List<String> seatNumbers) {
        return new SimulationResult(userId, true, "Reservation successful", reservationNumber, seatNumbers);
    }

    public static SimulationResult failure(int userId, String reason) {
        return new SimulationResult(userId, false, reason, null, null);
    }

    public int getUserId() {
        return userId;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public String getReservationNumber() {
        return reservationNumber;
    }

    public List<String> getSeatNumbers() {
        return seatNumbers;
    }
}
