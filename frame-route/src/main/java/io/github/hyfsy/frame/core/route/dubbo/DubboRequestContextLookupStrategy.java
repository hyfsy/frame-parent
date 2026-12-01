package io.github.hyfsy.frame.core.route.dubbo;

import java.net.URI;
import java.util.Collections;
import java.util.List;

import io.github.hyfsy.frame.core.route.spring.SpringConstants;
import io.github.hyfsy.frame.core.route.web.UrlUtils;
import org.apache.dubbo.rpc.Invoker;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import io.github.hyfsy.frame.core.route.web.RequestContextLookupStrategy;

public class DubboRequestContextLookupStrategy implements RequestContextLookupStrategy<DubboInvokeContext> {

    @Override
    public MultiValueMap<String, String> getHeaders(DubboInvokeContext dubboInvokeContext) {
        MultiValueMap<String, String> headerMap = new LinkedMultiValueMap<>();
        headerMap.setAll(dubboInvokeContext.getInvocation().getAttachments());
        return headerMap;
    }

    @Override
    public List<String> getHeader(DubboInvokeContext dubboInvokeContext, String name) {
        return Collections.singletonList(dubboInvokeContext.getInvocation().getAttachment(name));
    }

    @Override
    public MultiValueMap<String, String> getCookies(DubboInvokeContext dubboInvokeContext) {
        return SpringConstants.EMPTY_MULTI_VALUE_MAP;
    }

    @Override
    public List<String> getCookie(DubboInvokeContext dubboInvokeContext, String name) {
        return Collections.emptyList();
    }

    @Override
    public MultiValueMap<String, String> getParameters(DubboInvokeContext dubboInvokeContext) {
        Invoker<?> invoker = dubboInvokeContext.getInvoker();
        MultiValueMap<String, String> parameterMap = new LinkedMultiValueMap<>();
        parameterMap.setAll(invoker.getUrl().getParameters());
        return parameterMap;
    }

    @Override
    public List<String> getParameter(DubboInvokeContext dubboInvokeContext, String name) {
        return Collections.singletonList(dubboInvokeContext.getInvoker().getUrl().getParameter(name));
    }

    @Override
    public URI getURI(DubboInvokeContext dubboInvokeContext) {
        return UrlUtils.getURI(dubboInvokeContext.getInvoker().getUrl().toJavaURL().toString());
    }

    @Override
    public String getMethod(DubboInvokeContext dubboInvokeContext) {
        return dubboInvokeContext.getInvoker().getUrl().getColonSeparatedKey();
    }
}