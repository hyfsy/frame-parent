
package io.github.hyfsy.frame.plugin.config.api;

import io.github.hyfsy.frame.plugin.PluginConstants;
import io.github.hyfsy.frame.api.ApiExceptionHandler;
import io.github.hyfsy.frame.plugin.client.v4.PluginClient;
import io.github.hyfsy.frame.plugin.client.v4.response.PluginInstanceResponse;
import io.github.hyfsy.frame.plugin.client.v4.response.PluginPackageResponse;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import io.github.hyfsy.frame.api.model.ListResponse;
import io.github.hyfsy.frame.api.model.Response;

@RestController
@RequestMapping(PluginConstants.API_PLUGIN_URL)
public class PluginController implements PluginClient {

    private final PluginService pluginService;
    private final PluginApiConverter converter;

    public PluginController(PluginService pluginService) {
        this.pluginService = pluginService;
        this.converter = PluginApiConverter.INSTANCE;
    }

    @ApiExceptionHandler(apiId = 27631)
    @Override
    @GetMapping
    public ListResponse<PluginInstanceResponse> listPlugins() {
        return ListResponse.success(converter.convertInstances(pluginService.getPlugins()));
    }

    @ApiExceptionHandler(apiId = 27632)
    @Override
    @GetMapping("/packages")
    public ListResponse<PluginPackageResponse> getPluginPackages() {
        return ListResponse.success(converter.convertPackages(pluginService.getPluginPackages()));
    }

    @ApiExceptionHandler(apiId = 27633)
    @Override
    @GetMapping("/{name}")
    public Response<PluginInstanceResponse> getPlugin(@PathVariable("name") String name) {
        return Response.success(converter.convert(pluginService.getPlugin(name)));
    }

    @ApiExceptionHandler(apiId = 27634)
    @Override
    @PutMapping("/load")
    public Response<Void> loadPlugin(@RequestPart("file") MultipartFile file) {
        pluginService.loadPlugins(file);
        return Response.success();
    }

    @ApiExceptionHandler(apiId = 27635)
    @Override
    @DeleteMapping("/unload")
    public Response<Void> unloadPlugin(@RequestParam(value = "name", required = false) String name,
        @RequestParam(value = "path", required = false) String path) {
        if (name != null) {
            pluginService.unloadPlugin(name);
        } else if (path != null) {
            pluginService.unloadPlugins(path);
        }
        return Response.success();
    }

    @ApiExceptionHandler(apiId = 27636)
    @Override
    @PostMapping("/reload")
    public Response<Void> reloadPlugin(@RequestParam("path") String path) {
        pluginService.reloadPlugin(path);
        return Response.success();
    }

    @ApiExceptionHandler(apiId = 27637)
    @Override
    @PostMapping("/rollback")
    public Response<Void> rollbackPlugin(@RequestParam("name") String name,
        @RequestParam(value = "version", required = false) String version) {
        pluginService.rollbackPlugin(name, version);
        return Response.success();
    }

    @ApiExceptionHandler(apiId = 27638)
    @Override
    @PostMapping("/enable")
    public Response<Void> enablePlugin(@RequestParam(value = "name", required = false) String name,
        @RequestParam(value = "path", required = false) String path) {
        if (name != null) {
            pluginService.enablePlugin(name);
        } else if (path != null) {
            pluginService.enablePlugins(path);
        }
        return Response.success();
    }

    @ApiExceptionHandler(apiId = 27639)
    @Override
    @PostMapping("/disable")
    public Response<Void> disablePlugin(@RequestParam(value = "name", required = false) String name,
        @RequestParam(value = "path", required = false) String path) {
        if (name != null) {
            pluginService.disablePlugin(name);
        } else if (path != null) {
            pluginService.disablePlugins(path);
        }
        return Response.success();
    }

    // @ApiExceptionHandler(apiId = 27640)
    // // @Override
    // @PostMapping("/package/enable")
    // public Response<Void> enablePackage(@RequestParam("name") String name) {
    //     pluginService.enablePackage(name);
    //     return Response.success();
    // }
    //
    // @ApiExceptionHandler(apiId = 27641)
    // // @Override
    // @PostMapping("/package/disable")
    // public Response<Void> disablePackage(@RequestParam("name") String name) {
    //     pluginService.disablePackage(name);
    //     return Response.success();
    // }
}
