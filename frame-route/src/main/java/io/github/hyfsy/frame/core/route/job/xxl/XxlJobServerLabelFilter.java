package io.github.hyfsy.frame.core.route.job.xxl;

public class XxlJobServerLabelFilter {


    // com.xxl.job.admin.controller.JobInfoController

    // @RequestMapping("/trigger")
    // @ResponseBody
    // //@PermissionLimit(limit = false)
    // public ReturnT<String> triggerJob(int id, String executorParam, String addressList, String label) {
    //     // force cover job param
    //     if (executorParam == null) {
    //         executorParam = "";
    //     }
    //     // append label param
    //     if (label != null && !label.trim().isEmpty()) {
    //         String connection = executorParam.isEmpty() ? "" : "&";
    //         executorParam = "label=" + label + connection + executorParam;
    //     }
    //
    //     JobTriggerPoolHelper.trigger(id, TriggerTypeEnum.MANUAL, -1, null, executorParam, addressList);
    //     return ReturnT.SUCCESS;
    // }













    // com.xxl.job.admin.core.trigger.XxlJobTrigger#trigger

    // XxlJobGroup group = XxlJobAdminConfig.getAdminConfig().getXxlJobGroupDao().load(jobInfo.getJobGroup());
    //
    // // cover addressList
    //     if (addressList!=null && addressList.trim().length()>0) {
    //     group.setAddressType(1);
    //     group.setAddressList(addressList.trim());
    // }
    //
    // // 过滤label
    // filterLabel(jobInfo, group, jobInfo.getExecutorParam());
    //
    // // sharding param
    // int[] shardingParam = null;
    //     if (executorShardingParam!=null){
    //     String[] shardingArr = executorShardingParam.split("/");
    //     if (shardingArr.length==2 && isNumeric(shardingArr[0]) && isNumeric(shardingArr[1])) {
    //         shardingParam = new int[2];
    //         shardingParam[0] = Integer.valueOf(shardingArr[0]);
    //         shardingParam[1] = Integer.valueOf(shardingArr[1]);
    //     }
    // }


    // private static void filterLabel(XxlJobInfo jobInfo, XxlJobGroup group, String executorParam) {
    //
    //     if (group == null) {
    //         logger.debug(">>>>>>>>>>> xxl-job label filter, group is null");
    //         return;
    //     }
    //
    //     List<String> registryList = group.getRegistryList();
    //     if (registryList == null || registryList.isEmpty()) {
    //         logger.debug(">>>>>>>>>>> xxl-job label filter, registry list empty");
    //         return;
    //     }
    //
    //     String labelKey = "label";
    //     String baseLabel = "";
    //     Map<String, List<String>> labelRegistryMap = new LinkedHashMap<>();
    //     for (String registry : registryList) {
    //         Map<String, List<String>> params = new LinkedHashMap<>();
    //         int i = registry.indexOf("?");
    //         if (i != -1) {
    //             String queryString = registry.substring(i + 1);
    //             params = extractQueryParams(queryString);
    //             registry = registry.substring(0, i); // 剔除查询参数
    //         }
    //         List<String> values = params.get(labelKey);
    //         String registryLabel = values == null || values.isEmpty() ? baseLabel : values.get(0);
    //         labelRegistryMap.putIfAbsent(registryLabel, new ArrayList<>());
    //         labelRegistryMap.get(registryLabel).add(registry);
    //     }
    //
    //     String paramLabel = getOneParam(extractQueryParams(executorParam), labelKey);
    //     paramLabel = paramLabel == null || paramLabel.isEmpty() ? baseLabel : paramLabel;
    //     List<String> registries = labelRegistryMap.get(paramLabel);
    //     String registriesString = registries == null || registries.isEmpty() ? null : String.join(",", registries);
    //     group.setAddressList(registriesString);
    //     // 清空缓存
    //     try {
    //         Field registryListField = XxlJobGroup.class.getDeclaredField("registryList");
    //         registryListField.setAccessible(true);
    //         registryListField.set(group, null);
    //     } catch (Exception e) {
    //         logger.error(">>>>>>>>>>> xxl-job label filter clear registryList cache failed", e);
    //     }
    //     executorParam = removeParam(executorParam, labelKey); // 参数清除标记
    //     jobInfo.setExecutorParam(executorParam);
    //     logger.debug(">>>>>>>>>>> xxl-job label filter end, from: {}, to: {}", registryList, registries);
    // }
    //
    // private static String getOneParam(Map<String, List<String>> params, String key) {
    //     List<String> values = params.get(key);
    //     String value = null;
    //     if (values != null && !values.isEmpty()) {
    //         value = values.get(0);
    //     }
    //     return value;
    // }
    //
    // private static Map<String, List<String>> extractQueryParams(String queryString) {
    //     Map<String, List<String>> params = new LinkedHashMap<>();
    //     if (queryString == null || queryString.trim().isEmpty()) {
    //         return params;
    //     }
    //     String[] queries = queryString.split("&");
    //     if (queries != null && queries.length > 0) {
    //         for (String query : queries) {
    //             String[] kv = query.split("=");
    //             if (kv != null && kv.length == 2) {
    //                 String key = kv[0];
    //                 String value = kv[1];
    //                 params.putIfAbsent(key, new ArrayList<>());
    //                 params.get(key).add(value);
    //             }
    //         }
    //     }
    //     return params;
    // }
    //
    // private static String removeParam(String queryString, String key) {
    //     if (queryString == null || queryString.trim().isEmpty() || key == null) {
    //         return queryString;
    //     }
    //     StringBuilder sb = new StringBuilder();
    //     String[] split = queryString.split("&");
    //     for (String s : split) {
    //         if (s.startsWith(key + "=")) {
    //             continue;
    //         }
    //         sb.append(s).append("&");
    //     }
    //     if (sb.length() > 0) {
    //         sb.deleteCharAt(sb.length() - 1);
    //     }
    //     return sb.toString();
    // }

}
