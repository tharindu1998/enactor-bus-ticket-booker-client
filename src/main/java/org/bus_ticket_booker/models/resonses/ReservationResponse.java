package org.bus_ticket_booker.models.resonses;

import org.bus_ticket_booker.models.JourneyInfo;

import java.util.List;


public class ReservationResponse {

    private String reservationNumber;

    private List<String> seatNumbers; // bcz there can be multiple seats booked

    private JourneyInfo journeyInfo;

    private int totalPrice;

    public String getReservationNumber() {
        return reservationNumber;
    }

    public void setReservationNumber(String reservationNumber) {
        this.reservationNumber = reservationNumber;
    }

    public List<String> getSeatNumbers() {
        return seatNumbers;
    }

    public void setSeatNumbers(List<String> seatNumbers) {
        this.seatNumbers = seatNumbers;
    }

    public JourneyInfo getJourneyInfo() {
        return journeyInfo;
    }

    public void setJourneyInfo(JourneyInfo journeyInfo) {
        this.journeyInfo = journeyInfo;
    }

    public int getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(int totalPrice) {
        this.totalPrice = totalPrice;
    }
}