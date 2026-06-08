package com.ssafy.bizinsight.domain.stock.controller;

import com.ssafy.bizinsight.domain.stock.dto.request.StockPricesRequest;
import com.ssafy.bizinsight.domain.stock.dto.response.PopularStocksResponse;
import com.ssafy.bizinsight.domain.stock.dto.response.StockPricesResponse;
import com.ssafy.bizinsight.domain.stock.service.StockService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/stocks")
public class StockController {

    private final StockService stockService;

    @PostMapping("/history")
    public ResponseEntity<List<StockPricesResponse>> getStockHistory(
        @RequestBody StockPricesRequest request
    ) {
        return ResponseEntity.ok(stockService.getStockPriceHistory(request));
    }

    @GetMapping("/popular")
    public ResponseEntity<PopularStocksResponse> getPopularStocks() {
        return ResponseEntity.ok(stockService.getPopularStocks());
    }
}
