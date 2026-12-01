
package io.github.hyfsy.frame.core.route.shadow.log.processor;

import ch.qos.logback.classic.AsyncAppender;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.rolling.*;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.util.FileSize;
import io.github.hyfsy.frame.core.route.shadow.ShadowConstants;
import io.github.hyfsy.frame.core.route.shadow.log.ShadowLogProcessor;
import org.slf4j.ILoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.core.env.Environment;
import org.springframework.util.ReflectionUtils;

import java.io.File;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class LogbackShadowLogProcessor implements ShadowLogProcessor {

    // originName -> origin
    private final Map<String, Appender<ILoggingEvent>> originAppenderCache = new ConcurrentHashMap<>();
    // originName -> shadow
    private final Map<String, Appender<ILoggingEvent>> shadowAppenderCache = new ConcurrentHashMap<>();

    private String shadowLogPath;

    @Override
    public String getShadowLogPath() {
        return shadowLogPath;
    }

    @Override
    public void setShadowLogPath(String shadowLogPath) {
        this.shadowLogPath = shadowLogPath;
    }

    @Override
    public boolean interest(ILoggerFactory factory, Environment environment) {
        return factory.getClass().isAssignableFrom(LoggerContext.class);
    }

    @Override
    public void process(ILoggerFactory factory, Environment environment) {

        LoggerContext loggerContext = (LoggerContext) factory;
        List<Logger> loggers = loggerContext.getLoggerList();

        Map<String, Appender<ILoggingEvent>> originStopCache = new HashMap<>(originAppenderCache);
        originAppenderCache.clear();
        shadowAppenderCache.clear();

        for (Logger logger : loggers) {
            Iterator<Appender<ILoggingEvent>> iterator = logger.iteratorForAppenders();
            boolean containsAppender = iterator.hasNext();
            if (!containsAppender) {
                continue;
            }

            AppenderAttachableImpl<ILoggingEvent> aai = new AppenderAttachableImpl<>();
            while (iterator.hasNext()) {
                Appender<ILoggingEvent> appender = iterator.next();
                Appender<ILoggingEvent> shadowAppender = copyAppender(appender);
                if (shadowAppender != null) {
                    aai.addAppender(shadowAppender);
                }
                else {
                    aai.addAppender(appender);
                }
            }

            setAaiToLogger(logger, aai);
        }

        // 重复process，到这里的时候之前的shadow已经停止，此时把之前的原来的停止
        if (!originStopCache.isEmpty()) {
            for (Map.Entry<String, Appender<ILoggingEvent>> entry : originStopCache.entrySet()) {
                entry.getValue().stop();
            }
        }
    }

    @Override
    public void reset(ILoggerFactory factory, Environment environment) {

        if (originAppenderCache.isEmpty()) {
            return;
        }

        LoggerContext loggerContext = (LoggerContext) factory;
        List<Logger> loggers = loggerContext.getLoggerList();

        for (Logger logger : loggers) {
            Iterator<Appender<ILoggingEvent>> iterator = logger.iteratorForAppenders();
            boolean containsAppender = iterator.hasNext();
            if (!containsAppender) {
                continue;
            }

            AppenderAttachableImpl<ILoggingEvent> aai = new AppenderAttachableImpl<>();
            while (iterator.hasNext()) {
                Appender<ILoggingEvent> appender = iterator.next();
                if (ShadowConstants.isShadowPrefix(appender.getName())) {
                    String name = ShadowConstants.removeShadowPrefix(appender.getName());
                    Appender<ILoggingEvent> originAppender = originAppenderCache.get(name);
                    if (originAppender != null) {
                        aai.addAppender(originAppender);
                        continue;
                    }
                }
                aai.addAppender(appender);
            }

            setAaiToLogger(logger, aai);
        }

        originAppenderCache.clear();
    }

    private void setAaiToLogger(Logger logger, AppenderAttachableImpl<ILoggingEvent> aai) {
        try {
            Field field = Logger.class.getDeclaredField("aai");
            field.setAccessible(true);
            field.set(logger, aai);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Appender<ILoggingEvent> copyAppender(Appender<ILoggingEvent> appender) {
        String name = appender.getName();
        if (ShadowConstants.isShadowPrefix(name)) {
            return appender;
        }
        Appender<ILoggingEvent> cacheAppender = shadowAppenderCache.get(name);
        if (cacheAppender != null) {
            return cacheAppender;
        }

        Appender<ILoggingEvent> shadowAppender = null;
        if (AsyncAppender.class.isAssignableFrom(appender.getClass())) {
            shadowAppender = copyAsyncAppender((AsyncAppender) appender);
        }
        else if (FileAppender.class.isAssignableFrom(appender.getClass())) {
            if (RollingFileAppender.class.isAssignableFrom(appender.getClass())) {
                shadowAppender = copyRollingFileAppender((RollingFileAppender<ILoggingEvent>) appender);
            }
        }
        if (shadowAppender != null) {
            originAppenderCache.put(name, appender);
            shadowAppenderCache.put(name, shadowAppender);
        }
        return shadowAppender;
    }

    private Appender<ILoggingEvent> copyAsyncAppender(AsyncAppender asyncAppender) {
        AsyncAppender shadowAsyncAppender = BeanUtils.instantiateClass(asyncAppender.getClass());
        shadowAsyncAppender.setContext(asyncAppender.getContext());
        shadowAsyncAppender.setName(ShadowConstants.addShadowPrefix(asyncAppender.getName()));
        for (Filter<ILoggingEvent> filter : asyncAppender.getCopyOfAttachedFiltersList()) {
            shadowAsyncAppender.addFilter(filter);
        }
        Iterator<Appender<ILoggingEvent>> iterator = asyncAppender.iteratorForAppenders();
        while (iterator.hasNext()) {
            Appender<ILoggingEvent> next = iterator.next();
            shadowAsyncAppender.addAppender(copyAppender(next));
        }
        shadowAsyncAppender.setQueueSize(asyncAppender.getQueueSize());
        shadowAsyncAppender.setDiscardingThreshold(asyncAppender.getDiscardingThreshold());
        shadowAsyncAppender.setNeverBlock(asyncAppender.isNeverBlock());
        shadowAsyncAppender.setMaxFlushTime(asyncAppender.getMaxFlushTime());
        shadowAsyncAppender.setIncludeCallerData(asyncAppender.isIncludeCallerData());
        shadowAsyncAppender.start();
        return shadowAsyncAppender;
    }

    private Appender<ILoggingEvent> copyRollingFileAppender(RollingFileAppender<ILoggingEvent> rollingFileAppender) {
        RollingFileAppender<ILoggingEvent> shadowRollingFileAppender = BeanUtils.instantiateClass(rollingFileAppender.getClass());
        shadowRollingFileAppender.setContext(rollingFileAppender.getContext());
        shadowRollingFileAppender.setName(ShadowConstants.addShadowPrefix(rollingFileAppender.getName()));
        for (Filter<ILoggingEvent> filter : rollingFileAppender.getCopyOfAttachedFiltersList()) {
            shadowRollingFileAppender.addFilter(filter);
        }
        shadowRollingFileAppender.setEncoder(rollingFileAppender.getEncoder());
        shadowRollingFileAppender.setImmediateFlush(rollingFileAppender.isImmediateFlush());
        shadowRollingFileAppender.setFile(shadowLogPath + File.separator + trimFile(rollingFileAppender.getFile()));
        shadowRollingFileAppender.setPrudent(rollingFileAppender.isPrudent());
        shadowRollingFileAppender.setAppend(rollingFileAppender.isAppend());
        Field bufferSizeField = ReflectionUtils.findField(FileAppender.class, "bufferSize");
        ReflectionUtils.makeAccessible(bufferSizeField);
        FileSize fileSize = (FileSize) ReflectionUtils.getField(bufferSizeField, rollingFileAppender);
        shadowRollingFileAppender.setBufferSize(fileSize);
        TriggeringPolicy<ILoggingEvent> triggeringPolicy = rollingFileAppender.getTriggeringPolicy();
        if (triggeringPolicy instanceof TimeBasedRollingPolicy) {
            triggeringPolicy = copyTimeBasedRollingPolicy((TimeBasedRollingPolicy<ILoggingEvent>) triggeringPolicy, shadowRollingFileAppender);
        }
        shadowRollingFileAppender.setTriggeringPolicy(triggeringPolicy);
        RollingPolicy rollingPolicy = rollingFileAppender.getRollingPolicy();
        if (rollingPolicy instanceof TimeBasedRollingPolicy) {
            rollingPolicy = copyTimeBasedRollingPolicy((TimeBasedRollingPolicy<ILoggingEvent>) rollingPolicy, shadowRollingFileAppender);
        }
        shadowRollingFileAppender.setRollingPolicy(rollingPolicy);
        shadowRollingFileAppender.start();
        return shadowRollingFileAppender;
    }

    private TimeBasedRollingPolicy<ILoggingEvent> copyTimeBasedRollingPolicy(TimeBasedRollingPolicy<ILoggingEvent> rollingPolicy, RollingFileAppender<ILoggingEvent> rollingFileAppender) {
        TimeBasedRollingPolicy<ILoggingEvent> shadowRollingPolicy = BeanUtils.instantiateClass(rollingPolicy.getClass());
        shadowRollingPolicy.setContext(rollingPolicy.getContext());
        shadowRollingPolicy.setFileNamePattern(shadowLogPath + File.separator + trimFile(rollingPolicy.getFileNamePattern()));
        shadowRollingPolicy.setParent(rollingFileAppender);
        shadowRollingPolicy.setMaxHistory(rollingPolicy.getMaxHistory());
        Field totalSizeCapField = ReflectionUtils.findField(TimeBasedRollingPolicy.class, "totalSizeCap");
        ReflectionUtils.makeAccessible(totalSizeCapField);
        FileSize totalSizeCap = (FileSize) ReflectionUtils.getField(totalSizeCapField, rollingPolicy);
        shadowRollingPolicy.setTotalSizeCap(totalSizeCap);
        shadowRollingPolicy.setCleanHistoryOnStart(rollingPolicy.isCleanHistoryOnStart());
        if (shadowRollingPolicy instanceof SizeAndTimeBasedRollingPolicy) {
            Field maxFileSizeField = ReflectionUtils.findField(SizeAndTimeBasedRollingPolicy.class, "maxFileSize");
            ReflectionUtils.makeAccessible(maxFileSizeField);
            FileSize maxFileSize = (FileSize) ReflectionUtils.getField(maxFileSizeField, rollingPolicy);
            ((SizeAndTimeBasedRollingPolicy<ILoggingEvent>) shadowRollingPolicy).setMaxFileSize(maxFileSize);
        }
        shadowRollingPolicy.start();
        return shadowRollingPolicy;
    }

    private String trimFile(String file) {
        if (file.startsWith("/")) {
            file = file.substring(1);
        }
        else {
            file = file.replace(":", "");
        }
        return file;
    }
}
