

package io.github.hyfsy.frame.core.route;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 
 *
 * @since 1.0.0
 * @author hyf
 */
public class TransmissionProviderManager implements InitializingBean {

    @Autowired(required = false)
    private List<TransmissionProvider> transmissionProviders = new ArrayList<>();

    // 改为非缓存，方便动态更新，有点性能损耗
    // private List<String> headerNames;
    // private List<String> cookieNames;
    // private List<String> parameterNames;

    @Override
    public void afterPropertiesSet() throws Exception {
        // this.headerNames = transmissionProviders.stream().map(TransmissionProvider::getTransmissionHeaders)
        // .filter(Objects::nonNull).flatMap(Collection::stream).distinct().collect(Collectors.toList());
        // this.cookieNames = transmissionProviders.stream().map(TransmissionProvider::getTransmissionCookies)
        // .filter(Objects::nonNull).flatMap(Collection::stream).distinct().collect(Collectors.toList());
        // this.parameterNames = transmissionProviders.stream().map(TransmissionProvider::getTransmissionParameters)
        // .filter(Objects::nonNull).flatMap(Collection::stream).distinct().collect(Collectors.toList());
    }

    // @Override
    public List<String> getHeaderNames() {
        return transmissionProviders.stream().map(TransmissionProvider::getTransmissionHeaders).filter(Objects::nonNull)
            .flatMap(Collection::stream).distinct().collect(Collectors.toList());
    }

    // @Override
    public List<String> getCookieNames() {
        return transmissionProviders.stream().map(TransmissionProvider::getTransmissionCookies).filter(Objects::nonNull)
            .flatMap(Collection::stream).distinct().collect(Collectors.toList());
    }

    // @Override
    public List<String> getParameterNames() {
        return transmissionProviders.stream().map(TransmissionProvider::getTransmissionParameters)
            .filter(Objects::nonNull).flatMap(Collection::stream).distinct().collect(Collectors.toList());
    }
}
