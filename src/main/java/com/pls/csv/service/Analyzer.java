package com.pls.csv.service;

import com.pls.csv.domain.SaleInformation;
import com.pls.csv.domain.SteamDB_CSV_Return;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * A Data-Analyzer for the {@link SteamDB_CSV_Return} Datatype
 */
public class Analyzer {

    float gamePrice = 0f; // the average of all prices (might choose the closest to it)
    float lowestHistoricalSale = 0f;

    private List<Integer> calculateDurations(List<SteamDB_CSV_Return> list) {

        List<Integer> saleDurations = new ArrayList<>();
        List<SaleInformation> saleHistory = recordSaleHistory(list);

        LocalDate saleStart = null;
        LocalDate saleEnd = null;
        for (SaleInformation current : saleHistory) {

            if (current.saleState().equals(SaleInformation.SaleState.START)) {
                saleStart = current.dateTime();
            } else if (
                    saleStart != null &&
                    current.saleState().equals(SaleInformation.SaleState.END) &&
                    saleStart.isBefore(current.dateTime()))
            {
                saleEnd = current.dateTime();
            }

            if (saleStart != null && saleEnd != null) {

                // I am gonna assume the game is gonna have a sale before the Buffer of 2.1 Billion days overflows
                int duration = (int) ChronoUnit.DAYS.between(saleStart, saleEnd);
                saleDurations.add(duration);

                // System.out.println("Start: " + saleStart + " | End: " + saleEnd + " : Duration: " + duration);

                saleStart = null;
                saleEnd = null;
            }

        }

        return saleDurations;

    }

    private List<SaleInformation> recordSaleHistory(List<SteamDB_CSV_Return> steamDB_list) {

        // price, occurrence
        HashMap<Float, Integer> priceHistory = new HashMap<>();
        List<SaleInformation> saleHistory = new ArrayList<>();

        for (SteamDB_CSV_Return item : steamDB_list) {

            lowestHistoricalSale = item.historicalLow();
            priceHistory.put(item.price(), priceHistory.getOrDefault(item.price(), 0) + 1);

        }

        // calculates average price by occurrence
        gamePrice = Collections.max(priceHistory.entrySet(), Map.Entry.comparingByValue()).getKey();

        for (int i = 0; i < steamDB_list.size(); i++) {

            /*

            I am gonna leave this in for now - 04.06.2026
            We now know the standard price.
            Now:
            -we check, if this price is lower than that standard price
            -if that is the case, this is a sale, and we do the following:
            --get the next currentItem if available (most likely that it's the sale-end, we can still check if it's the standard price or lower)
            -if not, we don't increase the standard price or nothing.

             */

            SteamDB_CSV_Return currentItem = steamDB_list.get(i);
            boolean isSale = currentItem.price() < gamePrice;
            boolean wasOnSale = i > 0 && steamDB_list.get(i - 1).price() < gamePrice;

            // Defaults to no Sale at all
            SaleInformation.SaleState saleState = SaleInformation.SaleState.NO_SALE;

            // Looks confusing, I know, we can get through these
            // Checks what state the game's current price is -> checks if it counts as a sale
            if (isSale && !wasOnSale) {

                saleState = SaleInformation.SaleState.START;

            } else if (!isSale && wasOnSale) {

                saleState = SaleInformation.SaleState.END;

            } else if (isSale) {

                boolean priceWentDown = currentItem.price() < steamDB_list.get(i - 1).price();
                saleState = priceWentDown ? SaleInformation.SaleState.DECREASE : SaleInformation.SaleState.INCREASE;

            }

            saleHistory.add(new SaleInformation(saleState, currentItem.dateTime(), currentItem.price()));

        }

        return saleHistory;

    }

    public void predictNextSale(
            List<SteamDB_CSV_Return> list
    ) {

        List<Integer> durations = calculateDurations(list);
        long average = 0;
        for (Integer duration : durations) {
            average += duration;
        }

        average /= durations.size();

        List<SaleInformation> saleInformation =  recordSaleHistory(list);
        LocalDate nextSale = LocalDate.now();
        for (int i = saleInformation.size() - 1; i > 0; i--) {
            if (saleInformation.get(i).saleState().equals(SaleInformation.SaleState.END)) {


                while (!nextSale.isAfter(LocalDate.now())) {
                    nextSale = nextSale.plusDays(average);
                }

                System.out.println(nextSale); // TODO: Game name, would be cool
                break;
            }
        }

    }
}
