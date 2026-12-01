package io.github.hyfsy.frame.core.route.spring;

import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryUtils;
import org.springframework.beans.factory.ListableBeanFactory;
import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

public class BeanTypeDependsOnBeanFactoryPostProcessor implements BeanFactoryPostProcessor {

    private Class<?> beanClass;
    private Class<?>[] dependencyTypes;

    // 指定name可能会漏
    public BeanTypeDependsOnBeanFactoryPostProcessor(Class<?> beanClass, Class<?>... dependencyTypes) {
        this.beanClass = beanClass;
        this.dependencyTypes = dependencyTypes;
    }

    @Override
    public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) {
        String[] dependsOn = Arrays.stream(dependencyTypes)
                .flatMap((dependencyType) -> getBeanNames(beanFactory, dependencyType).stream())
                .toArray(String[]::new);
        for (String beanName : getBeanNames(beanFactory)) {
            BeanDefinition definition = getBeanDefinition(beanName, beanFactory);
            String[] dependencies = definition.getDependsOn();
            for (String bean : dependsOn) {
                dependencies = StringUtils.addStringToArray(dependencies, bean);
            }
            definition.setDependsOn(dependencies);
        }
    }

    private static Set<String> getBeanNames(ListableBeanFactory beanFactory, Class<?> beanClass) {
        String[] names = BeanFactoryUtils.beanNamesForTypeIncludingAncestors(beanFactory, beanClass, true, false);
        return Arrays.stream(names).map(BeanFactoryUtils::transformedBeanName).collect(Collectors.toSet());
    }

    private Iterable<String> getBeanNames(ListableBeanFactory beanFactory) {
        Set<String> names = new HashSet<>();
        names.addAll(Arrays.asList(BeanFactoryUtils.beanNamesForTypeIncludingAncestors(
                beanFactory, this.beanClass, true, false)));
        // if (this.factoryBeanClass != null) {
        //     for (String factoryBeanName : BeanFactoryUtils
        //             .beanNamesForTypeIncludingAncestors(beanFactory,
        //                     this.factoryBeanClass, true, false)) {
        //         names.add(BeanFactoryUtils.transformedBeanName(factoryBeanName));
        //     }
        // }
        return names;
    }

    private static BeanDefinition getBeanDefinition(String beanName,
                                                    ConfigurableListableBeanFactory beanFactory) {
        try {
            return beanFactory.getBeanDefinition(beanName);
        }
        catch (NoSuchBeanDefinitionException ex) {
            BeanFactory parentBeanFactory = beanFactory.getParentBeanFactory();
            if (parentBeanFactory instanceof ConfigurableListableBeanFactory) {
                return getBeanDefinition(beanName,
                        (ConfigurableListableBeanFactory) parentBeanFactory);
            }
            throw ex;
        }
    }
}
