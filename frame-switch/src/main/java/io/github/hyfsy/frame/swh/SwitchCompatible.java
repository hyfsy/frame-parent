
package io.github.hyfsy.frame.swh;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

import io.github.hyfsy.frame.common.constant.FrameConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.beans.factory.support.BeanDefinitionBuilder;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.support.BeanDefinitionRegistryPostProcessor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.EnvironmentAware;
import org.springframework.core.Ordered;
import org.springframework.core.PriorityOrdered;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.Environment;

import com.alibaba.csp.ahas.shaded.com.alibaba.nacos.api.NacosFactory;
import com.alibaba.csp.ahas.shaded.com.alibaba.nacos.api.config.ConfigService;
import com.alibaba.csp.ahas.shaded.com.alibaba.nacos.api.config.listener.Listener;
import com.alibaba.csp.ahas.shaded.com.alibaba.nacos.api.exception.NacosException;
import com.alibaba.csp.ahas.switchcenter.SwitchSpringValueProcessor;
import com.taobao.csp.switchcenter.acm.AcmDatasource;
import com.taobao.csp.switchcenter.acm.AcmDecryptor;
import com.taobao.csp.switchcenter.acm.AcmManager;
import com.taobao.csp.switchcenter.agent.SwitchObserverManager;
import com.taobao.csp.switchcenter.agent.SwitchPersistenceObserver;
import com.taobao.csp.switchcenter.core.SwitchManager;
import com.taobao.csp.switchcenter.log.SwitchRecordLog;
import com.taobao.csp.switchcenter.spi.SpiOrder;
import com.taobao.csp.switchcenter.util.SwitchUtil;

// 及早执行
public class SwitchCompatible implements BeanDefinitionRegistryPostProcessor, PriorityOrdered, EnvironmentAware {

    private static final Logger LOG = LoggerFactory.getLogger(SwitchCompatible.class);

    private Environment environment;

    @Override
    public void postProcessBeanDefinitionRegistry(BeanDefinitionRegistry registry) throws BeansException {

        // check exists
        Class<?> clazz;
        try {
            clazz = Class.forName("com.alibaba.csp.ahas.switchcenter.AhasSwitchSdkService");
        } catch (ClassNotFoundException e) {
            return;
        }

        // 禁用ahas服务的初始化

        try {
            Field isCommandHandlerRegisteredField = clazz.getDeclaredField("isCommandHandlerRegistered");
            isCommandHandlerRegisteredField.setAccessible(true);
            AtomicBoolean isCommandHandlerRegistered = (AtomicBoolean)isCommandHandlerRegisteredField.get(null);
            isCommandHandlerRegistered.set(true);
        } catch (Throwable e) {
            LOG.warn("Failed to set isCommandHandlerRegistered field", e);
        }

        try {
            Field isAhasInitField = clazz.getDeclaredField("isAhasInit");
            isAhasInitField.setAccessible(true);
            AtomicBoolean isAhasInit = (AtomicBoolean)isAhasInitField.get(null);
            isAhasInit.set(true);
        } catch (Throwable e) {
            LOG.warn("Failed to set isAhasInit field", e);
        }

        // 设置switch内部用的appName为spring应用名
        String springAppName = environment.getProperty("spring.application.name", "");
        System.setProperty("csp.sentinel.app.name", springAppName);
        String appName = SwitchUtil.getAppName();
        if (!appName.equals(springAppName)) {
            LOG.warn("Switch app name already has been set to {}", appName);
        }

        // 初始化自定义数据源配置
        AcmDatasourceDeclaration.RoutingAcmDatasource.init(environment);

        // 默认启用spring模式（参数配置启用，默认禁用）
        boolean enableStringFeature =
            Boolean.parseBoolean(environment.getProperty("ahas.switch.spring.enabled", "true"));
        if (enableStringFeature) {
            registry.registerBeanDefinition("switchSpringValueProcessor", BeanDefinitionBuilder
                .genericBeanDefinition(BugFixSwitchSpringValueProcessor.class).getBeanDefinition());
        }
    }

    @Override
    public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {

    }

    @Override
    public int getOrder() {
        return Integer.MIN_VALUE;
    }

    @Override
    public void setEnvironment(Environment environment) {
        this.environment = environment;
    }

