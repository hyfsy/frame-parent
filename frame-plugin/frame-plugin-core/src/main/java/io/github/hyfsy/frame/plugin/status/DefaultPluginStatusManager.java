
package io.github.hyfsy.frame.plugin.status;

import io.github.hyfsy.frame.plugin.Loggers;
import io.github.hyfsy.frame.plugin.PluginStatusManager;
import io.github.hyfsy.frame.plugin.Status;
import io.github.hyfsy.frame.plugin.StatusListener;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class DefaultPluginStatusManager implements PluginStatusManager {

    private final List<StatusListener> statusListeners = new CopyOnWriteArrayList<>();

    public void addStatus(Status status) {
        for (StatusListener statusListener : statusListeners) {
            try {
                statusListener.onStatus(status);
            } catch (Throwable t) {
                Loggers.PLUGIN.error("Failed to execute onStatus", t);
            }
        }
    }

    public void addListener(StatusListener statusListener) {
        statusListeners.add(statusListener);
    }

    public void removeListener(StatusListener statusListener) {
        statusListeners.remove(statusListener);
    }
}
