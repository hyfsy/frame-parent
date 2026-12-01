//
// package io.github.hyfsy.frame.core.route.test.apichange;
//
// import java.io.IOException;
// import java.lang.annotation.Annotation;
// import java.lang.reflect.*;
// import java.net.URLEncoder;
// import java.nio.charset.StandardCharsets;
// import java.security.MessageDigest;
// import java.security.NoSuchAlgorithmException;
// import java.sql.*;
// import java.text.ParseException;
// import java.text.SimpleDateFormat;
// import java.util.*;
// import java.util.Date;
// import java.util.concurrent.ConcurrentHashMap;
// import java.util.concurrent.ExecutorService;
// import java.util.concurrent.Executors;
// import java.util.function.Function;
// import java.util.stream.Collectors;
//
// import javax.annotation.Resource;
// import javax.servlet.http.HttpServletResponse;
// import javax.sql.DataSource;
//
// import org.apache.poi.ss.usermodel.Row;
// import org.apache.poi.ss.usermodel.Sheet;
// import org.apache.poi.ss.usermodel.Workbook;
// import org.apache.poi.xssf.usermodel.XSSFWorkbook;
// import org.slf4j.Logger;
// import org.slf4j.LoggerFactory;
// import org.springframework.beans.factory.DisposableBean;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.beans.factory.annotation.Value;
// import org.springframework.boot.CommandLineRunner;
// import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
// import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Configuration;
// import org.springframework.core.DefaultParameterNameDiscoverer;
// import org.springframework.core.MethodParameter;
// import org.springframework.util.ClassUtils;
// import org.springframework.util.ReflectionUtils;
// import org.springframework.web.bind.annotation.GetMapping;
// import org.springframework.web.bind.annotation.RequestMethod;
// import org.springframework.web.bind.annotation.RequestParam;
// import org.springframework.web.bind.annotation.RestController;
// import org.springframework.web.method.HandlerMethod;
// import org.springframework.web.reactive.config.WebFluxConfigurer;
// import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
// import org.springframework.web.servlet.mvc.condition.PatternsRequestCondition;
// import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
// import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
// import org.springframework.web.util.pattern.PathPattern;
//
// import com.alibaba.fastjson.JSON;
//
// /**
//  * <pre>
//  * create table t_api_change_detection
//  * (
//  *     c_id            varchar(255) comment 'api唯一id值',
//  *     c_api_id        int comment '@ApiExceptionHandler注解id值',
//  *     c_method        varchar(255) comment '方法',
//  *     c_uri           varchar(255) comment 'uri路径',
//  *     c_service       varchar(255) comment '所属服务',
//  *     c_content       varchar(255) comment 'api内容值',
//  *     c_created_date  datetime comment '新增时间',
//  *     c_modified_date datetime comment '变更时间',
//  *     c_revision      int comment 'api版本变更值',
//  *     c_deleted       tinyint(1) comment '是否删除',
//  *     unique key id_service (c_id, c_service)
//  * );
//  * </pre>
//  */
// // @Component
// public class ApiChangeDetector implements CommandLineRunner, DisposableBean {
//
//     // http://localhost:8080/api/v4/api/change-detection/changed?start=1997-01-01%2000:00:00
//     public static final String GET_CHANGED_URI = "/api/v4/api/change-detection/changed";
//     // http://localhost:8080/api/v4/api/change-detection/download?start=1997-01-01%2000:00:00
//     public static final String GET_CHANGED_DOWNLOAD_URI = "/api/v4/api/change-detection/download";
//
//     private static final Logger LOG = LoggerFactory.getLogger(ApiChangeDetector.class);
//     public static boolean supportAllApi = false;
//
//     @Value("${frame.api.change-detection.enabled:false}")
//     private boolean enabled;
//
//     @Value("${frame.api.change-detection.validate:true}")
//     private boolean validate;
//
//     @Value("${frame.api.change-detection.validate-output:false}")
//     private boolean validateOutput;
//
//     @Value("${spring.application.name}")
//     private String appName;
//
//     @Autowired(required = false)
//     private DataSource dataSource;
//
//     @Resource
//     private ApiRepository repository = new MemoryApiRepository();
//
//     private ExecutorService threadPoolExecutor;
//
//     @Configuration
//     @ConditionalOnClass(value = {DataSource.class})
//     public static class ApiChangeDetectionConfiguration {
//         @Bean
//         @ConditionalOnMissingBean
//         public ApiChangeDetector apiChangeDetector() {
//             return new ApiChangeDetector();
//         }
//
//         @Bean
//         @ConditionalOnMissingBean
//         public ApiChangeDetectionApi apiChangeDetectionApi() {
//             return new ApiChangeDetectionApi();
//         }
//
//         @Bean
//         @ConditionalOnMissingBean
//         public ApiRepository apiRepository(@Autowired(required = false) DataSource dataSource) {
//             return dataSource == null ? new DumbApiRepository() : new DbApiRepository();
//         }
//
//         @Configuration
//         @ConditionalOnClass(value = {DataSource.class, WebMvcConfigurer.class})
//         public static class MvcConfiguration {
//             @Bean
//             @ConditionalOnMissingBean
//             public WebMvcApiInfoScanner webMvcApiInfoScanner() {
//                 return new WebMvcApiInfoScanner();
//             }
//         }
//
//         @Configuration
//         @ConditionalOnClass(value = {DataSource.class, WebFluxConfigurer.class})
//         public static class FluxConfiguration {
//             @Bean
//             @ConditionalOnMissingBean
//             public WebFluxApiInfoScanner webFluxApiInfoScanner() {
//                 return new WebFluxApiInfoScanner();
//             }
//         }
//     }
//
//     @RestController
//     public static class ApiChangeDetectionApi {
//
//         @Resource
//         private ApiChangeDetector apiChangeDetector;
//
//         // @ApiExceptionHandler(apiId = 22840)
//         @GetMapping(GET_CHANGED_URI)
//         public List<ApiInfoDTO> list(@RequestParam("start") String dateStr) {
//             Date startDate = parseDate(dateStr);
//             return apiChangeDetector.getChangedApiInfos(startDate);
//         }
//
//         // @ApiExceptionHandler(apiId = 22841)
//         @GetMapping(GET_CHANGED_DOWNLOAD_URI)
//         public void download(@RequestParam("start") String dateStr, HttpServletResponse response) throws IOException {
//             checkDependency();
//             List<ApiInfoDTO> list = list(dateStr);
//             Date startDate = parseDate(dateStr);
//             ExcelUtil.download(list, startDate, response);
//         }
//
//         private void checkDependency() {
//             boolean presentDependency = ClassUtils.isPresent("org.apache.poi.xssf.usermodel.XSSFWorkbook", null);
//             if (!presentDependency) {
//                 throw new RuntimeException("请添加依赖：org.apache.poi:poi-ooxml");
//             }
//         }
//
//         public static class ExcelUtil {
//             public static void download(List<ApiInfoDTO> list, Date startDate, HttpServletResponse response) throws IOException {
//                 try (Workbook workbook = new XSSFWorkbook()) {
//                     Sheet sheet = workbook.createSheet("变更接口");
//
//                     Row titleRow = sheet.createRow(0);
//                     int titleIdx = 0;
//                     titleRow.createCell(titleIdx++).setCellValue("ID值");
//                     titleRow.createCell(titleIdx++).setCellValue("接口ID");
//                     titleRow.createCell(titleIdx++).setCellValue("接口方法");
//                     titleRow.createCell(titleIdx++).setCellValue("接口URI");
//                     titleRow.createCell(titleIdx++).setCellValue("变更类型");
//                     titleRow.createCell(titleIdx++).setCellValue("所属服务");
//                     titleRow.createCell(titleIdx++).setCellValue("变更时间");
//
//                     SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//
//                     for (int i = 0; i < list.size(); i++) {
//                         ApiInfoDTO apiInfo = list.get(i);
//                         Row row = sheet.createRow(i + 1);
//                         int idx = 0;
//                         row.createCell(idx++).setCellValue(apiInfo.getId());
//                         row.createCell(idx++).setCellValue(String.valueOf(apiInfo.getApiId()));
//                         row.createCell(idx++).setCellValue(apiInfo.getMethod());
//                         row.createCell(idx++).setCellValue(apiInfo.getUri());
//                         String changedType = "修改";
//                         if (apiInfo.getDeleted()) {
//                             changedType = "删除";
//                         } else {
//                             try {
//                                 Date createdDate = sdf.parse(apiInfo.getCreatedDate());
//                                 if (createdDate.compareTo(startDate) >= 0) {
//                                     changedType = "新增";
//                                 }
//                             } catch (ParseException ignored) {
//                             }
//                         }
//                         row.createCell(idx++).setCellValue(changedType);
//                         row.createCell(idx++).setCellValue(apiInfo.getService());
//                         row.createCell(idx++).setCellValue(apiInfo.getModifiedDate());
//                     }
//
//                     String fileName = URLEncoder.encode("变更接口-" + startDate.getTime(), "UTF-8");
//                     response.setContentType("application/vnd.ms-excel;charset=UTF-8");
//                     response.setHeader("Content-Disposition", "attachment;filename=" + fileName + ".xlsx");
//                     workbook.write(response.getOutputStream());
//                 }
//             }
//         }
//
//         private Date parseDate(String dateStr) {
//             try {
//                 return new Date(Long.parseLong(dateStr));
//             } catch (Exception e) {
//                 try {
//                     return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(dateStr);
//                 } catch (ParseException ex) {
//                     throw new RuntimeException(ex);
//                 }
//             }
//         }
//     }
//
//     @Override
//     public void run(String... args) throws Exception {
//         if (!enabled) {
//             return;
//         }
//         threadPoolExecutor = Executors.newSingleThreadExecutor();
//         threadPoolExecutor.submit(() -> {
//             apiChangeDetect();
//             if (validate) {
//                 validateApiContents();
//             }
//         });
//     }
//
//     @Override
//     public void destroy() throws Exception {
//         if (threadPoolExecutor != null) {
//             threadPoolExecutor.shutdown();
//         }
//     }
//
//     public List<ApiInfoDTO> getChangedApiInfos(Date startDate) {
//         Transaction.start(dataSource);
//         try {
//             List<ApiInfo> list = repository.list(startDate); // 查询全部
//             list.sort(Comparator.comparing(ApiInfo::getUri));
//             return toDTO(list);
//         } finally {
//             Transaction.close();
//         }
//     }
//
//     private List<ApiInfoDTO> toDTO(List<ApiInfo> apiInfo) {
//         return apiInfo.stream().map(this::toDTO).collect(Collectors.toList());
//     }
//
//     private ApiInfoDTO toDTO(ApiInfo apiInfo) {
//         ApiInfoDTO apiInfoDTO = new ApiInfoDTO();
//         apiInfoDTO.setId(apiInfo.getId());
//         apiInfoDTO.setApiId(apiInfo.getApiId());
//         apiInfoDTO.setMethod(apiInfo.getMethod());
//         apiInfoDTO.setUri(apiInfo.getUri());
//         apiInfoDTO.setService(apiInfo.getService());
//         apiInfoDTO.setContent(apiInfo.getContent());
//         SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//         apiInfoDTO.setCreatedDate(sdf.format(apiInfo.getCreatedDate()));
//         apiInfoDTO.setModifiedDate(sdf.format(apiInfo.getModifiedDate()));
//         apiInfoDTO.setRevision(apiInfo.getRevision());
//         apiInfoDTO.setDeleted(apiInfo.getDeleted());
//         return apiInfoDTO;
//     }
//
//     public static class ApiInfoDTO {
//         private String id;
//         private Long apiId;
//         private String method;
//         private String uri;
//         private String service;
//         private String content;
//
//         private String createdDate;
//         private String modifiedDate;
//         private Long revision;
//         private Boolean deleted;
//
//         public String getId() {
//             return id;
//         }
//
//         public void setId(String id) {
//             this.id = id;
//         }
//
//         public Long getApiId() {
//             return apiId;
//         }
//
//         public void setApiId(Long apiId) {
//             this.apiId = apiId;
//         }
//
//         public String getMethod() {
//             return method;
//         }
//
//         public void setMethod(String method) {
//             this.method = method;
//         }
//
//         public String getUri() {
//             return uri;
//         }
//
//         public void setUri(String uri) {
//             this.uri = uri;
//         }
//
//         public String getService() {
//             return service;
//         }
//
//         public void setService(String service) {
//             this.service = service;
//         }
//
//         public String getContent() {
//             return content;
//         }
//
//         public void setContent(String content) {
//             this.content = content;
//         }
//
//         public String getCreatedDate() {
//             return createdDate;
//         }
//
//         public void setCreatedDate(String createdDate) {
//             this.createdDate = createdDate;
//         }
//
//         public String getModifiedDate() {
//             return modifiedDate;
//         }
//
//         public void setModifiedDate(String modifiedDate) {
//             this.modifiedDate = modifiedDate;
//         }
//
//         public Long getRevision() {
//             return revision;
//         }
//
//         public void setRevision(Long revision) {
//             this.revision = revision;
//         }
//
//         public Boolean getDeleted() {
//             return deleted;
//         }
//
//         public void setDeleted(Boolean deleted) {
//             this.deleted = deleted;
//         }
//
//         @Override
//         public String toString() {
//             return "ApiInfoDTO{" + "id='" + id + '\'' + ", apiId=" + apiId + ", method='" + method + '\'' + ", uri='"
//                 + uri + '\'' + ", service='" + service + '\'' + ", content='" + content + '\'' + ", createdDate='"
//                 + createdDate + '\'' + ", modifiedDate='" + modifiedDate + '\'' + ", revision=" + revision
//                 + ", deleted=" + deleted + '}';
//         }
//     }
//
//     public void validateApiContents() {
//         List<HandlerMethod> handlerMethods = apiInfoScanners.stream().map(ApiInfoScanner::handlerMethods)
//             .flatMap(Collection::stream).collect(Collectors.toList());
//         Set<String> contents = new LinkedHashSet<>();
//         Set<String> signatures = new LinkedHashSet<>();
//         Set<String> annotations = new LinkedHashSet<>();
//         Set<String> typeAndNames = new LinkedHashSet<>();
//         for (HandlerMethod handlerMethod : handlerMethods) {
//             try {
//                 String content = ApiParserV2.serialize(handlerMethod);
//                 ApiParserV2.HandlerMethodContentDTO apiContent = ApiParserV2.parse(content);
//                 if (validateOutput) {
//                     // contents.add(content); // 防止太大了
//                     signatures.add(apiContent.getSignature());
//                     for (ApiParserV2.ClassContentDTO parameter : apiContent.getParameters()) {
//                         annotations.add(parameter.getAnnotations());
//                         typeAndNames.add(parameter.getType() + " " + parameter.getName());
//                         List<ApiParserV2.ClassContentDTO> children = parameter.getChildren();
//                         while (!children.isEmpty()) {
//                             ApiParserV2.ClassContentDTO field = children.remove(0);
//                             annotations.add(field.getAnnotations());
//                             typeAndNames.add(field.getType() + " " + field.getName());
//                             children.addAll(0, field.getChildren());
//                         }
//                     }
//                 }
//             } catch (Throwable e) {
//                 LOG.error("Parse api infos failed, method: {}", handlerMethod, e);
//             }
//         }
//         if (validateOutput) {
//             StringBuilder sb = new StringBuilder();
//             // sb.append("===== contents =====").append("\n");
//             // for (String content : contents) {
//             // sb.append(content.replace("\n", "")).append("\n");
//             // }
//             sb.append("===== signatures =====").append("\n");
//             for (String signature : signatures) {
//                 sb.append(signature).append("\n");
//             }
//             sb.append("===== annotations =====").append("\n");
//             for (String annotation : annotations) {
//                 sb.append(annotation.replace("\n", "")).append("\n");
//             }
//             sb.append("===== typeAndNames =====").append("\n");
//             for (String typeAndName : typeAndNames) {
//                 sb.append(typeAndName).append("\n");
//             }
//             LOG.info("Api content validate results: \n{}", sb);
//         }
//     }
//
//     public void apiChangeDetect() {
//         List<ApiInfo> apiInfos = scanApiInfos();
//         compareChange(apiInfos);
//     }
//
//     public interface ApiInfoScanner {
//         List<ApiInfo> scan();
//
//         List<HandlerMethod> handlerMethods(); // for validate
//     }
//
//     // @Component
//     public static class WebMvcApiInfoScanner implements ApiInfoScanner {
//
//         private static final Logger LOG = LoggerFactory.getLogger(WebMvcApiInfoScanner.class);
//
//         @Value("${spring.application.name}")
//         private String appName;
//
//         @Autowired(required = false)
//         private List<RequestMappingHandlerMapping> requestMappingHandlerMappings = new ArrayList<>();
//
//         @Override
//         public List<ApiInfo> scan() {
//             List<ApiInfo> apiInfos = new ArrayList<>();
//             for (RequestMappingHandlerMapping mapping : requestMappingHandlerMappings) {
//                 try {
//                     Map<RequestMappingInfo, HandlerMethod> handlerMethods = new HashMap<>(mapping.getHandlerMethods());
//
//                     List<ApiInfo> mappingApiInfos = new ArrayList<>();
//                     for (Map.Entry<RequestMappingInfo, HandlerMethod> entry : handlerMethods.entrySet()) {
//                         RequestMappingInfo mappingInfo = entry.getKey();
//                         HandlerMethod handlerMethod = entry.getValue();
//                         if (needSkip(mappingInfo, handlerMethod)) {
//                             continue;
//                         }
//                         ApiInfo apiInfo = toApiInfo(mappingInfo, handlerMethod);
//                         mappingApiInfos.add(apiInfo);
//                     }
//                     apiInfos.addAll(mappingApiInfos);
//                 } catch (Exception e) {
//                     LOG.error("Scan api infos failed, mapping: {}", mapping.getClass().getName(), e);
//                 }
//             }
//             return apiInfos;
//         }
//
//         @Override
//         public List<HandlerMethod> handlerMethods() {
//             return requestMappingHandlerMappings.stream().map(m -> m.getHandlerMethods().values())
//                 .flatMap(Collection::stream).collect(Collectors.toList());
//         }
//
//         private boolean needSkip(RequestMappingInfo mappingInfo, HandlerMethod handlerMethod) {
//             return ApiChangeDetector.needSkip(handlerMethod);
//         }
//
//         private static Method RequestMappingInfo_getPatternValues_Method = null;
//
//         static {
//             try {
//                 RequestMappingInfo_getPatternValues_Method = RequestMappingInfo.class.getMethod("getPatternValues");
//             } catch (NoSuchMethodException ignored) {
//             }
//         }
//
//         private ApiInfo toApiInfo(RequestMappingInfo mappingInfo, HandlerMethod handlerMethod) {
//             Date date = new Date();
//             String id = md5(mappingInfo.toString());
//             long apiId = getApiId(handlerMethod);
//             Set<RequestMethod> methods = mappingInfo.getMethodsCondition().getMethods();
//             String method = methods.isEmpty() ? RequestMethod.GET.name() : methods.iterator().next().name();
//             Set<String> patterns = new LinkedHashSet<>();
//             try {
//                 if (RequestMappingInfo_getPatternValues_Method != null) {
//                     Set<String> uris = (Set<String>)RequestMappingInfo_getPatternValues_Method.invoke(mappingInfo);
//                     patterns.addAll(uris);
//                 }
//             } catch (Exception e) {
//                 // throw new RuntimeException(e);
//             }
//             try {
//                 PatternsRequestCondition patternsCondition = mappingInfo.getPatternsCondition();
//                 if (patternsCondition != null) {
//                     patterns.addAll(patternsCondition.getPatterns());
//                 }
//             } catch (Exception e) {
//                 // throw new RuntimeException(e);
//             }
//             String uri = patterns.isEmpty() ? "/" : patterns.iterator().next();
//             String content = md5(ApiParserV2.serialize(handlerMethod));
//             return new ApiInfo(id, apiId, method, uri, appName, content, date, date, 1L, false);
//         }
//     }
//
//     // @Component
//     public static class WebFluxApiInfoScanner implements ApiChangeDetector.ApiInfoScanner {
//
//         private static final Logger LOG = LoggerFactory.getLogger(WebFluxApiInfoScanner.class);
//
//         @Value("${spring.application.name}")
//         private String appName;
//
//         @Autowired(required = false)
//         private List<
//             org.springframework.web.reactive.result.method.annotation.RequestMappingHandlerMapping> requestMappingHandlerMappings =
//                 new ArrayList<>();
//
//         @Override
//         public List<ApiChangeDetector.ApiInfo> scan() {
//             List<ApiChangeDetector.ApiInfo> apiInfos = new ArrayList<>();
//             for (org.springframework.web.reactive.result.method.annotation.RequestMappingHandlerMapping mapping : requestMappingHandlerMappings) {
//                 try {
//                     Map<org.springframework.web.reactive.result.method.RequestMappingInfo,
//                         HandlerMethod> handlerMethods = new HashMap<>(mapping.getHandlerMethods());
//
//                     List<ApiChangeDetector.ApiInfo> mappingApiInfos = new ArrayList<>();
//                     for (Map.Entry<org.springframework.web.reactive.result.method.RequestMappingInfo,
//                         HandlerMethod> entry : handlerMethods.entrySet()) {
//                         org.springframework.web.reactive.result.method.RequestMappingInfo mappingInfo = entry.getKey();
//                         HandlerMethod handlerMethod = entry.getValue();
//                         if (needSkip(mappingInfo, handlerMethod)) {
//                             continue;
//                         }
//                         ApiChangeDetector.ApiInfo apiInfo = toApiInfo(mappingInfo, handlerMethod);
//                         mappingApiInfos.add(apiInfo);
//                     }
//                     apiInfos.addAll(mappingApiInfos);
//                 } catch (Exception e) {
//                     LOG.error("Scan api infos failed, mapping: {}", mapping.getClass().getName(), e);
//                 }
//             }
//             return apiInfos;
//         }
//
//         @Override
//         public List<HandlerMethod> handlerMethods() {
//             return requestMappingHandlerMappings.stream().map(m -> m.getHandlerMethods().values())
//                 .flatMap(Collection::stream).collect(Collectors.toList());
//         }
//
//         private boolean needSkip(org.springframework.web.reactive.result.method.RequestMappingInfo mappingInfo,
//             HandlerMethod handlerMethod) {
//             return ApiChangeDetector.needSkip(handlerMethod);
//         }
//
//         private ApiChangeDetector.ApiInfo toApiInfo(
//             org.springframework.web.reactive.result.method.RequestMappingInfo mappingInfo,
//             HandlerMethod handlerMethod) {
//             Date date = new Date();
//             String id = md5(mappingInfo.toString());
//             long apiId = getApiId(handlerMethod);
//             Set<RequestMethod> methods = mappingInfo.getMethodsCondition().getMethods();
//             String method = methods.isEmpty() ? RequestMethod.GET.name() : methods.iterator().next().name();
//             Set<String> patterns = new LinkedHashSet<>();
//             try {
//                 org.springframework.web.reactive.result.condition.PatternsRequestCondition patternsCondition =
//                     mappingInfo.getPatternsCondition();
//                 if (patternsCondition != null) {
//                     patterns.addAll(patternsCondition.getPatterns().stream().map(PathPattern::toString)
//                         .collect(Collectors.toList()));
//                 }
//             } catch (Exception e) {
//                 // throw new RuntimeException(e);
//             }
//             String uri = patterns.isEmpty() ? "/" : patterns.iterator().next();
//             String content = md5(ApiChangeDetector.ApiParserV2.serialize(handlerMethod));
//             return new ApiChangeDetector.ApiInfo(id, apiId, method, uri, appName, content, date, date, 1L, false);
//         }
//     }
//
//     @Autowired(required = false)
//     private List<ApiInfoScanner> apiInfoScanners = new ArrayList<>();
//
//     public List<ApiInfo> scanApiInfos() {
//         Set<ApiInfo> apiInfos = new HashSet<>();
//         for (ApiInfoScanner scanner : apiInfoScanners) {
//             try {
//                 apiInfos.addAll(scanner.scan());
//             } catch (Exception e) {
//                 LOG.error("Scan api infos failed, scanner: {}", scanner.getClass().getName(), e);
//             }
//         }
//
//         return new ArrayList<>(apiInfos);
//     }
//
//     private void compareChange(List<ApiInfo> apiInfos) {
//
//         Transaction.start(dataSource);
//
//         try {
//             List<ApiInfo> list = repository.list(appName);
//             Map<String, ApiInfo> apiMap = list.stream().collect(Collectors.toMap(this::getKey, Function.identity()));
//             // insert/update
//             List<ApiInfo> errors = new ArrayList<>(apiInfos);
//             int retryTime = 3;
//             do {
//                 List<ApiInfo> tempApiInfos = new ArrayList<>(errors);
//                 // 重试情况需要重新查询数据
//                 if (retryTime != 3) {
//                     apiMap =
//                         repository.list(appName).stream().collect(Collectors.toMap(this::getKey, Function.identity()));
//                 }
//                 errors = new ArrayList<>();
//                 for (ApiInfo apiInfo : tempApiInfos) {
//                     ApiInfo oldApiInfo = apiMap.get(getKey(apiInfo));
//                     if (oldApiInfo == null || oldApiInfo.getDeleted()
//                         || !oldApiInfo.getContent().equals(apiInfo.getContent())) {
//                         if (oldApiInfo != null) {
//                             apiInfo.setRevision(oldApiInfo.getRevision());
//                         }
//                         try {
//                             repository.save(apiInfo);
//                         } catch (Exception e) {
//                             errors.add(apiInfo);
//                         }
//                     }
//                 }
//                 retryTime--;
//             } while (!errors.isEmpty() && retryTime >= 0);
//
//             // deleted
//             list.removeAll(apiInfos);
//             int deleteRetryTime = 3;
//
//             List<ApiInfo> deleteErrors = new ArrayList<>(list);
//             do {
//                 List<ApiInfo> tempApiInfos = new ArrayList<>(deleteErrors);
//                 // 重试情况需要重新查询数据
//                 if (deleteRetryTime != 3) {
//                     tempApiInfos =
//                         repository.list(deleteErrors.stream().map(ApiInfo::getId).collect(Collectors.toList()));
//                 }
//                 deleteErrors = new ArrayList<>();
//                 for (ApiInfo apiInfo : tempApiInfos) {
//                     try {
//                         repository.delete(apiInfo);
//                     } catch (Exception e) {
//                         deleteErrors.add(apiInfo);
//                     }
//                 }
//                 deleteRetryTime--;
//             } while (!deleteErrors.isEmpty() && deleteRetryTime >= 0);
//
//             if (!errors.isEmpty()) {
//                 LOG.warn("Compare api info error data[newest/changed]: " + errors);
//             }
//             if (!deleteErrors.isEmpty()) {
//                 LOG.warn("Compare api info error data[deleted]: " + deleteErrors);
//             }
//
//             Transaction.commit();
//         } catch (Exception e) {
//             Transaction.rollback();
//             LOG.error("Compare api info failed", e);
//         } finally {
//             Transaction.close();
//         }
//
//         LOG.info("Api change detection finished.");
//     }
//
//     private String getKey(ApiInfo apiInfo) {
//         return apiInfo.getId() + ":" + apiInfo.getService();
//     }
//
//     private static long getApiId(HandlerMethod handlerMethod) {
//         long apiId = 0;
//         try {
//             Class klass = ClassUtils.forName("io.github.hyfsy.common.aspect.ApiExceptionHandler", null);
//             Object methodAnnotation = handlerMethod.getMethodAnnotation(klass);
//             if (methodAnnotation != null) {
//                 Method method = ReflectionUtils.findMethod(klass, "apiId");
//                 apiId = (int)ReflectionUtils.invokeMethod(method, methodAnnotation);
//             }
//         } catch (Throwable t) {
//         }
//         if (apiId == 0) {
//             try {
//                 Class klass = ClassUtils.forName("io.github.hyfsy.frame.api.ApiExceptionHandler", null);
//                 Object methodAnnotation = handlerMethod.getMethodAnnotation(klass);
//                 if (methodAnnotation != null) {
//                     Method method = ReflectionUtils.findMethod(klass, "apiId");
//                     apiId = (int)ReflectionUtils.invokeMethod(method, methodAnnotation);
//                 }
//             } catch (Throwable t) {
//             }
//         }
//         return apiId;
//     }
//
//     private static String md5(String content) {
//         MessageDigest digest;
//         try {
//             digest = MessageDigest.getInstance("MD5");
//         } catch (final NoSuchAlgorithmException e) {
//             throw new IllegalArgumentException(e);
//         }
//
//         byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
//         digest.update(bytes, 0, bytes.length);
//         byte[] data = digest.digest();
//
//         // encodeHexString
//         final int l = data.length;
//         final char[] out = new char[l << 1];
//         char[] DIGITS_LOWER = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f'};
//         for (int i = 0, j = 0; i < l; i++) {
//             out[j++] = DIGITS_LOWER[(0xF0 & data[i]) >>> 4];
//             out[j++] = DIGITS_LOWER[0x0F & data[i]];
//         }
//         return new String(out);
//     }
//
//     private static boolean needSkip(HandlerMethod handlerMethod) {
//         String name = handlerMethod.getMethod().getDeclaringClass().getName();
//         if (name.contains(ApiChangeDetectionApi.class.getSimpleName())) {
//             return true;
//         }
//         if (supportAllApi) {
//             return false;
//         }
//         if (name.startsWith("io.github.hyfsy.frame")) {
//             return true;
//         }
//         if (name.startsWith("io.github.hyfsy.common")) {
//             return true;
//         }
//         if (name.startsWith("com.custom")) {
//             return false;
//         }
//         // if (name.startsWith("org.springframework")) {
//         // return true;
//         // }
//         return true;
//     }
//
//     public static class ApiInfo {
//
//         private String id;
//         private Long apiId;
//         private String method;
//         private String uri;
//         private String service;
//         private String content;
//
//         private Date createdDate;
//         private Date modifiedDate;
//         private Long revision;
//         private Boolean deleted;
//
//         public ApiInfo(String id, Long apiId, String method, String uri, String service, String content,
//             Date createdDate, Date modifiedDate, Long revision, Boolean deleted) {
//             this.id = id;
//             this.apiId = apiId;
//             this.method = method;
//             this.uri = uri;
//             this.service = service;
//             this.content = content;
//             this.createdDate = createdDate;
//             this.modifiedDate = modifiedDate;
//             this.revision = revision;
//             this.deleted = deleted;
//         }
//
//         public String getId() {
//             return id;
//         }
//
//         public void setId(String id) {
//             this.id = id;
//         }
//
//         public Long getApiId() {
//             return apiId;
//         }
//
//         public void setApiId(Long apiId) {
//             this.apiId = apiId;
//         }
//
//         public String getMethod() {
//             return method;
//         }
//
//         public void setMethod(String method) {
//             this.method = method;
//         }
//
//         public String getUri() {
//             return uri;
//         }
//
//         public void setUri(String uri) {
//             this.uri = uri;
//         }
//
//         public String getService() {
//             return service;
//         }
//
//         public void setService(String service) {
//             this.service = service;
//         }
//
//         public String getContent() {
//             return content;
//         }
//
//         public void setContent(String content) {
//             this.content = content;
//         }
//
//         public Date getCreatedDate() {
//             return createdDate;
//         }
//
//         public void setCreatedDate(Date createdDate) {
//             this.createdDate = createdDate;
//         }
//
//         public Date getModifiedDate() {
//             return modifiedDate;
//         }
//
//         public void setModifiedDate(Date modifiedDate) {
//             this.modifiedDate = modifiedDate;
//         }
//
//         public Long getRevision() {
//             return revision;
//         }
//
//         public void setRevision(Long revision) {
//             this.revision = revision;
//         }
//
//         public Boolean getDeleted() {
//             return deleted;
//         }
//
//         public void setDeleted(Boolean deleted) {
//             this.deleted = deleted;
//         }
//
//         public ApiInfo copy() {
//             return new ApiInfo(id, apiId, method, uri, service, content, createdDate, modifiedDate, revision, deleted);
//         }
//
//         @Override
//         public boolean equals(Object o) {
//             if (this == o)
//                 return true;
//             if (o == null || getClass() != o.getClass())
//                 return false;
//             ApiInfo apiInfo = (ApiInfo)o;
//             return Objects.equals(id, apiInfo.id);
//         }
//
//         @Override
//         public int hashCode() {
//             return Objects.hash(id);
//         }
//
//         @Override
//         public String toString() {
//             return "ApiInfo{" + "id='" + id + '\'' + ", apiId=" + apiId + ", method='" + method + '\'' + ", uri='" + uri
//                 + '\'' + ", service='" + service + '\'' + ", content='" + content + '\'' + ", createdDate="
//                 + createdDate + ", modifiedDate=" + modifiedDate + ", revision=" + revision + ", deleted=" + deleted
//                 + '}';
//         }
//     }
//
//     public interface ApiRepository {
//         @Deprecated
//         List<ApiInfo> list();
//
//         List<ApiInfo> list(String service);
//
//         List<ApiInfo> list(Date modifiedDate);
//
//         List<ApiInfo> list(List<String> ids);
//
//         void save(ApiInfo apiInfo);
//
//         void delete(ApiInfo apiInfo);
//     }
//
//     // @Component
//     public static class DbApiRepository implements ApiRepository {
//
//         private static final String TABLE_NAME = "t_api_change_detection";
//
//         @Override
//         public List<ApiInfo> list() {
//             try {
//                 return Transaction.get().executeQuery("select * from " + TABLE_NAME + " where c_deleted = ?",
//                     ApiInfo.class, false);
//             } catch (SQLException e) {
//                 handleException(e);
//                 return new ArrayList<>();
//             }
//         }
//
//         @Override
//         public List<ApiInfo> list(String service) {
//             try {
//                 return Transaction.get().executeQuery(
//                     "select * from " + TABLE_NAME + " where c_service = ? and c_deleted = ?", ApiInfo.class, service,
//                     false);
//             } catch (SQLException e) {
//                 handleException(e);
//                 return new ArrayList<>();
//             }
//         }
//
//         @Override
//         public List<ApiInfo> list(Date modifiedDate) {
//             try {
//                 return Transaction.get().executeQuery(
//                     "select * from " + TABLE_NAME + " where c_modified_date >= ? and c_deleted = ?", ApiInfo.class,
//                     modifiedDate, false);
//             } catch (SQLException e) {
//                 handleException(e);
//                 return new ArrayList<>();
//             }
//         }
//
//         @Override
//         public List<ApiInfo> list(List<String> ids) {
//             try {
//                 Object[] params = new Object[ids.size() + 1];
//                 System.arraycopy(ids.toArray(), 0, params, 0, ids.size());
//                 params[params.length - 1] = false;
//                 String query = ids.stream().map(i -> "?").collect(Collectors.joining(","));
//                 return Transaction.get().executeQuery(
//                     "select * from " + TABLE_NAME + " where c_id in (" + query + ") and c_deleted = ?", ApiInfo.class,
//                     params);
//             } catch (SQLException e) {
//                 handleException(e);
//                 return new ArrayList<>();
//             }
//         }
//
//         @Override
//         public void save(ApiInfo apiInfo) {
//             try {
//                 add(apiInfo);
//             } catch (Exception e) {
//                 // 删除数据存在的情况
//                 update(apiInfo);
//             }
//         }
//
//         @Override
//         public void delete(ApiInfo apiInfo) {
//             try {
//                 Transaction.get().execute("update " + TABLE_NAME
//                     + " set c_modified_date = ?, c_deleted = ?, c_revision = 1 where c_id = ? and c_service = ? and c_revision = ?",
//                     new Date(), true, apiInfo.getId(), apiInfo.getService(), apiInfo.getRevision());
//             } catch (SQLException e) {
//                 handleException(e);
//             }
//         }
//
//         public ApiInfo get(String id, String service) {
//             try {
//                 List<ApiInfo> apiInfos = Transaction.get().executeQuery(
//                     "select * from " + TABLE_NAME + " where c_id = ? and c_service = ? and c_deleted = ?",
//                     ApiInfo.class, id, service, false);
//                 return apiInfos.isEmpty() ? null : apiInfos.get(0);
//             } catch (SQLException e) {
//                 handleException(e);
//                 return null;
//             }
//         }
//
//         public void add(ApiInfo apiInfo) {
//
//             Date date = new Date();
//
//             try {
//                 Transaction.get().execute("insert into " + TABLE_NAME
//                     + " (c_id, c_api_id, c_method, c_uri, c_service, c_content, c_created_date, c_modified_date, c_revision, c_deleted) values (?,?,?,?,?,?,?,?,?,?)",
//                     apiInfo.getId(), apiInfo.getApiId(), apiInfo.getMethod(), apiInfo.getUri(), apiInfo.getService(),
//                     apiInfo.getContent(), date, date, 1L, false);
//             } catch (SQLException e) {
//                 handleException(e);
//             }
//
//         }
//
//         public void update(ApiInfo apiInfo) {
//             try {
//                 Transaction.get().execute("update " + TABLE_NAME
//                     + " set c_api_id=?, c_method=?, c_uri=?, c_service=?, c_content=?, c_modified_date=?, c_deleted=?, c_revision = c_revision + 1 where c_id = ? and c_service = ? and c_revision = ?",
//                     apiInfo.getApiId(), apiInfo.getMethod(), apiInfo.getUri(), apiInfo.getService(),
//                     apiInfo.getContent(), new Date(), false, apiInfo.getId(), apiInfo.getService(),
//                     apiInfo.getRevision());
//             } catch (SQLException e) {
//                 handleException(e);
//             }
//         }
//
//         private void handleException(Exception e) {
//             if (e instanceof SQLException) {
//                 // Table 'xxx' doesn't exist
//                 if (e.getMessage().contains(TABLE_NAME)) {
//                     return; // 忽略错误，无任何操作
//                 }
//             }
//             throw new RuntimeException(e);
//         }
//     }
//
//     public static class DumbApiRepository implements ApiRepository {
//
//         @Override
//         public List<ApiInfo> list() {
//             return new ArrayList<>();
//         }
//
//         @Override
//         public List<ApiInfo> list(String service) {
//             return new ArrayList<>();
//         }
//
//         @Override
//         public List<ApiInfo> list(Date modifiedDate) {
//             return new ArrayList<>();
//         }
//
//         @Override
//         public List<ApiInfo> list(List<String> ids) {
//             return new ArrayList<>();
//         }
//
//         @Override
//         public void save(ApiInfo apiInfo) {
//
//         }
//
//         @Override
//         public void delete(ApiInfo apiInfo) {
//
//         }
//     }
//
//     @Deprecated
//     public static class MemoryApiRepository implements ApiRepository {
//
//         private final Map<String, ApiInfo> apiInfoMap = new ConcurrentHashMap<>();
//
//         @Override
//         public void save(ApiInfo apiInfo) {
//             ApiInfo oldApiInfo = get(apiInfo.getId(), apiInfo.getService());
//             if (oldApiInfo == null) {
//                 add(apiInfo);
//             } else {
//                 update(apiInfo);
//             }
//         }
//
//         public void add(String info) {
//             ApiInfo apiInfo = JSON.parseObject(info, ApiInfo.class);
//             add(apiInfo);
//         }
//
//         @Override
//         public List<ApiInfo> list() {
//             return apiInfoMap.values().stream().filter(a -> !a.getDeleted()).collect(Collectors.toList());
//         }
//
//         @Override
//         public List<ApiInfo> list(String service) {
//             return apiInfoMap.values().stream().filter(a -> a.getService().equals(service)).filter(a -> !a.getDeleted())
//                 .collect(Collectors.toList());
//         }
//
//         @Override
//         public List<ApiInfo> list(Date modifiedDate) {
//             return apiInfoMap.values().stream().filter(a -> a.getModifiedDate().compareTo(modifiedDate) >= 0)
//                 .filter(a -> !a.getDeleted()).collect(Collectors.toList());
//         }
//
//         @Override
//         public List<ApiInfo> list(List<String> ids) {
//             return ids.stream().map(apiInfoMap::get).filter(Objects::nonNull).filter(a -> !a.getDeleted())
//                 .collect(Collectors.toList());
//         }
//
//         public ApiInfo get(String id, String service) {
//             ApiInfo apiInfo = apiInfoMap.get(getKey(id, service));
//             if (apiInfo == null) {
//                 return null;
//             }
//             if (apiInfo.getDeleted()) {
//                 return null;
//             }
//             return apiInfo.copy();
//         }
//
//         public void add(ApiInfo apiInfo) {
//             synchronized (apiInfo.getId()) {
//                 ApiInfo oldApiInfo = get(apiInfo.getId(), apiInfo.getService());
//                 if (oldApiInfo != null) {
//                     delete(oldApiInfo);
//                     // return;
//                 }
//                 Date date = new Date();
//                 apiInfo.setCreatedDate(date);
//                 apiInfo.setModifiedDate(date);
//                 apiInfo.setRevision(1L);
//                 apiInfo.setDeleted(false);
//                 apiInfoMap.put(getKey(apiInfo), apiInfo);
//             }
//         }
//
//         public void update(ApiInfo apiInfo) {
//             synchronized (apiInfo.getId()) {
//                 ApiInfo oldApiInfo = get(apiInfo.getId(), apiInfo.getService());
//                 if (oldApiInfo != null) {
//                     if (!Objects.equals(apiInfo.getRevision(), oldApiInfo.getRevision())) {
//                         throw new RuntimeException("data changed");
//                     }
//                     apiInfo.setModifiedDate(new Date());
//                     apiInfo.setRevision(apiInfo.getRevision() + 1);
//                     apiInfo.setDeleted(false);
//                     apiInfoMap.put(getKey(apiInfo), apiInfo);
//                 }
//             }
//         }
//
//         @Override
//         public void delete(ApiInfo apiInfo) {
//             synchronized (apiInfo.getId()) {
//                 ApiInfo oldApiInfo = get(apiInfo.getId(), apiInfo.getService());
//                 if (oldApiInfo != null) {
//                     if (!Objects.equals(apiInfo.getRevision(), oldApiInfo.getRevision())) {
//                         throw new RuntimeException("data changed");
//                     }
//                     apiInfo.setModifiedDate(new Date());
//                     apiInfo.setRevision(apiInfo.getRevision() + 1);
//                     apiInfo.setDeleted(true);
//                 }
//             }
//         }
//
//         private String getKey(ApiInfo apiInfo) {
//             return getKey(apiInfo.getId(), apiInfo.getService());
//         }
//
//         private String getKey(String id, String service) {
//             return id + ":" + service;
//         }
//     }
//
//     private static class Transaction {
//         private Connection connection;
//
//         private static ThreadLocal<Transaction> threadLocal = new ThreadLocal<>();
//
//         public static Transaction get() {
//             return threadLocal.get();
//         }
//
//         // 不支持嵌套
//         public static Transaction start(DataSource dataSource) {
//             if (dataSource == null) {
//                 return null;
//             }
//             Transaction transaction = new Transaction(dataSource);
//             threadLocal.set(transaction);
//             return transaction;
//         }
//
//         public static void commit() {
//             Transaction transaction = threadLocal.get();
//             if (transaction != null) {
//                 try {
//                     transaction.commit0();
//                 } catch (SQLException e) {
//                     throw new RuntimeException(e);
//                 }
//             }
//         }
//
//         public static void rollback() {
//             Transaction transaction = threadLocal.get();
//             if (transaction != null) {
//                 try {
//                     transaction.rollback0();
//                 } catch (SQLException e) {
//                     throw new RuntimeException(e);
//                 }
//             }
//         }
//
//         public static void close() {
//             Transaction transaction = threadLocal.get();
//             if (transaction != null) {
//                 threadLocal.remove();
//                 try {
//                     transaction.close0();
//                 } catch (SQLException e) {
//                     // throw new RuntimeException(e);
//                 }
//             }
//         }
//
//         public Transaction(DataSource dataSource) {
//             try {
//                 this.connection = dataSource.getConnection();
//                 this.connection.setAutoCommit(false);
//             } catch (SQLException e) {
//                 throw new RuntimeException(e);
//             }
//         }
//
//         public <T> List<T> executeQueryWithLock(String sql, Class<T> klass, Object... params) throws SQLException {
//             return executeQuery(sql + " for update", klass, params);
//         }
//
//         public <T> List<T> executeQuery(String sql, Class<T> klass, Object... params) throws SQLException {
//             try (PreparedStatement ps = connection.prepareStatement(sql)) {
//                 int i = 0;
//                 for (Object param : params) {
//                     ps.setObject(++i, param);
//                 }
//                 List<T> list = new ArrayList<>();
//                 try (ResultSet rs = ps.executeQuery()) {
//                     while (rs.next()) {
//                         // 默认取有参构造
//                         Constructor<?> constructor = klass.getConstructors()[0];
//                         int parameterCount = constructor.getParameterCount();
//                         Object[] args = new Object[parameterCount];
//                         for (int j = 0; j < parameterCount; j++) {
//                             Class<?> parameterType = constructor.getParameterTypes()[j];
//                             if (parameterType == Boolean.class) {
//                                 parameterType = Boolean.TYPE; // shardingsphere-jdbc 不支持兼容
//                             }
//                             else if (parameterType == Date.class) {
//                                 parameterType = java.sql.Timestamp.class;
//                             }
//                             args[j] = rs.getObject(j + 1, parameterType);
//                             if (parameterType == Date.class) {
//                                 args[j] = new Date(((Timestamp)args[j]).getTime());
//                             }
//                         }
//                         T o = (T)constructor.newInstance(args);
//                         list.add(o);
//                     }
//                 }
//                 return list;
//             } catch (SQLException e) {
//                 throw e;
//             } catch (Exception e) {
//                 throw new RuntimeException("Create database object failed", e);
//             }
//         }
//
//         public int execute(String sql, Object... params) throws SQLException {
//             // id, apiId, method, uri, service, content, createdDate, modifiedDate, revision, deleted
//             try (PreparedStatement ps = connection.prepareStatement(sql)) {
//                 int i = 0;
//                 for (Object param : params) {
//                     if (param instanceof Date) {
//                         param = new Timestamp(((Date) param).getTime());
//                     }
//                     ps.setObject(++i, param);
//                 }
//                 int i1 = ps.executeUpdate();
//                 if (i1 <= 0) {
//                     throw new IllegalStateException("execute failed, changed 0 row");
//                 }
//                 return i1;
//             }
//         }
//
//         private void commit0() throws SQLException {
//             connection.commit();
//         }
//
//         private void rollback0() throws SQLException {
//             connection.rollback();
//         }
//
//         private void close0() throws SQLException {
//             connection.close();
//         }
//     }
//
//     public static class ApiParserV2 {
//
//         public static String serialize(HandlerMethod handlerMethod) {
//             HandlerMethodContent handlerMethodContent = new HandlerMethodContent(handlerMethod);
//             String content = handlerMethodContent.toString();
//             return content;
//         }
//
//         public static HandlerMethodContentDTO parse(String content) {
//             HandlerMethodContentDTO contentDTO = JSON.parseObject(content, HandlerMethodContentDTO.class);
//             return contentDTO;
//         }
//
//         private static ClassContent parseMethodParameter(MethodParameter methodParameter) {
//             methodParameter.initParameterNameDiscovery(new DefaultParameterNameDiscoverer());
//             ClassContent classContent = new ClassContent(methodParameter.getParameterAnnotations(),
//                 methodParameter.getGenericParameterType(), methodParameter.getParameterName());
//             parseNestedType(classContent, methodParameter.getGenericParameterType());
//             return classContent;
//         }
//
//         private static void parseNestedType(ClassContent parent, Type parameterType) {
//             parseNestedType(parent, parameterType, new HashSet<>());
//         }
//
//         private static void parseNestedType(ClassContent parent, Type parameterType, Set<String> referenceTypes) {
//             if (parameterType == null) {
//                 return;
//             }
//             // TODO String.valueOf(typeVariable.getGenericDeclaration()) + "_" + typeVariable.getTypeName() /* B or K */;
//             if (!referenceTypes.add(parameterType.getTypeName())) {
//                 ClassContent classContent = new ClassContent(parameterType, "$recursiveType");
//                 parent.children.add(classContent);
//                 return;
//             }
//             if (parameterType instanceof Class) {
//                 Class<?> type = (Class<?>)parameterType;
//
//                 if (type.isArray()) {
//                     Class<?> componentType = type.getComponentType();
//                     ClassContent classContent = new ClassContent(componentType, "$componentType");
//                     parent.children.add(classContent);
//                     parseNestedType(classContent, componentType, referenceTypes);
//                     return;
//                 }
//
//                 while (type != null /* annotation */ && type != Object.class) {
//
//                     String className = type.getName();
//                     boolean ignoreCheckField = false;
//                     ignoreCheckField |= className.startsWith("java.") || className.startsWith("javax.");
//                     ignoreCheckField |= className.startsWith("org.springframework."); // 基于此框架，框架相关对象也需要过滤
//                     ignoreCheckField |= type.isPrimitive();
//                     ignoreCheckField |= type.isInterface();
//                     ignoreCheckField |= type.isSynthetic();
//                     ignoreCheckField |= type == Enum.class;
//
//                     if (ignoreCheckField) {
//                         break;
//                     }
//
//                     Field[] declaredFields = type.getDeclaredFields();
//                     for (Field declaredField : declaredFields) {
//                         if (declaredField.isSynthetic()) {
//                             continue;
//                         }
//                         // 静态枚举字段特殊处理
//                         if (Modifier.isStatic((declaredField.getModifiers())) && (!type.isEnum() || declaredField.getType() != type)) {
//                             continue;
//                         }
//                         Set<String> copiedReferenceTypes = new HashSet<>(referenceTypes); // 字段间隔离
//                         ClassContent classContent = new ClassContent(declaredField.getDeclaredAnnotations(),
//                                 declaredField.getGenericType(), declaredField.getName());
//                         parent.children.add(classContent);
//                         parseNestedType(classContent, declaredField.getGenericType(), copiedReferenceTypes);
//                     }
//                     type = type.getSuperclass(); // 接口因为只有静态字段，无需考虑
//                 }
//
//             } else if (parameterType instanceof ParameterizedType) {
//                 ParameterizedType type = (ParameterizedType)parameterType;
//
//                 // rawType
//                 Set<String> rawTypeCopiedReferenceTypes = new HashSet<>(referenceTypes); // 字段间隔离
//                 ClassContent rawTypeClassContent = new ClassContent(type.getRawType(), "$rawType");
//                 parent.children.add(rawTypeClassContent);
//                 parseNestedType(rawTypeClassContent, type.getRawType(), rawTypeCopiedReferenceTypes);
//
//                 // actualTypeArguments
//                 Type[] actualTypeArguments = type.getActualTypeArguments();
//                 int i = 0;
//                 for (Type actualTypeArgument : actualTypeArguments) {
//                     Set<String> copiedReferenceTypes = new HashSet<>(referenceTypes); // 字段间隔离
//                     ClassContent classContent = new ClassContent(actualTypeArgument, "$genericType");
//                     parent.children.add(classContent);
//                     parseNestedType(classContent, actualTypeArgument, copiedReferenceTypes);
//                     i++;
//                 }
//             } else if (parameterType instanceof GenericArrayType) {
//                 GenericArrayType type = (GenericArrayType)parameterType;
//                 Type genericComponentType = type.getGenericComponentType();
//                 ClassContent classContent = new ClassContent(genericComponentType, "$genericComponentType");
//                 parent.children.add(classContent);
//                 parseNestedType(classContent, genericComponentType, referenceTypes);
//             }
//             else if (parameterType instanceof TypeVariable) {
//                 TypeVariable<?> type = (TypeVariable<?>)parameterType;
//                 // Not declaring: bounds.length == 0 || bounds[0] == Object.class
//                 Type[] bounds = type.getBounds();
//                 for (Type bound : bounds) {
//                     Set<String> copiedReferenceTypes = new HashSet<>(referenceTypes); // 字段间隔离
//                     ClassContent classContent = new ClassContent(bound, "$bound"); // upperBound
//                     parent.children.add(classContent);
//                     parseNestedType(classContent, bound, copiedReferenceTypes);
//                 }
//             }
//             else if (parameterType instanceof WildcardType) {
//                 WildcardType type = (WildcardType)parameterType;
//                 // Not declaring: bounds.length == 0 || bounds[0] == Object.class
//                 Type[] upperBounds = type.getUpperBounds(); // extends
//                 for (Type upperBound : upperBounds) {
//                     Set<String> copiedReferenceTypes = new HashSet<>(referenceTypes); // 字段间隔离
//                     ClassContent classContent = new ClassContent(upperBound, "$upperBound");
//                     parent.children.add(classContent);
//                     parseNestedType(classContent, upperBound, copiedReferenceTypes);
//                 }
//                 // Not declaring: bounds.length == 0 || bounds[0] == Object.class
//                 Type[] lowerBounds = type.getLowerBounds(); // super
//                 for (Type lowerBound : lowerBounds) {
//                     Set<String> copiedReferenceTypes = new HashSet<>(referenceTypes); // 字段间隔离
//                     ClassContent classContent = new ClassContent(lowerBound, "$lowerBound");
//                     parent.children.add(classContent);
//                     parseNestedType(classContent, lowerBound, copiedReferenceTypes);
//                 }
//             }
//         }
//
//         private Type resolveBounds(Type[] bounds) {
//             if (bounds.length == 0 || bounds[0] == Object.class) {
//                 return null;
//             }
//             return bounds[0];
//         }
//
//         public static class HandlerMethodContentDTO {
//             public String signature;
//             public List<ClassContentDTO> parameters = new ArrayList<>();
//
//             public String getSignature() {
//                 return signature;
//             }
//
//             public void setSignature(String signature) {
//                 this.signature = signature;
//             }
//
//             public List<ClassContentDTO> getParameters() {
//                 return parameters;
//             }
//
//             public void setParameters(List<ClassContentDTO> parameters) {
//                 this.parameters = parameters;
//             }
//
//             @Override
//             public String toString() {
//                 return signature;
//             }
//         }
//
//         public static class ClassContentDTO {
//             public String annotations;
//             public String type;
//             public String name;
//             public List<ClassContentDTO> children = new ArrayList<>();
//
//             @Override
//             public String toString() {
//                 return annotations + "|" + type + "|" + name + "|" + children.size();
//             }
//
//             public String getAnnotations() {
//                 return annotations;
//             }
//
//             public void setAnnotations(String annotations) {
//                 this.annotations = annotations;
//             }
//
//             public String getType() {
//                 return type;
//             }
//
//             public void setType(String type) {
//                 this.type = type;
//             }
//
//             public String getName() {
//                 return name;
//             }
//
//             public void setName(String name) {
//                 this.name = name;
//             }
//
//             public List<ClassContentDTO> getChildren() {
//                 return children;
//             }
//
//             public void setChildren(List<ClassContentDTO> children) {
//                 this.children = children;
//             }
//         }
//
//         public static class HandlerMethodContent {
//             public final String signature;
//             public List<ClassContent> parameters = new ArrayList<>();
//
//             public HandlerMethodContent(HandlerMethod handlerMethod) {
//                 this.signature = handlerMethod.toString();
//
//                 for (MethodParameter methodParameter : handlerMethod.getMethodParameters()) {
//                     parameters.add(parseMethodParameter(methodParameter));
//                 }
//             }
//
//             @Override
//             public String toString() {
//                 StringBuilder sb = new StringBuilder();
//                 sb.append("{");
//                 sb.append("\"signature\":\"").append(escapeJson(signature)).append("\",");
//                 sb.append("\"parameters\":[");
//                 for (int i = 0; i < parameters.size(); i++) {
//                     ClassContent parameter = parameters.get(i);
//                     if (i > 0) {
//                         sb.append(",");
//                     }
//                     sb.append(parameter.toString());
//                 }
//                 sb.append("]");
//                 sb.append("}");
//                 return sb.toString();
//             }
//         }
//
//         public static class ClassContent {
//             public static final String[] GENERATED_NAMES = {"$recursiveType", "$componentType", "$rawType", "$genericType", "$genericComponentType", "$bound", "$upperBound", "$lowerBound"};
//             public static final Annotation[] EMPTY_ANNOTATIONS = new Annotation[0];
//             public Annotation[] annotations;
//             public Type type;
//             public String name;
//             public List<ClassContent> children = new ArrayList<>();
//
//             public ClassContent(Type type, String name) {
//                 this(EMPTY_ANNOTATIONS, type, name);
//             }
//
//             public ClassContent(Annotation[] annotations, Type type, String name) {
//                 this.annotations = annotations;
//                 this.type = type;
//                 this.name = name;
//             }
//
//             public static boolean isGeneratedName(String name) {
//                 for (String generatedName : GENERATED_NAMES) {
//                     if (name.startsWith(generatedName)) {
//                         return true;
//                     }
//                 }
//                 return false;
//             }
//
//             @Override
//             public String toString() {
//                 StringBuilder sb = new StringBuilder();
//                 sb.append("{");
//                 sb.append("\"annotations\":\"@").append(escapeJson(Arrays.toString(annotations))).append("\",");
//                 sb.append("\"type\":\"").append(escapeJson(type.getTypeName())).append("\",");
//                 sb.append("\"name\":\"").append(escapeJson(name)).append("\",");
//                 sb.append("\"children\":[");
//                 for (int i = 0; i < children.size(); i++) {
//                     ClassContent child = children.get(i);
//                     if (i > 0) {
//                         sb.append(",");
//                     }
//                     sb.append(child.toString());
//                 }
//                 sb.append("]");
//                 sb.append("}");
//                 return sb.toString();
//             }
//         }
//
//         private static String escapeJson(String input) {
//             if (input == null) {
//                 return null;
//             }
//
//             StringBuilder escaped = new StringBuilder();
//             for (int i = 0; i < input.length(); i++) {
//                 char c = input.charAt(i);
//                 switch (c) {
//                     case '"':
//                         escaped.append("\\\"");
//                         break;
//                     case '\\':
//                         escaped.append("\\\\");
//                         break;
//                     case '\b':
//                         escaped.append("\\b");
//                         break;
//                     case '\f':
//                         escaped.append("\\f");
//                         break;
//                     case '\n':
//                         escaped.append("\\n");
//                         break;
//                     case '\r':
//                         escaped.append("\\r");
//                         break;
//                     case '\t':
//                         escaped.append("\\t");
//                         break;
//                     default:
//                         // 对于 ASCII 控制字符（0x00 到 0x1F），也进行转义
//                         if (c <= 0x1F) {
//                             escaped.append(String.format("\\u%04x", (int)c));
//                         } else {
//                             escaped.append(c);
//                         }
//                         break;
//                 }
//             }
//             return escaped.toString();
//         }
//     }
//
//     @Deprecated
//     public static class ApiParser {
//
//         public static final String VALUE_SPLIT = "--";
//         public static final String PARAMETER_SPLIT = "||";
//         public static final String FIELD_SPLIT = "|";
//
//         public static String serialize(HandlerMethod handlerMethod) {
//             String content = handlerMethod.toString();
//             MethodParameter[] methodParameters = handlerMethod.getMethodParameters();
//             if (methodParameters.length > 0) {
//                 List<ParameterContent> resolvedParameters = new ArrayList<>();
//                 for (int j = 0; j < methodParameters.length; j++) {
//                     MethodParameter methodParameter = methodParameters[j];
//                     Class<?> parameterType = methodParameter.getParameterType();
//                     String parameterClassName = methodParameter.getGenericParameterType().getTypeName();
//                     methodParameter.initParameterNameDiscovery(new DefaultParameterNameDiscoverer());
//                     boolean filteredParameter = false;
//                     filteredParameter |=
//                         parameterClassName.startsWith("java.") || parameterClassName.startsWith("javax.")
//                             || parameterClassName.startsWith("org.springframework.");
//                     filteredParameter |= parameterType.isPrimitive();
//                     filteredParameter |= parameterType.isArray();
//                     if (filteredParameter) {
//                         ParameterContent parameterContent =
//                             new ParameterContent(methodParameter.getParameterAnnotations(),
//                                 methodParameter.getGenericParameterType(), methodParameter.getParameterName(), null);
//                         resolvedParameters.add(parameterContent);
//                         continue;
//                     }
//                     String objectText = null;
//                     // TODO 对象嵌套对象的情况
//                     List<FieldContent> fieldContents = new ArrayList<>();
//                     do {
//                         Field[] declaredFields = parameterType.getDeclaredFields();
//                         for (Field declaredField : declaredFields) {
//                             FieldContent fieldContent = new FieldContent(declaredField.getDeclaredAnnotations(),
//                                 declaredField.getGenericType(), declaredField.getName());
//                             fieldContents.add(fieldContent);
//                         }
//                         parameterType = parameterType.getSuperclass();
//                     } while (parameterType != null /* annotation */ && parameterType != Object.class);
//
//                     objectText =
//                         fieldContents.stream().map(FieldContent::toString).collect(Collectors.joining(FIELD_SPLIT));
//
//                     ParameterContent parameterContent = new ParameterContent(methodParameter.getParameterAnnotations(),
//                         methodParameter.getGenericParameterType(), methodParameter.getParameterName(), objectText);
//
//                     resolvedParameters.add(parameterContent);
//                 }
//                 String resolvedParametersText = resolvedParameters.stream().map(ParameterContent::toString)
//                     .collect(Collectors.joining(PARAMETER_SPLIT));
//                 String throwsSignature = content.substring(content.lastIndexOf(")"));
//                 content = content.substring(0, content.indexOf("(")) + "(" + resolvedParametersText + throwsSignature;
//             }
//             return content;
//         }
//
//         public static ApiContent parse(String content) {
//             return new ApiContent(content);
//         }
//
//         private static class ParameterContent {
//
//             private Annotation[] annotations;
//             private Type type;
//             private String name;
//             private String bodyText;
//
//             public ParameterContent(Annotation[] annotations, Type type, String name, String bodyText) {
//                 this.annotations = annotations;
//                 this.type = type;
//                 this.name = name;
//                 this.bodyText = bodyText;
//             }
//
//             @Override
//             public String toString() {
//                 StringBuilder sb = new StringBuilder();
//                 sb.append("@").append(Arrays.toString(annotations));
//                 sb.append(VALUE_SPLIT).append(type.getTypeName()).append(" ").append(name);
//                 if (bodyText != null) {
//                     sb.append(VALUE_SPLIT).append("^").append(bodyText).append("~");
//                 }
//                 return sb.toString();
//             }
//         }
//
//         private static class FieldContent {
//
//             private Annotation[] annotations;
//             private Type type;
//             private String name;
//
//             public FieldContent(Annotation[] annotations, Type type, String name) {
//                 this.annotations = annotations;
//                 this.type = type;
//                 this.name = name;
//             }
//
//             @Override
//             public String toString() {
//                 StringBuilder sb = new StringBuilder();
//                 sb.append("@").append(Arrays.toString(annotations));
//                 sb.append(VALUE_SPLIT).append(type.getTypeName()).append(" ").append(name);
//                 return sb.toString();
//             }
//         }
//
//         public static class ApiContent {
//             private String signature;
//             private List<ApiParameterContent> parameters = new ArrayList<>();
//
//             public ApiContent(String content) {
//                 String substring = content.substring(content.indexOf("(") + 1, content.lastIndexOf(")"));
//                 String[] parameters = substring.split(PARAMETER_SPLIT.replace("|", "\\|"));
//                 for (String parameter : parameters) {
//                     if (!parameter.isEmpty()) {
//                         this.parameters.add(new ApiParameterContent(parameter));
//                     }
//                 }
//                 String collect = this.parameters.stream().map(p -> p.type).collect(Collectors.joining(","));
//                 this.signature = content.substring(0, content.indexOf("(")) + "(" + collect
//                     + content.substring(content.lastIndexOf(")"));
//             }
//
//             public String getSignature() {
//                 return signature;
//             }
//
//             public void setSignature(String signature) {
//                 this.signature = signature;
//             }
//
//             public List<ApiParameterContent> getParameters() {
//                 if (this.parameters == null) {
//                     this.parameters = new ArrayList<>();
//                 }
//                 return parameters;
//             }
//
//             public void setParameters(List<ApiParameterContent> parameters) {
//                 this.parameters = parameters;
//             }
//
//             @Override
//             public String toString() {
//                 return signature.substring(0, signature.indexOf("("));
//             }
//
//             public static class ApiParameterContent {
//                 private String annotations;
//                 private String type;
//                 private String name;
//                 private List<ApiFieldContent> fields = new ArrayList<>();
//
//                 public ApiParameterContent(String content) {
//                     boolean containsFields = content.indexOf("^") > 0;
//                     String[] split = !containsFields ? content.split(VALUE_SPLIT)
//                         : content.substring(0, content.indexOf("^")).split(VALUE_SPLIT);
//                     annotations = split[0];
//                     String typeAndName = split[1];
//                     String[] split1 = typeAndName.split(" ");
//                     type = split1[0];
//                     name = split1[1];
//                     if (containsFields) {
//                         String substring = content.substring(content.lastIndexOf("^") + 1, content.lastIndexOf("~"));
//                         String[] fields = substring.split(FIELD_SPLIT.replace("|", "\\|"));
//                         for (String field : fields) {
//                             if (!field.isEmpty()) {
//                                 this.fields.add(new ApiFieldContent(field));
//                             }
//                         }
//                     }
//                 }
//
//                 public String getAnnotations() {
//                     return annotations;
//                 }
//
//                 public void setAnnotations(String annotations) {
//                     this.annotations = annotations;
//                 }
//
//                 public String getType() {
//                     return type;
//                 }
//
//                 public void setType(String type) {
//                     this.type = type;
//                 }
//
//                 public String getName() {
//                     return name;
//                 }
//
//                 public void setName(String name) {
//                     this.name = name;
//                 }
//
//                 public List<ApiFieldContent> getFields() {
//                     if (this.fields == null) {
//                         this.fields = new ArrayList<>();
//                     }
//                     return fields;
//                 }
//
//                 public void setFields(List<ApiFieldContent> fields) {
//                     this.fields = fields;
//                 }
//
//                 @Override
//                 public String toString() {
//                     return type + " " + name;
//                 }
//             }
//
//             public static class ApiFieldContent {
//                 private String annotations;
//                 private String type;
//                 private String name;
//
//                 public ApiFieldContent(String content) {
//                     String[] split = content.split(VALUE_SPLIT);
//                     annotations = split[0];
//                     String typeAndName = split[1];
//                     String[] split1 = typeAndName.split(" ");
//                     type = split1[0];
//                     name = split1[1];
//                 }
//
//                 public String getAnnotations() {
//                     return annotations;
//                 }
//
//                 public void setAnnotations(String annotations) {
//                     this.annotations = annotations;
//                 }
//
//                 public String getType() {
//                     return type;
//                 }
//
//                 public void setType(String type) {
//                     this.type = type;
//                 }
//
//                 public String getName() {
//                     return name;
//                 }
//
//                 public void setName(String name) {
//                     this.name = name;
//                 }
//
//                 @Override
//                 public String toString() {
//                     return type + " " + name;
//                 }
//             }
//         }
//     }
//
// }
