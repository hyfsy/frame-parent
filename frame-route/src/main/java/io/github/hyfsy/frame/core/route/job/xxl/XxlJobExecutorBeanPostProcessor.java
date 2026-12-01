
package io.github.hyfsy.frame.core.route.job.xxl;

import java.util.List;

import javax.annotation.Resource;

import io.github.hyfsy.frame.common.constant.FrameConstants;
import io.github.hyfsy.frame.core.route.RouteConstant;
import io.github.hyfsy.frame.core.route.ServiceMetadata;
import io.github.hyfsy.frame.core.route.job.experimental.JobExecutionListener;
import com.xxl.job.core.util.IpUtil;
import com.xxl.job.core.util.NetUtil;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.util.StringUtils;

import com.xxl.job.core.executor.impl.XxlJobSpringExecutor;

public class XxlJobExecutorBeanPostProcessor implements BeanPostProcessor {

    @Value("${" + FrameConstants.PROPERTY_PREFIX + ".route.job.xxl.label.enabled:true}")
    private boolean labelEnabled;

    @Value("${" + FrameConstants.PROPERTY_PREFIX + ".route.job.xxl.legacy-label:true}")
    private boolean legacyLabel;

    @Value("${" + FrameConstants.PROPERTY_PREFIX + ".route.job.xxl.legacy-app-name:true}")
    private boolean legacyAppName;

    @Value("${xxl.job.executor.label:}")
    private String executorLabel;

    @Resource
    private ObjectProvider<ServiceMetadata>            serviceMetadataObjectProvider;
    @Resource
    private ObjectProvider<List<JobExecutionListener>> jobExecutionListenerListProvider;

    @Override
    public Object postProcessBeforeInitialization(Object bean, String beanName) throws BeansException {
        if (bean instanceof XxlJobSpringExecutor) {

            ProxyXxlJobSpringExecutor proxyXxlJobSpringExecutor = new ProxyXxlJobSpringExecutor(
                (XxlJobSpringExecutor)bean, jobExecutionListenerListProvider.getIfAvailable());

            serviceMetadataObjectProvider.ifAvailable(serviceMetadata -> {

                // 没设置过label，则默认用本地配置的tag
                String label = StringUtils.hasText(executorLabel) ? executorLabel : serviceMetadata.getMetadata(RouteConstant.TAG);

                // v2，扩展过label功能
                if (proxyXxlJobSpringExecutor.existLabel() && labelEnabled) {
                    String configLabel = proxyXxlJobSpringExecutor.getLabelValue();
                    configLabel = StringUtils.hasText(configLabel) ? configLabel : label;
                    if (StringUtils.hasText(configLabel)) {
                        proxyXxlJobSpringExecutor.setLabelValue(configLabel);
                    }
                }
                // v2，server是修改版，想走路由，但引入的依赖没扩展过label功能，还是老包
                else if (legacyLabel) {
                    // 提前设置好address，see XxlJobExecutor#initEmbedServer
                    initEmbedServer(proxyXxlJobSpringExecutor, label);
                }
                // v1，没扩展过的情况
                else if (legacyAppName) {
                    String appName = proxyXxlJobSpringExecutor.getAppname();
                    if (StringUtils.hasText(appName) && StringUtils.hasText(label)) {
                        // 放到不同的组里
                        proxyXxlJobSpringExecutor.setAppname(appName + "-" + label);
                    }
                }
                else {
                    // do nothing
                }
            });
            return proxyXxlJobSpringExecutor;
        }
        return bean;
    }

    private void initEmbedServer(ProxyXxlJobSpringExecutor proxyXxlJobSpringExecutor, String label) {

        String ip = proxyXxlJobSpringExecutor.getIp();
        int port = proxyXxlJobSpringExecutor.getPort();
        String address = proxyXxlJobSpringExecutor.getAddress();

        // fill ip port
        port = port > 0 ? port : NetUtil.findAvailablePort(9999);
        ip = (ip != null && !ip.trim().isEmpty()) ? ip : IpUtil.getIp();

        // generate address
        if (address == null || address.trim().isEmpty()) {
            String ip_port_address = IpUtil.getIpPort(ip, port);   // registry-address：default use address to registry , otherwise use ip:port if address is null
            address = "http://{ip_port}/".replace("{ip_port}", ip_port_address);
        }

        // 提前设置好address
        if (StringUtils.hasText(label)) {
            String connection = address.contains("?") ? "&" : "?";
            address += connection + "label=" + label.trim();
            proxyXxlJobSpringExecutor.setAddress(address);
        }
    }

}
