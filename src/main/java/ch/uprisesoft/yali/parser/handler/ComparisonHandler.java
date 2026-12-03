package ch.uprisesoft.yali.parser.handler;

import ch.uprisesoft.yali.ast.node.Call;
import ch.uprisesoft.yali.ast.node.Node;
import ch.uprisesoft.yali.lexer.TokenType;
import ch.uprisesoft.yali.parser.Context;
import ch.uprisesoft.yali.runtime.interpreter.Interpreter;

public class ComparisonHandler extends ParserHandler {

    @Override
    public Node handle(Context context, Interpreter interpreter) {
        Node node = pass(context, interpreter);

        while (context.match(TokenType.LESS, TokenType.GREATER,
                TokenType.LESS_EQUAL, TokenType.GREATER_EQUAL)) {
            TokenType operator = context.previous().type();
            Node left = node;
            Node right = pass(context, interpreter);

            if (operator.equals(TokenType.LESS)) {
                node = new Call("less?");
            } else if (operator.equals(TokenType.GREATER)) {
                node = new Call("greater?");
            } else if (operator.equals(TokenType.LESS_EQUAL)) {
                node = new Call("lessequal?");
            } else if (operator.equals(TokenType.GREATER_EQUAL)) {
                node = new Call("greaterequal?");
            }

            node.addChild(left);
            node.addChild(right);
            node.setPosInSource(context.previous().getLine(), context.previous().getPos());
        }

        return node;
    }
}
