
package io.github.hyfsy.frame.core.route.governance.swimminglane;

import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.config.SwimmingLaneGovernanceConfigurationV2;
import io.github.hyfsy.frame.core.route.governance.swimminglane.request.RouteRequestContextConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({RouteRequestContextConfiguration.class, SwimmingLaneGovernanceConfigurationV1.class, SwimmingLaneGovernanceConfigurationV2.class})
public class SwimmingLaneGovernanceConfiguration {

}
