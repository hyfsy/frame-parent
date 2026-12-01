
package io.github.hyfsy.frame.plugin;

public class PluginNotFoundException extends PluginException {

    private final String name;

    public PluginNotFoundException(String name) {
        super("No plugin found with name [" + name + "]");
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
