package io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.expression;

import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.expression.node.Node;
import org.springframework.util.StringUtils;

import java.util.List;

// xxx xxx[1] xxx() xxx()[1] [1] [k] xxx.xxx xxx().xxx
public class ExpressionEvaluator {

    public static void main(String[] args) {
        int[] list = new int[]{4, 5, 6};
        Object value = list;
        String expr = "[1]";
        // Node node = parseNode(expr);
        Object eval = eval(expr, value);
        System.out.println(eval);
        System.out.println();
    }

    public static Object eval(String expr, Object rootValue) {
        if (!StringUtils.hasText(expr)) {
            throw new IllegalStateException("expr is null");
        }
        if (rootValue == null) {
            throw new IllegalStateException("rootValue is null");
        }

        Node node = parseNode(expr);
        return node.getValue(new EvalContext(rootValue));
    }

    public static Node parseNode(String expr) {
        List<Token> tokenStream = createTokenStream(expr);
        Node node = parseNode(tokenStream);
        return node;
    }

    private static List<Token> createTokenStream(String expr) {
        return Tokenizer.process(expr);
    }

    private static Node parseNode(List<Token> tokenStream) {
        ExpressionParser parser = new ExpressionParser(tokenStream);
        return parser.parse();
    }

}
