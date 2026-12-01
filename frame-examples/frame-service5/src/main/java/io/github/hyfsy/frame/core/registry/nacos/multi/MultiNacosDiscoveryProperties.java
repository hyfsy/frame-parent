
package io.github.hyfsy.frame.core.registry.nacos.multi;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.SocketException;
import java.util.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.context.EnvironmentAware;
import org.springframework.core.env.Environment;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import com.alibaba.cloud.nacos.NacosDiscoveryProperties;
import com.alibaba.nacos.api.NacosFactory;
import com.alibaba.nacos.api.naming.NamingMaintainFactory;
import com.alibaba.nacos.api.naming.NamingMaintainService;
import com.alibaba.nacos.api.naming.NamingService;

@ConfigurationProperties("spring.cloud.nacos.discovery")
public class MultiNacosDiscoveryProperties extends NacosDiscoveryProperties implements EnvironmentAware {

    private static final Logger log = LoggerFactory.getLogger(MultiNacosDiscoveryProperties.class);

    private NamingService namingServiceProxy;
    private NamingMaintainService namingMaintainServiceProxy;

    private Environment environment;

    private List<String> endpoints;

    private List<String> serverAddrs;

    private List<NacosDiscoveryProperties> multi = new ArrayList<>();

    public List<String> getEndpoints() {
        if (this.endpoints == null) {
            this.endpoints = new ArrayList<>();
        }
        return endpoints;
    }

    public void setEndpoints(List<String> endpoints) {
        this.endpoints = endpoints;
    }

    public List<String> getServerAddrs() {
        if (this.serverAddrs == null) {
            this.serverAddrs = new ArrayList<>();
        }
        return serverAddrs;
    }

    public void setServerAddrs(List<String> serverAddrs) {
        this.serverAddrs = serverAddrs;
    }

    public List<NacosDiscoveryProperties> getMulti() {
        if (this.multi == null) {
            this.multi = new ArrayList<>();
        }
        return multi;
    }

    public void setMulti(List<NacosDiscoveryProperties> multi) {
        this.multi = multi;
    }

    @Override
    public void init() throws SocketException {
        super.init();

        Set<String> multiEndpoints = new HashSet<>(); // 去重用
        Set<String> multiServerAddrs = new HashSet<>(); // 去重用
        if (StringUtils.hasText(getEndpoint())) {
            multiEndpoints.add(getEndpoint());
        }
        if (StringUtils.hasText(getServerAddr())) {
            multiServerAddrs.add(getServerAddr());
        }

        // 有 overrideFromEnv ，所以无需显示copy主属性到子属性（配置继承，简化子属性配置）
        if (!CollectionUtils.isEmpty(multi)) {
            for (int i = 0; i < multi.size(); i++) {
                NacosDiscoveryProperties properties = multi.get(i);
                Binder.get(environment).bind("spring.cloud.nacos.discovery", Bindable.ofInstance(properties));
                Binder.get(environment).bind("spring.cloud.nacos.discovery.multi[" + i + "]",
                    Bindable.ofInstance(properties));

                if (StringUtils.hasText(properties.getEndpoint()) && !multiEndpoints.add(properties.getEndpoint())) {
                    continue;
                }
                if (StringUtils.hasText(properties.getServerAddr())
                    && !multiServerAddrs.add(properties.getServerAddr())) {
                    continue;
                }

                autowiredField(properties);
                properties.init();
            }
        }

        if (!CollectionUtils.isEmpty(endpoints)) {
            for (String endpoint : endpoints) {
                if (StringUtils.hasText(endpoint) && !multiEndpoints.add(endpoint)) {
                    continue;
                }
                NacosDiscoveryProperties properties = new NacosDiscoveryProperties();
                Binder.get(environment).bind("spring.cloud.nacos.discovery", Bindable.ofInstance(properties));
                properties.setEndpoint(endpoint);
                autowiredField(properties);
                properties.init();
                getMulti().add(properties);
            }
        }

        if (!CollectionUtils.isEmpty(serverAddrs)) {
            for (String serverAddr : serverAddrs) {
                if (StringUtils.hasText(serverAddr) && !multiServerAddrs.add(serverAddr)) {
                    continue;
                }
                NacosDiscoveryProperties properties = new NacosDiscoveryProperties();
                Binder.get(environment).bind("spring.cloud.nacos.discovery", Bindable.ofInstance(properties));
                properties.setServerAddr(serverAddr);
                autowiredField(properties);
                properties.init();
                getMulti().add(properties);
            }
        }
    }

    @Override
    public NamingService namingServiceInstance() {
        if (this.namingServiceProxy == null) {
            List<NamingService> namingServices = new ArrayList<>();
            namingServices.add(super.namingServiceInstance());
            if (!CollectionUtils.isEmpty(multi)) {
                for (NacosDiscoveryProperties property : multi) {
                    // namingServices.add(property.namingServiceInstance());
                    try {
                        Properties properties = getNacosProperties0(property);
                        namingServices.add(NacosFactory.createNamingService(properties));
                    } catch (Exception e) {
                        log.error("create multi naming service error!properties={},e=,", this, e);
                        return null;
                    }
                }
            }
            this.namingServiceProxy = new NamingServiceProxy(namingServices);
        }
        return this.namingServiceProxy;
    }

    @Override
    public NamingMaintainService namingMaintainServiceInstance() {
        if (this.namingMaintainServiceProxy == null) {
            List<NamingMaintainService> namingMaintainServices = new ArrayList<>();
            namingMaintainServices.add(super.namingMaintainServiceInstance());
            if (!CollectionUtils.isEmpty(multi)) {
                for (NacosDiscoveryProperties property : multi) {
                    // namingServices.add(property.namingMaintainServiceInstance());
                    try {
                        Properties properties = getNacosProperties0(property);
                        namingMaintainServices.add(NamingMaintainFactory.createMaintainService(properties));
                    } catch (Exception e) {
                        log.error("create multi naming service error!properties={},e=,", this, e);
                        return null;
                    }
                }
            }
            this.namingMaintainServiceProxy = new NamingMaintainServiceProxy(namingMaintainServices);
        }
        return this.namingMaintainServiceProxy;
    }

    private Properties getNacosProperties0(NacosDiscoveryProperties property) throws Exception {
        Method getNacosPropertiesMethod = NacosDiscoveryProperties.class.getDeclaredMethod("getNacosProperties");
        getNacosPropertiesMethod.setAccessible(true);
        return (Properties)getNacosPropertiesMethod.invoke(property);
    }

    // @Override
    // public void overrideFromEnv(Environment env) {
    // super.overrideFromEnv(env);
    // }

    private void autowiredField(NacosDiscoveryProperties property) {
        reflectSetField(property, "inetUtils");
        reflectSetField(property, "environment");
    }

    private void reflectSetField(NacosDiscoveryProperties property, String fieldName) {
        try {
            Field field = NacosDiscoveryProperties.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            Object fieldValue = field.get(this);
            field.set(property, fieldValue);
        } catch (Exception ignored) {
        }
    }

    @Override
    public void setEnvironment(Environment environment) {
        this.environment = environment;
    }
}
