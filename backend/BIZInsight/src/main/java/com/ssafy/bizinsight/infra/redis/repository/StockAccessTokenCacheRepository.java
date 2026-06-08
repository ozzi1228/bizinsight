package com.ssafy.bizinsight.infra.redis.repository;

import com.ssafy.bizinsight.infra.redis.entity.StockAccessTokenCacheEntity;
import org.springframework.data.repository.CrudRepository;

public interface StockAccessTokenCacheRepository extends CrudRepository<StockAccessTokenCacheEntity, String> {

}
