
package io.github.hyfsy.frame.core.route.governance.lossless;

import io.github.hyfsy.frame.core.route.governance.GovernanceConfigHelper;
import io.github.hyfsy.frame.core.route.governance.GovernanceConfigRepository;

import java.util.function.Function;

/**
 * 方便当前服务内直接使用
 */
public class LosslessConfigProxy extends LosslessConfig {

    private static final Delay DEFAULT_DELAY_CONFIG = new Delay();
    private static final Grace DEFAULT_GRACE_CONFIG = new Grace();
    private static final Notice DEFAULT_NOTICE_CONFIG = new Notice();
    private static final Warmup DEFAULT_WARMUP_CONFIG = new Warmup();

    private final String appName;
    public final GovernanceConfigRepository governanceConfigRepository;

    public LosslessConfigProxy(String appName, GovernanceConfigRepository governanceConfigRepository) {
        this.appName = appName;
        this.governanceConfigRepository = governanceConfigRepository;
    }

    public boolean isEnabled() {
        return ifConfigPresent(LosslessConfig::isEnabled, false);
    }

    public void setEnabled(boolean enabled) {
        throw new UnsupportedOperationException();
    }

    public long getWarmupTime() {
        return ifConfigPresent(LosslessConfig::getWarmupTime, 120L);
    }

    public void setWarmupTime(long warmupTime) {
        throw new UnsupportedOperationException();
    }

    public double getFuncType() {
        return ifConfigPresent(LosslessConfig::getFuncType, 2D);
    }

    public void setFuncType(double funcType) {
        throw new UnsupportedOperationException();
    }

    public long getDelayTime() {
        return ifConfigPresent(LosslessConfig::getDelayTime, 0L);
    }

    public void setDelayTime(long delayTime) {
        throw new UnsupportedOperationException();
    }

    public boolean isAligned() {
        return ifConfigPresent(LosslessConfig::isAligned, true);
    }

    public void setAligned(boolean aligned) {
        throw new UnsupportedOperationException();
    }

    public boolean isRelated() {
        return ifConfigPresent(LosslessConfig::isRelated, false);
    }

    public void setRelated(boolean related) {
        throw new UnsupportedOperationException();
    }

    public boolean isDetail() {
        return ifConfigPresent(LosslessConfig::isDetail, true);
    }

    public void setDetail(boolean detail) {
        throw new UnsupportedOperationException();
    }

    public boolean isNotify() {
        return ifConfigPresent(LosslessConfig::isNotify, false);
    }

    public void setNotify(boolean notify) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Delay getDelay() {
        return ifConfigPresent(LosslessConfig::getDelay, DEFAULT_DELAY_CONFIG);
    }

    @Override
    public void setDelay(Delay delay) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Warmup getWarmup() {
        return ifConfigPresent(LosslessConfig::getWarmup, DEFAULT_WARMUP_CONFIG);
    }

    @Override
    public void setWarmup(Warmup warmup) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Notice getNotice() {
        return ifConfigPresent(LosslessConfig::getNotice, DEFAULT_NOTICE_CONFIG);
    }

    @Override
    public void setNotice(Notice notice) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Grace getGrace() {
        return ifConfigPresent(LosslessConfig::getGrace, DEFAULT_GRACE_CONFIG);
    }

    @Override
    public void setGrace(Grace grace) {
        throw new UnsupportedOperationException();
    }

    protected <T> T ifConfigPresent(Function<LosslessConfig, T> consumer, T defaultValue) {
        LosslessConfig config =
            GovernanceConfigHelper.getLosslessConfig(governanceConfigRepository.getGovernanceConfig(), appName);
        if (config != null) {
            T value = consumer.apply(config);
            if (value != null) {
                return value;
            }
        }
        return defaultValue;
    }
}
