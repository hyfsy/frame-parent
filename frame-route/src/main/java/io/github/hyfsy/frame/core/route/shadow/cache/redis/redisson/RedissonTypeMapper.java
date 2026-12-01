
package io.github.hyfsy.frame.core.route.shadow.cache.redis.redisson;

import org.redisson.Redisson;
import org.redisson.RedissonReactive;
import org.redisson.RedissonRx;
import org.redisson.api.*;
import org.redisson.api.mapreduce.RMapReduceExecutor;
import org.redisson.command.CommandAsyncExecutor;
import org.redisson.command.CommandSyncExecutor;
import org.redisson.executor.RemoteExecutorService;
import org.redisson.executor.RemoteExecutorServiceAsync;
import org.redisson.reactive.CommandReactiveExecutor;
import org.redisson.rx.CommandRxExecutor;

import java.util.LinkedHashMap;
import java.util.Map;

public class RedissonTypeMapper {

    public static boolean is(Object target, Class<?> type) {
        RType rType = rtypeMap.get(type);
        if (rType == null) {
            // throw new UnsupportedOperationException(type.getName());
            return type.isInstance(target) || target instanceof Class && type.isAssignableFrom(((Class<?>) target));
        }
        return rType.is(target) || type.isInstance(target); // 多类型精确匹配+实例匹配
    }

    private static final Map<Class<?>, RType> rtypeMap = new LinkedHashMap<>();

    static {
        register(RedissonClient.class, null, RedissonReactiveClient.class, RedissonRxClient.class);
        register(Redisson.class, null, RedissonReactive.class, RedissonRx.class);
        register(RStream.class, RStreamAsync.class, RStreamReactive.class, RStreamRx.class);
        register(RAtomicDouble.class, RAtomicDoubleAsync.class, RAtomicDoubleReactive.class, RAtomicDoubleRx.class);
        register(RAtomicLong.class, RAtomicLongAsync.class, RAtomicLongReactive.class, RAtomicLongRx.class);
        register(RBatch.class, null, RBatchReactive.class, RBatchRx.class);
        register(RBinaryStream.class, null, null, null);
        register(RBitSet.class, RBitSetAsync.class, RBitSetReactive.class, RBitSetRx.class);
        register(RBlockingDeque.class, RBlockingDequeAsync.class, RBlockingDequeReactive.class, RBlockingDequeRx.class);
        register(RBlockingQueue.class, RBlockingQueueAsync.class, RBlockingQueueReactive.class, RBlockingQueueRx.class);
        register(RBloomFilter.class, null, null, null);
        register(RBoundedBlockingQueue.class, RBoundedBlockingQueueAsync.class, null, null);
        register(RBucket.class, RBucketAsync.class, RBucketReactive.class, RBucketRx.class);
        register(RBuckets.class, RBucketsAsync.class, null, null);
        register(null, RCollectionAsync.class, RCollectionReactive.class, RCollectionRx.class);
        register(RCountDownLatch.class, RCountDownLatchAsync.class, null, null);
        register(RDelayedQueue.class, null, null, null);
        register(RDeque.class, RDequeAsync.class, RDequeReactive.class, RDequeRx.class);
        register(RDestroyable.class, null, null, null);
        register(RDoubleAdder.class, null, null, null);
        register(RExecutorService.class, RExecutorServiceAsync.class, null, null);
        register(RExpirable.class, RExpirableAsync.class, RExpirableReactive.class, RExpirableRx.class);
        register(RGeo.class, RGeoAsync.class, RGeoReactive.class, RGeoRx.class);
        register(RHyperLogLog.class, RHyperLogLogAsync.class, RHyperLogLogReactive.class, RHyperLogLogRx.class);
        register(RKeys.class, RKeysAsync.class, RKeysReactive.class, RKeysRx.class);
        register(RLexSortedSet.class, RLexSortedSetAsync.class, RLexSortedSetReactive.class, RLexSortedSetRx.class);
        register(RList.class, RListAsync.class, RListReactive.class, RListRx.class);
        register(RListMultimap.class, RListMultimapCache.class, RListMultimapReactive.class, RListMultimapRx.class);
        register(RLock.class, RLockAsync.class, RLockReactive.class, RLockRx.class);
        register(RLongAdder.class, null, null, null);
        register(RMap.class, RMapAsync.class, RMapReactive.class, RMapRx.class);
        register(RMapCache.class, RMapCacheAsync.class, RMapCacheReactive.class, RMapCacheRx.class);
        register(RMultimap.class, RMultimapAsync.class, RMultimapReactive.class, RMultimapRx.class);
        register(RMultimapCache.class, RMultimapCacheAsync.class, null, null);
        register(RObject.class, RObjectAsync.class, RObjectReactive.class, RObjectRx.class);
        register(RPatternTopic.class, null, RPatternTopicReactive.class, RPatternTopicRx.class);
        register(RPermitExpirableSemaphore.class, RPermitExpirableSemaphoreAsync.class, RPermitExpirableSemaphoreReactive.class, RPermitExpirableSemaphoreRx.class);
        register(RPriorityBlockingDeque.class, null, null, null);
        register(RPriorityBlockingQueue.class, null, null, null);
        register(RPriorityDeque.class, null, null, null);
        register(RPriorityQueue.class, null, null, null);
        register(RQueue.class, RQueueAsync.class, RQueueReactive.class, RQueueRx.class);
        register(RRateLimiter.class, RRateLimiterAsync.class, RRateLimiterReactive.class, RRateLimiterRx.class);
        register(RReadWriteLock.class, null, RReadWriteLockReactive.class, RReadWriteLockRx.class);
        register(RRemoteService.class, null, null, null);
        register(RRingBuffer.class, RRingBufferAsync.class, RRingBufferReactive.class, RRingBufferRx.class);
        register(RScheduledExecutorService.class, RScheduledExecutorServiceAsync.class, null, null);
        register(RScoredSortedSet.class, RScoredSortedSetAsync.class, RScoredSortedSetReactive.class, RScoredSortedSetRx.class);
        register(RScript.class, RScriptAsync.class, RScriptReactive.class, RScriptRx.class);
        register(RSemaphore.class, RSemaphoreAsync.class, RSemaphoreReactive.class, RSemaphoreRx.class);
        register(RSet.class, RSetAsync.class, RSetReactive.class, RSetRx.class);
        register(RSetCache.class, RSetCacheAsync.class, RSetCacheReactive.class, RSetCacheRx.class);
        register(RSetMultimap.class, RSetMultimapCache.class, RSetMultimapReactive.class, RSetMultimapRx.class);
        register(RSortable.class, RSortableAsync.class, RSortableReactive.class, RSortableRx.class);
        register(RSortedSet.class, null, null, null);
        register(RStream.class, RStreamAsync.class, RStreamReactive.class, RStreamRx.class);
        register(RTopic.class, RTopicAsync.class, RTopicReactive.class, RTopicRx.class);
        register(RTransaction.class, null, RTransactionReactive.class, RTransactionRx.class);

        register(RemoteExecutorService.class, RemoteExecutorServiceAsync.class, null, null);
        register(CommandSyncExecutor.class, CommandAsyncExecutor.class, CommandReactiveExecutor.class, CommandRxExecutor.class);
        register(RMapReduceExecutor.class, null, null, null);
        register(null, CacheAsync.class, CacheReactive.class, CacheRx.class);
    }

