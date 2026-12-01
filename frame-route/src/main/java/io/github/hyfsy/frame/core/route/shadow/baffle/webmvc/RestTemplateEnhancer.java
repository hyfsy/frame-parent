package io.github.hyfsy.frame.core.route.shadow.baffle.webmvc;

import io.github.hyfsy.frame.core.route.Loggers;
import io.github.hyfsy.frame.common.enhance.*;
import io.github.hyfsy.frame.common.reflect.Reflect;
import io.github.hyfsy.frame.core.route.shadow.ValueReference;
import io.github.hyfsy.frame.core.route.shadow.baffle.*;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.http.client.AbstractClientHttpResponse;
import org.springframework.http.client.ClientHttpRequest;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.web.client.RequestCallback;
import org.springframework.web.client.ResponseExtractor;
import org.springframework.web.client.RestOperations;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Type;
import java.net.URI;
import java.util.Set;

public class RestTemplateEnhancer {

    private static BaffleStrategy baffleStrategy = new DefaultBaffleStrategy() {
        @Override
        protected Object processFixMock(BaffleConfig baffleConfig, BaffleArgs baffleArgs) throws Throwable {
            return baffleConfig.getMockContent().trim();
        }

        @Override
        protected void processForward(BaffleConfig baffleConfig, BaffleArgs baffleArgs) throws Throwable {
        }
    };

