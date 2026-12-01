
package io.github.hyfsy.frame.core.route.switcher;

import java.util.List;

public interface GraceSwitcher {

    boolean isEnabled(String key);

    public interface SwitchUserProvider {
        List<String> getCurrentUsers();
    }

    public interface SwitchTagProvider {
        List<String> getCurrentTags();
    }

    public interface CustomSwitchProvider {
        boolean isEnabled(String key);
    }
}
