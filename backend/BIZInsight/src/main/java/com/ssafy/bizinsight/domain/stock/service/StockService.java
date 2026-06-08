package com.ssafy.bizinsight.domain.stock.service;

import com.ssafy.bizinsight.domain.company.entity.Company;
import com.ssafy.bizinsight.domain.company.repository.CompanyRepository;
import com.ssafy.bizinsight.domain.stock.dto.request.StockPricesRequest;
import com.ssafy.bizinsight.domain.stock.dto.response.PopularStockEntry;
import com.ssafy.bizinsight.domain.stock.dto.response.PopularStocksResponse;
import com.ssafy.bizinsight.domain.stock.dto.response.StockPricesResponse;
import com.ssafy.bizinsight.domain.stock.entity.StockPricesHistory;
import com.ssafy.bizinsight.domain.stock.repository.StockPricesHistoryRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class StockService {

    private final StockPricesHistoryRepository stockPricesHistoryRepository;
    private final CompanyRepository companyRepository;

    @Transactional(readOnly = true)
    public List<StockPricesResponse> getStockPriceHistory(StockPricesRequest request) {
        validateRequest(request);

        StockValueType valueType = StockValueType.from(request.getType());

        List<StockPricesHistory> histories =
            stockPricesHistoryRepository.findByStock_StockCodeInAndBaseDateBetweenOrderByBaseDateDesc(
                request.getStockCodesToCompare(),
                request.getStartDate(),
                request.getEndDate()
            );

        Map<LocalDate, Map<String, Long>> groupedByDate = new LinkedHashMap<>();

        for (StockPricesHistory history : histories) {
            Map<String, Long> stockValues =
                groupedByDate.computeIfAbsent(history.getBaseDate(), k -> new LinkedHashMap<>());
            stockValues.put(history.getStock().getStockCode(), valueType.extract(history));
        }

        List<StockPricesResponse> responses = new ArrayList<>(groupedByDate.size());
        for (Map.Entry<LocalDate, Map<String, Long>> entry : groupedByDate.entrySet()) {
            responses.add(
                StockPricesResponse.builder()
                    .date(entry.getKey())
                    .stockValues(entry.getValue())
                    .build()
            );
        }

        return responses;
    }

    @Transactional(readOnly = true)
    public PopularStocksResponse getPopularStocks() {
        StockPricesHistory latestHistory = stockPricesHistoryRepository.findTopByOrderByBaseDateDesc();
        if (latestHistory == null) {
            throw new IllegalStateException("주가 데이터가 존재하지 않습니다.");
        }
        LocalDate latestDate = latestHistory.getBaseDate();

        List<PopularStockEntry> gainers = stockPricesHistoryRepository
            .findTop5ByBaseDateOrderByDifferenceRateDesc(latestDate)
            .stream()
            .map(history -> toPopularEntry(history, true, false))
            .collect(Collectors.toList());

        List<PopularStockEntry> volumes = stockPricesHistoryRepository
            .findTop5ByBaseDateOrderByTransactionCntDesc(latestDate)
            .stream()
            .map(history -> toPopularEntry(history, false, true))
            .collect(Collectors.toList());

        return PopularStocksResponse.builder()
            .baseDate(latestDate)
            .topGainers(gainers)
            .topVolumes(volumes)
            .build();
    }

    private PopularStockEntry toPopularEntry(
        StockPricesHistory history,
        boolean includeDifferenceRate,
        boolean includeTransactionCnt
    ) {
        String stockCode = history.getStock().getStockCode();
        String stockName = history.getStock().getKorName();
        Company company = companyRepository.findByStockCode(stockCode).orElse(null);

        return PopularStockEntry.builder()
            .companyId(company != null ? company.getId() : null)
            .companyName(company != null ? company.getCorpName() : stockName)
            .stockCode(stockCode)
            .differenceRate(includeDifferenceRate ? history.getDifferenceRate() : null)
            .transactionCnt(includeTransactionCnt ? history.getTransactionCnt() : null)
            .build();
    }

    private void validateRequest(StockPricesRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request must not be null.");
        }
        if (CollectionUtils.isEmpty(request.getStockCodesToCompare())) {
            throw new IllegalArgumentException("At least one stock code is required.");
        }
        if (request.getStartDate() == null || request.getEndDate() == null) {
            throw new IllegalArgumentException("Start and end dates are required.");
        }
        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new IllegalArgumentException("End date must not be before start date.");
        }
        if (!StringUtils.hasText(request.getType())) {
            throw new IllegalArgumentException("Type is required.");
        }
    }

    private enum StockValueType {
        END_PRICE(Set.of("\uC885\uAC00", "CLOSE", "END_PRICE", "ENDPRICE")) {
            @Override
            long extract(StockPricesHistory history) {
                return history.getEndPrice();
            }
        },
        MARKET_CAP(Set.of("\uC2DC\uAC00\uCD1D\uC561", "MARKET_CAP", "MARKETCAP", "CAP")) {
            @Override
            long extract(StockPricesHistory history) {
                return history.getMarketCap();
            }
        },
        TRANSACTION_COUNT(
            Set.of("\uAC70\uB798\uB7C9", "VOLUME", "TRANSACTION_COUNT", "TRANSACTIONCNT", "TRADING_VOLUME")
        ) {
            @Override
            long extract(StockPricesHistory history) {
                return history.getTransactionCnt();
            }
        };

        private final Set<String> acceptedKeys;

        StockValueType(Set<String> acceptedKeys) {
            this.acceptedKeys = acceptedKeys;
        }

        abstract long extract(StockPricesHistory history);

        static StockValueType from(String type) {
            String normalized = type.trim();
            String uppercase = normalized.toUpperCase(Locale.ROOT);

            for (StockValueType valueType : values()) {
                if (valueType.acceptedKeys.contains(normalized) || valueType.acceptedKeys.contains(uppercase)) {
                    return valueType;
                }
            }

            throw new IllegalArgumentException("Unsupported stock value type: " + type);
        }
    }
}
