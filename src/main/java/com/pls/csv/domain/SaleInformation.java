package com.pls.csv.domain;

import java.time.LocalDate;

/**
 * Holds important information for a sale.
 * @param saleState
 * @param dateTime
 * @param price
 */
public record SaleInformation(
        SaleState saleState,
        LocalDate dateTime,
        float price
) {

    public enum SaleState {
        NO_SALE,
        START,
        DECREASE,
        INCREASE,
        END
    }

    @Override
    public String toString() {
        return "SaleInformation {" + "\n" +
                "\tsaleState = " + saleState + "\n" +
                "\tdateTime = " + dateTime + "\n" +
                "\tprice = " + price + "\n" +
                '}';
    }

}

