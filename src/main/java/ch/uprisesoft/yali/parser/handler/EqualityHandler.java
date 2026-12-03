package ch.uprisesoft.yali.parser.handler;

import ch.uprisesoft.yali.ast.node.Call;
import ch.uprisesoft.yali.ast.node.Node;
import ch.uprisesoft.yali.lexer.TokenType;
import ch.uprisesoft.yali.parser.Context;
import ch.uprisesoft.yali.runtime.interpreter.Interpreter;

public class EqualityHandler extends ParserHandler {

    @Override
    public Node handle(Context context, Interpreter interpreter) {
        Node node = pass(context, interpreter);

        if (context.match(TokenType.EQUAL, TokenType.EQUAL_EQUAL, TokenType.BANG_EQUAL)) {
            TokenType operator = context.previous().type();
            Node left = node;
            Node right = pass(context, interpreter);

            if (operator.equals(TokenType.EQUAL) || operator.equals(TokenType.EQUAL_EQUAL)) {
                node = new Call("equal?");
            } else if (operator.equals(TokenType.BANG_EQUAL)) {
                node = new Call("notequal?");
            }

            node.addChild(left);
            node.addChild(right);
            node.setPosInSource(context.previous().getLine(), context.previous().getPos());
        }

        return node;
    }
}
