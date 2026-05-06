package org.example.service;

import org.springframework.stereotype.Service;

@Service
public class PriceCalculatorService {

    private static final double PRICE_PER_STATION = 15.0;


    public double calculateFinalPrice(int startStationOrder, int endStationOrder, int numberOfTickets, double discountPercentage) {

        int distance = endStationOrder - startStationOrder;

        double grossPrice = distance * PRICE_PER_STATION * numberOfTickets;


        double finalPrice = grossPrice * (1.0 - discountPercentage);

        return finalPrice;
    }
}