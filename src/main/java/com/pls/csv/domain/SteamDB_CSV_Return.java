package com.pls.csv.domain;

import java.time.LocalDate;

public record SteamDB_CSV_Return(
        LocalDate dateTime,
        float price,
        float historicalLow
) {

    @Override
    public String toString() {
        return "SteamDB_CSV_Return {" + "\n" +
                "\tdateTime = " + dateTime + "\n" +
                "\tprice = " + price + "\n" +
                "\thistoricalLow = " + historicalLow + "\n" +
                '}';
    }
}
