
package io.github.hyfsy.frame.core.route.governance.config;

import io.github.hyfsy.frame.core.route.governance.GovernanceConfig;

public interface ConfigParser {

    GovernanceConfig parse(String config);

    String parse(GovernanceConfig governanceConfig);

}
