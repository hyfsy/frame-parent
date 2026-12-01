
package io.github.hyfsy.frame.plugin.status;

import io.github.hyfsy.frame.plugin.Loggers;
import io.github.hyfsy.frame.plugin.Status;
import io.github.hyfsy.frame.plugin.StatusListener;

public class LogReportStatusListener implements StatusListener {

    @Override
    public void onStatus(Status status) {
        switch (status.getType()) {
            case Status.Type.INSTALLED:
            case Status.Type.UNINSTALLED:
            case Status.Type.ENABLED:
            case Status.Type.DISABLED:
                Loggers.PLUGIN.info(status.getMessage());
                break;
            case Status.Type.INSTALL_FAILED:
            case Status.Type.UNINSTALL_FAILED:
            case Status.Type.ENABLE_FAILED:
            case Status.Type.DISABLE_FAILED:
                Loggers.PLUGIN.error(status.getMessage(), status.getException());
                break;
            default:
                break;
        }
    }
}
