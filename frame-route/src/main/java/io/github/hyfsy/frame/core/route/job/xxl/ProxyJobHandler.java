package io.github.hyfsy.frame.core.route.job.xxl;

import io.github.hyfsy.frame.common.util.ExceptionUtil;
import io.github.hyfsy.frame.core.route.Loggers;
import io.github.hyfsy.frame.core.route.job.experimental.JobExecutionContext;
import io.github.hyfsy.frame.core.route.job.experimental.JobExecutionListener;
import io.github.hyfsy.frame.core.route.job.experimental.JobExecutionResult;
import io.github.hyfsy.frame.core.route.job.experimental.JobExecutionStatus;
import io.github.hyfsy.frame.common.reflect.Reflect;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobContext;
import com.xxl.job.core.handler.IJobHandler;
import org.springframework.util.CollectionUtils;

import java.lang.reflect.Method;
import java.util.List;

public class ProxyJobHandler extends IJobHandler {

    private static final String TYPE = "xxl-job";

    private final IJobHandler                delegate;
    private final List<JobExecutionListener> jobExecutionListeners;

    public ProxyJobHandler(IJobHandler delegate, List<JobExecutionListener> jobExecutionListeners) {
        this.delegate = delegate;
        this.jobExecutionListeners = jobExecutionListeners;
    }

    @SuppressWarnings("unchecked")
    // @Override
    public ReturnT<String> execute(String param) throws Exception {
        JobExecutionContext context = JobExecutionContext.newBuilder()
                .setType(TYPE)
                .setTarget(delegate)
                .setParameters(param)
                .build();
        JobExecutionResult result = null;
        executeBeforeListener(context);
        try {
            Method executeMethod = IJobHandler.class.getMethod("execute", String.class);
            ReturnT<String> returnT = (ReturnT<String>) executeMethod.invoke(this.delegate, param);
            boolean isFailed = returnT.getCode() == ReturnT.FAIL_CODE;
            result = new JobExecutionResult();
            result.setStatus(isFailed ? JobExecutionStatus.FAILED : JobExecutionStatus.SUCCESS);
            result.setResult(isFailed ? returnT.getMsg() : returnT.getContent());
            return returnT;
        } catch (Throwable t) {
            result = new JobExecutionResult();
            result.setStatus(JobExecutionStatus.FAILED);
            result.setResult(ExceptionUtil.getExceptionStackTrace(t));
            throw t;
        } finally {
            executeAfterListener(context, result);
        }
    }

    // @Override
    public void execute() throws Exception {
        String param = Reflect.on("com.xxl.job.core.context.XxlJobHelper").callSilence("getJobParam").get();
        JobExecutionContext context = JobExecutionContext.newBuilder()
                .setType(TYPE)
                .setTarget(delegate)
                .setParameters(param)
                .build();
        JobExecutionResult result = new JobExecutionResult();
        executeBeforeListener(context);
        try {
            delegate.execute();
            int handleCode = XxlJobContext.getXxlJobContext().getHandleCode();
            String handleMsg = XxlJobContext.getXxlJobContext().getHandleMsg();
            boolean isFailed = handleCode == XxlJobContext.HANDLE_CODE_FAIL;
            result = new JobExecutionResult();
            result.setStatus(isFailed ? JobExecutionStatus.FAILED : JobExecutionStatus.SUCCESS);
            result.setResult(handleMsg);
        } catch (Throwable t) {
            result = new JobExecutionResult();
            result.setStatus(JobExecutionStatus.FAILED);
            result.setResult(ExceptionUtil.getExceptionStackTrace(t));
            throw t;
        } finally {
            executeAfterListener(context, result);
        }
    }

    @Override
    public void init() throws Exception {
        delegate.init();
    }

    @Override
    public void destroy() throws Exception {
        delegate.destroy();
    }

    private void executeBeforeListener(JobExecutionContext context) {
        if (CollectionUtils.isEmpty(jobExecutionListeners)) {
            return;
        }
        for (JobExecutionListener jobExecutionListener : jobExecutionListeners) {
            try {
                jobExecutionListener.before(context);
            } catch (Throwable t) {
                Loggers.ROUTE.warn("JobExecuteListener<{}> before exec failed.", this.getClass().getSimpleName(),
                        t);
            }
        }
    }

    private void executeAfterListener(JobExecutionContext context, JobExecutionResult result) {
        if (CollectionUtils.isEmpty(jobExecutionListeners)) {
            return;
        }
        for (JobExecutionListener jobExecutionListener : jobExecutionListeners) {
            try {
                jobExecutionListener.after(context, result);
            } catch (Throwable t) {
                Loggers.ROUTE.warn("JobExecuteListener<{}> after exec failed.", this.getClass().getSimpleName(), t);
            }
        }
    }
}
