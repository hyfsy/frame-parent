
package io.github.hyfsy.frame.message.rabbitmq;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import io.github.hyfsy.frame.common.constant.FrameConstants;
import io.github.hyfsy.frame.message.Loggers;
import io.github.hyfsy.frame.message.MQClient;
import io.github.hyfsy.frame.message.MessageInterceptor;
import io.github.hyfsy.frame.message.exactlyonce.MessageExactlyOnceProperties;
import io.github.hyfsy.frame.message.exactlyonce.MessageExactlyOnceService;
import io.github.hyfsy.frame.message.rabbitmq.extension.ExactlyOnceMessageListenerEnhancer;
import io.github.hyfsy.frame.message.rabbitmq.extension.LogMessageListenerEnhancer;
import io.github.hyfsy.frame.message.rabbitmq.extension.MessageListenerContainerEnhancer;
import io.github.hyfsy.frame.common.reflect.Reflect;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.connection.ConnectionNameStrategy;
import org.springframework.amqp.rabbit.connection.RabbitConnectionFactoryBean;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.retry.MessageRecoverer;
import org.springframework.amqp.rabbit.retry.RepublishMessageRecoverer;
import org.springframework.amqp.support.SimpleAmqpHeaderMapper;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.amqp.support.converter.MessagingMessageConverter;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration;
import org.springframework.boot.autoconfigure.amqp.RabbitProperties;
import org.springframework.boot.autoconfigure.amqp.RabbitRetryTemplateCustomizer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.context.properties.PropertyMapper;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.backoff.ExponentialBackOffPolicy;
import org.springframework.retry.policy.SimpleRetryPolicy;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.util.ClassUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ReflectionUtils;

import io.github.hyfsy.frame.message.config.MQConfiguration;
import com.rabbitmq.client.Channel;

@Configuration
@ConditionalOnClass({RabbitTemplate.class, Channel.class})
@AutoConfigureBefore(MQConfiguration.class)
@AutoConfigureAfter(RabbitAutoConfiguration.class)
@EnableConfigurationProperties({RabbitMessageProperties.class, RabbitProperties.class /* 兼容低版本排除自动配置的问题 */})
public class RabbitMQConfiguration {

    @Bean(MQConfiguration.DEFAULT_MQ_CLIENT_NAME)
    @ConditionalOnMissingBean(name = MQConfiguration.DEFAULT_MQ_CLIENT_NAME)
    public MQClient mqClient(@Qualifier(RabbitMQConstants.ROOT_EXCHANGE_BEAN_NAME) Exchange rootExchange,
                             EnhancedRabbitMessagingTemplate rabbitTemplate,
                             @Autowired(required = false) List<MessageInterceptor> messageInterceptors, RabbitProperties rabbitProperties,
                             // 兼容高版本配置
                             @Value("#{${spring.rabbitmq.publisher-confirms:false} || !'${spring.rabbitmq.publisher-confirm-type:NONE}'.equalsIgnoreCase('NONE')}") boolean publisherConfirms,
                             RabbitMessageProperties properties) {
        RabbitMQClient mqClient = new RabbitMQClient(rootExchange.getName(), rabbitTemplate);
        mqClient.setMessageInterceptors(messageInterceptors);
        mqClient.setConfirmsEnabled(determinePublisherConfirms(rabbitTemplate, rabbitProperties, publisherConfirms));
        mqClient.setConfirmsTimeoutMillis(properties.getConfirmsTimeoutMillis());
        return mqClient;
    }

