package com.ssafy.bizinsight.domain.stock.repository;

import com.ssafy.bizinsight.domain.stock.entity.StockPricesHistory;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StockPricesHistoryRepository extends JpaRepository<StockPricesHistory, Long> {

    List<StockPricesHistory> findByStock_StockCodeInAndBaseDateBetweenOrderByBaseDateDesc(
        List<String> stockCodes,
        LocalDate startDate,
        LocalDate endDate
    );

    StockPricesHistory findTopByOrderByBaseDateDesc();

    List<StockPricesHistory> findTop5ByBaseDateOrderByDifferenceRateDesc(LocalDate baseDate);

    List<StockPricesHistory> findTop5ByBaseDateOrderByTransactionCntDesc(LocalDate baseDate);
}
