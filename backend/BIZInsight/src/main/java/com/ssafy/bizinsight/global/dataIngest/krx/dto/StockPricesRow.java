package com.ssafy.bizinsight.global.dataIngest.krx.dto;

public record StockPricesRow(
    String stockCode,
    int endPrice,
    int difference,
    double differenceRate,
    int startPrice,
    int highPrice,
    int lowPrice,
    long transactionCnt,
    long transactionAmount,
    long marketCap
) {

}
