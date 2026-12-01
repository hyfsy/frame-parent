

package io.github.hyfsy.common.progress;

/**
 * 
 *
 * @since 1.0.0
 * @author hyf
 */
public class SleepPerSetProgressListener implements ProgressListener {

    private long sleepTimeMillis = 1300L;

    public SleepPerSetProgressListener() {}

    public SleepPerSetProgressListener(long sleepTimeMillis) {
        this.sleepTimeMillis = sleepTimeMillis;
    }

    @Override
    public void onProgress(long progress, long total) {
        try {
            Thread.sleep(sleepTimeMillis);
        } catch (InterruptedException ignored) {
        }
    }
}
