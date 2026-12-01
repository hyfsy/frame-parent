
package io.github.hyfsy.frame.core.route.governance.lossless.readiness;

import io.github.hyfsy.frame.core.route.governance.lossless.LosslessConfig;
import io.github.hyfsy.frame.core.route.governance.lossless.LosslessState;
import org.springframework.beans.factory.annotation.Autowired;

public class LosslessReadinessService {

    @Autowired
    private LosslessConfig losslessConfig;

    public boolean isReady() {
        boolean ready = true;
        boolean aligned = losslessConfig.isAligned();
        if (aligned) {
            ready &= LosslessState.isRegistered();
        }
        // TODO 时间改为原来的1/3?
        boolean related = losslessConfig.isRelated();
        if (related) {
            ready &= LosslessState.isWarmedUp();
        }
        return ready;
    }
}
