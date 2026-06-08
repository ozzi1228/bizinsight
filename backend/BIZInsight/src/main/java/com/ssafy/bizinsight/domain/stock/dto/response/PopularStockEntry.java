package com.ssafy.bizinsight.domain.stock.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class PopularStockEntry {

    private Long companyId;
    private String companyName;
    private String stockCode;
    private Double differenceRate;
    private Long transactionCnt;
}