    private boolean determinePublisherConfirms(EnhancedRabbitMessagingTemplate rabbitTemplate, RabbitProperties rabbitProperties, boolean publisherConfirms) {
        // 有些自定义的connectionFactory没有指定publisherConfirms，就不能默认跟配置了
        boolean connectionFactoryPublisherConfirms = true;
        ConnectionFactory connectionFactory = rabbitTemplate.getRabbitTemplate().getConnectionFactory();
        if (connectionFactory instanceof CachingConnectionFactory) {
            CachingConnectionFactory factory = (CachingConnectionFactory) connectionFactory; // 这边强转一下，兼容老版本
            connectionFactoryPublisherConfirms = factory.isPublisherConfirms();
        }
        boolean publisherConfirmsEnabled = (publisherConfirms || rabbitProperties.isPublisherReturns()) && connectionFactoryPublisherConfirms;
        if (Loggers.MESSAGE.isDebugEnabled()) {
            Loggers.MESSAGE.debug("Publisher confirms status: enabled[{}] -> properties_enabled[{}] && connectionfactory_enabled[{}][caching: {}]", publisherConfirmsEnabled, (publisherConfirms || rabbitProperties.isPublisherReturns()), connectionFactoryPublisherConfirms, (connectionFactory instanceof CachingConnectionFactory));
        }
        return publisherConfirmsEnabled;
    }

    @Bean(RabbitMQConstants.ROOT_EXCHANGE_BEAN_NAME)
    @ConditionalOnMissingBean(name = RabbitMQConstants.ROOT_EXCHANGE_BEAN_NAME)
    public Exchange rootExchange(RabbitMessageProperties properties) {
        return new TopicExchange(properties.getRootExchangeName());
    }

    @Bean
    @ConditionalOnMissingBean
    public EnhancedRabbitMessagingTemplate
        enhancedRabbitMessagingTemplate(@Qualifier(RabbitMQConstants.RABBIT_TEMPLATE_BEAN_NAME) RabbitTemplate rabbitTemplate) {
        EnhancedRabbitMessagingTemplate template = new EnhancedRabbitMessagingTemplate(rabbitTemplate);
        // 对象自动序列化为string，需与listener reply侧匹配
        template.setAmqpMessageConverter(
            new MessagingMessageConverter(new CompositeJackson2JsonMessageConverter(), new SimpleAmqpHeaderMapper()));
        return template;
    }

    @Bean
    @ConditionalOnMissingBean
    public RabbitTemplateCallbackCustomizer rabbitTemplateCallbackCustomizer() {
        return new RabbitTemplateCallbackCustomizer();
    }

    @Bean
    @ConditionalOnMissingBean
    public RabbitTemplate.ReturnCallback customReturnCallback() {
        return new CustomReturnCallback();
    }

    @Bean
    @ConditionalOnMissingBean
    public RabbitMessageListenerRegistry rabbitMessageListenerRegistry() {
        return new RabbitMessageListenerRegistry();
    }

    @Bean
    @ConditionalOnMissingBean
    public MessageIdMessageInterceptor messageIdMessageInterceptor() {
        return new MessageIdMessageInterceptor();
    }

    // ------------------------------- recover ----------------------------------

    // no publish-confirms, 高版本有
    @Bean
    @ConditionalOnMissingBean
    public MessageRecoverer messageRecoverer(@Qualifier(RabbitMQConstants.RABBIT_TEMPLATE_BEAN_NAME) RabbitTemplate rabbitTemplate,
        RabbitMessageProperties properties) {
        return new RepublishMessageRecoverer(rabbitTemplate, properties.getRootExchangeName(),
            properties.getRecoverRoutingKey());
    }

    // @Bean(name = RECOVER_DECLARABLE_BEAN_NAME)
    // @ConditionalOnMissingBean(name = RECOVER_DECLARABLE_BEAN_NAME)
    // public Declarables recoverDeclarable(@Qualifier(ROOT_EXCHANGE_BEAN_NAME) Exchange rootExchange,
    // RabbitMessageProperties properties) {
    // Queue recoverQueue = new Queue(properties.getRecoverRoutingKey());
    // Binding recoverQueueBinding =
    // BindingBuilder.bind(recoverQueue).to(rootExchange).with(recoverQueue.getName()).noargs();
    // return new Declarables(recoverQueue, recoverQueueBinding);
    // }

