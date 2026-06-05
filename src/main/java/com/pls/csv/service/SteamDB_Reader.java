package com.pls.csv.service;

import com.pls.csv.domain.SteamDB_CSV_Return;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * {@link SteamDB_Reader}'s main objective to read and return the data found inside the given file
 */
public class SteamDB_Reader {

    final String filePath;

    public SteamDB_Reader(String filePath) {
        this.filePath = filePath;
    }

    public List<SteamDB_CSV_Return> readFile() {

        if (this.filePath == null) {
            throw new NullPointerException("No Filepath found{" + this.getClass() + "}: filePath is null");
        }

        return readFile(filePath);

    }

    public List<SteamDB_CSV_Return> readFile(String filePath) {

        final List<SteamDB_CSV_Return> returnList = new ArrayList<>();

        try(BufferedReader reader = new BufferedReader(new FileReader(filePath))) {

            String line;
            while ((line = reader.readLine()) != null) {

                // Skips the headers
                if (line.contains("DateTime")) {
                    continue;
                }

                // Some weird glitch with SteamDB's last line missing the current price field
                if (line.contains(";;")) {
                    return returnList;
                }

                // Adjusting line for proper reading
                line = line.trim();
                line = line.replaceAll("\"", "");
                line = line.replaceAll(",", ".");

                String[] steamDB_fields = line.split(";");

                DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

                // Parsing fields
                LocalDate dateTime = LocalDateTime.parse(steamDB_fields[0], dateTimeFormatter).toLocalDate();
                float price = Float.parseFloat(steamDB_fields[1]);
                float historicalLow = Float.parseFloat(steamDB_fields[2]);

                // yes, I wanted to implement duplicate detection, but sometimes developers update the price to the same price (19.99 -> 19.99)
                // like 2 months later (I have an example right now) and that's a problem, because then the prediction is way off

                // Creating returnable Object
                SteamDB_CSV_Return csvReturn = new SteamDB_CSV_Return(
                        dateTime,
                        price,
                        historicalLow
                );

                returnList.add(csvReturn);

            }

        } catch (IOException e) {
            System.out.println(e.getMessage());
        }

        return returnList;

    }

}
