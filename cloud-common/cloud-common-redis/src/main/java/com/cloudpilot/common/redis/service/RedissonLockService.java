package com.cloudpilot.common.redis.service;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * Redisson 分布式锁服务
 */
public interface RedissonLockService {

    /**
     * 加锁执行，允许抛出受检异常
     */
    <T> T executeWithLockThrows(String key, int waitTime, TimeUnit unit, SupplierThrow<T> supplier) throws Throwable;

    /**
     * 加锁执行
     */
    <T> T executeWithLock(String key, int waitTime, TimeUnit unit, Supplier<T> supplier);

    @FunctionalInterface
    interface SupplierThrow<T> {

        T get() throws Throwable;
    }
}
