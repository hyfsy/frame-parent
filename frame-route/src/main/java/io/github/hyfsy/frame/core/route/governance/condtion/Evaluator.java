
package io.github.hyfsy.frame.core.route.governance.condtion;

import java.util.Objects;

public class Evaluator {

    public static boolean match(String v1, String v2, Expr expr) {
        switch (expr) {
            case EQ:
                return Objects.equals(v1, v2);
            case NOT_EQ:
                return !Objects.equals(v1, v2);
            case GT:
                return Long.parseLong(v1) > Long.parseLong(v2);
            case LT:
                return Long.parseLong(v1) < Long.parseLong(v2);
            case GT_EQ:
                return Long.parseLong(v1) >= Long.parseLong(v2);
            case LT_EQ:
                return Long.parseLong(v1) <= Long.parseLong(v2);
            default:
                throw new UnsupportedOperationException(expr.name());
        }
        // in、not in
    }
}
