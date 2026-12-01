
package io.github.hyfsy.frame.core.web.webflux;

import java.util.List;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ReactiveAdapterRegistry;
import org.springframework.http.codec.HttpMessageReader;
import org.springframework.http.codec.ServerCodecConfigurer;
import org.springframework.util.CollectionUtils;
import org.springframework.web.reactive.config.WebFluxConfigurer;
import org.springframework.web.reactive.result.method.annotation.ArgumentResolverConfigurer;

public class WebFluxRequestParamBodyMethodArgumentSupportConfigurer implements WebFluxConfigurer {

    @Autowired(required = false)
    private ObjectProvider<ServerCodecConfigurer> serverCodecConfigurerProvider;

    @Autowired(required = false)
    private ReactiveAdapterRegistry adapterRegistry;

    @Override
    public void configureArgumentResolvers(ArgumentResolverConfigurer configurer) {

        // HttpMessageReader
        List<HttpMessageReader<?>> httpMessageReaders = null;
        ServerCodecConfigurer serverCodecConfigurer = serverCodecConfigurerProvider.getIfAvailable();
        if (serverCodecConfigurer != null) {
            httpMessageReaders = serverCodecConfigurer.getReaders();
        }
        if (CollectionUtils.isEmpty(httpMessageReaders)) {
            ServerCodecConfigurer codecConfigurer = ServerCodecConfigurer.create();
            httpMessageReaders = codecConfigurer.getReaders();
        }

        // ReactiveAdapterRegistry
        ReactiveAdapterRegistry adapterRegistry = this.adapterRegistry;
        if (adapterRegistry == null) {
            adapterRegistry = ReactiveAdapterRegistry.getSharedInstance();
        }

        configurer.addCustomResolver(new WebFluxRequestParamBodyMethodProcessor(httpMessageReaders, adapterRegistry));
    }
}
