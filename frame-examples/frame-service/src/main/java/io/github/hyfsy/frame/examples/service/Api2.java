
package io.github.hyfsy.frame.examples.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github.hyfsy.frame.api.ErrorCode;
import io.github.hyfsy.frame.api.model.Page;

/**
 * curl -H X-R-D:{\"tag\":\"hyf\"} http://localhost:8080/send/1
 */
@RestController
@RequestMapping("/send2")
public class Api2 {

    @GetMapping("/tx")
    public void sTx(TestErrorCode testErrorCode, String s, int i, Object o, Parent parent, A<B, List<String>> a, String... args) {
    }

    public static class Parent {
        private Page<Child> page;
        // private Child child;
        // private List<Child> children;
        // private Map<Child, Child> childMap;
        // private Child[] childArray;
        // private List<Child>[] childListArray;
        // private Son son;
    }

    public static class Child {
        @NotNull
        private Integer id;
        @NotBlank
        private String name;

        private Son son;
    }

    public static class Son {
        private Integer id;
        private String name;
        private List<Child> children;
        private Map<Parent, Parent> parent;
    }

    public enum TestErrorCode implements ErrorCode {

        INTERNAL_ERROR(1, "服务器错误！"), //
        ;

        public static final String SSS = "";

        private final int code;
        private final String msg;

        TestErrorCode(int code, String msg) {
            this.code = code;
            this.msg = msg;
        }

        public int getCode() {
            return code;
        }

        public String getMsg() {
            return msg;
        }
    }

    public static class A<K extends Object & List<? extends Integer>, V extends List<? extends String>> extends HashMap<K, V> {
        private K key;
        private V value;
    }

    public static class B extends ArrayList<Integer> {
    }
}
