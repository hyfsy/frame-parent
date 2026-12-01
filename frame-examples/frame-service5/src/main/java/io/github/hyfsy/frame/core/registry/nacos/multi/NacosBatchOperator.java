
package io.github.hyfsy.frame.core.registry.nacos.multi;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.alibaba.nacos.api.exception.NacosException;

public interface NacosBatchOperator<T> {

    List<T> list();

    default T first() {
        return list().get(0);
    }

    default <R> R forEach(NacosFunction<T, R> consumer, NacosAccumulator<R, R, R> accumulator) throws NacosException {
        R result = null;
        for (T service : list()) {
            R applyResult = consumer.apply(service);
            if (result == null) {
                result = applyResult;
            } else {
                result = accumulator.apply(result, applyResult);
            }
        }
        return result;
    }

    default void forEach(NacosConsumer<T> consumer) throws NacosException {
        for (T s : list()) {
            consumer.accept(s);
        }
    }

    default <R> List<R> distinct(List<R> results, Function<R, String> mapper) {
        Map<String, R> distinctResults =
            results.stream().collect(Collectors.toMap(mapper, Function.identity(), (k1, k2) -> k1, LinkedHashMap::new));
        Collection<R> values = distinctResults.values();
        results.retainAll(values);
        return results;
    }

    public interface NacosConsumer<T> {
        void accept(T t) throws NacosException;
    }

    public interface NacosFunction<T, R> {
        R apply(T t) throws NacosException;
    }

    public interface NacosAccumulator<T1, T2, T3> {
        T3 apply(T1 t, T2 t2) throws NacosException;
    }
}
