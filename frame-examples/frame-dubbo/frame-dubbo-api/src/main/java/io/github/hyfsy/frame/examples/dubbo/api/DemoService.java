package io.github.hyfsy.frame.examples.dubbo.api;

public interface DemoService {
    void invoke();
    Object invoke(String id);
    Response invoke(Request request);
}
