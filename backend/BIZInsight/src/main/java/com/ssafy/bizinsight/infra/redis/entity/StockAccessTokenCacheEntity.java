package com.ssafy.bizinsight.infra.redis.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.TimeToLive;

@Getter
@NoArgsConstructor
@RedisHash(value = "stock")
@Builder
@AllArgsConstructor
public class StockAccessTokenCacheEntity {

    @Id
    private String key;

    private String accessToken;

    @TimeToLive
    private Long expiresIn;
}
