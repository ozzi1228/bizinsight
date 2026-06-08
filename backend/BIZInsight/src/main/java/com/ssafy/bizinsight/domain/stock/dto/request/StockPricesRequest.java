
package com.ssafy.bizinsight.domain.stock.dto.request;

import java.time.LocalDate;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockPricesRequest {
    private List<String> stockCodesToCompare; // 주가 비교할 기업들 종목코드
    private LocalDate startDate;
    private LocalDate endDate;
    private String type;    // 그래프 종류 : 종가, 시가총액, 거래량

}