    // // 兼容低版本
    // @Bean(name = RECOVER_DECLARABLE_BEAN_NAME)
    // @ConditionalOnMissingBean(name = RECOVER_DECLARABLE_BEAN_NAME)
    // public List<Declarable> recoverDeclarable(@Qualifier(ROOT_EXCHANGE_BEAN_NAME) Exchange rootExchange,
    // RabbitMessageProperties properties) {
    // Queue recoverQueue = new Queue(properties.getRecoverRoutingKey());
    // Binding recoverQueueBinding =
    // BindingBuilder.bind(recoverQueue).to(rootExchange).with(recoverQueue.getName()).noargs();
    // List<Declarable> recoverDeclarable = new ArrayList<>();
    // recoverDeclarable.add(recoverQueue);
    // recoverDeclarable.add(recoverQueueBinding);
    // return recoverDeclarable;
    // }

    // 低版本仅支持 List<Declarable> 形式
    // 当前版本支持 Declarables 形式，但 List<Declarable> 形式 需要手动启用 RabbitAdmin.setDeclareCollections
    // 高版本不再支持 List<Declarable> 形式
    // 所有版本都兼容的形式就是散装

    // 兼容高中低版本
    @Bean(name = RabbitMQConstants.RECOVER_QUEUE_BEAN_NAME)
    @ConditionalOnMissingBean(name = RabbitMQConstants.RECOVER_QUEUE_BEAN_NAME)
    public Queue recoverQueue(RabbitMessageProperties properties) {
        return new Queue(properties.getRecoverRoutingKey());
    }

    // 兼容高中低版本
    @Bean(name = RabbitMQConstants.RECOVER_QUEUE_BINDING_BEAN_NAME)
    @ConditionalOnMissingBean(name = RabbitMQConstants.RECOVER_QUEUE_BINDING_BEAN_NAME)
    public Binding recoverQueueBinding(@Qualifier(RabbitMQConstants.ROOT_EXCHANGE_BEAN_NAME) Exchange rootExchange, Queue recoverQueue) {
        return BindingBuilder.bind(recoverQueue).to(rootExchange).with(recoverQueue.getName()).noargs();
    }

    // ------------------------------- delay ----------------------------------

    @Bean
    @ConditionalOnMissingBean
    public DelayedMessageInterceptor delayedMessageInterceptor(RabbitMessageProperties properties,
        @Qualifier(RabbitMQConstants.ROOT_EXCHANGE_BEAN_NAME) Exchange rootExchange,
        @Qualifier(RabbitMQConstants.AMQP_ADMIN_BEAN_NAME) AmqpAdmin amqpAdmin) {
        return new DelayedMessageInterceptor(properties, rootExchange, amqpAdmin);
    }

    // ------------------------------- extension ----------------------------------

    @Bean
    @ConditionalOnMissingBean
    public MessageListenerContainerEnhancer messageListenerContainerEnhancer() {
        return new MessageListenerContainerEnhancer();
    }

