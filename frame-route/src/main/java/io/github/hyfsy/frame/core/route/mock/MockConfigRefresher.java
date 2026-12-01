
package io.github.hyfsy.frame.core.route.mock;

import io.github.hyfsy.frame.common.concurrent.NamedThreadFactory;
import io.github.hyfsy.frame.core.route.Loggers;
import io.github.hyfsy.frame.core.route.mock.script.ScriptEvaluator;
import io.github.hyfsy.frame.core.route.mock.script.ScriptManager;
import io.github.hyfsy.frame.common.enhance.*;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class MockConfigRefresher implements InitializingBean, DisposableBean {

    private static final Map<String, List<MockConfig>> mockedConfigCache = new ConcurrentHashMap<>();

    private static final Comparator<MockConfig> MOCK_CONFIG_COMPARATOR =
            Comparator.comparing(MockConfig::getMethodName).thenComparing(m -> {
                List<String> argumentTypes = m.getArgumentTypes();
                if (argumentTypes == null)
                    return "";
                return String.join(",", argumentTypes);
            });

    private final Map<String, EnhanceKey> mockedClasses = new ConcurrentHashMap<>();

    private final ScheduledThreadPoolExecutor scheduledThreadPoolExecutor =
            new ScheduledThreadPoolExecutor(1, new NamedThreadFactory("Shadow-Config-Mock-Refresher-", 1));

    @Resource
    private MockConfigs mockConfigs;

    @Resource
    private Enhancer enhancer;

    @Override
    public void afterPropertiesSet() throws Exception {
        scheduledThreadPoolExecutor.scheduleWithFixedDelay(this::refresh, 5, 5, TimeUnit.SECONDS);
    }

    @Override
    public void destroy() throws Exception {
        scheduledThreadPoolExecutor.shutdown();
    }

    private void refresh() {
        if (!this.mockConfigs.isEnabled()) {
            for (EnhanceKey key : mockedClasses.values()) {
                key.unEnhance();
            }
            mockedClasses.clear();
            mockedConfigCache.clear();
            return;
        }
        Map<String, List<MockConfig>> mockConfigMap =
            this.mockConfigs.getMockConfigs().stream().collect(Collectors.groupingBy(MockConfig::getClassName));
        for (Map.Entry<String, List<MockConfig>> entry : mockConfigMap.entrySet()) {
            String className = entry.getKey();
            List<MockConfig> oldMockConfigs = mockedConfigCache.get(className);
            List<MockConfig> newMockConfigs = entry.getValue().stream().filter(MockConfig::isEnabled)
                .sorted(MOCK_CONFIG_COMPARATOR).collect(Collectors.toList());
            if (!checkValid(newMockConfigs)) {
                continue;
            }
            if (equals(oldMockConfigs, newMockConfigs)) {
                continue;
            }

            EnhanceKey oldEnhanceClassKey = mockedClasses.get(className);
            Enhance enhance = null;
            if (!CollectionUtils.isEmpty(newMockConfigs)) {
                EnhanceClass newEnhanceClass = new EnhanceClass(className);
                enhance = new Enhance().addEnhanceClass(newEnhanceClass);
                for (MockConfig mockConfig : newMockConfigs) {
                    List<String> argumentTypes = mockConfig.getArgumentTypes();
                    String[] argTypes = null;
                    if (argumentTypes != null) {
                        argTypes = argumentTypes.toArray(new String[0]);
                    }
                    String codeScript = mockConfig.getCodeScript();
                    String codeScriptType =
                        StringUtils.hasText(mockConfig.getCodeScriptType()) ? mockConfig.getCodeScriptType() : "bsh";
                    newEnhanceClass.addEnhanceMethod(mockConfig.getMethodName(), new EnhanceBehavior() {
                        @Override
                        public Object invoke(Invocation invocation) throws Throwable {
                            Map<String, Object> context = new HashMap<String, Object>(4, 1.0f);
                            context.put("args", invocation.getArgs());
                            context.put("target", invocation.getTarget());
                            context.put("classLoader", invocation.getTarget().getClass().getClassLoader());
                            context.put("logger", Loggers.MOCK);
                            ScriptEvaluator evaluator = ScriptManager.getInstance().getScriptEvaluator(codeScriptType);
                            if (evaluator == null) {
                                throw new UnsupportedOperationException(codeScriptType);
                            }
                            return evaluator.evaluate(invocation.getTarget().getClass().getClassLoader(), codeScript,
                                context);
                        }
                    }, argTypes);
                }
            }

            if (oldEnhanceClassKey != null) {
                mockedClasses.remove(className);
                oldEnhanceClassKey.unEnhance();
            }

            if (enhance != null) {
                EnhanceKey enhanceKey = enhancer.enhance(enhance);
                mockedClasses.put(className, enhanceKey);
            }

            mockedConfigCache.put(className, newMockConfigs);
        }
    }

    private boolean checkValid(List<MockConfig> newMockConfigs) {
        for (MockConfig newMockConfig : newMockConfigs) {
            if (newMockConfig.getClassName() == null || newMockConfig.getClassName().trim().isEmpty()) {
                return false;
            }
            if (newMockConfig.getMethodName() == null || newMockConfig.getMethodName().trim().isEmpty()) {
                return false;
            }
            if (newMockConfig.getCodeScript() == null || newMockConfig.getCodeScript().trim().isEmpty()) {
                return false;
            }

        }
        return true;
    }

    private boolean equals(List<MockConfig> oldMockConfigs, List<MockConfig> newMockConfigs) {
        if (oldMockConfigs == null) {
            oldMockConfigs = Collections.emptyList();
        }
        if (newMockConfigs == null) {
            newMockConfigs = Collections.emptyList();
        }

        if (oldMockConfigs.isEmpty() && newMockConfigs.isEmpty()) {
            return true;
        }
        if (oldMockConfigs.size() != newMockConfigs.size()) {
            return false;
        }

        for (int i = 0; i < oldMockConfigs.size(); i++) {
            MockConfig oldMockConfig = oldMockConfigs.get(i);
            MockConfig newMockConfig = newMockConfigs.get(i);
            if (Objects.equals(oldMockConfig, newMockConfig)) {
                continue;
            }
            if (oldMockConfig.isEnabled() != newMockConfig.isEnabled()) {
                return false;
            }
            if (!oldMockConfig.getClassName().equals(newMockConfig.getClassName())) {
                return false;
            }
            if (!oldMockConfig.getMethodName().equals(newMockConfig.getMethodName())) {
                return false;
            }
            if (oldMockConfig.getArgumentTypes() == null && newMockConfig.getArgumentTypes() != null) {
                return false;
            }
            if (oldMockConfig.getArgumentTypes() != null && newMockConfig.getArgumentTypes() == null) {
                return false;
            }
            if (oldMockConfig.getArgumentTypes() != null && newMockConfig.getArgumentTypes() != null) {
                if (oldMockConfig.getArgumentTypes().size() != newMockConfig.getArgumentTypes().size()) {
                    return false;
                }
                for (int j = 0; j < oldMockConfig.getArgumentTypes().size(); j++) {
                    String oldType = oldMockConfig.getArgumentTypes().get(i);
                    String newType = newMockConfig.getArgumentTypes().get(i);
                    if (!oldType.equals(newType)) {
                        return false;
                    }
                }
            }
            if (!oldMockConfig.getCodeScript().equals(newMockConfig.getCodeScript())) {
                return false;
            }
            if (!oldMockConfig.getCodeScriptType().equals(newMockConfig.getCodeScriptType())) {
                return false;
            }
        }
        return true;
    }
}
