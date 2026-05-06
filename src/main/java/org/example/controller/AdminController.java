package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.model.Station;
import org.example.model.Train;
import org.example.model.TrainStop;
import org.example.service.AdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @PostMapping("/stations")
    public ResponseEntity<Station> addStation(@RequestParam String name) {
        return ResponseEntity.ok(adminService.addStation(name));
    }

    @PostMapping("/trains")
    public ResponseEntity<Train> addTrain(@RequestParam String name, @RequestParam Integer capacity) {
        return ResponseEntity.ok(adminService.addTrain(name, capacity));
    }

    @PostMapping("/stops")
    public ResponseEntity<TrainStop> addTrainStop(
            @RequestParam Long trainId,
            @RequestParam Long stationId,
            @RequestParam String arrival,
            @RequestParam String departure,
            @RequestParam Integer order) {

        LocalDateTime arrTime = arrival.isEmpty() ? null : LocalDateTime.parse(arrival);
        LocalDateTime depTime = departure.isEmpty() ? null : LocalDateTime.parse(departure);

        return ResponseEntity.ok(adminService.addTrainStop(trainId, stationId, arrTime, depTime, order));
    }
    @PostMapping("/delays")
    public ResponseEntity<String> notifyDelay(@RequestParam Long trainId, @RequestParam Integer delayMinutes) {
        adminService.notifyTrainDelay(trainId, delayMinutes);
        return ResponseEntity.ok("Toți clienții trenului au fost notificați de întârzierea de " + delayMinutes + " minute.");
    }
}