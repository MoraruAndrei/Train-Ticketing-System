package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.model.*;
import org.example.repository.BookingRepository;
import org.example.repository.StationRepository;
import org.example.repository.TrainRepository;
import org.example.repository.TrainStopRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final TrainRepository trainRepository;
    private final StationRepository stationRepository;
    private final EmailService emailService;
    private final TrainStopRepository trainStopRepository;


    private final FidelityService fidelityService;
    private final PriceCalculatorService priceCalculatorService;

    public Booking bookTicket(String customerName, String customerEmail, Long trainId, Long depStationId, Long arrStationId, Integer ticketsNeeded) {
        Train train = trainRepository.findById(trainId)
                .orElseThrow(() -> new RuntimeException("Trenul nu a fost găsit!"));

        Station departure = stationRepository.findById(depStationId).orElseThrow();
        Station arrival = stationRepository.findById(arrStationId).orElseThrow();

        List<TrainStop> trainStops = trainStopRepository.findAll().stream()
                .filter(stop -> stop.getTrain().getId().equals(trainId))
                .toList();

        Map<Long, Integer> stationOrderMap = trainStops.stream()
                .collect(Collectors.toMap(stop -> stop.getStation().getId(), TrainStop::getStopOrder));

        if (!stationOrderMap.containsKey(depStationId) || !stationOrderMap.containsKey(arrStationId)) {
            throw new RuntimeException("Acest tren nu oprește în ambele stații selectate.");
        }

        int requestedStartOrder = stationOrderMap.get(depStationId);
        int requestedEndOrder = stationOrderMap.get(arrStationId);

        if (requestedStartOrder >= requestedEndOrder) {
            throw new RuntimeException("Ruta invalidă. Stația de plecare trebuie să fie înaintea celei de sosire.");
        }

        List<Booking> existingBookings = bookingRepository.findAll().stream()
                .filter(b -> b.getTrain().getId().equals(trainId))
                .toList();

        for (int i = requestedStartOrder; i < requestedEndOrder; i++) {
            int currentSegmentStart = i;
            int currentSegmentEnd = i + 1;
            int ticketsSoldOnThisSegment = 0;

            for (Booking b : existingBookings) {
                int bookingStart = stationOrderMap.get(b.getDepartureStation().getId());
                int bookingEnd = stationOrderMap.get(b.getArrivalStation().getId());

                if (bookingStart < currentSegmentEnd && bookingEnd > currentSegmentStart) {
                    ticketsSoldOnThisSegment += b.getNumberOfTickets();
                }
            }

            if (ticketsSoldOnThisSegment + ticketsNeeded > train.getCapacity()) {
                throw new RuntimeException("Suprarezervare! Nu sunt destule locuri pe segmentul dintre opririle " + currentSegmentStart + " și " + currentSegmentEnd);
            }
        }


        LoyaltyStatus fidelity = fidelityService.getOrCreateStatus(customerEmail);
        double discount = fidelity.getDiscountPercentage();


        double finalPrice = priceCalculatorService.calculateFinalPrice(requestedStartOrder, requestedEndOrder, ticketsNeeded, discount);


        fidelityService.registerTrip(customerEmail);


        Booking newBooking = new Booking();
        newBooking.setCustomerName(customerName);
        newBooking.setCustomerEmail(customerEmail);
        newBooking.setTrain(train);


        newBooking.setFinalPrice(finalPrice);

        newBooking.setDepartureStation(departure);
        newBooking.setArrivalStation(arrival);
        newBooking.setNumberOfTickets(ticketsNeeded);


        String subject = "Confirmare Rezervare Bilete";
        String text = "Buna ziua " + customerName + ",\n\nAti rezervat cu succes " + ticketsNeeded +
                " bilet(e) pentru trenul " + train.getName() + ".\n" +
                "Reducere fidelitate aplicata: " + (discount * 100) + "%\n" +
                "Pret de plata: " + finalPrice + " RON\n\nDrum bun!";

        emailService.sendSimpleEmail(customerEmail, subject, text);

        return bookingRepository.save(newBooking);
    }
}