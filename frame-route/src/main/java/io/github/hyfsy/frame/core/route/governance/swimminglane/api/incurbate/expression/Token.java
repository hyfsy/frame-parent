package io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.expression;

public class Token {
    private TokenKind kind;
    private int start;
    private int end;
    private String content;

    public Token(TokenKind kind, int start, int end) {
        this(kind, start, end, new String(kind.tokenChars));
    }

    public Token(TokenKind kind, int start, int end, String content) {
        this.kind = kind;
        this.start = start;
        this.end = end;
        this.content = content;
    }

    public TokenKind getKind() {
        return kind;
    }

    public int getStart() {
        return start;
    }

    public int getEnd() {
        return end;
    }

    public String getContent() {
        return content;
    }

    @Override
    public String toString() {
        return "[" + kind + ":" + content + "](" + start + "," + end + ")";
    }
}
