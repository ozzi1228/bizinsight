package com.ssafy.bizinsight.domain.stock.dto.response;

import java.time.LocalDate;
import java.util.Map;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class StockPricesResponse {
    private LocalDate date;

    private Map<String, Long> stockValues;
}
