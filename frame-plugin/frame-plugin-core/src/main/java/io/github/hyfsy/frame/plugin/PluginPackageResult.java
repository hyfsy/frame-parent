//
// package io.github.hyfsy.frame.plugin;
//
// import java.net.URL;
// import java.util.Collections;
// import java.util.List;
// import java.util.Map;
//
// import io.github.hyfsy.frame.plugin.resource.PluginPackage;
//
// public class PluginPackageResult {
//
//     private URL url;
//     private Boolean builtIn;
//     private String version;
//     private String md5;
//     private Map<String, Object> attributes;
//     private List<PluginInstanceResult> plugins;
//     private boolean installed;
//     private boolean enabled;
//     private Throwable exception;
//
//     public static PluginPackageResult of(PluginPackage pluginPackage) {
//         PluginPackageResult result = new PluginPackageResult();
//         result.setUrl(pluginPackage.getUrl());
//         result.setBuiltIn(pluginPackage.isBuiltIn());
//         result.setVersion(pluginPackage.getVersion());
//         result.setMd5(pluginPackage.getMd5());
//         result.setAttributes(Collections.unmodifiableMap(pluginPackage.getAttributes()));
//         result.setPlugins(PluginInstanceResult.of(pluginPackage.getInstances()));
//         // result.setInstalled();
//         // result.setEnabled();
//         // result.setException();
//         return result;
//     }
//
//     public URL getUrl() {
//         return url;
//     }
//
//     public void setUrl(URL url) {
//         this.url = url;
//     }
//
//     public Boolean getBuiltIn() {
//         return builtIn;
//     }
//
//     public void setBuiltIn(Boolean builtIn) {
//         this.builtIn = builtIn;
//     }
//
//     public String getVersion() {
//         return version;
//     }
//
//     public void setVersion(String version) {
//         this.version = version;
//     }
//
//     public String getMd5() {
//         return md5;
//     }
//
//     public void setMd5(String md5) {
//         this.md5 = md5;
//     }
//
//     public Map<String, Object> getAttributes() {
//         return attributes;
//     }
//
//     public void setAttributes(Map<String, Object> attributes) {
//         this.attributes = attributes;
//     }
//
//     public List<PluginInstanceResult> getPlugins() {
//         return plugins;
//     }
//
//     public void setPlugins(List<PluginInstanceResult> plugins) {
//         this.plugins = plugins;
//     }
//
//     public boolean isInstalled() {
//         return installed;
//     }
//
//     public void setInstalled(boolean installed) {
//         this.installed = installed;
//     }
//
//     public boolean isEnabled() {
//         return enabled;
//     }
//
//     public void setEnabled(boolean enabled) {
//         this.enabled = enabled;
//     }
//
//     public Throwable getException() {
//         return exception;
//     }
//
//     public void setException(Throwable exception) {
//         this.exception = exception;
//     }
// }
