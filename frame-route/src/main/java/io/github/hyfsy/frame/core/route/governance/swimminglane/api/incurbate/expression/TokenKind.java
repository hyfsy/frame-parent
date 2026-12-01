package io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.expression;

public enum TokenKind {
    LPAREN("("),
    RPAREN(")"),
    LSQUARE("["),
    RSQUARE("]"),
    DOT("."),
    COMMA(","),
    QUOTE("'"),
    DOUBLE_QUOTE("\""),
    INTEGER,
    LONG,
    FLOAT,
    DOUBLE,
    LITERAL,
    IDENTIFIER,

    // ================ not support ================

    PLUS("+"),
    MINUS("-"),
    STAR("*"),
    DIV("/"),
    PERCENTAGE("%"),
    AND("&&"),
    OR("||"),
    NOT("!"),
    QMARK("?"),
    COLON(":"),
    ASSIGN("="),
    NQ("!="),
    EQ("=="),
    GE(">="),
    LE("<="),
    GT(">"),
    LT("<"),
    INC("++"),
    DEC("--");
    ;
    char[] tokenChars;

    TokenKind(String c) {
        this.tokenChars = c.toCharArray();
    }
    TokenKind() {
        this.tokenChars = new char[0];
    }
}
