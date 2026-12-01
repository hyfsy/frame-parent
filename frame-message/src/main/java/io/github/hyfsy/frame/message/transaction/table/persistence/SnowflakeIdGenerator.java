
package io.github.hyfsy.frame.message.transaction.table.persistence;

import java.util.Random;

/**
 * 内置雪花算法ID生成器
 *
 * <pre>
 * 64bit结构：
 * | 1bit 符号位(恒0) | 41bit 时间戳(毫秒，相对自定义纪元) | 5bit 数据中心ID | 5bit 机器ID | 12bit 序列号 |
 * </pre>
 */
public class SnowflakeIdGenerator {

    /** 自定义纪元 2020-01-01T00:00:00Z (ms)，可用约69年 */
    private static final long TWEPOCH = 1577836800000L;

    private static final long WORKER_ID_BITS = 5L;
    private static final long DATACENTER_ID_BITS = 5L;
    private static final long SEQUENCE_BITS = 12L;

    private static final long MAX_WORKER_ID = ~(-1L << WORKER_ID_BITS); // 31
    private static final long MAX_DATACENTER_ID = ~(-1L << DATACENTER_ID_BITS); // 31

    private static final long WORKER_ID_SHIFT = SEQUENCE_BITS; // 12
    private static final long DATACENTER_ID_SHIFT = SEQUENCE_BITS + WORKER_ID_BITS; // 17
    private static final long TIMESTAMP_SHIFT = SEQUENCE_BITS + WORKER_ID_BITS + DATACENTER_ID_BITS; // 22

    private static final long SEQUENCE_MASK = ~(-1L << SEQUENCE_BITS); // 4095

    /** 允许等待的时钟回拨阈值(ms) */
    private static final long MAX_BACKWARD_MS = 5L;

    private final long workerId;
    private final long datacenterId;

    /** 上次生成ID的时间戳(ms) */
    private long lastTimestamp = -1L;
    /** 当前毫秒内的序列号 */
    private long sequence = 0L;

    public SnowflakeIdGenerator() {
        this(new Random().nextInt(32), new Random().nextInt(32));
    }

    public SnowflakeIdGenerator(long workerId, long datacenterId) {
        if (workerId < 0 || workerId > MAX_WORKER_ID) {
            throw new IllegalArgumentException(
                "workerId must be between 0 and " + MAX_WORKER_ID + ", but: " + workerId);
        }
        if (datacenterId < 0 || datacenterId > MAX_DATACENTER_ID) {
            throw new IllegalArgumentException(
                "datacenterId must be between 0 and " + MAX_DATACENTER_ID + ", but: " + datacenterId);
        }
        this.workerId = workerId;
        this.datacenterId = datacenterId;
    }

    /**
     * 生成全局唯一ID
     *
     * @return 趋势递增的全局唯一ID
     */
    public synchronized long nextId() {
        long timestamp = System.currentTimeMillis();

        if (timestamp < lastTimestamp) {
            timestamp = waitTilClockForward(timestamp);
        }

        if (timestamp == lastTimestamp) {
            // 同一毫秒内序列号自增
            sequence = (sequence + 1) & SEQUENCE_MASK;
            if (sequence == 0) {
                // 当前毫秒序列号耗尽，自旋等待下一毫秒
                timestamp = tilNextMillis(lastTimestamp);
            }
        } else {
            sequence = 0L;
        }

        lastTimestamp = timestamp;

        return ((timestamp - TWEPOCH) << TIMESTAMP_SHIFT)
            | (datacenterId << DATACENTER_ID_SHIFT)
            | (workerId << WORKER_ID_SHIFT)
            | sequence;
    }

    /** 时钟回拨：回拨幅度在阈值内则等待时钟追上，否则拒绝生成 */
    private long waitTilClockForward(long timestamp) {
        long offset = lastTimestamp - timestamp;
        if (offset > MAX_BACKWARD_MS) {
            throw new IllegalStateException("Clock moved backwards, refuse to generate id, offset: " + offset + "ms");
        }
        try {
            wait(offset << 1);
            timestamp = System.currentTimeMillis();
            if (timestamp < lastTimestamp) {
                throw new IllegalStateException(
                    "Clock moved backwards, refuse to generate id, offset: " + (lastTimestamp - timestamp) + "ms");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for clock moving forward", e);
        }
        return timestamp;
    }

    private long tilNextMillis(long lastTimestamp) {
        long timestamp = System.currentTimeMillis();
        while (timestamp <= lastTimestamp) {
            timestamp = System.currentTimeMillis();
        }
        return timestamp;
    }
}
