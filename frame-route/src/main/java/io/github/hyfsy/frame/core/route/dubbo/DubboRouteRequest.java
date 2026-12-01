package io.github.hyfsy.frame.core.route.dubbo;

import io.github.hyfsy.frame.core.route.governance.swimminglane.request.AbstractRouteRequest;
import io.github.hyfsy.frame.core.route.spring.SingleLinkedMultiValueMapAdapter;
import io.github.hyfsy.frame.core.route.web.UrlUtils;
import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;

import java.net.URI;
import java.util.Collections;
import java.util.List;
import java.util.Map;

// TODO test
public class DubboRouteRequest extends AbstractRouteRequest implements IDubboRouteRequest {

    private final Invoker<?> invoker;
    private final Invocation invocation;

    public DubboRouteRequest(Invoker<?> invoker, Invocation invocation) {
        this.invoker = invoker;
        this.invocation = invocation;
    }

    @Override
    protected Map<String, List<String>> doGetHeaders() {
        return new SingleLinkedMultiValueMapAdapter<>(invocation.getAttachments());
    }

    @Override
    protected Map<String, List<String>> doGetCookies() {
        return Collections.emptyMap();
    }

    @Override
    protected Map<String, List<String>> doGetParameters() {
        return new SingleLinkedMultiValueMapAdapter<>(invoker.getUrl().getParameters());
    }

    @Override
    public String getMethod() {
        return invoker.getUrl().getColonSeparatedKey();
    }

    @Override
    public URI getURI() {
        return UrlUtils.getURI(invoker.getUrl().toJavaURL().toString());
    }

    @Override
    public String serviceName() {
        return invocation.getServiceName();
    }

    @Override
    public String group() {
        return invoker.getUrl().getParameter(CommonConstants.GROUP_KEY);
    }

    @Override
    public String version() {
        return invoker.getUrl().getParameter(CommonConstants.VERSION_KEY);
    }

    @Override
    public String methodName() {
        return invocation.getMethodName();
    }

    @Override
    public String[] paramTypes() {
        return invocation.getCompatibleParamSignatures();
    }

    @Override
    public Object[] arguments() {
        return invocation.getArguments();
    }
}
