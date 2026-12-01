
package io.github.hyfsy.frame.core.web.feign;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

import io.github.hyfsy.frame.common.constant.FrameConstants;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.DeprecatedConfigurationProperty;

@ConfigurationProperties(FrameConstants.PROPERTY_PREFIX + ".api.v4.web.feign.query")
public class FeignQueryProperties {

    private boolean encode = false;
    private List<String> blockList = Collections.singletonList("serialVersionUID");

    @DeprecatedConfigurationProperty
    public boolean isEncode() {
        return encode;
    }

    public void setEncode(boolean encode) {
        this.encode = encode;
    }

    public List<String> getBlockList() {
        return this.blockList;
    }

    public void setBlockList(List<String> blockList) {
        List<String> tempList = new ArrayList<>();
        tempList.addAll(this.blockList);
        tempList.addAll(blockList);
        this.blockList = new ArrayList<>(new HashSet<>(tempList));
    }
}
