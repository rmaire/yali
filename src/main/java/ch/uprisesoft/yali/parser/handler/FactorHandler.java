package ch.uprisesoft.yali.parser.handler;

import ch.uprisesoft.yali.ast.node.Call;
import ch.uprisesoft.yali.ast.node.Node;
import ch.uprisesoft.yali.lexer.TokenType;
import ch.uprisesoft.yali.parser.Context;
import ch.uprisesoft.yali.exception.TokenTypeException;
import ch.uprisesoft.yali.runtime.interpreter.Interpreter;

public class FactorHandler extends ParserHandler {

    @Override
    public Node handle(Context context, Interpreter interpreter) {
        Node node = pass(context, interpreter);

        while (context.match(TokenType.STAR, TokenType.SLASH)) {
            TokenType operator = context.previous().type();
            Node left = node;
            if (context.isAtEnd()) {
                throw new TokenTypeException(TokenType.NUMBER, TokenType.EOF);
            }
            Node right = pass(context, interpreter);

            if (operator.equals(TokenType.STAR)) {
                node = new Call("mul");
            } else if (operator.equals(TokenType.SLASH)) {
                node = new Call("div");
            }

            node.addChild(left);
            node.addChild(right);
            node.setPosInSource(context.previous().getLine(), context.previous().getPos());
        }

        return node;
    }
}
