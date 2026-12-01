

基础依赖：

```xml
<!-- 基础依赖 -->
<dependency>
    <groupId>io.github.hyfsy</groupId>
    <artifactId>frame-api-docs</artifactId>
</dependency>
```

普通服务UI：

> 默认使用 swagger-ui

```xml
<!-- webmvc ui -->
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-ui</artifactId>
</dependency>
```

网关服务UI：

> 默认使用 swagger-ui

```xml
<!-- webmvc ui -->
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-webflux-ui</artifactId>
</dependency>
```



访问：

```
# UI
/swagger-ui.html

# API JSON
/v3/api-docs
/v3/api-docs/{SERVICE_NAME}
```



Knife4j UI：

```xml
<dependency>
	<groupId>com.github.xiaoymin</groupId>
	<artifactId>knife4j-springdoc-ui</artifactId>
</dependency>
```

访问：

```
# UI
/doc.html
```

