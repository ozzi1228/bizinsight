package com.ssafy.bizinsight.global.dataIngest.krx.dto;

public record CompanyInfoRow(
    String stockCode,
    String sectorCode,
    String sectorName
) { }
