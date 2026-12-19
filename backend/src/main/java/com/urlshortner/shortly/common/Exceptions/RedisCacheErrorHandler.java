package com.urlshortner.shortly.common.Exceptions;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.dao.QueryTimeoutException;
import org.springframework.data.redis.RedisConnectionFailureException;


@Slf4j
public class RedisCacheErrorHandler implements CacheErrorHandler {

    @Override
    public void handleCacheGetError(RuntimeException exception, Cache cache, Object key) {
        handleAvailabilityError("GET", exception, cache);
    }

    @Override
    public void handleCachePutError(RuntimeException exception, Cache cache, Object key, Object value) {
        handleAvailabilityError("PUT", exception, cache);
    }

    @Override
    public void handleCacheEvictError(RuntimeException exception, Cache cache, Object key) {
        if ("analyticsDashboardCache".equals(cache.getName())) {
            handleAvailabilityError("EVICT", exception, cache);
            return;
        }
        throw exception;
    }

    @Override
    public void handleCacheClearError(RuntimeException exception, Cache cache) {
        throw exception;
    }

    private void handleAvailabilityError(String operation, RuntimeException exception, Cache cache) {
        if (exception instanceof RedisConnectionFailureException || exception instanceof QueryTimeoutException) {
            log.warn(
                    "Redis {} failed for cache '{}'. Cause: {}",
                    operation,
                    cache.getName(),
                    exception.getClass().getSimpleName()
            );

            return;
        }

        // Unexpected errors should not be silently ignored.
        throw exception;
    }
}