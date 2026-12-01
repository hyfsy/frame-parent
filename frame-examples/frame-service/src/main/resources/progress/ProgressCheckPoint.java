

package io.github.hyfsy.common.progress;

/**
 *
 *
 * @since 1.0.0
 * @author hyf
 */
public class ProgressCheckPoint {

    private final Progress progress;
    private final ProgressAdvanceStrategy progressAdvanceStrategy;
    private volatile boolean stopped;

    public ProgressCheckPoint(Progress progress, ProgressAdvanceStrategy progressAdvanceStrategy) {
        this.progress = progress;
        this.progressAdvanceStrategy = progressAdvanceStrategy;
    }

    public synchronized boolean mark(Runnable action) {
        if (stopped) {
            // TODO 抛中断异常更合理些，没必要每次都判断bool
            return false;
        }
        action.run();
        return mark();
    }

    public synchronized boolean mark() {
        if (progress.isStopped()) {
            // TODO 抛中断异常更合理些，没必要每次都判断bool
            stopped = true;
            return false;
        }
        long nextP = calcNextP();
        progress.set(nextP);
        return true;
    }

    private long calcNextP() {
        return progressAdvanceStrategy.getNextProgress();
    }

}
