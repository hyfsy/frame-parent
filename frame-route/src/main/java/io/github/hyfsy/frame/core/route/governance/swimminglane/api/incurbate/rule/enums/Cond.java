package io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.rule.enums;

public enum Cond {
    GT(">"),
    GE(">="),
    LT("<"),
    LE("<="),
    EQ("=="),
    // NE("!="),
    ;

    private final String text;

    Cond(String text) {
        this.text = text;
    }

    public static Cond getByText(String text) {
        for (Cond cond : values()) {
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
