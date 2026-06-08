package com.ssafy.bizinsight.domain.company.dto;

public record SectorDistributionRow (
    String sectorName,
    Long companyCount,
    Long stockCount,
    Long listedStockCount,
    Long marketCap,
    Double marketCapRate,
    Long tradingVolume,
    Double tradingVolumeRate,
    Long transactionAmount,
    Double transactionAmountRate
){ }
