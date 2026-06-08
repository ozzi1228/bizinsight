package com.ssafy.bizinsight.domain.stock.repository;

import com.ssafy.bizinsight.domain.stock.entity.Stock;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StockRepository extends JpaRepository<Stock, String> {

    @Query("select s.stockCode from Stock s")
    List<String> findAllStockCodes();
}