    @Bean
    @ConditionalOnMissingBean
    public LogMessageListenerEnhancer logMessageListenerEnhancer() {
        return new LogMessageListenerEnhancer();
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnClass(name = "org.springframework.jdbc.core.JdbcTemplate")
    @ConditionalOnProperty(value = FrameConstants.PROPERTY_PREFIX + ".message.exactly-once.enabled",
        matchIfMissing = true)
    public ExactlyOnceMessageListenerEnhancer exactlyOnceMessageListenerEnhancer(
            MessageExactlyOnceService messageExactlyOnceService, MessageExactlyOnceProperties properties) {
        return new ExactlyOnceMessageListenerEnhancer(messageExactlyOnceService, properties);
    }

    /**
     * copy from spring-boot-autoconfigure 2.1.2
     * <p>
     * 添加自定义的rabbit bean，用于客户端已经自定义过的情况
     */
    @Configuration
    @ConditionalOnClass({RabbitTemplate.class, Channel.class})
    // 不支持内部类的自动配置顺序，注释
    // @AutoConfigureAfter(RabbitAutoConfiguration.class)
    @AutoConfigureAfter(name = {"org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration",
        "org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration$RabbitConnectionFactoryCreator",
        "org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration$RabbitTemplateConfiguration",
        "org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration$MessagingTemplateConfiguration"})
    public static class RabbitAutoConfiguration {

        private final RabbitProperties properties;

        public RabbitAutoConfiguration(RabbitProperties properties) {
            this.properties = properties;
        }

        // 有bug，暂时注释
        // @ConditionalOnBean(CachingConnectionFactory.class)
        @Bean(RabbitMQConstants.CONNECTION_FACTORY_BEAN_NAME)
        @ConditionalOnMissingBean(name = RabbitMQConstants.CONNECTION_FACTORY_BEAN_NAME)
        public CachingConnectionFactory
            rabbitConnectionFactory(ObjectProvider<ConnectionNameStrategy> connectionNameStrategy) throws Exception {
            PropertyMapper map = PropertyMapper.get();
            CachingConnectionFactory factory =
                new CachingConnectionFactory(getRabbitConnectionFactoryBean(properties).getObject());
            map.from(properties::determineAddresses).to(factory::setAddresses);
            // 低版本
            // map.from(properties::isPublisherConfirms).to(factory::setPublisherConfirms);
            Field publisherConfirmsField = ReflectionUtils.findField(RabbitProperties.class, "publisherConfirms");
            if (publisherConfirmsField != null) {
                publisherConfirmsField.setAccessible(true);
                Boolean publisherConfirms = (Boolean)publisherConfirmsField.get(properties);
                factory.setPublisherConfirms(publisherConfirms);
            } else {
                // 高版本
                // map.from(properties::getPublisherConfirmType).whenNonNull().to(factory::setPublisherConfirmType);
                Field publisherConfirmTypeField =
                    ReflectionUtils.findField(RabbitProperties.class, "publisherConfirmType");
                Method setPublisherConfirmTypeMethod =
                    ReflectionUtils.findMethod(CachingConnectionFactory.class, "setPublisherConfirmType", null);
                if (publisherConfirmTypeField != null && setPublisherConfirmTypeMethod != null) {
                    publisherConfirmTypeField.setAccessible(true);
                    Object publisherConfirmType = publisherConfirmTypeField.get(properties);
                    if (publisherConfirmType != null) {
                        setPublisherConfirmTypeMethod.setAccessible(true);
                        setPublisherConfirmTypeMethod.invoke(factory, publisherConfirmType);
                    }
                }
            }
            map.from(properties::isPublisherReturns).to(factory::setPublisherReturns);
            RabbitProperties.Cache.Channel channel = properties.getCache().getChannel();
            map.from(channel::getSize).whenNonNull().to(factory::setChannelCacheSize);
            map.from(channel::getCheckoutTimeout).whenNonNull().as(Duration::toMillis)
                .to(factory::setChannelCheckoutTimeout);
            RabbitProperties.Cache.Connection connection = properties.getCache().getConnection();
            map.from(connection::getMode).whenNonNull().to(factory::setCacheMode);
            map.from(connection::getSize).whenNonNull().to(factory::setConnectionCacheSize);
            map.from(connectionNameStrategy::getIfUnique).whenNonNull().to(factory::setConnectionNameStrategy);
            return factory;
        }

        private RabbitConnectionFactoryBean getRabbitConnectionFactoryBean(RabbitProperties properties) {
            PropertyMapper map = PropertyMapper.get();
            RabbitConnectionFactoryBean factory = new RabbitConnectionFactoryBean();
            map.from(properties::determineHost).whenNonNull().to(factory::setHost);
            map.from(properties::determinePort).to(factory::setPort);
            map.from(properties::determineUsername).whenNonNull().to(factory::setUsername);
            map.from(properties::determinePassword).whenNonNull().to(factory::setPassword);
            map.from(properties::determineVirtualHost).whenNonNull().to(factory::setVirtualHost);
            map.from(properties::getRequestedHeartbeat).whenNonNull().asInt(Duration::getSeconds)
                .to(factory::setRequestedHeartbeat);
            // map.from(properties::getRequestedChannelMax).to(factory::setRequestedChannelMax);
            Method getRequestedChannelMaxMethod =
                ReflectionUtils.findMethod(RabbitProperties.class, "getRequestedChannelMax");
            Method setRequestedChannelMaxMethod =
                ReflectionUtils.findMethod(RabbitConnectionFactoryBean.class, "setRequestedChannelMax", int.class);
            if (getRequestedChannelMaxMethod != null && setRequestedChannelMaxMethod != null) {
                ReflectionUtils.makeAccessible(getRequestedChannelMaxMethod);
                int requestedChannelMax = (int)ReflectionUtils.invokeMethod(getRequestedChannelMaxMethod, properties);
                ReflectionUtils.makeAccessible(setRequestedChannelMaxMethod);
                ReflectionUtils.invokeMethod(setRequestedChannelMaxMethod, factory, requestedChannelMax);
            }

            RabbitProperties.Ssl ssl = properties.getSsl();

            boolean enabled = false;
            // if (ssl.isEnabled()) {
            Method isEnabledMethod = ReflectionUtils.findMethod(RabbitProperties.Ssl.class, "isEnabled");
            if (isEnabledMethod != null) {
                ReflectionUtils.makeAccessible(isEnabledMethod);
                enabled = (boolean)ReflectionUtils.invokeMethod(isEnabledMethod, ssl);
            } else {
                // if (ssl.determineEnabled()) {
                Method determineEnabledMethod =
                    ReflectionUtils.findMethod(RabbitProperties.Ssl.class, "determineEnabled");
                if (determineEnabledMethod != null) {
                    ReflectionUtils.makeAccessible(determineEnabledMethod);
                    enabled = (boolean)ReflectionUtils.invokeMethod(determineEnabledMethod, ssl);
                }
            }

            if (enabled) {
                factory.setUseSSL(true);
                map.from(ssl::getAlgorithm).whenNonNull().to(factory::setSslAlgorithm);
                map.from(ssl::getKeyStoreType).to(factory::setKeyStoreType);
                map.from(ssl::getKeyStore).to(factory::setKeyStore);
                map.from(ssl::getKeyStorePassword).to(factory::setKeyStorePassphrase);
                map.from(ssl::getTrustStoreType).to(factory::setTrustStoreType);
                map.from(ssl::getTrustStore).to(factory::setTrustStore);
                map.from(ssl::getTrustStorePassword).to(factory::setTrustStorePassphrase);
                if (Reflect.on(ssl).existField("validateServerCertificate")) {
                    map.from(ssl::isValidateServerCertificate)
                            .to((validate) -> factory.setSkipServerCertificateValidation(!validate));
                }
                if (Reflect.on(ssl).existField("enableHostnameVerification")) {
                    map.from(ssl::getVerifyHostname).to(factory::setEnableHostnameVerification);
                }
            }
            map.from(properties::getConnectionTimeout).whenNonNull().asInt(Duration::toMillis)
                .to(factory::setConnectionTimeout);
            factory.afterPropertiesSet();
            return factory;
        }

        // 有bug，暂时注释
        // @ConditionalOnBean(AmqpTemplate.class)
        @Bean(RabbitMQConstants.RABBIT_TEMPLATE_BEAN_NAME)
        @ConditionalOnMissingBean(name = RabbitMQConstants.RABBIT_TEMPLATE_BEAN_NAME)
        public RabbitTemplate rabbitTemplate(@Qualifier(RabbitMQConstants.CONNECTION_FACTORY_BEAN_NAME) ConnectionFactory connectionFactory,
            ObjectProvider<MessageConverter> messageConverterProvider,
            RetryTemplateCustomizerBeans retryTemplateCustomizerBeans
        // , @Autowired(required = false) List<RabbitRetryTemplateCustomizer> retryTemplateCustomizers
        ) {
            PropertyMapper map = PropertyMapper.get();
            RabbitTemplate template = new RabbitTemplate(connectionFactory);
            messageConverterProvider.ifAvailable(template::setMessageConverter);
            template.setMandatory(determineMandatoryFlag());
            RabbitProperties.Template templateProperties = properties.getTemplate();
            if (templateProperties.getRetry().isEnabled()) {
                template
                    .setRetryTemplate(createRetryTemplate(retryTemplateCustomizerBeans, templateProperties.getRetry()
                    // , RabbitRetryTemplateCustomizer.Target.SENDER
                    ));
            }
            map.from(templateProperties::getReceiveTimeout).whenNonNull().to(templateProperties::setReceiveTimeout);
            map.from(templateProperties::getReplyTimeout).whenNonNull().to(templateProperties::setReplyTimeout);
            map.from(templateProperties::getExchange).to(templateProperties::setExchange);
            map.from(templateProperties::getRoutingKey).to(templateProperties::setRoutingKey);
            if (Reflect.on(templateProperties).existField("defaultReceiveQueue")) {
                map.from(templateProperties::getDefaultReceiveQueue).whenNonNull()
                        .to(templateProperties::setDefaultReceiveQueue);
            }
            return template;
        }

        private boolean determineMandatoryFlag() {
            Boolean mandatory = this.properties.getTemplate().getMandatory();
            return (mandatory != null) ? mandatory : this.properties.isPublisherReturns();
        }

        public RetryTemplate createRetryTemplate(RetryTemplateCustomizerBeans retryTemplateCustomizerBeans,
            // List<RabbitRetryTemplateCustomizer> customizers,
            RabbitProperties.Retry properties
        // , RabbitRetryTemplateCustomizer.Target target
        ) {
            PropertyMapper map = PropertyMapper.get();
            RetryTemplate template = new RetryTemplate();
            SimpleRetryPolicy policy = new SimpleRetryPolicy();
            map.from(properties::getMaxAttempts).to(policy::setMaxAttempts);
            template.setRetryPolicy(policy);
            ExponentialBackOffPolicy backOffPolicy = new ExponentialBackOffPolicy();
            map.from(properties::getInitialInterval).whenNonNull().as(Duration::toMillis)
                .to(backOffPolicy::setInitialInterval);
            map.from(properties::getMultiplier).to(backOffPolicy::setMultiplier);
            map.from(properties::getMaxInterval).whenNonNull().as(Duration::toMillis).to(backOffPolicy::setMaxInterval);
            template.setBackOffPolicy(backOffPolicy);
            retryTemplateCustomizerBeans.customizeRetryTemplate(template);
            // if (customizers != null) {
            // for (RabbitRetryTemplateCustomizer customizer : customizers) {
            // customizer.customize(target, template);
            // }
            // }
            return template;
        }

        @Bean
        public RetryTemplateCustomizerBeans retryTemplateCustomizerBeans(ApplicationContext context) {
            return new RetryTemplateCustomizerBeans(context);
        }

        public static class RetryTemplateCustomizerBeans {

            private final ApplicationContext context;

            public RetryTemplateCustomizerBeans(ApplicationContext context) {
                this.context = context;
            }

            /**
             * 兼容低版本
             */
            public void customizeRetryTemplate(RetryTemplate template) {
                String type = "org.springframework.boot.autoconfigure.amqp.RabbitRetryTemplateCustomizer";
                if (!ClassUtils.isPresent(type, null)) {
                    return;
                }
                RabbitRetryTemplateCustomizerBehavior.customize(context, template);
            }

            public static class RabbitRetryTemplateCustomizerBehavior {
                public static void customize(ApplicationContext context, RetryTemplate template) {
                    List<RabbitRetryTemplateCustomizer> rabbitRetryTemplateCustomizers =
                        new ArrayList<>(context.getBeansOfType(RabbitRetryTemplateCustomizer.class).values());
                    if (CollectionUtils.isEmpty(rabbitRetryTemplateCustomizers)) {
                        return;
                    }
                    for (RabbitRetryTemplateCustomizer customizer : rabbitRetryTemplateCustomizers) {
                        customizer.customize(RabbitRetryTemplateCustomizer.Target.SENDER, template);
                    }
                }
            }
        }

        // 有bug，暂时注释
        // @ConditionalOnBean(AmqpAdmin.class)
        @Bean(RabbitMQConstants.AMQP_ADMIN_BEAN_NAME)
        @ConditionalOnMissingBean(name = RabbitMQConstants.AMQP_ADMIN_BEAN_NAME)
        public AmqpAdmin amqpAdmin(@Qualifier(RabbitMQConstants.CONNECTION_FACTORY_BEAN_NAME) ConnectionFactory connectionFactory) {
            return new RabbitAdmin(connectionFactory);
        }
    }
}
