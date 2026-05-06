package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.model.LoyaltyStatus;
import org.example.repository.LoyaltyRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class FidelityService {

    private final LoyaltyRepository loyaltyRepository;

    public LoyaltyStatus getOrCreateStatus(String email) {
        LoyaltyStatus status = loyaltyRepository.findByCustomerEmail(email)
                .orElseGet(() -> {
                    LoyaltyStatus newStatus = new LoyaltyStatus();
                    newStatus.setCustomerEmail(email);
                    return loyaltyRepository.save(newStatus);
                });

        return checkAndResetMonth(status);
    }

    private LoyaltyStatus checkAndResetMonth(LoyaltyStatus status) {
        LocalDate now = LocalDate.now();
        // Verificăm dacă am trecut în altă lună
        if (status.getLastResetDate().getMonth() != now.getMonth() ||
                status.getLastResetDate().getYear() != now.getYear()) {

            int trips = status.getTripsInCurrentMonth();
            int level = status.getCurrentLevel();


            int targetForCurrentLevel = getTargetForLevel(level);

            if (trips >= getTargetForLevel(level + 1) && level < 3) {

                status.setCurrentLevel(calculateLevelFromTrips(trips));
            } else if (trips < targetForCurrentLevel) {

                if (level > 0) status.setCurrentLevel(level - 1);
            }


            status.setTripsInCurrentMonth(0);
            status.setLastResetDate(now);
            return loyaltyRepository.save(status);
        }
        return status;
    }

    public void registerTrip(String email) {
        LoyaltyStatus status = getOrCreateStatus(email);
        status.setTripsInCurrentMonth(status.getTripsInCurrentMonth() + 1);


        int newPotentialLevel = calculateLevelFromTrips(status.getTripsInCurrentMonth());
        if (newPotentialLevel > status.getCurrentLevel()) {
            status.setCurrentLevel(newPotentialLevel);
        }

        loyaltyRepository.save(status);
    }

    private int calculateLevelFromTrips(int trips) {
        if (trips >= 15) return 3; // Gold
        if (trips >= 10) return 2; // Silver
        if (trips >= 5) return 1;  // Bronze
        return 0;
    }

    private int getTargetForLevel(int level) {
        return switch (level) {
            case 1 -> 5;
            case 2 -> 10;
            case 3 -> 15;
            default -> 0;
        };
    }
}