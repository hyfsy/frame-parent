
package io.github.hyfsy.frame.center.common;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

/**
 * 
 *
 * @since 1.0.0
 * @author hyf
 */
@Data
@Component
@RefreshScope
public class CenterSwitcher {
    @Value("${center.switch.enableExperimental:false}")
    private boolean enableExperimental;
    @Value("${center.switch.callFilterSameServer:true}")
    private boolean callFilterSameServer;
}