    /**
     * 原代码bug修复
     */
    public static class BugFixSwitchSpringValueProcessor extends SwitchSpringValueProcessor {

        private String appName;
        private ApplicationContext applicationContext;
        private ConfigurableEnvironment environment;
        static final boolean PLUGIN_SWITCH =
            !"false".equals(System.getProperty("ahas.switch.agent.plugin.group.enabled", "false"));

        @Override
        public Object postProcessBeforeInitialization(Object bean, String beanName) throws BeansException {
            if (PLUGIN_SWITCH) {
                return bean;
            }

            if (environment == null) {
                return bean;
            }

            Class<?> beanClass = bean.getClass();
            String beanClassString = bean.getClass().toString();
            if (shouldExcludeBeanClass(beanName, beanClassString)) {
                return bean;
            }
            Field[] fields = beanClass.getDeclaredFields();
            if (hasSpringValueAnnotation(fields)) {
                Map<String, Class<?>> springClasses = new HashMap<String, Class<?>>();
                springClasses.put(beanName, beanClass);
                // 改了这里
                SwitchManager.initSpring2(this.appName, this.getClass().getClassLoader(), applicationContext, beanName,
                    beanClass, bean);
            }

            ConfigurationProperties configurationProperties =
                AnnotationUtils.findAnnotation(beanClass, ConfigurationProperties.class);
            if (configurationProperties != null) {
                Map<String, Class<?>> springPropertiesClasses = new HashMap<String, Class<?>>();
                springPropertiesClasses.put(beanName, beanClass);
                // 改了这里
                SwitchManager.initSpringProperties2(this.appName, this.getClass().getClassLoader(), applicationContext,
                    beanName, beanClass, bean);
            }
            return bean;
        }

        private boolean hasSpringValueAnnotation(Field[] fields) {
            if (fields == null || fields.length == 0) {
                return false;
            }
            for (Field field : fields) {
                org.springframework.beans.factory.annotation.Value annotation =
                    field.getAnnotation(org.springframework.beans.factory.annotation.Value.class);
                if (annotation != null) {
                    return true;
                }
            }

            return false;
        }

        private boolean shouldExcludeBeanClass(String beanName, String beanClassString) {
            return beanName.contains("org.springframework.boot.autoconfigure")
                || beanName.contains("com.alibaba.csp.ahas.switchcenter")
                || beanName.contains("com.alibaba.boot.sentinel") || beanName.contains("com.alibaba.csp.ahas.sentinel")
                || beanName.contains("com.taobao.csp.switchcenter") ||

                beanClassString.contains("org.springframework.boot.autoconfigure")
                || beanClassString.contains("com.alibaba.csp.ahas.switchcenter")
                || beanClassString.contains("com.alibaba.boot.sentinel")
                || beanClassString.contains("com.alibaba.csp.ahas.sentinel")
                || beanClassString.contains("com.taobao.csp.switchcenter") ||

                // beanName.contains("org.apache.dubbo") ||
                beanName.contains("spring.cloud.config") ||
                // beanName.contains("dubbo.") ||
                beanName.contains("spring.gson.") || beanName.contains("com.fasterxml.jackson")
                || beanName.contains("org.springframework") || beanName.contains("encrypt.")
                || beanName.contains("spring.cloud.") || beanName.contains("com.alibaba.cloud.")
                || beanName.contains("ribbon.eager-load.") || beanName.contains("ribbon.") ||

                beanClassString.contains("org.springframework.cloud") ||
                // beanClassString.contains("org.apache.dubbo") ||
                beanClassString.contains("spring.cloud.config") ||
                // beanClassString.contains("dubbo.") ||
                beanClassString.contains("spring.gson.") || beanClassString.contains("com.fasterxml.jackson")
                || beanClassString.contains("org.springframework") || beanClassString.contains("encrypt.")
                || beanClassString.contains("spring.cloud.") || beanClassString.contains("com.alibaba.cloud.")
                || beanClassString.contains("ribbon.eager-load.") || beanClassString.contains("ribbon.");
        }

        @Override
        public int getOrder() {
            // 这个必须放到最后处理，防止 Spring 先摘桃
            return Ordered.LOWEST_PRECEDENCE;
        }

