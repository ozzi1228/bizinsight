package com.ssafy.bizinsight.global.dataIngest.krx.service;

import com.ssafy.bizinsight.global.dataIngest.krx.util.KrxDataDownloadClient;
import com.ssafy.bizinsight.global.dataIngest.krx.util.parser.SectorDistributionParser;
import com.ssafy.bizinsight.global.dataIngest.krx.util.payloadBuilder.FileToDownload;
import com.ssafy.bizinsight.global.dataIngest.krx.util.payloadBuilder.PayloadKeys;
import com.ssafy.bizinsight.global.dataIngest.krx.util.payloadBuilder.PayloadKeys.MktIdIndex;
import com.ssafy.bizinsight.domain.stock.entity.Sector;
import com.ssafy.bizinsight.domain.stock.repository.SectorRepository;
import com.ssafy.bizinsight.global.util.CsvDataIngestService;
import com.ssafy.bizinsight.global.util.DateUtil;
import jakarta.transaction.Transactional;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
@Slf4j
public class SectorDistributionCsvIngestService implements CsvDataIngestService {
    private final KrxDataDownloadClient downloadClient;
    private final SectorDistributionParser parser;
    private final SectorRepository repository;
    @Value("${csv-data.krx-dir}") private String dataDir;

    public void ingestAll() {
        ingest(MktIdIndex.KOSPI);
        ingest(MktIdIndex.KOSDAQ);
    }

    public void ingest(MktIdIndex market) {
        Mono<byte[]> csv = downloadClient.downloadCsv(
            FileToDownload.SECTOR_DISTRIBUTION,
            Map.of(
                PayloadKeys.MKT_ID, market.getValue(),
                PayloadKeys.TRD_DD, DateUtil.toStringDate(LocalDate.now())
            )
        );

        byte[] bytes = csv.block();

        Path file = saveCsvToFile(bytes);

        parseAndSave(file, market);
    }

    @Override
    public Mono<byte[]> downloadCsv() {
        throw new UnsupportedOperationException("Use ingest(MktIdIndex) instead");
    }

    @Override
    public Path saveCsvToFile(byte[] bytes) {
        try {
            Path dir = Paths.get(dataDir);
            Files.createDirectories(dir);

            Path file = dir.resolve("sector_distribution_" + System.currentTimeMillis() + ".csv");
            Files.write(file, bytes);
            return file;
        } catch (IOException e) {
            throw new RuntimeException("KRX 업종 분포 CSV 파일 저장 실패: " + e.getMessage(), e);
        }
    }

    @Override
    public void parseAndSave(Path file) {
        throw new UnsupportedOperationException("Use parseAndSave(Path, MktIdIndex) instead");
    }

    @Override
    public void ingest() {
        throw new UnsupportedOperationException("Use ingest(MktIdIndex) instead");
    }

    @Transactional
    public void parseAndSave(Path file, MktIdIndex market) {
        parser.parseAndSave(file, row -> {
            Sector sector = repository
                .findBySectorNameIgnoreCaseAndMarketType(row.sectorName(), market.name())
                .orElse(null);

            if (sector != null) {
                sector.updateFrom(row);
            } else {
                repository.save(
                    Sector.builder()
                        .sectorName(row.sectorName())
                        .marketType(market.name())
                        .companyCount(row.companyCount())
                        .stockCnt(row.stockCount())
                        .listedStockCnt(row.listedStockCount())
                        .marketCap(row.marketCap())
                        .marketCapRate(row.marketCapRate())
                        .tradingVolume(row.tradingVolume())
                        .tradingVolumeRate(row.tradingVolumeRate())
                        .transactionAmount(row.transactionAmount())
                        .transactionAmountRate(row.transactionAmountRate())
                        .baseDate(LocalDate.now())
                        .build()
                );
            }
        });

        try {
            Files.deleteIfExists(file);
        } catch (IOException e){
            log.warn("KRX 업종 분포 CSV 파일 삭제 실패: " + file + " - " + e.getMessage());
        }
    }
}
