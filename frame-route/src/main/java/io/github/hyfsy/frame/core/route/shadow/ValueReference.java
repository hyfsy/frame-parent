package io.github.hyfsy.frame.core.route.shadow;

public class ValueReference<T> {

    private T value;

    public ValueReference() {
    }

    public ValueReference(T value) {
        this.value = value;
    }

    public T value() {
        return value;
    }

    public void value(T value) {
        this.value = value;
    }
}