    private static void register(Class<?> type, Class<?> asyncType, Class<?> reactiveType, Class<?> rxType) {
        RType rType = new RType(type, asyncType, reactiveType, rxType);
        rtypeMap.put(rType.getMainType(), rType);
    }

    private static class RType {
        private final Class<?> type;
        private final Class<?> asyncType;
        private final Class<?> reactiveType;
        private final Class<?> rxType;

        public RType(Class<?> type, Class<?> asyncType, Class<?> reactiveType, Class<?> rxType) {
            this.type = type;
            this.asyncType = asyncType;
            this.reactiveType = reactiveType;
            this.rxType = rxType;
        }

        public boolean is(Object target) {
            return type != null && (type.isInstance(target) || target instanceof Class && type == ((Class<?>) target))
                    || asyncType != null && (asyncType.isInstance(target) || target instanceof Class && asyncType == ((Class<?>) target))
                    || reactiveType != null && (reactiveType.isInstance(target) || target instanceof Class && reactiveType == ((Class<?>) target))
                    || rxType != null && (rxType.isInstance(target) || target instanceof Class && rxType == ((Class<?>) target));
        }

        public Class<?> getMainType() {
            if (type != null) {
                return type;
            }
            if (asyncType != null) {
                return asyncType;
            }
            if (reactiveType != null) {
                return reactiveType;
            }
            if (rxType != null) {
                return rxType;
            }
            throw new UnsupportedOperationException("All type are null");
        }
    }
}
