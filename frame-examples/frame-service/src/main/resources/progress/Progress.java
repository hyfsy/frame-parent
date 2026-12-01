

package io.github.hyfsy.common.progress;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import io.github.hyfsy.common.context.ApplicationContextProvider;
import io.github.hyfsy.common.dao.RedisDao;
import io.github.hyfsy.common.utils.CommonCollectionUtil;

/**
 * 
 *
 * @since 1.0.0
 * @author hyf
 */
public class Progress {

    public static final String PROGRESS_KEY_PREFIX = "PROGRESS:";
    public static final String PROGRESS_DATA_KEY_PREFIX = "PROGRESS_DATA:";
    public static final String PROGRESS_CONTROL_KEY = "PROGRESS_CONTROL:";
    public static final long STARTED_P = 0;
    public static final long FINISHED_P = 100;
    public static final long STOPPED_P = -1;

    private static final int CTL_NOT_START = 1;
    private static final int CTL_STARTED = 2;
    private static final int CTL_STOPPED = 3;

    private static final long TTL_UNSET = -1;

    private final String progressId;
    private final long total;
    private long ttlSecond = TimeUnit.MINUTES.toSeconds(30); // 默认30m自动过期
    private List<ProgressListener> progressListeners;

    private Progress(String progressId, long total) {
        this.progressId = progressId;
        this.total = total;
    }

    public static String generateProgressId() {
        return UUID.randomUUID().toString();
    }

    public static Progress create(String progressId) {
        return create(progressId, FINISHED_P);
    }

    public static Progress create(String progressId, long total) {
        return new Progress(progressId, total);
    }

    public void setTTL(long ttl, TimeUnit unit) {
        this.ttlSecond = unit.toSeconds(ttl);
    }

    public String getId() {
        return progressId;
    }

    public long getTotal() {
        return total;
    }

    public long get() {
        String progressString = getProgress();
        if (progressString == null) {
            return STARTED_P;
        }
        return Long.parseLong(progressString);
    }

    public void set(long progress) {
        if (progress < 0 || progress > total) {
            throw new IllegalArgumentException(
                "Progress must greater than 0 and less than " + total + ", current: " + progress);
        }
        setProgress(progress);
        notifyProgress(progress, total);
    }

    public void start() {
        set(STARTED_P);
    }

    public void finish() {
        set(total);
    }

    public boolean isFinished() {
        long progress = get();
        return progress == total || progress == STOPPED_P;
    }

    public void stop() {
        redisSet(PROGRESS_CONTROL_KEY + progressId, String.valueOf(CTL_STOPPED), ttlSecond);
    }

    public boolean isStopped() {
        Integer status = getStatus();
        if (status == null) {
            return false;
        }
        return status == CTL_STOPPED;
    }

    public void addListener(ProgressListener progressListener) {
        if (this.progressListeners == null) {
            this.progressListeners = new ArrayList<>();
        }
        this.progressListeners.add(progressListener);
    }

    public void setData(Object data) {
        redisSet(PROGRESS_DATA_KEY_PREFIX + progressId, JSON.toJSONString(data), ttlSecond);
    }

    public Object getData() {
        String dataJson = redisGet(PROGRESS_DATA_KEY_PREFIX + progressId);
        if (dataJson == null) {
            return new JSONObject();
        }
        return JSON.parse(dataJson);
    }

    public <T> T getData(Class<T> clazz) {
        String dataJson = redisGet(PROGRESS_DATA_KEY_PREFIX + progressId);
        if (dataJson == null) {
            return null;
        }
        return JSON.parseObject(dataJson, clazz);
    }

    public void remove() {
        redisDel(PROGRESS_KEY_PREFIX + progressId);
        redisDel(PROGRESS_DATA_KEY_PREFIX + progressId);
        redisDel(PROGRESS_CONTROL_KEY + progressId);
    }

    private String getProgress() {
        return redisGet(PROGRESS_KEY_PREFIX + progressId);
    }

    private Integer getStatus() {
        String ctlJson = redisGet(PROGRESS_CONTROL_KEY + progressId);
        if (ctlJson == null) {
            return null;
        }
        return Integer.parseInt(ctlJson);
    }

    private void setProgress(long progress) {
        redisSet(PROGRESS_KEY_PREFIX + progressId, String.valueOf(progress), ttlSecond);
    }

    private void notifyProgress(long progress, long total) {
        if (CommonCollectionUtil.isNotEmpty(progressListeners)) {
            for (ProgressListener progressListener : progressListeners) {
                progressListener.onProgress(progress, total);
            }
        }
    }

    private String redisGet(String key) {
        RedisDao redisDao = ApplicationContextProvider.getBean(RedisDao.class);
        return redisDao.get(key);
    }

    private void redisSet(String key, String value, long ttlSecond) {
        RedisDao redisDao = ApplicationContextProvider.getBean(RedisDao.class);
        if (ttlSecond == TTL_UNSET) {
            redisDao.set(key, value);
        } else {
            redisDao.set(key, value, ttlSecond);
        }
    }

    private void redisDel(String key) {
        RedisDao redisDao = ApplicationContextProvider.getBean(RedisDao.class);
        redisDao.del(key);
    }

}
