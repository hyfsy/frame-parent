
package io.github.hyfsy.frame.plugin;

import io.github.hyfsy.frame.common.exception.FrameRuntimeException;

public class PluginException extends FrameRuntimeException {

    public PluginException(String message) {
        super(message);
    }

    public PluginException(String message, Throwable cause) {
        super(message, cause);
    }

}