    public static Enhance getEnhance(BaffleConfigs baffleConfigs) {
        return new Enhance()
                // .addEnhanceClass(new EnhanceClass(HttpAccessor.class) // 构造器需要针对具体实现类
                //         .addEnhanceMethod(EnhanceMethod.CONSTRUCTOR, httpAccessorEnhanceBehavior)
                // )
                .addEnhanceClass(new EnhanceClass(RestOperations.class) // 这种方式不需要考虑外部根据Content-Type返回对象的情况
                        .addEnhanceMethod("getForObject", new EnhanceBehavior() {
                            @Override
                            public Object invoke(Invocation invocation) throws Throwable {
                                return processBaffle(baffleConfigs, invocation, new DefaultURLHandler(invocation, 0), new ResultHandler() {
                                    @Override
                                    public Object handle(Object result) throws Throwable {
                                        Type responseType = getResponseType(invocation, 1);
                                        return BaffleUtils.parseValue(result, responseType);
                                    }
                                });
                            }
                        })
                        .addEnhanceMethod("getForEntity", new EnhanceBehavior() {
                            @Override
                            public Object invoke(Invocation invocation) throws Throwable {
                                return processBaffle(baffleConfigs, invocation, new DefaultURLHandler(invocation, 0), new ResultHandler() {
                                    @Override
                                    public Object handle(Object result) throws Throwable {
                                        Type responseType = getResponseType(invocation, 1);
                                        return new ResponseEntity<>(BaffleUtils.parseValue(result, responseType), HttpHeaders.EMPTY, HttpStatus.OK);
                                    }
                                });
                            }
                        })
                        .addEnhanceMethod("headForHeaders", new EnhanceBehavior() {
                            @Override
                            public Object invoke(Invocation invocation) throws Throwable {
                                return processBaffle(baffleConfigs, invocation, new DefaultURLHandler(invocation, 0), new ResultHandler() {
                                    @Override
                                    public Object handle(Object result) throws Throwable {
                                        return BaffleUtils.parseValue(result, HttpHeaders.class);
                                    }
                                });
                            }
                        })
                        .addEnhanceMethod("postForLocation", new EnhanceBehavior() {
                            @Override
                            public Object invoke(Invocation invocation) throws Throwable {
                                return processBaffle(baffleConfigs, invocation, new DefaultURLHandler(invocation, 0), new ResultHandler() {
                                    @Override
                                    public Object handle(Object result) throws Throwable {
                                        return BaffleUtils.parseValue(result, URI.class);
                                    }
                                });
                            }
                        })
                        .addEnhanceMethod("postForObject", new EnhanceBehavior() {
                            @Override
                            public Object invoke(Invocation invocation) throws Throwable {
                                return processBaffle(baffleConfigs, invocation, new DefaultURLHandler(invocation, 0), new ResultHandler() {
                                    @Override
                                    public Object handle(Object result) throws Throwable {
                                        Type responseType = getResponseType(invocation, 2);
                                        return BaffleUtils.parseValue(result, responseType);
                                    }
                                });
                            }
                        })
                        .addEnhanceMethod("postForEntity", new EnhanceBehavior() {
                            @Override
                            public Object invoke(Invocation invocation) throws Throwable {
                                return processBaffle(baffleConfigs, invocation, new DefaultURLHandler(invocation, 0), new ResultHandler() {
                                    @Override
                                    public Object handle(Object result) throws Throwable {
                                        Type responseType = getResponseType(invocation, 2);
                                        return new ResponseEntity<>(BaffleUtils.parseValue(result, responseType), HttpHeaders.EMPTY, HttpStatus.OK);
                                    }
                                });
                            }
                        })
                        .addEnhanceMethod("put", new EnhanceBehavior() {
                            @Override
                            public Object invoke(Invocation invocation) throws Throwable {
                                return processBaffle(baffleConfigs, invocation, new DefaultURLHandler(invocation, 0), new ResultHandler() {
                                    @Override
                                    public Object handle(Object result) throws Throwable {
                                        return null;
                                    }
                                });
                            }
                        })
                        .addEnhanceMethod("patchForObject", new EnhanceBehavior() {
                            @Override
                            public Object invoke(Invocation invocation) throws Throwable {
                                return processBaffle(baffleConfigs, invocation, new DefaultURLHandler(invocation, 0), new ResultHandler() {
                                    @Override
                                    public Object handle(Object result) throws Throwable {
                                        Type responseType = getResponseType(invocation, 2);
                                        return BaffleUtils.parseValue(result, responseType);
                                    }
                                });
                            }
                        })
                        .addEnhanceMethod("delete", new EnhanceBehavior() {
                            @Override
                            public Object invoke(Invocation invocation) throws Throwable {
                                return processBaffle(baffleConfigs, invocation, new DefaultURLHandler(invocation, 0), new ResultHandler() {
                                    @Override
                                    public Object handle(Object result) throws Throwable {
                                        return null;
                                    }
                                });
                            }
                        })
                        .addEnhanceMethod("optionsForAllow", new EnhanceBehavior() {
                            @Override
                            public Object invoke(Invocation invocation) throws Throwable {
                                return processBaffle(baffleConfigs, invocation, new DefaultURLHandler(invocation, 0), new ResultHandler() {
                                    @Override
                                    public Object handle(Object result) throws Throwable {
                                        Type responseType = new ParameterizedTypeReference<Set<HttpMethod>>() {}.getType();
                                        return BaffleUtils.parseValue(result, responseType);
                                    }
                                });
                            }
                        })
                        .addEnhanceMethod("exchange", new EnhanceBehavior() {
                            @Override
                            public Object invoke(Invocation invocation) throws Throwable {
                                return processBaffle(baffleConfigs, invocation, new DefaultURLHandler(invocation, 0), new ResultHandler() {
                                    @Override
                                    public Object handle(Object result) throws Throwable {
                                        int responseTypeIndex = invocation.getArgs()[0] instanceof RequestEntity ? 2 : 3;
                                        Type responseType = getResponseType(invocation, responseTypeIndex);
                                        return BaffleUtils.parseValue(result, responseType);
                                    }
                                });
                            }
                        })
                        .addEnhanceMethod("execute", new EnhanceBehavior() {
                            @Override
                            public Object invoke(Invocation invocation) throws Throwable {

                                return processBaffle(baffleConfigs, invocation, new DefaultURLHandler(invocation, 0), new ResultHandler() {
                                    @Override
                                    public Object handle(Object result) throws Throwable {

                                        Object objectUrl = invocation.getArgs()[0];
                                        HttpMethod httpMethod = (HttpMethod) invocation.getArgs()[1];
                                        RequestCallback requestCallback = (RequestCallback) invocation.getArgs()[2];
                                        ResponseExtractor<?> responseExtractor = (ResponseExtractor<?>) invocation.getArgs()[3];

                                        URI url = objectUrl instanceof String ? new URI((String) objectUrl) : (URI) objectUrl;
                                        ByteArrayInputStream body = new ByteArrayInputStream(((String) BaffleUtils.parseValue(result, String.class)).getBytes());
                                        BaffleClientHttpResponse response = new BaffleClientHttpResponse(HttpStatus.OK, body, HttpHeaders.EMPTY);
                                        BaffleClientHttpRequest request = new BaffleClientHttpRequest(httpMethod, url, new HttpHeaders() /* 可修改 */, response);
                                        requestCallback.doWithRequest(request);
                                        return responseExtractor.extractData(response);
                                    }
                                });
                            }
                        })
                )
                ;
    }

