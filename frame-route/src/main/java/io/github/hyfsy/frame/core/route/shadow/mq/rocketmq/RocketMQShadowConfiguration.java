package io.github.hyfsy.frame.core.route.shadow.mq.rocketmq;

import io.github.hyfsy.frame.common.enhance.Enhance;
import io.github.hyfsy.frame.core.route.shadow.mq.rocketmq.copy.SimplifiedRocketMQShadowConfiguration;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Role;

@Configuration
@Role(BeanDefinition.ROLE_INFRASTRUCTURE)
@ConditionalOnClass(RocketMQTemplate.class)
@Import(SimplifiedRocketMQShadowConfiguration.class)
public class RocketMQShadowConfiguration {

    @Bean
    public Enhance rocketMQTemplateEnhance() {
        return RocketMQTemplateEnhancer.getEnhance();
    }

    @Bean
    @ConditionalOnMissingBean
    public ShadowRocketMQListenerRegister shadowRocketMQListenerRegister() {
        return new ShadowRocketMQListenerRegister();
    }

    // 依赖处理，shutdown同步清理内部引用bean，防止二次start时报错
    @Bean
    @ConditionalOnMissingBean
    public RocketMQTemplateDestructionBeanPostProcessor rocketMQTemplateDestructionBeanPostProcessor() {
        return new RocketMQTemplateDestructionBeanPostProcessor();
    }

    // @Bean
    // @ConditionalOnMissingBean
    // public RocketMQTemplateDependsOnBeanFactoryPostProcessor rocketMQTemplateDependsOnBeanFactoryPostProcessor() {
    //     return new RocketMQTemplateDependsOnBeanFactoryPostProcessor();
    // }
    //
    // public static class RocketMQTemplateDependsOnBeanFactoryPostProcessor extends BeanTypeDependsOnBeanFactoryPostProcessor {
    //
    //     public RocketMQTemplateDependsOnBeanFactoryPostProcessor() {
    //         super(RocketMQTemplate.class, DefaultMQProducer.class, DefaultLitePullConsumer.class);
    //     }
    // }

}
