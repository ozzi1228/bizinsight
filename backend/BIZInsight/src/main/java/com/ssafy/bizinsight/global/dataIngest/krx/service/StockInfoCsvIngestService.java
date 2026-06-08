package com.ssafy.bizinsight.global.dataIngest.krx.service;

import com.ssafy.bizinsight.global.dataIngest.krx.util.KrxDataDownloadClient;
import com.ssafy.bizinsight.global.dataIngest.krx.util.parser.StockInfoParser;
import com.ssafy.bizinsight.global.dataIngest.krx.util.payloadBuilder.FileToDownload;
import com.ssafy.bizinsight.domain.stock.entity.Stock;
import com.ssafy.bizinsight.domain.stock.repository.StockRepository;
import com.ssafy.bizinsight.global.util.CsvDataIngestService;
import jakarta.transaction.Transactional;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
@Slf4j
public class StockInfoCsvIngestService implements CsvDataIngestService {

    private final StockRepository repository;
    private final StockInfoParser parser;
    private final KrxDataDownloadClient downloadClient;
    @Value("${csv-data.krx-dir}") private String dataDir;

    @Override
    public Mono<byte[]> downloadCsv() {
        return downloadClient.downloadCsv(FileToDownload.STOCK_INFO, Map.of());
    }

    @Override
    public Path saveCsvToFile(byte[] bytes) {
        try {
            Path dir = Paths.get(dataDir);
            Files.createDirectories(dir);

            Path file = dir.resolve("stock_info_" + System.currentTimeMillis() + ".csv");
            Files.write(file, bytes);
            return file;
        } catch (IOException e) {
            throw new RuntimeException("CSV 파일 저장 실패: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional
    public void parseAndSave(Path file) {
        parser.parseAndSave(file, row -> {
            repository.findById(row.stockCode())
                .ifPresentOrElse(
                    existing -> existing.updateFrom(row),
                    () -> repository.save(
                        Stock.builder()
                            .stockCode(row.stockCode())
                            .stockStandardCode(row.standardCode())
                            .korName(row.nameKor())
                            .korNameShort(row.nameKorShort())
                            .engName(row.nameEng())
                            .listedStockCnt(row.listedShares())
                            .market(row.marketType())
                            .listedDate(row.listedDate())
                            .build()
                    )
                );
        });

        try{
            Files.deleteIfExists(file);
        } catch (IOException e) {
            log.warn("CSV 파일 삭제 실패: " + file + " - " + e.getMessage());
        }
    }

    @Override
    public void ingest() {
        byte[] bytes = downloadCsv().block();
        if (bytes == null || bytes.length == 0) {
            return;
        }
        Path file = saveCsvToFile(bytes);
        parseAndSave(file);
    }
}
