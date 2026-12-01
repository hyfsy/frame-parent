
package io.github.hyfsy.frame.core.route.governance.condtion;

public enum ConditionMode {
    ALL("and"), // and
    ANY("or"), // or
    ;

    private final String expr;

    ConditionMode(String expr) {
        this.expr = expr;
    }

    public String getExpr() {
        return expr;
    }
}
