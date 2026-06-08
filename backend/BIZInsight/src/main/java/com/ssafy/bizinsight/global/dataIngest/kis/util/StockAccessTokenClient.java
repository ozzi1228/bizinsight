package com.ssafy.bizinsight.global.dataIngest.kis.util;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
@Getter
public class StockAccessTokenClient {

    private final WebClient webClient;
    private final String grantType;
    private final String appKey;
    private final String appsecret;

    public StockAccessTokenClient(
        @Value("${stock.base-url}") String baseUrl,
        @Value("${stock.grant-type}") String grantType,
        @Value("${stock.app-key}") String appKey,
        @Value("${stock.app-secret}") String appsecret
    ) {
        this.webClient = WebClient.builder()
            .baseUrl(baseUrl)
            .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
            .build();
        this.grantType = grantType;
        this.appKey = appKey;
        this.appsecret = appsecret;
    }
}
