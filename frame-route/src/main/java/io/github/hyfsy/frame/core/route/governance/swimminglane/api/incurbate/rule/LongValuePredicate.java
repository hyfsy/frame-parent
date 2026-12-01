package io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.rule;

import io.github.hyfsy.frame.core.route.Loggers;
import org.springframework.util.StringUtils;

public class LongValuePredicate {

    public static boolean test(String reqValue, String value, BiLongPredicate predicate) {
        if (!StringUtils.hasText(reqValue) && !StringUtils.hasText(reqValue)) {
            return true;
        }
        else if (!StringUtils.hasText(reqValue) && StringUtils.hasText(value)) {
            return false;
        }
        else if (StringUtils.hasText(reqValue) && !StringUtils.hasText(value)) {
            return false;
        }

        try {
            long v1 = Long.parseLong(reqValue);
            long v2 = Long.parseLong(value);
            return predicate.test(v1, v2);
        } catch (NumberFormatException e) {
            Loggers.ROUTE.warn("reqValue or value cannot be cast to long: [{}], [{}]", reqValue, value, e);
            return false;
        }
    }

    public interface BiLongPredicate {
        boolean test(long reqValue, long value);
    }
}
