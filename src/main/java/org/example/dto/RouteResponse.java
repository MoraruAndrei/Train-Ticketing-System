package org.example.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RouteResponse {
    private String type;
    private String trainDetails;
    private String transferDetails;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
}