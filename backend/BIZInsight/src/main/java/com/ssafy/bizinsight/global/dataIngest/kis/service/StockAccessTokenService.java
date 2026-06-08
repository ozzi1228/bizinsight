package com.ssafy.bizinsight.global.dataIngest.kis.service;

public interface StockAccessTokenService {
    void refreshAccessToken();

    String getAccessToken();
}
