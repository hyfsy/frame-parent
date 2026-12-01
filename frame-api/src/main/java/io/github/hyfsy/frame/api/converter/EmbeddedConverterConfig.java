

package io.github.hyfsy.frame.api.converter;

import org.mapstruct.*;

/**
 * non-spring model, marked converter interfaces need to inject into the application context manually.
 *
 * @since 1.0.0
 * @author hyf
 */
@Deprecated
@MapperConfig(
        typeConversionPolicy = ReportingPolicy.WARN,
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        injectionStrategy = InjectionStrategy.CONSTRUCTOR
)
interface EmbeddedConverterConfig {
}
