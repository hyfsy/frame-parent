package io.github.hyfsy.frame.core.route.job.xxl;

import io.github.hyfsy.frame.core.route.Loggers;
import io.github.hyfsy.frame.core.route.job.experimental.JobExecutionListener;
import io.github.hyfsy.frame.common.reflect.Reflect;
import com.xxl.job.core.executor.XxlJobExecutor;
import com.xxl.job.core.executor.impl.XxlJobSpringExecutor;
import com.xxl.job.core.handler.IJobHandler;
import com.xxl.job.core.handler.annotation.XxlJob;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

public class ProxyXxlJobSpringExecutor extends XxlJobSpringExecutor {

    private final XxlJobSpringExecutor       delegate;
    private final List<JobExecutionListener> jobExecutionListeners;

    public ProxyXxlJobSpringExecutor(XxlJobSpringExecutor delegate, List<JobExecutionListener> jobExecutionListeners) {
        this.delegate = delegate;
        this.jobExecutionListeners = jobExecutionListeners;
        initInnerField();
    }

    @Override
    protected void registJobHandler(XxlJob xxlJob, Object bean, Method executeMethod) {
        super.registJobHandler(xxlJob, bean, executeMethod);
        if (xxlJob == null) {
            return;
        }
        // TODO appname or name?
        String name = xxlJob.value();
        IJobHandler iJobHandler = XxlJobSpringExecutor.loadJobHandler(name);
        ProxyJobHandler proxyJobHandler = new ProxyJobHandler(iJobHandler, jobExecutionListeners);
        XxlJobSpringExecutor.registJobHandler(name, proxyJobHandler);
    }

    private void initInnerField() {
        setAdminAddresses(getDelegateFieldValue("adminAddresses"));
        setAccessToken(getDelegateFieldValue("accessToken"));
        setAppname(getDelegateFieldValue("appname"));
        setAddress(getDelegateFieldValue("address"));
        setIp(getDelegateFieldValue("ip"));
        setPort(getDelegateFieldValue("port"));
        setLogPath(getDelegateFieldValue("logPath"));
        setLogRetentionDays(getDelegateFieldValue("logRetentionDays"));
        // 扩展的xxl功能
        setLabelValue(getDelegateFieldValue("label"));
    }

    public String getAdminAddresses() {
        return getFieldValue("adminAddresses");
    }

    public String getAccessToken() {
        return getFieldValue("accessToken");
    }

    public String getAppname() {
        return getFieldValue("appname");
    }

    public String getAddress() {
        return getFieldValue("address");
    }

    public String getIp() {
        return getFieldValue("ip");
    }

    public int getPort() {
        return getFieldValue("port");
    }

    public String getLogPath() {
        return getFieldValue("logPath");
    }

    public int getLogRetentionDays() {
        return getFieldValue("logRetentionDays");
    }

    public String getLabelValue() {
        if (!existLabel()) {
            return null;
        }
        return getFieldValue("label");
    }

    public void setLabelValue(String label) {
        if (!existLabel()) {
            return;
        }
        Reflect.on(delegate).call("setLabel", label);
        Reflect.on(this).call("setLabel", label);
    }

    public boolean existLabel() {
        return Reflect.on(XxlJobExecutor.class).existField("label");
    }

    @Override
    public void start() throws Exception {
        delegate.start();
    }

    @Override
    public void destroy() {
        delegate.destroy();
    }

    private <T> T getDelegateFieldValue(String name) {
        return getFieldValue(delegate, name);
    }

    private <T> T getFieldValue(String name) {
        return getFieldValue(this, name);
    }

    private <T> T getFieldValue(Object o, String name) {
        Field appNameField = ReflectionUtils.findField(XxlJobExecutor.class, name);
        if (appNameField == null) {
            Loggers.ROUTE.debug("XxlJobExecutor {} field not exists", name);
            return null;
        }
        ReflectionUtils.makeAccessible(appNameField);
        return (T)ReflectionUtils.getField(appNameField, o);
    }
}

