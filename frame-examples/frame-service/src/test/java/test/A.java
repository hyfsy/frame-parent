
package test;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import feign.RequestTemplate;

public class A {

    @Test
    public void main() {
        RequestTemplate template = new RequestTemplate();
        String json = "{\"a\":\"b\",\"c\":\"d\"}";
        template.header("test", json);
        String header = template.headers().get("test").iterator().next();
        assertEquals(json, header);
    }

}
