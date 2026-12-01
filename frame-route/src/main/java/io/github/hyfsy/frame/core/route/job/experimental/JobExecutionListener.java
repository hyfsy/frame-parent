
package io.github.hyfsy.frame.core.route.job.experimental;

// @Experimental
public interface JobExecutionListener {

    // boolean condition();

    void before(JobExecutionContext context);

    void after(JobExecutionContext context, JobExecutionResult result);

}
