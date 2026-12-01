package io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.expression;

import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.expression.node.*;

import java.util.ArrayList;
import java.util.List;

public class ExpressionParser {

    private final List<Token> tokenStream;
    private int index;

    public ExpressionParser(List<Token> tokenStream) {
        this.tokenStream = tokenStream;
    }

    public Node parse() {
        return handleExpression();
    }

    private Node handleExpression() {
        Token token = peekToken();
        if (token.getKind() == TokenKind.IDENTIFIER) {
            return handleReflectInvokeExpression();
        }
        if (token.getKind() == TokenKind.LSQUARE) {
            return handleChooserExpression();
        }
        return null;
    }

    private Node handleReflectInvokeExpression() {

        Node reflect = handleReflectExpression();
        Node chooser = handleChooserExpression();
        Node next = handleNextExpression();

        return new ReflectExpression(reflect, chooser, next);
    }

    private Node handleReflectExpression() {
        Token token = getToken();
        if (peekToken(TokenKind.LPAREN)) {
            List<Node> arguments = handleArguments();
            return new MethodInvoker(token.getContent(), arguments);
        }
        else {
            return new FieldGetter(token.getContent());
        }
    }

    private Node handleChooserExpression() {
        if (peekToken(TokenKind.LSQUARE)) {
            getToken();
            Node expression = handleArgumentExpression();
            getToken();
            return new Chooser(expression);
        }
        return null;
    }

    private Node handleNextExpression() {
        if (peekToken(TokenKind.DOT)) {
            getToken();
            return handleReflectInvokeExpression();
        }
        return null;
    }

    private List<Node> handleArguments() {
        List<Node> arguments = new ArrayList<>();
        while (peekToken(TokenKind.LPAREN, TokenKind.COMMA, TokenKind.RPAREN)) {
            getToken();
            if (peekToken(TokenKind.INTEGER, TokenKind.LONG, TokenKind.FLOAT, TokenKind.DOUBLE,
                    TokenKind.QUOTE, TokenKind.DOUBLE_QUOTE, TokenKind.IDENTIFIER)) {
                Node argument = handleArgumentExpression();
                arguments.add(argument);
            }
            else {
                break;
            }
        }
        // return new Arguments(arguments);
        return arguments;
    }

    private Node handleArgumentExpression() {
        Token token = peekToken();
        if (token.getKind() == TokenKind.INTEGER) {
            return new IntegerLiteral(getToken().getContent());
        }
        if (token.getKind() == TokenKind.LONG) {
            return new LongLiteral(getToken().getContent());
        }
        if (token.getKind() == TokenKind.FLOAT) {
            return new FloatLiteral(getToken().getContent());
        }
        if (token.getKind() == TokenKind.DOUBLE) {
            return new DoubleLiteral(getToken().getContent());
        }
        if (token.getKind() == TokenKind.QUOTE) {
            getToken();
            Token t = getToken();
            getToken();
            return new StringLiteral(t.getContent(), true);
        }
        if (token.getKind() == TokenKind.DOUBLE_QUOTE) {
            getToken();
            Token t = getToken();
            getToken();
            return new StringLiteral(t.getContent(), false);
        }
        if (token.getKind() == TokenKind.IDENTIFIER) {
            if ("null".equals(token.getContent())) {
                return new NullLiteral();
            }
            return handleReflectInvokeExpression();
        }
        return new NullLiteral();
    }

    private boolean peekToken(TokenKind... kind) {
        Token token = peekToken();
        if (token == null) {
            return false;
        }
        for (TokenKind k : kind) {
            if (token.getKind() == k) {
                return true;
            }
        }
        return false;
    }

    private Token peekToken() {
        return getToken(index);
    }

    private Token getToken() {
        return getToken(index++);
    }

    private Token getToken(int i) {
        Token token = tokenStream.size() > i ? tokenStream.get(i) : null;
        return token;
    }
}
