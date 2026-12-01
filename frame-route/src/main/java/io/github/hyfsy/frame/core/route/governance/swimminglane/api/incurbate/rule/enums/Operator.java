package io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.rule.enums;

public enum Operator {
    RAWVALUE("rawvalue"),
    MOD("mod"),
    LIST("list")
    ;
    private final String text;

    Operator(String text) {
        this.text = text;
    }

    public static Operator getByText(String text) {
        for (Operator cond : values()) {
            if (cond.text.equals(text)) {
                return cond;
            }
        }
        throw new UnsupportedOperationException(text);
    }

    public String getText() {
        return text;
    }
}
