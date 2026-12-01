package io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.rule.enums;

public enum Condition {
    AND("AND"),
    ANY("ANY"),
    ;

    private final String text;

    Condition(String text) {
        this.text = text;
    }

    public static Condition getByText(String text) {
        for (Condition condition : values()) {
            if (condition.text.equals(text)) {
                return condition;
            }
        }
        throw new UnsupportedOperationException(text);
    }

    public String getText() {
        return text;
    }
}
