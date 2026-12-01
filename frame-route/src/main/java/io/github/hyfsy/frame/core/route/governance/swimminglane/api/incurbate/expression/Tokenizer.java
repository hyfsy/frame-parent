
package io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.expression;

import java.util.LinkedList;
import java.util.List;

public class Tokenizer {
    public static List<Token> process(String expr) {
        List<Token> tokenStream = new LinkedList<>();
        String s = expr;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (isLiteral(c)) {
                int j = i;
                char jc;
                do {
                    j++;
                    if (j >= s.length()) {
                        break;
                    }
                    jc = s.charAt(j);
                } while (isNumber(jc) || isLiteral(jc));
                String literal = s.substring(i, j);
                tokenStream.add(new Token(TokenKind.IDENTIFIER, i, j, literal));
                i = j >= s.length() ? j : j - 1;
                continue;
            }
            switch (c) {
                case '0':
                case '1':
                case '2':
                case '3':
                case '4':
                case '5':
                case '6':
                case '7':
                case '8':
                case '9':
                    int j = i;
                    char jc;
                    do {
                        if (j + 1 == s.length()) {
                            j++;
                            break;
                        }
                        if (j + 1 > s.length())
                            break;
                        j++;
                        jc = s.charAt(j);
                    } while (isNumber(jc));

                    TokenKind kind = TokenKind.INTEGER;

                    if (j < s.length()) {
                        char c1 = s.charAt(j);
                        if (c1 == '.') {
                            kind = TokenKind.DOUBLE;

                            int j2 = j;
                            char jc2;
                            do {
                                if (j2 + 1 == s.length()) {
                                    j2++;
                                    break;
                                }
                                if (j2 + 1 > s.length())
                                    break;
                                j2++;
                                jc2 = s.charAt(j2);
                            } while (isNumber(jc2));
                            j = j2;
                        }
                        if (j < s.length()) {
                            c1 = s.charAt(j);
                            if (kind != TokenKind.DOUBLE && (c1 == 'l' || c1 == 'L')) {
                                kind = TokenKind.LONG;
                                j++;
                            } else if (c1 == 'd' || c1 == 'D') {
                                kind = TokenKind.DOUBLE;
                                j++;
                            } else if (c1 == 'f' || c1 == 'F') {
                                kind = TokenKind.FLOAT;
                                j++;
                            }
                        }

                    }

                    // 不支持十六进制、指数等其他特殊形式
                    String literal = s.substring(i, j);
                    tokenStream.add(new Token(kind, i, j, literal));
                    i = j >= s.length() ? j : j - 1;
                    break;
                case ',':
                    tokenStream.add(new Token(TokenKind.COMMA, i, i));
                    break;
                case '.':
                    tokenStream.add(new Token(TokenKind.DOT, i, i));
                    break;
                case '[':
                    tokenStream.add(new Token(TokenKind.LSQUARE, i, i));
                    break;
                case ']':
                    tokenStream.add(new Token(TokenKind.RSQUARE, i, i));
                    break;
                case '(':
                    tokenStream.add(new Token(TokenKind.LPAREN, i, i));
                    break;
                case ')':
                    tokenStream.add(new Token(TokenKind.RPAREN, i, i));
                    break;
                case '\'':
                    tokenStream.add(new Token(TokenKind.QUOTE, i, i));
                    break;
                case '"':
                    tokenStream.add(new Token(TokenKind.DOUBLE_QUOTE, i, i));
                    break;
                case ' ':
                case '\r':
                case '\n':
                case '\t':
                    break;
                case '+':
                    // + ++ + -1
                case '-':
                case '*':
                case '/':
                case '%':
                case '&':
                case '|':
                case '!':
                case '?':
                case ':':
                case '=':
                case '>':
                case '<':
                default:
                    throw new IllegalStateException("Cannot handle (" + (int)c + ") '" + c + "'");
            }
        }
        return tokenStream;
    }

    private static boolean isNumber(char c) {
        return c >= '0' && c <= '9';
    }

    private static boolean isLiteral(char c) {
        return c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z';
    }
}
