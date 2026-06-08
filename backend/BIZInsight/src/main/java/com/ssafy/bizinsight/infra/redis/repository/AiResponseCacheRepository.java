package com.ssafy.bizinsight.infra.redis.repository;

import com.ssafy.bizinsight.infra.redis.entity.AiResponseCacheEntity;
import org.springframework.data.repository.CrudRepository;

public interface AiResponseCacheRepository extends CrudRepository<AiResponseCacheEntity, String> {

}

