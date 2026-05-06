package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.model.Booking;
import org.example.model.Station;
import org.example.model.Train;
import org.example.model.TrainStop;
import org.example.repository.BookingRepository;
import org.example.repository.StationRepository;
import org.example.repository.TrainRepository;
import org.example.repository.TrainStopRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {


    private final StationRepository stationRepository;
    private final TrainRepository trainRepository;
    private final TrainStopRepository trainStopRepository;
    private final BookingRepository bookingRepository;
    private final EmailService emailService;

    public Station addStation(String name) {
        Station station = new Station();
        station.setName(name);
        return stationRepository.save(station);
    }


    public Train addTrain(String name, Integer capacity) {
        Train train = new Train();
        train.setName(name);
        train.setCapacity(capacity);
        return trainRepository.save(train);
    }


    public TrainStop addTrainStop(Long trainId, Long stationId, LocalDateTime arrival, LocalDateTime departure, Integer order) {
        Train train = trainRepository.findById(trainId)
                .orElseThrow(() -> new RuntimeException("Trenul nu a fost găsit!"));
        Station station = stationRepository.findById(stationId)
                .orElseThrow(() -> new RuntimeException("Stația nu a fost găsită!"));

        TrainStop stop = new TrainStop();
        stop.setTrain(train);
        stop.setStation(station);
        stop.setArrivalTime(arrival);
        stop.setDepartureTime(departure);
        stop.setStopOrder(order);

        return trainStopRepository.save(stop);

    }

    public void notifyTrainDelay(Long trainId, Integer delayMinutes) {
        Train train = trainRepository.findById(trainId)
                .orElseThrow(() -> new RuntimeException("Trenul nu a fost găsit!"));


        List<Booking> affectedBookings = bookingRepository.findAll().stream()
                .filter(b -> b.getTrain().getId().equals(trainId))
                .toList();


        for (Booking booking : affectedBookings) {
            String subject = "Notificare Întârziere Tren: " + train.getName();
            String text = "Ne cerem scuze, dar trenul dumneavoastră " + train.getName() +
                    " are o întârziere estimată de " + delayMinutes + " minute.";
            emailService.sendSimpleEmail(booking.getCustomerEmail(), subject, text);
        }
    }
}