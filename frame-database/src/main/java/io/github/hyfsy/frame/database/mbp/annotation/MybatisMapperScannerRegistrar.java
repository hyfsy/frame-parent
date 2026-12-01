

package io.github.hyfsy.frame.database.mbp.annotation;

import org.apache.ibatis.annotations.Mapper;
import org.mybatis.spring.annotation.MapperScan;
import org.mybatis.spring.annotation.MapperScannerRegistrar;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.core.annotation.AnnotationAttributes;
import org.springframework.core.type.AnnotationMetadata;
import org.springframework.core.type.MethodMetadata;
import org.springframework.lang.Nullable;
import org.springframework.util.ClassUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;

import java.lang.annotation.Annotation;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author hyf
 * @since 1.0.0
 */
public class MybatisMapperScannerRegistrar extends MapperScannerRegistrar {

    @Override
    public void registerBeanDefinitions(AnnotationMetadata importingClassMetadata, BeanDefinitionRegistry registry) {
        super.registerBeanDefinitions(new CustomAnnotationMetadata(importingClassMetadata), registry);
    }

    public static class CustomAnnotationMetadata extends AnnotationMetadataAdapter {

        public CustomAnnotationMetadata(AnnotationMetadata delegate) {
            super(delegate);
        }

        @Override
        public Map<String, Object> getAnnotationAttributes(String annotationName) {
            if (!annotationName.equals(MapperScan.class.getName())) {
                return super.getAnnotationAttributes(annotationName);
            }

            annotationName = EnableMybatisMapperScan.class.getName();

            AnnotationAttributes annotationAttributes =
                    AnnotationAttributes.fromMap(super.getAnnotationAttributes(annotationName));

            List<String> basePackages = new ArrayList<>();
            for (String pkg : annotationAttributes.getStringArray("value")) {
                if (StringUtils.hasText(pkg)) {
                    basePackages.add(pkg);
                }
            }
            for (String pkg : annotationAttributes.getStringArray("basePackages")) {
                if (StringUtils.hasText(pkg)) {
                    basePackages.add(pkg);
                }
            }
            for (Class<?> clazz : annotationAttributes.getClassArray("basePackageClasses")) {
                basePackages.add(ClassUtils.getPackageName(clazz));
            }

            if (CollectionUtils.isEmpty(basePackages)) {
                String[] defaultBasePackages = {ClassUtils.getPackageName(this.getClassName())};
                annotationAttributes.put("basePackages", defaultBasePackages); // 默认扫描当前注解注释的类的所在包
            }

            Class<? extends Annotation> annotationClass = annotationAttributes.getClass("annotationClass");
            if (Annotation.class.equals(annotationClass)) {
                annotationAttributes.put("annotationClass", Mapper.class); // 默认扫描mybatis的类，即每个Mapper类必须添加@Mapper注解
            }
            return annotationAttributes;
        }
    }

    public static class AnnotationMetadataAdapter implements AnnotationMetadata {
        AnnotationMetadata delegate;

        public AnnotationMetadataAdapter(AnnotationMetadata delegate) {
            this.delegate = delegate;
        }

        @Override
        public Set<String> getAnnotationTypes() {
            return delegate.getAnnotationTypes();
        }

        @Override
        public Set<String> getMetaAnnotationTypes(String annotationName) {
            return delegate.getMetaAnnotationTypes(annotationName);
        }

        @Override
        public boolean hasAnnotation(String annotationName) {
            return delegate.hasAnnotation(annotationName);
        }

        @Override
        public boolean hasMetaAnnotation(String metaAnnotationName) {
            return delegate.hasMetaAnnotation(metaAnnotationName);
        }

        @Override
        public boolean hasAnnotatedMethods(String annotationName) {
            return delegate.hasAnnotatedMethods(annotationName);
        }

        @Override
        public Set<MethodMetadata> getAnnotatedMethods(String annotationName) {
            return delegate.getAnnotatedMethods(annotationName);
        }

        @Override
        public String getClassName() {
            return delegate.getClassName();
        }

        @Override
        public boolean isInterface() {
            return delegate.isInterface();
        }

        @Override
        public boolean isAnnotation() {
            return delegate.isAnnotation();
        }

        @Override
        public boolean isAbstract() {
            return delegate.isAbstract();
        }

        @Override
        public boolean isConcrete() {
            return delegate.isConcrete();
        }

        @Override
        public boolean isFinal() {
            return delegate.isFinal();
        }

        @Override
        public boolean isIndependent() {
            return delegate.isIndependent();
        }

        @Override
        public boolean hasEnclosingClass() {
            return delegate.hasEnclosingClass();
        }

        @Override
        @Nullable
        public String getEnclosingClassName() {
            return delegate.getEnclosingClassName();
        }

        @Override
        public boolean hasSuperClass() {
            return delegate.hasSuperClass();
        }

        @Override
        @Nullable
        public String getSuperClassName() {
            return delegate.getSuperClassName();
        }

        @Override
        public String[] getInterfaceNames() {
            return delegate.getInterfaceNames();
        }

        @Override
        public String[] getMemberClassNames() {
            return delegate.getMemberClassNames();
        }

        @Override
        public boolean isAnnotated(String annotationName) {
            return delegate.isAnnotated(annotationName);
        }

        @Override
        @Nullable
        public Map<String, Object> getAnnotationAttributes(String annotationName) {
            return delegate.getAnnotationAttributes(annotationName);
        }

        @Override
        @Nullable
        public Map<String, Object> getAnnotationAttributes(String annotationName, boolean classValuesAsString) {
            return delegate.getAnnotationAttributes(annotationName, classValuesAsString);
        }

        @Override
        @Nullable
        public MultiValueMap<String, Object> getAllAnnotationAttributes(String annotationName) {
            return delegate.getAllAnnotationAttributes(annotationName);
        }

        @Override
        @Nullable
        public MultiValueMap<String, Object> getAllAnnotationAttributes(String annotationName,
                                                                        boolean classValuesAsString) {
            return delegate.getAllAnnotationAttributes(annotationName, classValuesAsString);
        }
    }
}
