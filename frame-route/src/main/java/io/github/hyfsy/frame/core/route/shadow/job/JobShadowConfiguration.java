
package io.github.hyfsy.frame.core.route.shadow.job;

import com.alibaba.cloud.nacos.discovery.NacosWatch;
import io.github.hyfsy.frame.common.enhance.Enhance;
import io.github.hyfsy.frame.core.route.governance.GovernanceConfigRepository;
import io.github.hyfsy.frame.core.route.shadow.job.spring.SpringShadowJobRefresher;
import io.github.hyfsy.frame.core.route.shadow.job.spring.TaskSchedulerEnhancer;
import io.github.hyfsy.frame.core.route.spring.BeanTypeDependsOnBeanFactoryPostProcessor;
import io.github.hyfsy.frame.common.annotation.SpringApplicationName;
import io.github.hyfsy.frame.core.route.shadow.job.quartz.QuartzShadowJobRefresher;
import io.github.hyfsy.frame.core.route.shadow.job.xxl.XxlJobThreadRepositoryRefresher;
import com.xxl.job.core.handler.IJobHandler;
import org.quartz.Scheduler;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Role;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.quartz.SchedulerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class JobShadowConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public ShadowJobConfigsProxy shadowJobConfigsProxy(@SpringApplicationName String appName,
        GovernanceConfigRepository governanceConfigRepository) {
        return new ShadowJobConfigsProxy(appName, governanceConfigRepository);
    }

    @Configuration
    @ConditionalOnClass(IJobHandler.class)
    public static class XxlJobShadowConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public XxlJobThreadRepositoryRefresher xxlJobThreadRepositoryRefresher(ShadowJobConfigs shadowJobConfigs) {
            return new XxlJobThreadRepositoryRefresher(shadowJobConfigs);
        }
    }

    @Configuration
    // same as QuartzAutoConfiguration
    @ConditionalOnClass({ Scheduler.class, SchedulerFactoryBean.class,
            PlatformTransactionManager.class })
    public static class QuartzJobShadowConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public QuartzShadowJobRefresher quartzShadowJobRefresher(Scheduler scheduler, ShadowJobConfigs shadowJobConfigs) {
            return new QuartzShadowJobRefresher(scheduler, shadowJobConfigs);
        }
    }

    @Configuration
    @ConditionalOnClass(TaskScheduler.class)
    @Role(BeanDefinition.ROLE_INFRASTRUCTURE)
    public static class SpringJobShadowConfiguration {

        @Bean
        public Enhance TaskSchedulerEnhance(ShadowJobConfigs shadowJobConfigs) {
            return TaskSchedulerEnhancer.getEnhance(shadowJobConfigs);
        }

        @Bean
        @ConditionalOnMissingBean
        public SpringShadowJobRefresher springShadowJobRefresher(ShadowJobConfigs shadowJobConfigs) {
            return new SpringShadowJobRefresher(shadowJobConfigs);
        }

        @Bean
        @ConditionalOnClass(name = "com.alibaba.cloud.nacos.discovery.NacosWatch")
        public NacosWatchPatchDependsOnBeanFactoryPostProcessor nacosWatchPatchDependsOnBeanFactoryPostProcessor() {
            return new NacosWatchPatchDependsOnBeanFactoryPostProcessor();
        }

        /**
         * 和nacos冲突,NacosWatch依赖，然后增强时destroy把线程池停止了，内部引用调度导致拒绝报错
         */
        public static class NacosWatchPatchDependsOnBeanFactoryPostProcessor extends BeanTypeDependsOnBeanFactoryPostProcessor {

            public NacosWatchPatchDependsOnBeanFactoryPostProcessor() {
                super(NacosWatch.class, TaskScheduler.class);
            }
        }

    }

}
