package com.ssafy.bizinsight.global.dataIngest.krx.service;

import com.ssafy.bizinsight.global.dataIngest.krx.util.KrxDataDownloadClient;
import com.ssafy.bizinsight.global.dataIngest.krx.util.parser.SectorClassificationParser;
import com.ssafy.bizinsight.global.dataIngest.krx.util.payloadBuilder.FileToDownload;
import com.ssafy.bizinsight.global.dataIngest.krx.util.payloadBuilder.PayloadKeys;
import com.ssafy.bizinsight.global.dataIngest.krx.util.payloadBuilder.PayloadKeys.MktIdIndex;
import com.ssafy.bizinsight.domain.stock.entity.Sector;
import com.ssafy.bizinsight.domain.stock.repository.SectorRepository;
import com.ssafy.bizinsight.domain.stock.repository.StockRepository;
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

@RequiredArgsConstructor
@Slf4j
@Service
public class SectorClassificationCsvIngestService implements CsvDataIngestService {

    private final KrxDataDownloadClient downloadClient;
    private final SectorClassificationParser parser;
    private final SectorRepository sectorRepository;
    private final StockRepository stockRepository;
    @Value("${csv-data.krx-dir}") String dataDir;

    public void ingestAll(){
        ingest(MktIdIndex.KOSPI);
        ingest(MktIdIndex.KOSDAQ);
    }

    public void ingest(MktIdIndex market) {
        byte[] bytes = downloadClient
            .downloadCsv(
                FileToDownload.SECTOR_CLASSIFICATION,
                Map.of(
                    PayloadKeys.MKT_ID, market.getValue(),
                    PayloadKeys.TRD_DD, DateUtil.toStringDate(LocalDate.now())
                )
            )
            .block();

        Path file = saveCsvToFile(bytes);
        parseAndSave(file, market);

        try{
            Files.deleteIfExists(file);
        } catch (IOException e) {
            log.warn("KRX 업종 분류 CSV 삭제 실패: " + e.getMessage());
        }
    }

    @Override
    public Mono<byte[]> downloadCsv() {
        throw new UnsupportedOperationException("Use ingest()");
    }

    @Override
    public Path saveCsvToFile(byte[] bytes) {
        try{
            Path dir = Paths.get(dataDir);
            Files.createDirectories(dir);

            Path file = dir.resolve(
                "sector_classification_" + System.currentTimeMillis() + ".csv"
            );
            Files.write(file, bytes);
            return file;
        } catch (IOException e) {
            throw new RuntimeException("KRX 업종 분류 CSV 저장 실패: " + e.getMessage(), e);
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
            stockRepository.findById(row.stockCode())
                .ifPresent(stock -> {
                    Sector sector = sectorRepository
                        .findBySectorNameIgnoreCaseAndMarketType(
                            row.sectorName(),
                            market.name()
                        )
                        .orElse(null);

                    if (sector == null) {
                        log.warn("Sector 없음: name={}, market={}", row.sectorName(), market);
                        return;
                    }

                    stock.updateKrxSector(sector);
                    stock.updateKrxSectorName(null, row.sectorName());
                });
        });
    }
}
