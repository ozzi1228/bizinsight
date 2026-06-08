package com.ssafy.bizinsight.global.dataIngest.krx.service;

import com.ssafy.bizinsight.domain.stock.entity.Stock;
import com.ssafy.bizinsight.domain.stock.repository.StockPricesHistoryRepository;
import com.ssafy.bizinsight.domain.stock.repository.StockRepository;
import com.ssafy.bizinsight.global.dataIngest.krx.dto.StockPricesRow;
import com.ssafy.bizinsight.global.dataIngest.krx.util.KrxDataDownloadClient;
import com.ssafy.bizinsight.global.dataIngest.krx.util.parser.StockPricesParser;
import com.ssafy.bizinsight.global.dataIngest.krx.util.payloadBuilder.FileToDownload;
import com.ssafy.bizinsight.global.dataIngest.krx.util.payloadBuilder.PayloadKeys;
import com.ssafy.bizinsight.global.util.CsvDataIngestService;

import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import com.ssafy.bizinsight.global.util.DateUtil;
import java.util.Set;
import javax.sql.DataSource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.postgresql.copy.CopyManager;
import org.postgresql.core.BaseConnection;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;


@Service
@RequiredArgsConstructor
@Slf4j
public class StockPricesCsvIngestService implements CsvDataIngestService {

    private final KrxDataDownloadClient downloadClient;
    private final StockPricesParser parser;
    private final StockRepository stockRepository;
    private final StockPricesHistoryRepository stockPricesHistoryRepository;
    private final DataSource dataSource;

    @PersistenceContext
    private EntityManager em;

    private Set<String> validStockCodesCache;

    @Value("${csv-data.krx-dir}")
    String dataDir;

    @PostConstruct
    public void loadStockCodeCache() {
        this.validStockCodesCache = new HashSet<>(stockRepository.findAllStockCodes());
        log.info("StockCodes 캐싱 완료: {}개", validStockCodesCache.size());
    }

    public void ingestAll(int dateRange, LocalDate startDate) {
        for (int i = 0; i < dateRange; i++) {
            LocalDate date = startDate.minusDays(i);

            if (!DateUtil.isBusinessDay(date)) {
                log.info("휴일 날짜 시세 조회 시도 스킵: {}", date);
                continue;
            }

            ingest(date);
            log.info("{} 주식 시세 처리 완료", date);
        }

        log.info("StockPrices CSV 백필 완료: 총 {}일 처리 완료", dateRange);
    }

    public void ingest(LocalDate date) {
        byte[] bytes = downloadClient.downloadCsv(
            FileToDownload.STOCK_PRICES,
            Map.of(
                PayloadKeys.TRD_DD, DateUtil.toStringDate(date)
            )
        ).block();

        if (bytes == null || bytes.length == 0) {
            log.warn("종목 시세 CSV 비어 있음: {}", date);
            return;
        }

        Path file = saveCsvToFile(bytes);

        parseAndSave(file, date);
    }

    @Override
    public Mono<byte[]> downloadCsv() {
        throw new UnsupportedOperationException("Use ingest(LocalDate) instead");
    }

    @Override
    public Path saveCsvToFile(byte[] bytes) {
        try {
            Path dir = Paths.get(dataDir);
            Files.createDirectories(dir);

            Path file = dir.resolve(
                "stock_prices_history_" + DateUtil.toStringDateTime(LocalDateTime.now()) + ".csv");
            Files.write(file, bytes);
            return file;
        } catch (IOException e) {
            throw new RuntimeException("KRX 종목 시세 CSV 파일 저장 실패: " + e.getMessage(), e);
        }
    }

    @Override
    public void parseAndSave(Path file) {
        throw new UnsupportedOperationException("Use parseAndSave(Path, LocalDate) instead");
    }

    @Override
    public void ingest() {
        throw new UnsupportedOperationException("Use ingest(LocalDate) instead");
    }

    public void parseAndSave(Path file, LocalDate startDate) {
        List<StockPricesRow> rows = parser.parse(file);

        if (rows == null || rows.isEmpty()) {
            log.warn("CSV 파싱 결과 없음: {}", file);
            deleteFile(file);
            return;
        }

        Path copyFile = file.getParent().resolve(
            "copy_stock_prices_history_" + DateUtil.toStringDate(startDate) + ".csv"
        );

        StringBuilder sb = new StringBuilder();

        for (StockPricesRow row : rows) {
//            Stock stock = stockRepository.findById(row.stockCode()).orElse(null);
//            if (stock == null) {
//                continue;
//            }
            if(!validStockCodesCache.contains(row.stockCode())) continue;

            sb.append(DateUtil.toStringDate(startDate)).append(',')
                .append(row.difference()).append(',')
                .append(row.differenceRate()).append(',')
                .append(row.endPrice()).append(',')
                .append(row.highPrice()).append(',')
                .append(row.lowPrice()).append(',')
                .append(row.marketCap()).append(',')
                .append(row.startPrice()).append(',')
                .append(row.transactionAmount()).append(',')
                .append(row.transactionCnt()).append(',')
                .append(row.stockCode()).append('\n');
        }

        try {
            Files.writeString(copyFile, sb.toString(), StandardCharsets.UTF_8);
        } catch (
            IOException e) {
            log.error("COPY용 CSV 파일 작성 실패: {}", copyFile, e);
            deleteFile(file);
            throw new RuntimeException("COPY CSV 작성 실패", e);
        }

        try {
            long rowsInserted = copyIntoStockPricesHistory(copyFile);
            log.info("COPY로 stock_prices_history {}건 삽입 (date={})", rowsInserted, startDate);
        } catch (
            Exception e) {
            log.error("PostgreSQL COPY 실패 (date={}, file={})", startDate, copyFile, e);
            throw new RuntimeException("PostgreSQL COPY 실패", e);
        } finally {
            deleteFile(file);
            deleteFile(copyFile);
        }
    }

    private long copyIntoStockPricesHistory(Path copyFile) throws Exception {
        var connection = DataSourceUtils.getConnection(dataSource);
        try {
            BaseConnection pgConn = connection.unwrap(BaseConnection.class);
            CopyManager copyManager = new CopyManager(pgConn);

            String sql = """
                COPY stock.stock_prices_history
                (base_date, difference, difference_rate, end_price,
                 high_price, low_price, market_cap,
                 start_price, transaction_amount, transaction_cnt, stock_code)
                FROM STDIN WITH (FORMAT csv)
                """;

            try (var reader = Files.newBufferedReader(copyFile, StandardCharsets.UTF_8)) {
                return copyManager.copyIn(sql, reader);
            }
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
    }

    private void deleteFile(Path file) {
        try {
            Files.deleteIfExists(file);
        } catch (IOException e) {
            log.warn("KRX 종목 시세 CSV 파일 삭제 실패: " + file + " - " + e.getMessage());
        }
    }
}
