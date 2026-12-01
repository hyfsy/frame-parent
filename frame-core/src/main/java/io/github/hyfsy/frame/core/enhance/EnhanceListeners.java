package io.github.hyfsy.frame.core.enhance;

import io.github.hyfsy.frame.common.enhance.Enhance;
import io.github.hyfsy.frame.common.enhance.EnhanceListener;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class EnhanceListeners implements EnhanceListener {

    private final List<EnhanceListener> enhanceListeners = new CopyOnWriteArrayList<>();

    public void addEnhanceListener(EnhanceListener enhanceListener) {
        if (enhanceListener == null) {
            return;
        }
        this.enhanceListeners.add(enhanceListener);
    }

    public void addEnhanceListeners(List<EnhanceListener> enhanceListeners) {
        if (enhanceListeners == null) {
            return;
        }
        this.enhanceListeners.addAll(enhanceListeners);
    }

    public void removeEnhanceListener(EnhanceListener enhanceListener) {
        if (enhanceListener == null) {
            return;
        }
        this.enhanceListeners.remove(enhanceListener);
    }

    public void removeEnhanceListeners(List<EnhanceListener> enhanceListeners) {
        if (enhanceListeners == null) {
            return;
        }
        this.enhanceListeners.removeAll(enhanceListeners);
    }

    @Override
    public void onEnhance(Enhance enhance) {
        for (EnhanceListener enhanceListener : enhanceListeners) {
            enhanceListener.onEnhance(enhance);
        }
    }

    @Override
    public void onEnhanced(Enhance enhance) {
        for (EnhanceListener enhanceListener : enhanceListeners) {
            enhanceListener.onEnhanced(enhance);
        }
    }

    @Override
    public void onUnEnhance(Enhance enhance) {
        for (EnhanceListener enhanceListener : enhanceListeners) {
            enhanceListener.onUnEnhance(enhance);
        }
    }

    @Override
    public void onUnEnhanced(Enhance enhance) {
        for (EnhanceListener enhanceListener : enhanceListeners) {
            enhanceListener.onUnEnhanced(enhance);
        }
    }
}
