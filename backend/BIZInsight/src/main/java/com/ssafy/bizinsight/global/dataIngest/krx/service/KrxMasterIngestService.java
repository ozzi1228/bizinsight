package com.ssafy.bizinsight.global.dataIngest.krx.service;

import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class KrxMasterIngestService {
    private final CompanyInfoCsvIngestService companyInfoCsvIngestService;
    private final SectorClassificationCsvIngestService sectorClassificationCsvIngestService;
    private final SectorDistributionCsvIngestService sectorDistributionCsvIngestService;
    private final StockInfoCsvIngestService stockInfoCsvIngestService;
    private final StockPricesIngestJob pricesIngestJob;

    public void ingestAllKrxData(int stockPriceDateRange, LocalDate date) {
//        log.info("===== KRX 전체 백필 시작 =====");
//        log.info("[1/5] 상장회사 정보 수집");
//        companyInfoCsvIngestService.ingest();
//
//        log.info("[2/5] 종목 기본 정보 수집");
//        stockInfoCsvIngestService.ingest();
//
//        log.info("[3/5] 업종 분포 정보 수집");
//        sectorDistributionCsvIngestService.ingestAll();
//
//        log.info("[4/5] 업종 분류 정보 수집");
//        sectorClassificationCsvIngestService.ingestAll();

        log.info("[5/5] 종목 시세 {}일치 백필 비동기 트리거 시작", stockPriceDateRange);
        pricesIngestJob.ingestPricesAsync(stockPriceDateRange, date);
    }
}