    private static Object processBaffle(BaffleConfigs baffleConfigs, Invocation invocation, URLHandler urlHandler, ResultHandler resultHandler) throws Throwable {
        URI url = urlHandler.getURI();
        BaffleConfig baffleConfig = BaffleUtils.getConfigByURL(baffleConfigs, url.toString());
        ValueReference<URI> uriReference = new ValueReference<>(null);
        BaffleStrategy.BaffleArgs baffleArgs = BaffleStrategy.BaffleArgs.create(InputStream.class, invocation.getTarget().getClass().getClassLoader())
                .addArgument(BaffleStrategy.BaffleArgs.Key.URL, url.toString())
                .addArgument(BaffleStrategy.BaffleArgs.Key.IS_INTERFACE, false)
                // .addArgument(BaffleStrategy.BaffleArgs.Key.REQUEST, uriReference)
                // .addArgument(BaffleStrategy.BaffleArgs.Key.METHOD, "value")
                .addArgument(BaffleStrategy.BaffleArgs.Key.LOGGER, Loggers.MOCK)
                .setForwardCallback(new BaffleStrategy.ForwardCallback() {
                    @Override
                    public void forward(String url) throws Throwable {
                        uriReference.value(new URI(url));
                    }
                })
                ;
        BaffleStrategy.BaffleResult result = baffleStrategy.process(baffleConfig, baffleArgs);
        if (result != BaffleStrategy.BaffleResult.CONTINUE) {
            Object value = result.get();
            return resultHandler.handle(value);
        }
        else if (uriReference.value() != null) {
            url = uriReference.value();
            urlHandler.setURI(url);
        }
        return invocation.invoke();
    }

    private static Type getResponseType(Invocation invocation, int argIndex) {
        Object objectResponseType = invocation.getArgs()[argIndex];
        Type responseType = null;
        if (objectResponseType instanceof Class) {
            responseType = (Class<?>) objectResponseType;
        }
        else if (objectResponseType instanceof ParameterizedTypeReference) {
            responseType = ((ParameterizedTypeReference<?>) objectResponseType).getType();
        }
        return responseType;
    }

    private static class DefaultURLHandler implements URLHandler {

        private Invocation invocation;
        private int urlIndex;

        public DefaultURLHandler(Invocation invocation, int urlIndex) {
            this.invocation = invocation;
            this.urlIndex = urlIndex;
        }

        @Override
        public URI getURI() throws Throwable {
            Object objectUrl = invocation.getArgs()[urlIndex];
            URI uri = null;
            if (objectUrl instanceof String) {
                uri = new URI((String) objectUrl);
            }
            else if (objectUrl instanceof URI) {
                uri = (URI) objectUrl;
            }
            else if (objectUrl instanceof RequestEntity) {
                uri = ((RequestEntity<?>) objectUrl).getUrl();
            }
            return uri;
        }

        @Override
        public void setURI(URI url) throws Throwable {

            Object objectUrl = invocation.getArgs()[urlIndex];

            if (objectUrl instanceof String) {
                invocation.getArgs()[urlIndex] = url.toString();
            }
            else if (objectUrl instanceof URI) {
                invocation.getArgs()[urlIndex] = url;
            }
            else if (objectUrl instanceof RequestEntity) {
                Reflect.on(objectUrl).set("url", url);
            }
        }
    }

    private static interface URLHandler {
        URI getURI() throws Throwable;
        void setURI(URI url) throws Throwable;
    }

    private static interface ResultHandler {
        Object handle(Object result) throws Throwable;
    }

    private static class BaffleClientHttpRequest implements ClientHttpRequest {

        private HttpMethod method;
        private URI uri;
        private HttpHeaders headers;
        private ClientHttpResponse response;

        public BaffleClientHttpRequest(HttpMethod method, URI uri, HttpHeaders headers, ClientHttpResponse response) {
            this.method = method;
            this.uri = uri;
            this.headers = headers;
            this.response = response;
        }

        @Override
        public String getMethodValue() {
            return method.name();
        }

        @Override
        public URI getURI() {
            return uri;
        }

        @Override
        public HttpHeaders getHeaders() {
            return headers;
        }

        @Override
        public ClientHttpResponse execute() throws IOException {
            return response;
        }

        @Override
        public OutputStream getBody() throws IOException {
            return BaffleClientHttpRequest.EmptyOutputStream.INSTANCE;
        }

        private static class EmptyOutputStream extends OutputStream {

            public static final OutputStream INSTANCE = new BaffleClientHttpRequest.EmptyOutputStream();

            @Override
            public void write(int b) throws IOException {

            }
        }
    }

    private static class BaffleClientHttpResponse extends AbstractClientHttpResponse {

        private HttpStatus httpStatus;
        private HttpHeaders headers;
        private InputStream body;

        public BaffleClientHttpResponse(HttpStatus httpStatus, InputStream body, HttpHeaders headers) {
            this.httpStatus = httpStatus;
            this.body = body;
            this.headers = headers;
        }

        @Override
        public int getRawStatusCode() throws IOException {
            return httpStatus.value();
        }

        @Override
        public String getStatusText() throws IOException {
            return httpStatus.getReasonPhrase();
        }

        @Override
        public void close() {

        }

        @Override
        public HttpHeaders getHeaders() {
            return headers;
        }

        @Override
        public InputStream getBody() throws IOException {
            return body;
        }
    }

}
