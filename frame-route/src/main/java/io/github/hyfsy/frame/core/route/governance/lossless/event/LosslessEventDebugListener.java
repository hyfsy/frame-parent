
package io.github.hyfsy.frame.core.route.governance.lossless.event;

import java.text.SimpleDateFormat;

import org.springframework.context.ApplicationListener;

/**
 * <pre>
 * public LosslessEventDebugListener losslessEventDebugListener() {
 *     return new LosslessEventDebugListener();
 * }
 * </pre>
 */
public class LosslessEventDebugListener implements ApplicationListener<LosslessEvent> {

    @Override
    public void onApplicationEvent(LosslessEvent event) {
        String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(event.getTimestamp());
        System.out.println("[" + time + "] -> [" + event.getClass().getSimpleName() + "]");
    }

}
