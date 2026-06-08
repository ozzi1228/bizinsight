package com.ssafy.bizinsight.global.util;

import java.nio.file.Path;
import reactor.core.publisher.Mono;

public interface CsvDataIngestService {

    Mono<byte[]> downloadCsv();

    Path saveCsvToFile(byte[] bytes);

    void parseAndSave(Path file);

    void ingest();

//    default void ingest() {
//        byte[] bytes = downloadCsv().block();
//        if (bytes == null || bytes.length == 0) {
//            return;
//        }
//        Path file = saveCsvToFile(bytes);
//        parseAndSave(file);
//    }
//
//    default void ingest(byte[] bytes){
//        Path file = saveCsvToFile(bytes);
//        parseAndSave(file);
//    }
}
