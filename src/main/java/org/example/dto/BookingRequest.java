package org.example.dto;

import lombok.Data;

@Data
public class BookingRequest {
    private String customerName;
    private String customerEmail;
    private Long trainId;
    private Long departureStationId;
    private Long arrivalStationId;
    private Integer numberOfTickets;
}