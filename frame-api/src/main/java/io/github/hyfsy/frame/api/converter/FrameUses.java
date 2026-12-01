

package io.github.hyfsy.frame.api.converter;

import java.lang.annotation.*;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.mapstruct.Qualifier;

/**
 * 
 *
 * @since 1.0.0
 * @author hyf
 */
public class FrameUses {

    @ToDate
    public static Date StringToDate(String date) {
        if (date == null) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        try {
            return sdf.parse(date);
        } catch (ParseException e) {
            throw new RuntimeException("StringToDate failed, dateString: " + date + ", format: yyyy-MM-dd HH:mm:ss", e);
        }
    }

    @ToDate
    public static String DateToString(Date date) {
        if (date == null) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return sdf.format(date);
    }

    @ToDate
    public static Long DateToLong(Date date) {
        return date == null ? null : date.getTime();
    }

    @ToDate
    public static Date LongToDate(Long time) {
        return time == null ? null : new Date(time);
    }

    @Qualifier
    @Documented
    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.CLASS)
    public @interface ToDate {}

    @ConverterSuite.BigDecimalToString
    @ToBigDecimal
    public static String BigDecimalToString(BigDecimal decimal) {
        return decimal == null ? null : decimal.toPlainString();
    }

    @ConverterSuite.BigDecimalToDouble
    @Deprecated
    public static Double BigDecimalToDouble(BigDecimal decimal) {
        return decimal == null ? null : decimal.doubleValue();
    }

    @Qualifier
    @Documented
    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.CLASS)
    public @interface ToBigDecimal {}

}
