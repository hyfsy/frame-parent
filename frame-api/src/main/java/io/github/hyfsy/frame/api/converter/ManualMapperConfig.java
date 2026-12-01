

package io.github.hyfsy.frame.api.converter;

import org.mapstruct.*;

/**
 * 用于组件包使用，避免spring注入问题
 *
 * @since 1.0.0
 * @author hyf
 */
@MapperConfig(
        typeConversionPolicy = ReportingPolicy.WARN,
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        injectionStrategy = InjectionStrategy.CONSTRUCTOR,
        uses = {
                FrameUses.class
        }
)
public interface ManualMapperConfig {
}
