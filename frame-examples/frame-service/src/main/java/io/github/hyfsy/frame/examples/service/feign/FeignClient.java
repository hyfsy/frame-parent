
package io.github.hyfsy.frame.examples.service.feign;

import org.springframework.web.bind.annotation.GetMapping;

import io.github.hyfsy.frame.api.RequestParamBody;

@org.springframework.cloud.openfeign.FeignClient("demo-service")
public interface FeignClient {

    @GetMapping("/send/1")
    void send1();

    @GetMapping("/send/feign/send")
    void feignSend();

    @GetMapping("/send/feign/sendParam")
    void feignSendParam(@RequestParamBody ChildClass childClass);

    class B {
        private String s;
        private Integer i;

        public String getS() {
            return s;
        }

        public void setS(String s) {
            this.s = s;
        }

        public Integer getI() {
            return i;
        }

        public void setI(Integer i) {
            this.i = i;
        }
    }

    class ParentClass {
        private Integer i;

        public Integer getI() {
            return i;
        }

        public void setI(Integer i) {
            this.i = i;
        }
    }

    class ChildClass extends ParentClass {
        private String s;

        public String getS() {
            return s;
        }

        public void setS(String s) {
            this.s = s;
        }
    }

}
