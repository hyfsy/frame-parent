

package io.github.hyfsy.frame.api.converter;

import org.mapstruct.Qualifier;

import java.lang.annotation.*;

/**
 * 
 *
 * @since 1.0.0
 * @author hyf
 */
@Deprecated
public class ConverterSuite {

    @Deprecated
    @Qualifier
    @Documented
    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.CLASS)
    public @interface BigDecimalToString {
    }

    @Deprecated
    @Qualifier
    @Documented
    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.CLASS)
    public @interface BigDecimalToDouble {
    }
}
