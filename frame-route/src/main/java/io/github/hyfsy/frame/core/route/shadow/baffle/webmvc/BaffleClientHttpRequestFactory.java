package io.github.hyfsy.frame.core.route.shadow.baffle.webmvc;


import com.alibaba.fastjson.JSON;
import io.github.hyfsy.frame.core.route.Loggers;
import io.github.hyfsy.frame.core.route.shadow.ValueReference;
import io.github.hyfsy.frame.core.route.shadow.baffle.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.*;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;

public class BaffleClientHttpRequestFactory implements ClientHttpRequestFactory {

    private final ClientHttpRequestFactory delegate;
    private final BaffleConfigs baffleConfigs;
    private static BaffleStrategy baffleStrategy = new DefaultBaffleStrategy() {
        @Override
        protected Object processFixMock(BaffleConfig baffleConfig, BaffleArgs baffleArgs) throws Throwable {
            return baffleConfig.getMockContent().trim();
        }
    };

    public BaffleClientHttpRequestFactory(ClientHttpRequestFactory delegate, BaffleConfigs baffleConfigs) {
        this.delegate = delegate;
        this.baffleConfigs = baffleConfigs;
    }

    @Override
    public ClientHttpRequest createRequest(URI uri, HttpMethod httpMethod) throws IOException {
        BaffleConfig baffleConfig = BaffleUtils.getConfigByURL(baffleConfigs, uri.toString());
        ValueReference<URI> uriReference = new ValueReference<>(uri);
        BaffleStrategy.BaffleArgs baffleArgs = BaffleStrategy.BaffleArgs.create(InputStream.class, delegate.getClass().getClassLoader())
                .addArgument(BaffleStrategy.BaffleArgs.Key.URL, uri.toString())
                .addArgument(BaffleStrategy.BaffleArgs.Key.IS_INTERFACE, false)
                .addArgument(BaffleStrategy.BaffleArgs.Key.REQUEST, uriReference)
                .addArgument(BaffleStrategy.BaffleArgs.Key.METHOD, "value")
                .addArgument(BaffleStrategy.BaffleArgs.Key.LOGGER, Loggers.MOCK)
                .setProcessCallback(new BaffleStrategy.ProcessCallback() {
                    @Override
                    public Object call(Object returnValue) throws Throwable {
                        BaffleClientHttpRequest request = new BaffleClientHttpRequest();
                        request.setMethodValue(httpMethod.name());
                        request.setURI(uriReference.value());
                        BaffleClientHttpResponse response = new BaffleClientHttpResponse();
                        response.setRawStatusCode(HttpStatus.OK.value());
                        response.setStatusText(HttpStatus.OK.getReasonPhrase());
                        if (returnValue instanceof InputStream) {
                            response.setBody((InputStream) returnValue);
                        }
                        else {
                            byte[] bytes;
                            if (returnValue instanceof String) {
                                bytes = ((String) returnValue).getBytes();
                            }
                            else {
                                bytes = JSON.toJSONBytes(returnValue);
                            }
                            response.setBody(new ByteArrayInputStream(bytes));
                        }
                        HttpHeaders httpHeaders = new HttpHeaders();
                        httpHeaders.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_UTF8_VALUE);
                        response.setHeaders(httpHeaders);
                        request.setResponse(response);
                        return request;
                    }
                })
                ;
        BaffleStrategy.BaffleResult result = baffleStrategy.process(baffleConfig, baffleArgs);
        if (result != BaffleStrategy.BaffleResult.CONTINUE) {
            return (ClientHttpRequest) result.get();
        }
        uri = uriReference.value();
        return delegate.createRequest(uri, httpMethod);
    }

    private static class BaffleClientHttpRequest extends AbstractClientHttpRequest {

        private String methodValue;
        private URI uri;
        private ClientHttpResponse response;

        @Override
        public String getMethodValue() {
            return methodValue;
        }

        public void setMethodValue(String methodValue) {
            this.methodValue = methodValue;
        }

        @Override
        public URI getURI() {
            return uri;
        }

        public void setURI(URI uri) {
            this.uri = uri;
        }

        @Override
        protected OutputStream getBodyInternal(HttpHeaders headers) throws IOException {
            return EmptyOutputStream.INSTANCE;
        }

        @Override
        protected ClientHttpResponse executeInternal(HttpHeaders headers) throws IOException {
            return response;
        }

        public void setResponse(ClientHttpResponse response) {
            this.response = response;
        }

        private static class EmptyOutputStream extends OutputStream {

            public static final OutputStream INSTANCE = new EmptyOutputStream();

            @Override
            public void write(int b) throws IOException {

            }
        }
    }

    private static class BaffleClientHttpResponse extends AbstractClientHttpResponse {

        private int rawStatusCode;
        private String statusText;
        private InputStream body;
        private HttpHeaders headers;

        @Override
        public int getRawStatusCode() throws IOException {
            return rawStatusCode;
        }

        public void setRawStatusCode(int rawStatusCode) {
            this.rawStatusCode = rawStatusCode;
        }

        @Override
        public String getStatusText() throws IOException {
            return statusText;
        }

        public void setStatusText(String statusText) {
            this.statusText = statusText;
        }

        @Override
        public void close() {

        }

        @Override
        public InputStream getBody() throws IOException {
            return body;
        }

        public void setBody(InputStream body) {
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
}
