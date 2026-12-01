package io.github.hyfsy.frame.core.route.shadow.database.mongodb;

import io.github.hyfsy.frame.common.enhance.Enhance;
import io.github.hyfsy.frame.core.route.shadow.database.ShadowDataSourceConfigs;
import io.github.hyfsy.frame.core.route.spring.BeanTypeDependsOnBeanFactoryPostProcessor;
import com.mongodb.MongoClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.MongoDbFactory;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;

@Configuration
@ConditionalOnClass(value = {MongoClient.class, com.mongodb.client.MongoClient.class,
        MongoTemplate.class, GridFsTemplate.class})
public class MongodbDataSourceShadowConfiguration {

    @Bean
    public Enhance MongoClientEnhance(ShadowDataSourceConfigs shadowDataSourceConfigs) {
        return MongoClientEnhancer.getEnhance(shadowDataSourceConfigs);
    }

    @Bean
    public MongoDbFactoryDependsOnBeanFactoryPostProcessor mongoDbFactoryDependsOnBeanFactoryPostProcessor() {
        return new MongoDbFactoryDependsOnBeanFactoryPostProcessor();
    }

    public static class MongoDbFactoryDependsOnBeanFactoryPostProcessor extends BeanTypeDependsOnBeanFactoryPostProcessor {

        public MongoDbFactoryDependsOnBeanFactoryPostProcessor() {
            super(MongoDbFactory.class, MongoClient.class, com.mongodb.client.MongoClient.class);
        }
    }
}