        @Override
        public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
            if (PLUGIN_SWITCH) {
                this.environment = null;
                return;
            }

            this.applicationContext = applicationContext;
            if (applicationContext.getEnvironment() instanceof ConfigurableEnvironment) {
                this.environment = (ConfigurableEnvironment)applicationContext.getEnvironment();
            }

            this.appName = SwitchUtil.getAppName();
            if (this.appName == null) {
                this.appName = this.applicationContext.getEnvironment().getProperty("project.name");
            }
        }
    }

    /**
     * 系统启动时更新对象为已有配置值，同时初始化配置监听
     */
    public static class InitializeSwitchPersistenceObserver implements SwitchPersistenceObserver {

        private final Environment environment;
        private final Map<String, SwitchConfigInitializer> initializerMap = new ConcurrentHashMap<>();

        public InitializeSwitchPersistenceObserver(Environment environment) {
            this.environment = environment;
        }

        @Override
        public void onSwitchPersistenceChanged(String appName, Class<?>[] noDupClassesArray) {
            SwitchRecordLog.info("App --> " + appName + ", init by CustomSwitchPersistenceObserver start.");
            // 会在容器启动前触发，此处使用单独的初始化器
            Map<String, String> persistenceConfig = getSwitchConfigInitializer(appName).getConfig();
            initPersistenceSwitchFromDiamond(appName, persistenceConfig, null, noDupClassesArray);
        }

        private static void initPersistenceSwitchFromDiamond(String appName, Map<String, String> config,
            Set<String> namespaceKeys, Class<?>... switchClasses) {
            try {
                Method initPersistenceSwitchFromDiamondMethod = AcmManager.class.getDeclaredMethod(
                    "initPersistenceSwitchFromDiamond", String.class, Map.class, Set.class, Class[].class);
                initPersistenceSwitchFromDiamondMethod.setAccessible(true);
                initPersistenceSwitchFromDiamondMethod.invoke(null, appName, config, namespaceKeys, switchClasses);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        private SwitchConfigInitializer getSwitchConfigInitializer(String appName) {
            SwitchConfigInitializer switchConfigInitializer = initializerMap.get(appName);
            if (switchConfigInitializer == null) {
                Properties properties = new Properties();
                properties.put("namespace", environment.getProperty("spring.cloud.nacos.config.namespace", ""));
                properties.put("serverAddr",
                    environment.getProperty("spring.cloud.nacos.config.server-addr", "localhost:8848"));
                properties.put("group", environment.getProperty("spring.cloud.nacos.config.group", "DEFAULT_GROUP"));
                properties.put("timeout", environment.getProperty("spring.cloud.nacos.config.timeout", "6000"));
                properties.put("username", environment.getProperty("spring.cloud.nacos.username", ""));
                properties.put("password", environment.getProperty("spring.cloud.nacos.password", ""));

                String dataId =
                    environment.getProperty(FrameConstants.PROPERTY_PREFIX + ".switch.data-id", "switch.yaml");
                String tag =
                    environment.getProperty(FrameConstants.PROPERTY_PREFIX + ".switch.global-config-tag", "global");

                CompatibleSwitchProperties switchProperties = new CompatibleSwitchProperties();
                switchProperties.setDataId(dataId);
                switchProperties.setGlobalConfigTag(tag);

                String svcTag = environment.getProperty("spring.cloud.nacos.discovery.metadata.tag");
                switchConfigInitializer =
                    new SwitchConfigInitializer(properties, appName, () -> svcTag, switchProperties);
                switchConfigInitializer.addListener();
                initializerMap.put(appName, switchConfigInitializer);
            }
            return switchConfigInitializer;
        }
    }

    public static class AcmDatasourceDeclaration {

        @SpiOrder(Integer.MIN_VALUE + 100)
        public static class RoutingAcmDatasource implements AcmDatasource {

            private final AcmDatasource delegate;

            public RoutingAcmDatasource() {
                String formatType = System.getProperty(FrameConstants.PROPERTY_PREFIX + ".switch.format", "custom");
                // 使用自定义的配置解析方式，方便人使用
                // 变更功能：数据源、初始化配置、解析配置、监听配置
                if ("custom".equals(formatType)) {
                    delegate = new DumbAcmDatasource();
                }
                // 使用默认解析方式
                // 变更功能：数据源
                else if ("original".equals(formatType)) {
                    delegate = new SwitchNacosDatasourceService();
                } else {
                    try {
                        Class<?> clazz = Class.forName(formatType);
                        delegate = (AcmDatasource)clazz.newInstance();
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                }
            }

            public static void init(Environment environment) {
                String formatType = System.getProperty(FrameConstants.PROPERTY_PREFIX + ".switch.format", "custom");
                if ("custom".equals(formatType)) {
                    // 注册switch时设置已经存在的配置
                    SwitchObserverManager
                        .addSwitchPersistenceObserver(new InitializeSwitchPersistenceObserver(environment));
                } else if ("original".equals(formatType)) {
                    // 初始化数据源配置
                    AcmDatasourceDeclaration.SwitchNacosDatasourceService.init(environment);
                }
            }

            @Override
            public ConfigService getConfigService() {
                return delegate.getConfigService();
            }

            @Override
            public String getAppName() {
                return delegate.getAppName();
            }

            @Override
            public String getUserId() {
                return delegate.getUserId();
            }

            @Override
            public String getNamespace() {
                return delegate.getNamespace();
            }

            @Override
            public String getGrayTag() {
                return delegate.getGrayTag();
            }

            @Override
            public String getTenantId() {
                return delegate.getTenantId();
            }

            @Override
            public AcmDecryptor getDecryptor() {
                return delegate.getDecryptor();
            }

            @Override
            public String getBaseDataId(String appName) {
                return delegate.getBaseDataId(appName);
            }

            @Override
            public String getDataId(String appName) {
                return delegate.getDataId(appName);
            }

            @Override
            public String getGroupId() {
                return delegate.getGroupId();
            }
        }

        /**
         * 禁用默认数据源，配置变更为给人使用，优化配置格式
         */
        public static class DumbAcmDatasource implements AcmDatasource {
            @Override
            public ConfigService getConfigService() {
                return new ConfigService() {
                    @Override
                    public String getConfig(String s, String s1, long l) throws NacosException {
                        return null;
                    }

                    @Override
                    public String getConfigAndSignListener(String s, String s1, long l, Listener listener)
                        throws NacosException {
                        return null;
                    }

                    @Override
                    public void addListener(String s, String s1, Listener listener) throws NacosException {

                    }

                    @Override
                    public boolean publishConfig(String s, String s1, String s2) throws NacosException {
                        return false;
                    }

                    @Override
                    public boolean publishConfig(String s, String s1, String s2, String s3) throws NacosException {
                        return false;
                    }

                    @Override
                    public boolean removeConfig(String s, String s1) throws NacosException {
                        return false;
                    }

                    @Override
                    public void removeListener(String s, String s1, Listener listener) {

                    }

                    @Override
                    public String getServerStatus() {
                        return null;
                    }

                    @Override
                    public void shutDown() throws NacosException {

                    }
                };
            }

            @Override
            public String getAppName() {
                return null;
            }

            @Override
            public String getUserId() {
                return null;
            }

            @Override
            public String getNamespace() {
                return null;
            }

            @Override
            public String getGrayTag() {
                return null;
            }

            @Override
            public String getTenantId() {
                return null;
            }

            @Override
            public AcmDecryptor getDecryptor() {
                return null;
            }

            @Override
            public String getBaseDataId(String s) {
                return null;
            }

            @Override
            public String getDataId(String s) {
                return null;
            }

            @Override
            public String getGroupId() {
                return null;
            }
        }

        /**
         * 配置需要专门的页面功能添加，非给人用的配置格式
         *
         * <pre>
         * demo-service:
         * a=1
         * b=2
         * b=c
         * # indicates c is modified, 9223372036854775807 is Long.MAX_VALUE
         * 9223372036854775807=[{"lastModifiedTime":1708587556935,"name":"c"}]
         * </pre>
         */
        public static class SwitchNacosDatasourceService implements AcmDatasource {
            public static final String PERSISTENCE_GROUP = System.getProperty("switch.diamond.group", "switch");
            // public static final String PERSISTENCE_GROUP = System.getProperty("switch.diamond.group", "ahas-switch");
            private static String userId;
            private static String appName;
            private static String namespace;
            private static String grayTag;
            private static String tenantId;
            private static String endPoint;
            private ConfigService configService;
            private final AcmDecryptor acmDecryptor = s -> s;

            private static String username;
            private static String password;

            public static void init(Environment environment) {
                username = environment.getProperty("spring.cloud.nacos.username", "");
                password = environment.getProperty("spring.cloud.nacos.password", "");

                String endpoint = environment.getProperty("spring.cloud.nacos.config.server-addr", "localhost:8848");
                String userId = ""; // aliyun user
                String appName = environment.getProperty("spring.application.name", "");
                String namespace = "default"; // aliyun namespace
                String tag = environment.getProperty("spring.cloud.nacos.discovery.metadata.tag", "");
                String tenantId = environment.getProperty("spring.cloud.nacos.config.namespace", ""); // nacos namespace
                init(endpoint, userId, appName, namespace, tag, tenantId);
            }

            private static void init(String currentEndPoint, String userId1, String appName1, String namespace1,
                String grayTag1, String tenantId1) {
                try {
                    if (currentEndPoint != null && !currentEndPoint.isEmpty()) {
                        System.setProperty("ahas.address.server.domain", currentEndPoint);
                        SwitchRecordLog.info("[SwitchAcmDatasourceService] ACM endpoint: " + currentEndPoint);
                    }

                    userId = userId1;
                    appName = appName1;
                    namespace = namespace1;
                    grayTag = grayTag1;
                    tenantId = tenantId1;
                    endPoint = currentEndPoint;
                    Properties properties = new Properties();
                    // properties.put("endpoint", currentEndPoint);
                    properties.put("namespace", tenantId);
                    properties.put("usePureClient", "true");
                    properties.put("serverAddr", endPoint); // 改为serverAddr
                    properties.put("username", username);
                    properties.put("password", password);
                    ConfigService configService = NacosFactory.createConfigService(properties);
                    SwitchRecordLog.info(
                        "[SwitchAcmDatasourceService] init done userId={0}, appName={1}, namespace={2}, grayTag={3}, tenantId={4}, endPoint={5}, status={6}",
                        userId, appName, namespace, grayTag, tenantId, endPoint, configService.getServerStatus());
                } catch (Throwable var8) {
                    SwitchRecordLog.info("[SwitchAcmDatasourceService] init failed " + var8);
                }

            }

            public ConfigService getConfigService() {
                if (this.configService == null) {
                    try {
                        Properties properties = new Properties();
                        properties.put("nacos.use.endpoint.parsing.rule", "false");
                        properties.put("nacos.use.cloud.namespace.parsing", "false");
                        properties.put("isUseCloudNamespaceParsing", "false");
                        properties.put("isUseEndpointParsingRule", "false");
                        // properties.put("endpoint", endPoint);
                        properties.put("namespace", tenantId);
                        properties.put("usePureClient", "true");
                        properties.put("serverAddr", endPoint); // 改为serverAddr
                        properties.put("username", username);
                        properties.put("password", password);
                        this.configService = NacosFactory.createConfigService(properties);
                        SwitchRecordLog.info("[getConfigService] done endPoint={0}, tenantId={1}, status={2}", endPoint,
                            tenantId, this.configService.getServerStatus());
                    } catch (Throwable var2) {
                        SwitchRecordLog.info("[getConfigService] error thrown={0}", var2);
                    }
                }

                return this.configService;
            }

            public String getAppName() {
                return appName;
            }

            public String getUserId() {
                return userId;
            }

            public String getNamespace() {
                return namespace;
            }

            public String getGrayTag() {
                return grayTag;
            }

            public String getTenantId() {
                return tenantId;
            }

            public AcmDecryptor getDecryptor() {
                return this.acmDecryptor;
            }

            public String getBaseDataId(String appName) {
                // return String.format("%s-%s-%s", appName, userId, namespace);
                return appName;
            }

            public String getDataId(String appName) {
                return grayTag != null && !grayTag.trim().isEmpty()
                    ? String.format("%s-%s", this.getBaseDataId(appName), grayTag) : this.getBaseDataId(appName);
            }

            public String getGroupId() {
                return PERSISTENCE_GROUP;
            }
        }
    }

}
