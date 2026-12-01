package io.github.hyfsy.frame.common.enhance;

public interface EnhanceListener {
    default void onEnhance(Enhance enhance) {
    }
    default void onEnhanced(Enhance enhance) {
    }
    default void onUnEnhance(Enhance enhance) {
    }
    default void onUnEnhanced(Enhance enhance) {
    }
}
