
package io.github.hyfsy.frame.core.route.governance.swimminglane;

import java.util.*;

public class SwimmingLaneConfig {

    private boolean strict; // 严格模式，不会fallback到基线环境

    // 仅包含当前服务拥有的tag匹配的泳道，可通过配置中心动态变更
    private Map<String, SwimmingLane> swimmingLaneMap;

    public SwimmingLane getSwimmingLaneByTag(String tag) {
        return getSwimmingLaneMap().get(tag);
    }

    public Map<String, SwimmingLane> getSwimmingLaneMap() {
        if (swimmingLaneMap == null) {
            swimmingLaneMap = new HashMap<>();
        }
        return swimmingLaneMap;
    }

    public void setSwimmingLaneMap(Map<String, SwimmingLane> swimmingLaneMap) {
        this.swimmingLaneMap = swimmingLaneMap;
    }

    public boolean isStrict() {
        return strict;
    }

    public void setStrict(boolean strict) {
        this.strict = strict;
    }
}
