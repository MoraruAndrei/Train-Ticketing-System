package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.dto.RouteResponse;
import org.example.service.RouteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/routes")
@RequiredArgsConstructor
public class RouteController {

    private final RouteService routeService;

    @GetMapping("/search")
    public ResponseEntity<?> findRoutes(@RequestParam Long from, @RequestParam Long to) {
        try {
            List<RouteResponse> routes = routeService.findRoutes(from, to);
            return ResponseEntity.ok(routes);
        } catch (RuntimeException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}