
package io.github.hyfsy.frame.swh;

import com.alibaba.fastjson.JSON;
import com.alibaba.csp.ahas.shaded.com.alibaba.nacos.api.config.listener.AbstractListener;
import com.taobao.csp.switchcenter.acm.AcmManager;
import com.taobao.csp.switchcenter.bean.PersistenceSwitch;
import com.taobao.csp.switchcenter.util.SwitchUtil;
import org.springframework.beans.factory.config.YamlMapFactoryBean;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.util.StringUtils;

import java.util.*;

/**
 * switch.yaml
 *
 * applicationName:
 *   tagName(default global):
 *     key: value
 */
public class SwitchConfigListener extends AbstractListener {

    private final String appName;
    // dynamic
    private final TagProvider tagProvider;

    private final CompatibleSwitchProperties properties;

    public SwitchConfigListener(String appName, TagProvider tagProvider, CompatibleSwitchProperties properties) {
        this.appName = appName;
        this.tagProvider = tagProvider;
        this.properties = properties;
    }

    @Override
    public void receiveConfigInfo(String data) {

        Map<String, String> switchConfig = parse(data);

        // index
        List<PersistenceSwitch> persistenceSwitches = new ArrayList<>();
        long lastModifiedTime = new Date().getTime();
        switchConfig.forEach((k, v) -> persistenceSwitches.add(new PersistenceSwitch(k, lastModifiedTime)));
        switchConfig.put(AcmManager.PERSISTENCE_SWITCH_ID, JSON.toJSONString(persistenceSwitches));

        // set
        AcmManager.setValueFromDiamond(SwitchUtil.getAppName(), properties.getDataId(), switchConfig);
    }

    public Map<String, String> parse(String data) {
        if (!StringUtils.hasText(data)) {
            return Collections.emptyMap();
        }

        YamlMapFactoryBean yamlFactory = new YamlMapFactoryBean();
        yamlFactory.setResources(new ByteArrayResource(data.getBytes()));

        Map<String, Object> yamlMap = yamlFactory.getObject();
        Object appConfig = yamlMap.get(appName);
        if (!(appConfig instanceof Map)) {
            return Collections.emptyMap();
        }

        Object globalConfig = ((Map<?, ?>)appConfig).get(properties.getGlobalConfigTag());
        if (!(globalConfig instanceof Map)) {
            globalConfig = null;
        }
        String tag = tagProvider.getTag();
        Object tagConfig = StringUtils.hasText(tag) ? ((Map<?, ?>)appConfig).get(tag) : null;
        if (!(tagConfig instanceof Map)) {
            tagConfig = null;
        }
        if (tagConfig == null && globalConfig == null) {
            return Collections.emptyMap();
        }

        Map<String, Object> switchConfig = new LinkedHashMap<>();
        if (globalConfig != null) {
            switchConfig.putAll((Map<String, Object>)globalConfig);
        }
        if (tagConfig != null) {
            switchConfig.putAll((Map<String, Object>)tagConfig);
        }

        // transform
        switchConfig.forEach((k, v) -> {
            if (!(v instanceof String)) {
                switchConfig.put(k, JSON.toJSONString(v)); // 打平，全转换为json string类型
            }
        });

        return (Map) switchConfig;
    }
}
