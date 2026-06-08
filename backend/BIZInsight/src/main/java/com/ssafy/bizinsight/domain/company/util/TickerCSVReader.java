package com.ssafy.bizinsight.domain.company.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

public class TickerCSVReader {

    public static void readWithHeaders(InputStream in, Consumer<CSVRecord> consumer)
        throws IOException {
        try (Reader reader = new BufferedReader(
            new InputStreamReader(in, StandardCharsets.UTF_8))) {
            CSVFormat format = CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true)
                .setTrim(true).setIgnoreEmptyLines(true).build();
            try (CSVParser parser = new CSVParser(reader, format)) {
                for (CSVRecord rec : parser) {
                    consumer.accept(rec);
                }
            }
        }
    }

    public static String get(CSVRecord r, String header) {
        String v = r.isMapped(header) ? r.get(header) : null;

        return (v == null || v.isBlank()) ? null : v.trim();
    }
}
