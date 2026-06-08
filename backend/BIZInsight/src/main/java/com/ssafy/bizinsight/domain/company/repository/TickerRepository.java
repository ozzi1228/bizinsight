package com.ssafy.bizinsight.domain.company.repository;

import com.ssafy.bizinsight.domain.company.entity.Ticker;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TickerRepository extends JpaRepository<Ticker, Long> {

    @Query("select t.stockCode from Ticker t where t.stockCode in :tickers")
    List<String> findExistingTickers(@Param("tickers") Collection<String> tickers);

    @Query("""
            select c.corpCode
            from CompanyCode c
            join Ticker t
              on t.stockCode = c.stockCode
        """)
    List<String> findAllCorpCodesHavingTicker();

    @Query("""
            SELECT c.corpCode
            FROM CompanyCode c
            JOIN Ticker t
            ON c.stockCode = t.stockCode
            WHERE t.stockCode = :stockCode
        """)
    List<String> findCorpCodesByTickerStockCode(@Param("stockCode") String stockCode);
}