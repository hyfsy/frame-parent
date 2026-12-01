package io.github.hyfsy.frame.core.enhance;

import io.github.hyfsy.frame.common.enhance.EnhanceKey;

public class EmptyEnhanceKey implements EnhanceKey {

    public static final EmptyEnhanceKey INSTANCE = new EmptyEnhanceKey();

    @Override
    public int getEnhanceId() {
        return -1;
    }

    @Override
    public void unEnhance() {

    }
}
