
package io.github.hyfsy.frame.core.route.governance;

public interface GovernanceConfigRepository {

    GovernanceConfig getGovernanceConfig();

    boolean saveGovernanceConfig(GovernanceConfig governanceConfig);

}
