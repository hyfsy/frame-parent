
package io.github.hyfsy.frame.common.spi;

import java.util.*;

public class SpiLoader {

    public static <S> List<S> load(Class<S> service) {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        return load(service, cl);
    }

    public static <S> List<S> load(Class<S> service, ClassLoader loader) {
        ServiceLoader<S> serviceLoader = ServiceLoader.load(service, loader);
        Iterator<S> iterator = serviceLoader.iterator();
        List<S> services = new ArrayList<>();
        while (iterator.hasNext()) {
            S next = iterator.next();
            services.add(next);
        }
        services.sort(new SpiOrderComparator<>());
        return services;
    }

    private static class SpiOrderComparator<S> implements Comparator<S> {

        @Override
        public int compare(S o1, S o2) {
            SpiOrder spi1 = o1.getClass().getAnnotation(SpiOrder.class);
            int order1 = spi1 == null ? 0 : spi1.order();

            SpiOrder spi2 = o2.getClass().getAnnotation(SpiOrder.class);
            int order2 = spi2 == null ? 0 : spi2.order();

            return Integer.compare(order1, order2);
        }
    }
}
