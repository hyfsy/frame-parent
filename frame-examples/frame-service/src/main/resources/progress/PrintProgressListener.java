

package io.github.hyfsy.common.progress;

/**
 * 
 *
 * @since 1.0.0
 * @author hyf
 */
public class PrintProgressListener implements ProgressListener {

    private String bizId;

    public PrintProgressListener() {}

    public PrintProgressListener(Object bizId) {
        if (bizId != null) {
            this.bizId = String.valueOf(bizId);
        }
    }

    @Override
    public void onProgress(long progress, long total) {
        if (bizId == null) {
            System.out.println("p: " + progress + "/" + total);
        } else {
            System.out.println("bizId: " + bizId + ", p: " + progress + "/" + total);
        }
    }
}
