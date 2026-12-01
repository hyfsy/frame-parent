
package io.github.hyfsy.frame.api.docs.config;

import org.springdoc.core.Constants;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = Constants.SPRINGDOC_PREFIX)
public class SpringDocExtensionConfigProperties {

    private final Knife4jUi knife4jUi = new Knife4jUi();

    public Knife4jUi getKnife4jUi() {
        return knife4jUi;
    }

    public static final class Knife4jUi {

        private boolean enabled = true;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
    }
}
