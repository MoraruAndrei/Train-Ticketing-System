package org.example.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Entity
@Data
@NoArgsConstructor
@Table(name = "loyalty_status")
public class LoyaltyStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String customerEmail;

    private int tripsInCurrentMonth = 0;


    private int currentLevel = 0;

    private LocalDate lastResetDate = LocalDate.now();

    public double getDiscountPercentage() {
        return switch (currentLevel) {
            case 1 -> 0.05;  // 5%
            case 2 -> 0.15;  // 15%
            case 3 -> 0.35;  // 35%
            default -> 0.0;
        };
    }
}