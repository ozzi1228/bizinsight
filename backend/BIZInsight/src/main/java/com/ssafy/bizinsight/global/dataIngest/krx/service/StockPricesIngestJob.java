package com.ssafy.bizinsight.global.dataIngest.krx.service;

import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class StockPricesIngestJob {
    private  final StockPricesCsvIngestService stockPricesCsvIngestService;

    @Async("ingestExecutor")
    public void ingestPricesAsync(int range, LocalDate date) {
        log.info("주식 시세 비동기 ingest 시작");
        try {
            stockPricesCsvIngestService.ingestAll(range, date);
            log.info("주식 시세 비동기 ingest 완료");
        } catch (Exception e) {
            log.error("주식 시세 비동기 ingest 실패", e);
        }
    }
}
