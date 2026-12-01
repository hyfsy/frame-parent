
package io.github.hyfsy.frame.swh;

import java.lang.reflect.Method;
import java.util.Collections;

import javax.servlet.http.HttpServletRequest;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.taobao.csp.switchcenter.command.CommandCenter;
import com.taobao.csp.switchcenter.command.CommandRequest;

/**
 * <pre>
 * http://localhost:8080/switch
 * http://localhost:8080/v4/switch/getAppName
 * http://localhost:8080/v4/switch/version
 * http://localhost:8080/v4/switch/view?appName=demo-service
 * http://localhost:8080/v4/switch/monitor?appName=demo-service
 * http://localhost:8080/v4/switch/list?appName=demo-service
 * http://localhost:8080/v4/switch/get?appName=demo-service&namespace=test&name=gray
 * http://localhost:8080/v4/switch/set?appName=demo-service&name=test.gray&value=false
 * # collection、map 使用，map存在key参数
 * http://localhost:8080/v4/switch/add?appName=demo-service&name=test.list&value=true
 * http://localhost:8080/v4/switch/add?appName=demo-service&name=test.map&key="k1"&value=false
 * http://localhost:8080/v4/switch/remove?appName=demo-service&name=test.list&value=true
 * http://localhost:8080/v4/switch/remove?appName=demo-service&name=test.map&key="k1"&value=false
 * </pre>
 */
@RestController
@RequestMapping(SwitchConstants.SWITCH_ENDPOINT_API)
public class SwitchController {

    @RequestMapping("/{operation}")
    public String switchOperation(@PathVariable("operation") String operation, HttpServletRequest request)
        throws Exception {
        CommandRequest commandRequest = createCommandRequest(request);
        Method method = CommandCenter.class.getDeclaredMethod(operation, CommandRequest.class);
        return (String)method.invoke(null, commandRequest);
    }

    private CommandRequest createCommandRequest(HttpServletRequest request) {
        CommandRequest commandRequest = new CommandRequest();
        for (String parameterName : Collections.list(request.getParameterNames())) {
            commandRequest.getParameters().put(parameterName, request.getParameter(parameterName));
        }
        for (String headerName : Collections.list(request.getHeaderNames())) {
            commandRequest.getMetadata().put(headerName, request.getHeader(headerName));
        }
        return commandRequest;
    }
}
