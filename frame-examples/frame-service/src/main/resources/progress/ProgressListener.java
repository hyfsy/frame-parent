

package io.github.hyfsy.common.progress;

/**
 * 
 *
 * @since 1.0.0
 * @author hyf
 */
public interface ProgressListener {
    void onProgress(long progress, long total);
}
