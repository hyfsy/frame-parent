
package io.github.hyfsy.frame.examples.gateway;

import java.util.List;

import io.github.hyfsy.frame.api.ApiExceptionHandler;
import io.github.hyfsy.frame.api.RequestParamBody;
import io.github.hyfsy.frame.api.model.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GatewayApi {

    @Autowired
    private ApplicationContext context;

    @ApiExceptionHandler(apiId = 111)
    @RequestMapping("/refreshApi")
    public Response<Void> refreshApi(@RequestBody(required = false) String s) {
        return Response.success();
    }

    @ApiExceptionHandler(apiId = 111)
    @RequestMapping("/refreshApi2")
    public Response<Void> refreshApi2(@RequestParamBody A a) {
        // return Response.success();
        throw new UnsupportedOperationException();
    }

    public static class A {
        private Integer id;
        private List<String> s;

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }

        public List<String> getS() {
            return s;
        }

        public void setS(List<String> s) {
            this.s = s;
        }
    }
}
