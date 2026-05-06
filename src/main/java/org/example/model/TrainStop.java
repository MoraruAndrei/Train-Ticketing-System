package org.example.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "train_stops")
public class TrainStop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @ManyToOne
    @JoinColumn(name = "train_id", nullable = false)
    private Train train;


    @ManyToOne
    @JoinColumn(name = "station_id", nullable = false)
    private Station station;


    private LocalDateTime arrivalTime;
    private LocalDateTime departureTime;

    @Column(nullable = false)
    private Integer stopOrder;
}