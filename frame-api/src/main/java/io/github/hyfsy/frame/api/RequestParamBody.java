
package io.github.hyfsy.frame.api;

import java.lang.annotation.*;

@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.PARAMETER)
public @interface RequestParamBody {
    /**
     * 请求参数至少要存在一个，否则会报错
     *
     * @return true至少要有一个参数匹配，false表示可以没有参数匹配，此时参数为null
     * @deprecated 废弃，没有参数默认返回个空对象，非null，方便用户进行对象操作
     */
    @Deprecated
    boolean required() default true;

    /**
     * 是否对参数进行转义，用户GET请求输入参数包含特殊字符时，json序列化会报错的情况处理
     */
    boolean escape() default true;
}
