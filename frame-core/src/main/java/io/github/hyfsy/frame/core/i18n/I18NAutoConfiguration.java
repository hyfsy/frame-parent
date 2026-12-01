

package io.github.hyfsy.frame.core.i18n;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import io.github.hyfsy.frame.common.constant.FrameConstants;
import io.github.hyfsy.frame.core.i18n.nacos.NacosI18NProperties;
import io.github.hyfsy.frame.core.i18n.nacos.NacosMessageSource;
import io.github.hyfsy.frame.core.properties.FrameApiV4Properties;
import io.github.hyfsy.frame.api.ErrorCodeTransformer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.SearchStrategy;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.AbstractApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;

import com.alibaba.cloud.nacos.NacosConfigManager;
import com.alibaba.cloud.nacos.NacosConfigProperties;
import com.alibaba.cloud.nacos.parser.NacosDataParserHandler;
import com.alibaba.nacos.api.config.ConfigService;
import io.github.hyfsy.frame.api.spi.I18NSpi;
import io.github.hyfsy.frame.core.i18n.jdbc.JdbcI18NProperties;
import io.github.hyfsy.frame.core.i18n.jdbc.JdbcMessageService;
import io.github.hyfsy.frame.core.i18n.jdbc.JdbcMessageServiceImpl;
import io.github.hyfsy.frame.core.i18n.jdbc.JdbcMessageSource;

/**
 * 
 *
 * @since 1.0.0
 * @author hyf
 */
@Configuration
@EnableConfigurationProperties(FrameApiV4Properties.class)
@ConditionalOnProperty(prefix = FrameConstants.PROPERTY_PREFIX + ".api.v4", value = "i18n.enabled",
    matchIfMissing = true)
public class I18NAutoConfiguration {

    private static final String I18N_TYPE_PROPERTIES = FrameConstants.PROPERTY_PREFIX + ".api.v4.i18n.type";

    @Bean(AbstractApplicationContext.MESSAGE_SOURCE_BEAN_NAME) // ("defaultMessageSource")
    @ConditionalOnMissingMessageSource
    @ConditionalOnProperty(value = I18N_TYPE_PROPERTIES, havingValue = "DEFAULT", matchIfMissing = true)
    public MessageSource defaultMessageSource() {
        return new ResourceBundleSimpleFormatMessageSource();
    }

    @Configuration
    @ConditionalOnClass({NacosDataParserHandler.class, ConfigService.class})
    @ConditionalOnProperty(value = I18N_TYPE_PROPERTIES, havingValue = "NACOS")
    @EnableConfigurationProperties(NacosI18NProperties.class)
    public static class NacosMessageConfiguration {

        @Bean(AbstractApplicationContext.MESSAGE_SOURCE_BEAN_NAME) // ("nacosMessageSource")
        @ConditionalOnMissingMessageSource
        public MessageSource nacosMessageSource(NacosConfigManager nacosConfigManager,
            NacosI18NProperties nacosI18NProperties) {
            NacosMessageSource nacosMessageSource = new NacosMessageSource(nacosConfigManager.getConfigService());
            NacosConfigProperties nacosConfigProperties = nacosConfigManager.getNacosConfigProperties();
            String group = nacosI18NProperties.getGroup() != null ? nacosI18NProperties.getGroup()
                : nacosConfigProperties.getGroup();
            String fileExtension = nacosI18NProperties.getFileExtension() != null
                ? nacosI18NProperties.getFileExtension() : nacosConfigProperties.getFileExtension();
            long timeout = nacosI18NProperties.getTimeout() != -1 ? nacosI18NProperties.getTimeout()
                : nacosConfigProperties.getTimeout();
            String basename = nacosI18NProperties.getBasename();
            nacosMessageSource.setGroup(group);
            nacosMessageSource.setFileExtension(fileExtension);
            nacosMessageSource.setTimeout(timeout);
            nacosMessageSource.setBasename(basename);
            return nacosMessageSource;
        }
    }

    @Configuration
    @ConditionalOnClass(JdbcTemplate.class)
    @ConditionalOnProperty(value = I18N_TYPE_PROPERTIES, havingValue = "JDBC")
    @EnableConfigurationProperties(JdbcI18NProperties.class)
    public static class JdbcMessageConfiguration {

        @Bean(AbstractApplicationContext.MESSAGE_SOURCE_BEAN_NAME) // ("jdbcMessageSource")
        @ConditionalOnMissingMessageSource
        public MessageSource jdbcMessageSource(JdbcMessageService jdbcMessageService) {
            return new JdbcMessageSource(jdbcMessageService);
        }

        @Bean
        @ConditionalOnMissingBean
        public JdbcMessageService jdbcMessageService(JdbcTemplate jdbcTemplate, JdbcI18NProperties jdbcI18NProperties) {
            return new JdbcMessageServiceImpl(jdbcTemplate, jdbcI18NProperties);
        }
    }

    @Bean
    @ConditionalOnMissingBean
    public I18NSpi i18NSpi(@Autowired(required = false) MessageSource messageSource,
                           @Autowired(required = false) ErrorCodeTransformer errorCodeTransformer,
                              FrameApiV4Properties frameApiV4Properties) {
        return new I18NSpiImpl(messageSource, errorCodeTransformer, frameApiV4Properties);
    }

    /**
     * 内部使用
     */
    @Bean
    public I18NStatic i18NStatic() {
        return new I18NStatic();
    }

    @Target({ElementType.TYPE, ElementType.METHOD})
    @Retention(RetentionPolicy.RUNTIME)
    @ConditionalOnMissingBean(name = AbstractApplicationContext.MESSAGE_SOURCE_BEAN_NAME,
        search = SearchStrategy.CURRENT)
    public @interface ConditionalOnMissingMessageSource {}

}
