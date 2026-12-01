package io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.rule;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class ListWeight {

    public static <T> T chooseSimple(List<T> list, IntFunctionV2<T> supplier) {
        for (T t : list) {
            int rate = supplier.apply(t);
            int random = ThreadLocalRandom.current().nextInt(100);
            if (random > rate) {
                return t;
            }
        }
        return null;
    }

    public static <T> T choose(List<T> list, IntFunctionV2<T> supplier) {
        return choose(list, supplier, 100);
    }

    public static <T> T choose(List<T> list, IntFunctionV2<T> supplier, double maxWeight) {
        int size = list.size();
        double[] weights = new double[size + 1]; // 加一个未匹配占位
        double sum = 0.0D;
        for (int i = 0; i < size; i++) {
            T obj = list.get(i);
            int weight = supplier.apply(obj);
            weights[i] = sum + weight;
            sum = weights[i];
        }

        if (sum <= 0) {
            return null;
        }

        // 最后加一个最大权重兜底，作为都未匹配的情况
        if (weights[weights.length - 2] < maxWeight) {
            weights[weights.length - 1] = maxWeight;
        }
        else {
            weights[weights.length - 1] = weights[weights.length - 2];
        }

        double random = ThreadLocalRandom.current().nextDouble(0, sum);
        int chooseIdx = Arrays.binarySearch(weights, random);
        if (chooseIdx < 0) {
            chooseIdx = -chooseIdx - 1; // bs特性
        }
        // random未匹配
        if (chooseIdx == list.size()) {
            return null;
        }
        return list.get(chooseIdx);
    }

    @FunctionalInterface
    public interface IntFunctionV2<R> {
        int apply(R value);
    }
}
