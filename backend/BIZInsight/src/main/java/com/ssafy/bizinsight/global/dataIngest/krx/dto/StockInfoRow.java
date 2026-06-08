package com.ssafy.bizinsight.global.dataIngest.krx.dto;

public record StockInfoRow(
    String standardCode,
    String stockCode,
    String nameKor,
    String nameKorShort,
    String nameEng,
    String listedDate,
    String marketType,
    Long listedShares
) {

}
