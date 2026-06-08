package com.ssafy.bizinsight.domain.stock.dto.response;

import java.time.LocalDate;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class PopularStocksResponse {

    private LocalDate baseDate;
    private List<PopularStockEntry> topGainers;
    private List<PopularStockEntry> topVolumes;
}

