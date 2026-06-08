package com.ssafy.bizinsight.global.util;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

public abstract class AbstractCsvParser<T> {

    private static final CSVFormat FORMAT = CSVFormat.Builder.create()
        .setSkipHeaderRecord(true)
        .setIgnoreEmptyLines(true)
        .setIgnoreSurroundingSpaces(true)
        .setQuote('"')
        .setDelimiter(',')
        .setHeader()
        .build();

    public void parseAndSave(Path file, Consumer<T> rowHandler) {
        try (Reader reader = Files.newBufferedReader(file, Charset.forName("MS949"));
            CSVParser parser = new CSVParser(reader, FORMAT)) {

            for (CSVRecord record : parser) {
                T row = parse(record);

                if (row != null) {
                    rowHandler.accept(row);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("CSV 파일 읽기 실패 (" + file + "): " + e.getMessage(), e);
        }
    }

    protected abstract T parse(CSVRecord record);

    public List<T> parse(Path file) {
        List<T> result = new ArrayList<>();
        parseAndSave(file, result::add);
        return result;
    }
}
