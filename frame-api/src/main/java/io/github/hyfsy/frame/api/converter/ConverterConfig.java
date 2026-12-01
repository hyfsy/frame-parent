

package io.github.hyfsy.frame.api.converter;

import org.mapstruct.*;

/**
 * 用于产品上使用，spring注入形式
 *
 * @since 1.0.0
 * @author hyf
 */
@MapperConfig(
        typeConversionPolicy = ReportingPolicy.WARN,
        componentModel = MappingConstants.ComponentModel.SPRING,
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        injectionStrategy = InjectionStrategy.CONSTRUCTOR,
        uses = {
                FrameUses.class
        }
)
public interface ConverterConfig {
}
