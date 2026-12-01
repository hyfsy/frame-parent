
package io.github.hyfsy.frame.plugin.config.api;

import io.github.hyfsy.frame.plugin.PluginException;
import io.github.hyfsy.frame.plugin.PluginNotFoundException;
import io.github.hyfsy.frame.plugin.PluginPackageNotFoundException;
import io.github.hyfsy.frame.api.BusinessException;
import io.github.hyfsy.frame.api.BusinessExceptionTranslator;

public class PluginExceptionTranslator implements BusinessExceptionTranslator<PluginException> {
    @Override
    public BusinessException translate(PluginException e) {
        if (e instanceof PluginNotFoundException) {
            PluginNotFoundException exception = (PluginNotFoundException)e;
            return new BusinessException(PluginErrorCode.PLUGIN_NOT_FOUND, new Object[] {exception.getName()},
                exception.getMessage(), e);
        } else if (e instanceof PluginPackageNotFoundException) {
            PluginPackageNotFoundException exception = (PluginPackageNotFoundException)e;
            return new BusinessException(PluginErrorCode.PLUGIN_PACKAGE_NOT_FOUND,
                new Object[] {exception.getFile().getAbsolutePath()}, exception.getMessage(), e);
        } else {
            return new BusinessException(PluginErrorCode.FAILED, e.getMessage(), e);
        }
    }
}
