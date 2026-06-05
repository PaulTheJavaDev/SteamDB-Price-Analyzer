package com.pls.csv;

import com.pls.csv.domain.SteamDB_CSV_Return;
import com.pls.csv.service.Analyzer;
import com.pls.csv.service.Exceptions.NoChildrenInDirectoryException;
import com.pls.csv.service.SteamDB_Reader;

import java.io.File;
import java.util.List;

/**
 * Guess what this does
 */
public class AppLauncher {

    public static void main(String[] args) {

        // looping over all resource-children
        String filePath = System.getProperty("user.dir") + File.separator + "data";
        File resourcesPath = new File(filePath);
        File[] files = resourcesPath.listFiles();

        if (files == null) {
            throw new NoChildrenInDirectoryException(filePath);
        }

        for (File file : files) {
            SteamDB_Reader reader = new SteamDB_Reader(file.getPath());
            List<SteamDB_CSV_Return> list = reader.readFile();

            Analyzer analyzer = new Analyzer();
            analyzer.predictNextSale(list);
        }

    }

}