package com.ssafy.bizinsight.global.dataIngest.kis.dto.response;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class AccessTokenResponse {
    private String accessToken;
    private Long expiresIn;
    private String accessTokenTokenExpired;
}
