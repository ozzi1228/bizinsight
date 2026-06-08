package com.ssafy.bizinsight.global.dataIngest.kis.service;

import com.ssafy.bizinsight.global.dataIngest.kis.dto.request.AccessTokenRequest;
import com.ssafy.bizinsight.global.dataIngest.kis.dto.response.AccessTokenResponse;
import com.ssafy.bizinsight.global.dataIngest.kis.util.StockAccessTokenClient;
import com.ssafy.bizinsight.infra.redis.entity.StockAccessTokenCacheEntity;
import com.ssafy.bizinsight.infra.redis.repository.StockAccessTokenCacheRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatusCode;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class StockAccessTokenServiceImpl implements StockAccessTokenService {

    private final StockAccessTokenCacheRepository tokenCacheRepository;
    private final StockAccessTokenClient stockAccessTokenClient;
    private final StockAccessTokenCacheRepository stockAccessTokenCacheRepository;

    @Scheduled(fixedDelay = 60 * 1000 * 60 * 24)
    @Override
    public void refreshAccessToken() {
        AccessTokenRequest request = AccessTokenRequest.builder()
                .grantType(stockAccessTokenClient.getGrantType())
                .appKey(stockAccessTokenClient.getAppKey())
                .appSecret(stockAccessTokenClient.getAppsecret())
                .build();

        AccessTokenResponse response = stockAccessTokenClient.getWebClient()
                .post()
                .uri("/oauth2/tokenP")
                .bodyValue(request)
                .retrieve()
                .onStatus(HttpStatusCode::isError, clientResponse ->
                        clientResponse.bodyToMono(String.class)
                                .map(body -> new RuntimeException("한국투자증권 AccessToken 발급 오류: " + body))
                )
                .bodyToMono(AccessTokenResponse.class)
                .block();

        tokenCacheRepository.save(
                StockAccessTokenCacheEntity.builder()
                        .key("accessToken")
                        .accessToken(response.getAccessToken())
                        .expiresIn(response.getExpiresIn())
                        .build()
        );
    }

    @Override
    public String getAccessToken() {
        Optional<StockAccessTokenCacheEntity> accessTokenCacheDto = stockAccessTokenCacheRepository.findById("accessToken");

        if(accessTokenCacheDto.isPresent()) {
            return accessTokenCacheDto.get().getAccessToken();
        }

        refreshAccessToken();

        Optional<StockAccessTokenCacheEntity> refreshedToken = stockAccessTokenCacheRepository.findById("accessToken");

        return refreshedToken
                .orElseThrow(() -> new RuntimeException("AccessToken 갱신 실패"))
                .getAccessToken();
    }
}
