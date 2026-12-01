package io.github.hyfsy.frame.core.route.shadow.baffle.webflux;

import com.alibaba.fastjson.JSON;
import io.github.hyfsy.frame.core.route.Loggers;
import io.github.hyfsy.frame.common.reflect.Reflect;
import io.github.hyfsy.frame.core.route.shadow.ValueReference;
import io.github.hyfsy.frame.core.route.shadow.baffle.*;
import org.reactivestreams.Publisher;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.codec.Hints;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.core.io.buffer.DefaultDataBufferFactory;
import org.springframework.http.*;
import org.springframework.http.client.reactive.ClientHttpConnector;
import org.springframework.http.client.reactive.ClientHttpRequest;
import org.springframework.http.client.reactive.ClientHttpResponse;
import org.springframework.http.codec.HttpMessageReader;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.ObjectUtils;
import org.springframework.web.reactive.function.BodyExtractor;
import org.springframework.web.reactive.function.BodyInserter;
import org.springframework.web.reactive.function.client.*;
import org.springframework.web.util.UriBuilder;
import org.springframework.web.util.UriBuilderFactory;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.io.ByteArrayInputStream;
import java.net.URI;
import java.nio.charset.Charset;
import java.time.ZonedDateTime;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public class BaffleWebClient implements WebClient {

    private final WebClient delegate;
    private final BaffleConfigs baffleConfigs;

    private static DefaultDataBufferFactory dataBufferFactory = new DefaultDataBufferFactory();

    private static BaffleStrategy baffleStrategy = new DefaultBaffleStrategy() {
        @Override
        protected Object processFixMock(BaffleConfig baffleConfig, BaffleArgs baffleArgs) throws Throwable {
            return baffleConfig.getMockContent().trim();
        }
    };

    public BaffleWebClient(WebClient delegate, BaffleConfigs baffleConfigs) {
        this.delegate = delegate;
        this.baffleConfigs = baffleConfigs;
    }

    @Override
    public RequestHeadersUriSpec<?> get() {
        return new BaffleRequestBodyUriSpec(delegate.get(), baffleConfigs);
    }

    @Override
    public RequestHeadersUriSpec<?> head() {
        return new BaffleRequestBodyUriSpec(delegate.head(), baffleConfigs);
    }

    @Override
    public RequestBodyUriSpec post() {
        return new BaffleRequestBodyUriSpec(delegate.post(), baffleConfigs);
    }

    @Override
    public RequestBodyUriSpec put() {
        return new BaffleRequestBodyUriSpec(delegate.put(), baffleConfigs);
    }

    @Override
    public RequestBodyUriSpec patch() {
        return new BaffleRequestBodyUriSpec(delegate.patch(), baffleConfigs);
    }

    @Override
    public RequestHeadersUriSpec<?> delete() {
        return new BaffleRequestBodyUriSpec(delegate.delete(), baffleConfigs);
    }

    @Override
    public RequestHeadersUriSpec<?> options() {
        return new BaffleRequestBodyUriSpec(delegate.options(), baffleConfigs);
    }

    @Override
    public RequestBodyUriSpec method(HttpMethod method) {
        return new BaffleRequestBodyUriSpec(delegate.method(method), baffleConfigs);
    }

    @Override
    public Builder mutate() {
        return new BaffleBuilder(delegate.mutate(), baffleConfigs);
    }

    private static class BaffleBuilder implements Builder {

        private final Builder delegate;
        private final BaffleConfigs baffleConfigs;

        public BaffleBuilder(Builder delegate, BaffleConfigs baffleConfigs) {
            this.delegate = delegate;
            this.baffleConfigs = baffleConfigs;
        }

        @Override
        public Builder baseUrl(String baseUrl) {
            return delegate.baseUrl(baseUrl);
        }

        @Override
        public Builder defaultUriVariables(Map<String, ?> defaultUriVariables) {
            delegate.defaultUriVariables(defaultUriVariables);
            return this;
        }

        @Override
        public Builder uriBuilderFactory(UriBuilderFactory uriBuilderFactory) {
            delegate.uriBuilderFactory(uriBuilderFactory);
            return this;
        }

        @Override
        public Builder defaultHeader(String header, String... values) {
            delegate.defaultHeader(header, values);
            return this;
        }

        @Override
        public Builder defaultHeaders(Consumer<HttpHeaders> headersConsumer) {
             delegate.defaultHeaders(headersConsumer);
            return this;
        }

        @Override
        public Builder defaultCookie(String cookie, String... values) {
            delegate.defaultCookie(cookie, values);
            return this;
        }

        @Override
        public Builder defaultCookies(Consumer<MultiValueMap<String, String>> cookiesConsumer) {
            delegate.defaultCookies(cookiesConsumer);
            return this;
        }

        @Override
        public Builder defaultRequest(Consumer<RequestHeadersSpec<?>> defaultRequest) {
            delegate.defaultRequest(defaultRequest);
            return this;
        }

        @Override
        public Builder filter(ExchangeFilterFunction filter) {
            delegate.filter(filter);
            return this;
        }

        @Override
        public Builder filters(Consumer<List<ExchangeFilterFunction>> filtersConsumer) {
            delegate.filters(filtersConsumer);
            return this;
        }

        @Override
        public Builder clientConnector(ClientHttpConnector connector) {
            delegate.clientConnector(connector);
            return this;
        }

        @Override
        public Builder exchangeStrategies(ExchangeStrategies strategies) {
            delegate.exchangeStrategies(strategies);
            return this;
        }

        @Override
        public Builder exchangeFunction(ExchangeFunction exchangeFunction) {
            delegate.exchangeFunction(exchangeFunction);
            return this;
        }

        @Override
        public Builder clone() {
            return new BaffleBuilder(delegate.clone(), baffleConfigs);
        }

        @Override
        public Builder apply(Consumer<Builder> builderConsumer) {
            delegate.apply(builderConsumer);
            return this;
        }

        @Override
        public WebClient build() {
            return new BaffleWebClient(delegate.build(), baffleConfigs);
        }
    }

    private class BaffleRequestBodyUriSpec implements RequestBodyUriSpec {

        private final Object spec;
        private final BaffleConfigs baffleConfigs;

        public BaffleRequestBodyUriSpec(Object spec, BaffleConfigs baffleConfigs) {
            this.spec = spec;
            this.baffleConfigs = baffleConfigs;
        }

        @Override
        public RequestBodySpec contentLength(long contentLength) {
            return ((RequestBodyUriSpec)spec).contentLength(contentLength);
        }

        @Override
        public RequestBodySpec contentType(MediaType contentType) {
            return ((RequestBodyUriSpec)spec).contentType(contentType);
        }

        @Override
        public RequestHeadersSpec<?> body(BodyInserter<?, ? super ClientHttpRequest> inserter) {
            return ((RequestBodyUriSpec)spec).body(inserter);
        }

        @Override
        public <T, P extends Publisher<T>> RequestHeadersSpec<?> body(P publisher, Class<T> elementClass) {
            return ((RequestBodyUriSpec)spec).body(publisher, elementClass);
        }

        @Override
        public <T, P extends Publisher<T>> RequestHeadersSpec<?> body(P publisher, ParameterizedTypeReference<T> typeReference) {
            return ((RequestBodyUriSpec)spec).body(publisher, typeReference);
        }

        @Override
        public RequestHeadersSpec<?> syncBody(Object body) {
            return ((RequestBodyUriSpec)spec).syncBody(body);
        }

        @Override
        public RequestBodySpec accept(MediaType... acceptableMediaTypes) {
            return ((RequestBodyUriSpec)spec).accept(acceptableMediaTypes);
        }

        @Override
        public RequestBodySpec acceptCharset(Charset... acceptableCharsets) {
            return ((RequestBodyUriSpec)spec).acceptCharset(acceptableCharsets);
        }

        @Override
        public RequestBodySpec cookie(String name, String value) {
            return ((RequestBodyUriSpec)spec).cookie(name, value);
        }

        @Override
        public RequestBodySpec cookies(Consumer<MultiValueMap<String, String>> cookiesConsumer) {
            return ((RequestBodyUriSpec)spec).cookies(cookiesConsumer);
        }

        @Override
        public RequestBodySpec ifModifiedSince(ZonedDateTime ifModifiedSince) {
            return ((RequestBodyUriSpec)spec).ifModifiedSince(ifModifiedSince);
        }

        @Override
        public RequestBodySpec ifNoneMatch(String... ifNoneMatches) {
            return ((RequestBodyUriSpec)spec).ifNoneMatch(ifNoneMatches);
        }

        @Override
        public RequestBodySpec header(String headerName, String... headerValues) {
            return ((RequestBodyUriSpec)spec).header(headerName, headerValues);
        }

        @Override
        public RequestBodySpec headers(Consumer<HttpHeaders> headersConsumer) {
            return ((RequestBodyUriSpec)spec).headers(headersConsumer);
        }

        @Override
        public RequestBodySpec attribute(String name, Object value) {
            return ((RequestBodyUriSpec)spec).attribute(name, value);
        }

        @Override
        public RequestBodySpec attributes(Consumer<Map<String, Object>> attributesConsumer) {
            return ((RequestBodyUriSpec)spec).attributes(attributesConsumer);
        }

        // 这种方式，不需要考虑外部根据Content-Type进行对象转换的情况
        @Override
        public ResponseSpec retrieve() {
            return new BaffleResponseSpec(exchange());
        }

        // @Override
        public ResponseSpec retrieve2() {
            // return new DefaultResponseSpec(exchange(), this::createRequest);
            Mono<ClientResponse> responseMono = exchange();
            HttpRequest request = Reflect.on(spec).call("createRequest").get();
            return Reflect.on("org.springframework.web.reactive.function.client.DefaultWebClient$DefaultResponseSpec")
                            .create(responseMono, request);
        }

        @Override
        public Mono<ClientResponse> exchange() {
            HttpMethod httpMethod = Reflect.on(spec).get("httpMethod");
            URI uri = Reflect.on(spec).get("uri");

            BaffleConfig baffleConfig = BaffleUtils.getConfigByURL(baffleConfigs, uri.toString());
            ValueReference<URI> uriReference = new ValueReference<>(uri);
            BaffleStrategy.BaffleArgs baffleArgs = BaffleStrategy.BaffleArgs.create(DataBuffer.class, spec.getClass().getClassLoader())
                    .addArgument(BaffleStrategy.BaffleArgs.Key.URL, uri.toString())
                    .addArgument(BaffleStrategy.BaffleArgs.Key.IS_INTERFACE, false)
                    .addArgument(BaffleStrategy.BaffleArgs.Key.REQUEST, uriReference)
                    .addArgument(BaffleStrategy.BaffleArgs.Key.METHOD, "value")
                    .addArgument(BaffleStrategy.BaffleArgs.Key.LOGGER, Loggers.MOCK)
                    .setProcessCallback(new BaffleStrategy.ProcessCallback() {
                        @Override
                        public Object call(Object returnValue) throws Throwable {

                            ExchangeFunction exchangeFunction = Reflect.on(delegate).get("exchangeFunction");
                            if (exchangeFunction.getClass().getName().contains("$$Lambda$")) { // filtered
                                exchangeFunction = Reflect.on(exchangeFunction).get("arg$2");
                            }
                            ExchangeStrategies strategies = Reflect.on(exchangeFunction).get("strategies");

                            Map<String, Object> attributes = Reflect.on(spec).get("attributes");
                            Object id = attributes.computeIfAbsent(ClientRequest.LOG_ID_ATTRIBUTE, name -> ObjectUtils.getIdentityHexString(this));
                            String logPrefix = "[" + id + "] ";

                            BaffleClientResponse response = new BaffleClientResponse(logPrefix);
                            response.setStatusCode(HttpStatus.OK);
                            response.setHeaders(HttpHeaders.EMPTY);
                            response.setCookies(new LinkedMultiValueMap<>());
                            response.setStrategies(strategies);
                            response.setBody(returnValue);
                            return Mono.just(response);
                        }
                    })
                    ;
            BaffleStrategy.BaffleResult result = baffleStrategy.process(baffleConfig, baffleArgs);
            if (result != BaffleStrategy.BaffleResult.CONTINUE) {
                return (Mono<ClientResponse>) result.get();
            }
            uri = uriReference.value();
            ((RequestBodyUriSpec)spec).uri(uri);
            return ((RequestBodyUriSpec)spec).exchange();

        }

        // @Override
        public Mono<ClientResponse> exchange2() {
            HttpMethod httpMethod = Reflect.on(spec).get("httpMethod");
            URI uri = Reflect.on(spec).get("uri");

            BaffleConfig baffleConfig = BaffleUtils.getConfigByURL(baffleConfigs, uri.toString());
            ValueReference<URI> uriReference = new ValueReference<>(uri);
            BaffleStrategy.BaffleArgs baffleArgs = BaffleStrategy.BaffleArgs.create(DataBuffer.class, spec.getClass().getClassLoader())
                    .addArgument(BaffleStrategy.BaffleArgs.Key.URL, uri.toString())
                    .addArgument(BaffleStrategy.BaffleArgs.Key.IS_INTERFACE, false)
                    .addArgument(BaffleStrategy.BaffleArgs.Key.REQUEST, uriReference)
                    .addArgument(BaffleStrategy.BaffleArgs.Key.METHOD, "value")
                    .addArgument(BaffleStrategy.BaffleArgs.Key.LOGGER, Loggers.MOCK)
                    .setProcessCallback(new BaffleStrategy.ProcessCallback() {
                        @Override
                        public Object call(Object returnValue) throws Throwable {
                            BaffleClientHttpResponse response = new BaffleClientHttpResponse();
                            response.setStatusCode(HttpStatus.OK);
                            response.setCookies(new LinkedMultiValueMap<>());
                            if (returnValue instanceof Flux) {
                                response.setBody((Flux<DataBuffer>) returnValue);
                            }
                            else {
                                byte[] bytes;
                                if (returnValue instanceof String) {
                                    bytes = ((String) returnValue).getBytes();
                                }
                                else {
                                    bytes = JSON.toJSONBytes(returnValue);
                                }
                                Flux<DataBuffer> dataBuffer = DataBufferUtils.readInputStream(() -> new ByteArrayInputStream(bytes), dataBufferFactory, bytes.length);
                                response.setBody(dataBuffer);
                            }
                            HttpHeaders httpHeaders = new HttpHeaders();
                            httpHeaders.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_UTF8_VALUE);
                            response.setHeaders(httpHeaders);

                            ExchangeFunction exchangeFunction = Reflect.on(delegate).get("exchangeFunction");
                            if (exchangeFunction.getClass().getName().contains("$$Lambda$")) { // filtered
                                exchangeFunction = Reflect.on(exchangeFunction).get("arg$2");
                            }
                            ExchangeStrategies strategies = Reflect.on(exchangeFunction).get("strategies");

                            Map<String, Object> attributes = Reflect.on(spec).get("attributes");
                            Object id = attributes.computeIfAbsent(ClientRequest.LOG_ID_ATTRIBUTE, name -> ObjectUtils.getIdentityHexString(this));
                            String logPrefix = "[" + id + "] ";

                            ClientResponse clientResponse = Reflect.on("org.springframework.web.reactive.function.client.DefaultClientResponse")
                                    .create(response, strategies, logPrefix);
                            return Mono.just(clientResponse);
                        }
                    })
                    ;
            BaffleStrategy.BaffleResult result = baffleStrategy.process(baffleConfig, baffleArgs);
            if (result != BaffleStrategy.BaffleResult.CONTINUE) {
                return (Mono<ClientResponse>) result.get();
            }
            uri = uriReference.value();
            ((RequestBodyUriSpec)spec).uri(uri);
            return ((RequestBodyUriSpec)spec).exchange();
        }

        @Override
        public RequestBodySpec uri(URI uri) {
            return ((RequestBodyUriSpec)spec).uri(uri);
        }

        @Override
        public RequestBodySpec uri(String uri, Object... uriVariables) {
            return ((RequestBodyUriSpec)spec).uri(uri, uriVariables);
        }

        @Override
        public RequestBodySpec uri(String uri, Map<String, ?> uriVariables) {
            return ((RequestBodyUriSpec)spec).uri(uri, uriVariables);
        }

        @Override
        public RequestBodySpec uri(Function<UriBuilder, URI> uriFunction) {
            return ((RequestBodyUriSpec)spec).uri(uriFunction);
        }
    }

    private static class BaffleClientHttpResponse implements ClientHttpResponse {

        private HttpStatus statusCode;
        private MultiValueMap<String, ResponseCookie> cookies;
        private Flux<DataBuffer> body;
        private HttpHeaders headers;

        @Override
        public HttpStatus getStatusCode() {
            return statusCode;
        }

        public void setStatusCode(HttpStatus statusCode) {
            this.statusCode = statusCode;
        }

        @Override
        public int getRawStatusCode() {
            return statusCode.value();
        }

        @Override
        public MultiValueMap<String, ResponseCookie> getCookies() {
            return cookies;
        }

        public void setCookies(MultiValueMap<String, ResponseCookie> cookies) {
            this.cookies = cookies;
        }

        @Override
        public Flux<DataBuffer> getBody() {
            return body;
        }

        public void setBody(Flux<DataBuffer> body) {
            this.body = body;
        }

        @Override
        public HttpHeaders getHeaders() {
            return headers;
        }

        public void setHeaders(HttpHeaders headers) {
            this.headers = headers;
        }
    }

    private static class BaffleResponseSpec implements ResponseSpec {

        private Mono<ClientResponse> responseMono;

        public BaffleResponseSpec(Mono<ClientResponse> responseMono) {
            this.responseMono = responseMono;
        }

        @Override
        public ResponseSpec onStatus(Predicate<HttpStatus> statusPredicate, Function<ClientResponse, Mono<? extends Throwable>> exceptionFunction) {
            // always 200 OK
            return this;
        }

        @Override
        public <T> Mono<T> bodyToMono(Class<T> bodyType) {
            return responseMono.flatMap(r -> r.bodyToMono(bodyType));
        }

        @Override
        public <T> Mono<T> bodyToMono(ParameterizedTypeReference<T> typeReference) {
            return responseMono.flatMap(r -> r.bodyToMono(typeReference));
        }

        @Override
        public <T> Flux<T> bodyToFlux(Class<T> elementType) {
            return responseMono.flatMapMany(r -> r.bodyToMono(elementType));
        }

        @Override
        public <T> Flux<T> bodyToFlux(ParameterizedTypeReference<T> typeReference) {
            return responseMono.flatMapMany(r -> r.bodyToMono(typeReference));
        }
    }

    private static class BaffleClientResponse implements ClientResponse {

        private final String logPrefix;
        private HttpStatus statusCode;
        private Headers headers;
        private MultiValueMap<String, ResponseCookie> cookies;
        private ExchangeStrategies strategies;
        private Object body;

        public BaffleClientResponse(String logPrefix) {
            this.logPrefix = logPrefix;
        }

        @Override
        public HttpStatus statusCode() {
            return statusCode;
        }

        public void setStatusCode(HttpStatus statusCode) {
            this.statusCode = statusCode;
        }

        @Override
        public int rawStatusCode() {
            return statusCode.value();
        }

        @Override
        public Headers headers() {
            return headers;
        }

        public void setHeaders(HttpHeaders headers) {
            this.headers = new BaffleHeaders(headers);
        }

        @Override
        public MultiValueMap<String, ResponseCookie> cookies() {
            return cookies;
        }

        public void setCookies(MultiValueMap<String, ResponseCookie> cookies) {
            this.cookies = cookies;
        }

        @Override
        public ExchangeStrategies strategies() {
            return strategies;
        }

        public void setStrategies(ExchangeStrategies strategies) {
            this.strategies = strategies;
        }

        @Override
        public <T> T body(BodyExtractor<T, ? super ClientHttpResponse> extractor) {
            BaffleClientHttpResponse response = new BaffleClientHttpResponse();
            response.setStatusCode(statusCode);
            response.setCookies(cookies);
            byte[] bytes;
            if (body instanceof String) {
                bytes = ((String) body).getBytes();
            }
            else {
                bytes = JSON.toJSONBytes(body);
            }
            Flux<DataBuffer> dataBuffer = DataBufferUtils.readInputStream(() -> new ByteArrayInputStream(bytes), dataBufferFactory, bytes.length);
            response.setBody(dataBuffer);
            response.setHeaders(headers.asHttpHeaders());
            return extractor.extract(response, new BodyExtractor.Context() {
                public List<HttpMessageReader<?>> messageReaders() {
                    return strategies.messageReaders();
                }

                public Optional<ServerHttpResponse> serverResponse() {
                    return Optional.empty();
                }

                public Map<String, Object> hints() {
                    return Hints.from(Hints.LOG_PREFIX_HINT, BaffleClientResponse.this.logPrefix);
                }
            });
        }

        public void setBody(Object body) {
            this.body = body;
        }

        @Override
        public <T> Mono<T> bodyToMono(Class<? extends T> elementClass) {
            return Mono.just(BaffleUtils.parseValue(body, elementClass));
        }

        @Override
        public <T> Mono<T> bodyToMono(ParameterizedTypeReference<T> typeReference) {
            return Mono.just(BaffleUtils.parseValue(body, typeReference.getType()));
        }

        @Override
        public <T> Flux<T> bodyToFlux(Class<? extends T> elementClass) {
            return Flux.just(BaffleUtils.parseValue(body, elementClass));
        }

        @Override
        public <T> Flux<T> bodyToFlux(ParameterizedTypeReference<T> typeReference) {
            return Flux.just(BaffleUtils.parseValue(body, typeReference.getType()));
        }

        @Override
        public <T> Mono<ResponseEntity<T>> toEntity(Class<T> bodyType) {
            return Mono.just(new ResponseEntity<T>(BaffleUtils.parseValue(body, bodyType), headers.asHttpHeaders(), statusCode));
        }

        @Override
        public <T> Mono<ResponseEntity<T>> toEntity(ParameterizedTypeReference<T> typeReference) {
            return Mono.just(new ResponseEntity<T>(BaffleUtils.parseValue(body, typeReference.getType()), headers.asHttpHeaders(), statusCode));
        }

        @Override
        public <T> Mono<ResponseEntity<List<T>>> toEntityList(Class<T> elementType) {
            return Mono.just(new ResponseEntity<List<T>>(Collections.singletonList(BaffleUtils.parseValue(body, elementType)), headers.asHttpHeaders(), statusCode));
        }

        @Override
        public <T> Mono<ResponseEntity<List<T>>> toEntityList(ParameterizedTypeReference<T> typeReference) {
            return Mono.just(new ResponseEntity<List<T>>(Collections.singletonList(BaffleUtils.parseValue(body, typeReference.getType())), headers.asHttpHeaders(), statusCode));
        }

        private static class BaffleHeaders implements Headers {

            private HttpHeaders headers;

            public BaffleHeaders(HttpHeaders headers) {
                this.headers = headers;
            }

            private HttpHeaders delegate() {
                return headers;
            }

            @Override
            public OptionalLong contentLength() {
                return toOptionalLong(delegate().getContentLength());
            }

            @Override
            public Optional<MediaType> contentType() {
                return Optional.ofNullable(delegate().getContentType());
            }

            @Override
            public List<String> header(String headerName) {
                List<String> headerValues = delegate().get(headerName);
                return (headerValues != null ? headerValues : Collections.emptyList());
            }

            @Override
            public HttpHeaders asHttpHeaders() {
                return HttpHeaders.readOnlyHttpHeaders(delegate());
            }

            private OptionalLong toOptionalLong(long value) {
                return (value != -1 ? OptionalLong.of(value) : OptionalLong.empty());
            }
        }
    }
}
