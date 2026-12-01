package io.github.hyfsy.frame.core.route.shadow.cache.redis.key;

import org.springframework.data.redis.connection.SortParameters;

import java.util.Objects;

public class ShadowSortParameters implements SortParameters {

    private final SortParameters sortParameters;

    public ShadowSortParameters(SortParameters sortParameters) {
        this.sortParameters = sortParameters;
    }

    @Override
    public Order getOrder() {
        return sortParameters.getOrder();
    }

    @Override
    public Boolean isAlphabetic() {
        return sortParameters.isAlphabetic();
    }

    @Override
    public byte[] getByPattern() {
        return (byte[]) RedisShadowTable.shadow(sortParameters.getByPattern());
    }

    @Override
    public byte[][] getGetPattern() {
        return (byte[][]) RedisShadowTable.shadow(sortParameters.getGetPattern());
    }

    @Override
    public Range getLimit() {
        return sortParameters.getLimit();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        return sortParameters.equals(o);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sortParameters);
    }
}
