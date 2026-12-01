
package io.github.hyfsy.frame.core.i18n.nacos;

import com.alibaba.cloud.nacos.parser.NacosDataParserHandler;
import com.alibaba.nacos.api.common.Constants;
import com.alibaba.nacos.api.config.ConfigService;
import com.alibaba.nacos.api.config.listener.AbstractListener;
import com.alibaba.nacos.api.config.listener.Listener;
import com.alibaba.nacos.api.exception.NacosException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.support.StaticMessageSource;

import java.io.IOException;
import java.text.MessageFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * messages_zh_CN.properties 暂不支持默认
 * <p>
 * 单配置非常大的情况会有性能问题
 */
public class NacosMessageSource extends StaticMessageSource {

    public static final Logger LOG = LoggerFactory.getLogger(NacosMessageSource.class);

    private final ConfigService configService;
    private String group = Constants.DEFAULT_GROUP;
    private String fileExtension = "properties";
    private long timeout = 3000;
    // messages_zh_CN.properties 暂不支持默认
    private String basename = "messages";

    // dataId
    private final Map<String, Boolean> loaded = new ConcurrentHashMap<>();
    private final Map<String, Listener> listenerLoaded = new ConcurrentHashMap<>();

    public NacosMessageSource(ConfigService configService) {
        this.configService = configService;
    }

    @Override
    protected String resolveCodeWithoutArguments(String code, Locale locale) {
        lazyLoadMessages(code, locale);
        return super.resolveCodeWithoutArguments(code, locale);
    }

    @Override
    protected MessageFormat resolveCode(String code, Locale locale) {
        lazyLoadMessages(code, locale);
        return super.resolveCode(code, locale);
    }

    protected void lazyLoadMessages(String code, Locale locale) {
        String dataId = getDataId(code, locale);
        loaded.computeIfAbsent(dataId, k -> {
            String data = null;
            try {
                data = configService.getConfig(dataId, group, timeout);
                Map<String, Object> configs = NacosDataParserHandler.getInstance().parseNacosData(data, fileExtension);
                Map<String, String> messages = new HashMap<>();
                configs.forEach((key, value) -> {
                    if (value == null) {
                        return;
                    }
                    messages.put(key, String.valueOf(value));
                });
                addMessages(messages, locale);
                listenerLoaded.computeIfAbsent(dataId + "_" + group, key -> addListener(dataId, group));
            } catch (NacosException e) {
                LOG.error("get data from Nacos error,dataId:{}, ", dataId, e);
                return null;
            } catch (IOException e) {
                LOG.error("parse data from Nacos error,dataId:{},data:{},", dataId, data, e);
            }
            return true;
        });
    }

    private Listener addListener(String dataId, String group) {
        try {
            Listener listener = new AbstractListener() {
                @Override
                public void receiveConfigInfo(String configInfo) {
                    loaded.remove(dataId);
                }
            };
            configService.addListener(dataId, group, listener);
            return listener;
        } catch (NacosException e) {
            LOG.warn("register fail for nacos listener ,dataId=[{}],group=[{}]", dataId, group, e);
            return null;
        }
    }

    protected String getDataId(String code, Locale locale) {
        return basename + locale.toString() + "." + fileExtension;
    }

    public String getGroup() {
        return group;
    }

    public void setGroup(String group) {
        this.group = group;
    }

    public String getFileExtension() {
        return fileExtension;
    }

    public void setFileExtension(String fileExtension) {
        this.fileExtension = fileExtension;
    }

    public long getTimeout() {
        return timeout;
    }

    public void setTimeout(long timeout) {
        this.timeout = timeout;
    }

    public String getBasename() {
        return basename;
    }

    public void setBasename(String basename) {
        this.basename = basename;
    }
}
