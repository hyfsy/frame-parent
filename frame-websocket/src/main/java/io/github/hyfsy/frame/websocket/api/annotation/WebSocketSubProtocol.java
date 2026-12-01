
package io.github.hyfsy.frame.websocket.api.annotation;

import java.lang.annotation.*;

@Deprecated
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface WebSocketSubProtocol {

    String[] value() default {};

}
