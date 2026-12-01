
package io.github.hyfsy.frame.plugin.client.v4;

import io.github.hyfsy.frame.api.model.ListResponse;
import io.github.hyfsy.frame.api.model.Response;
import io.github.hyfsy.frame.plugin.client.v4.response.PluginInstanceResponse;
import io.github.hyfsy.frame.plugin.client.v4.response.PluginPackageResponse;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

// @FeignClient
@RequestMapping(PluginApiConstants.API_PLUGIN_URL)
public interface PluginClient {

    @GetMapping
    ListResponse<PluginInstanceResponse> listPlugins();

    @GetMapping("/packages")
    ListResponse<PluginPackageResponse> getPluginPackages();

    @GetMapping("/{name}")
    Response<PluginInstanceResponse> getPlugin(@PathVariable("name") String name);

    @PutMapping("/load")
    Response<Void> loadPlugin(@RequestPart("file") MultipartFile file);

    @DeleteMapping("/unload")
    Response<Void> unloadPlugin(@RequestParam(value = "name", required = false) String name,
        @RequestParam(value = "path", required = false) String path);

    @PostMapping("/reload")
    Response<Void> reloadPlugin(@RequestParam("path") String path);

    @PostMapping("/rollback")
    Response<Void> rollbackPlugin(@RequestParam("name") String name,
        @RequestParam(value = "version", required = false) String version);

    @PostMapping("/enable")
    Response<Void> enablePlugin(@RequestParam(value = "name", required = false) String name,
        @RequestParam(value = "path", required = false) String path);

    @PostMapping("/disable")
    Response<Void> disablePlugin(@RequestParam(value = "name", required = false) String name,
        @RequestParam(value = "path", required = false) String path);
}
