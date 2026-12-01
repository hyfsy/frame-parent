
package io.github.hyfsy.frame.plugin.config.api;

import io.github.hyfsy.frame.api.converter.ManualMapperConfig;
import io.github.hyfsy.frame.plugin.client.v4.response.PluginInstanceResponse;
import io.github.hyfsy.frame.plugin.client.v4.response.PluginPackageResponse;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(config = ManualMapperConfig.class)
public interface PluginApiConverter {

    PluginApiConverter INSTANCE = Mappers.getMapper(PluginApiConverter.class);

    List<PluginPackageResponse> convertPackages(List<PluginPackageDTO> pluginPackageDTOList);

    PluginPackageResponse convert(PluginPackageDTO pluginPackageDTO);

    List<PluginInstanceResponse> convertInstances(List<PluginInstanceDTO> pluginInstanceDTOList);

    PluginInstanceResponse convert(PluginInstanceDTO pluginInstanceDTO);

}
