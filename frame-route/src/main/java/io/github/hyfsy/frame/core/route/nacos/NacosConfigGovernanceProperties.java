
package io.github.hyfsy.frame.core.route.nacos;

import com.alibaba.cloud.nacos.NacosConfigProperties;
import io.github.hyfsy.frame.common.constant.FrameConstants;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(FrameConstants.PROPERTY_PREFIX + ".governance.config.nacos")
public class NacosConfigGovernanceProperties {

    /**
     * TODO 这边默认需要改为false，但有2.0兼容问题，此处暂时为true
     * <p>
     * 治理配置是否通过组隔离，是则进行命名空间+组隔离，使用 {@link NacosConfigProperties#getGroup()} 指定的组，否则仅进行命名空间隔离，使用
     * {@link #getGlobalGroup()}
     */
    private boolean groupIsolation = true;
    /**
     * 命名空间隔离时的默认组名称
     */
    private String globalGroup = "governance";

    public boolean isGroupIsolation() {
        return groupIsolation;
    }

    public void setGroupIsolation(boolean groupIsolation) {
        this.groupIsolation = groupIsolation;
    }

    public String getGlobalGroup() {
        return globalGroup;
    }

    public void setGlobalGroup(String globalGroup) {
        this.globalGroup = globalGroup;
    }
}
