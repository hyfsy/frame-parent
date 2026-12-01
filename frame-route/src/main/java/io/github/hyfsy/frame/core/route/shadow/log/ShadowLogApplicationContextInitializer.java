
package io.github.hyfsy.frame.core.route.shadow.log;

import io.github.hyfsy.frame.common.constant.FrameConstants;
import io.github.hyfsy.frame.core.route.shadow.ShadowConstants;
import org.slf4j.ILoggerFactory;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.util.ClassUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ShadowLogApplicationContextInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext>, Ordered {

    private static final List<String> processorNames = Arrays.asList(
            "LogbackShadowLogProcessor" //
    );

    // after PropertySourceBootstrapConfiguration
    private int order = Ordered.HIGHEST_PRECEDENCE + 10;

    private static final List<ShadowLogProcessor> shadowLogProcessors = new ArrayList<>();

    @Override
    public void initialize(ConfigurableApplicationContext context) {

        ConfigurableEnvironment environment = context.getEnvironment();
        boolean enabled = Boolean.parseBoolean(environment.getProperty(FrameConstants.PROPERTY_PREFIX + ".shadow.log.enabled", "false"));
        String shadowLogPath = environment.getProperty(FrameConstants.PROPERTY_PREFIX + ".shadow.log.path", ShadowConstants.DEFAULT_SHADOW_LOG_PATH);

        if (!enabled) {
            return;
            // if (!shadowLogProcessors.isEmpty()) {
            //     ILoggerFactory iLoggerFactory = LoggerFactory.getILoggerFactory();
            //     for (ShadowLogProcessor shadowLogProcessor : shadowLogProcessors) {
            //         shadowLogProcessor.setShadowLogPath(shadowLogPath);
            //         if (shadowLogProcessor.interest(iLoggerFactory, environment)) {
            //             shadowLogProcessor.reset(iLoggerFactory, environment);
            //         }
            //     }
            // }
            // return;
        }

        initOrUpdateShadowLogProcessors(shadowLogPath);

        ILoggerFactory iLoggerFactory = LoggerFactory.getILoggerFactory();
        for (ShadowLogProcessor shadowLogProcessor : shadowLogProcessors) {
            shadowLogProcessor.setShadowLogPath(shadowLogPath);
            if (shadowLogProcessor.interest(iLoggerFactory, environment)) {
                shadowLogProcessor.process(iLoggerFactory, environment);
            }
        }
    }

    @Override
    public int getOrder() {
        return order;
    }

    private void initOrUpdateShadowLogProcessors(String shadowLogPath) {
        if (shadowLogProcessors.isEmpty()) {
            initShadowLogProcessor(shadowLogPath);
        }
        else {
            for (ShadowLogProcessor shadowLogProcessor : shadowLogProcessors) {
                shadowLogProcessor.setShadowLogPath(shadowLogPath);
            }
        }
    }

    private void initShadowLogProcessor(String shadowLogPath) {
        ClassLoader classLoader = getClass().getClassLoader();
        for (String processorName : processorNames) {
            try {
                String _package = ShadowLogApplicationContextInitializer.class.getPackage().getName() + ".processor";
                Class<?> LogbackShadowLogProcessor = ClassUtils.forName(_package + "." + processorName, classLoader);
                ShadowLogProcessor shadowLogProcessor = (ShadowLogProcessor) BeanUtils.instantiateClass(LogbackShadowLogProcessor);
                shadowLogProcessor.setShadowLogPath(shadowLogPath);
                shadowLogProcessors.add(shadowLogProcessor);
            } catch (Throwable t) {
                t.printStackTrace();
            }
        }
    }

}
