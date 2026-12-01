
package io.github.hyfsy.frame.core.route.governance;

import io.github.hyfsy.frame.core.route.governance.lossless.LosslessConfig;
import io.github.hyfsy.frame.core.route.governance.message.MessageGrayConfig;
import io.github.hyfsy.frame.core.route.governance.swimminglane.SwimmingLaneConfig;
import io.github.hyfsy.frame.core.route.governance.zone.AvailabilityZoneConfig;
import io.github.hyfsy.frame.core.route.shadow.baffle.BaffleConfigs;
import io.github.hyfsy.frame.core.route.shadow.database.ShadowDataSourceConfigs;
import io.github.hyfsy.frame.core.route.mock.MockConfigs;
import io.github.hyfsy.frame.core.route.shadow.job.ShadowJobConfigs;
import io.github.hyfsy.frame.core.route.shadow.mq.ShadowMQConfigs;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.ShadowRedisConfigs;

public class ServiceGovernanceConfig {

    private String serviceName;

    private MessageGrayConfig messageGrayConfig;

    private SwimmingLaneConfig swimmingLaneConfig;

    private AvailabilityZoneConfig availabilityZoneConfig;

    private LosslessConfig losslessConfig;

    private MockConfigs mockConfigs;

    private ShadowDataSourceConfigs shadowDataSourceConfigs;

    private ShadowJobConfigs shadowJobConfigs;

    private ShadowMQConfigs shadowMQConfigs;

    private ShadowRedisConfigs shadowRedisConfigs;

    private BaffleConfigs baffleConfigs;

    // ext

    private boolean enabled = true;
    private boolean mqEnabled = false;
    private boolean dbEnabled = false;
    private long entryApplicationName; // gw
    private boolean recordRouteDetail = false;

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public MessageGrayConfig getMessageGrayConfig() {
        return messageGrayConfig;
    }

    public void setMessageGrayConfig(MessageGrayConfig messageGrayConfig) {
        this.messageGrayConfig = messageGrayConfig;
    }

    public SwimmingLaneConfig getSwimmingLaneConfig() {
        return swimmingLaneConfig;
    }

    public void setSwimmingLaneConfig(SwimmingLaneConfig swimmingLaneConfig) {
        this.swimmingLaneConfig = swimmingLaneConfig;
    }

    public AvailabilityZoneConfig getAvailabilityZoneConfig() {
        return availabilityZoneConfig;
    }

    public void setAvailabilityZoneConfig(AvailabilityZoneConfig availabilityZoneConfig) {
        this.availabilityZoneConfig = availabilityZoneConfig;
    }

    public LosslessConfig getLosslessConfig() {
        return losslessConfig;
    }

    public void setLosslessConfig(LosslessConfig losslessConfig) {
        this.losslessConfig = losslessConfig;
    }

    public MockConfigs getMockConfigs() {
        return mockConfigs;
    }

    public void setMockConfigs(MockConfigs mockConfigs) {
        this.mockConfigs = mockConfigs;
    }

    public ShadowDataSourceConfigs getShadowDataSourceConfigs() {
        return shadowDataSourceConfigs;
    }

    public void setShadowDataSourceConfigs(ShadowDataSourceConfigs shadowDataSourceConfigs) {
        this.shadowDataSourceConfigs = shadowDataSourceConfigs;
    }

    public ShadowJobConfigs getShadowJobConfigs() {
        return shadowJobConfigs;
    }

    public void setShadowJobConfigs(ShadowJobConfigs shadowJobConfigs) {
        this.shadowJobConfigs = shadowJobConfigs;
    }

    public ShadowMQConfigs getShadowMQConfigs() {
        return shadowMQConfigs;
    }

    public void setShadowMQConfigs(ShadowMQConfigs shadowMQConfigs) {
        this.shadowMQConfigs = shadowMQConfigs;
    }

    public ShadowRedisConfigs getShadowRedisConfigs() {
        return shadowRedisConfigs;
    }

    public void setShadowRedisConfigs(ShadowRedisConfigs shadowRedisConfigs) {
        this.shadowRedisConfigs = shadowRedisConfigs;
    }

    public BaffleConfigs getBaffleConfigs() {
        return baffleConfigs;
    }

    public void setBaffleConfigs(BaffleConfigs baffleConfigs) {
        this.baffleConfigs = baffleConfigs;
    }
}
