package com.ssafy.bizinsight.global.dataIngest.krx.service;

import com.ssafy.bizinsight.domain.company.entity.Company;
import com.ssafy.bizinsight.domain.company.repository.CompanyRepository;
import com.ssafy.bizinsight.global.dataIngest.krx.util.KrxDataDownloadClient;
import com.ssafy.bizinsight.global.dataIngest.krx.util.parser.CompanyInfoParser;
import com.ssafy.bizinsight.global.dataIngest.krx.util.payloadBuilder.FileToDownload;
import com.ssafy.bizinsight.global.dataIngest.krx.util.payloadBuilder.PayloadKeys;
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
public class CompanyInfoCsvIngestService implements CsvDataIngestService {
    private final KrxDataDownloadClient downloadClient;
    private final CompanyInfoParser parser;
    private final CompanyRepository repository;
    @Value("${csv-data.krx-dir}") String dataDir;

    @Override
    public Mono<byte[]> downloadCsv() {
        Map<PayloadKeys, String> overrides = Map.of();
        return downloadClient.downloadCsv(FileToDownload.COMPANY_INFO, overrides);
    }

    @Override
    public Path saveCsvToFile(byte[] bytes) {
        try {
            Path dir = Paths.get(dataDir);
            Files.createDirectories(dir);

            Path file = dir.resolve("company_info_" + System.currentTimeMillis() + ".csv");
            Files.write(file, bytes);

            return file;

        } catch (IOException e) {
            throw new RuntimeException("상장회사 상세 검색 CSV 파일 저장 실패 : " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional
    public void parseAndSave(Path file) {
        parser.parseAndSave(file, row -> {
            Company company = repository.findByStockCode(row.stockCode()).orElse(null);

            if(company == null) return;

            company.updateSector(
                row.sectorCode(),
                row.sectorName()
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
