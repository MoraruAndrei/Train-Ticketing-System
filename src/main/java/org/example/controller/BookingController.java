package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.dto.BookingRequest;
import org.example.model.Booking;
import org.example.service.BookingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping("/book")
    public ResponseEntity<?> bookTicket(@RequestBody BookingRequest request) {
        try {
            Booking booking = bookingService.bookTicket(
                    request.getCustomerName(),
                    request.getCustomerEmail(),
                    request.getTrainId(),
                    request.getDepartureStationId(),
                    request.getArrivalStationId(),
                    request.getNumberOfTickets()
            );
            return ResponseEntity.ok(booking);
        } catch (RuntimeException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}