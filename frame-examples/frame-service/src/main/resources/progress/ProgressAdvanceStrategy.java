

package io.github.hyfsy.common.progress;

/**
 * 
 *
 * @since 1.0.0
 * @author hyf
 */
public interface ProgressAdvanceStrategy {

    long getNextProgress();

    public static ProgressAdvanceStrategy createDelta(long base, long delta) {
        return new DeltaProgressAdvanceStrategy(base, delta);
    }

    public static ProgressAdvanceStrategy createConstant(long... progresses) {
        return new ConstantProgressAdvanceStrategy(progresses);
    }

    public static ProgressAdvanceStrategy createSlice(long startP, long endP, int sliceCount) {
        return new SectionSliceProgressAdvanceStrategy(startP, endP, sliceCount);
    }

    /**
     * 每次按指定增量进行标记
     */
    public class DeltaProgressAdvanceStrategy implements ProgressAdvanceStrategy {

        private final long base;
        private final long delta;
        private volatile int cur;

        public DeltaProgressAdvanceStrategy(long base, long delta) {
            this.base = base;
            this.delta = delta;
        }

        @Override
        public synchronized long getNextProgress() {
            return base + (delta * ++cur);
        }
    }

    /**
     * 根据常量进行标记
     */
    public class ConstantProgressAdvanceStrategy implements ProgressAdvanceStrategy {

        private final long[] progresses;
        private volatile int cur;

        public ConstantProgressAdvanceStrategy(long... progresses) {
            this.progresses = progresses;
        }

        @Override
        public synchronized long getNextProgress() {
            if (cur >= progresses.length) {
                throw new IllegalStateException("Get next progress exceed max result: " + progresses.length);
            }
            return progresses[cur++];
        }
    }

    /**
     * 当前位置到指定目标位置为一个区间，根据该区间和最大标记次数动态计算增量进行标记
     */
    public class SectionSliceProgressAdvanceStrategy implements ProgressAdvanceStrategy {

        private final long base;
        private final long delta;
        private final int maxCount;
        private volatile int cur;

        public SectionSliceProgressAdvanceStrategy(long startP, long endP, int sliceCount) {
            this.base = startP;
            this.delta = (endP - startP) / sliceCount;
            this.maxCount = sliceCount;
        }

        @Override
        public synchronized long getNextProgress() {
            if (cur >= maxCount) {
                throw new IllegalStateException("Get next progress exceed max result: " + maxCount);
            }
            return base + (delta * ++cur);
        }
    }

}
