
package io.github.hyfsy.frame.core.route.governance;

import org.springframework.context.ApplicationEvent;

public class GovernanceConfigChangedEvent extends ApplicationEvent {
    private final GovernanceConfig governanceConfig;
    public GovernanceConfigChangedEvent(Object source, GovernanceConfig governanceConfig) {
        super(source);
        this.governanceConfig = governanceConfig;
    }

    public GovernanceConfig getGovernanceConfig() {
        return governanceConfig;
    }
}
