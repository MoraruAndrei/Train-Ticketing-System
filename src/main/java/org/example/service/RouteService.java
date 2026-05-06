package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.dto.RouteResponse;
import org.example.model.TrainStop;
import org.example.repository.TrainStopRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RouteService {

    private final TrainStopRepository trainStopRepository;

    public List<RouteResponse> findRoutes(Long departureStationId, Long arrivalStationId) {
        List<RouteResponse> possibleRoutes = new ArrayList<>();


        List<TrainStop> allStops = trainStopRepository.findAll();


        List<TrainStop> departures = allStops.stream()
                .filter(stop -> stop.getStation().getId().equals(departureStationId))
                .toList();

        List<TrainStop> arrivals = allStops.stream()
                .filter(stop -> stop.getStation().getId().equals(arrivalStationId))
                .toList();

        for (TrainStop dep : departures) {
            for (TrainStop arr : arrivals) {

                if (dep.getTrain().getId().equals(arr.getTrain().getId()) && dep.getStopOrder() < arr.getStopOrder()) {
                    possibleRoutes.add(new RouteResponse(
                            "DIRECT",
                            "Trenul " + dep.getTrain().getName(),
                            "N/A",
                            dep.getDepartureTime(),
                            arr.getArrivalTime()
                    ));
                }
            }
        }


        for (TrainStop firstLegDep : departures) {

            List<TrainStop> firstTrainNextStops = allStops.stream()
                    .filter(stop -> stop.getTrain().getId().equals(firstLegDep.getTrain().getId())
                            && stop.getStopOrder() > firstLegDep.getStopOrder())
                    .toList();

            for (TrainStop transferStopArr : firstTrainNextStops) {

                for (TrainStop secondLegDep : allStops) {
                    if (!secondLegDep.getTrain().getId().equals(firstLegDep.getTrain().getId()) &&
                            secondLegDep.getStation().getId().equals(transferStopArr.getStation().getId())) {


                        if (secondLegDep.getDepartureTime() != null && transferStopArr.getArrivalTime() != null &&
                                secondLegDep.getDepartureTime().isAfter(transferStopArr.getArrivalTime())) {


                            for (TrainStop finalArr : arrivals) {
                                if (finalArr.getTrain().getId().equals(secondLegDep.getTrain().getId()) &&
                                        finalArr.getStopOrder() > secondLegDep.getStopOrder()) {

                                    possibleRoutes.add(new RouteResponse(
                                            "CU ESCALA",
                                            "Primul tren: " + firstLegDep.getTrain().getName() + " -> " + transferStopArr.getStation().getName(),
                                            "Schimbare la: " + secondLegDep.getTrain().getName(),
                                            firstLegDep.getDepartureTime(),
                                            finalArr.getArrivalTime()
                                    ));
                                }
                            }
                        }
                    }
                }
            }
        }


        if (possibleRoutes.isEmpty()) {
            throw new RuntimeException("Nu există nicio rută posibilă între aceste stații!");
        }

        return possibleRoutes;
    }
}