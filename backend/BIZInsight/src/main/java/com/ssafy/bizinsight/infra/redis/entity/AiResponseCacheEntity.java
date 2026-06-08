package com.ssafy.bizinsight.infra.redis.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.TimeToLive;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@RedisHash(value = "ai_response")
public class AiResponseCacheEntity {

    @Id
    private String key;

    private String response;

    @TimeToLive
    private Long ttl;
}

