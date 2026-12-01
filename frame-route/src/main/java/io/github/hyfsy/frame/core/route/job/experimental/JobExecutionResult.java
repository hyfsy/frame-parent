package io.github.hyfsy.frame.core.route.job.experimental;

public class JobExecutionResult {

    private String status;
    private String result;
    private String stackInfo;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
        if (JobExecutionStatus.FAILED.equals(status)) {
            stackInfo = stackInfo();
        }
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    private String stackInfo() {
        // // TODO only for advance version
        // ThreadMXBean threadMBean = ManagementFactory.getThreadMXBean();
        // ThreadInfo threadInfo = threadMBean.getThreadInfo(Thread.currentThread().getId(), Integer.MAX_VALUE);
        // return ManagementUtil.formatThreadInfo(threadInfo, 25, 4);
        return "";
    }

    @Override
    public String toString() {
        return "JobExecutionResult [status=" + status + ", result=" + result + "]";
    }
}
